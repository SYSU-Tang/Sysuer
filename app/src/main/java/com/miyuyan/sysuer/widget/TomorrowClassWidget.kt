package com.miyuyan.sysuer.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.View
import android.widget.RemoteViews
import androidx.core.widget.RemoteViewsCompat
import androidx.core.widget.RemoteViewsCompat.setRemoteAdapter
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.HttpManager
import com.miyuyan.sysuer.api.TargetUrl
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.parseJsonObject
import kotlinx.serialization.json.JsonObject
import java.time.LocalDate

class TomorrowClassWidget : AppWidgetProvider() {
	lateinit var http: HttpManager
	override fun onUpdate(
		context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray
	) {
		super.onUpdate(context, appWidgetManager, appWidgetIds)
		val contextUtil = ContextUtil(context)
		http = HttpManager().apply {
			handler = object : Handler(Looper.getMainLooper()) {
				override fun handleMessage(msg: Message) {
					if (msg.what != -1 && msg.data.getBoolean("isJSON")) {
						val response = parseJsonObject(msg.obj as String?)
						val remoteViews =
							RemoteViews(context.packageName, R.layout.widget_today_class)
						if (response?.getJsonObject("meta")?.getInteger("statusCode") == 200) {
							val data = response.getJsonObject("data") ?: return
							if (msg.what == 0) {
								remoteViews.setTextViewText(R.id.day, data.getString("chooseTime").orEmpty())
								val items = RemoteViewsCompat.RemoteCollectionItems.Builder()
								val list = data.getJsonArray("list")
								if (list != null) {
									list.forEach { e ->
										val item = e as? JsonObject ?: return@forEach
										val view =
											RemoteViews(context.packageName, R.layout.widget_item)
										val detail = WidgetUiHelper.formatCourseDetail(
											context,
											item.getString("place"),
											item.getString("timeZone"),
										)
										WidgetUiHelper.bindCourseItem(
											context,
											view,
											item.getString("title"),
											detail,
											withFillIn = true,
										)
										items.addItem(View.generateViewId().toLong(), view)
									}
									setRemoteAdapter(
										context,
										remoteViews,
										R.layout.widget_item,
										R.id.list,
										items.build(),
									)
									WidgetUpdateScheduler.scheduleDailyWidget(context)
									remoteViews.setTextViewText(
										R.id.week,
										context.getString(R.string.widget_total_classes, list.size),
									)
								}
							}
							WidgetUiHelper.bindRootClick(context, remoteViews)
							WidgetUiHelper.bindListBehaviors(context, remoteViews)
							remoteViews.setTextViewText(
								R.id.widget_name, context.getString(R.string.tomorrow_class),
							)
							appWidgetIds.forEach {
								appWidgetManager.updateAppWidget(it, remoteViews)
							}
						}
					} else contextUtil.login(TargetUrl.PORTAL) { tomorrowSchedule() }
				}
			}
		}
		tomorrowSchedule()
	}

	private fun tomorrowSchedule() {
		val tomorrow = LocalDate.now().plusDays(1)
		http.postRequest(
			"https://mportal.sysu.edu.cn/newClient/api/schedule/newSchedule/getNextDaySchedule",
			"{\"types\":[],\"startTime\":\"$tomorrow\",\"endTime\":\"${tomorrow.plusDays(1)}\"}",
			0,
		)
	}
}
