package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.api.AuthorizationManager
import com.miyuyan.sysuer.api.CookieManager
import com.miyuyan.sysuer.api.HttpManager
import com.miyuyan.sysuer.api.TargetUrl
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getBoolean

open class NetPayModel(context: Context) : BaseModel(context) {
	override val authorizationManager: AuthorizationManager =
		AuthorizationManager("netpay.sysu.edu.cn", "netpay.sysu.edu.cn").also {
			it.setTargetUrl(TargetUrl.NETPAY, TargetUrl.NETPAY)
		}
	override val http: HttpManager = HttpManager().apply {
		cookieManager = CookieManager(context)
	}

	override fun checkResponseStatus(
		code: Int,
		content: String,
		json: JsonObject?
	): ResponseStatus {
		if (json?.getBoolean("success") == false) return ResponseStatus.NEEDS_LOGIN
		return super.checkResponseStatus(code, content, json)
	}
}
