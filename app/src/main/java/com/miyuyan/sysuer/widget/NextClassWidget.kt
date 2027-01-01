package com.miyuyan.sysuer.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import android.widget.RemoteViews
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.DataStoreManager
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.parseJsonArray
import com.miyuyan.sysuer.api.withPut
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import java.util.concurrent.Executors

class NextClassWidget : AppWidgetProvider() {
	override fun onUpdate(
		context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray
	) {
		updateWidgets(context, appWidgetManager, appWidgetIds)
	}

	override fun onAppWidgetOptionsChanged(
		context: Context,
		appWidgetManager: AppWidgetManager,
		appWidgetId: Int,
		newOptions: Bundle,
	) {
		super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
		updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
	}

	override fun onDeleted(context: Context, appWidgetIds: IntArray) {
		WidgetUpdateScheduler.cancelClassWidgetsIfUnused(context)
		super.onDeleted(context, appWidgetIds)
	}

	private fun updateWidgets(
		context: Context,
		appWidgetManager: AppWidgetManager,
		appWidgetIds: IntArray,
	) {
		val pendingResult = goAsync()
		Executors.newSingleThreadExecutor().execute {
			try {
				val cachedData = runBlocking {
					DataStoreManager.getInstance(context.applicationContext).data.first()[DataStoreManager.TODAY_CLASS]?.let {
						parseJsonArray(it)
					} ?: JsonArray(emptyList())
				}
				appWidgetIds.forEach { widgetId ->
					val options = appWidgetManager.getAppWidgetOptions(widgetId)
					val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120)
					val isCompact = minHeight in 1 until WidgetUiHelper.COMPACT_HEIGHT_THRESHOLD_DP
					val layoutRes = if (isCompact) R.layout.widget_next_class_compact else R.layout.widget_next_class
					val remoteViews = RemoteViews(context.packageName, layoutRes)
					cachedData.forEachIndexed { index, v ->
						(v as? JsonObject)?.let { obj ->
							handlerMessage(index, obj, context, remoteViews, isCompact)
						}
					}
					WidgetUiHelper.bindRootClick(context, remoteViews)
					appWidgetManager.updateAppWidget(widgetId, remoteViews)
				}
				WidgetUpdateScheduler.scheduleNextClassWidgets(context, cachedData)
			} catch (_: Exception) {
			} finally {
				pendingResult.finish()
			}
		}
	}

	private fun handlerMessage(
		what: Int,
		response: JsonObject,
		context: Context,
		remoteViews: RemoteViews,
		isCompact: Boolean,
	) {
		if (response.getInteger("code") != 200) return
		when (what) {
			2 -> {
				val todayCourse = mutableListOf<JsonObject>()
				val tomorrowCourse = mutableListOf<JsonObject>()
				val beforeArray = mutableListOf<JsonObject>()
				val afterArray = mutableListOf<JsonObject>()
				response.getJsonArray("data")?.forEach { e ->
					val raw = e as? JsonObject ?: return@forEach
					val status = WidgetUiHelper.getTimePosition(
						"${raw.getString("teachingDate")} ${raw.getString("startTime")}",
						"${raw.getString("teachingDate")} ${raw.getString("endTime")}",
					)
					val item = raw
						.withPut("status", status)
						.withPut("time", "${raw.getString("startTime")}~${raw.getString("endTime")}")
					val flag = raw.getString("useflag")
					if ("TD" == flag) {
						(if (status == "before") beforeArray else afterArray).add(item)
						todayCourse.add(item)
					} else {
						tomorrowCourse.add(item)
					}
				}
				val next = when {
					afterArray.isNotEmpty() -> todayCourse.getOrNull(beforeArray.size)
					tomorrowCourse.isNotEmpty() -> tomorrowCourse.firstOrNull()
					else -> null
				}
				if (next != null) {
					val detail = if (isCompact) {
						"${next.getString("teachingPlace").orEmpty()} · ${next.getString("time").orEmpty()}".trim(' ', '·')
					} else {
						WidgetUiHelper.formatCourseDetail(
							context,
							next.getString("teachingPlace"),
							"${next.getString("teachingDate").orEmpty()} ${next.getString("time").orEmpty()}".trim(),
						)
					}
					WidgetUiHelper.bindCourseItem(
						context,
						remoteViews,
						next.getString("courseName"),
						detail,
						next.getString("status") ?: "after",
					)
				} else {
					WidgetUiHelper.bindCourseItem(
						context,
						remoteViews,
						context.getString(R.string.no_class),
						context.getString(R.string.widget_empty_class),
						"before",
					)
				}
			}

			0 -> remoteViews.setTextViewText(
				R.id.day,
				WidgetUiHelper.formatTermDate(
					context,
					response.getJsonObject("data")?.getString("acadYearSemester"),
					compact = true,
				),
			)

			1 -> remoteViews.setTextViewText(
				R.id.week,
				WidgetUiHelper.formatWeekLabel(
					context,
					response.getJsonArray("data")?.getJsonObject(0)?.getString("weekTimes"),
				),
			)
		}
	}
}
