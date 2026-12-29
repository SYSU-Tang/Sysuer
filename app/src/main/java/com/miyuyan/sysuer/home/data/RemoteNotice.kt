package com.miyuyan.sysuer.home.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.parseJsonElement
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject

const val REMOTE_NOTICE_URL = "https://sysu-tang.github.io/sysuer-website/notice.json"
const val NOTICE_REFRESH_INTERVAL_MILLIS = 30L * 60L * 1000L

enum class NoticeLevel(val severity: Int) {
	INFO(0),
	WARNING(1),
	ERROR(2);

	companion object {
		fun fromRaw(raw: String?): NoticeLevel = when (raw?.trim()?.lowercase()) {
			"warning", "warn" -> WARNING
			"error", "critical", "urgent" -> ERROR
			else -> INFO
		}
	}
}

enum class NoticeActionType {
	NONE,
	VIEW,
	EXTERNAL,
	DOWNLOAD,
	UPDATE,
	ROUTE,
	COPY,
	SHARE;

	companion object {
		fun fromRaw(raw: String?, fallbackUrl: String = ""): NoticeActionType =
			when (raw?.trim()?.lowercase()) {
				"none" -> NONE
				"view", "browser", "open" -> VIEW
				"external", "external_url", "link" -> EXTERNAL
				"download" -> DOWNLOAD
				"update" -> UPDATE
				"route", "navigate", "page" -> ROUTE
				"copy" -> COPY
				"share" -> SHARE
				null, "" -> if (isHttpUrl(fallbackUrl)) VIEW else NONE
				else -> if (isHttpUrl(fallbackUrl)) VIEW else NONE
			}
	}
}

data class NoticeAction(
	val type: NoticeActionType = NoticeActionType.NONE,
	val url: String = "",
	val target: String = "",
	val fileName: String = "",
	val label: String = "",
	val labelEn: String = "",
) {
	fun localizedLabel(isEnglish: Boolean): String =
		if (isEnglish && labelEn.isNotBlank()) labelEn else label

	fun isExecutable(): Boolean = when (type) {
		NoticeActionType.NONE -> false
		NoticeActionType.UPDATE -> true
		NoticeActionType.VIEW, NoticeActionType.DOWNLOAD -> isHttpUrl(url)
		NoticeActionType.EXTERNAL -> url.isNotBlank()
		NoticeActionType.ROUTE -> target.isNotBlank()
		NoticeActionType.COPY, NoticeActionType.SHARE -> target.isNotBlank() || url.isNotBlank()
	}
}

data class RemoteNotice(
	val id: String,
	val title: String,
	val titleEn: String = "",
	val content: String = "",
	val contentEn: String = "",
	val level: NoticeLevel = NoticeLevel.INFO,
	val actions: List<NoticeAction> = emptyList(),
	val dismissible: Boolean = true,
	val enabled: Boolean = true,
	val beta: Boolean = false,
	val priority: Int = 0,
	val minVersion: Long? = null,
	val maxVersion: Long? = null,
	val startTimeMillis: Long? = null,
	val endTimeMillis: Long? = null,
) {
	fun localizedTitle(isEnglish: Boolean): String =
		if (isEnglish && titleEn.isNotBlank()) titleEn else title

	fun localizedContent(isEnglish: Boolean): String =
		if (isEnglish && contentEn.isNotBlank()) contentEn else content

	fun primaryAction(): NoticeAction? = actions.firstOrNull()
}

fun isHttpUrl(url: String): Boolean {
	val trimmed = url.trim().lowercase()
	return trimmed.startsWith("https://") || trimmed.startsWith("http://")
}

fun sanitizeDownloadFileName(raw: String?, url: String): String {
	val candidate = raw?.trim().orEmpty().ifBlank {
		url.substringBefore('?').substringBefore('#').substringAfterLast('/')
	}
	val base = candidate
		.substringAfterLast('/')
		.substringAfterLast('\\')
		.replace("..", "")
		.trim()
	return if (base.isNotEmpty() && base.any { it.isLetterOrDigit() }) base else "download"
}

private val DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
private val DATE_TIME_SECONDS_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

internal fun parseNoticeTimeMillis(
	raw: Any?,
	zoneId: ZoneId = ZoneId.systemDefault(),
): Long? {
	return when (raw) {
		null -> null
		is Number -> raw.toLong()
		is String -> {
			val text = raw.trim()
			if (text.isEmpty()) return null
			text.toLongOrNull()?.let { return it }
			runCatching { Instant.parse(text).toEpochMilli() }.getOrNull()?.let { return it }
			runCatching {
				LocalDateTime.parse(text, DATE_TIME_SECONDS_FORMATTER).atZone(zoneId).toInstant().toEpochMilli()
			}.getOrNull()?.let { return it }
			runCatching {
				LocalDateTime.parse(text, DATE_TIME_FORMATTER).atZone(zoneId).toInstant().toEpochMilli()
			}.getOrNull()?.let { return it }
			runCatching {
				LocalDate.parse(text).atStartOfDay(zoneId).toInstant().toEpochMilli()
			}.getOrNull()
		}
		else -> null
	}
}

private fun JsonObject.optionalLong(key: String): Long? = getLong(key)

private fun parseNoticeActionObject(obj: JsonObject, legacyFlat: Boolean = false): NoticeAction? {
	val url = obj.getString("url")?.trim().orEmpty()
	val rawType = if (legacyFlat) obj.getString("actionType") ?: obj.getString("type")
	else obj.getString("type") ?: obj.getString("actionType")
	val type = NoticeActionType.fromRaw(rawType, fallbackUrl = url)
	val target = (obj.getString("target") ?: obj.getString("route") ?: obj.getString("text"))?.trim().orEmpty()
	val fileName = obj.getString("fileName")?.trim().orEmpty()
	val label = (if (legacyFlat) obj.getString("actionText") ?: obj.getString("label")
	else obj.getString("label") ?: obj.getString("actionText"))?.trim().orEmpty()
	val labelEn = (if (legacyFlat) obj.getString("actionText_en") ?: obj.getString("label_en")
	else obj.getString("label_en") ?: obj.getString("actionText_en"))?.trim().orEmpty()

	val action = NoticeAction(
		type = type,
		url = url,
		target = target,
		fileName = fileName,
		label = label,
		labelEn = labelEn,
	)
	return action.takeIf { it.isExecutable() }
}

private fun parseNoticeActions(obj: JsonObject): List<NoticeAction> {
	val actionsArray = obj.getJsonArray("actions")
	if (actionsArray != null && actionsArray.isNotEmpty()) {
		return actionsArray.jsonObjects().mapNotNull { parseNoticeActionObject(it) }
	}
	val actionObj = obj.getJsonObject("action")
	if (actionObj != null) {
		return listOfNotNull(parseNoticeActionObject(actionObj))
	}
	return listOfNotNull(parseNoticeActionObject(obj, legacyFlat = true))
}

fun parseRemoteNotices(
	rawJson: String,
	zoneId: ZoneId = ZoneId.systemDefault(),
): List<RemoteNotice> {
	if (rawJson.isBlank()) return emptyList()
	val array: JsonArray = when (val parsed = parseJsonElement(rawJson)) {
		is JsonArray -> parsed
		is JsonObject -> parsed.getJsonArray("notices") ?: JsonArray(emptyList())
		else -> return emptyList()
	}

	return array.jsonObjects().mapNotNull { obj ->
		val id = obj.getString("id")?.trim().orEmpty()
		val title = obj.getString("title")?.trim().orEmpty()
		if (id.isEmpty() || title.isEmpty()) return@mapNotNull null
		RemoteNotice(
			id = id,
			title = title,
			titleEn = obj.getString("title_en")?.trim().orEmpty(),
			content = obj.getString("content")?.trim().orEmpty(),
			contentEn = obj.getString("content_en")?.trim().orEmpty(),
			level = NoticeLevel.fromRaw(obj.getString("level")),
			actions = parseNoticeActions(obj),
			dismissible = obj.getBoolean("dismissible") ?: true,
			enabled = obj.getBoolean("enabled") ?: true,
			beta = obj.getBoolean("beta") ?: false,
			priority = obj.getInteger("priority") ?: 0,
			minVersion = obj.optionalLong("minVersion"),
			maxVersion = obj.optionalLong("maxVersion"),
			startTimeMillis = parseNoticeTimeMillis(obj.get("startTime"), zoneId),
			endTimeMillis = parseNoticeTimeMillis(obj.get("endTime"), zoneId),
		)
	}
}

fun filterActiveNotices(
	notices: List<RemoteNotice>,
	dismissedIds: Set<String>,
	currentVersionCode: Long,
	nowMillis: Long,
	isBetaUser: Boolean = false,
): List<RemoteNotice> {
	return notices
		.filter { notice ->
			if (!notice.enabled || notice.id.isBlank() || notice.title.isBlank()) return@filter false
			if (notice.beta && !isBetaUser) return@filter false
			if (notice.dismissible && notice.id in dismissedIds) return@filter false
			if (notice.minVersion != null && currentVersionCode < notice.minVersion) return@filter false
			if (notice.maxVersion != null && currentVersionCode > notice.maxVersion) return@filter false
			if (notice.startTimeMillis != null && nowMillis < notice.startTimeMillis) return@filter false
			if (notice.endTimeMillis != null && nowMillis > notice.endTimeMillis) return@filter false
			true
		}
		.sortedWith(
			compareByDescending<RemoteNotice> { it.priority }
				.thenByDescending { it.level.severity }
		)
}

fun shouldFetchNotices(
	nowMillis: Long,
	lastFetchMillis: Long,
	cachedJson: String,
	minIntervalMillis: Long = NOTICE_REFRESH_INTERVAL_MILLIS,
	force: Boolean = false,
): Boolean {
	if (force) return true
	if (cachedJson.isBlank()) return true
	if (lastFetchMillis <= 0L) return true
	if (nowMillis < lastFetchMillis) return true
	return (nowMillis - lastFetchMillis) >= minIntervalMillis
}
