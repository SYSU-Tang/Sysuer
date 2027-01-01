package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.api.AuthorizationJar
import com.miyuyan.sysuer.api.AuthorizationManager
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.CookieManager
import com.miyuyan.sysuer.api.HttpManager
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.api.TargetUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.cert.CertPathValidatorException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * 独立实现的统一校园系统请求/响应客户端（不依赖 [BaseModel] 及其任何子类）。
 *
 * 自行管理全部 13 个系统的 [HttpManager] / [AuthorizationManager] / Cookie / Token / WebVPN
 * 切换与自动登录重试，并统一输出标准 JSON 信封 [SysuerCliResponse]：
 * `{ ok, status, httpCode, code, message, data, system, requestCode }`
 */
class SysuerCli(context: Context) {
	private val appContext: Context = context.applicationContext ?: context
	private val contextUtil: ContextUtil = ContextUtil(appContext)
	private val sessions = ConcurrentHashMap<SysuerSystem, SystemSession>()
	private val loginInFlight = ConcurrentHashMap<SysuerSystem, AtomicBoolean>()
	private val externalHttp: HttpManager by lazy {
		HttpManager().apply {
			setCache(appContext.cacheDir)
		}
	}

	/** 单个系统的独立会话配置（不复用任何 `*Model` 类）。 */
	private class SystemSession(
		val authorizationManager: AuthorizationManager,
		val http: HttpManager,
	) {
		val host: String get() = authorizationManager.host
		val targetUrl: String? get() = authorizationManager.targetUrl
		val cookie: String get() = http.cookieManager?.toSimpleString(host) ?: ""
		val token: String get() = http.authorizationJar?.getToken(host) ?: ""
		val authorization: String get() = http.authorizationJar?.getAuthorization(host) ?: ""
	}

	private fun session(system: SysuerSystem): SystemSession =
		sessions[system] ?: synchronized(sessions) {
			sessions[system] ?: createSession(system).also { sessions[system] = it }
		}

	private fun createSession(system: SysuerSystem): SystemSession {
		val auth = when (system) {
			SysuerSystem.JWXT -> AuthorizationManager(
					"jwxt.sysu.edu.cn",
					"jwxt-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.JWXT, TargetUrl.JWXT_WEBVPN)
			}

			SysuerSystem.XGXT -> AuthorizationManager(
					"xgxt.sysu.edu.cn",
					"xgxt-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.XGXT, TargetUrl.XGXT_WEBVPN)
			}

			SysuerSystem.PORTAL -> AuthorizationManager(
					"portal.sysu.edu.cn",
					"portal.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.PORTAL, TargetUrl.PORTAL)
			}

			SysuerSystem.IPORTAL -> AuthorizationManager(
					"iportal.sysu.edu.cn",
					"iportal-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.NEWS, TargetUrl.NEWS_WEBVPN)
			}

			SysuerSystem.PAY -> AuthorizationManager("pay.sysu.edu.cn", "pay.sysu.edu.cn").also {
				it.setTargetUrl(TargetUrl.PAY, TargetUrl.PAY)
			}

			SysuerSystem.NETPAY -> AuthorizationManager(
					"netpay.sysu.edu.cn",
					"netpay.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.NETPAY, TargetUrl.NETPAY)
			}

			SysuerSystem.ZHNY -> AuthorizationManager("zhny.sysu.edu.cn", "zhny.sysu.edu.cn").also {
				it.setTargetUrl(TargetUrl.ZHNY, TargetUrl.ZHNY)
			}

			SysuerSystem.GYM -> AuthorizationManager(
					"gym.sysu.edu.cn",
					"gym-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.GYM, TargetUrl.GYM_WEBVPN)
			}

			SysuerSystem.LMS -> AuthorizationManager("lms.sysu.edu.cn").also {
				it.setTargetUrl(TargetUrl.LMS)
			}

			SysuerSystem.PJXT -> AuthorizationManager(
					"pjxt.sysu.edu.cn",
					"pjxt-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.PJXT, TargetUrl.PJXT_WEBVPN)
			}

			SysuerSystem.TICE -> AuthorizationManager(
					"tice.sysu.edu.cn",
					"tice-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.TICE, TargetUrl.TICE_WEBVPN)
			}

			SysuerSystem.XINFANG -> AuthorizationManager(
					"xinfang.sysu.edu.cn",
					"xinfang-443.webvpn.sysu.edu.cn"
			).also {
				it.setTargetUrl(TargetUrl.XINFANG, TargetUrl.XINFANG_WEBVPN)
			}

			SysuerSystem.YUKETANG -> AuthorizationManager(
					"www.yuketang.cn",
					"www.yuketang.cn"
			).apply {
				setTargetUrl(TargetHost.YU_KE_TANG, TargetHost.YU_KE_TANG)
			}
		}

		val http = HttpManager().apply {
			cookieManager = CookieManager(appContext)
			setCache(appContext.cacheDir)
			when (system) {
				SysuerSystem.JWXT -> {
					referer = "https://jwxt.sysu.edu.cn/"
				}

				SysuerSystem.IPORTAL -> {
					authorizationJar = AuthorizationJar(appContext)
					isAuthorizationRequired = true
					header = mutableMapOf("clientid" to "sysuer")
				}

				SysuerSystem.PAY -> {
					referer = "https://pay.sysu.edu.cn/"
					authorizationJar = AuthorizationJar(appContext)
					isTokenRequired = true
				}

				SysuerSystem.NETPAY -> Unit

				SysuerSystem.ZHNY -> {
					authorizationJar = AuthorizationJar(appContext)
					isAuthorizationRequired = true
				}

				SysuerSystem.GYM -> {
					ua =
						"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36 Edg/143.0.0.0"
					authorizationJar = AuthorizationJar(appContext)
					isAuthorizationRequired = true
					header = mutableMapOf(
							"Accept" to "application/json, text/plain, */*",
							"Origin" to "https://gym.sysu.edu.cn",
					)
				}

				SysuerSystem.LMS -> {
					initContext(appContext)
				}

				else -> Unit
			}
		}

		return SystemSession(auth, http)
	}

	/** 获取目标系统当前活跃 Host（会根据校园网可达性自动切换 WebVPN）。 */
	fun currentHost(system: SysuerSystem): String = session(system).host

	/** 获取目标系统当前令牌（如 `pay` / `zhny` / `lms` / `gym` / `iportal`）。 */
	fun currentToken(system: SysuerSystem): String = session(system).token

	/**
	 * 基于目标系统当前 Host 与请求头构造相对路径请求。
	 */
	fun buildRequest(
		system: SysuerSystem,
		path: String,
		data: String? = null,
		type: String? = null,
		method: String? = null,
	): Request {
		val target = session(system)
		val normalizedPath = path.trimStart('/')
		val builder = target.http.generateRequest(
				"https://${target.host}/$normalizedPath", data, type
		)
		if (!method.isNullOrBlank() && method.equals("GET", ignoreCase = true) && data == null) {
			builder.get()
		}
		return builder.build()
	}

	/**
	 * 基于目标系统请求头构造完整 URL 请求。
	 */
	fun buildUrlRequest(
		system: SysuerSystem,
		url: String,
		data: String? = null,
		type: String? = null,
	): Request = session(system).http.generateRequest(url, data, type).build()

	/**
	 * 按目标系统最新 Host、Cookie、Token 与 Authorization 刷新请求。
	 */
	private fun refreshRequest(system: SysuerSystem, request: Request): Request {
		val target = session(system)
		val builder = request.newBuilder().url(request.url.newBuilder().host(target.host).build())
			.header("Cookie", target.cookie)
		if (target.http.isTokenRequired) builder.header("token", target.token)
		if (target.http.isAuthorizationRequired) builder.header(
				"Authorization",
				target.authorization
		)
		return builder.build()
	}

	/**
	 * 解析 OkHttp [Response] 为统一 [SysuerCliResponse]。
	 */
	fun parseHttpResponse(
		system: SysuerSystem,
		response: Response,
		requestCode: Int = 0,
	): SysuerCliResponse {
		val target = session(system)
		val content = response.body.string()
		val isJsonContentType =
			response.header("Content-Type")?.contains("application/json", ignoreCase = true) == true
		return SysuerCliFormatter.parseResponse(
				system = system,
				httpCode = response.code,
				content = content,
				isJsonContentType = isJsonContentType,
				requestCode = requestCode,
				isAuthorized = { target.authorizationManager.isAuthorized(it) },
				isAccessible = { target.authorizationManager.isAccessible(it) },
		)
	}

	/**
	 * 将任意 [JsonObject] 包装为统一 [SysuerCliResponse]。
	 */
	fun formatJsonObject(
		system: SysuerSystem,
		json: JsonObject,
		httpCode: Int = 200,
		requestCode: Int = 0,
	): SysuerCliResponse = SysuerCliFormatter.fromJsonObject(
			system = system,
			json = json,
			httpCode = httpCode,
			requestCode = requestCode,
	)

	/**
	 * 同步执行请求并直接返回统一 [SysuerCliResponse]（不触发自动登录）。
	 * 遇到校园网直连不可达（DNS 解析失败/连接超时/证书校验失败）且存在 WebVPN 备用地址时，
	 * 自动切换至 WebVPN Host 并标记 [SysuerCliStatus.NEEDS_CAMPUS_NETWORK]。
	 */
	private data class ExecuteResult(
		val response: SysuerCliResponse,
		val switchedToWebVpn: Boolean,
		val error: Throwable? = null,
	)

	private fun executeSyncInternal(
		system: SysuerSystem,
		request: Request,
		requestCode: Int = 0,
	): ExecuteResult = try {
		session(system).http.client.newCall(request).execute().use { response ->
			ExecuteResult(parseHttpResponse(system, response, requestCode), false, null)
		}
	} catch (e: IOException) {
		val switched = handleNetworkFailure(system, e)
		val base = SysuerCliFormatter.fromFailure(system, e, requestCode)
		ExecuteResult(
			if (switched) base.copy(status = SysuerCliStatus.NEEDS_CAMPUS_NETWORK) else base,
			switched,
			e,
		)
	}

	fun executeSync(
		system: SysuerSystem,
		request: Request,
		requestCode: Int = 0,
	): SysuerCliResponse = executeSyncInternal(system, request, requestCode).response

	fun executeSync(
		system: SysuerSystem,
		path: String,
		data: String? = null,
		type: String? = null,
		requestCode: Int = 0,
	): SysuerCliResponse = executeSync(system, buildRequest(system, path, data, type), requestCode)

	/**
	 * 在 IO 线程挂起执行请求并返回统一 [SysuerCliResponse]（不触发自动登录）。
	 */
	suspend fun execute(
		system: SysuerSystem,
		request: Request,
		requestCode: Int = 0,
	): SysuerCliResponse = withContext(Dispatchers.IO) {
		executeSync(system, request, requestCode)
	}

	suspend fun execute(
		system: SysuerSystem,
		path: String,
		data: String? = null,
		type: String? = null,
		requestCode: Int = 0,
	): SysuerCliResponse = execute(system, buildRequest(system, path, data, type), requestCode)

	/**
	 * 执行无需校内登录会话的公开外部端点（`system = "external"`），返回统一 8 字段信封。
	 */
	suspend fun executeExternal(
		url: String,
		body: String? = null,
		contentType: String? = null,
		method: String? = null,
		requestCode: Int = 0,
	): SysuerCliResponse = withContext(Dispatchers.IO) {
		var lastError: IOException? = null
		for (attempt in 0..1) {
			try {
				val builder = externalHttp.generateRequest(url, body, contentType)
				if (!method.isNullOrBlank() && method.equals("GET", ignoreCase = true) && body == null) {
					builder.get()
				}
				return@withContext externalHttp.client.newCall(builder.build()).execute().use { response ->
					val content = response.body.string()
					val parsed = runCatching { com.miyuyan.sysuer.api.SysuerJson.parseToJsonElement(content) }.getOrNull()
					val wrapped = when (parsed) {
						is JsonObject -> parsed
						is JsonArray -> buildJsonObject { put("data", parsed) }
						else -> null
					}
					val ok = response.isSuccessful
					SysuerCliResponse(
						ok = ok,
						status = if (ok) SysuerCliStatus.NORMAL else SysuerCliStatus.HTTP_ERROR,
						httpCode = response.code,
						code = wrapped?.get("code")?.let { (it as? JsonPrimitive)?.content?.toIntOrNull() }
							?: response.code,
						message = if (ok) "" else "HTTP ${response.code}",
						data = parsed ?: if (content.isNotEmpty()) JsonPrimitive(content) else JsonNull,
						system = "external",
						requestCode = requestCode,
					)
				}
			} catch (e: IOException) {
				lastError = e
				if (attempt == 0 && isTransientConnectionAbort(e)) {
					externalHttp.client.connectionPool.evictAll()
					continue
				}
				break
			}
		}
		SysuerCliResponse(
			ok = false,
			status = SysuerCliStatus.NETWORK_ERROR,
			httpCode = 0,
			code = null,
			message = lastError?.message.orEmpty(),
			data = JsonNull,
			system = "external",
			requestCode = requestCode,
		)
	}

	/**
	 * 挂起执行请求，并在遇到 `NEEDS_LOGIN` 或 `NEEDS_CAMPUS_NETWORK` 时独立完成登录/WebVPN 切换后自动重试。
	 */
	suspend fun executeAndWait(
		system: SysuerSystem,
		path: String,
		data: String? = null,
		type: String? = null,
		requestCode: Int = 0,
		maxRetries: Int = 3,
	): SysuerCliResponse = executeAndWait(
			system = system,
			request = buildRequest(system, path, data, type),
			requestCode = requestCode,
			maxRetries = maxRetries,
	)

	suspend fun executeAndWait(
		system: SysuerSystem,
		request: Request,
		requestCode: Int = 0,
		maxRetries: Int = 3,
	): SysuerCliResponse {
		var currentRequest = request
		var attempt = 0
		var fallbackAttempted = false
		var abortRetried = false
		while (true) {
			val result = withContext(Dispatchers.IO) {
				executeSyncInternal(system, currentRequest, requestCode)
			}
			val response = result.response
			if (
				!abortRetried &&
				attempt < maxRetries &&
				response.status == SysuerCliStatus.NETWORK_ERROR &&
				result.error != null &&
				isTransientConnectionAbort(result.error)
			) {
				// 后台切换/休眠/网络抖动导致的连接中止（如 Software caused connection abort），清空连接池后重试一次
				abortRetried = true
				session(system).http.client.connectionPool.evictAll()
				currentRequest = refreshRequest(system, currentRequest)
				attempt++
				continue
			}
			if (shouldRevertWebVpnFallback(fallbackAttempted, response.status)) {
				revertWebVpnFallback(session(system).authorizationManager)
				return response
			}
			if (attempt >= maxRetries) {
				if (result.switchedToWebVpn) {
					revertWebVpnFallback(session(system).authorizationManager)
				}
				return response
			}
			when (response.status) {
				SysuerCliStatus.NEEDS_CAMPUS_NETWORK -> {
					if (result.switchedToWebVpn) {
						fallbackAttempted = true
					} else {
						session(system).authorizationManager.isAccessible = false
					}
					currentRequest = refreshRequest(system, currentRequest)
					attempt++
				}

				SysuerCliStatus.NEEDS_LOGIN -> {
					val targetUrl = session(system).targetUrl ?: return response
					val loggedIn = awaitLogin(system, targetUrl)
					if (!loggedIn) return response
					currentRequest = refreshRequest(system, currentRequest)
					attempt++
				}

				else -> return response
			}
		}
	}

	/**
	 * 异步发起请求并在回调中返回统一 [SysuerCliResponse]。
	 */
	fun enqueue(
		system: SysuerSystem,
		request: Request,
		requestCode: Int = 0,
		onResult: (SysuerCliResponse) -> Unit,
	) {
		session(system).http.client.newCall(request).enqueue(object : Callback {
			override fun onFailure(call: Call, e: IOException) {
				val switched = handleNetworkFailure(system, e)
				val base = SysuerCliFormatter.fromFailure(system, e, requestCode)
				onResult(if (switched) base.copy(status = SysuerCliStatus.NEEDS_CAMPUS_NETWORK) else base)
			}

			override fun onResponse(call: Call, response: Response) {
				response.use { res ->
					onResult(parseHttpResponse(system, res, requestCode))
				}
			}
		})
	}

	fun enqueue(
		system: SysuerSystem,
		path: String,
		data: String? = null,
		type: String? = null,
		requestCode: Int = 0,
		onResult: (SysuerCliResponse) -> Unit,
	) = enqueue(system, buildRequest(system, path, data, type), requestCode, onResult)

	/**
	 * 释放全部独立会话与登录订阅资源。
	 */
	fun dispose() {
		sessions.clear()
		loginInFlight.clear()
		contextUtil.dispose()
	}

	private suspend fun awaitLogin(system: SysuerSystem, targetUrl: String): Boolean {
		val flag = loginInFlight.getOrPut(system) { AtomicBoolean(false) }
		if (!flag.compareAndSet(false, true)) return false
		return suspendCancellableCoroutine { cont ->
			contextUtil.login(targetUrl) {
				flag.set(false)
				if (cont.isActive) cont.resume(true)
			}
			cont.invokeOnCancellation {
				flag.set(false)
			}
		}
	}

	private fun handleNetworkFailure(system: SysuerSystem, error: Throwable): Boolean {
		if (!shouldFallbackToWebVpn(error)) return false
		return trySwitchToWebVpn(session(system).authorizationManager)
	}

	companion object {
		/** 判断异常是否表明直连校内域名不可达，应尝试切换至 WebVPN 备用地址。 */
		internal fun shouldFallbackToWebVpn(error: Throwable): Boolean {
			var cause: Throwable? = error
			while (cause != null) {
				if (
					cause is CertPathValidatorException ||
					cause is UnknownHostException ||
					cause is ConnectException ||
					cause is SocketTimeoutException
				) {
					return true
				}
				cause = cause.cause
			}
			return false
		}

		/** 若当前为直连模式且存在不同的 WebVPN 备用 Host，则切换并返回 true。 */
		internal fun trySwitchToWebVpn(auth: AuthorizationManager): Boolean {
			if (!auth.isAccessible) return false
			val previousHost = auth.host
			auth.isAccessible = false
			if (auth.host == previousHost) {
				auth.isAccessible = true
				return false
			}
			return true
		}

		/** 若自动切换至 WebVPN 后重试仍为网络/DNS 错误，则应回滚为直连模式，避免误判后锁死在 WebVPN。 */
		internal fun shouldRevertWebVpnFallback(
			fallbackAttempted: Boolean,
			retryStatus: SysuerCliStatus,
		): Boolean = fallbackAttempted && retryStatus == SysuerCliStatus.NETWORK_ERROR

		/** 判断是否为后台/休眠/连接池复用导致的瞬时连接中止（清空连接池重试即可恢复，不应切 WebVPN）。 */
		internal fun isTransientConnectionAbort(error: Throwable): Boolean {
			var cause: Throwable? = error
			while (cause != null) {
				if (cause is EOFException) return true
				if (cause is SocketException) {
					val msg = cause.message.orEmpty()
					if (
						msg.contains("connection abort", ignoreCase = true) ||
						msg.contains("connection reset", ignoreCase = true) ||
						msg.contains("broken pipe", ignoreCase = true)
					) {
						return true
					}
				}
				cause = cause.cause
			}
			return false
		}

		/** 将因自动回退而切换至 WebVPN 的 [AuthorizationManager] 恢复为直连模式。 */
		internal fun revertWebVpnFallback(auth: AuthorizationManager) {
			auth.isAccessible = true
		}
	}
}
