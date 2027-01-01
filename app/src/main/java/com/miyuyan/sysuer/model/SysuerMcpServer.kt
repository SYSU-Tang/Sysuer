package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.BuildConfig
import com.miyuyan.sysuer.api.SysuerJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * 本地 MCP（Model Context Protocol）Streamable HTTP 服务。
 *
 * 仅绑定 `127.0.0.1` 回环地址，避免暴露到局域网；开发者可通过 `adb forward tcp:<port> tcp:<port>`
 * 将本机 MCP 客户端接入。协议实现 JSON-RPC 2.0：
 * - `initialize` / `notifications/initialized` / `ping`
 * - `tools/list` / `tools/call`
 *
 * 同时提供只读调试端点：
 * - `GET /health`：服务状态与配置摘要
 * - `GET /catalog`：导出完整端点清单（支持 `?system=jwxt` 过滤）
 */
object SysuerMcpServer {
	const val BIND_HOST = "127.0.0.1"
	const val MCP_PROTOCOL_VERSION = "2025-03-26"
	const val SERVER_NAME = "sysuer-mcp"
	private const val MAX_REQUEST_BODY_BYTES = 1024 * 1024
	private const val MAX_HEADER_LINE_BYTES = 8 * 1024
	private const val SOCKET_TIMEOUT_MS = 15_000

	sealed interface ServerState {
		data object Stopped : ServerState
		data class Running(val port: Int) : ServerState {
			val url: String get() = "http://$BIND_HOST:$port/mcp"
		}

		data class Error(val message: String) : ServerState
	}

	private val lock = Any()
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
	private val _state = MutableStateFlow<ServerState>(ServerState.Stopped)
	val state: StateFlow<ServerState> = _state.asStateFlow()

	@Volatile
	private var serverSocket: ServerSocket? = null
	private var acceptJob: Job? = null

	@Volatile
	private var readOnly: Boolean = true

	@Volatile
	private var authToken: String = ""

	@Volatile
	private var cliInstance: SysuerCli? = null

	/** 实时更新只读策略与访问令牌（无需重启监听端口）。 */
	fun updatePolicy(readOnly: Boolean, token: String) {
		this.readOnly = readOnly
		this.authToken = token.trim()
	}

	/** 启动或按新端口重启本地 MCP HTTP 服务。 */
	fun start(context: Context, port: Int, readOnly: Boolean, token: String) {
		val appContext = context.applicationContext ?: context
		val safePort = port.coerceIn(1024, 65535)
		updatePolicy(readOnly, token)
		synchronized(lock) {
			val current = _state.value
			if (current is ServerState.Running && current.port == safePort && serverSocket?.isClosed == false) {
				return
			}
			stopLocked()
			val cli = cliInstance ?: SysuerCli(appContext).also { cliInstance = it }
			try {
				val socket = ServerSocket(safePort, 16, InetAddress.getByName(BIND_HOST))
				serverSocket = socket
				_state.value = ServerState.Running(socket.localPort)
				acceptJob = scope.launch {
					acceptLoop(socket, cli)
				}
			} catch (e: Exception) {
				_state.value = ServerState.Error(e.message ?: e.javaClass.simpleName)
			}
		}
	}

	/** 停止本地 MCP HTTP 服务。 */
	fun stop() {
		synchronized(lock) {
			stopLocked()
		}
	}

	private fun stopLocked() {
		acceptJob?.cancel()
		acceptJob = null
		runCatching { serverSocket?.close() }
		serverSocket = null
		_state.value = ServerState.Stopped
	}

	private fun acceptLoop(socket: ServerSocket, cli: SysuerCli) {
		while (!socket.isClosed) {
			val client = try {
				socket.accept()
			} catch (_: SocketException) {
				break
			} catch (_: IOException) {
				continue
			}
			scope.launch {
				client.use { handleClient(it, cli) }
			}
		}
	}

	private suspend fun handleClient(socket: Socket, cli: SysuerCli) {
		socket.soTimeout = SOCKET_TIMEOUT_MS
		val input = BufferedInputStream(withContext(Dispatchers.IO) {
			socket.getInputStream()
		})
		val output = withContext(Dispatchers.IO) {
			socket.getOutputStream()
		}

		val requestLine = readAsciiLine(input) ?: return
		val parts = requestLine.split(' ')
		if (parts.size < 2) {
			writeHttpResponse(output, 400, "Bad Request", """{"error":"Invalid request line"}""")
			return
		}
		val method = parts[0].uppercase()
		val rawTarget = parts[1]
		val headers = mutableMapOf<String, String>()
		while (true) {
			val line = readAsciiLine(input) ?: break
			if (line.isEmpty()) break
			val colon = line.indexOf(':')
			if (colon > 0) {
				headers[line.substring(0, colon).trim().lowercase()] = line.substring(colon + 1).trim()
			}
		}

		// 防御浏览器跨站请求（DNS Rebinding / CSRF）：仅允许空 Origin 或 localhost Origin
		val origin = headers["origin"]
		if (origin != null && !isAllowedOrigin(origin)) {
			writeHttpResponse(output, 403, "Forbidden", """{"error":"Origin not allowed"}""")
			return
		}

		// 若配置了访问令牌，严格校验 Authorization: Bearer <token>
		val expectedToken = authToken
		if (expectedToken.isNotEmpty() && !isAuthorized(headers["authorization"], expectedToken)) {
			writeHttpResponse(
				output,
				401,
				"Unauthorized",
				"""{"error":"Missing or invalid bearer token"}""",
			)
			return
		}

		val pathOnly = rawTarget.substringBefore('?')
		val queryString = rawTarget.substringAfter('?', "")
		val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
		if (contentLength !in 0..MAX_REQUEST_BODY_BYTES) {
			writeHttpResponse(output, 413, "Payload Too Large", """{"error":"Request body too large"}""")
			return
		}
		val bodyBytes = if (contentLength > 0) readExactBytes(input, contentLength) else ByteArray(0)
		if (bodyBytes == null) {
			writeHttpResponse(output, 400, "Bad Request", """{"error":"Incomplete request body"}""")
			return
		}
		val bodyText = bodyBytes.toString(StandardCharsets.UTF_8)

		when (method) {
			"GET" if pathOnly == "/health" -> {
				val runningPort = (state.value as? ServerState.Running)?.port ?: 0
				val payload = buildJsonObject {
					put("ok", true)
					put("server", SERVER_NAME)
					put("version", BuildConfig.VERSION_NAME)
					put("protocolVersion", MCP_PROTOCOL_VERSION)
					put("port", runningPort)
					put("readOnly", readOnly)
					put("endpointCount", SysuerMcp.endpoints.size)
				}
				writeHttpResponse(output, 200, "OK", payload.toString())
			}
			"GET" if pathOnly == "/catalog" -> {
				val system = parseQueryParam(queryString)
				writeHttpResponse(output, 200, "OK", SysuerMcp.toCatalogJsonString(system))
			}
			"POST" if (pathOnly == "/mcp" || pathOnly == "/") -> {
				val result = handleJsonRpc(
						body = bodyText,
						readOnly = readOnly,
						serverVersion = BuildConfig.VERSION_NAME,
						endpointCaller = { endpointId, path, reqBody, requestCode, autoLogin ->
							SysuerMcp.call(cli, endpointId, path, reqBody, requestCode, autoLogin).toJson().toString()
						},
				)
				if (result == null) {
					writeHttpResponse(output, 202, "Accepted", "")
				} else {
					writeHttpResponse(output, 200, "OK", result)
				}
			}
			"DELETE" if pathOnly == "/mcp" -> {
				writeHttpResponse(output, 200, "OK", """{"ok":true}""")
			}
			else -> {
				writeHttpResponse(output, 404, "Not Found", """{"error":"Not found: $pathOnly"}""")
			}
		}
	}

	/** 仅允许空 Origin 或 localhost / 127.0.0.1 / [::1]。 */
	internal fun isAllowedOrigin(origin: String): Boolean {
		val lower = origin.lowercase()
		return lower.startsWith("http://127.0.0.1") ||
			lower.startsWith("http://localhost") ||
			lower.startsWith("http://[::1]") ||
			lower.startsWith("https://127.0.0.1") ||
			lower.startsWith("https://localhost")
	}

	/** 常量时间比较 Bearer Token，避免时序侧信道。 */
	internal fun isAuthorized(authHeader: String?, expectedToken: String): Boolean {
		if (expectedToken.isEmpty()) return true
		val raw = authHeader ?: return false
		val prefix = "Bearer "
		if (!raw.startsWith(prefix, ignoreCase = true)) return false
		val provided = raw.substring(prefix.length).trim()
		return MessageDigest.isEqual(
			provided.toByteArray(StandardCharsets.UTF_8),
			expectedToken.toByteArray(StandardCharsets.UTF_8),
		)
	}

	/**
	 * 纯函数式 JSON-RPC 2.0 请求分发（便于单元测试覆盖协议与安全策略）。
	 * 返回 `null` 表示 notification（应响应 HTTP 202 Accepted 无响应体）。
	 */
	internal suspend fun handleJsonRpc(
		body: String,
		readOnly: Boolean,
		serverVersion: String,
		endpointCaller: suspend (endpointId: String, path: String?, body: String?, requestCode: Int, autoLogin: Boolean) -> String,
	): String? {
		val req = try {
			SysuerJson.parseToJsonElement(body).jsonObject
		} catch (_: Exception) {
			return jsonRpcError(JsonNull, -32700, "Parse error").toString()
		}
		val id: JsonElement? = req["id"]
		val method = req["method"]?.jsonPrimitive?.contentOrNull
			?: return jsonRpcError(id ?: JsonNull, -32600, "Invalid Request: missing method").toString()
		val params = req["params"] as? JsonObject ?: JsonObject(emptyMap())

		// JSON-RPC notification（无 id）不返回响应体
		if (id == null || method.startsWith("notifications/")) {
			return null
		}

		val response = when (method) {
			"initialize" -> jsonRpcResult(
				id,
				buildJsonObject {
					put("protocolVersion", MCP_PROTOCOL_VERSION)
					put("capabilities", buildJsonObject {
						put("tools", buildJsonObject { put("listChanged", false) })
					})
					put("serverInfo", buildJsonObject {
						put("name", SERVER_NAME)
						put("version", serverVersion)
					})
				},
			)

			"ping" -> jsonRpcResult(id, JsonObject(emptyMap()))

			"tools/list" -> jsonRpcResult(
				id,
				buildJsonObject { put("tools", toolDefinitions()) },
			)

			"tools/call" -> handleToolCall(id, params, readOnly, endpointCaller)

			else -> jsonRpcError(id, -32601, "Method not found: $method")
		}
		return response.toString()
	}

	private suspend fun handleToolCall(
		id: JsonElement,
		params: JsonObject,
		readOnly: Boolean,
		endpointCaller: suspend (endpointId: String, path: String?, body: String?, requestCode: Int, autoLogin: Boolean) -> String,
	): JsonObject {
		val toolName = params["name"]?.jsonPrimitive?.contentOrNull
			?: return jsonRpcError(id, -32602, "Missing tool name")
		val args = params["arguments"] as? JsonObject ?: JsonObject(emptyMap())

		return when (toolName) {
			"sysuer_list_endpoints" -> {
				val system = args["system"]?.jsonPrimitive?.contentOrNull
				val readOnlyFilter = args["readOnly"]?.jsonPrimitive?.booleanOrNull
				val keyword = args["keyword"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
				val list = SysuerMcp.listEndpoints(system).filter { endpoint ->
					(readOnlyFilter == null || endpoint.readOnly == readOnlyFilter) &&
						(keyword == null ||
							endpoint.id.contains(keyword, ignoreCase = true) ||
							endpoint.name.contains(keyword, ignoreCase = true) ||
							endpoint.description.contains(keyword, ignoreCase = true) ||
							endpoint.path.contains(keyword, ignoreCase = true))
				}
				val payload = buildJsonObject {
					put("schemaVersion", SysuerMcp.SCHEMA_VERSION)
					put("count", list.size)
					put("endpoints", buildJsonArray {
						list.forEach { e ->
							add(buildJsonObject {
								put("id", e.id)
								put("name", e.name)
								put("method", e.method)
								put("readOnly", e.readOnly)
							})
						}
					})
				}
				toolResult(id, payload.toString(), isError = false)
			}

			"sysuer_get_endpoint" -> {
				val endpointId = args["endpointId"]?.jsonPrimitive?.contentOrNull
				if (endpointId.isNullOrBlank()) {
					return toolResult(id, """{"error":"Missing required argument: endpointId"}""", isError = true)
				}
				val endpoint = SysuerMcp.findEndpoint(endpointId)
					?: return toolResult(id, """{"error":"Unknown endpoint: $endpointId"}""", isError = true)
				toolResult(id, endpoint.toJson().toString(), isError = false)
			}

			"sysuer_call_endpoint" -> {
				val endpointId = args["endpointId"]?.jsonPrimitive?.contentOrNull
				if (endpointId.isNullOrBlank()) {
					return toolResult(id, """{"error":"Missing required argument: endpointId"}""", isError = true)
				}
				val endpoint = SysuerMcp.findEndpoint(endpointId)
					?: return toolResult(id, """{"error":"Unknown endpoint: $endpointId"}""", isError = true)
				if (readOnly && !endpoint.readOnly) {
					return toolResult(
						id,
						"""{"error":"Blocked by read-only mode: $endpointId"}""",
						isError = true,
					)
				}
				val path = args["path"]?.jsonPrimitive?.contentOrNull
				val body = args["body"]?.jsonPrimitive?.contentOrNull
				val requestCode = args["requestCode"]?.jsonPrimitive?.intOrNull ?: 0
				val autoLogin = args["autoLogin"]?.jsonPrimitive?.booleanOrNull ?: true
				val text = try {
					endpointCaller(endpointId, path, body, requestCode, autoLogin)
				} catch (e: Exception) {
					return toolResult(
						id,
						buildJsonObject {
							put("error", e.message ?: e.javaClass.simpleName)
						}.toString(),
						isError = true,
					)
				}
				toolResult(id, text, isError = false)
			}

			else -> jsonRpcError(id, -32602, "Unknown tool: $toolName")
		}
	}

	private fun toolDefinitions(): JsonArray = buildJsonArray {
		add(buildJsonObject {
			put("name", "sysuer_list_endpoints")
			put("description", "List registered Sysuer campus API endpoints with minimal fields (id, name, method, readOnly). Supports optional system, keyword, and readOnly filters. Call sysuer_get_endpoint for full path, bodyTemplate, and parameter schemas.")
			put("inputSchema", buildJsonObject {
				put("type", "object")
				put("properties", buildJsonObject {
					put("system", buildJsonObject {
						put("type", "string")
						put("description", "Optional system id filter, e.g. jwxt, xgxt, portal, gym, zhny, netpay, pay, external.")
					})
					put("keyword", buildJsonObject {
						put("type", "string")
						put("description", "Optional keyword matching endpoint id, name, description, or path.")
					})
					put("readOnly", buildJsonObject {
						put("type", "boolean")
						put("description", "Optional filter for read-only endpoints.")
					})
				})
			})
		})
		add(buildJsonObject {
			put("name", "sysuer_get_endpoint")
			put("description", "Get full Schema 3.0.0 metadata for a specific Sysuer endpoint, including parameter location (in), format, enum options, enumDescriptions, defaults, and upstream value source (source.endpointId/field).")
			put("inputSchema", buildJsonObject {
				put("type", "object")
				put("required", buildJsonArray { add(JsonPrimitive("endpointId")) })
				put("properties", buildJsonObject {
					put("endpointId", buildJsonObject {
						put("type", "string")
						put("description", "Registered endpoint id from sysuer_list_endpoints.")
					})
				})
			})
		})
		add(buildJsonObject {
			put("name", "sysuer_call_endpoint")
			put("description", "Execute a registered Sysuer endpoint using the app's existing session and return the unified 8-field JSON envelope.")
			put("inputSchema", buildJsonObject {
				put("type", "object")
				put("required", buildJsonArray { add(JsonPrimitive("endpointId")) })
				put("properties", buildJsonObject {
					put("endpointId", buildJsonObject {
						put("type", "string")
						put("description", "Registered endpoint id from sysuer_list_endpoints.")
					})
					put("path", buildJsonObject {
						put("type", "string")
						put("description", "Optional resolved path or query string overriding the template.")
					})
					put("body", buildJsonObject {
						put("type", "string")
						put("description", "Optional request body string.")
					})
					put("requestCode", buildJsonObject {
						put("type", "integer")
						put("description", "Optional requestCode echoed in the response envelope.")
					})
					put("autoLogin", buildJsonObject {
						put("type", "boolean")
						put("description", "Whether to trigger automatic login retry on expired sessions (default true).")
					})
				})
			})
		})
	}

	private fun toolResult(id: JsonElement, text: String, isError: Boolean): JsonObject = jsonRpcResult(
		id,
		buildJsonObject {
			put("content", buildJsonArray {
				add(buildJsonObject {
					put("type", "text")
					put("text", text)
				})
			})
			put("isError", isError)
		},
	)

	private fun jsonRpcResult(id: JsonElement, result: JsonElement): JsonObject = buildJsonObject {
		put("jsonrpc", "2.0")
		put("id", id)
		put("result", result)
	}

	private fun jsonRpcError(id: JsonElement, code: Int, message: String): JsonObject = buildJsonObject {
		put("jsonrpc", "2.0")
		put("id", id)
		put("error", buildJsonObject {
			put("code", code)
			put("message", message)
		})
	}

	private fun parseQueryParam(query: String): String? {
		if (query.isEmpty()) return null
		return query.split('&')
			.mapNotNull { pair ->
				val idx = pair.indexOf('=')
				if (idx <= 0) null
				else pair.substring(0, idx) to pair.substring(idx + 1)
			}
			.firstOrNull { it.first == "system" }
			?.second
			?.let { URLDecoder.decode(it, StandardCharsets.UTF_8.name()) }
	}

	private fun readAsciiLine(input: BufferedInputStream): String? {
		val buffer = ByteArrayOutputStream()
		while (buffer.size() < MAX_HEADER_LINE_BYTES) {
			val b = input.read()
			if (b == -1) {
				return if (buffer.size() == 0) null else buffer.toString(StandardCharsets.ISO_8859_1.name())
			}
			if (b == '\n'.code) break
			if (b != '\r'.code) buffer.write(b)
		}
		return buffer.toString(StandardCharsets.ISO_8859_1.name())
	}

	private fun readExactBytes(input: BufferedInputStream, length: Int): ByteArray? {
		val data = ByteArray(length)
		var read = 0
		while (read < length) {
			val count = input.read(data, read, length - read)
			if (count == -1) return null
			read += count
		}
		return data
	}

	private fun writeHttpResponse(
		output: OutputStream,
		statusCode: Int,
		reason: String,
		body: String,
	) {
		val bodyBytes = body.toByteArray(StandardCharsets.UTF_8)
		val header = buildString {
			append("HTTP/1.1 ").append(statusCode).append(' ').append(reason).append("\r\n")
			append("Content-Type: application/json; charset=utf-8\r\n")
			append("Content-Length: ").append(bodyBytes.size).append("\r\n")
			append("Connection: close\r\n")
			append("Cache-Control: no-store\r\n")
			append("\r\n")
		}.toByteArray(StandardCharsets.ISO_8859_1)
		runCatching {
			output.write(header)
			if (bodyBytes.isNotEmpty()) output.write(bodyBytes)
			output.flush()
		}
	}
}
