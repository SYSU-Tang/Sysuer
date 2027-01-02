package com.miyuyan.sysuer.academic

import android.text.Html
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.CheckBoxPreference
import com.miyuyan.preference.LocalPreferenceStyleRenderer
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.formatTimestamp
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getCourseSubtitle
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getTimestampField
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.isHomeworkOverdue
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.normalizeUrl
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.resolveHomeworkStatusCode
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.Ketangpai
import com.miyuyan.sysuer.nav.KetangpaiDetail
import com.miyuyan.sysuer.nav.KetangpaiHomework
import com.miyuyan.sysuer.nav.RainClass
import com.miyuyan.sysuer.nav.RainClassDetail
import com.miyuyan.sysuer.nav.RainClassHomework
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.rainClass.RainClassViewModel
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignChipGroup
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignFilterChip
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField
import com.miyuyan.sysuer.theme.design.DesignPullToRefresh
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

private data class CoursePickerOption(
	val id: String,
	val title: String,
	val subtitle: String?,
)

/**
 * 统一作业聚合页：
 * - 页面 0（作业）：分主机展示在线教学平台（LMS）、课堂派与雨课堂作业，支持筛选是否过期。
 * - 页面 1（设置）：通过弹窗选择要查询的课堂派与雨课堂课程，避免全量并发查询。
 */
@Composable
fun HomeworkRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: HomeworkViewModel = viewModel()
	val activity = LocalActivity.current
	val coroutineScope = rememberCoroutineScope()
	val pagerState = rememberPagerState(pageCount = { 2 })

	val lmsUiState by viewModel.uiState.collectAsStateWithLifecycle()
	val ktpUiState by viewModel.ktpUiState.collectAsStateWithLifecycle()
	val ktpNeedsLogin by viewModel.ktpNeedsLogin.collectAsStateWithLifecycle()
	val ktpSelectedIds by viewModel.ktpSelectedCourseIds.collectAsStateWithLifecycle()
	val rainClassUiState by viewModel.rainClassUiState.collectAsStateWithLifecycle()
	val rainClassNeedsLogin by viewModel.rainClassNeedsLogin.collectAsStateWithLifecycle()
	val yktSelectedIds by viewModel.yktSelectedCourseIds.collectAsStateWithLifecycle()
	val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
	val snackbarHostState = remember { SnackbarHostState() }
	var descriptionTarget by remember { mutableStateOf<JsonObject?>(null) }
	var overdueFilter by remember { mutableIntStateOf(0) }

	LaunchedEffect(Unit) {
		viewModel.snackbarMessage.collect {
			if (it.isNotBlank()) snackbarHostState.showSnackbar(it)
		}
	}

	LaunchedEffect(Unit) {
		viewModel.fetch()
	}

	ActivityPager(
		title = stringResource(R.string.homework),
		snackbar = snackbarHostState,
		navs = listOf(
			MenuItem(stringResource(R.string.homework), iconResource = R.drawable.text),
			MenuItem(stringResource(R.string.setting), iconResource = R.drawable.setting),
		),
		pagerState = pagerState,
		isTopBarContentFixed = true,
		topBarContent = { page ->
			if (page == 0) {
				Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
					DesignChipGroup(horizontalSpacing = 8.dp, verticalSpacing = 4.dp) {
						val labels = listOf(
							stringResource(R.string.all),
							stringResource(R.string.homework_filter_active),
							stringResource(R.string.homework_filter_overdue),
						)
						labels.forEachIndexed { idx, label ->
							DesignFilterChip(
								selected = overdueFilter == idx,
								onClick = { overdueFilter = idx },
								label = { Text(label) },
							)
						}
					}
				}
			}
		},
		isNestedScrollEnabled = false,
		onNavigationClick = { backStack.navigateBack(activity) },
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		sharedKey = "Homework",
	) { page ->
		when (page) {
			0 -> DesignPullToRefresh(
				isRefreshing = isRefreshing,
				onRefresh = { viewModel.refresh() },
				modifier = Modifier.fillMaxSize(),
			) {
				val listState = rememberLazyListState()
				val pad = dimensionResource(R.dimen.content_padding)
				val bottomOverlay = LocalBottomOverlayPadding.current
				val prefHPadding = LocalPreferenceStyleRenderer.current.screenHorizontalPadding()
				val ddlLabel = stringResource(R.string.ddl)
				val nowMillis = System.currentTimeMillis()

				val filteredLms = viewModel.items.filter { hwItem ->
					val overdue = isHomeworkOverdue(hwItem.event.getLong("timestart"), nowMillis)
					HomeworkViewModel.matchesOverdueFilter(overdue, overdueFilter)
				}
				val filteredKtp = viewModel.ktpItems.filter { entry ->
					val deadlineTs = getTimestampField(entry.item, "endtime", "deadline", "starttime")
					val overdue = isHomeworkOverdue(deadlineTs, nowMillis)
					HomeworkViewModel.matchesOverdueFilter(overdue, overdueFilter)
				}
				val filteredYkt = viewModel.rainClassItems.filter { entry ->
					val overdue = RainClassViewModel.isActivityOverdue(entry.activity, nowMillis)
					HomeworkViewModel.matchesOverdueFilter(overdue, overdueFilter)
				}

				DesignFastScrollBarBox(
					state = listState,
					trackPadding = PaddingValues(bottom = bottomOverlay),
					modifier = Modifier.fillMaxSize(),
				) { scrollBarModifier ->
					LazyColumn(
						state = listState,
						modifier = Modifier
							.fillMaxSize()
							.then(scrollBarModifier),
						contentPadding = PaddingValues(
							top = pad,
							bottom = pad + bottomOverlay + 24.dp,
						),
					) {
						// 1. 在线教学平台（LMS）
						item(key = "host_lms") {
							PreferenceCategory(
								title = stringResource(R.string.homework_host_lms),
								modifier = Modifier.padding(horizontal = prefHPadding),
							) {
								when {
									lmsUiState == UiState.Loading && viewModel.items.isEmpty() -> {
										item { LoadingPreferenceItem() }
									}
									lmsUiState == UiState.Error && viewModel.items.isEmpty() -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.load_failed),
												summary = stringResource(R.string.retry),
												onClick = { viewModel.fetchLms() },
											)
										}
									}
									filteredLms.isEmpty() -> {
										item {
											StatusPreferenceItem(title = stringResource(R.string.no_data_available))
										}
									}
									else -> {
										items(filteredLms) { hwItem ->
											val event = hwItem.event
											val title = event.getString("name", "").ifBlank {
												stringResource(R.string.unknown)
											}
											val typeText = event.getString("normalisedeventtypetext", "")
											val timeStart = event.getLong("timestart")
											val overdue = isHomeworkOverdue(timeStart, nowMillis)
											val deadline = timeStart?.takeIf { it > 0 }?.let { formatTimestamp(it) }.orEmpty()
											val summary = listOf(
												hwItem.course,
												typeText,
												deadline.takeIf { it.isNotBlank() }?.let { "$ddlLabel: $it" }.orEmpty(),
											).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }
											val targetUrl = event.getString("viewurl")
												?.takeIf { it.isNotBlank() }
												?: event.getString("url").orEmpty()
											Preference(
												title = title,
												summary = summary,
												onClick = if (targetUrl.isNotBlank()) {
													{ backStack.add(Browser(targetUrl)) }
												} else null,
												trailing = {
													Row(
														verticalAlignment = Alignment.CenterVertically,
														horizontalArrangement = Arrangement.spacedBy(2.dp),
													) {
														if (overdue) {
															Text(
																text = stringResource(R.string.ktp_homework_overdue),
																style = MaterialTheme.typography.labelMedium,
																color = MaterialTheme.colorScheme.error,
															)
														}
														IconButton(onClick = { descriptionTarget = event }) {
															Icon(
																painter = painterResource(R.drawable.view),
																contentDescription = stringResource(R.string.view_detail),
																tint = MaterialTheme.colorScheme.primary,
															)
														}
													}
												},
											)
										}
									}
								}
							}
						}

						// 2. 课堂派
						item(key = "host_ketangpai") {
							PreferenceCategory(
								title = stringResource(R.string.account_host_ketangpai),
								modifier = Modifier.padding(start = prefHPadding, top = 8.dp, end = prefHPadding),
							) {
								when {
									ktpNeedsLogin -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.ktp_login_title),
												onClick = { backStack.add(Ketangpai) },
												showChevron = true,
											)
										}
									}
									ktpSelectedIds.isEmpty() -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.homework_select_ktp_courses),
												onClick = {
													coroutineScope.launch { pagerState.animateScrollToPage(1) }
												},
												showChevron = true,
											)
										}
									}
									ktpUiState == UiState.Loading && viewModel.ktpItems.isEmpty() -> {
										item { LoadingPreferenceItem() }
									}
									ktpUiState == UiState.Error && viewModel.ktpItems.isEmpty() -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.load_failed),
												summary = stringResource(R.string.retry),
												onClick = { viewModel.fetchKetangpai() },
											)
										}
									}
									filteredKtp.isEmpty() -> {
										item {
											StatusPreferenceItem(title = stringResource(R.string.no_data_available))
										}
									}
									else -> {
										items(filteredKtp) { entry ->
											val hw = entry.item
											val courseId = entry.courseId.ifBlank {
												hw.getString("courseid") ?: hw.getString("classid").orEmpty()
											}
											val contentId = hw.getString("id")
												?: hw.getString("homeworkid")
												?: hw.getString("contentid").orEmpty()
											val link = normalizeUrl(hw.getString("link") ?: hw.getString("url")).orEmpty()
											val title = hw.getString("title")
												?: hw.getString("contenttitle")
												?: hw.getString("name").orEmpty()
											val courseName = entry.courseName.ifBlank {
												hw.getString("coursename").orEmpty()
											}
											val mstatus = resolveHomeworkStatusCode(hw)
											val grade = hw.getString("grade")?.takeIf { it.isNotBlank() }
											val fullScore = hw.getString("fullscore")?.takeIf { it.isNotBlank() }
											val isGroup = (hw.getString("type") ?: hw.getInteger("type")?.toString()) == "1"
											val deadlineTs = getTimestampField(hw, "endtime", "deadline", "starttime")
											val deadline = formatTimestamp(deadlineTs)
											val overdue = isHomeworkOverdue(deadlineTs, nowMillis)
											val typeLabel = hw.getString("contenttypename")
												?: hw.getString("activitylabel")
												?: stringResource(
													if (isGroup) R.string.ktp_homework_type_group
													else R.string.ktp_homework_type_personal,
												)
											val statusPair = when (mstatus) {
												"2" -> {
													val label = when {
														grade != null && fullScore != null -> "$grade / $fullScore"
														grade != null -> grade
														else -> stringResource(R.string.ktp_status_graded)
													}
													label to MaterialTheme.colorScheme.tertiary
												}
												"1" -> stringResource(R.string.ktp_status_submitted) to MaterialTheme.colorScheme.primary
												"3" -> stringResource(R.string.ktp_status_returned) to MaterialTheme.colorScheme.error
												"4" -> stringResource(R.string.ktp_status_score_hidden) to MaterialTheme.colorScheme.secondary
												else -> {
													if (overdue) stringResource(R.string.ktp_homework_overdue) to MaterialTheme.colorScheme.error
													else stringResource(R.string.ktp_status_unsubmitted) to MaterialTheme.colorScheme.primary
												}
											}
											val summary = listOf(
												courseName,
												typeLabel,
												deadline.takeIf { it.isNotBlank() }?.let { "$ddlLabel: $it" }.orEmpty(),
											).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }

											Preference(
												title = title.ifBlank { stringResource(R.string.unknown) },
												summary = summary,
												onClick = {
													when {
														courseId.isNotBlank() && contentId.isNotBlank() -> {
															backStack.add(
																KetangpaiHomework(
																	courseId = courseId,
																	homeworkId = contentId,
																	title = title,
																	mstatus = mstatus,
																	grade = grade.orEmpty(),
																	fullscore = fullScore.orEmpty(),
																	deadline = deadlineTs ?: 0L,
																	type = if (isGroup) "1" else "0",
																),
															)
														}
														courseId.isNotBlank() -> backStack.add(KetangpaiDetail(courseId))
														link.startsWith("http") -> backStack.add(Browser(link))
													}
												},
												trailing = {
													Row(
														verticalAlignment = Alignment.CenterVertically,
														horizontalArrangement = Arrangement.spacedBy(4.dp),
													) {
														Text(
															text = statusPair.first,
															style = MaterialTheme.typography.labelMedium,
															color = statusPair.second,
														)
														Icon(
															imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
															contentDescription = null,
															tint = MaterialTheme.colorScheme.onSurfaceVariant,
														)
													}
												},
											)
										}
									}
								}
							}
						}

						// 3. 雨课堂
						item(key = "host_rain_class") {
							PreferenceCategory(
								title = stringResource(R.string.rain_class),
								modifier = Modifier.padding(start = prefHPadding, top = 8.dp, end = prefHPadding),
							) {
								when {
									rainClassNeedsLogin -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.rain_class_scan_to_login),
												onClick = { backStack.add(RainClass) },
												showChevron = true,
											)
										}
									}
									yktSelectedIds.isEmpty() -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.homework_select_ykt_courses),
												onClick = {
													coroutineScope.launch { pagerState.animateScrollToPage(1) }
												},
												showChevron = true,
											)
										}
									}
									rainClassUiState == UiState.Loading && viewModel.rainClassItems.isEmpty() -> {
										item { LoadingPreferenceItem() }
									}
									rainClassUiState == UiState.Error && viewModel.rainClassItems.isEmpty() -> {
										item {
											StatusPreferenceItem(
												title = stringResource(R.string.load_failed),
												summary = stringResource(R.string.retry),
												onClick = { viewModel.fetchRainClass() },
											)
										}
									}
									filteredYkt.isEmpty() -> {
										item {
											StatusPreferenceItem(title = stringResource(R.string.no_data_available))
										}
									}
									else -> {
										items(filteredYkt) { entry ->
											val activity = entry.activity
											val title = activity.getString("title")
												?: activity.getString("name")
												?: activity.getString("leaf_level_title").orEmpty()
											val leafType = activity.getInteger("leaf_type")
											val typeText = if (leafType != null) {
												RainClassViewModel.getLeafTypeText(leafType)
											} else {
												RainClassViewModel.getStudyLogTypeText(activity.getInteger("type"))
											}
											val overdue = RainClassViewModel.isActivityOverdue(activity, nowMillis)
											val deadline = (activity.getLong("deadline")?.takeIf { it > 0 }
												?: activity.getLong("score_deadline")?.takeIf { it > 0 }
												?: activity.getLong("end_time")?.takeIf { it > 0 }
												?: activity.getJsonObject("content")?.getLong("score_d")?.takeIf { it > 0 })
												?.let { RainClassViewModel.formatTimestampMillie(it) }.orEmpty()
											val leafId = activity.getLong("leaf_id") ?: activity.getLong("id")
											val summary = listOf(
												entry.courseName,
												typeText,
												deadline.takeIf { it.isNotBlank() }?.let { "$ddlLabel: $it" }.orEmpty(),
											).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }

											Preference(
												title = title.ifBlank { stringResource(R.string.unknown) },
												summary = summary,
												onClick = {
													if (leafId != null && (leafType == 5 || leafType == 6)) {
														backStack.add(
															RainClassHomework(
																classId = entry.classId,
																leafId = leafId,
																title = title,
																leafType = leafType,
															),
														)
													} else {
														backStack.add(RainClassDetail(entry.classId))
													}
												},
												trailing = {
													Row(
														verticalAlignment = Alignment.CenterVertically,
														horizontalArrangement = Arrangement.spacedBy(4.dp),
													) {
														if (overdue) {
															Text(
																text = stringResource(R.string.ktp_homework_overdue),
																style = MaterialTheme.typography.labelMedium,
																color = MaterialTheme.colorScheme.error,
															)
														}
														Icon(
															imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
															contentDescription = null,
															tint = MaterialTheme.colorScheme.onSurfaceVariant,
														)
													}
												},
											)
										}
									}
								}
							}
						}
					}
				}
			}

			else -> HomeworkSettingsPage(
				viewModel = viewModel,
				backStack = backStack,
			)
		}
	}

	descriptionTarget?.let { event ->
		DesignAlertDialog(
			title = event.getString("name", event.getString("title", stringResource(R.string.homework))),
			onDismissRequest = { descriptionTarget = null },
			confirmText = stringResource(R.string.confirm),
			onConfirm = { descriptionTarget = null },
		) {
			Text(
				text = Html.fromHtml(
					event.getString("description", ""),
					Html.FROM_HTML_MODE_COMPACT,
				).toString(),
			)
		}
	}
}

@Composable
private fun HomeworkSettingsPage(
	viewModel: HomeworkViewModel,
	backStack: MutableList<NavKey>,
) {
	val ktpCourses by viewModel.ktpCourses.collectAsStateWithLifecycle()
	val ktpCoursesUiState by viewModel.ktpCoursesUiState.collectAsStateWithLifecycle()
	val ktpSelectedIds by viewModel.ktpSelectedCourseIds.collectAsStateWithLifecycle()
	val ktpNeedsLogin by viewModel.ktpNeedsLogin.collectAsStateWithLifecycle()

	val yktCourses by viewModel.yktCourses.collectAsStateWithLifecycle()
	val yktCoursesUiState by viewModel.yktCoursesUiState.collectAsStateWithLifecycle()
	val yktSelectedIds by viewModel.yktSelectedCourseIds.collectAsStateWithLifecycle()
	val yktNeedsLogin by viewModel.rainClassNeedsLogin.collectAsStateWithLifecycle()

	val bottomOverlay = LocalBottomOverlayPadding.current
	var showKtpPicker by remember { mutableStateOf(false) }
	var showYktPicker by remember { mutableStateOf(false) }

	LaunchedEffect(Unit) {
		viewModel.loadCourseOptions()
	}

	val ktpSummary = when {
		ktpNeedsLogin -> stringResource(R.string.ktp_login_title)
		ktpSelectedIds.isEmpty() -> stringResource(R.string.homework_no_course_selected)
		else -> stringResource(R.string.homework_selected_courses_count, ktpSelectedIds.size)
	}
	val yktSummary = when {
		yktNeedsLogin -> stringResource(R.string.rain_class_scan_to_login)
		yktSelectedIds.isEmpty() -> stringResource(R.string.homework_no_course_selected)
		else -> stringResource(R.string.homework_selected_courses_count, yktSelectedIds.size)
	}

	PreferenceScreen(bottomPadding = bottomOverlay + 24.dp) {
		PreferenceCategory(title = stringResource(R.string.setting)) {
			item {
				Preference(
					title = stringResource(R.string.account_host_ketangpai),
					summary = ktpSummary,
					onClick = {
						if (ktpNeedsLogin) backStack.add(Ketangpai)
						else {
							viewModel.loadKetangpaiCourses()
							showKtpPicker = true
						}
					},
					trailing = {
						Icon(
							imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
							contentDescription = null,
							tint = MaterialTheme.colorScheme.onSurfaceVariant,
						)
					},
				)
			}
			item {
				Preference(
					title = stringResource(R.string.rain_class),
					summary = yktSummary,
					onClick = {
						if (yktNeedsLogin) backStack.add(RainClass)
						else {
							viewModel.loadRainClassCourses()
							showYktPicker = true
						}
					},
					trailing = {
						Icon(
							imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
							contentDescription = null,
							tint = MaterialTheme.colorScheme.onSurfaceVariant,
						)
					},
				)
			}
		}

		PreferenceCategory {
			item {
				Preference(
					title = stringResource(R.string.homework_settings_hint),
				)
			}
		}
	}

	if (showKtpPicker) {
		val unknownLabel = stringResource(R.string.unknown)
		val options = remember(ktpCourses, unknownLabel) {
			ktpCourses.mapNotNull { course ->
				val id = (course.getString("id") ?: course.getString("courseid")).orEmpty()
				if (id.isBlank()) return@mapNotNull null
				CoursePickerOption(
					id = id,
					title = course.getString("coursename").orEmpty().ifBlank { unknownLabel },
					subtitle = getCourseSubtitle(course).ifBlank { null },
				)
			}
		}
		CoursePickerDialog(
			title = stringResource(R.string.account_host_ketangpai),
			options = options,
			initialSelected = ktpSelectedIds,
			uiState = ktpCoursesUiState,
			onRetry = { viewModel.loadKetangpaiCourses() },
			onConfirm = { selected ->
				viewModel.setKetangpaiCourses(selected)
				showKtpPicker = false
			},
			onDismiss = { showKtpPicker = false },
		)
	}

	if (showYktPicker) {
		val unknownLabel = stringResource(R.string.unknown)
		val options = remember(yktCourses, unknownLabel) {
			yktCourses.mapNotNull { course ->
				val id = (course.getInteger("classroom_id")?.toString()
					?: course.getLong("classroom_id")?.toString()).orEmpty()
				if (id.isBlank()) return@mapNotNull null
				CoursePickerOption(
					id = id,
					title = (course.getJsonObject("course")?.getString("name")
						?: course.getString("name").orEmpty()).ifBlank { unknownLabel },
					subtitle = RainClassViewModel.formatTerm(course.getInteger("term")).ifBlank { null },
				)
			}
		}
		CoursePickerDialog(
			title = stringResource(R.string.rain_class),
			options = options,
			initialSelected = yktSelectedIds,
			uiState = yktCoursesUiState,
			onRetry = { viewModel.loadRainClassCourses() },
			onConfirm = { selected ->
				viewModel.setRainClassCourses(selected)
				showYktPicker = false
			},
			onDismiss = { showYktPicker = false },
		)
	}
}

@Composable
private fun CoursePickerDialog(
	title: String,
	options: List<CoursePickerOption>,
	initialSelected: Set<String>,
	uiState: UiState,
	onRetry: () -> Unit,
	onConfirm: (Set<String>) -> Unit,
	onDismiss: () -> Unit,
) {
	var draftSelected by remember(initialSelected) { mutableStateOf(initialSelected) }
	var query by remember { mutableStateOf("") }
	val filtered = remember(options, query) {
		if (query.isBlank()) options
		else options.filter {
			it.title.contains(query, ignoreCase = true) ||
				it.subtitle.orEmpty().contains(query, ignoreCase = true)
		}
	}

	DesignAlertDialog(
		title = title,
		onDismissRequest = onDismiss,
		confirmText = stringResource(R.string.confirm),
		onConfirm = { onConfirm(draftSelected) },
		dismissText = stringResource(R.string.cancel),
		onDismiss = onDismiss,
	) {
		Column(
			modifier = Modifier.fillMaxWidth(),
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			if (options.size > 5) {
				DesignOutlinedTextField(
					value = query,
					onValueChange = { query = it },
					labelText = stringResource(R.string.search),
					singleLine = true,
					modifier = Modifier.fillMaxWidth(),
				)
			}
			when {
				uiState == UiState.Loading && options.isEmpty() -> {
					Box(
						modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
						contentAlignment = Alignment.Center,
					) {
						DesignCircularProgressIndicator(modifier = Modifier.size(28.dp))
					}
				}
				uiState == UiState.Error && options.isEmpty() -> {
					PreferenceCategory {
						item {
							StatusPreferenceItem(
								title = stringResource(R.string.load_failed),
								summary = stringResource(R.string.retry),
								onClick = onRetry,
							)
						}
					}
				}
				filtered.isEmpty() -> {
					PreferenceCategory {
						item {
							StatusPreferenceItem(title = stringResource(R.string.no_data_available))
						}
					}
				}
				else -> {
					Column(
						modifier = Modifier
							.fillMaxWidth()
							.heightIn(max = 360.dp)
							.verticalScroll(rememberScrollState()),
					) {
						PreferenceCategory {
							items(filtered) { option ->
								CheckBoxPreference(
									title = option.title,
									summary = option.subtitle,
									checked = option.id in draftSelected,
									onCheckedChange = { checked ->
										draftSelected = if (checked) {
											draftSelected + option.id
										} else {
											draftSelected - option.id
										}
									},
								)
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun LoadingPreferenceItem() {
	Preference(
		title = stringResource(R.string.loading),
		trailing = {
			DesignCircularProgressIndicator(modifier = Modifier.size(18.dp))
		},
	)
}

@Composable
private fun StatusPreferenceItem(
	title: String,
	summary: String? = null,
	onClick: (() -> Unit)? = null,
	showChevron: Boolean = false,
) {
	Preference(
		title = title,
		summary = summary,
		onClick = onClick,
		trailing = if (showChevron) {
			{
				Icon(
					imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}
		} else null,
	)
}
