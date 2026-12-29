package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.api.AuthorizationManager
import com.miyuyan.sysuer.api.TargetUrl
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getJsonObject

class PortalModel(context: Context) : BaseModel(context) {
	override val authorizationManager: AuthorizationManager = AuthorizationManager(
			"portal.sysu.edu.cn", "portal.sysu.edu.cn"
	).also {
		it.setTargetUrl(TargetUrl.PORTAL, TargetUrl.PORTAL)
	}

	override fun checkResponseStatus(
		code: Int, content: String, json: JsonObject?
	): ResponseStatus {
		if (code == 302) return ResponseStatus.NEEDS_LOGIN
		json?.getJsonObject("meta")?.let { meta ->
			if (meta.getBoolean("success") == false && meta.getInteger("statusCode") == 302) {
				return ResponseStatus.NEEDS_LOGIN
			}
		}
		return super.checkResponseStatus(code, content, json)
	}
}
