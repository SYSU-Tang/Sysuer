package com.miyuyan.sysuer.api

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

open class AndroidCookieJar : CookieJar {
	// 惰性初始化：避免在构造 OkHttpClient/LoginManager 时提前触发 Chromium WebView 加载
	private val webCookieManager: android.webkit.CookieManager by lazy {
		android.webkit.CookieManager.getInstance().apply {
			setAcceptCookie(true)
		}
	}
	
	override fun loadForRequest(url: HttpUrl): List<Cookie> {
		val cookieString = webCookieManager.getCookie("$url")
		return if (cookieString.isNullOrEmpty()) emptyList()
		else cookieString.split(";").map { it.trim() }.mapNotNull { Cookie.parse(url, it) }
	}
	
	override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
		cookies.forEach { cookie ->
			webCookieManager.setCookie(url.host, "$cookie", null)
		}
		webCookieManager.flush()
	}
}