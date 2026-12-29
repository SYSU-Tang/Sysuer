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
import kotlinx.serialization.json.JsonObject
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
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

				SysuerSystem.NETPAY -> {
					header = mutableMapOf(
							"accept-language" to "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7"
					)
				}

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
	 */
	fun executeSync(
		system: SysuerSystem,
		request: Request,
		requestCode: Int = 0,
	): SysuerCliResponse = try {
		session(system).http.client.newCall(request).execute().use { response ->
			parseHttpResponse(system, response, requestCode)
		}
	} catch (e: IOException) {
		if (hasCertPathError(e)) {
			session(system).authorizationManager.isAccessible = false
		}
		SysuerCliFormatter.fromFailure(system, e, requestCode)
	}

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
	 * 挂起执行请求，并在遇到 `NEEDS_LOGIN` 或 `NEEDS_CAMPUS_NETWORK` 时独立完成登录/WebVPN 切换后自动重试。
	 */
	suspend fun executeAndWait(
		system: SysuerSystem,
		path: String,
		data: String? = null,
		type: String? = null,
		requestCode: Int = 0,
		maxRetries: Int = 2,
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
		maxRetries: Int = 2,
	): SysuerCliResponse {
		var currentRequest = request
		var attempt = 0
		while (true) {
			val response = execute(system, currentRequest, requestCode)
			if (attempt >= maxRetries) return response
			when (response.status) {
				SysuerCliStatus.NEEDS_CAMPUS_NETWORK -> {
					session(system).authorizationManager.isAccessible = false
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
				if (hasCertPathError(e)) {
					session(system).authorizationManager.isAccessible = false
				}
				onResult(SysuerCliFormatter.fromFailure(system, e, requestCode))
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

	private fun hasCertPathError(error: Throwable): Boolean {
		var cause: Throwable? = error
		while (cause != null) {
			if (cause is CertPathValidatorException) return true
			cause = cause.cause
		}
		return false
	}
}
