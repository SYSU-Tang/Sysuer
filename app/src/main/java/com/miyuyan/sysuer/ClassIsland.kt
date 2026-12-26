package com.miyuyan.sysuer

import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.PendingIntent.FLAG_IMMUTABLE
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.app.PendingIntent.getActivity
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.graphics.drawable.Icon
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_HIGH
import androidx.core.app.NotificationCompat.ProgressStyle
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.NotificationManagerCompat.from
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.core.graphics.drawable.IconCompat
import androidx.work.WorkManager
import com.miyuyan.sysuer.R.color.md_theme_onPrimaryContainer
import com.miyuyan.sysuer.R.color.md_theme_primary
import com.miyuyan.sysuer.R.color.md_theme_secondary
import com.miyuyan.sysuer.R.drawable.book
import com.miyuyan.sysuer.R.drawable.warning
import com.miyuyan.sysuer.R.string.hour
import com.miyuyan.sysuer.R.string.immediate_class
import com.miyuyan.sysuer.R.string.location
import com.miyuyan.sysuer.R.string.minute
import com.miyuyan.sysuer.R.string.next_class
import com.miyuyan.sysuer.R.string.next_class_time
import com.miyuyan.sysuer.R.string.no_class
import com.miyuyan.sysuer.R.string.remaining_class_time
import com.miyuyan.sysuer.R.string.second
import com.miyuyan.sysuer.R.string.time
import com.miyuyan.sysuer.academic.CourseScheduleActivity
import com.miyuyan.sysuer.home.CourseInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds

object ClassIsland {
	private const val CHANNEL_ID = "course_schedule_channel"
	private const val CHANNEL_NAME = "课程表通知"
	private const val NOTIFICATION_ID = 1001
	private const val TICK_WORK_NAME = "class_island_tick"

	internal const val IN_CLASS_TICK_INTERVAL_MILLIS = 30_000L
	internal const val COUNTDOWN_THRESHOLD_SECONDS = 60L
	internal const val BEFORE_CLASS_THRESHOLD_MINUTES = 30L

	private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
	private val tickLock = Any()

	enum class CourseState {
		NO_CLASS_TODAY, BEFORE_CLASS, IN_CLASS, BREAK
	}

	data class IslandCourse(
		val courseName: String,
		val teachingPlace: String,
		val teachingDate: String,
		val startTime: String,
		val endTime: String,
		val startClassTimes: String,
		val endClassTimes: String
	) {
		val startDateTime: LocalDateTime
			get() = LocalDateTime.parse("$teachingDate $startTime", dateTimeFormatter)
		val endDateTime: LocalDateTime
			get() = LocalDateTime.parse("$teachingDate $endTime", dateTimeFormatter)
	}

	data class StateResult(
		val state: CourseState,
		val now: LocalDateTime,
		val current: IslandCourse? = null,
		val prev: IslandCourse? = null,
		val next: IslandCourse? = null,
		val totalMillis: Long = 0L,
		val elapsedMillis: Long = 0L,
		val remainingMinutes: Long = 0L,
		val remainingSeconds: Long = 0L
	) {
		val progress: Float
			get() = if (totalMillis > 0L) {
				(elapsedMillis.toFloat() / totalMillis).coerceIn(0f, 1f)
			} else 0f
	}

	private val _state = MutableStateFlow<StateResult?>(null)
	val state: StateFlow<StateResult?> = _state.asStateFlow()

	private var tickJob: Job? = null

	@Volatile
	private var cachedTodayCourses: List<CourseInfo> = emptyList()

	@Volatile
	private var cachedRecentCourses: List<CourseInfo> = emptyList()

	/**
	 * 将CourseInfo转换为IslandCourse
	 * @return IslandCourse
	 * */
	private fun CourseInfo.toIslandCourseOrNull(): IslandCourse? = runCatching {
		IslandCourse(
				courseName = courseName,
				teachingPlace = location,
				teachingDate = date,
				startTime = startTime,
				endTime = endTime,
				startClassTimes = startSection.toString(),
				endClassTimes = endSection.toString()
		).also {
			it.startDateTime
			it.endDateTime
		}
	}.getOrNull()

	/**
	 * 根据今日课表和近日课表计算课程状态
	 * @param todayCourses 今日课程
	 * @param recentCourses 近日课程
	 * @param now 当前时间快照
	 * */
	fun calculateState(
		todayCourses: List<CourseInfo>,
		recentCourses: List<CourseInfo>,
		now: LocalDateTime = LocalDateTime.now()
	): StateResult {
		if (todayCourses.isEmpty()) {
			val tomorrowFirst = recentCourses.firstOrNull()?.toIslandCourseOrNull()
			return StateResult(CourseState.NO_CLASS_TODAY, now = now, next = tomorrowFirst)
		}
		val today = todayCourses.mapNotNull { it.toIslandCourseOrNull() }.sortedBy { it.startDateTime }

		// 左闭右开 [start, end)，与 DashboardViewModel 状态判断保持一致
		val inClass = today.firstOrNull {
			!now.isBefore(it.startDateTime) && now.isBefore(it.endDateTime)
		}
		if (inClass != null) {
			val totalMillis =
				Duration.between(inClass.startDateTime, inClass.endDateTime).toMillis().coerceAtLeast(1L)
			val elapsedMillis =
				Duration.between(inClass.startDateTime, now).toMillis().coerceIn(0L, totalMillis)
			val remainingDuration = Duration.between(now, inClass.endDateTime)
			val remainingMins = remainingDuration.toMinutes().coerceAtLeast(0L)
			val remainingSecs = remainingDuration.seconds.coerceAtLeast(0L)
			return StateResult(
					CourseState.IN_CLASS,
					now = now,
					current = inClass,
					totalMillis = totalMillis,
					elapsedMillis = elapsedMillis,
					remainingMinutes = remainingMins,
					remainingSeconds = remainingSecs
			)
		}

		val nextCourse = today.firstOrNull { it.startDateTime.isAfter(now) }
		if (nextCourse != null) {
			val remainingDuration = Duration.between(now, nextCourse.startDateTime)
			val remainingToNext = remainingDuration.toMinutes().coerceAtLeast(0L)
			val remainingSecs = remainingDuration.seconds.coerceAtLeast(0L)
			return StateResult(
					if (remainingToNext <= BEFORE_CLASS_THRESHOLD_MINUTES) {
						CourseState.BEFORE_CLASS
					} else {
						CourseState.BREAK
					},
					now = now,
					next = nextCourse,
					remainingMinutes = remainingToNext,
					remainingSeconds = remainingSecs
			)
		}

		val recent = recentCourses.firstOrNull()?.toIslandCourseOrNull()
		return StateResult(CourseState.NO_CLASS_TODAY, now = now, next = recent)
	}

	/**
	 * 计算距离下一次统一刷新的等待毫秒数；返回 null 表示无需继续计时。
	 */
	internal fun computeNextDelayMillis(
		result: StateResult,
		now: LocalDateTime = result.now
	): Long? {
		if (result.state == CourseState.NO_CLASS_TODAY) return null

		val millisInSecond = now.nano / 1_000_000L
		val millisInMinute = now.second * 1_000L + millisInSecond

		val isFinalMinute = (result.state == CourseState.IN_CLASS || result.state == CourseState.BEFORE_CLASS) &&
			result.remainingSeconds <= COUNTDOWN_THRESHOLD_SECONDS

		val tickDelay = when {
			isFinalMinute -> 1_000L - millisInSecond
			result.state == CourseState.IN_CLASS ->
				IN_CLASS_TICK_INTERVAL_MILLIS - (millisInMinute % IN_CLASS_TICK_INTERVAL_MILLIS)
			else -> 60_000L - millisInMinute
		}

		val boundaryCandidates = when (result.state) {
			CourseState.IN_CLASS -> {
				val end = result.current?.endDateTime
				listOfNotNull(end, end?.minusSeconds(COUNTDOWN_THRESHOLD_SECONDS))
			}

			CourseState.BEFORE_CLASS -> {
				val start = result.next?.startDateTime
				listOfNotNull(start, start?.minusSeconds(COUNTDOWN_THRESHOLD_SECONDS))
			}

			CourseState.BREAK -> {
				val start = result.next?.startDateTime
				listOfNotNull(start, start?.minusMinutes(BEFORE_CLASS_THRESHOLD_MINUTES))
			}
		}
		val boundaryDelay = boundaryCandidates
			.map { Duration.between(now, it).toMillis() }
			.filter { it > 0L }
			.minOrNull()

		return listOfNotNull(tickDelay, boundaryDelay)
			.filter { it > 0L }
			.minOrNull()
			?.coerceAtLeast(1L) ?: 1_000L
	}

	/**
	 * 取消通知并停止统一计时器
	 * @param context 上下文
	 * */
	@JvmStatic
	fun cancelNotification(context: Context) {
		synchronized(tickLock) {
			tickJob?.cancel()
			tickJob = null
		}
		clearNotification(context.applicationContext)
	}

	private fun clearNotification(appContext: Context) {
		from(appContext).cancel(NOTIFICATION_ID)
		runCatching { WorkManager.getInstance(appContext).cancelUniqueWork(TICK_WORK_NAME) }
	}

	/**
	 * 更新课程数据
	 *
	 * @param todayCourses 今日课程
	 * @param recentCourses 近日课程
	 * */
	@JvmStatic
	fun updateCourseData(
		todayCourses: List<CourseInfo>, recentCourses: List<CourseInfo>
	) {
		cachedTodayCourses = todayCourses
		cachedRecentCourses = recentCourses
	}

	/**
	 * 启动/重置统一计时器，同步驱动通知与面板状态流
	 *
	 * @param context 上下文
	 * */
	@JvmStatic
	fun triggerAndScheduleTick(context: Context) {
		val appContext = context.applicationContext
		createNotificationChannel(appContext)
		// 清理旧版本遗留的 WorkManager 周期任务
		runCatching { WorkManager.getInstance(appContext).cancelUniqueWork(TICK_WORK_NAME) }
		synchronized(tickLock) {
			tickJob?.cancel()
			tickJob = scope.launch {
				while (isActive) {
					val now = LocalDateTime.now()
					val result = calculateState(cachedTodayCourses, cachedRecentCourses, now)
					_state.value = result
					if (result.state == CourseState.NO_CLASS_TODAY) {
						clearNotification(appContext)
						break
					}
					updateNotification(appContext, result)
					val nextDelay = computeNextDelayMillis(result, now) ?: break
					delay(nextDelay.milliseconds)
				}
			}
		}
	}

	private fun updateNotification(context: Context, result: StateResult) {
		val timeString = context.getString(time)
		val locationString = context.getString(location)
		val nextClassString = context.getString(next_class)
		val minuteString = context.getString(minute)
		val hourString = context.getString(hour)
		val secondString = context.getString(second)
		val contentIntent = getActivity(
				context,
				0,
				Intent(
						context, CourseScheduleActivity::class.java
				).setFlags(FLAG_ACTIVITY_CLEAR_TOP or FLAG_ACTIVITY_SINGLE_TOP),
				FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE
		)
		val builder = NotificationCompat.Builder(context, CHANNEL_ID).setSmallIcon(
				IconCompat.createWithResource(context, book).setTint(
						context.getColor(md_theme_onPrimaryContainer)
				)
		).setOngoing(true).setRequestPromotedOngoing(true).setPriority(PRIORITY_HIGH)
			.setOnlyAlertOnce(true).setContentIntent(contentIntent).setAutoCancel(false)

		when (result.state) {
			CourseState.NO_CLASS_TODAY -> return

			CourseState.BEFORE_CLASS -> {
				val course = result.next ?: return
				val mins = result.remainingMinutes
				val secs = result.remainingSeconds
				val isDownCount = secs in 0L..COUNTDOWN_THRESHOLD_SECONDS
				val minsText = when {
					isDownCount -> "$secs$secondString"
					mins <= BEFORE_CLASS_THRESHOLD_MINUTES -> "$mins$minuteString"
					else -> "${mins / 60}$hourString${mins % 60}$minuteString"
				}
				val content = buildString {
					append(
							if (isDownCount) {
								context.getString(
										next_class_time, course.courseName, secs, secondString
								)
							} else {
								context.getString(
										next_class_time, course.courseName, mins, minuteString
								)
							}
					)
					append("$timeString：${course.startTime}~${course.endTime}\n")
					append("$locationString：${course.teachingPlace}\n")
				}
				builder.setLargeIcon(
						Icon.createWithResource(context, warning).setTint(
								context.getColor(md_theme_secondary)
						)
				).setContentTitle("${course.courseName} · $minsText")
					.setShortCriticalText(context.getString(immediate_class))
					.setContentText(content).setStyle(
							NotificationCompat.BigTextStyle().bigText(
									content
							)
					)
			}

			CourseState.IN_CLASS -> {
				val course = result.current ?: return
				val remainingMins = result.remainingMinutes.toInt()
				val remainingSecs = result.remainingSeconds.toInt()
				val isDownCount = result.remainingSeconds in 0L..COUNTDOWN_THRESHOLD_SECONDS
				val remainingDisplay =
					if (isDownCount) "${remainingSecs}$secondString" else "${remainingMins}$minuteString"
				val totalSeconds = (result.totalMillis / 1_000L).coerceAtLeast(1L)
				val elapsedSeconds = (result.elapsedMillis / 1_000L).coerceIn(0L, totalSeconds)
				val remainingSegmentSeconds = (totalSeconds - elapsedSeconds).coerceAtLeast(0L)
				val progressStyle = ProgressStyle()
					.setStyledByProgress(true)
					.setProgress(elapsedSeconds.toInt())
				if (elapsedSeconds > 0L) {
					progressStyle.addProgressSegment(
							ProgressStyle.Segment(elapsedSeconds.toInt()).setColor(
									context.getColor(md_theme_primary)
							)
					)
				}
				if (remainingSegmentSeconds > 0L) {
					progressStyle.addProgressSegment(
							ProgressStyle.Segment(remainingSegmentSeconds.toInt()).setColor(
									context.getColor(md_theme_secondary)
							)
					)
				}
				builder.setContentTitle(course.courseName).setShortCriticalText(remainingDisplay)
					.setContentText(
							if (isDownCount) {
								context.getString(
										remaining_class_time,
										course.courseName,
										remainingSecs,
										secondString
								)
							} else {
								context.getString(
										remaining_class_time,
										course.courseName,
										remainingMins,
										minuteString
								)
							}
					).setStyle(progressStyle)
			}

			CourseState.BREAK -> {
				val next = result.next ?: return
				val content = buildString {
					append(
							context.getString(
									next_class_time,
									next.courseName,
									result.remainingMinutes,
									minuteString
							)
					)
					append("\n")
					append("$timeString：${next.startTime}~${next.endTime}\n")
					append("$locationString：${next.teachingPlace}\n")
				}
				builder.setContentTitle("${nextClassString}：${next.courseName}")
					.setShortCriticalText(context.getString(no_class)).setContentText(
							content
					).setStyle(
							NotificationCompat.BigTextStyle().bigText(
									content
							)
					)
			}
		}

		if (checkSelfPermission(
					context, POST_NOTIFICATIONS
			) == PERMISSION_GRANTED
		) {
			from(context).notify(NOTIFICATION_ID, builder.build())
		}
	}

	/**
	 * 创建通知渠道
	 *
	 * @param context 上下文
	 *
	 * */
	private fun createNotificationChannel(context: Context) {
		from(context).createNotificationChannel(
				NotificationChannelCompat
					.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
					.setDescription("课程表通知提醒").setName(CHANNEL_NAME).build()
		)
	}
}
