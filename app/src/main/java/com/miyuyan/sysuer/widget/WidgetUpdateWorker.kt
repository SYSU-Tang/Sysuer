package com.miyuyan.sysuer.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.datastore.preferences.core.edit
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.miyuyan.sysuer.api.DataStoreManager
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonArrayOf
import com.miyuyan.sysuer.model.JwxtModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds

/**
 * 桌面小组件统一调度与去重器：
 * - 复用 [LoadGuard] 控制首页主动触发的即时刷新频率（按 `(学期, 日期)` 去重）；
 * - 课表类小组件（今日/近期/下节）共用同一 WorkManager 唯一任务与同一延时计算器；
 * - 统一广播刷新入口，供 [WidgetUpdateWorker] 与 [DailyWidgetWorker] 复用。
 */
object WidgetUpdateScheduler {
	const val UNIQUE_CLASS_WIDGET_WORK = "ClassWidgetsUpdate"
	const val UNIQUE_DAILY_WIDGET_WORK = "DailyWidgetsUpdate"
	const val KEY_COMPONENT = "component"
	const val KEY_COMPONENTS = "components"
	const val MIN_SCHEDULE_DELAY_MILLIS = 60_000L

	val CLASS_WIDGET_NAMES: Array<String> = arrayOf(
		"TodayClassWidget",
		"RecentClassWidget",
		"NextClassWidget",
	)

	private val DATE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
	private val immediateUpdateGuard = LoadGuard<Pair<String, LocalDate>>()

	/** 复用 [LoadGuard] 判断今日该学期是否需要由首页触发一次即时小组件刷新。 */
	fun shouldEnqueueImmediate(term: String, date: LocalDate = LocalDate.now()): Boolean {
		val key = term to date
		return if (immediateUpdateGuard.tryStart(key)) {
			immediateUpdateGuard.markLoaded(key)
			true
		} else {
			false
		}
	}

	/** 计算距离次日 00:00 的毫秒数（至少为 [MIN_SCHEDULE_DELAY_MILLIS]）。 */
	fun millisUntilNextDay(now: LocalDateTime = LocalDateTime.now()): Long {
		val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
		return Duration.between(now, nextMidnight).toMillis().coerceAtLeast(MIN_SCHEDULE_DELAY_MILLIS)
	}

	/**
	 * 统一计算下一次课表小组件刷新延时：
	 * 取缓存课程中所有尚未到来时刻（开始/结束）以及次日 00:00 的最早正值，避免多组件各自维护计时器或负延时循环。
	 */
	fun resolveNextUpdateDelayMillis(
		cachedData: JsonArray,
		now: LocalDateTime = LocalDateTime.now(),
	): Long {
		val maxDelay = millisUntilNextDay(now)
		var earliest = maxDelay
		val coursesObj = cachedData.getOrNull(2) as? JsonObject
		if (coursesObj?.getInteger("code") == 200) {
			coursesObj.getJsonArray("data")?.forEach { element ->
				val item = element as? JsonObject ?: return@forEach
				val dateText = item.getString("teachingDate") ?: return@forEach
				for (timeKey in arrayOf("startTime", "endTime")) {
					val timeText = item.getString(timeKey) ?: continue
					val candidate = runCatching {
						LocalDateTime.parse("$dateText $timeText", DATE_TIME_FORMATTER)
					}.getOrNull() ?: continue
					val delta = Duration.between(now, candidate).toMillis()
					if (delta > 0L && delta < earliest) {
						earliest = delta
					}
				}
			}
		}
		return earliest.coerceAtLeast(MIN_SCHEDULE_DELAY_MILLIS)
	}

	/** 首页加载学期后按 [LoadGuard] 去重，立即合并刷新全部课表小组件。 */
	fun enqueueImmediateClassWidgets(context: Context, term: String) {
		if (term.isEmpty() || !shouldEnqueueImmediate(term)) return
		val request = OneTimeWorkRequest.Builder(WidgetUpdateWorker::class.java)
			.setConstraints(networkConstraints())
			.setInputData(
				Data.Builder()
					.putStringArray(KEY_COMPONENTS, arrayOf<String?>(*CLASS_WIDGET_NAMES))
					.build()
			)
			.build()
		WorkManager.getInstance(context).enqueueUniqueWork(
			UNIQUE_CLASS_WIDGET_WORK,
			ExistingWorkPolicy.REPLACE,
			request,
		)
	}

	/** 小组件 `onUpdate` 统一调度下一次共享刷新任务，避免各组件重复请求同一课表接口。 */
	fun scheduleNextClassWidgets(
		context: Context,
		cachedData: JsonArray,
		policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP,
	) {
		val delayMillis = resolveNextUpdateDelayMillis(cachedData)
		val request = OneTimeWorkRequest.Builder(WidgetUpdateWorker::class.java)
			.setConstraints(networkConstraints())
			.setInputData(
				Data.Builder()
					.putStringArray(KEY_COMPONENTS, arrayOf<String?>(*CLASS_WIDGET_NAMES))
					.build()
			)
			.setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
			.build()
		WorkManager.getInstance(context).enqueueUniqueWork(
			UNIQUE_CLASS_WIDGET_WORK,
			policy,
			request,
		)
	}

	/** 当所有课表类小组件都已从桌面移除时，取消共享后台刷新任务。 */
	fun cancelClassWidgetsIfUnused(context: Context) {
		val manager = AppWidgetManager.getInstance(context)
		val hasAny = CLASS_WIDGET_NAMES.any { name ->
			val clazz = runCatching {
				Class.forName("${context.packageName}.widget.$name")
			}.getOrNull() ?: return@any false
			manager.getAppWidgetIds(ComponentName(context, clazz)).isNotEmpty()
		}
		if (!hasAny) {
			WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_CLASS_WIDGET_WORK)
		}
	}

	/** 明日课表（门户数据源）统一使用唯一任务按次日零点调度。 */
	fun scheduleDailyWidget(context: Context) {
		val request = OneTimeWorkRequest.Builder(DailyWidgetWorker::class.java)
			.setConstraints(networkConstraints())
			.setInitialDelay(millisUntilNextDay(), TimeUnit.MILLISECONDS)
			.build()
		WorkManager.getInstance(context).enqueueUniqueWork(
			UNIQUE_DAILY_WIDGET_WORK,
			ExistingWorkPolicy.KEEP,
			request,
		)
	}

	fun broadcastUpdate(context: Context, widgetClass: Class<*>) {
		val appWidgetIds = AppWidgetManager.getInstance(context)
			.getAppWidgetIds(ComponentName(context, widgetClass))
		if (appWidgetIds.isEmpty()) return
		context.sendBroadcast(
			Intent(context, widgetClass)
				.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
				.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
		)
	}

	fun broadcastUpdateByName(context: Context, name: String?) {
		if (name.isNullOrBlank()) return
		val widgetClass = runCatching {
			Class.forName("${context.packageName}.widget.$name")
		}.getOrNull() ?: return
		broadcastUpdate(context, widgetClass)
	}

	private fun networkConstraints(): Constraints =
		Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
}

/**
 * 桌面小组件数据更新：经 WebVPN 拉取学期、当前周次与今日课表写入 DataStore 后广播刷新。
 * 请求串行依赖（周次与课表依赖学期），使用 [JwxtModel.executeAndWait] 等待含登录重试在内的
 * 最终结果；瞬时失败交由 WorkManager 退避重试。
 */
class WidgetUpdateWorker(context: Context, workerParams: WorkerParameters) :
	CoroutineWorker(context, workerParams) {

	private sealed interface FetchResult {
		data class Success(val data: JsonArray) : FetchResult
		data object AccountLocked : FetchResult
	}

	override suspend fun doWork(): Result {
		val model = JwxtModel(applicationContext)
		return try {
			val fetchResult = withTimeout(WORK_TIMEOUT_MILLIS.milliseconds) { fetch(model) }
			val networkData = when (fetchResult) {
				is FetchResult.Success -> fetchResult.data
				FetchResult.AccountLocked -> return Result.failure()
			}
			DataStoreManager.getInstance(applicationContext).edit { prefs ->
				prefs[DataStoreManager.TODAY_CLASS] = networkData.toString()
			}
			val widgetName = inputData.getString(WidgetUpdateScheduler.KEY_COMPONENT)
			val widgetNames = inputData.getNullableStringArray(WidgetUpdateScheduler.KEY_COMPONENTS)
			when {
				widgetName != null -> WidgetUpdateScheduler.broadcastUpdateByName(applicationContext, widgetName)
				widgetNames != null -> widgetNames.forEach {
					WidgetUpdateScheduler.broadcastUpdateByName(applicationContext, it)
				}
				else -> WidgetUpdateScheduler.CLASS_WIDGET_NAMES.forEach {
					WidgetUpdateScheduler.broadcastUpdateByName(applicationContext, it)
				}
			}
			Result.success()
		} catch (_: Exception) {
			Result.retry()
		} finally {
			model.dispose()
		}
	}

	private fun isAccountLocked(response: JsonObject): Boolean =
		response.getInteger("code") == JwxtModel.CODE_ACCOUNT_LOCKED

	private suspend fun fetch(model: JwxtModel): FetchResult = coroutineScope {
		val termResponse = model.executeAndWait("jwxt/base-info/acadyearterm/showNewAcadlist", code = 0)
		if (isAccountLocked(termResponse)) return@coroutineScope FetchResult.AccountLocked
		val term = termResponse.getJsonObject("data")?.getString("acadYearSemester")
		val week = async {
			model.executeAndWait(
					"jwxt/timetable-search/classTableInfo/getDateWeekly?academicYear=$term",
					code = 1
			)
		}
		val courses = async {
			model.executeAndWait(
					"jwxt/timetable-search/classTableInfo/queryTodayStudentClassTable?academicYear=$term",
					code = 2
			)
		}
		val weekResponse = week.await()
		val coursesResponse = courses.await()
		if (isAccountLocked(weekResponse) || isAccountLocked(coursesResponse)) {
			return@coroutineScope FetchResult.AccountLocked
		}
		FetchResult.Success(jsonArrayOf(termResponse, weekResponse, coursesResponse))
	}

	companion object {
		/** 整体超时上限：含登录重试的等待，超时按失败退避重试 */
		private const val WORK_TIMEOUT_MILLIS = 60_000L
	}
}
