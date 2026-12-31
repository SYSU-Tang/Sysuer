package com.miyuyan.sysuer.api

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.LocaleList
import android.os.Message
import androidx.appcompat.app.AppCompatDelegate
import okhttp3.Cache
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * 构造函数
 */
class HttpManager {
	/**
	 * 获取 CookieManager 管理器
	 * 
	 * @return CookieManager 管理器
	 */
	var cookieManager: CookieManager? = null // 全局 CookieManager 实例

	var handler: Handler? = null

	var referer: String? = null // Referer 头字段值

	var cookie: String? = null // Cookie 头字段值

	var authorization: String? = null // Authorization 头字段值

	var ua: String? = null // User-Agent 头字段值

	var isAuthorizationRequired: Boolean = false // 是否需要 Authorization 头字段

	var isTokenRequired: Boolean = false // 是否需要 token 头字段

	var header: MutableMap<String, String?>? = null // 自定义请求头字段

	var authorizationJar: AuthorizationJar? = null // 自定义 Authorization 头字段

	/**
	 * 获取 OkHttpClient 客户端
	 *
	 * @return OkHttpClient 客户端
	 */
	var client: OkHttpClient = sharedBaseClient.newBuilder().build()

	/**
	 * 设置请求参数
	 *
	 * @param context 请求参数对象
	 */
	fun initContext(context: Context) {
		cookieManager = CookieManager(context)
		authorizationJar = AuthorizationJar(context)
		setCache(context.cacheDir)
	}

	fun setCache(dir: File) {
		client = client.newBuilder().cache(Cache(dir, 1024 * 1024 * 10)).build()
	}

//	/**
//	 * 设置 Referer 头字段
//	 *
//	 * @param referrer Referer 头字段值
//	 */
//	fun setReferrer(referrer: String?) {
//		referer = referrer
//	}

//	/**
//	 * 设置 Cookie 头字段，优先级最高
//	 *
//	 * @param cookie Cookie 头字段值
//	 */
//	fun setCookie(cookie: String?) {
//		this.cookie = cookie
//	}

//	/**
//	 * 设置是否需要 Authorization 头字段
//	 *
//	 * @param isAuthorizationRequired 是否需要使用 Params 中的 Authorization 头字段
//	 */
//	fun setAuthorizationRequired(isAuthorizationRequired: Boolean) {
//		this.isAuthorizationRequired = isAuthorizationRequired
//	}

//	/**
//	 * 设置是否需要 token 头字段
//	 *
//	 * @param isTokenRequired 是否需要使用 Params 中的 token 头字段
//	 */
//	fun setTokenRequired(isTokenRequired: Boolean) {
//		this.isTokenRequired = isTokenRequired
//	}

//	/**
//	 * 设置 User-Agent 头字段
//	 *
//	 * @param ua User-Agent 头字段值
//	 */
//	fun setUA(ua: String?) {
//		this.ua = ua
//	}

//	/**
//	 * 设置请求目标 URL
//	 *
//	 * @param target 请求目标 URL作为Cookie的提供者
//	 */
//	fun setTarget(target: String?) {
//		this.target = target
//	}

//	/**
//	 * 设置请求头字段
//	 *
//	 * @param header 请求头字段映射
//	 */
//	fun setHeader(header: MutableMap<String?, String?>?) {
//		this.header = header
//	}

//	/**
//	 * 设置 AuthorizationJar 对象
//	 *
//	 * @param authorizationJar AuthorizationJar 对象
//	 */
//	fun setAuthorizationJar(authorizationJar: AuthorizationJar?) {
//		this.authorizationJar = authorizationJar
//	}

	/**
	 * 发送网络请求
	 * 
	 * @param request 请求对象
	 * @param what    消息标识
	 */
	fun sendRequest(request: Request, what: Int) {
		client.newCall(request).enqueue(object : Callback {
			override fun onFailure(
				call: Call,
				e: IOException,
			) {
				sendFailure()
			}

			@Throws(IOException::class)
			override fun onResponse(call: Call, response: Response) {
				handler?.sendMessage(Message().apply {
					this.what = what
					val content = response.body.string()
					obj = content
					this.data = Bundle().apply {
						putInt("code", response.code)
						putBoolean(
								"isJSON",
								response.header("Content-Type")?.contains("application/json")
									?: false
						)
						putString("data", content)
					}
				})
			}
		})
	}

	/**
	 * 发送失败消息
	 */
	fun sendFailure() {
		handler?.sendEmptyMessage(-1)
	}

	/**
	 * 获取请求构建器
	 * 
	 * @param url  请求 URL
	 * @param data 请求数据
	 * @param type 请求数据类型
	 * @return 请求构建器
	 */
	fun generateRequest(url: String, data: String? = null, type: String? = null): Request.Builder {
		val request = Request.Builder().url(url)
		val host = url.toHttpUrl().host
		if (cookie != null) request.header("Cookie", cookie ?: "")
		else if (cookieManager != null) request.header(
				"Cookie", cookieManager?.toSimpleString(host) ?: ""
		)
		if (isAuthorizationRequired && authorizationJar != null) request.header(
				"Authorization", authorizationJar?.getAuthorization(host) ?: ""
		)
		if (authorization != null) request.header("Authorization", authorization ?: "")
		if (referer != null) request.header("Referer", referer ?: "")
		if (ua != null) request.header("User-Agent", ua ?: "")
		if (data != null) request.post(
				data.toRequestBody(
						(type ?: "application/json").toMediaType()
				)
		)
		if (isTokenRequired && authorizationJar != null) request.header(
				"token", authorizationJar?.getToken(host) ?: ""
		)
		header?.forEach { [name: String, value: String?] ->
			request.header(
					name, value ?: ""
			)
		}
		if (header?.keys?.any { it.equals(HEADER_ACCEPT_LANGUAGE, ignoreCase = true) } != true) {
			resolveAcceptLanguageHeader().takeIf { it.isNotEmpty() }?.let {
				request.header(HEADER_ACCEPT_LANGUAGE, it)
			}
		}
		return request
	}

	/**
	 * 发送 POST 请求
	 *
	 * @param url  请求 URL
	 * @param data 请求 JSON 数据
	 * @param what 消息标识
	 */
	fun postRequest(url: String, data: String?, what: Int) {
		sendRequest(generateRequest(url, data).build(), what)
	}

//	/**
//	 * 生成 GET 请求构建器
//	 *
//	 * @param url 请求 URL
//	 * @return 请求构建器
//	 */
//	fun generateGetRequest(url: String): Request.Builder {
//		return generateRequest(url, null, null)
//	}
//
//	/**
//	 * 生成 POST 请求构建器
//	 *
//	 * @param url  请求 URL
//	 * @param data 请求数据
//	 * @param type 请求数据类型
//	 * @return 请求构建器
//	 */
//	fun generatePostRequest(url: String, data: String?, type: String?): Request.Builder {
//		return generateRequest(url, data, type)
//	}

//	/**
//	 * 生成 POST JSON 请求构建器
//	 *
//	 * @param url  请求 URL
//	 * @param data 请求 JSON 数据
//	 * @return 请求构建器
//	 */
//	fun generatePostRequest(url: String, data: String?): Request.Builder =
//		generateRequest(url, data, "application/json")


//	/**
//	 * 发送 POST 请求
//	 *
//	 * @param url  请求 URL
//	 * @param data 请求数据
//	 * @param type 请求数据类型
//	 * @param what 消息标识
//	 */
//	fun postRequest(url: String, data: String?, type: String?, what: Int) {
//		sendRequest(generatePostRequest(url, data, type).build(), what)
//	}
//
//	/**
//	 * 发送 GET 请求
//	 *
//	 * @param url  请求 URL
//	 * @param what 消息标识
//	 */
//	fun getRequest(url: String, what: Int) {
//		sendRequest(generateRequest(url).build(), what)
//	}
//
//	/**
//	 * 发送 DELETE 请求
//	 *
//	 * @param url  请求 URL
//	 * @param what 消息标识
//	 */
//	fun deleteRequest(url: String, what: Int) {
//		sendRequest(generateRequest(url).delete().build(), what)
//	}

//	private val requestStatus = java.util.concurrent.ConcurrentHashMap<Int, Status>()

//	/**
//	 * 获取请求状态
//	 *
//	 * @param what 消息标识
//	 * @return 请求状态
//	 */
//	fun getStatus(what: Int): Status {
//		return requestStatus[what] ?: Status.UNSTARTED
//	}
//
//	enum class Status {
//		UNSTARTED, LOADING, UNAUTHORIZED, SUCCESS, ERROR,
//	}

	companion object {
		private const val HEADER_ACCEPT_LANGUAGE = "Accept-Language"

		/**
		 * 按 RFC 9110 将语言标签列表格式化为 `Accept-Language` 请求头（自动展开主语言子标签并按权重递减）。
		 * 例如 `["zh-CN"]` -> `"zh-CN,zh;q=0.9"`；`["en-US"]` -> `"en-US,en;q=0.9"`；`["en"]` -> `"en"`。
		 */
		internal fun formatAcceptLanguage(languageTags: List<String>): String {
			val expanded = LinkedHashSet<String>()
			for (rawTag in languageTags) {
				val tag = rawTag.trim().replace('_', '-')
				if (tag.isEmpty()) continue
				expanded.add(tag)
				val base = tag.substringBefore('-')
				if (base.isNotEmpty() && base != tag) {
					expanded.add(base)
				}
			}
			val limited = expanded.take(10)
			if (limited.isEmpty()) return ""
			return limited.mapIndexed { index, tag ->
				if (index == 0) tag
				else {
					val q = (10 - index) / 10.0
					String.format(Locale.ROOT, "%s;q=%.1f", tag, q)
				}
			}.joinToString(",")
		}

		/** 获取当前应用生效语言对应的 `Accept-Language` 头（优先应用内语言，未设置时跟随系统语言）。 */
		fun resolveAcceptLanguageHeader(): String {
			val appTags = runCatching {
				val appLocales = AppCompatDelegate.getApplicationLocales()
				if (appLocales.isEmpty) emptyList()
				else appLocales.toLanguageTags().split(',')
			}.getOrDefault(emptyList())
			val tags = if (appTags.any { it.isNotBlank() }) {
				appTags
			} else {
				runCatching {
					val systemLocales = LocaleList.getDefault()
					(0 until systemLocales.size()).map { systemLocales[it].toLanguageTag() }
				}.getOrDefault(listOf(Locale.getDefault().toLanguageTag()))
			}
			return formatAcceptLanguage(tags)
		}

		/** 全局复用的语言请求头拦截器：仅在请求未显式指定 `Accept-Language` 时按当前应用语言注入。 */
		val acceptLanguageInterceptor: Interceptor = Interceptor { chain ->
			val request = chain.request()
			if (request.header(HEADER_ACCEPT_LANGUAGE) != null) {
				return@Interceptor chain.proceed(request)
			}
			val headerValue = resolveAcceptLanguageHeader()
			val finalRequest = if (headerValue.isNotEmpty()) {
				request.newBuilder().header(HEADER_ACCEPT_LANGUAGE, headerValue).build()
			} else {
				request
			}
			chain.proceed(finalRequest)
		}

		/** 全局共享底层 OkHttpClient，复用同一套 ConnectionPool、Dispatcher 线程池与语言拦截器 */
		private val sharedBaseClient: OkHttpClient by lazy {
			OkHttpClient.Builder()
				.addInterceptor(acceptLanguageInterceptor)
				.connectTimeout(30, TimeUnit.SECONDS)
				.readTimeout(30, TimeUnit.SECONDS)
				.writeTimeout(30, TimeUnit.SECONDS)
				.build()
		}
	}
}
