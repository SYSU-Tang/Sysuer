package com.miyuyan.sysuer.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

val SysuerJson = Json {
	ignoreUnknownKeys = true
	explicitNulls = true
	encodeDefaults = true
	// 接口对非必填字段可能返回 null（如未安排教室的课程没有 teachingPlace），
	// 强制转为字段默认值，避免 MissingFieldException / NullPointerException。
	coerceInputValues = true
}

/** 安全解析任意 JSON 文本；空串或非法 JSON 返回 null。 */
fun parseJsonElement(text: String?): JsonElement? {
	if (text.isNullOrBlank()) return null
	return runCatching { SysuerJson.parseToJsonElement(text) }.getOrNull()
}

/** 安全解析 JSON 对象文本；空串、非法 JSON 或非对象返回 null。 */
fun parseJsonObject(text: String?): JsonObject? {
	return parseJsonElement(text) as? JsonObject
}

/** 解析 JSON 对象文本，失败时返回空 [JsonObject]。 */
fun parseJsonObjectOrEmpty(text: String?): JsonObject =
	parseJsonObject(text) ?: JsonObject(emptyMap())

/** 安全解析 JSON 数组文本；空串、非法 JSON 或非数组返回 null。 */
fun parseJsonArray(text: String?): JsonArray? {
	return parseJsonElement(text) as? JsonArray
}

/** 解析 JSON 数组文本，失败时返回空 [JsonArray]。 */
fun parseJsonArrayOrEmpty(text: String?): JsonArray =
	parseJsonArray(text) ?: JsonArray(emptyList())

/** 校验文本是否为合法的 JSON（替代 fastjson2 的 JSONValidator）。 */
fun isValidJson(text: String?): Boolean {
	if (text.isNullOrBlank()) return false
	return runCatching { SysuerJson.parseToJsonElement(text) }.isSuccess
}

/** 将常见 Kotlin 值转换为 [JsonElement]。 */
fun Any?.toJsonElement(): JsonElement = when (this) {
	null -> JsonNull
	is JsonElement -> this
	is String -> JsonPrimitive(this)
	is Boolean -> JsonPrimitive(this)
	is Number -> JsonPrimitive(this)
	is Map<*, *> -> JsonObject(entries.associate { (k, v) -> k.toString() to v.toJsonElement() })
	is Iterable<*> -> JsonArray(map { it.toJsonElement() })
	is Array<*> -> JsonArray(map { it.toJsonElement() })
	else -> JsonPrimitive(toString())
}

/** 便捷构建 [JsonObject]，等价于 fastjson2 的 `JSONObject.of(...)`。 */
fun jsonObjectOf(vararg pairs: Pair<String, Any?>): JsonObject =
	buildJsonObject {
		for ([key, value] in pairs) {
			put(key, value.toJsonElement())
		}
	}

/** 便捷构建 [JsonArray]，等价于 fastjson2 的 `JSONArray.of(...)`。 */
fun jsonArrayOf(vararg elements: Any?): JsonArray =
	buildJsonArray {
		for (element in elements) {
			add(element.toJsonElement())
		}
	}

/** 将 [JsonElement] 递归转换为字符串表示；[JsonNull] 返回 null。 */
fun JsonElement?.asStringOrNull(): String? = when (this) {
	null, is JsonNull -> null
	is JsonPrimitive -> content
	else -> toString()
}

/** 将 [JsonElement] 递归转换为字符串表示；null 或 [JsonNull] 返回空字符串。 */
fun JsonElement?.asStringOrEmpty(): String = asStringOrNull().orEmpty()

fun JsonObject.getString(key: String): String? = this[key].asStringOrNull()

fun JsonObject.getString(key: String, default: String): String = getString(key) ?: default

fun JsonObject.getInteger(key: String): Int? {
	val primitive = this[key] as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	return primitive.intOrNull ?: primitive.content.toIntOrNull()
		?: primitive.doubleOrNull?.toInt()
}

fun JsonObject.getIntValue(key: String, default: Int = 0): Int = getInteger(key) ?: default

fun JsonObject.getLong(key: String): Long? {
	val primitive = this[key] as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	return primitive.longOrNull ?: primitive.content.toLongOrNull()
		?: primitive.doubleOrNull?.toLong()
}

fun JsonObject.getLongValue(key: String, default: Long = 0L): Long = getLong(key) ?: default

fun JsonObject.getDouble(key: String): Double? {
	val primitive = this[key] as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	return primitive.doubleOrNull ?: primitive.content.toDoubleOrNull()
}

fun JsonObject.getDoubleValue(key: String, default: Double = 0.0): Double =
	getDouble(key) ?: default

fun JsonObject.getFloat(key: String): Float? {
	val primitive = this[key] as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	return primitive.floatOrNull ?: primitive.content.toFloatOrNull()
}

fun JsonObject.getFloatValue(key: String, default: Float = 0f): Float =
	getFloat(key) ?: default

fun JsonObject.getBoolean(key: String): Boolean? {
	val primitive = this[key] as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	primitive.booleanOrNull?.let { return it }
	return when (primitive.content.trim().lowercase()) {
		"true", "1" -> true
		"false", "0" -> false
		else -> null
	}
}

fun JsonObject.getBooleanValue(key: String, default: Boolean = false): Boolean =
	getBoolean(key) ?: default

fun JsonObject.getJsonObject(key: String): JsonObject? = this[key] as? JsonObject

fun JsonObject.getJsonArray(key: String): JsonArray? = this[key] as? JsonArray

/** 返回追加或覆盖指定键值后的新 [JsonObject]。 */
fun JsonObject.withPut(key: String, value: Any?): JsonObject =
	JsonObject(toMutableMap().apply { put(key, value.toJsonElement()) })

/** 返回移除指定键后的新 [JsonObject]。 */
fun JsonObject.withRemoved(key: String): JsonObject =
	JsonObject(toMutableMap().apply { remove(key) })

/** 判断键值是否存在且非 [JsonNull]。 */
fun JsonObject.hasNonNull(key: String): Boolean {
	val value = this[key] ?: return false
	return value !is JsonNull
}

/** 基于 [JsonElement] 安全转换为 [JsonObject]。 */
fun JsonElement?.asJsonObjectOrNull(): JsonObject? = this as? JsonObject

/** 基于 [JsonElement] 安全转换为 [JsonArray]。 */
fun JsonElement?.asJsonArrayOrNull(): JsonArray? = this as? JsonArray

fun JsonArray.getJsonObject(index: Int): JsonObject? = getOrNull(index) as? JsonObject

fun JsonArray.getJsonArray(index: Int): JsonArray? = getOrNull(index) as? JsonArray

fun JsonArray.getString(index: Int): String? = getOrNull(index).asStringOrNull()

fun JsonArray.getInteger(index: Int): Int? {
	val primitive = getOrNull(index) as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	return primitive.intOrNull ?: primitive.content.toIntOrNull()
		?: primitive.doubleOrNull?.toInt()
}

fun JsonArray.getIntValue(index: Int, default: Int = 0): Int = getInteger(index) ?: default

fun JsonArray.getLong(index: Int): Long? {
	val primitive = getOrNull(index) as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	return primitive.longOrNull ?: primitive.content.toLongOrNull()
		?: primitive.doubleOrNull?.toLong()
}

fun JsonArray.getBoolean(index: Int): Boolean? {
	val primitive = getOrNull(index) as? JsonPrimitive ?: return null
	if (primitive is JsonNull) return null
	primitive.booleanOrNull?.let { return it }
	return when (primitive.content.trim().lowercase()) {
		"true", "1" -> true
		"false", "0" -> false
		else -> null
	}
}

/** 提取集合中的所有 [JsonObject] 元素。 */
fun Iterable<JsonElement>.jsonObjects(): List<JsonObject> = filterIsInstance<JsonObject>()

/** 提取数组中的所有字符串值（兼容原始字符串元素，跳过 null/非原始类型）。 */
fun Iterable<JsonElement>.strings(): List<String> = mapNotNull {
	val primitive = it as? JsonPrimitive ?: return@mapNotNull null
	if (primitive is JsonNull) null else primitive.content
}

/** 从任意可空 Map / 集合快捷转换（兼容旧代码 `JSONObject.from(map)` 等场景）。 */
fun Map<*, *>.toJsonObject(): JsonObject =
	JsonObject(entries.associate { (k, v) -> k.toString() to v.toJsonElement() })

fun Iterable<*>.toJsonArray(): JsonArray =
	JsonArray(map { it.toJsonElement() })
