package com.miyuyan.sysuer.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import androidx.core.widget.RemoteViewsCompat
import androidx.core.widget.RemoteViewsCompat.setRemoteAdapter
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
import java.time.LocalDateTime
import java.util.concurrent.Executors

class RecentClassWidget : AppWidgetProvider() {
	override fun onUpdate(
		context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray
	) {
		val pendingResult = goAsync()
		Executors.newSingleThreadExecutor().execute {
			try {
				val cachedData = runBlocking {
					DataStoreManager.getInstance(context.applicationContext).data.first()[DataStoreManager.TODAY_CLASS]?.let {
						parseJsonArray(it)
					} ?: JsonArray(emptyList())
				}
				val remoteViews = RemoteViews(context.packageName, R.layout.widget_today_class)
				cachedData.forEachIndexed { i, d ->
					(d as? JsonObject)?.let { obj -> handlerMessage(i, obj, context, remoteViews) }
				}
				WidgetUiHelper.bindRootClick(context, remoteViews)
				WidgetUiHelper.bindListBehaviors(context, remoteViews)
				appWidgetIds.forEach {
					appWidgetManager.updateAppWidget(it, remoteViews)
				}
				WidgetUpdateScheduler.scheduleNextClassWidgets(context, cachedData)
			} catch (_: Exception) {
			} finally {
				pendingResult.finish()
			}
		}
	}

	override fun onDeleted(context: Context, appWidgetIds: IntArray) {
		WidgetUpdateScheduler.cancelClassWidgetsIfUnused(context)
		super.onDeleted(context, appWidgetIds)
	}

	fun handlerMessage(
		what: Int, response: JsonObject, context: Context, remoteViews: RemoteViews
	) {
		if (response.getInteger("code") != 200) return
		when (what) {
			2 -> {
				var lastDate: LocalDateTime? = null
				val items = RemoteViewsCompat.RemoteCollectionItems.Builder()
				response.getJsonArray("data")?.forEach { e ->
					val raw = e as? JsonObject ?: return@forEach
					if ("RT" != raw.getString("useflag")) return@forEach
					val status = WidgetUiHelper.getTimePosition(
						"${raw.getString("teachingDate")} ${raw.getString("startTime")}",
						"${raw.getString("teachingDate")} ${raw.getString("endTime")}",
					)
					val date = WidgetUiHelper.parseDateTime(
						"${raw.getString("teachingDate")} ${raw.getString("startTime")}",
					)
					if (date != null && (lastDate == null || lastDate.isBefore(date))) {
						lastDate = date
						val item = raw
							.withPut("status", status)
							.withPut("time", "${raw.getString("startTime")}~${raw.getString("endTime")}")
						val view = RemoteViews(context.packageName, R.layout.widget_item)
						val detail = WidgetUiHelper.formatCourseDetail(
							context,
							item.getString("teachingPlace"),
							"${item.getString("teachingDate").orEmpty()} ${item.getString("time").orEmpty()}".trim(),
						)
						WidgetUiHelper.bindCourseItem(
							context,
							view,
							item.getString("courseName"),
							detail,
							status,
							withFillIn = true,
						)
						items.addItem(View.generateViewId().toLong(), view)
					}
				}
				setRemoteAdapter(
					context, remoteViews, R.layout.widget_item, R.id.list, items.build()
				)
			}

			0 -> remoteViews.setTextViewText(
				R.id.day,
				WidgetUiHelper.formatTermDate(
					context,
					response.getJsonObject("data")?.getString("acadYearSemester"),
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
		remoteViews.setTextViewText(R.id.widget_name, context.getString(R.string.recent_class))
	}
}
