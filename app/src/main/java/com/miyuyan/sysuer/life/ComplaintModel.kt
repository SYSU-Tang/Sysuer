package com.miyuyan.sysuer.life

import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.model.XinfangModel
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import java.io.IOException
import java.net.URLEncoder
import java.util.regex.Pattern
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.toJsonObject

class ComplaintModel(val model: XinfangModel) {
	private var lastSmsSendTime: Long = -1

	/**
	 * 校验必填项
	 * 
	 * @param fields       字段名 -> 值的映射
	 * @param requiredKeys 必填字段名集合
	 * @param fieldLabels  字段名 -> 中文标签映射（用于提示）
	 * @return 是否通过校验
	 */
	fun isValidateNotEmpty(
		fields: MutableMap<String?, String?>, requiredKeys: MutableSet<String?> = mutableSetOf(
				"visitorName", "phone", "mobileCheckCode", "name", "description", "checkCode"
		), fieldLabels: MutableMap<String?, String?> = mutableMapOf(
				"visitorName" to model.contextUtil.context.getString(R.string.school_enrollment_name),
				"phone" to model.contextUtil.context.getString(R.string.complaint_field_phone),
				"mobileCheckCode" to model.contextUtil.context.getString(R.string.complaint_field_sms_code),
				"name" to model.contextUtil.context.getString(R.string.complaint_field_subject),
				"description" to model.contextUtil.context.getString(R.string.complaint_field_content),
				"checkCode" to model.contextUtil.context.getString(R.string.complaint_field_captcha),
		)
	): Boolean {
		requiredKeys.forEach { key ->
			val value = fields[key]
			if (value == null || value.trim { it <= ' ' }.isEmpty()) {
				val label = fieldLabels.getOrDefault(key, key)
				model.toast(model.contextUtil.context.getString(R.string.complaint_field_required, label))
				return false
			}
		}
		return true
	}

	/**
	 * 完整表单校验（手机号 + 反映内容长度）
	 *
	 * @param phone       手机号
	 * @param description 反映内容
	 * @return 是否通过校验
	 */
	fun isValidateForm(phone: String?, description: String?): Boolean = when {
		isInvalidPhone(phone) -> {
			model.toast(model.contextUtil.context.getString(R.string.complaint_invalid_phone))
			false
		}

		description != null && description.length > 1000 -> {
			model.toast(model.contextUtil.context.getString(R.string.complaint_content_too_long))
			false
		}

		else -> true
	}

	/**
	 * 检查是否可以发送短信（间隔≥60秒）
	 */
	fun canSendSms(): Boolean =
		if (lastSmsSendTime > 0 && (System.currentTimeMillis() - lastSmsSendTime) < 60000) {
			model.toast(model.contextUtil.context.getString(R.string.complaint_sms_interval_warning))
			false
		} else true

	/**
	 * 发送短信验证码（同步）
	 *
	 * @param phone 手机号
	 * @throws IOException 网络异常
	 */
	fun sendMobileCode(phone: String?) {
		if (isInvalidPhone(phone)) {
			model.toast(model.contextUtil.context.getString(R.string.complaint_invalid_phone))
		} else if (canSendSms()) {
			model.call(
					"servlet/executeFun?className=MobileCode&ajaxType=get&function=sendMobileCode&type=mobile&subtype=jsjb&mobileNum=${
						URLEncoder.encode(
								phone, "utf8"
						)
					}", "", null, object : Callback {
				override fun onFailure(call: Call, e: okio.IOException) {
					model.toast(model.contextUtil.context.getString(R.string.complaint_sms_send_failed_http, e.message ?: ""))
				}

				override fun onResponse(call: Call, response: Response) {
					if (!response.isSuccessful) {
						model.toast(model.contextUtil.context.getString(R.string.complaint_sms_send_failed_http, response.code.toString()))
						return
					}
					val responseText = response.body.string()
					if (responseText.startsWith("syserror_")) {
						val errorMsg = responseText.substring("syserror_".length)
						model.toast(model.contextUtil.context.getString(R.string.complaint_sms_send_failed_reason, errorMsg))
					} else {
						lastSmsSendTime = System.currentTimeMillis() // 更新发送时间
						println("发送成功, 响应: $responseText")
						model.toast(model.contextUtil.context.getString(R.string.complaint_sms_sent))
					}
				}
			})
		}
	}

	/**
	 * 提交问题表单
	 *
	 * @param formFields   普通字段 (c 对象)
	 * @param hiddenFields 隐藏字段 (h 对象)
	 * @param attachments  附件数据列表 (f 数组) —— 按后端要求提供（如文件ID、Base64等）
	 * @throws IOException 网络异常或提交失败
	 */
	@Throws(IOException::class)
	fun submitForm(
		formFields: MutableMap<String?, String?>,
		hiddenFields: JsonObject = jsonObjectOf("yybz" to "0",  "visitConfig" to "1"),
		attachments: JsonArray
	) {
		if (isValidateNotEmpty(formFields)) {
			val jsonBody =
				jsonObjectOf("c" to formFields.toJsonObject(), "h" to hiddenFields, "f" to attachments)
					.toString()
			//println("Request Body: $jsonBody")
			model.enqueue("jsp_api/fywt", jsonBody, 2)
		}
	}

	companion object {
		/**
		 * 校验手机号格式（11位数字，1 开头，第二位3-9）
		 */
		fun isInvalidPhone(phone: String?): Boolean =
			phone == null || !Pattern.matches("^1[3456789]\\d{9}$", phone)
	}
}
