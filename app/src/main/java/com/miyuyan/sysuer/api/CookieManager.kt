package com.miyuyan.sysuer.api

import android.content.Context
import com.miyuyan.sysuer.model.KetangpaiModel
import com.miyuyan.sysuer.preference.CookiePreference
import okhttp3.Cookie
import java.net.HttpCookie
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.stream.Collectors

class CookieManager(context: Context) {
	private val appContext = context.applicationContext
	private val cookiePreference = CookiePreference(context)

	fun get(host: String?): MutableSet<String> = cookiePreference.get(host)

	fun get(host: String?, cookieName: String?) =
		cookiePreference.get(host).firstOrNull { it.startsWith("$cookieName=") }?.let {
			HttpCookie.parse(it)[0].value
		}

	fun toString(host: String?): String = get(host).joinToString(separator = ";")

	fun toSimpleString(host: String?): String = get(host).stream().map { c: String ->
		c.split(";".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0]
	}.collect(Collectors.joining(";"))

	fun set(host: String?, cookieSet: Set<String?>) {
		cookiePreference.set(
			host,
			cookieSet.filterNotNull().filter { !it.startsWith("rememberMe=") }.toSet()
		)
	}

	fun clear(host: String?) {
		cookiePreference.remove(host)
	}

	fun add(host: String?, cookie: Cookie) {
		if ("rememberMe" != cookie.name) {
			get(host).let {
				it.forEach { o ->
					val c = HttpCookie.parse(o)[0]
					if (c.name == cookie.name) it.remove(o)
				}
				it.add("$cookie")
				set(host, it)
			}
		}
	}

	fun add(host: String, cookie: String) {
		val parts: Array<String?> = cookie.split("=").dropLastWhile { it.isEmpty() }.toTypedArray()
		if ("rememberMe" != parts[0]) add(
			host, Cookie.Builder().domain(host).name(parts[0]!!).value(parts[1]!!).build()
		)
	}

	fun remove(host: String?, cookieName: String?) {
		val cookieSet = get(host)
		for (o in cookieSet) {
			val c = HttpCookie.parse(o)[0]
			if (c.name == cookieName) cookieSet.remove(o)
		}
		set(host, cookieSet)
	}

	private fun getKetangpaiToken(): String {
		val authJar = AuthorizationJar(appContext)
		return authJar.getToken(KetangpaiModel.API_HOST)
			.ifBlank { authJar.getToken(KetangpaiModel.LEGACY_HOST) }
			.trim()
	}

	/** 判断本机是否保存有与 [pageUrl] 域名（含 CAS `service` 目标域名）匹配的 Cookie 或课堂派 Token */
	fun hasCookiesForUrl(pageUrl: String): Boolean {
		val all = cookiePreference.getAll()
		val hasKtpToken = getKetangpaiToken().isNotEmpty()
		if (extractMatchingHosts(pageUrl, all.keys, hasKtpToken).isNotEmpty()) return true
		val host = extractHost(pageUrl) ?: return false
		return hasKtpToken && isKetangpaiHost(host)
	}

	/** 仅将与 [pageUrl] 域名（含 CAS `service` 目标域名）匹配的本机 Cookie 同步到系统 WebView */
	fun syncForUrlToWebView(pageUrl: String): Pair<Int, Int> {
		val all = cookiePreference.getAll()
		val ktpToken = getKetangpaiToken()
		val matchedHosts = extractMatchingHosts(pageUrl, all.keys, ktpToken.isNotEmpty())
		val webCm = android.webkit.CookieManager.getInstance()
		webCm.setAcceptCookie(true)
		var hostCount = 0
		var cookieCount = 0
		matchedHosts.forEach { host ->
			val cookies = all[host].orEmpty()
			if (cookies.isNotEmpty()) {
				val targetUrl = normalizeWebViewCookieUrl(host)
				hostCount++
				cookies.forEach { rawCookie ->
					val prepared = prepareCookieForWebView(rawCookie)
					if (prepared != null) {
						webCm.setCookie(targetUrl, prepared)
						cookieCount++
					}
				}
			}
		}
		val host = extractHost(pageUrl)
		val serviceHost = extractCasServiceUrl(pageUrl)?.let { extractHost(it) }
		val matchKtp = (host != null && isKetangpaiHost(host)) ||
			(serviceHost != null && isKetangpaiHost(serviceHost))
		if (ktpToken.isNotEmpty() && matchKtp) {
			webCm.setCookie(
				"https://www.ketangpai.com/",
				"token=$ktpToken; Domain=.ketangpai.com; Path=/; Secure",
			)
			hostCount++
			cookieCount++
		}
		if (cookieCount > 0) webCm.flush()
		return hostCount to cookieCount
	}

	/** 将指定 hosts 的本机 Cookie 同步到系统 WebView CookieManager，返回 (站点数, Cookie 条数) */
	fun syncHostsToWebView(hosts: Collection<String>): Pair<Int, Int> {
		val webCm = android.webkit.CookieManager.getInstance()
		webCm.setAcceptCookie(true)
		var hostCount = 0
		var cookieCount = 0
		hosts.distinct().forEach { rawHost ->
			val host = rawHost.trim()
			if (host.isEmpty()) return@forEach
			val cookies = get(host)
			if (cookies.isNotEmpty()) {
				val targetUrl = normalizeWebViewCookieUrl(host)
				hostCount++
				cookies.forEach { rawCookie ->
					val prepared = prepareCookieForWebView(rawCookie)
					if (prepared != null) {
						webCm.setCookie(targetUrl, prepared)
						cookieCount++
					}
				}
			}
		}
		if (cookieCount > 0) webCm.flush()
		return hostCount to cookieCount
	}

	/** 将本机保存的全部站点 Cookie（含课堂派 Token）同步到系统 WebView CookieManager，返回 (站点数, Cookie 条数) */
	fun syncAllToWebView(): Pair<Int, Int> {
		val webCm = android.webkit.CookieManager.getInstance()
		webCm.setAcceptCookie(true)
		val all = cookiePreference.getAll()
		var hostCount = 0
		var cookieCount = 0
		all.forEach { [host, cookies] ->
			if (cookies.isNotEmpty()) {
				val targetUrl = normalizeWebViewCookieUrl(host)
				hostCount++
				cookies.forEach { rawCookie ->
					val prepared = prepareCookieForWebView(rawCookie)
					if (prepared != null) {
						webCm.setCookie(targetUrl, prepared)
						cookieCount++
					}
				}
			}
		}
		val ktpToken = getKetangpaiToken()
		if (ktpToken.isNotEmpty()) {
			webCm.setCookie(
				"https://www.ketangpai.com/",
				"token=$ktpToken; Domain=.ketangpai.com; Path=/; Secure",
			)
			hostCount++
			cookieCount++
		}
		if (cookieCount > 0) webCm.flush()
		return hostCount to cookieCount
	}

	companion object {
		@Volatile
		private var INSTANCE: CookieManager? = null
		fun getInstance(context: Context): CookieManager =
			INSTANCE ?: synchronized(CookieManager::class.java) {
				INSTANCE ?: CookieManager(context.applicationContext).also { INSTANCE = it }
			}

		private fun isKetangpaiHost(host: String): Boolean {
			val clean = host.lowercase().trimStart('.')
			return clean == "ketangpai.com" || clean.endsWith(".ketangpai.com")
		}

		internal fun extractHost(url: String): String? = runCatching {
			val trimmed = url.trim()
			if (!trimmed.startsWith("http://", ignoreCase = true) &&
				!trimmed.startsWith("https://", ignoreCase = true)
			) {
				return null
			}
			URI(trimmed).host?.lowercase()?.takeIf { it.isNotBlank() }
		}.getOrNull()

		/** 从 CAS 登录 URL 的 `service` 查询参数中提取目标回调地址 */
		internal fun extractCasServiceUrl(pageUrl: String): String? = runCatching {
			val query = URI(pageUrl.trim()).rawQuery ?: return null
			val rawService = query.split('&')
				.firstOrNull { it.startsWith("service=") }
				?.substringAfter("service=")
				?.takeIf { it.isNotBlank() }
				?: return null
			URLDecoder.decode(rawService, StandardCharsets.UTF_8.name())
				.takeIf { it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true) }
		}.getOrNull()

		/** 判断 URL 是否为常见登录界面（支持 CAS、LMS、雨课堂、课堂派与通用 `/login` 路由） */
		internal fun isLoginPageUrl(url: String): Boolean {
			val lower = url.trim().lowercase()
			if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
			val host = extractHost(url) ?: return false
			if (host == "cas.sysu.edu.cn" || host == "cas-443.webvpn.sysu.edu.cn") {
				return true
			}
			val uri = runCatching { URI(url.trim()) }.getOrNull()
			val path = uri?.path?.lowercase().orEmpty()
			val fragment = uri?.fragment?.lowercase().orEmpty()
			val query = uri?.rawQuery?.lowercase().orEmpty()
			val loginPathPattern = Regex("""(^|/)(login|signin|sign-in|cas/login|auth/login)(\b|/|\.|$)""")
			if (loginPathPattern.containsMatchIn(path)) return true
			if (loginPathPattern.containsMatchIn(fragment)) return true
			if (host.endsWith("yuketang.cn") && (path.contains("web") && query.contains("next="))) return true
			return false
		}

		/** 返回与 [pageUrl]（及 CAS `service` 目标域名）匹配的本地 Cookie 存储 host 列表 */
		internal fun extractMatchingHosts(
			pageUrl: String,
			storedHosts: Collection<String>,
			@Suppress("UNUSED_PARAMETER") hasKetangpaiToken: Boolean = false,
		): List<String> {
			val targetHosts = buildSet {
				extractHost(pageUrl)?.let { add(it) }
				extractCasServiceUrl(pageUrl)?.let { extractHost(it) }?.let { add(it) }
			}
			if (targetHosts.isEmpty()) return emptyList()
			return storedHosts.filter { rawStored ->
				val stored = rawStored.trim().lowercase().removePrefix("https://").removePrefix("http://").trimStart('.').trimEnd('/')
				if (stored.isEmpty()) return@filter false
				targetHosts.any { target ->
					target == stored || target.endsWith(".$stored") || stored.endsWith(".$target")
				}
			}.distinct()
		}

		/** 将裸域名规范化为带 https:// 与尾斜杠的 URL，避免 WebView 静默丢弃 Secure Cookie */
		internal fun normalizeWebViewCookieUrl(rawHost: String): String {
			val trimmed = rawHost.trim()
			if (trimmed.startsWith("https://", ignoreCase = true) ||
				trimmed.startsWith("http://", ignoreCase = true)
			) {
				return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
			}
			val cleanHost = trimmed.trimStart('.').trimEnd('/')
			return "https://$cleanHost/"
		}

		/** 为 WebView CookieManager 规范化 Cookie 属性（补齐 Path=/，过滤空值） */
		internal fun prepareCookieForWebView(rawCookie: String): String? {
			val trimmed = rawCookie.trim()
			if (trimmed.isEmpty() || !trimmed.contains('=')) return null
			val hasPath = trimmed.split(';').any { part ->
				part.trim().startsWith("path=", ignoreCase = true)
			}
			return if (hasPath) trimmed else "$trimmed; Path=/"
		}
	}
}
