package com.miyuyan.sysuer.home

import android.app.PendingIntent
import android.content.ClipData
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Shortcut
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Output
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import com.miyuyan.preference.LocalSharedTransitionEnabled
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager.Companion.getInstance
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.miyuyan.sysuer.ClassIsland
import com.miyuyan.sysuer.MainActivity
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.api.PreferenceViewModel
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.api.TodoManager
import com.miyuyan.sysuer.browser.BrowserActivity
import com.miyuyan.sysuer.home.CourseState.AFTER
import com.miyuyan.sysuer.home.CourseState.BEFORE
import com.miyuyan.sysuer.home.CourseState.IN
import com.miyuyan.sysuer.home.CourseState.TOMORROW
import com.miyuyan.sysuer.preference.NoticePreference
import androidx.compose.material3.SnackbarHostState
import com.miyuyan.sysuer.nav.Agenda
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.CourseDetail
import com.miyuyan.sysuer.nav.CourseSchedule
import com.miyuyan.sysuer.nav.Exam
import com.miyuyan.sysuer.nav.Todo
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import com.miyuyan.sysuer.theme.design.DesignOutlinedCard
import com.miyuyan.sysuer.theme.design.DesignSegmentAction
import com.miyuyan.sysuer.theme.design.DesignSegmentedActionRow
import com.miyuyan.sysuer.theme.design.DesignSegmentedControl
import com.miyuyan.sysuer.theme.design.DesignSheetAction
import com.miyuyan.sysuer.theme.design.DesignVerticalDivider
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import com.miyuyan.sysuer.todo.TodoEntity
import com.miyuyan.sysuer.widget.WidgetUpdateWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import kotlin.math.sqrt
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getIntValue

@Composable
internal fun DashboardScreen(
	dashboardViewModel: DashboardViewModel,
	homeViewModel: HomeViewModel,
	spm: PreferenceViewModel,
	todoManager: TodoManager,
	settingManager: SettingManager,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
	backStack: MutableList<NavKey>,
	snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
	val context = LocalContext.current
	val config = remember(context) { ContextUtil(context) }
	DisposableEffect(config) {
		onDispose { config.dispose() }
	}
	val coroutineScope = rememberCoroutineScope()
	LaunchedEffect(Unit) {
		dashboardViewModel.getTerm()
		homeViewModel.updateDashboardShortcut.collect {
			dashboardViewModel.loadDashboardShortcuts(force = true)
		}
	}
	val term by dashboardViewModel.term.collectAsStateWithLifecycle()
	val week by dashboardViewModel.week.collectAsStateWithLifecycle()
	val totalWeek by dashboardViewModel.totalWeek.collectAsStateWithLifecycle()
	val finalExamWeek by dashboardViewModel.finalExamWeek.collectAsStateWithLifecycle()
	val showWeek18 by dashboardViewModel.isShowWeek18.collectAsStateWithLifecycle()
	val todayCourses by dashboardViewModel.todayCourses.collectAsStateWithLifecycle(emptyList())
	val recentCourses by dashboardViewModel.tomorrowCourses.collectAsStateWithLifecycle(emptyList())
	val week18Exams by dashboardViewModel.week18Exams.collectAsStateWithLifecycle(emptyList())
	val week19Exams by dashboardViewModel.week19Exams.collectAsStateWithLifecycle(emptyList())
	val todayExamIndex by dashboardViewModel.todayExamIndex.collectAsStateWithLifecycle()
	val nextClassIndex by dashboardViewModel.progressCurrent.collectAsStateWithLifecycle()
	val nextClassInfo by dashboardViewModel.nextClassInfo.collectAsStateWithLifecycle()
	val courseProgressState by dashboardViewModel.courseProgressState.collectAsStateWithLifecycle()
	val noticePrefs by dashboardViewModel.noticePrefs.collectAsStateWithLifecycle()
	val settingPrefs by settingManager.settingData.collectAsStateWithLifecycle()
	val noticeEnabled = noticePrefs[NoticePreference.ENABLED] ?: true
	val isBetaUser = remember(settingPrefs) {
		settingManager.developerMode && settingManager.betaCheck
	}
	val notices by dashboardViewModel.notices.collectAsStateWithLifecycle()
	LaunchedEffect(noticeEnabled, isBetaUser) {
		dashboardViewModel.refreshNoticeFilter()
		dashboardViewModel.loadRemoteNotices()
	}
	val clipboard = LocalClipboard.current
	val visibleSections by spm.dashboardLiveData.observeAsState((0..5).map { "$it" }.toMutableSet())
	val selectedSet = visibleSections?.mapNotNull { it?.toIntOrNull() }?.toSet().orEmpty()
	var showActionItem by remember { mutableStateOf<ServiceConfig?>(null) }
	var showOrderDialog by rememberSaveable { mutableStateOf(false) }
	val navigateToCourseDetail by dashboardViewModel.navigateToCourseDetail.collectAsStateWithLifecycle()

	LaunchedEffect(navigateToCourseDetail) {
		navigateToCourseDetail?.let { json ->
			backStack.add(
					CourseDetail(
							json.getString("teachingClassId", ""), json.getString("courseNum", "")
					)
			)
			dashboardViewModel.onNavigatedToCourseDetail()
		}
	}
	LaunchedEffect(term) {
		if (term.isNotEmpty()) dashboardViewModel.getWeek(term)
	}

	DashboardOrderDialog(
			show = showOrderDialog,
			onDismiss = { showOrderDialog = false },
			dashboardViewModel = dashboardViewModel,
	)

	DashboardActionDialog(
			item = showActionItem,
			onDismiss = { showActionItem = null },
			onShowOrder = { showActionItem = null; showOrderDialog = true },
			dashboardViewModel = dashboardViewModel,
			homeViewModel = homeViewModel,
			config = config,
			backStack = backStack,
	)

	val hPad = dimensionResource(R.dimen.horizontal_padding)
	val vPad = dimensionResource(R.dimen.vertical_padding)
	val vMargin = dimensionResource(R.dimen.vertical_margin)
	val bottomOverlay = LocalBottomOverlayPadding.current

	// 将副作用与数据订阅置于 LazyColumn 外部，避免卡片滑出视口时停止加载或丢弃刷新监听
	LaunchedEffect(term) {
		if (term.isNotEmpty() && dashboardViewModel.shouldEnqueueWidgetUpdate(term)) {
			getInstance(context).enqueue(
					OneTimeWorkRequest.Builder(WidgetUpdateWorker::class.java).setInputData(
							Data.Builder().putStringArray(
									"components", arrayOf(
									"TodayClassWidget", "RecentClassWidget", "NextClassWidget"
							)
							).build()
					).build()
			)
		}
	}
	LaunchedEffect(term) {
		if (term.isNotEmpty()) {
			dashboardViewModel.getTodayCourses(term)
		}
	}
	if (4 in selectedSet || isExamWeek(week)) {
		LaunchedEffect(term) {
			if (term.isNotEmpty()) {
				dashboardViewModel.getExamWeekName(term)
			}
		}
		LaunchedEffect(finalExamWeek) {
			if (term.isNotEmpty() && finalExamWeek.isNotEmpty()) {
				dashboardViewModel.getExams(term, finalExamWeek)
			}
		}
	}
	val todoList: List<TodoEntity> = if (5 in selectedSet) {
		val state by todoManager.todoModel.todoList.observeAsState(emptyList())
		val todoRefreshKey = remember { Channel<Unit>(Channel.BUFFERED) }
		LaunchedEffect(Unit) {
			if (todoManager.todoModel.todoList.value == null) {
				todoManager.init()
				todoManager.refresh("status = ?", arrayOf("0"))
			}
			todoRefreshKey.receiveAsFlow().collect {
				todoManager.refresh("status = ?", arrayOf("0"))
			}
		}
		todoManager.refreshListener = { todoRefreshKey.trySend(Unit) }
		state
	} else emptyList()

	LazyColumn(
			modifier = Modifier
				.fillMaxSize()
				.nestedScroll(rememberNestedScrollInteropConnection()),
			contentPadding = PaddingValues(
				start = hPad,
				top = vPad,
				end = hPad,
				bottom = vPad + bottomOverlay,
			),
			verticalArrangement = Arrangement.spacedBy(vMargin)
	) {
		if (noticeEnabled && notices.isNotEmpty()) {
			item(key = "remote_notice", contentType = "remote_notice") {
				NoticeBanner(
					notices = notices,
					onDismiss = { dashboardViewModel.dismissNotice(it) },
					onAction = { notice, action, isEnglish ->
						executeNoticeAction(
							context = context,
							backStack = backStack,
							notice = notice,
							action = action,
							isEnglish = isEnglish,
							coroutineScope = coroutineScope,
							snackbarHostState = snackbarHostState,
						)
					},
				)
			}
		}

		if (0 in selectedSet) item(key = "shortcuts", contentType = "shortcuts") {
			ShortcutSection(
					backStack, dashboardViewModel, homeViewModel
			) { showActionItem = it }
		}

		if (todayCourses.isNotEmpty()) item(key = "today_courses", contentType = "today_courses") {
			TodayCoursesSection(
					todayCourses = todayCourses,
					courseProgressState = courseProgressState,
					todoManager = todoManager,
					backStack = backStack,
			)
		}

		if (1 in selectedSet || 2 in selectedSet) item(key = "schedule", contentType = "schedule") {
			ScheduleSection(
					nextClassInfo = nextClassInfo,
					term = term,
					week = week,
					totalWeek = totalWeek,
					onNextClassClick = {
						backStack.add(if (isExamWeek(week)) Exam else CourseSchedule)
					},
					onTimeCardClick = { backStack.add(Agenda) })
		}

		if (3 in selectedSet) item(key = "courses", contentType = "courses") {
			// CourseSection 输出标题与卡片两个同级节点，用 Column 保持与原 FlowRow 一致的垂直间距
			Column(verticalArrangement = Arrangement.spacedBy(vMargin)) {
				CourseSection(
						todayCourses = todayCourses,
						recentCourses = recentCourses,
						showDate = settingManager.courseDate,
						nextClassIndex = nextClassIndex,
						onCourseClick = {
							backStack.add(it)
						},
						onCourseLongClick = { text ->
							coroutineScope.launch {
								clipboard.setClipEntry(
										ClipData.newPlainText("text", text).toClipEntry()
								)
							}
							config.toast(R.string.copy_successfully)
						},
						onTitleClick = {
							backStack.add(CourseSchedule)
						},
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope
				)
			}
		}

		if (4 in selectedSet) item(key = "exams", contentType = "exams") {
			Column(verticalArrangement = Arrangement.spacedBy(vMargin)) {
				ExamSection(
						week18Exams = week18Exams,
						week19Exams = week19Exams,
						showWeek18 = showWeek18,
						todayExamIndex = todayExamIndex,
						onToggle = { dashboardViewModel.setShowWeek18(it) },
						onExamClick = { json ->
							json.getString("examSubjectName")?.let { dashboardViewModel.getSelectedCourses(it) }
						},
						onExamLongClick = { text ->
							coroutineScope.launch {
								clipboard.setClipEntry(
										ClipData.newPlainText("text", text).toClipEntry()
								)
							}
							config.toast(R.string.copy_successfully)
						},
						onTitleClick = {
							backStack.add(Exam)
						},
						coroutineScope = coroutineScope,
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				)
			}
		}

		if (5 in selectedSet) item(key = "todos", contentType = "todos") {
			Column(verticalArrangement = Arrangement.spacedBy(vMargin)) {
				TodoSection(
						todoList = todoList,
						onViewAllClick = {
							backStack.add(Todo)
						},
						todoManager = todoManager,
						animatedVisibilityScope = animatedVisibilityScope,
						sharedTransitionScope = sharedTransitionScope
				)
			}
		}
	}
}

@Composable
fun TodayCoursesSection(
	todayCourses: List<CourseInfo>,
	todoManager: TodoManager,
	backStack: MutableList<NavKey>,
	courseProgressState: ClassIsland.StateResult? = null,
) {
	if (todayCourses.isEmpty()) return
	val now = courseProgressState?.now ?: remember { LocalDateTime.now() }
	val homeworkTitle = stringResource(R.string.homework)
	var homeworkCourse by remember { mutableStateOf<CourseInfo?>(null) }
	Column {
		todayCourses.forEachIndexed { index, course ->
			TimelineItem(
					course = course,
					onItemClick = {
						backStack.add(
								CourseDetail(
										course.courseNum, course.courseCode
								)
						)
					},
					onAddHomework = {
						// 类型/科目表里还没有对应项时先补上,否则弹窗里的选中项显示不出来
						todoManager.addType(homeworkTitle)
						todoManager.addSubject(course.courseName)
						homeworkCourse = course
					},
					status = course.status,
					now = now,
					isFirst = index == 0,
					isLast = index == todayCourses.lastIndex,
			)
		}
	}
	homeworkCourse?.let { course ->
		val initialTodo = remember(course) {
			TodoEntity(
					title = homeworkTitle,
					todoType = homeworkTitle,
					subject = course.courseName,
					dueDate = DateTimeManager.toDateStringPLus(0),
					ddl = DateTimeManager.toDateStringPLus(7),
			)
		}
		todoManager.TodoDetailSheet(
				initialTodo = initialTodo,
				isAdd = true,
				onDismiss = { homeworkCourse = null },
		)
	}
}

private val timelineFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

@Composable
private fun TimelineItem(
	course: CourseInfo,
	onItemClick: () -> Unit,
	onAddHomework: () -> Unit,
	status: CourseState,
	now: LocalDateTime,
	isFirst: Boolean,
	isLast: Boolean,
) {
	val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
	val startTime = remember(course) {
		LocalDateTime.parse(
				"${course.date} ${course.startTime}", timelineFormatter
		)
	}
	val endTime = remember(course) {
		LocalDateTime.parse(
				"${course.date} ${course.endTime}", timelineFormatter
		)
	}
	val totalMillis = Duration.between(startTime, endTime).toMillis().coerceAtLeast(1L)
	val elapsedMillis = Duration.between(startTime, now).toMillis().coerceIn(0L, totalMillis)
	val remainingMinutes = Duration.between(now, endTime).toMinutes().coerceAtLeast(0L)

	Row(
			modifier = Modifier
				.fillMaxWidth()
				.height(IntrinsicSize.Min)
	) {
		TimelineNode(
				status = status,
				isFirst = isFirst,
				isLast = isLast,
				modifier = Modifier
					.align(Alignment.CenterVertically)
					.fillMaxHeight()
		)
		DesignCard(
				shape = MaterialTheme.shapes.medium,
				onClick = onItemClick,
				colors = CardDefaults.cardColors(
						containerColor = courseStatusContainerColor(status)
				),
				modifier = Modifier
					.fillMaxWidth()
					.padding(vertical = dimensionResource(R.dimen.vertical_padding))
		) {
			Column(
					modifier = Modifier
						.fillMaxWidth()
						.alpha(if (status == BEFORE) 0.58f else 1f)
						.padding(
							vertical = dimensionResource(R.dimen.vertical_padding),
							horizontal = dimensionResource(R.dimen.horizontal_padding)
					),
					verticalArrangement = Arrangement.spacedBy(4.dp)
			) {
				Row(verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween,
						modifier = Modifier.fillMaxWidth()
				) {
					val sectionText = stringResource(
							R.string.section_range, course.startSection, course.endSection
					)
					Text(
							text = "${startTime.format(timeFormatter)}~${
								endTime.format(
										timeFormatter
								)
							}, $sectionText",
							style = MaterialTheme.typography.labelMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant
					)
					when (status) {
						BEFORE -> Text(
								text = stringResource(R.string.course_status_finished),
								style = MaterialTheme.typography.labelSmall,
								color = MaterialTheme.colorScheme.outline
						)

						AFTER, TOMORROW -> Text(
								text = stringResource(R.string.course_status_not_started),
								style = MaterialTheme.typography.labelSmall,
								color = MaterialTheme.colorScheme.onSurface
						)

						IN -> Text(
								text = stringResource(
										R.string.until_class_end, remainingMinutes.toInt()
								),
								style = MaterialTheme.typography.labelSmall,
								color = MaterialTheme.colorScheme.onSurface
						)
					}
				}
				Row(
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween,
						modifier = Modifier.fillMaxWidth()
				) {
					Column(
							verticalArrangement = Arrangement.spacedBy(4.dp)
					) {
						Text(
								text = course.courseName,
								style = MaterialTheme.typography.titleMedium,
						)
						Text(
								text = "${course.location}, ${course.teacher}",
								style = MaterialTheme.typography.bodySmall,
								color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
					IconButton(
							onClick = onAddHomework
					) {
						Icon(
								imageVector = Icons.Rounded.Edit,
								contentDescription = stringResource(R.string.add_homework)
						)
					}
				}
				if (status == IN) {
					LinearWavyProgressIndicator(
							progress = { elapsedMillis.toFloat() / totalMillis },
							modifier = Modifier.fillMaxWidth()
					)
				}
			}
		}
	}
}

/** 时间线节点:竖向轨道 + 圆点,通过状态区分颜色。 */
@Composable
fun TimelineNode(
	status: CourseState, isFirst: Boolean, isLast: Boolean, modifier: Modifier = Modifier
) {
	val lineColor = MaterialTheme.colorScheme.outlineVariant

	val nodeColor = when (status) {
		IN -> MaterialTheme.colorScheme.primary
		BEFORE -> MaterialTheme.colorScheme.outline
		else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
	}

	val filled = status == IN || status == BEFORE

	Canvas(
			modifier = modifier.width(28.dp)
	) {
		val centerX = size.width / 2f
		val centerY = size.height / 2f
		val radius = 6.dp.toPx()
		val strokeWidth = 2.dp.toPx()
		val lineWidth = 2.dp.toPx()
		val halfStroke = strokeWidth / 2f

		// 上半段轨道
		if (!isFirst) {
			drawLine(
					color = lineColor,
					start = Offset(centerX, 0f),
					end = Offset(centerX, centerY - radius),
					strokeWidth = lineWidth
			)
		}

		// 下半段轨道
		if (!isLast) {
			drawLine(
					color = lineColor,
					start = Offset(centerX, centerY + radius),
					end = Offset(centerX, size.height),
					strokeWidth = lineWidth
			)
		}

		// 节点边框
		drawCircle(
				color = nodeColor, radius = radius - halfStroke, style = Stroke(width = strokeWidth)
		)

		// 节点填充
		if (filled) {
			drawCircle(
					color = nodeColor, radius = radius - halfStroke
			)
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardOrderDialog(
	show: Boolean,
	onDismiss: () -> Unit,
	dashboardViewModel: DashboardViewModel,
) {
	if (!show) return
	val shortcuts by dashboardViewModel.orderShortcuts.collectAsStateWithLifecycle()
	val confirmText = stringResource(R.string.confirm)
	val orderText = stringResource(R.string.service_order)
	DesignBottomSheet(
		onDismissRequest = onDismiss,
		title = orderText,
		trailingAction = DesignSheetAction(
			label = confirmText,
			onClick = {
				dashboardViewModel.saveOrderShortcuts()
				onDismiss()
			},
			isPrimary = true,
		),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.bottomSheetVerticalScroll(),
		) {
			shortcuts.forEachIndexed { index, entity ->
				key(entity.shortcutId ?: index) {
					val name = remember(entity.shortcutId) {
						val raw = entity.shortcutJson ?: return@remember ""
						runCatching {
							Json.parseToJsonElement(raw).jsonObject["name"]?.jsonPrimitive?.contentOrNull
						}.getOrNull() ?: ""
					}
					ListItem(overlineContent = {
						Text(
								name,
								maxLines = 1,
								overflow = TextOverflow.Ellipsis,
								style = MaterialTheme.typography.bodyMedium
						)
					}, leadingContent = {
						Row {
							IconButton(onClick = {
								if (index > 0) dashboardViewModel.moveOrderShortcut(
										index, index - 1
								)
							}, enabled = index > 0) {
								Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null)
							}
							IconButton(onClick = {
								if (index < shortcuts.lastIndex) dashboardViewModel.moveOrderShortcut(
										index, index + 1
								)
							}, enabled = index < shortcuts.lastIndex) {
								Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null)
							}
						}
					}) {}
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardActionDialog(
	item: ServiceConfig?,
	onDismiss: () -> Unit,
	onShowOrder: () -> Unit,
	dashboardViewModel: DashboardViewModel,
	homeViewModel: HomeViewModel,
	config: ContextUtil,
	backStack: MutableList<NavKey>,
) {
	if (item == null) return
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val itemId = item.id
	var isServiceCollected by remember { mutableStateOf(false) }
	var isShortcutCollected by remember { mutableStateOf(false) }
	val name = item.name ?: ""
	val description = item.description ?: ""
	val url = item.url ?: ""
	val bodyMarkdown = buildString {
		if (description.isNotBlank()) append(description)
		if (url.isNotBlank()) {
			if (isNotEmpty()) append("\n")
			append("`$url`")
		}
	}

	LaunchedEffect(item) {
		isServiceCollected = dashboardViewModel.isServiceCollected(itemId)
		isShortcutCollected = dashboardViewModel.isDashboardShortcutCollected(itemId)
	}

	DesignBottomSheet(
		onDismissRequest = onDismiss,
		title = name.ifBlank { null },
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.bottomSheetVerticalScroll(),
		) {
			if (bodyMarkdown.isNotEmpty()) {
				DesignCard(
						modifier = Modifier
							.fillMaxWidth()
							.padding(
									horizontal = dimensionResource(R.dimen.horizontal_margin),
									vertical = dimensionResource(R.dimen.vertical_margin)
							),
						shape = MaterialTheme.shapes.medium,
				) {
					Markdown(
							rememberMarkdownState(bodyMarkdown),
							colors = markdownColor(),
							typography = markdownTypography(h3 = MaterialTheme.typography.titleMediumEmphasized),
							modifier = Modifier.padding(dimensionResource(R.dimen.content_padding)),
					)
				}
			}

			FlowRow(
					modifier = Modifier
						.fillMaxWidth()
						.padding(
								horizontal = dimensionResource(R.dimen.horizontal_margin),
								vertical = dimensionResource(R.dimen.vertical_margin)
						),
					horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_gap)),
					verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_gap)),
			) {
				GenericTonalButton(
						image = if (isServiceCollected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
						text = stringResource(if (isServiceCollected) R.string.cancel_collect else R.string.collect)
				) {
					isServiceCollected = !isServiceCollected
					coroutineScope.launch {
						if (isServiceCollected) {
							dashboardViewModel.collectService(
									itemId, Json.encodeToString(item), null
							).join()
							config.toast(R.string.collect_success)
						} else {
							dashboardViewModel.deleteService(itemId).join()
							config.toast(R.string.cancel_collect_success)
						}
						homeViewModel.triggerUpdateServiceCollection()
					}
				}

				GenericTonalButton(
						image = if (isShortcutCollected) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.Shortcut,
						text = stringResource(if (isShortcutCollected) R.string.cancel_add_shortcut else R.string.add_to_dashboard)
				) {
					isShortcutCollected = !isShortcutCollected
					coroutineScope.launch {
						if (isShortcutCollected) {
							dashboardViewModel.addDashboardShortcut(
									itemId, Json.encodeToString(item), null
							)
							config.toast(R.string.add_shortcut_success)
						} else {
							dashboardViewModel.deleteDashboardShortcut(itemId)
							config.toast(R.string.cancel_add_shortcut_success)
						}
					}
				}

				GenericTonalButton(
						image = Icons.Rounded.Output,
						text = stringResource(R.string.add_to_launcher)
				) {
					if (ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
						val intent = when {
							!item.activity.isNullOrBlank() -> {
								try {
									Intent(
											context,
											Class.forName(context.packageName + item.activity)
									)
								} catch (_: Exception) {
									Intent(context, MainActivity::class.java)
								}
							}

							!item.url.isNullOrBlank() -> Intent(
									context, BrowserActivity::class.java
							).setData(item.url.toUri())

							else -> Intent(context, MainActivity::class.java)
						}
						val info =
							ShortcutInfoCompat.Builder(context, "$itemId").setShortLabel(name)
								.setLongLabel(name)
								.setIcon(IconCompat.createWithResource(context, R.mipmap.icon))
								.setIntent(intent.setAction(Intent.ACTION_VIEW)).build()
						ShortcutManagerCompat.requestPinShortcut(
								context, info, PendingIntent.getBroadcast(
								context,
								0,
								ShortcutManagerCompat.createShortcutResultIntent(context, info),
								PendingIntent.FLAG_IMMUTABLE
						).intentSender
						)
					} else config.toast(R.string.fail_to_add_shortcut)
				}

				GenericTonalButton(
						image = Icons.Rounded.ClearAll,
						text = stringResource(R.string.service_order)
				) {
					onShowOrder()
				}

				GenericTonalButton(
						image = Icons.Rounded.KeyboardVoice,
						text = stringResource(R.string.feedback)
				) {
					context.startActivity(
							Intent(Intent.ACTION_VIEW)
								.setData("https://github.com/SYSU-Tang/Sysuer/issues/new?title=反馈：服务->$name&labels=bug,crash-report".toUri())
								.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
					)
				}

				GenericTonalButton(
						image = Icons.Rounded.Link, text = stringResource(R.string.open_as_url)
				) {
					item.url?.takeIf { it.isNotBlank() }?.let {
						backStack.add(Browser(it, name))
					}
				}

				GenericTonalButton(
						image = Icons.Rounded.Book, text = stringResource(R.string.guide)
				) {
					item.doc?.takeIf { it.isNotBlank() }?.let {
						backStack.add(
								Browser(
										"https://sysu-tang.github.io/sysuer-website${
											CommonUtil.trim(
													it
											)
										}", name
								)
						)
					} ?: config.toast(R.string.undeveloped_warning)
				}
			}
		}
	}
}

@Composable
private fun ShortcutSection(
	backStack: MutableList<NavKey>,
	vm: DashboardViewModel,
	hm: HomeViewModel,
	onShowActionDialog: (ServiceConfig) -> Unit,
) {
	val context = LocalContext.current
	val scan = stringResource(R.string.scan)
	val qrcode = stringResource(R.string.qrcode)
	val courseSchedule = stringResource(R.string.course_schedule)
	val shortcuts by vm.dashboardShortcuts.collectAsStateWithLifecycle()
	LaunchedEffect(Unit) { vm.loadDashboardShortcuts() }
	Row(
			modifier = Modifier
				.fillMaxWidth()
				.horizontalScroll(rememberScrollState()),
			horizontalArrangement = Arrangement.spacedBy(
					dimensionResource(R.dimen.horizontal_gap), Alignment.CenterHorizontally
			),
			verticalAlignment = Alignment.CenterVertically,
	) {
		DesignSegmentedActionRow(
				items = listOf(
						DesignSegmentAction(onClick = { vm.openWechatScan() }) {
							Row(
									verticalAlignment = Alignment.CenterVertically,
									horizontalArrangement = Arrangement.spacedBy(6.dp),
							) {
								Icon(
										Icons.Rounded.QrCodeScanner,
										contentDescription = scan,
										modifier = Modifier.size(18.dp),
								)
								Text(scan, style = MaterialTheme.typography.labelLarge, maxLines = 1)
							}
						},
						DesignSegmentAction(onClick = { vm.openQrCode() }) {
							Row(
									verticalAlignment = Alignment.CenterVertically,
									horizontalArrangement = Arrangement.spacedBy(6.dp),
							) {
								Icon(
										Icons.Rounded.QrCode2,
										contentDescription = qrcode,
										modifier = Modifier.size(18.dp),
								)
								Text(qrcode, style = MaterialTheme.typography.labelLarge, maxLines = 1)
							}
						},
						DesignSegmentAction(onClick = { backStack.add(CourseSchedule) }) {
							Row(
									verticalAlignment = Alignment.CenterVertically,
									horizontalArrangement = Arrangement.spacedBy(6.dp),
							) {
								Icon(
										Icons.Rounded.CalendarMonth,
										contentDescription = courseSchedule,
										modifier = Modifier.size(18.dp),
								)
								Text(
										courseSchedule,
										style = MaterialTheme.typography.labelLarge,
										maxLines = 1,
								)
							}
						},
				),
		)
		val customActions = shortcuts.mapNotNull { entity ->
			val shortcutJson = entity.shortcutJson ?: return@mapNotNull null
			val shortcut = remember(entity.shortcutId) {
				runCatching { Json.decodeFromString<ServiceConfig>(shortcutJson) }.getOrNull()
			} ?: return@mapNotNull null
			val name = shortcut.name ?: return@mapNotNull null
			DesignSegmentAction(
					onClick = {
						navigateToServiceItem(context, backStack, shortcut, hm.actionMap)
					},
					onLongClick = { onShowActionDialog(shortcut) },
			) {
				Row(
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.spacedBy(6.dp),
				) {
					Icon(
							Icons.Rounded.Star,
							contentDescription = name,
							modifier = Modifier.size(18.dp),
					)
					Text(name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
				}
			}
		}
		if (customActions.isNotEmpty()) {
			DesignSegmentedActionRow(items = customActions)
		}
	}
}

@Composable
private fun ScheduleSection(
	nextClassInfo: Map<String, String>,
	term: String,
	week: String,
	totalWeek: Int,
	onNextClassClick: () -> Unit,
	onTimeCardClick: () -> Unit,
) {
	Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_gap))
	) {
		DesignOutlinedCard(
				modifier = Modifier.weight(1.25f), onClick = onNextClassClick
		) {
			AnimatedContent(nextClassInfo) { info ->
				NextClassContent(
						info = info, modifier = Modifier.padding(
						12.dp, dimensionResource(R.dimen.vertical_padding)
				)
				)
			}
		}
		DateCard(
				term = term,
				week = week,
				totalWeek = totalWeek,
				modifier = Modifier.weight(1f),
				onClick = onTimeCardClick
		)
	}
}

/** 日程卡左侧的下一节课内容：标题 + 每行圆角高亮标签在左、文本在右。 */
@Composable
private fun NextClassContent(info: Map<String, String>, modifier: Modifier = Modifier) {
	val title = info["title"] ?: stringResource(R.string.loading)
	val rows = remember(info) { info.filterKeys { it != "title" } }

	Column(
			modifier = modifier.fillMaxWidth(),
			verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_gap))
	) {
		Text(
				text = title,
				style = MaterialTheme.typography.titleMediumEmphasized.copy(
						fontSize = 20.sp
				),
				color = MaterialTheme.colorScheme.primary,
				modifier = Modifier.padding(vertical = dimensionResource(R.dimen.vertical_gap))
		)
		rows.forEach { [label, value] ->
			Row(
					verticalAlignment = Alignment.Top,
					horizontalArrangement = Arrangement.spacedBy(4.dp)
			) {
				LabelChip(label)
				Text(
						text = value,
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurface
				)
			}
		}
	}
}

/** 圆角高亮矩形标签：primaryContainer 底、onPrimaryContainer 文本。 */
@Composable
private fun LabelChip(label: String) {
	Box(
			modifier = Modifier
				.clip(RoundedCornerShape(8.dp))
				.background(MaterialTheme.colorScheme.primaryContainer)
				.padding(horizontal = 4.dp, vertical = 2.dp)
	) {
		Text(
				text = label,
				style = MaterialTheme.typography.labelMedium,
				color = MaterialTheme.colorScheme.onPrimaryContainer
		)
	}
}

/** 日程卡右侧的日期卡片：环形进度围住纯数字周次，斜杠分隔每行左右两部分。 */
@Composable
private fun DateCard(
	term: String,
	week: String,
	totalWeek: Int,
	modifier: Modifier = Modifier,
	onClick: () -> Unit,
) {
	val now = LocalDate.now()
	val dayOfMonth = now.dayOfMonth.toString()
	val monthLabel = now.month.getDisplayName(TextStyle.FULL, LocalLocale.current.platformLocale)
//		now.format(DateTimeFormatter.ofPattern("M月", LocalLocale.current.platformLocale))
	val weekDayLabel =
		stringArrayResource(R.array.weeks)[now.dayOfWeek.value - 1]//.replace("星期", "周")
//	val term = term.substringBefore('-')
	val currentWeek = week.toIntOrNull()
	val safeTotalWeek = totalWeek.coerceAtLeast(1)

	DesignOutlinedCard(modifier = modifier, onClick = onClick) {
		Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(
							vertical = dimensionResource(R.dimen.vertical_padding)
					),
				verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_gap))
		) {
			Row(
					modifier = Modifier.fillMaxWidth(),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.SpaceEvenly
			) {
				WeekBadge(
						week = week, currentWeek = currentWeek, totalWeek = safeTotalWeek
				)
				SlashDivider()
				AnimatedContent(
						targetState = term
				) {
					Text(
							text = it, style = MaterialTheme.typography.bodyMedium
					)
				}
			}


			Row(
					modifier = Modifier.fillMaxWidth(),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.SpaceEvenly
			) {
				Text(
						text = dayOfMonth,
						style = MaterialTheme.typography.headlineMedium,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.primary
				)
				SlashDivider()
				Column {
					Text(
							text = monthLabel, style = MaterialTheme.typography.bodyMedium
					)
					Text(
							text = weekDayLabel, style = MaterialTheme.typography.bodyMedium
					)
				}
			}
		}
	}
}

/** 周次徽章：加载时显示不确定态圆环，加载完成后进度环+数字淡入缩放出现；环尺寸随文本大小自适应。 */
@Composable
private fun WeekBadge(week: String, currentWeek: Int?, totalWeek: Int) {
	val strokeWidth = 4.dp
	val ringPadding = 4.dp
	var textSize by remember { mutableStateOf(IntSize.Zero) }
	val density = LocalDensity.current
	val targetSize = remember(textSize) {
		if (textSize == IntSize.Zero) 56.dp else with(density) {
			sqrt((textSize.width * textSize.width + textSize.height * textSize.height).toDouble())
				.toFloat().toDp() + ringPadding * 2
		}
	}
	val badgeSize by animateDpAsState(targetValue = targetSize, label = "badgeSize")
	Box(contentAlignment = Alignment.Center) {
		Box(contentAlignment = Alignment.Center) {
			DesignCircularProgressIndicator(
					progress = { currentWeek?.let { it.toFloat() / totalWeek } ?: 0f },
					modifier = Modifier.size(badgeSize),
					strokeWidth = strokeWidth,
					trackColor = MaterialTheme.colorScheme.surfaceVariant,
					strokeCap = StrokeCap.Round
			)
			AnimatedContent(targetState = week, label = "week") { targetWeek ->
				Text(
						text = targetWeek,
						style = MaterialTheme.typography.titleLarge,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.primary,
						modifier = Modifier.onSizeChanged { textSize = it })
			}
		}
	}
}

/** 斜杠分隔符：分隔行内左右两部分。 */
@Composable
private fun SlashDivider() {
	Text(
			text = "/",
			style = MaterialTheme.typography.displayMedium,
			color = MaterialTheme.colorScheme.outline
	)
}

@Composable
private fun CourseSection(
	todayCourses: List<CourseInfo>,
	recentCourses: List<CourseInfo>,
	showDate: Int,
	nextClassIndex: Int = 0,
	onCourseClick: (CourseDetail) -> Unit,
	onTitleClick: () -> Unit,
	onCourseLongClick: (String) -> Unit,
	sharedTransitionScope: SharedTransitionScope?,
	animatedVisibilityScope: AnimatedVisibilityScope?
) {
	var selectedIndex by rememberSaveable { mutableIntStateOf(showDate) }
	val courses = if (selectedIndex == 0) todayCourses else recentCourses

	CardTitle(
			image = Icons.Rounded.School,
			text = stringResource(R.string.course),
			key = "CourseSchedule",
			onClick = onTitleClick,
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope
	) {
		DesignSegmentedControl(
			labels = listOf(stringResource(R.string.today), stringResource(R.string.recent)),
			selectedIndex = selectedIndex,
			onSelected = { selectedIndex = it },
			small = true,
		)
	}
	val bringIntoViewRequester = remember { BringIntoViewRequester() }
	LaunchedEffect(nextClassIndex) {
		bringIntoViewRequester.bringIntoView()
	}
	DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
		Crossfade(targetState = courses, label = "courseTab") { list ->
			if (list.isEmpty()) Text(
					text = stringResource(R.string.no_class_today),
					style = MaterialTheme.typography.bodyLarge,
					modifier = Modifier.padding(
							dimensionResource(R.dimen.horizontal_padding),
							dimensionResource(R.dimen.vertical_padding)
					)
			)
			else Row(
					modifier = Modifier
						.fillMaxWidth()
						.height(IntrinsicSize.Max)
						.horizontalScroll(rememberScrollState(nextClassIndex)),
					verticalAlignment = Alignment.CenterVertically
			) {
				list.forEachIndexed { index, item ->
					if (index > 0) DesignVerticalDivider()
					CourseItem(
							modifier = (if (index == nextClassIndex) Modifier.bringIntoViewRequester(
							bringIntoViewRequester
					) else Modifier).then(
							if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null) {
						with(sharedTransitionScope) {
							Modifier.sharedBounds(
									sharedContentState = rememberSharedContentState(
											key = "course_${item.courseNum}_${item.courseCode}"
									),
									animatedVisibilityScope = animatedVisibilityScope,
							)
						}
					} else Modifier), item = item, onClick = {
						onCourseClick(CourseDetail(item.courseNum, item.courseCode))
					}, onLongClick = { onCourseLongClick(item.courseName) })
				}
			}
		}
	}
}

@Composable
private fun courseStatusContainerColor(status: CourseState): Color {
	val base = MaterialTheme.colorScheme.surfaceContainer
	return when (status) {
		IN -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f).compositeOver(base)
		BEFORE -> MaterialTheme.colorScheme.surfaceContainerLow
		else -> base
	}
}

@Composable
private fun CourseItem(
	modifier: Modifier = Modifier,
	item: CourseInfo,
	onClick: () -> Unit,
	onLongClick: () -> Unit,
) {
	val isBefore = item.status == BEFORE
	val alpha = if (isBefore) 0.58f else 1.0f
	val backgroundColor = courseStatusContainerColor(item.status)
	val clipboard = LocalClipboard.current
	val coroutineScope = rememberCoroutineScope()
	Box(
		modifier = Modifier
			.fillMaxHeight()
			.background(backgroundColor)
			.combinedClickable(onClick = onClick, onLongClick = onLongClick)
	) {
		Column(
			modifier = modifier
				.alpha(alpha)
				.padding(
					dimensionResource(R.dimen.horizontal_margin),
					dimensionResource(R.dimen.vertical_margin)
				)
		) {
			Spacer(modifier = Modifier.height(4.dp))
			Text(
					text = item.courseName,
					style = MaterialTheme.typography.titleMedium,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					textAlign = TextAlign.Center,
					modifier = Modifier
						.fillMaxWidth()
						.align(Alignment.CenterHorizontally)
			)
			listOf(
					"teachingPlace" to item.location,
					"time" to "${item.startTime}~${item.endTime}",
					"teacherName" to item.teacher,
					"course" to "第${item.startSection}~${item.endSection}节课"
			).zip(
					listOf(
							Icons.Rounded.LocationOn,
							Icons.Rounded.Timer,
							Icons.Rounded.AccountCircle,
							Icons.Rounded.CalendarMonth
					)
			).forEach { [pair, icon] ->
				val [key, text] = pair
				GenericButton(icon = icon, text = text) {
					coroutineScope.launch {
						clipboard.setClipEntry(ClipData.newPlainText(key, text).toClipEntry())
					}
				}
			}
		}
	}
}

@Composable
private fun ExamSection(
	week18Exams: List<JsonObject>,
	week19Exams: List<JsonObject>,
	showWeek18: Boolean,
	todayExamIndex: Int = 0,
	onToggle: (Boolean) -> Unit,
	onExamClick: (JsonObject) -> Unit,
	onTitleClick: () -> Unit,
	onExamLongClick: (String) -> Unit,
	coroutineScope: CoroutineScope,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val exams = if (showWeek18) week18Exams else week19Exams
	var selectedIndex by remember { mutableIntStateOf(if (showWeek18) 0 else 1) }
	LaunchedEffect(selectedIndex) {
		onToggle(selectedIndex == 0)
	}
	CardTitle(
			Icons.Rounded.Science,
			key = "Exam",
			text = stringResource(R.string.exam),
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			onClick = onTitleClick
	) {
		DesignSegmentedControl(
			labels = listOf(stringResource(R.string.week18), stringResource(R.string.week19)),
			selectedIndex = selectedIndex,
			onSelected = { selectedIndex = it },
			small = true,
		)
	}

	DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
		AnimatedContent(
				targetState = exams, transitionSpec = {
			slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left) togetherWith slideOutOfContainer(
					AnimatedContentTransitionScope.SlideDirection.Right
			)
		}, label = "examTab"
		) { list ->
			if (list.isEmpty()) Text(
					text = stringResource(R.string.no_exam),
					style = MaterialTheme.typography.bodyLarge,
					modifier = Modifier.padding(
							dimensionResource(R.dimen.horizontal_padding),
							dimensionResource(R.dimen.vertical_padding)
					)
			)
			else {
				Row(
						modifier = Modifier
							.fillMaxWidth()
							.height(IntrinsicSize.Max)
							.horizontalScroll(rememberScrollState(todayExamIndex)),
						verticalAlignment = Alignment.CenterVertically
				) {
					exams.forEachIndexed { index, exam ->
						if (index > 0) DesignVerticalDivider()
						ExamItem(
								exam = exam,
								onClick = { onExamClick(exam) },
								onLongClick = { text -> onExamLongClick(text) },
								coroutineScope = coroutineScope
						)
					}
				}
			}
		}
	}
}

@Composable
private fun ExamItem(
	exam: JsonObject,
	onClick: () -> Unit,
	onLongClick: (String) -> Unit,
	coroutineScope: CoroutineScope,
) {
	val status = when (exam.getString("status") ?: "after") {
		"in" -> IN
		"before" -> BEFORE
		else -> AFTER
	}
	val isBefore = status == BEFORE
	val alpha = if (isBefore) 0.58f else 1.0f
	val backgroundColor = courseStatusContainerColor(status)
	val weeks = stringArrayResource(R.array.weeks)
	val clipboard = LocalClipboard.current
	Box(
		modifier = Modifier
			.fillMaxHeight()
			.background(backgroundColor)
			.combinedClickable(
				onClick = onClick,
				onLongClick = { onLongClick(exam.getString("examSubjectName") ?: "") }
			)
	) {
		Column(
			modifier = Modifier
				.alpha(alpha)
				.padding(
					dimensionResource(R.dimen.horizontal_margin),
					dimensionResource(R.dimen.vertical_margin)
				)
		) {
			Spacer(modifier = Modifier.height(4.dp))
			Text(
					text = exam.getString("examSubjectName", ""),
					style = MaterialTheme.typography.titleMedium,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					textAlign = TextAlign.Center,
					modifier = Modifier
						.fillMaxWidth()
						.align(Alignment.CenterHorizontally)
			)
			val examDate = exam.getString("examDate", "")
			val weekIdx = exam.getInteger("week")?.let { it - 1 }?.coerceIn(0, weeks.size - 1) ?: 0
			listOf(
					exam.getString("classroomNumber", ""),
					"$examDate ${weeks[weekIdx]}",
					"${exam.getString("duration", "")}${stringResource(R.string.minute)}",
					exam.getString("durationTime", ""),
					stringResource(
							R.string.section_range,
							exam.getIntValue("startClassTimes"),
							exam.getIntValue("endClassTimes")
					)
			).zip(
					listOf(
							Icons.Rounded.LocationOn,
							Icons.Rounded.Timer,
							Icons.Rounded.Schedule,
							Icons.Rounded.School,
							Icons.Rounded.CalendarMonth
					)
			).forEach { [text, icon] ->
				GenericButton(icon = icon, text = text) {
					coroutineScope.launch {
						clipboard.setClipEntry(
								ClipData.newPlainText("exam", text).toClipEntry()
						)
					}
				}
			}
		}
	}
}

@Composable
private fun TodoSection(
	todoList: List<TodoEntity>,
	onViewAllClick: () -> Unit,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
	todoManager: TodoManager,
) {
	var isAddRequested by remember { mutableStateOf(false) }
	CardTitle(
			Icons.Rounded.FormatListNumbered,
			key = "Todo",
			text = stringResource(R.string.todo),
			onClick = onViewAllClick,
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope
	) {
		DesignSegmentedActionRow(
			contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
			items = listOf(
				DesignSegmentAction(onClick = { isAddRequested = true }) {
					Icon(
						painter = painterResource(R.drawable.add),
						contentDescription = stringResource(R.string.add),
					)
				},
				DesignSegmentAction(onClick = onViewAllClick) {
					Icon(
						painter = painterResource(R.drawable.view),
						contentDescription = stringResource(R.string.view_detail),
					)
				},
			),
		)
	}

	DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
		todoManager.TodoListScreen(
				todoList = todoList,
				isAddRequested = isAddRequested,
				onAddHandled = { isAddRequested = false }) {
			Text(
					text = stringResource(R.string.no_todo),
					style = MaterialTheme.typography.bodyLarge,
					modifier = Modifier.padding(
							dimensionResource(R.dimen.horizontal_margin),
							dimensionResource(R.dimen.vertical_margin)
					)
			)
		}
	}
}

@Composable
fun GenericButton(
	icon: ImageVector,
	text: String = "",
	enable: Boolean = true,
	onClick: () -> Unit = {},
) {
	TextButton(
		onClick = onClick,
		enabled = enable,
		shapes = ButtonDefaults.shapes(),
		colors = ButtonDefaults.textButtonColors(
			contentColor = MaterialTheme.colorScheme.onSurface,
		),
	) {
		Icon(
			icon,
			contentDescription = text,
			modifier = Modifier.size(ButtonDefaults.IconSize),
			tint = MaterialTheme.colorScheme.onSurfaceVariant,
		)
		Spacer(Modifier.size(ButtonDefaults.IconSpacing))
		Text(text)
	}
}

@Composable
fun CardTitle(
	image: ImageVector,
	text: String,
	key: String? = null,
	onClick: () -> Unit = {},
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
	tail: @Composable (() -> Unit) = {},
) {
	Row(
			modifier = Modifier
				.fillMaxWidth()
				.clickable(
						onClick = onClick, indication = null, interactionSource = null
				)
				.then(
						if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null && key != null) {
					with(sharedTransitionScope) {
						Modifier.sharedBounds(
								sharedContentState = rememberSharedContentState(
										key = key
								),
								animatedVisibilityScope = animatedVisibilityScope,
						)
					}
				} else Modifier), verticalAlignment = Alignment.CenterVertically) {
		Icon(image, contentDescription = text, tint = MaterialTheme.colorScheme.primary)
		Spacer(Modifier.size(ButtonDefaults.IconSpacing))
		Text(
				modifier = Modifier
					.fillMaxWidth()
					.weight(1f),
				text = text,
				style = MaterialTheme.typography.titleMedium.copy(
						fontSize = 20.sp
				),
				color = MaterialTheme.colorScheme.primary
		)
		tail()
	}
}


