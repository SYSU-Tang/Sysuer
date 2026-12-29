package com.miyuyan.sysuer.model

import com.miyuyan.sysuer.api.SysuerJson
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.hasNonNull
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.parseJsonElement
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.IOException

/**
 * 统一 CLI / 客户端响应状态枚举。
 */
@Serializable
enum class SysuerCliStatus {
	NORMAL,
	NEEDS_LOGIN,
	NEEDS_CAMPUS_NETWORK,
	NETWORK_ERROR,
	HTTP_ERROR,
}

/**
 * 统一 JSON 输出信封：
 * `{ ok, status, httpCode, code, message, data, system, requestCode }`
 */
@Serializable
data class SysuerCliResponse(
	val ok: Boolean,
	val status: SysuerCliStatus,
	val httpCode: Int,
	val code: Int? = null,
	val message: String = "",
	val data: JsonElement = JsonNull,
	val system: String,
	val requestCode: Int = 0,
) {
	fun toJson(): JsonObject = buildJsonObject {
		put("ok", ok)
		put("status", status.name)
		put("httpCode", httpCode)
		if (code != null) put("code", code) else put("code", JsonNull)
		put("message", message)
		put("data", data)
		put("system", system)
		put("requestCode", requestCode)
	}

	fun toJsonString(pretty: Boolean = false): String {
		val json = if (pretty) prettyJson else SysuerJson
		return json.encodeToString(JsonObject.serializer(), toJson())
	}

	companion object {
		private val prettyJson = Json {
			ignoreUnknownKeys = true
			explicitNulls = true
			encodeDefaults = true
			prettyPrint = true
		}
	}
}

/**
 * 全部 13 个校园系统 Model 的统一标识与响应判定规则（纯 Kotlin，可直接进行 JVM 单测）。
 */
enum class SysuerSystem(val id: String) {
	JWXT("jwxt"),
	XGXT("xgxt"),
	PORTAL("portal"),
	IPORTAL("iportal"),
	PAY("pay"),
	NETPAY("netpay"),
	ZHNY("zhny"),
	GYM("gym"),
	LMS("lms"),
	PJXT("pjxt"),
	TICE("tice"),
	XINFANG("xinfang"),
	YUKETANG("yuketang"),
	;

	/**
	 * 返回该系统特有的状态判定结果；返回 `null` 表示交回基类通用判定。
	 */
	fun classifyStatus(httpCode: Int, content: String, json: JsonObject?): SysuerCliStatus? =
		when (this) {
			JWXT -> if (json?.getInteger("code") == 53000007) SysuerCliStatus.NEEDS_LOGIN else null

			XGXT -> when {
				httpCode == 0 -> SysuerCliStatus.NEEDS_CAMPUS_NETWORK
				httpCode == 302 -> SysuerCliStatus.NEEDS_LOGIN
				json?.getJsonObject("meta")?.getInteger("statusCode") == 302 -> SysuerCliStatus.NEEDS_LOGIN
				else -> null
			}

			PORTAL -> when {
				httpCode == 302 -> SysuerCliStatus.NEEDS_LOGIN
				json?.getJsonObject("meta")?.let { meta ->
					meta.getBoolean("success") == false && meta.getInteger("statusCode") == 302
				} == true -> SysuerCliStatus.NEEDS_LOGIN
				else -> null
			}

			IPORTAL -> when {
				httpCode == 302 -> SysuerCliStatus.NEEDS_LOGIN
				json?.getInteger("code") in IPORTAL_LOGIN_CODES -> SysuerCliStatus.NEEDS_LOGIN
				else -> null
			}

			PAY -> if (json?.getInteger("code") == 1003) SysuerCliStatus.NEEDS_LOGIN else null

			NETPAY -> if (json?.getBoolean("success") == false) SysuerCliStatus.NEEDS_LOGIN else null

			ZHNY -> if (json?.getInteger("code")?.takeIf { it != 200 } != null) {
				SysuerCliStatus.NEEDS_LOGIN
			} else null

			GYM -> when {
				httpCode == 401 -> SysuerCliStatus.NEEDS_LOGIN
				json == null && GYM_CAPTCHA_REGEX.containsMatchIn(content) -> SysuerCliStatus.NEEDS_LOGIN
				else -> null
			}

			PJXT -> when (httpCode) {
				403 -> SysuerCliStatus.NEEDS_CAMPUS_NETWORK
				0 -> SysuerCliStatus.NEEDS_LOGIN
				else -> null
			}

			XINFANG, YUKETANG -> if (httpCode == 401) SysuerCliStatus.NEEDS_LOGIN else null

			LMS, TICE -> null
		}

	/**
	 * 返回该系统特有的网络异常处理状态。
	 */
	fun classifyFailure(error: Throwable): SysuerCliStatus = when (this) {
		PJXT -> if (error.message?.endsWith("21") == true) {
			SysuerCliStatus.NEEDS_LOGIN
		} else {
			SysuerCliStatus.NETWORK_ERROR
		}

		else -> SysuerCliStatus.NETWORK_ERROR
	}

	companion object {
		private val IPORTAL_LOGIN_CODES = setOf(10003, 496, 497)
		private val GYM_CAPTCHA_REGEX = Regex("人机识别检测")

		fun fromId(rawId: String): SysuerSystem? {
			val key = rawId.trim().lowercase()
			return entries.firstOrNull { it.id == key || it.name.lowercase() == key }
		}
	}
}

/**
 * 统一的响应解析与 JSON 信封构造器（无 Android 依赖，可独立在 JVM 单测中使用）。
 */
object SysuerCliFormatter {

	/**
	 * 将原始 HTTP 响应解析并规范化为 [SysuerCliResponse]。
	 */
	fun parseResponse(
		system: SysuerSystem,
		httpCode: Int,
		content: String,
		isJsonContentType: Boolean = false,
		requestCode: Int = 0,
		isAuthorized: (String) -> Boolean = { true },
		isAccessible: (String) -> Boolean = { true },
	): SysuerCliResponse {
		val parsedElement = parseJsonElement(content)
		val wrappedJson: JsonObject? = if (isJsonContentType || parsedElement != null) {
			when (parsedElement) {
				is JsonArray -> buildJsonObject { put("data", parsedElement) }
				is JsonObject -> parsedElement
				else -> null
			}
		} else null

		// 1. 先应用系统特有判定，再回退基类通用判定
		val status = system.classifyStatus(httpCode, content, wrappedJson)
			?: classifyBaseStatus(httpCode, content, wrappedJson, isAuthorized, isAccessible)
			?: if (httpCode in 200..299 || httpCode == 0) {
				SysuerCliStatus.NORMAL
			} else {
				SysuerCliStatus.HTTP_ERROR
			}

		// 2. 提取统一业务码、消息与数据体
		val businessCode = extractBusinessCode(wrappedJson)
		val lmsError = if (system == SysuerSystem.LMS) extractLmsError(parsedElement) else null
		val message = lmsError
			?: extractMessage(wrappedJson)
			?: if (status == SysuerCliStatus.HTTP_ERROR) "HTTP $httpCode" else ""
		val data = extractData(parsedElement, wrappedJson, content)

		val explicitFailure = wrappedJson?.let { json ->
			json.getBoolean("success") == false ||
				json.getJsonObject("meta")?.getBoolean("success") == false ||
				lmsError != null
		} == true || lmsError != null

		val codeOk = businessCode == null || businessCode == 200 || businessCode == 0
		val ok = status == SysuerCliStatus.NORMAL && !explicitFailure && codeOk

		return SysuerCliResponse(
			ok = ok,
			status = status,
			httpCode = httpCode,
			code = businessCode,
			message = message,
			data = data,
			system = system.id,
			requestCode = requestCode,
		)
	}

	/**
	 * 将网络异常转换为统一的 [SysuerCliResponse]。
	 */
	fun fromFailure(
		system: SysuerSystem,
		error: IOException,
		requestCode: Int = 0,
	): SysuerCliResponse = SysuerCliResponse(
		ok = false,
		status = system.classifyFailure(error),
		httpCode = 0,
		code = null,
		message = error.message.orEmpty(),
		data = JsonNull,
		system = system.id,
		requestCode = requestCode,
	)

	/**
	 * 将现有 [BaseModel.message] 发出的 [JsonObject] 包装为统一信封。
	 */
	fun fromJsonObject(
		system: SysuerSystem,
		json: JsonObject,
		httpCode: Int = 200,
		requestCode: Int = 0,
	): SysuerCliResponse {
		val status = system.classifyStatus(httpCode, "", json)
			?: if (httpCode in 200..299 || httpCode == 0) {
				SysuerCliStatus.NORMAL
			} else {
				SysuerCliStatus.HTTP_ERROR
			}
		val businessCode = extractBusinessCode(json)
		val lmsError = if (system == SysuerSystem.LMS) extractLmsError(json.getJsonArray("data")) else null
		val message = lmsError ?: extractMessage(json) ?: ""
		val data = extractData(json, json, "")
		val explicitFailure = json.getBoolean("success") == false ||
			json.getJsonObject("meta")?.getBoolean("success") == false ||
			lmsError != null
		val codeOk = businessCode == null || businessCode == 200 || businessCode == 0
		val ok = status == SysuerCliStatus.NORMAL && !explicitFailure && codeOk

		return SysuerCliResponse(
			ok = ok,
			status = status,
			httpCode = httpCode,
			code = businessCode,
			message = message,
			data = data,
			system = system.id,
			requestCode = requestCode,
		)
	}

	private fun classifyBaseStatus(
		httpCode: Int,
		content: String,
		json: JsonObject?,
		isAuthorized: (String) -> Boolean,
		isAccessible: (String) -> Boolean,
	): SysuerCliStatus? {
		when (httpCode) {
			302, 401 -> return SysuerCliStatus.NEEDS_LOGIN
			403, 0 -> return SysuerCliStatus.NEEDS_CAMPUS_NETWORK
		}
		if (json == null) {
			if (!isAuthorized(content)) return SysuerCliStatus.NEEDS_LOGIN
			if (!isAccessible(content)) return SysuerCliStatus.NEEDS_CAMPUS_NETWORK
		}
		return null
	}

	private fun extractBusinessCode(json: JsonObject?): Int? {
		if (json == null) return null
		return json.getInteger("code")
			?: json.getInteger("Code")
			?: json.getJsonObject("meta")?.getInteger("statusCode")
	}

	private fun extractMessage(json: JsonObject?): String? {
		if (json == null) return null
		return json.getString("message")?.takeIf { it.isNotBlank() }
			?: json.getString("msg")?.takeIf { it.isNotBlank() }
			?: json.getString("Result")?.takeIf { it.isNotBlank() }
			?: json.getJsonObject("meta")?.getString("message")?.takeIf { it.isNotBlank() }
			?: json.getJsonObject("exception")?.getString("message")?.takeIf { it.isNotBlank() }
	}

	private fun extractLmsError(element: JsonElement?): String? {
		val array = element as? JsonArray ?: return null
		for (item in array.jsonObjects()) {
			if (item.getBoolean("error") == true) {
				return item.getJsonObject("exception")?.getString("message")
					?: item.getString("message")
					?: "LMS error"
			}
		}
		return null
	}

	private fun extractData(
		parsedElement: JsonElement?,
		wrappedJson: JsonObject?,
		rawContent: String,
	): JsonElement = when {
		parsedElement is JsonArray -> parsedElement
		wrappedJson != null && wrappedJson.containsKey("data") -> wrappedJson["data"] ?: JsonNull
		wrappedJson != null && wrappedJson.hasNonNull("Transactions") ->
			wrappedJson["Transactions"] ?: JsonNull
		wrappedJson != null -> wrappedJson
		rawContent.isNotEmpty() -> JsonPrimitive(rawContent)
		else -> JsonNull
	}
}
