package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.api.AuthorizationManager
import com.miyuyan.sysuer.api.CookieManager
import com.miyuyan.sysuer.api.HttpManager
import com.miyuyan.sysuer.api.TargetUrl
import com.miyuyan.sysuer.api.getInteger
import kotlinx.serialization.json.JsonObject

open class JwxtModel(context: Context) : BaseModel(context) {
	override val authorizationManager: AuthorizationManager =
		AuthorizationManager("jwxt.sysu.edu.cn", "jwxt-443.webvpn.sysu.edu.cn").also {
			it.setTargetUrl(TargetUrl.JWXT, TargetUrl.JWXT_WEBVPN)
		}
	override val http: HttpManager = HttpManager().apply {
		cookieManager = CookieManager(context)
		referer = "https://jwxt.sysu.edu.cn/"
	}

	override fun checkResponseStatus(
		code: Int, content: String, json: JsonObject?
	): ResponseStatus {
		return when (json?.getInteger("code")) {
			CODE_ACCOUNT_LOCKED -> ResponseStatus.ACCOUNT_LOCKED
			CODE_NEEDS_LOGIN -> ResponseStatus.NEEDS_LOGIN
			else -> super.checkResponseStatus(code, content, json)
		}
	}

	companion object {
		const val CODE_NEEDS_LOGIN = 53000007
		const val CODE_ACCOUNT_LOCKED = 53000000
	}
}
