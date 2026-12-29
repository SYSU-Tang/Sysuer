package com.miyuyan.sysuer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import androidx.core.widget.RemoteViewsCompat
import androidx.core.widget.RemoteViewsCompat.setRemoteAdapter
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager.Companion.getInstance
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.academic.AgendaActivity
import com.miyuyan.sysuer.api.DataStoreManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.function.Consumer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.parseJsonArray
import com.miyuyan.sysuer.api.withPut

class TodayClassWidget : AppWidgetProvider() {
	override fun onUpdate(
		context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray
	) {
		val pendingResult = goAsync()
		Executors.newSingleThreadExecutor().execute {
			try {
				val cachedData = runBlocking {
					DataStoreManager.getInstance(context.applicationContext).data.first()[DataStoreManager.TODAY_CLASS]?.let {
						parseJsonArray(
								it
						)
					} ?: JsonArray(emptyList())
				}
				val remoteViews = RemoteViews(context.packageName, R.layout.widget_today_class)
				cachedData.forEachIndexed { i, d ->
					(d as? JsonObject)?.let { obj -> handlerMessage(i, obj, context, remoteViews) }
				}
				appWidgetIds.forEach {
					appWidgetManager.updateAppWidget(it, remoteViews)
				}
				getInstance(context).enqueueUniqueWork(
						"TodayClassWidget",
						ExistingWorkPolicy.KEEP,
						OneTimeWorkRequest.Builder(WidgetUpdateWorker::class.java).setConstraints(
								Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
									.build()
						).setInputData(
								Data.Builder().putString("component", "TodayClassWidget").build()
						).setInitialDelay((24 - LocalTime.now().hour).toLong(), TimeUnit.HOURS)
							.build()
				)
			} catch (_: Exception) {
			} finally {
				pendingResult.finish()
			}
		}
	}

	fun getTimePosition(from: String?, to: String?): String {
		val now = LocalDateTime.now()
		val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
		return if (now.isBefore(LocalDateTime.parse(from, formatter))) "after" else if (now.isAfter(
					LocalDateTime.parse(to, formatter)
			)
		) "before" else "in"
	}

	fun handlerMessage(
		what: Int, response: JsonObject, context: Context, remoteViews: RemoteViews
	) {
		if (response.getInteger("code") == 200) {
			when (what) {
				2 -> {
					val beforeArray = mutableListOf<JsonObject?>()
					val items = RemoteViewsCompat.RemoteCollectionItems.Builder()
					response.getJsonArray("data")?.forEach { e ->
						val raw = e as? JsonObject ?: return@forEach
						val status = getTimePosition(
								raw.getString("teachingDate") + " " + raw.getString("startTime"),
								raw.getString("teachingDate") + " " + raw.getString("endTime")
						)
						val item = raw
							.withPut("status", status)
							.withPut("time", "${raw.getString("startTime")}~${raw.getString("endTime")}")
						val flag = raw.getString("useflag")
						if ("TD" == flag) {
							if (status == "before") beforeArray.add(item)
							val view = RemoteViews(context.packageName, R.layout.widget_item)
							view.setTextViewText(
									R.id.content,
									"${context.getString(R.string.location)}：${item.getString("teachingPlace")}\n${
										context.getString(R.string.time)
									}：${item.getString("teachingDate")} ${item.getString("time")}"
							)
							view.setTextViewText(R.id.title, item.getString("courseName"))
							items.addItem(View.generateViewId().toLong(), view)
						}
					}
					setRemoteAdapter(
							context, remoteViews, R.layout.widget_item, R.id.list, items.build()
					)
					remoteViews.setScrollPosition(R.id.list, beforeArray.size)
				}

				0 -> remoteViews.setTextViewText(
						R.id.day, "${
					response.getJsonObject("data")?.getString("acadYearSemester")
				} ${
					LocalDate.now().format(DateTimeFormatter.ofPattern("MM.dd"))
				}周${
					context.resources.getStringArray(R.array.week_values)[LocalDate.now()
						.getDayOfWeek().value - 1]
				}"
				)

				1 -> remoteViews.setTextViewText(
						R.id.week, String.format(
						context.getString(R.string.week_s),
						response.getJsonArray("data")?.getJsonObject(0)?.getString("weekTimes")
				)
				)
			}
			remoteViews.setOnClickPendingIntent(
					android.R.id.background, PendingIntent.getActivity(
					context,
					0,
					Intent(context, AgendaActivity::class.java),
					PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
			)
			)
			remoteViews.setTextViewText(R.id.widget_name, context.getString(R.string.today_class))
		}
	}
}
