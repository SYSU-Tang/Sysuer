package com.miyuyan.sysuer.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.academic.AgendaActivity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 桌面小组件共享 UI 与格式化辅助工具：
 * 统一时间状态判断、日期文案、列表空态/点击模板与主题色状态（已结束课程弱化显示）。
 */
internal object WidgetUiHelper {
	private val DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
	private val DATE_FORMATTER = DateTimeFormatter.ofPattern("MM.dd")
	private val COMPACT_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd")

	const val COMPACT_HEIGHT_THRESHOLD_DP = 100

	fun getTimePosition(from: String?, to: String?, now: LocalDateTime = LocalDateTime.now()): String {
		if (from.isNullOrBlank() || to.isNullOrBlank()) return "after"
		val start = runCatching { LocalDateTime.parse(from, DATE_TIME_FORMATTER) }.getOrNull() ?: return "after"
		val end = runCatching { LocalDateTime.parse(to, DATE_TIME_FORMATTER) }.getOrNull() ?: return "after"
		return when {
			now.isBefore(start) -> "after"
			now.isAfter(end) -> "before"
			else -> "in"
		}
	}

	fun parseDateTime(value: String?): LocalDateTime? =
		value?.let { runCatching { LocalDateTime.parse(it, DATE_TIME_FORMATTER) }.getOrNull() }

	fun formatTermDate(
		context: Context,
		semester: String?,
		compact: Boolean = false,
		date: LocalDate = LocalDate.now(),
	): String {
		val weekdays = context.resources.getStringArray(R.array.week_values)
		val weekdayLabel = context.getString(
			R.string.widget_weekday_prefix,
			weekdays.getOrElse(date.dayOfWeek.value - 1) { "" },
		)
		val datePart = (if (compact) COMPACT_DATE_FORMATTER else DATE_FORMATTER).format(date)
		val termPart = semester?.takeIf { it.isNotBlank() }?.let {
			context.getString(R.string.widget_term_format, it)
		}
		return when {
			termPart == null -> "$datePart $weekdayLabel"
			compact -> "$termPart\n$datePart $weekdayLabel"
			else -> "$termPart · $datePart $weekdayLabel"
		}
	}

	fun formatWeekLabel(context: Context, weekTimes: String?): String =
		weekTimes?.takeIf { it.isNotBlank() }?.let {
			context.getString(R.string.week_s, it)
		} ?: ""

	fun formatCourseDetail(
		context: Context,
		place: String?,
		timeText: String?,
	): String {
		val none = context.getString(R.string.none)
		val safePlace = place?.takeIf { it.isNotBlank() } ?: none
		val safeTime = timeText?.takeIf { it.isNotBlank() } ?: none
		return "${context.getString(R.string.location)}：$safePlace\n${context.getString(R.string.time)}：$safeTime"
	}

	fun agendaPendingIntent(context: Context, flags: Int = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE): PendingIntent =
		PendingIntent.getActivity(
			context,
			0,
			Intent(context, AgendaActivity::class.java),
			flags,
		)

	fun bindRootClick(context: Context, remoteViews: RemoteViews) {
		remoteViews.setOnClickPendingIntent(android.R.id.background, agendaPendingIntent(context))
	}

	fun bindListBehaviors(context: Context, remoteViews: RemoteViews) {
		remoteViews.setEmptyView(R.id.list, R.id.empty_view)
		val template = PendingIntent.getActivity(
			context,
			1,
			Intent(context, AgendaActivity::class.java),
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
		)
		remoteViews.setPendingIntentTemplate(R.id.list, template)
	}

	fun bindCourseItem(
		context: Context,
		view: RemoteViews,
		title: String?,
		detail: String,
		status: String = "after",
		withFillIn: Boolean = false,
	) {
		val finished = status == "before"
		view.setTextViewText(R.id.title, title?.takeIf { it.isNotBlank() } ?: context.getString(R.string.none))
		view.setTextViewText(R.id.content, detail)
		view.setImageViewResource(
			R.id.accent_bar,
			if (finished) R.drawable.widget_divider_muted else R.drawable.widget_divider_background,
		)
		view.setTextColor(
			R.id.title,
			ContextCompat.getColor(
				context,
				if (finished) R.color.widget_text_secondary else R.color.widget_text_primary,
			),
		)
		if (withFillIn) {
			view.setOnClickFillInIntent(R.id.item, Intent())
		}
	}
}
