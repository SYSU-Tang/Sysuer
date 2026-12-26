package com.miyuyan.sysuer.api

import kotlinx.serialization.json.Json


val SysuerJson = Json {
	ignoreUnknownKeys = true
	explicitNulls = true
	encodeDefaults = true
	// 接口对非必填字段可能返回 null（如未安排教室的课程没有 teachingPlace），
	// 强制转为字段默认值，避免 MissingFieldException / NullPointerException。
	coerceInputValues = true
}
