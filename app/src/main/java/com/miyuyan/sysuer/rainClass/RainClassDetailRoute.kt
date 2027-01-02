package com.miyuyan.sysuer.rainClass

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.getBooleanValue
import com.miyuyan.sysuer.api.getIntValue
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.toJsonElement
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.RainClassDetail
import com.miyuyan.sysuer.nav.RainClassHomework
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignCheckbox
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.DesignFloatingToolbarHost
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.theme.design.LocalBottomSheetProvidesScroll
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionCard
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.SquircleAnimatedIndicator
import com.miyuyan.sysuer.view.StaggerScreen
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.UiState
import com.miyuyan.sysuer.view.UnboundedTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun RainClassDetailRoute(
	backStack: MutableList<NavKey>,
	navKey: RainClassDetail = backStack.lastOrNull() as RainClassDetail,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: RainClassViewModel = viewModel()
	val activity = LocalActivity.current
	val context = LocalContext.current
	val courseList by viewModel.courseList.collectAsStateWithLifecycle()
	val courseInfo by viewModel.courseInfo.collectAsStateWithLifecycle()
	val allUnfinished by viewModel.unfinishedList.collectAsStateWithLifecycle()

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
			MenuItem(title = stringResource(R.string.rain_class_tab_score_report)),
			MenuItem(title = stringResource(R.string.rain_class_tab_materials)),
	)

	ActivityPager(
			title = courseName,
			tabs = tabs,
			isTopBarContentFixed = true,
			sharedKey = "RainClassDetail_${navKey.classId}",
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			onNavigationClick = { backStack.navigateBack(activity) },
			actions = {
				IconButton(
					onClick = {
						syncCookiesToWeb(context)
						backStack.add(Browser("https://www.yuketang.cn/v2/web/studentLog/${navKey.classId}"))
					},
				) {
					Icon(
						imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
						contentDescription = stringResource(R.string.open_in_browser),
					)
				}
			},
			topBarContent = { page ->
				when (page) {
					1 -> StudyLogSubTabs(studyLogPagerState)
					3 -> {
						val now = System.currentTimeMillis()
						val overdueCount = remember(allUnfinished, now) {
							allUnfinished.count { RainClassViewModel.isActivityOverdue(it, now) }
						}
						val activeCount = (allUnfinished.size - overdueCount).coerceAtLeast(0)
						UnfinishedSubTabs(
							selectedTab = unfinishedTab,
							totalCount = allUnfinished.size,
							activeCount = activeCount,
							overdueCount = overdueCount,
							onTabSelected = { unfinishedTab = it },
						)
					}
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
					3 -> UnfinishedPage(
						classId = navKey.classId,
						selectedSubTab = unfinishedTab,
						backStack = backStack,
					)
					4 -> DiscussionPage(
						classId = navKey.classId,
						backStack = backStack,
						selectedSubTab = discussionTab,
						searchQuery = discussionSearchQuery,
					)
					5 -> AnnouncementPage(
						classId = navKey.classId,
						backStack = backStack,
						searchQuery = announcementSearchQuery,
					)
					6 -> GroupingPage(classId = navKey.classId, backStack = backStack)
					7 -> WrongQuestionPage(classId = navKey.classId, backStack = backStack)
					8 -> ScoreReportPage(classId = navKey.classId, backStack = backStack)
					9 -> LearningMaterialsPage(classId = navKey.classId, backStack = backStack)
				}
			},
	)
}


// ── 学习日志子 Tab ──────────────────────────────────────────────────────────

@Composable
private fun StudyLogSubTabs(pagerState: PagerState) {
	val coroutineScope = rememberCoroutineScope()
	val tabs = listOf("全部日志", "课堂", "线上学习", "试卷", "公告")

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
private fun UnfinishedSubTabs(
	selectedTab: Int,
	totalCount: Int,
	activeCount: Int,
	overdueCount: Int,
	onTabSelected: (Int) -> Unit,
) {
	val tabs = if (totalCount > 0) {
		listOf("全部 ($totalCount)", "未超时 ($activeCount)", "已超时 ($overdueCount)")
	} else {
		listOf("全部", "未超时", "已超时")
	}
	val safeIndex = selectedTab.coerceIn(tabs.indices)

	SecondaryTabRow(
			selectedTabIndex = safeIndex,
			containerColor = Color.Transparent,
			indicator = {
				SquircleAnimatedIndicator(safeIndex, isTabScrollable = false)
			},
			divider = {},
			tabs = {
				tabs.forEachIndexed { index, title ->
					UnboundedTab(
							selected = safeIndex == index,
							icon = null,
							text = title,
							onClick = { onTabSelected(index) },
					)
				}
			})
}

// ── 讨论区子 Tab + SearchBar ────────────────────────────────────────────────

@Composable
private fun DiscussionSubTabsWithSearch(
	selectedTab: Int,
	query: String,
	onQueryChange: (String) -> Unit,
	onTabSelected: (Int) -> Unit,
) {
	val tabs = listOf("全部", "学习讨论", "记分讨论", "普通讨论")
	val safeIndex = selectedTab.coerceIn(tabs.indices)

	Column(modifier = Modifier.fillMaxWidth()) {
		SecondaryScrollableTabRow(
				edgePadding = 0.dp,
				indicator = {
					SquircleAnimatedIndicator(safeIndex)
				},
				selectedTabIndex = safeIndex,
				containerColor = Color.Transparent,
				divider = {},
				tabs = {
					tabs.forEachIndexed { index, title ->
						UnboundedTab(
								selected = safeIndex == index,
								icon = null,
								text = title,
								onClick = { onTabSelected(index) },
						)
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
	val studyLogSections = viewModel.studyLogSections
	val studyLogUiStates = viewModel.studyLogUiStates

	HorizontalPager(
			state = pagerState,
			modifier = Modifier.fillMaxSize(),
	) { page ->
		LaunchedEffect(classId, page) {
			if (!studyLogSections.containsKey(page)) {
				studyLogUiStates[page] = UiState.Loading
				val activities = runCatching {
					viewModel.fetchStudyLogActivities(
						courseId = classId,
						type = RainClassViewModel.STUDY_LOG_TYPES[page] ?: -1,
					)
				}.getOrElse {
					studyLogUiStates[page] = UiState.Error
					return@LaunchedEffect
				}
				if (activities.isEmpty()) {
					studyLogSections[page] = mutableStateListOf()
					studyLogUiStates[page] = UiState.Empty
					return@LaunchedEffect
				}
				val coursewareIds = JsonArray(
					activities.mapNotNull { it.getString("courseware_id")?.takeIf(String::isNotBlank)?.toJsonElement() },
				)
				val studyLogStatus = if (coursewareIds.isNotEmpty()) {
					viewModel.fetchStudyLogStatus(classId, coursewareIds)
				} else null
				studyLogSections[page] = mutableStateListOf<SectionData>().apply {
					activities.forEach { activity ->
						val rows = mutableStateListOf(
							RowData(
								"类型",
								RainClassViewModel.getStudyLogTypeText(activity.getInteger("type")),
							),
							RowData(
								"创建时间",
								RainClassViewModel.formatTimestampMillie(activity.getLong("create_time")),
							),
						)
						activity.getString("courseware_id")?.takeIf { it.isNotEmpty() }?.let { coursewareId ->
							studyLogStatus?.getJsonObject(coursewareId)?.let { status ->
								val totalDone = status.getInteger("total_done")
								val leafStatus = activity.getJsonObject("content")?.getString("leaf_id")
									?.let { lid ->
										status.getJsonObject(lid)?.let { obj ->
											val total = obj.getIntValue("total", 0)
											val done = obj.getIntValue("done", 0)
											if (total > 0) "$done / $total" else null
										} ?: status.getInteger(lid)
											?.let { if (it == 1) "已完成" else "未完成" }
									}
								val doneText = leafStatus ?: when (totalDone) {
									-1, 0 -> "未完成"
									1 -> "已完成"
									else -> null
								}
								doneText?.let { rows += RowData("完成度", it) }
							}
						}
						activity.getJsonObject("content")?.let { content ->
							content.getLong("score_d")?.takeIf { it > 0 }?.let {
								rows += RowData("截止时间", RainClassViewModel.formatTimestampMillie(it))
							}
						}
						when (activity.getInteger("type")) {
							5 -> {
								activity.getInteger("status")?.let {
									rows += RowData(
										"状态",
										when (it) {
											0 -> "未开始"
											1 -> "进行中"
											2 -> "已提交"
											3 -> "已结束"
											else -> it.toString()
										},
									)
								}
								activity.getLong("deadline")?.takeIf { it > 0 }?.let {
									rows += RowData("截止时间", RainClassViewModel.formatTimestampMillie(it))
								}
								activity.getInteger("total_score")?.let { rows += RowData("总分", it.toString()) }
								activity.getInteger("score")?.let { rows += RowData("得分", it.toString()) }
								activity.getInteger("problem_count")?.let { rows += RowData("题目数", it.toString()) }
								activity.getInteger("limit")?.takeIf { it > 0 }?.let { rows += RowData("限时", "$it 分钟") }
								activity.getInteger("progress")?.let { rows += RowData("进度", "$it") }
								activity.getInteger("unfinished")?.let { rows += RowData("未完成", if (it == 1) "是" else "否") }
								if (activity.containsKey("is_single_paper")) {
									rows += RowData("单卷模式", if (activity.getBooleanValue("is_single_paper")) "是" else "否")
								}
								if (activity.containsKey("is_partial_participation")) {
									rows += RowData("部分参与", if (activity.getBooleanValue("is_partial_participation")) "是" else "否")
								}
								if (activity.containsKey("is_offline")) {
									rows += RowData("离线考试", if (activity.getBooleanValue("is_offline")) "是" else "否")
								}
								activity.getInteger("identity_auth")?.let { rows += RowData("身份认证", if (it == 1) "开启" else "关闭") }
								activity.getInteger("online_proctor")?.let { rows += RowData("线上监考", if (it == 1) "开启" else "关闭") }
							}
						}
						add(SectionData(title = activity.getString("title"), rows = rows))
					}
				}
				studyLogUiStates[page] = UiState.Content
			}
		}

		StatePage(
			state = studyLogUiStates[page] ?: UiState.Loading,
			onRetry = {
				studyLogSections.remove(page)
				studyLogUiStates[page] = UiState.Loading
			},
		) {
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

	val bottomOverlay = LocalBottomOverlayPadding.current
	var selectionMode by remember { mutableStateOf(false) }
	var selectedIds by remember(chapterList) { mutableStateOf(setOf<Long>()) }
	var pendingBatchLeaves by remember { mutableStateOf<List<JsonObject>?>(null) }

	val allCoursewareLeaves = remember(chapterList) {
		RainClassViewModel.collectCoursewareLeaves(chapterList)
	}

	val batchDownloadLabel = stringResource(R.string.batch_download)
	val selectAllLabel = stringResource(R.string.batch_select_all)
	val cancelLabel = stringResource(R.string.cancel)
	val downloadLabel = stringResource(R.string.download)

	val toolbarActions = remember(
		allCoursewareLeaves, selectionMode, selectedIds,
		batchDownloadLabel, selectAllLabel, cancelLabel, downloadLabel,
	) {
		when {
			allCoursewareLeaves.isEmpty() -> emptyList()
			!selectionMode -> listOf(
				MenuItem(
					title = "$batchDownloadLabel (${allCoursewareLeaves.size})",
					iconVector = Icons.Rounded.Download,
					onClick = {
						selectionMode = true
						selectedIds = allCoursewareLeaves.mapNotNull { it.getLong("id") }.toSet()
					},
				),
			)
			else -> listOf(
				MenuItem(
					title = selectAllLabel,
					iconVector = Icons.Rounded.SelectAll,
					onClick = {
						selectedIds = if (selectedIds.size == allCoursewareLeaves.size) {
							emptySet()
						} else {
							allCoursewareLeaves.mapNotNull { it.getLong("id") }.toSet()
						}
					},
				),
				MenuItem(
					title = cancelLabel,
					iconVector = Icons.Rounded.Close,
					onClick = {
						selectionMode = false
						selectedIds = emptySet()
					},
				),
				MenuItem(
					title = "$downloadLabel (${selectedIds.size})",
					iconVector = Icons.Rounded.Download,
					enabled = selectedIds.isNotEmpty(),
					onClick = {
						val targets = allCoursewareLeaves.filter { it.getLong("id") in selectedIds }
						if (targets.isNotEmpty()) pendingBatchLeaves = targets
					},
				),
			)
		}
	}
	val listBottomPadding = (if (toolbarActions.isNotEmpty()) 96.dp else 24.dp) + bottomOverlay

	DesignFloatingToolbarHost(
		actions = toolbarActions,
		modifier = Modifier
			.navigationBarsPadding()
			.padding(horizontal = 16.dp, vertical = 16.dp),
	) {
		StatePage(state = chapterUiState) {
			PreferenceScreen(
				modifier = Modifier.fillMaxSize(),
				bottomPadding = listBottomPadding,
			) {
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
									selectionMode = selectionMode,
									selectedIds = selectedIds,
									onToggleSelect = { id ->
										selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
									},
									expanded = expandedLeaves[leaf.getLong("id")] ?: true,
									onToggle = {
										leaf.getLong("id")?.let { id ->
											expandedLeaves[id] = !(expandedLeaves[id] ?: true)
										}
									},
									onOpenHomework = { target ->
										val id = target.getLong("id") ?: return@LeafEntry
										backStack.add(
											RainClassHomework(
												classId = classId,
												leafId = id,
												title = target.getString("name").orEmpty(),
												leafType = target.getInteger("leaf_type") ?: 6,
											),
										)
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
					AnimatedVisibility(
							visible = expandedLeaves[leafId] ?: true,
							enter = expandVertically() + fadeIn(),
							exit = shrinkVertically() + fadeOut()
					) {
						PreferenceCategory {
							children.forEach { child ->
								item {
									val childId = child.getLong("id")
									LeafItemContent(
											leaf = child,
											isDownloading = childId in downloadingLeafIds,
											selectionMode = selectionMode,
											isSelected = childId in selectedIds,
											onToggleSelect = {
												if (childId != null) {
													selectedIds = if (childId in selectedIds) selectedIds - childId else selectedIds + childId
												}
											},
											onOpenHomework = {
												if (childId != null) {
													backStack.add(
														RainClassHomework(
															classId = classId,
															leafId = childId,
															title = child.getString("name").orEmpty(),
															leafType = child.getInteger("leaf_type") ?: 6,
														),
													)
												}
											},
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

	pendingBatchLeaves?.let { targets ->
		DesignAlertDialog(
			title = stringResource(R.string.batch_download),
			onDismissRequest = { pendingBatchLeaves = null },
			confirmText = stringResource(R.string.confirm),
			onConfirm = {
				pendingBatchLeaves = null
				selectionMode = false
				selectedIds = emptySet()
				viewModel.downloadAllCourseware(classId, targets)
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = { pendingBatchLeaves = null },
		) {
			Text(stringResource(R.string.batch_download_confirm, targets.size))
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
	selectionMode: Boolean,
	selectedIds: Set<Long>,
	onToggleSelect: (Long) -> Unit,
	expanded: Boolean,
	onToggle: () -> Unit,
	onOpenHomework: (JsonObject) -> Unit,
	onDownload: (JsonObject) -> Unit,
) {
	val children = leaf.getJsonArray("leaf_list")
	if (children.isNullOrEmpty()) {
		val leafId = leaf.getLong("id")
		LeafItemContent(
				leaf = leaf,
				isDownloading = leafId in downloadingLeafIds,
				selectionMode = selectionMode,
				isSelected = leafId in selectedIds,
				onToggleSelect = { if (leafId != null) onToggleSelect(leafId) },
				onOpenHomework = { onOpenHomework(leaf) },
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

/** 叶子条目（课件、视频、试卷、作业等），课件支持单/批量下载，作业/试卷点击进入查看页 */
@Composable
private fun LeafItemContent(
	leaf: JsonObject,
	isDownloading: Boolean,
	selectionMode: Boolean,
	isSelected: Boolean,
	onToggleSelect: () -> Unit,
	onOpenHomework: () -> Unit,
	onDownload: () -> Unit,
) {
	val leafType = leaf.getInteger("leaf_type")
	val isCourseware = leafType == 3
	val isHomeworkOrExam = leafType == 5 || leafType == 6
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
			onClick = when {
				selectionMode && isCourseware -> onToggleSelect
				isHomeworkOrExam -> onOpenHomework
				else -> null
			},
			title = leaf.getString("name").orEmpty(),
			summary = summary,
			trailing = if (!selectionMode && isCourseware) {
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
				if (selectionMode && isCourseware) {
					DesignCheckbox(
						checked = isSelected,
						onCheckedChange = { onToggleSelect() },
					)
				} else {
					Icon(
							painterResource(RainClassViewModel.getLeafTypeIcon(leafType)),
							contentDescription = null,
							tint = MaterialTheme.colorScheme.primary
					)
				}
			})
}

@Composable
private fun UnfinishedPage(
	classId: String,
	selectedSubTab: Int,
	backStack: MutableList<NavKey>,
) {
	val viewModel: RainClassViewModel = viewModel()
	val allUnfinished by viewModel.unfinishedList.collectAsStateWithLifecycle()
	val studyStat by viewModel.studyStat.collectAsStateWithLifecycle()
	val todoCount by viewModel.todoCount.collectAsStateWithLifecycle()
	val state by viewModel.unfinishedUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	LaunchedEffect(classId) {
		if (state == UiState.Unstarted || state == UiState.Error) {
			viewModel.getUnfinishedActivities(classId)
		}
	}

	val filtered = remember(allUnfinished, selectedSubTab) {
		val now = System.currentTimeMillis()
		when (selectedSubTab) {
			1 -> allUnfinished.filter { !RainClassViewModel.isActivityOverdue(it, now) }
			2 -> allUnfinished.filter { RainClassViewModel.isActivityOverdue(it, now) }
			else -> allUnfinished
		}
	}

	val listState = rememberLazyListState()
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
				start = 16.dp,
				top = 12.dp,
				end = 16.dp,
				bottom = 24.dp + bottomOverlay,
			),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			if (studyStat != null || todoCount != null) {
				item {
					DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(6.dp),
						) {
							studyStat?.let { stat ->
								val unitDisplay = stat.getJsonObject("unit_progress")?.getString("display")
								val progress = stat.getString("study_progress")
								val score = stat.getString("score")
								Row(
									modifier = Modifier.fillMaxWidth(),
									horizontalArrangement = Arrangement.SpaceBetween,
								) {
									unitDisplay?.let {
										Column {
											Text(
												text = stringResource(R.string.rain_class_unit_progress),
												style = MaterialTheme.typography.labelSmall,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
											Text(
												text = it,
												style = MaterialTheme.typography.titleMedium,
												fontWeight = FontWeight.SemiBold,
											)
										}
									}
									progress?.let {
										Column(horizontalAlignment = Alignment.CenterHorizontally) {
											Text(
												text = stringResource(R.string.rain_class_study_progress),
												style = MaterialTheme.typography.labelSmall,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
											Text(
												text = "$it%",
												style = MaterialTheme.typography.titleMedium,
												fontWeight = FontWeight.SemiBold,
												color = MaterialTheme.colorScheme.primary,
											)
										}
									}
									score?.let {
										Column(horizontalAlignment = Alignment.End) {
											Text(
												text = stringResource(R.string.rain_class_score_final),
												style = MaterialTheme.typography.labelSmall,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
											Text(
												text = it,
												style = MaterialTheme.typography.titleMedium,
												fontWeight = FontWeight.SemiBold,
											)
										}
									}
								}
							}
							todoCount?.let { count ->
								val d7 = count.getInteger("within_7_days") ?: 0
								val d15 = count.getInteger("within_15_days") ?: 0
								val d30 = count.getInteger("within_30_days") ?: 0
								if (d7 > 0 || d15 > 0 || d30 > 0) {
									val summary = listOfNotNull(
										d7.takeIf { it > 0 }?.let { "${stringResource(R.string.rain_class_within_days, 7)}: $it" },
										d15.takeIf { it > 0 }?.let { "${stringResource(R.string.rain_class_within_days, 15)}: $it" },
										d30.takeIf { it > 0 }?.let { "${stringResource(R.string.rain_class_within_days, 30)}: $it" },
									).joinToString(" · ")
									Text(
										text = summary,
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.tertiary,
									)
								}
							}
						}
					}
				}
			}

			if (state == UiState.Loading) {
				item {
					Box(
						modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
						contentAlignment = Alignment.Center,
					) {
						DesignCircularProgressIndicator(modifier = Modifier.size(28.dp))
					}
				}
			} else if (filtered.isEmpty()) {
				item {
					// 注意：不能在 LazyColumn 的 item 内嵌套 StatePage（StatePage 内部带 verticalScroll，会触发无限高度约束崩溃）
					Column(
						modifier = Modifier
							.fillMaxWidth()
							.padding(vertical = 32.dp),
						horizontalAlignment = Alignment.CenterHorizontally,
						verticalArrangement = Arrangement.spacedBy(12.dp),
					) {
						Text(
							text = stringResource(
								if (state == UiState.Error) R.string.load_failed
								else R.string.no_data_available,
							),
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
						)
						if (state == UiState.Error) {
							DesignFilledTonalButton(
								onClick = { viewModel.getUnfinishedActivities(classId) },
							) {
								Text(stringResource(R.string.retry))
							}
						}
					}
				}
			} else {
				items(filtered) { activity ->
					val title = activity.getString("title")
						?: activity.getString("name")
						?: activity.getString("leaf_level_title").orEmpty()
					val leafType = activity.getInteger("leaf_type")
					val typeText = if (leafType != null) RainClassViewModel.getLeafTypeText(leafType)
					else RainClassViewModel.getStudyLogTypeText(activity.getInteger("type"))
					val deadline = (activity.getLong("deadline")?.takeIf { it > 0 }
						?: activity.getLong("score_deadline")?.takeIf { it > 0 }
						?: activity.getLong("end_time")?.takeIf { it > 0 })
						?.let { RainClassViewModel.formatTimestampMillie(it) }
					val leafId = activity.getLong("leaf_id") ?: activity.getLong("id")
					val isOpenable = leafId != null && (leafType == 5 || leafType == 6)

					val cardContent: @Composable () -> Unit = {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(4.dp),
						) {
							Row(
								modifier = Modifier.fillMaxWidth(),
								horizontalArrangement = Arrangement.SpaceBetween,
								verticalAlignment = Alignment.CenterVertically,
							) {
								Text(
									text = typeText,
									style = MaterialTheme.typography.labelMedium,
									color = MaterialTheme.colorScheme.primary,
									fontWeight = FontWeight.SemiBold,
								)
								deadline?.let {
									Text(
										text = "${stringResource(R.string.ddl)}: $it",
										style = MaterialTheme.typography.labelSmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
							}
							Text(
								text = title.ifBlank { stringResource(R.string.unknown) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Medium,
							)
							activity.getString("chapter_name")?.takeIf { it.isNotBlank() }?.let { ch ->
								Text(
									text = ch,
									style = MaterialTheme.typography.bodySmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
								)
							}
						}
					}
					if (isOpenable) {
						DesignElevatedCard(
							modifier = Modifier.fillMaxWidth(),
							onClick = {
								backStack.add(
									RainClassHomework(
										classId = classId,
										leafId = leafId,
										title = title,
										leafType = leafType,
									),
								)
							},
							content = { cardContent() },
						)
					} else {
						DesignElevatedCard(
							modifier = Modifier.fillMaxWidth(),
							content = { cardContent() },
						)
					}
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscussionPage(
	classId: String,
	backStack: MutableList<NavKey>,
	selectedSubTab: Int,
	searchQuery: String,
) {
	val viewModel: RainClassViewModel = viewModel()
	val context = LocalContext.current
	val items by viewModel.discussionList.collectAsStateWithLifecycle()
	val state by viewModel.discussionUiState.collectAsStateWithLifecycle()
	val topicDetail by viewModel.topicDetail.collectAsStateWithLifecycle()
	val topicComments by viewModel.topicComments.collectAsStateWithLifecycle()
	val topicDetailLoading by viewModel.topicDetailLoading.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current
	var activeTopic by remember { mutableStateOf<JsonObject?>(null) }

	val ol = RainClassViewModel.discussionOlForTab(selectedSubTab)
	LaunchedEffect(classId, ol, searchQuery) {
		if (searchQuery.isNotBlank()) delay(250.milliseconds)
		viewModel.getDiscussions(classId, ol = ol, query = searchQuery)
	}

	val listState = rememberLazyListState()
	StatePage(
		state = if (state == UiState.Content && items.isEmpty()) UiState.Empty else state,
		onRetry = { viewModel.getDiscussions(classId, ol = ol, query = searchQuery) },
	) {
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
					start = 16.dp,
					top = 8.dp,
					end = 16.dp,
					bottom = 24.dp + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(items) { topic ->
					val topicId = topic.getLong("id")
					val title = topic.getString("topic_name")
						?: topic.getString("title").orEmpty()
					val chapterName = topic.getString("chapter_name").orEmpty()
					val unitName = topic.getString("unit_name").orEmpty()
					val breadcrumb = listOf(chapterName, unitName).filter { it.isNotBlank() }.joinToString(" / ")
					val authorInfo = topic.getJsonObject("user_info")
					val authorName = authorInfo?.getString("name")
						?: authorInfo?.getString("nickname").orEmpty()
					val publishTime = (topic.getLong("publish_time")?.takeIf { it > 0 })
						?.let { RainClassViewModel.formatTimestampMillie(it) }
						?: topic.getString("create_time").orEmpty().take(16).replace('T', ' ')
					val liked = topic.getInteger("liked") ?: 0
					val commented = topic.getInteger("commented") ?: 0
					val isTop = (topic.getInteger("is_top") ?: 0) == 1
					val isEssence = (topic.getInteger("is_essence") ?: 0) == 1
					val isScored = (topic.getInteger("comment_score_type") ?: 0) > 0 || (topic.getInteger("topic_score_type") ?: 0) > 0
					val contentText = topic.getJsonObject("content")?.getString("text").orEmpty()
					val attachmentCount = topic.getJsonObject("content")?.getJsonArray("accessory_list")?.size ?: 0

					DesignElevatedCard(
						modifier = Modifier.fillMaxWidth(),
						onClick = {
							activeTopic = topic
							if (topicId != null) {
								viewModel.loadTopicDetail(classId, topicId)
							}
						},
					) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(6.dp),
						) {
							if (isTop || isEssence || isScored) {
								Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
									if (isTop) {
										Text(
											text = stringResource(R.string.rain_class_discussion_pinned),
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.error,
											fontWeight = FontWeight.SemiBold,
										)
									}
									if (isEssence) {
										Text(
											text = stringResource(R.string.rain_class_discussion_essence),
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.tertiary,
											fontWeight = FontWeight.SemiBold,
										)
									}
									if (isScored) {
										Text(
											text = stringResource(R.string.rain_class_discussion_scored),
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.primary,
											fontWeight = FontWeight.SemiBold,
										)
									}
								}
							}
							Text(
								text = title.ifBlank { stringResource(R.string.discussion) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.SemiBold,
							)
							if (breadcrumb.isNotBlank()) {
								Text(
									text = breadcrumb,
									style = MaterialTheme.typography.bodySmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
								)
							}
							if (contentText.isNotBlank()) {
								Text(
									text = contentText,
									style = MaterialTheme.typography.bodyMedium,
									maxLines = 2,
									overflow = TextOverflow.Ellipsis,
								)
							}
							Row(
								modifier = Modifier.fillMaxWidth(),
								horizontalArrangement = Arrangement.SpaceBetween,
								verticalAlignment = Alignment.CenterVertically,
							) {
								Text(
									text = listOf(authorName, publishTime).filter { it.isNotBlank() }.joinToString(" · "),
									style = MaterialTheme.typography.labelSmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
									modifier = Modifier.weight(1f),
								)
								Spacer(modifier = Modifier.width(8.dp))
								Row(
									horizontalArrangement = Arrangement.spacedBy(10.dp),
									verticalAlignment = Alignment.CenterVertically,
								) {
									if (attachmentCount > 0) {
										Row(
											horizontalArrangement = Arrangement.spacedBy(2.dp),
											verticalAlignment = Alignment.CenterVertically,
										) {
											Icon(
												imageVector = Icons.Rounded.Description,
												contentDescription = null,
												modifier = Modifier.size(14.dp),
												tint = MaterialTheme.colorScheme.onSurfaceVariant,
											)
											Text(
												text = attachmentCount.toString(),
												style = MaterialTheme.typography.labelSmall,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
										}
									}
									Row(
										horizontalArrangement = Arrangement.spacedBy(2.dp),
										verticalAlignment = Alignment.CenterVertically,
									) {
										Icon(
											imageVector = Icons.Rounded.ThumbUp,
											contentDescription = null,
											modifier = Modifier.size(14.dp),
											tint = MaterialTheme.colorScheme.onSurfaceVariant,
										)
										Text(
											text = liked.toString(),
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
									Row(
										horizontalArrangement = Arrangement.spacedBy(2.dp),
										verticalAlignment = Alignment.CenterVertically,
									) {
										Icon(
											imageVector = Icons.Rounded.ChatBubbleOutline,
											contentDescription = null,
											modifier = Modifier.size(14.dp),
											tint = MaterialTheme.colorScheme.onSurfaceVariant,
										)
										Text(
											text = commented.toString(),
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
								}
							}
						}
					}
				}
			}
		}
	}

	activeTopic?.let { initialTopic ->
		val displayTopic = topicDetail ?: initialTopic
		val title = displayTopic.getString("topic_name")
			?: displayTopic.getString("title")
			?: stringResource(R.string.discussion)
		val contentObj = displayTopic.getJsonObject("content")
		val contentText = contentObj?.getString("text").orEmpty()
		val accessories = contentObj?.getJsonArray("accessory_list")?.jsonObjects().orEmpty()
		val providesScroll = LocalBottomSheetProvidesScroll.current

		DesignBottomSheet(
			onDismissRequest = { activeTopic = null },
			title = title,
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.then(if (providesScroll) Modifier else Modifier.verticalScroll(rememberScrollState()))
					.padding(horizontal = 20.dp, vertical = 8.dp),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				val authorInfo = displayTopic.getJsonObject("user_info")
				val author = authorInfo?.getString("name") ?: authorInfo?.getString("nickname").orEmpty()
				val time = (displayTopic.getLong("publish_time")?.takeIf { it > 0 })
					?.let { RainClassViewModel.formatTimestampMillie(it) }.orEmpty()
				if (author.isNotBlank() || time.isNotBlank()) {
					Text(
						text = listOf(author, time).filter { it.isNotBlank() }.joinToString(" · "),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
				if (contentText.isNotBlank()) {
					Text(
						text = contentText,
						style = MaterialTheme.typography.bodyMedium,
					)
				}
				if (accessories.isNotEmpty()) {
					Text(
						text = stringResource(R.string.rain_class_discussion_attachments, accessories.size),
						style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.SemiBold,
					)
					accessories.forEach { file ->
						val name = file.getString("file_name") ?: "attachment"
						val url = file.getString("file_url").orEmpty()
						val sizeText = RainClassViewModel.formatFileSize(file.getLong("file_size"))
						Preference(
							title = name,
							summary = sizeText.ifBlank { null },
							icon = {
								Icon(
									imageVector = Icons.Rounded.Description,
									contentDescription = null,
									tint = MaterialTheme.colorScheme.primary,
								)
							},
							onClick = if (url.startsWith("http")) {
								{
									syncCookiesToWeb(context)
									backStack.add(Browser(url))
								}
							} else null,
							trailing = if (url.startsWith("http")) {
								{
									Row(verticalAlignment = Alignment.CenterVertically) {
										IconButton(
											onClick = {
												syncCookiesToWeb(context)
												backStack.add(Browser(url))
											},
										) {
											Icon(
												imageVector = Icons.Rounded.Visibility,
												contentDescription = stringResource(R.string.ktp_preview),
											)
										}
										IconButton(onClick = { viewModel.downloadDirectFile(name, url) }) {
											Icon(
												imageVector = Icons.Rounded.Download,
												contentDescription = stringResource(R.string.download),
											)
										}
									}
								}
							} else null,
						)
					}
				}

				HorizontalDivider()
				Text(
					text = stringResource(R.string.rain_class_discussion_comments, topicComments.size),
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.SemiBold,
				)
				if (topicDetailLoading) {
					Box(
						modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
						contentAlignment = Alignment.Center,
					) {
						DesignCircularProgressIndicator(modifier = Modifier.size(24.dp))
					}
				} else if (topicComments.isEmpty()) {
					Text(
						text = stringResource(R.string.rain_class_discussion_no_comments),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				} else {
					topicComments.forEach { comment ->
						val cAuthor = comment.getJsonObject("user_info")?.let {
							it.getString("name") ?: it.getString("nickname")
						}.orEmpty()
						val cTime = (comment.getLong("create_time")?.takeIf { it > 0 })
							?.let { RainClassViewModel.formatTimestampMillie(it) }.orEmpty()
						val cText = comment.getJsonObject("content")?.getString("text").orEmpty()
						val cLiked = comment.getInteger("liked") ?: 0
						val replys = comment.getJsonArray("replys")?.jsonObjects().orEmpty()

						Column(
							modifier = Modifier
								.fillMaxWidth()
								.clip(RoundedCornerShape(10.dp))
								.padding(vertical = 6.dp),
							verticalArrangement = Arrangement.spacedBy(4.dp),
						) {
							Row(
								modifier = Modifier.fillMaxWidth(),
								horizontalArrangement = Arrangement.SpaceBetween,
							) {
								Text(
									text = cAuthor.ifBlank { stringResource(R.string.unknown) },
									style = MaterialTheme.typography.labelLarge,
									fontWeight = FontWeight.Medium,
								)
								Text(
									text = listOf(cTime, stringResource(R.string.rain_class_likes_count, cLiked))
										.filter { it.isNotBlank() }.joinToString(" · "),
									style = MaterialTheme.typography.labelSmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
								)
							}
							if (cText.isNotBlank()) {
								Text(
									text = cText,
									style = MaterialTheme.typography.bodyMedium,
								)
							}
							replys.forEach { reply ->
								val rAuthor = reply.getJsonObject("user_info")?.let {
									it.getString("name") ?: it.getString("nickname")
								}.orEmpty()
								val rText = reply.getJsonObject("content")?.getString("text").orEmpty()
								if (rText.isNotBlank()) {
									Text(
										text = "$rAuthor: $rText",
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
										modifier = Modifier.padding(start = 12.dp),
									)
								}
							}
						}
					}
				}

				DesignFilledTonalButton(
					onClick = {
						activeTopic = null
						syncCookiesToWeb(context)
						backStack.add(Browser("https://www.yuketang.cn/v2/web/studentLog/$classId?tab=discuss"))
					},
					modifier = Modifier.fillMaxWidth(),
				) {
					Text(stringResource(R.string.rain_class_open_in_browser))
				}
				Spacer(modifier = Modifier.height(12.dp))
			}
		}
	}
}

@Composable
private fun AnnouncementPage(
	classId: String,
	backStack: MutableList<NavKey>,
	searchQuery: String,
) {
	val viewModel: RainClassViewModel = viewModel()
	val context = LocalContext.current
	val items by viewModel.announcementList.collectAsStateWithLifecycle()
	val state by viewModel.announcementUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	LaunchedEffect(classId, searchQuery) {
		viewModel.getAnnouncements(classId, query = searchQuery)
	}

	val listState = rememberLazyListState()
	StatePage(
		state = if (state == UiState.Content && items.isEmpty()) UiState.Empty else state,
		onRetry = { viewModel.getAnnouncements(classId, query = searchQuery) },
	) {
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
					start = 16.dp,
					top = 8.dp,
					end = 16.dp,
					bottom = 24.dp + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(items) { item ->
					val title = item.getString("topic_name")
						?: item.getString("title").orEmpty()
					val contentText = item.getJsonObject("content")?.getString("text")
						?: item.getString("content").orEmpty()
					val author = item.getJsonObject("user_info")?.let {
						it.getString("name") ?: it.getString("nickname")
					}.orEmpty()
					val time = (item.getLong("publish_time")?.takeIf { it > 0 }
						?: item.getLong("create_time")?.takeIf { it > 0 })
						?.let { RainClassViewModel.formatTimestampMillie(it) }.orEmpty()
					val attachments = item.getJsonObject("content")?.getJsonArray("accessory_list")?.jsonObjects().orEmpty()

					DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(6.dp),
						) {
							Text(
								text = title.ifBlank { stringResource(R.string.announcement) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.SemiBold,
							)
							if (author.isNotBlank() || time.isNotBlank()) {
								Text(
									text = listOf(author, time).filter { it.isNotBlank() }.joinToString(" · "),
									style = MaterialTheme.typography.labelSmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
								)
							}
							if (contentText.isNotBlank()) {
								Text(
									text = contentText,
									style = MaterialTheme.typography.bodyMedium,
								)
							}
							attachments.forEach { file ->
								val name = file.getString("file_name") ?: "attachment"
								val url = file.getString("file_url").orEmpty()
								if (url.startsWith("http")) {
									Text(
										text = name,
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.primary,
										modifier = Modifier
											.clip(RoundedCornerShape(6.dp))
											.clickable {
												syncCookiesToWeb(context)
												backStack.add(Browser(url))
											}
											.padding(vertical = 2.dp),
									)
								}
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun GroupingPage(classId: String, backStack: MutableList<NavKey>) {
	val viewModel: RainClassViewModel = viewModel()
	val context = LocalContext.current
	val groupData by viewModel.groupData.collectAsStateWithLifecycle()
	val state by viewModel.groupUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	LaunchedEffect(classId) {
		if (state == UiState.Unstarted || state == UiState.Error) {
			viewModel.getGroups(classId)
		}
	}

	val groups = remember(groupData) { RainClassViewModel.extractGroupItems(groupData) }
	val listState = rememberLazyListState()
	StatePage(
		state = if (state == UiState.Content && groups.isEmpty()) UiState.Empty else state,
		emptyWarning = stringResource(R.string.rain_class_group_empty),
		onRetry = { viewModel.getGroups(classId) },
	) {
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
					start = 16.dp,
					top = 12.dp,
					end = 16.dp,
					bottom = 24.dp + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(groups) { group ->
					val name = group.getString("name") ?: group.getString("group_name").orEmpty()
					val members = group.getJsonArray("members")?.jsonObjects()
						?: group.getJsonArray("member_list")?.jsonObjects()
						?: emptyList()
					DesignElevatedCard(
						modifier = Modifier.fillMaxWidth(),
						onClick = {
							syncCookiesToWeb(context)
							backStack.add(Browser("https://www.yuketang.cn/v2/web/studentLog/$classId?tab=group"))
						},
					) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(6.dp),
						) {
							Text(
								text = name.ifBlank { stringResource(R.string.group) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.SemiBold,
							)
							if (members.isNotEmpty()) {
								val memberText = members.mapNotNull { it.getString("name") ?: it.getString("nickname") }
									.joinToString("、")
								if (memberText.isNotBlank()) {
									Text(
										text = memberText,
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
							}
						}
					}
				}
				item {
					DesignFilledTonalButton(
						onClick = {
							syncCookiesToWeb(context)
							backStack.add(Browser("https://www.yuketang.cn/v2/web/studentLog/$classId?tab=group"))
						},
						modifier = Modifier.fillMaxWidth(),
					) {
						Text(stringResource(R.string.rain_class_open_in_browser))
					}
				}
			}
		}
	}
}

@Composable
private fun WrongQuestionPage(classId: String, backStack: MutableList<NavKey>) {
	val viewModel: RainClassViewModel = viewModel()
	val context = LocalContext.current
	val mistakeStat by viewModel.mistakeStat.collectAsStateWithLifecycle()
	val mistakeList by viewModel.mistakeList.collectAsStateWithLifecycle()
	val state by viewModel.mistakeUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	LaunchedEffect(classId) {
		if (state == UiState.Unstarted || state == UiState.Error) {
			viewModel.getMistakes(classId)
		}
	}

	val totalCount = mistakeStat?.getInteger("total_count")
		?: mistakeStat?.getInteger("count")
		?: mistakeList.size

	val listState = rememberLazyListState()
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
				start = 16.dp,
				top = 12.dp,
				end = 16.dp,
				bottom = 24.dp + bottomOverlay,
			),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			item {
				DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
					Column(
						modifier = Modifier.fillMaxWidth().padding(16.dp),
						verticalArrangement = Arrangement.spacedBy(8.dp),
					) {
						Text(
							text = "${stringResource(R.string.rain_class_mistake_count)}: $totalCount",
							style = MaterialTheme.typography.titleSmall,
							fontWeight = FontWeight.SemiBold,
						)
						Text(
							text = stringResource(R.string.rain_class_wrong_questions_hint),
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
						)
						DesignFilledTonalButton(
							onClick = {
								syncCookiesToWeb(context)
								backStack.add(Browser("https://www.yuketang.cn/v2/web/mistakeset/$classId"))
							},
						) {
							Text(stringResource(R.string.rain_class_open_in_browser))
						}
					}
				}
			}
			if (state == UiState.Loading) {
				item {
					Box(
						modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
						contentAlignment = Alignment.Center,
					) {
						DesignCircularProgressIndicator(modifier = Modifier.size(28.dp))
					}
				}
			} else {
				items(mistakeList) { item ->
					val title = item.getString("leaf_name")
						?: item.getString("title")
						?: item.getJsonObject("content")?.getString("TypeText").orEmpty()
					val chapter = item.getString("chapter_name").orEmpty()
					DesignElevatedCard(
						modifier = Modifier.fillMaxWidth(),
						onClick = {
							val leafId = item.getLong("leaf_id")
							val leafType = item.getInteger("leaf_type") ?: 6
							if (leafId != null) {
								backStack.add(RainClassHomework(classId, leafId, title, leafType))
							} else {
								syncCookiesToWeb(context)
								backStack.add(Browser("https://www.yuketang.cn/v2/web/mistakeset/$classId"))
							}
						},
					) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(4.dp),
						) {
							Text(
								text = title.ifBlank { stringResource(R.string.wrong_questions) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Medium,
							)
							if (chapter.isNotBlank()) {
								Text(
									text = chapter,
									style = MaterialTheme.typography.bodySmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun ScoreReportPage(classId: String, backStack: MutableList<NavKey>) {
	val viewModel: RainClassViewModel = viewModel()
	val scoreStat by viewModel.scoreStat.collectAsStateWithLifecycle()
	val scoreDetail by viewModel.scoreDetail.collectAsStateWithLifecycle()
	val state by viewModel.scoreUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	LaunchedEffect(classId) {
		if (state == UiState.Unstarted || state == UiState.Error) {
			viewModel.getScoreReport(classId)
		}
	}

	val listState = rememberLazyListState()
	StatePage(
		state = state,
		onRetry = { viewModel.getScoreReport(classId) },
	) {
		val evaluations = scoreDetail?.getJsonArray("evaluation_list")?.jsonObjects().orEmpty()
		val leaves = scoreDetail?.getJsonArray("leaf_level_infos")?.jsonObjects().orEmpty()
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
					start = 16.dp,
					top = 12.dp,
					end = 16.dp,
					bottom = 24.dp + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				item {
					DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(8.dp),
						) {
							Text(
								text = "${stringResource(R.string.rain_class_score_final)}: ${scoreDetail?.getString("user_final_score") ?: "-"}",
								style = MaterialTheme.typography.titleMedium,
								fontWeight = FontWeight.Bold,
								color = MaterialTheme.colorScheme.primary,
							)
							scoreStat?.let { stat ->
								Row(
									modifier = Modifier.fillMaxWidth(),
									horizontalArrangement = Arrangement.SpaceBetween,
								) {
									Text(
										text = "${stringResource(R.string.rain_class_score_max)}: ${stat.getString("max_score") ?: "-"}",
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
									Text(
										text = "${stringResource(R.string.rain_class_score_avg)}: ${stat.getString("average_score") ?: "-"}",
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
									Text(
										text = "${stringResource(R.string.rain_class_score_min)}: ${stat.getString("min_score") ?: "-"}",
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
							}
						}
					}
				}
				if (evaluations.isNotEmpty()) {
					item {
						val rows = remember(evaluations) {
							mutableStateListOf<RowData>().apply {
								evaluations.forEach { ev ->
									val name = ev.getString("name").orEmpty()
									val ratio = ev.getString("proportion")?.toDoubleOrNull()?.let { "${(it * 100).toInt()}%" } ?: "-"
									add(RowData(name, ratio))
								}
							}
						}
						SectionCard(SectionData(title = "比例", rows = rows))
//						StaggerScreen(
//							sections = remember(rows) {
//								mutableStateListOf(SectionData(title = "比例", rows = rows))
//							},
//							isNestedEnabled = false,
//						)
					}
				}
				if (leaves.isNotEmpty()) {
					item {
						PreferenceCategory(title = stringResource(R.string.rain_class_score_items)) {
							leaves.forEach { leaf ->
								item {
									val title = leaf.getString("leaf_level_title").orEmpty()
									val chapter = leaf.getString("leaf_chapter_title").orEmpty()
									val leafType = leaf.getInteger("leaf_type")
									val leafId = leaf.getLong("id")
									val userScore = leaf.getString("user_score")
									val totalScore = leaf.getString("leaf_score")
									val scoreSummary = when {
										userScore != null && totalScore != null -> "$userScore / $totalScore"
										leaf.getString("schedule_detail") != null -> leaf.getString("schedule_detail").orEmpty()
										else -> leaf.getString("schedule")?.toDoubleOrNull()?.let { "${(it * 100).toInt()}%" }.orEmpty()
									}
									val isOpenable = leafId != null && (leafType == 5 || leafType == 6)
									Preference(
										title = title.ifBlank { stringResource(R.string.unknown) },
										summary = listOf(chapter, scoreSummary).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null },
										icon = {
											Icon(
												painterResource(RainClassViewModel.getLeafTypeIcon(leafType)),
												contentDescription = null,
												tint = MaterialTheme.colorScheme.primary,
											)
										},
										onClick = if (isOpenable) {
											{
												backStack.add(RainClassHomework(classId, leafId, title, leafType))
											}
										} else null,
									)
								}
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun LearningMaterialsPage(classId: String, backStack: MutableList<NavKey>) {
	val viewModel: RainClassViewModel = viewModel()
	val context = LocalContext.current
	val files by viewModel.materialFiles.collectAsStateWithLifecycle()
	val software by viewModel.materialSoftware.collectAsStateWithLifecycle()
	val state by viewModel.materialUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	LaunchedEffect(classId) {
		if (state == UiState.Unstarted || state == UiState.Error) {
			viewModel.getLearningMaterials(classId)
		}
	}

	StatePage(
		state = state,
		onRetry = { viewModel.getLearningMaterials(classId) },
	) {
		PreferenceScreen(
			modifier = Modifier.fillMaxSize(),
			bottomPadding = 24.dp + bottomOverlay,
		) {
			if (files.isNotEmpty()) {
				PreferenceCategory(title = stringResource(R.string.rain_class_materials_files)) {
					files.forEach { file ->
						item {
							val name = file.getString("name") ?: file.getString("file_name").orEmpty()
							val url = file.getString("url") ?: file.getString("file_url").orEmpty()
							val size = RainClassViewModel.formatFileSize(file.getLong("size") ?: file.getLong("file_size"))
							Preference(
								title = name.ifBlank { stringResource(R.string.unknown) },
								summary = size.ifBlank { null },
								icon = {
									Icon(
										imageVector = Icons.Rounded.Description,
										contentDescription = null,
										tint = MaterialTheme.colorScheme.primary,
									)
								},
								onClick = if (url.startsWith("http")) {
									{
										syncCookiesToWeb(context)
										backStack.add(Browser(url))
									}
								} else null,
								trailing = if (url.startsWith("http")) {
									{
										IconButton(onClick = { viewModel.downloadDirectFile(name.ifBlank { "material" }, url) }) {
											Icon(
												imageVector = Icons.Rounded.Download,
												contentDescription = stringResource(R.string.download),
											)
										}
									}
								} else null,
							)
						}
					}
				}
			}
			if (software.isNotEmpty()) {
				PreferenceCategory(title = stringResource(R.string.rain_class_materials_software)) {
					software.forEach { item ->
						item {
							val name = item.getString("name") ?: item.getString("title").orEmpty()
							val url = item.getString("url") ?: item.getString("download_url").orEmpty()
							val desc = item.getString("description").orEmpty()
							Preference(
								title = name.ifBlank { stringResource(R.string.unknown) },
								summary = desc.ifBlank { null },
								icon = {
									Icon(
										imageVector = Icons.Rounded.Description,
										contentDescription = null,
										tint = MaterialTheme.colorScheme.primary,
									)
								},
								onClick = if (url.startsWith("http")) {
									{
										syncCookiesToWeb(context)
										backStack.add(Browser(url))
									}
								} else null,
								trailing = if (url.startsWith("http")) {
									{
										IconButton(onClick = { viewModel.downloadDirectFile(name.ifBlank { "software" }, url) }) {
											Icon(
												imageVector = Icons.Rounded.Download,
												contentDescription = stringResource(R.string.download),
											)
										}
									}
								} else null,
							)
						}
					}
				}
			}
		}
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