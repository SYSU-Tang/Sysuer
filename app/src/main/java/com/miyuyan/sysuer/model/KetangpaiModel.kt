package com.miyuyan.sysuer.model

import android.content.Context
import com.miyuyan.sysuer.api.AuthorizationJar
import com.miyuyan.sysuer.api.AuthorizationManager
import com.miyuyan.sysuer.api.HttpManager
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.view.UiState
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * 课堂派（openapiv5.ketangpai.com）网络模型。
 *
 * 鉴权协议（由前端 `app.c575fc6a.js` 提取并实测验证）：
 * - Base URL: `https://openapiv5.ketangpai.com/`
 * - Header: `token: <token>`（无需 Cookie）
 * - Body: JSON POST，自动携带 `reqtimestamp`（毫秒时间戳）
 * - 成功: `status == 1`；过期/未登录: `code == 20003` 或 `message` 包含「未登录」/「过期」
 */
class KetangpaiModel(
	context: Context,
	private val onLoginRequired: ((requestCode: Int) -> Unit)? = null,
) : BaseModel(context) {
	override val authorizationManager: AuthorizationManager =
		AuthorizationManager(API_HOST, API_HOST).apply {
			setTargetUrl(TargetHost.KE_TANG_PIE, TargetHost.KE_TANG_PIE)
		}

	override val http: HttpManager by lazy {
		HttpManager().apply {
			authorizationJar = AuthorizationJar(context.applicationContext)
			isTokenRequired = true
			setCache(context.cacheDir)
		}
	}

	/** 发起携带 `reqtimestamp` 与 `token` 的 JSON POST 请求 */
	fun enqueuePost(
		path: String,
		body: JsonObject = jsonObjectOf(),
		code: Int,
	): RequestJob {
		val normalizedPath = path.trimStart('/')
		val payload = body.withPut("reqtimestamp", System.currentTimeMillis()).toString()
		val request = http.generateRequest(
			"https://$API_HOST/$normalizedPath",
			payload,
			"application/json",
		).build()
		return enqueueRequest(request, code)
	}

	/** 发起 multipart/form-data 文件上传请求（携带 `token` 头，表单字段默认为 `file`） */
	fun enqueueMultipartUpload(
		path: String,
		fileName: String,
		bytes: ByteArray,
		mimeType: String = "application/octet-stream",
		fieldName: String = "file",
		code: Int,
	): RequestJob {
		val normalizedPath = path.trimStart('/')
		val safeMime = mimeType.ifBlank { "application/octet-stream" }.toMediaTypeOrNull()
		val fileBody = bytes.toRequestBody(safeMime)
		val multipartBody = MultipartBody.Builder()
			.setType(MultipartBody.FORM)
			.addFormDataPart(fieldName, fileName.ifBlank { "attachment" }, fileBody)
			.build()
		val request = http.generateRequest("https://$API_HOST/$normalizedPath")
			.post(multipartBody)
			.build()
		return enqueueRequest(request, code)
	}

	override fun checkResponseStatus(
		code: Int,
		content: String,
		json: JsonObject?,
	): ResponseStatus {
		if (code == 401) return ResponseStatus.NEEDS_LOGIN
		if (json != null && isUnauthorized(json)) {
			return ResponseStatus.NEEDS_LOGIN
		}
		return super.checkResponseStatus(code, content, json)
	}

	/**
	 * 课堂派使用独立账号与 Token 登录，不走中大 CAS。
	 * 遇到 401/20003 时停止自动重试、通知 ViewModel 跳转到「我的」登录页。
	 */
	override fun triggerLoginAndPendingRetry(job: RequestJob) {
		updateUiState(job.requestCode, UiState.Error)
		emitMessage(
			job.requestCode,
			jsonObjectOf(
				"status" to 0,
				"code" to UNAUTHORIZED_CODE,
				"message" to "未登录",
			),
		)
		onLoginRequired?.invoke(job.requestCode)
	}

	companion object {
		const val API_HOST: String = "openapiv5.ketangpai.com"
		const val LEGACY_HOST: String = "www.ketangpai.com"
		const val UNAUTHORIZED_CODE: Int = 20003

		fun isUnauthorized(json: JsonObject): Boolean {
			val code = json.getInteger("code")
			if (code == UNAUTHORIZED_CODE) return true
			val status = json.getInteger("status")
			val message = json.getString("message").orEmpty()
			return status == 0 && (message.contains("未登录") || message.contains("登陆已过期") || message.contains("登录已过期"))
		}
	}
}
