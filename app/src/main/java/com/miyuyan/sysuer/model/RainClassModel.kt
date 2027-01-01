package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.api.AuthorizationManager
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.view.UiState
import kotlinx.serialization.json.JsonObject

class RainClassModel(
	context: Context,
	private val onLoginRequired: ((requestCode: Int) -> Unit)? = null,
) : BaseModel(context) {
	override val authorizationManager: AuthorizationManager =
		AuthorizationManager("www.yuketang.cn", "www.yuketang.cn").apply {
			setTargetUrl(TargetHost.YU_KE_TANG, TargetHost.YU_KE_TANG)
		}

	override fun checkResponseStatus(
		code: Int, content: String, json: JsonObject?
	): ResponseStatus {
		if (code == 401) return ResponseStatus.NEEDS_LOGIN
		return super.checkResponseStatus(code, content, json)
	}

	/**
	 * 雨课堂仅支持扫码登录，不走统一身份认证密码登录。
	 * 遇到 401/302 时停止自动重试、通知 ViewModel 跳转到「我的」扫码页，
	 * 并向消息流派发未登录响应以免 [executeAndWait] 无限挂起。
	 */
	override fun triggerLoginAndPendingRetry(job: RequestJob) {
		updateUiState(job.requestCode, UiState.Error)
		emitMessage(job.requestCode, jsonObjectOf("errcode" to UNAUTHORIZED_ERRCODE))
		onLoginRequired?.invoke(job.requestCode)
	}

	companion object {
		const val UNAUTHORIZED_ERRCODE: Int = 401002
	}
}
