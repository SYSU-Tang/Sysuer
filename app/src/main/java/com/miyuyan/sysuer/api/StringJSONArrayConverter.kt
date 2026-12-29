package com.miyuyan.sysuer.api

import androidx.room3.ColumnTypeConverter
import kotlinx.serialization.json.JsonArray

class StringJSONArrayConverter {
	@ColumnTypeConverter
	fun string2json(s: String?): JsonArray =
		if (s.isNullOrEmpty()) JsonArray(emptyList()) else parseJsonArrayOrEmpty(s)

	@ColumnTypeConverter
	fun json2string(s: JsonArray?): String =
		s?.toString() ?: "[]"
}
