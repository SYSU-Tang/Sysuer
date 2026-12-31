package com.miyuyan.sysuer.rainClass

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.toJsonElement
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.RainClassDetail
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.SquircleAnimatedIndicator
import com.miyuyan.sysuer.view.StaggerScreen
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.UiState
import com.miyuyan.sysuer.view.UnboundedTab
import kotlinx.coroutines.launch
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getIntValue
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getBooleanValue
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

@Composable
fun RainClassDetailRoute(
	backStack: MutableList<NavKey>,
	navKey: RainClassDetail = backStack.lastOrNull() as RainClassDetail,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: RainClassViewModel = viewModel()
	val activity = LocalActivity.current
	val courseList by viewModel.courseList.collectAsStateWithLifecycle()
	val courseInfo by viewModel.courseInfo.collectAsStateWithLifecycle()

	LaunchedEffect(navKey.classId) {
		viewModel.getCourseInfo(navKey.classId)
	}

	val courseDetailFallback = stringResource(R.string.rain_class_course_detail)
	val courseName = courseInfo?.getString("course_name") ?: remember(navKey.classId, courseList, courseDetailFallback) {
		courseList.find { it.getString("classroom_id") == navKey.classId }?.getJsonObject("course")
			?.getString("name") ?: courseDetailFallback
	}

	// 学习日志子 Tab / Pager 状态
	val studyLogPagerState = rememberPagerState(pageCount = { 5 })
	// 未完成子 Tab 状态
	var unfinishedTab by remember { mutableIntStateOf(0) }
	// 讨论区子 Tab 状态
	var discussionTab by remember { mutableIntStateOf(0) }
	// 讨论区搜索
	var discussionSearchQuery by remember { mutableStateOf("") }
	// 公告搜索
	var announcementSearchQuery by remember { mutableStateOf("") }

	val tabs = listOf(
			MenuItem(title = stringResource(R.string.rain_class_tab_course_info)),
			MenuItem(title = stringResource(R.string.rain_class_tab_study_log)),
			MenuItem(title = stringResource(R.string.rain_class_tab_study_content)),
			MenuItem(title = stringResource(R.string.unfinished)),
			MenuItem(title = stringResource(R.string.discussion)),
			MenuItem(title = stringResource(R.string.announcement)),
			MenuItem(title = stringResource(R.string.group)),
			MenuItem(title = stringResource(R.string.wrong_questions)),
	)

	ActivityPager(
			title = courseName,
			tabs = tabs,
			isTopBarContentFixed = true,
			sharedKey = "RainClassDetail_${navKey.classId}",
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			onNavigationClick = { backStack.navigateBack(activity) },
			topBarContent = { page ->
				when (page) {
					1 -> StudyLogSubTabs(studyLogPagerState)
					3 -> UnfinishedSubTabs(unfinishedTab) { unfinishedTab = it }
					4 -> DiscussionSubTabsWithSearch(
							selectedTab = discussionTab,
							query = discussionSearchQuery,
							onQueryChange = { discussionSearchQuery = it },
							onTabSelected = { discussionTab = it })

					5 -> DesignSearchBar(
							query = announcementSearchQuery,
							onQueryChange = { announcementSearchQuery = it },
							placeholder = stringResource(R.string.rain_class_search_announcements),
							modifier = Modifier.padding(bottom = 8.dp),
					)
				}
			},
			pageContent = { page ->
				when (page) {
					0 -> CourseInfoPage()
					1 -> StudyLogPage(
							classId = navKey.classId, pagerState = studyLogPagerState
					)

					2 -> StudyContentPage(classId = navKey.classId, backStack = backStack)
					3 -> UnfinishedPage(selectedSubTab = unfinishedTab)
					4 -> DiscussionPage(
							selectedSubTab = discussionTab, searchQuery = discussionSearchQuery
					)

					5 -> AnnouncementPage(searchQuery = announcementSearchQuery)
					6 -> GroupingPage()
					7 -> WrongQuestionPage()
				}
			},
	)
}


// ── 学习日志子 Tab ──────────────────────────────────────────────────────────

@Composable
private fun StudyLogSubTabs(pagerState: PagerState) {
	val coroutineScope = rememberCoroutineScope()
	val tabs = listOf("全部日志", "课堂", "课件", "试卷", "公告")

	SecondaryScrollableTabRow(
			edgePadding = dimensionResource(R.dimen.horizontal_padding),
			selectedTabIndex = pagerState.currentPage,
			containerColor = Color.Transparent,
			divider = {},
			indicator = {
				SquircleAnimatedIndicator(pagerState.currentPage)
			},
			tabs = {
				tabs.forEachIndexed { index, title ->
					UnboundedTab(
							selected = pagerState.currentPage == index,
							icon = null,
							text = title,
							onClick = {
								coroutineScope.launch { pagerState.animateScrollToPage(index) }
							})
				}
			})
}

// ── 未完成子 Tab ────────────────────────────────────────────────────────────

@Composable
private fun UnfinishedSubTabs(selectedTab: Int, onTabSelected: (Int) -> Unit) {
	val coroutineScope = rememberCoroutineScope()
	val tabs = listOf("全部", "未超时", "已超时")
	val pagerState = rememberPagerState(pageCount = { tabs.size })

	LaunchedEffect(selectedTab) {
		if (pagerState.currentPage != selectedTab) {
			pagerState.animateScrollToPage(selectedTab)
		}
	}
	LaunchedEffect(pagerState.currentPage) {
		onTabSelected(pagerState.currentPage)
	}

	SecondaryTabRow(
			selectedTabIndex = pagerState.currentPage,
			containerColor = Color.Transparent,
			indicator = {
				SquircleAnimatedIndicator(pagerState.currentPage, isTabScrollable = false)
			},
			divider = {},
			tabs = {
				tabs.forEachIndexed { index, title ->
					UnboundedTab(
							selected = pagerState.currentPage == index,
							icon = null,
							text = title,
							onClick = {
								coroutineScope.launch { pagerState.animateScrollToPage(index) }
							})
				}
			})
}

// ── 讨论区子 Tab + SearchBar ────────────────────────────────────────────────

@Composable
private fun DiscussionSubTabsWithSearch(
	selectedTab: Int,
	query: String,
	onQueryChange: (String) -> Unit,
	onTabSelected: (Int) -> Unit
) {
	val coroutineScope = rememberCoroutineScope()
	val tabs = listOf("全部", "学习讨论", "记分讨论", "普通讨论")
	val pagerState = rememberPagerState(pageCount = { tabs.size })

	LaunchedEffect(selectedTab) {
		if (pagerState.currentPage != selectedTab) {
			pagerState.animateScrollToPage(selectedTab)
		}
	}
	LaunchedEffect(pagerState.currentPage) {
		onTabSelected(pagerState.currentPage)
	}

	Column(modifier = Modifier.fillMaxWidth()) {
		SecondaryScrollableTabRow(
				edgePadding = 0.dp,
				indicator = {
					SquircleAnimatedIndicator(pagerState.currentPage)
				},
				selectedTabIndex = pagerState.currentPage,
				containerColor = Color.Transparent,
				divider = {},
				tabs = {
					tabs.forEachIndexed { index, title ->
						UnboundedTab(
								selected = pagerState.currentPage == index,
								icon = null,
								text = title,
								onClick = {
									coroutineScope.launch { pagerState.animateScrollToPage(index) }
								})
					}
				})

		DesignSearchBar(
			query = query,
			onQueryChange = onQueryChange,
			placeholder = stringResource(R.string.rain_class_search_discussions),
			modifier = Modifier.padding(bottom = 8.dp),
		)
	}
}

@Composable
private fun StudyLogPage(
	classId: String,
	pagerState: PagerState,
) {
	val viewModel: RainClassViewModel = viewModel()
	val studyLogList by viewModel.studyLogList.collectAsStateWithLifecycle(null)
//	val studyLogStatus by viewModel.studyLogStatus.collectAsStateWithLifecycle(null)

	val studyLogSections = viewModel.studyLogSections
	val studyLogUiStates = viewModel.studyLogUiStates
	var requestingPage by remember { mutableIntStateOf(-1) }

	LaunchedEffect(Unit) {
		viewModel.studyLogList.collect {
			if (!studyLogSections.containsKey(pagerState.currentPage)) {
				if (it.isNotEmpty()) {
					val leafIds = JsonArray(it.map { activity -> activity.getString("courseware_id").toJsonElement() })
					viewModel.getStudyLogStatus(classId, leafIds)
				} else {
					studyLogSections[requestingPage] = mutableStateListOf()
					studyLogUiStates[requestingPage] = UiState.Empty
				}
			}
		}
	}
	LaunchedEffect(Unit) {
		viewModel.studyLogStatus.collect { studyLogStatus ->
			if (requestingPage >= 0) {
				studyLogSections[requestingPage] = mutableStateListOf<SectionData>().apply {
					studyLogList?.forEach { activity ->
						val rows = mutableStateListOf(
								RowData(
										"类型",
										RainClassViewModel.getStudyLogTypeText(activity.getInteger("type"))
								), RowData(
								"创建时间",
								RainClassViewModel.formatTimestampMillie(activity.getLong("create_time"))
						)
						)
						activity.getString("courseware_id")?.takeIf { it.isNotEmpty() }
							?.let { coursewareId ->
//							rows += RowData("课件ID", coursewareId)
								studyLogStatus.getJsonObject(coursewareId)?.let { status ->
									val totalDone = status.getInteger("total_done")
									val leafStatus =
										activity.getJsonObject("content")?.getString("leaf_id")
											?.let { lid ->
												status.getJsonObject(lid)?.let { obj ->
													val total = obj.getIntValue("total", 0)
													val done = obj.getIntValue("done", 0)
													if (total > 0) "$done / $total" else null
												} ?: status.getInteger(lid)
													?.let { if (it == 1) "已完成" else "未完成" }
											}
									val doneText = leafStatus ?: when (totalDone) {
										-1 -> "未完成"
										0 -> "未完成"
										1 -> "已完成"
										else -> null
									}
									doneText?.let { rows += RowData("完成度", it) }
								}
							}
						activity.getJsonObject("content")?.let { content ->
							content.getLong("score_d")?.takeIf { it > 0 }?.let {
								rows += RowData(
										"截止时间", RainClassViewModel.formatTimestampMillie(it)
								)
							}
//						content.getInteger("leaf_id")?.takeIf { it > 0 }?.let {
//							rows += RowData("Leaf ID", it.toString())
//						}
						}

						when (activity.getInteger("type")) {
							5 -> {
								activity.getInteger("status")?.let {
									rows += RowData(
											"状态", when (it) {
										0 -> "未开始"
										1 -> "进行中"
										2 -> "已提交"
										3 -> "已结束"
										else -> it.toString()
									}
									)
								}
								activity.getLong("deadline")?.takeIf { it > 0 }?.let {
									rows += RowData(
											"截止时间", RainClassViewModel.formatTimestampMillie(it)
									)
								}
								activity.getInteger("total_score")?.let {
									rows += RowData("总分", it.toString())
								}
								activity.getInteger("score")?.let {
									rows += RowData("得分", it.toString())
								}
								activity.getInteger("problem_count")?.let {

									rows += RowData("题目数", it.toString())
								}
								activity.getInteger("limit")?.takeIf { it > 0 }?.let {
									rows += RowData("限时", "$it 分钟")
								}
								activity.getInteger("progress")?.let {
									rows += RowData("进度", "$it")
								}
								activity.getInteger("unfinished")?.let {
									rows += RowData("未完成", if (it == 1) "是" else "否")
								}
								if (activity.containsKey("is_single_paper")) {
									rows += RowData(
											"单卷模式",
											if (activity.getBooleanValue("is_single_paper")) "是" else "否"
									)
								}
								if (activity.containsKey("is_partial_participation")) {
									rows += RowData(
											"部分参与",
											if (activity.getBooleanValue("is_partial_participation")) "是" else "否"
									)
								}
								if (activity.containsKey("is_offline")) {
									rows += RowData(
											"离线考试",
											if (activity.getBooleanValue("is_offline")) "是" else "否"
									)
								}
								activity.getInteger("identity_auth")?.let {
									rows += RowData("身份认证", if (it == 1) "开启" else "关闭")
								}
								activity.getInteger("online_proctor")?.let {
									rows += RowData("线上监考", if (it == 1) "开启" else "关闭")
								}
							}
						}

						add(SectionData(title = activity.getString("title"), rows = rows))
					}
				}
				studyLogUiStates[requestingPage] = UiState.Content
			}
		}
	}

	LaunchedEffect(classId, pagerState.currentPage) {
		val page = pagerState.currentPage
		if (!studyLogSections.containsKey(page)) {
			requestingPage = page
			viewModel.getStudyLog(classId, RainClassViewModel.STUDY_LOG_TYPES[page] ?: -1)
		}
	}

	HorizontalPager(
			state = pagerState,
			modifier = Modifier.fillMaxSize(),
	) { page ->
		StatePage(state = studyLogUiStates[page] ?: UiState.Loading) {
			StaggerScreen(sections = studyLogSections.getOrElse(page) { remember { mutableStateListOf() } })
		}
	}
}

@Composable
private fun StudyContentPage(classId: String, backStack: MutableList<NavKey>) {
	val viewModel: RainClassViewModel = viewModel()
	val context = LocalContext.current
	val chapterList by viewModel.chapterList.collectAsStateWithLifecycle()
	val chapterUiState by viewModel.chapterUiState.collectAsStateWithLifecycle()
	val downloadingLeafIds by viewModel.downloadingLeafIds.collectAsStateWithLifecycle()

	LaunchedEffect(classId) {
		if (chapterUiState == UiState.Unstarted || chapterUiState == UiState.Error) {
			viewModel.getChapter(classId)
		}
	}

	// 提示消息
	LaunchedEffect(Unit) {
		val contextUtil = ContextUtil(context)
		viewModel.toastEvent.collect { message -> contextUtil.toast(message) }
	}

	// 无直接下载链接时回退到站内课件页
	LaunchedEffect(Unit) {
		viewModel.browserEvent.collect { url ->
			syncCookiesToWeb(context)
			backStack.add(Browser(url))
		}
	}

	// 小节节点的展开状态，key 为叶子 id；缺省为展开
	val expandedLeaves = remember { mutableStateMapOf<Long, Boolean>() }

	StatePage(state = chapterUiState) {
		PreferenceScreen(modifier = Modifier.fillMaxSize()) {
			chapterList.forEach { chapter ->
				val leaves = chapter.getJsonArray("section_leaf_list")
						?.jsonObjects().orEmpty()
				if (leaves.isEmpty()) return@forEach

				// 章节本体：每个叶子占一行（带 leaf_list 的只是折叠标题行）
				PreferenceCategory(title = chapter.getString("name")) {
					// 注意：builder 内不能读取展开状态，否则会重建 collectedItems 并
					// 在 PreferenceCategory 迭代时抛 ConcurrentModificationException。
					leaves.forEach { leaf ->
						item {
							LeafEntry(
									leaf = leaf,
									downloadingLeafIds = downloadingLeafIds,
									expanded = expandedLeaves[leaf.getLong("id")] ?: true,
									onToggle = {
										leaf.getLong("id")?.let { id ->
											expandedLeaves[id] = !(expandedLeaves[id] ?: true)
										}
									},
									onDownload = { target ->
										viewModel.downloadCourseware(classId, target)
									}
							)
						}
					}
				}

				// 小节内的子项：另起一组，展开时显示在章节下方
				leaves.forEach { leaf ->
					val children = leaf.getJsonArray("leaf_list")
							?.jsonObjects().orEmpty()
					if (children.isEmpty()) return@forEach
					val leafId = leaf.getLong("id") ?: return@forEach
//					if (!(expandedLeaves[leafId] ?: true)) return@forEach
					AnimatedVisibility(
							visible = expandedLeaves[leafId] ?: true,
							enter = expandVertically() + fadeIn(),
							exit = shrinkVertically() + fadeOut()
					) {
					PreferenceCategory {
						children.forEach { child ->
							item {
								LeafItemContent(
										leaf = child,
										isDownloading = child.getLong("id") in downloadingLeafIds,
										onDownload = {
											viewModel.downloadCourseware(classId, child)
										})
							}
						}
					}
					}
				}
			}
		}
	}
}

/**
 * 叶子入口：若含 `leaf_list` 则只渲染可折叠的标题行（子项由外层的独立分组渲染），
 * 否则直接渲染单条叶子。
 */
@Composable
private fun LeafEntry(
	leaf: JsonObject,
	downloadingLeafIds: Set<Long>,
	expanded: Boolean,
	onToggle: () -> Unit,
	onDownload: (JsonObject) -> Unit,
) {
	val children = leaf.getJsonArray("leaf_list")
	if (children == null || children.isEmpty()) {
		LeafItemContent(
				leaf = leaf,
				isDownloading = leaf.getLong("id") in downloadingLeafIds,
				onDownload = { onDownload(leaf) }
		)
		return
	}
	Preference(
			onClick = onToggle,
			title = leaf.getString("name").orEmpty(),
			icon = {
				Icon(
						painterResource(R.drawable.course),
						contentDescription = null,
						tint = MaterialTheme.colorScheme.primary
				)
			},
			trailing = {
				Icon(
						Icons.Rounded.KeyboardArrowDown,
						contentDescription = null,
						modifier = Modifier.rotate(if (expanded) 180f else 0f)
				)
			}
	)
}

/** 叶子条目（课件、视频、试卷等），课件类型带下载按钮 */
@Composable
private fun LeafItemContent(
	leaf: JsonObject,
	isDownloading: Boolean,
	onDownload: () -> Unit,
) {
	val leafType = leaf.getInteger("leaf_type")
	val isLocked = leaf.getBooleanValue("is_locked")
	val isScore = leaf.getBooleanValue("is_score")
	val summary = buildList {
		add(RainClassViewModel.getLeafTypeText(leafType))
		if (isLocked) add("已锁定")
		if (isScore) add("记分")
		leaf.getLong("score_deadline")?.takeIf { it > 0 }?.let {
			add("截止 ${RainClassViewModel.formatTimestampMillie(it)}")
		}
	}.joinToString(" · ")
	Preference(
			onClick = null,
			title = leaf.getString("name").orEmpty(),
			summary = summary,
			trailing = if (leafType == 3) {
				{
					if (isDownloading) {
						DesignCircularProgressIndicator(
							modifier = Modifier.size(24.dp),
							strokeWidth = 2.dp
						)
					} else {
						IconButton(onClick = onDownload) {
							Icon(
									Icons.Rounded.Download,
									contentDescription = stringResource(
											R.string.download_courseware
									)
							)
						}
					}
				}
			} else null,
			icon = {
				Icon(
						painterResource(RainClassViewModel.getLeafTypeIcon(leafType)),
						contentDescription = null,
						tint = MaterialTheme.colorScheme.primary
				)
			})
}

@Composable
private fun UnfinishedPage(selectedSubTab: Int) {
	StatePage {
		StaggerScreen()
	}
}

@Composable
private fun DiscussionPage(selectedSubTab: Int, searchQuery: String) {
	StatePage {
		StaggerScreen()
	}
}

@Composable
private fun AnnouncementPage(searchQuery: String) {
	StatePage {
		StaggerScreen()
	}
}

@Composable
private fun GroupingPage() {
	StatePage {
		StaggerScreen()
	}
}

@Composable
private fun WrongQuestionPage() {
	StatePage {
		StaggerScreen()
	}
}

@Composable
private fun CourseInfoPage() {
	val viewModel: RainClassViewModel = viewModel()
	val courseInfo by viewModel.courseInfo.collectAsStateWithLifecycle()
	val courseInfoUiState by viewModel.courseInfoUiState.collectAsStateWithLifecycle()
	val noneString = stringResource(R.string.none)
	val courseNameLabel = stringResource(R.string.course_name)
	val courseShortNameLabel = stringResource(R.string.course_short_name)
	val classroomNameLabel = stringResource(R.string.classroom_name_label)
	val classroomShortNameLabel = stringResource(R.string.classroom_short_name)
	val courseIdLabel = stringResource(R.string.course_id)
	val classroomIdLabel = stringResource(R.string.classroom_id_label)
	val basicInfoTitle = stringResource(R.string.basic_info)
	val teacherLabel = stringResource(R.string.teacher_label)
	val studentsCountLabel = stringResource(R.string.students_count_label)
	val teacherEnrollmentTitle = stringResource(R.string.rain_class_section_teacher_enrollment)
	val courseStartLabel = stringResource(R.string.course_start_time)
	val courseEndLabel = stringResource(R.string.course_end_time)
	val scheduleTitle = stringResource(R.string.rain_class_section_schedule)
	val userRoleLabel = stringResource(R.string.user_role_label)
	val roleAdmin = stringResource(R.string.admin)
	val roleTeacher = stringResource(R.string.teacher)
	val roleAssistant = stringResource(R.string.assistant)
	val roleStudent = stringResource(R.string.role_student)
	val platformLabel = stringResource(R.string.platform_label)
	val platformOther = stringResource(R.string.other)
	val platformXuetangx = stringResource(R.string.xuetangx)
	val platformRainClass = stringResource(R.string.rain_class)
	val schoolDomainLabel = stringResource(R.string.school_domain)
	val platformInfoTitle = stringResource(R.string.rain_class_section_platform)
	val groupFeatureLabel = stringResource(R.string.group_feature)
	val discussionFeatureLabel = stringResource(R.string.discussion_feature)
	val classmatesFeatureLabel = stringResource(R.string.classmates_feature)
	val questionsFeatureLabel = stringResource(R.string.questions_feature)
	val featuresTitle = stringResource(R.string.rain_class_section_features)
	val classEndedLabel = stringResource(R.string.class_ended_label)
	val extraInfoTitle = stringResource(R.string.rain_class_section_extra)
	val statusOn = stringResource(R.string.rain_class_status_on)
	val statusOff = stringResource(R.string.rain_class_status_off)
	val boolYes = stringResource(R.string.yes)
	val boolNo = stringResource(R.string.no)
	val sections = remember(courseInfo, noneString) {
		mutableStateListOf<SectionData>().apply {
			courseInfo?.let { info ->
				val basicRows = mutableStateListOf<RowData>()
				basicRows += RowData(courseNameLabel, info.getString("course_name", noneString))
				info.getString("course_short_name")?.takeIf { it.isNotEmpty() }?.let {
					basicRows += RowData(courseShortNameLabel, it)
				}
				basicRows += RowData(classroomNameLabel, info.getString("name", noneString))
				info.getString("short_name")?.takeIf { it.isNotEmpty() }?.let {
					basicRows += RowData(classroomShortNameLabel, it)
				}
				basicRows += RowData(courseIdLabel, info.getString("course_id", noneString))
				basicRows += RowData(classroomIdLabel, info.getString("id", noneString))
				add(SectionData(title = basicInfoTitle, rows = basicRows))

				val teacherRows = mutableStateListOf(
						RowData(teacherLabel, info.getString("teacher_name", noneString)),
						RowData(studentsCountLabel, info.getString("students_count", noneString))
				)
				add(SectionData(title = teacherEnrollmentTitle, rows = teacherRows))

				val timeRows = mutableStateListOf(
						RowData(
								courseStartLabel,
								RainClassViewModel.formatTimestampMillie(info.getLong("class_start"))
						), RowData(
						courseEndLabel,
						RainClassViewModel.formatTimestampMillie(info.getLong("class_end"))
				)
				)
				add(SectionData(title = scheduleTitle, rows = timeRows))

				val platformRows = mutableStateListOf(
						RowData(
								userRoleLabel, when (info.getIntValue("user_role")) {
							1 -> roleAdmin
							2 -> roleTeacher
							3 -> roleAssistant
							5 -> roleStudent
							else -> info.getIntValue("user_role").toString()
						}
						), RowData(
						platformLabel, when (info.getIntValue("platform")) {
					1 -> platformOther
					2 -> platformXuetangx
					3 -> platformRainClass
					else -> info.getString("platform", noneString)
				}
				)
				)
				info.getString("university_domain")?.takeIf { it.isNotEmpty() }?.let {
					platformRows += RowData(schoolDomainLabel, it)
				}
				add(SectionData(title = platformInfoTitle, rows = platformRows))

				info.getJsonObject("settings")?.let { settings ->
					val settingsRows = mutableStateListOf(
							RowData(
									groupFeatureLabel,
									if (settings.getBooleanValue("group")) statusOn else statusOff
							), RowData(
							discussionFeatureLabel,
							if (settings.getBooleanValue("discussion")) statusOn else statusOff
					), RowData(
							classmatesFeatureLabel,
							if (settings.getBooleanValue("classmates")) statusOn else statusOff
					), RowData(
							questionsFeatureLabel,
							if (settings.getBooleanValue("questions")) statusOn else statusOff
					)
					)
					add(SectionData(title = featuresTitle, rows = settingsRows))
				}

				info.getJsonObject("extra_info")?.let { extraInfo ->
					val extraRows = mutableStateListOf(
							RowData(
									classEndedLabel,
									if (extraInfo.getBooleanValue("has_classend")) boolYes else boolNo
							)
					)
					add(SectionData(title = extraInfoTitle, rows = extraRows))
				}
			}
		}
	}
	StatePage(state = courseInfoUiState) {

		StaggerScreen(sections = sections)
	}
}