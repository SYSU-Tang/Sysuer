package com.miyuyan.sysuer.ketangpai

import android.os.Environment
import android.text.Html
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.miyuyan.preference.LocalPreferenceStyleRenderer
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.AttachmentManager
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.DownloadManager
import com.miyuyan.sysuer.api.MarkdownBlock
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.htmlToMarkdown
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.splitMarkdownImageBlocks
import com.miyuyan.sysuer.browser.MarkdownImagePreview
import com.miyuyan.sysuer.browser.cacheImageForAction
import com.miyuyan.sysuer.browser.decodeDataImage
import com.miyuyan.sysuer.browser.fetchImageBytes
import com.miyuyan.sysuer.browser.resolveImageMimeAndExt
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.extractAttendanceSummary
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.extractGradeStatistics
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.extractList
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.formatGradeItemScore
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.formatTimestamp
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getCourseSubtitle
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getTimestampField
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.isCoursewareFolder
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.isHomeworkOverdue
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.normalizeUrl
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.resolveHomeworkStatusCode
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.KetangpaiDetail
import com.miyuyan.sysuer.nav.KetangpaiHomework
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignBreadcrumb
import com.miyuyan.sysuer.theme.design.DesignButton
import com.miyuyan.sysuer.theme.design.DesignCheckbox
import com.miyuyan.sysuer.theme.design.DesignChipGroup
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignFilterChip
import com.miyuyan.sysuer.theme.design.DesignFloatingToolbarHost
import com.miyuyan.sysuer.theme.design.DesignLinearProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.ImageViewerDialog
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionCard
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.StatePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject

private val KTP_LIST_BOTTOM_EXTRA = 32.dp

/**
 * 课堂派课程详情（结构对标 [com.miyuyan.sysuer.rainClass.RainClassDetailRoute]）：
 * 课程信息 / 资料课件 / 作业 / 测试 / 公告 / 话题 / 考勤 / 成绩。
 */
@Composable
fun KetangpaiDetailRoute(
	backStack: MutableList<NavKey>,
	navKey: KetangpaiDetail = backStack.lastOrNull() as KetangpaiDetail,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val activity = LocalActivity.current
	val context = LocalContext.current
	val courseList by viewModel.courseList.collectAsStateWithLifecycle()

	val courseItem = remember(navKey.courseId, courseList) {
		courseList.find { (it.getString("id") ?: it.getString("courseid")) == navKey.courseId }
	}
	val courseName = courseItem?.getString("coursename")
		?: stringResource(R.string.rain_class_course_detail)

	var noticeQuery by remember { mutableStateOf("") }
	var topicQuery by remember { mutableStateOf("") }
	var homeworkFilter by remember { mutableIntStateOf(0) }
	var showCheckinDialog by remember { mutableStateOf(false) }
	var currentPage by remember { mutableIntStateOf(0) }
	val coursewareBreadcrumbs by viewModel.coursewareBreadcrumbs.collectAsStateWithLifecycle()
	val rootFolderLabel = stringResource(R.string.ktp_root_folder)

	BackHandler(enabled = currentPage == 1 && coursewareBreadcrumbs.isNotEmpty()) {
		viewModel.navigateCoursewareBreadcrumb(navKey.courseId, coursewareBreadcrumbs.size - 1)
	}

	LaunchedEffect(navKey.courseId) {
		viewModel.loadCourseDetailAll(navKey.courseId)
	}

	LaunchedEffect(viewModel) {
		viewModel.toastEvent.collect { msg ->
			ContextUtil.getInstance(context).toast(msg)
		}
	}

	val tabs = listOf(
		MenuItem(title = stringResource(R.string.rain_class_tab_course_info)),
		MenuItem(title = stringResource(R.string.rain_class_tab_study_content)),
		MenuItem(title = stringResource(R.string.ktp_tab_homework)),
		MenuItem(title = stringResource(R.string.ktp_tab_test)),
		MenuItem(title = stringResource(R.string.announcement)),
		MenuItem(title = stringResource(R.string.discussion)),
		MenuItem(title = stringResource(R.string.ktp_tab_attendance)),
		MenuItem(title = stringResource(R.string.score)),
		MenuItem(title = stringResource(R.string.ktp_tab_analytics)),
	)

	ActivityPager(
		title = courseName,
		tabs = tabs,
		isTopBarContentFixed = true,
		sharedKey = "KetangpaiDetail_${navKey.courseId}",
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		onPageChange = { currentPage = it },
		onNavigationClick = { backStack.navigateBack(activity) },
		actions = {
			IconButton(
				onClick = {
					backStack.add(Browser("https://www.ketangpai.com/#/main/classDetail?courseid=${navKey.courseId}"))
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
				1 -> {
					val breadcrumbItems = remember(rootFolderLabel, coursewareBreadcrumbs) {
						listOf(rootFolderLabel) + coursewareBreadcrumbs.map { it.title }
					}
					DesignBreadcrumb(
						items = breadcrumbItems,
						onItemClick = { index ->
							viewModel.navigateCoursewareBreadcrumb(navKey.courseId, index)
						},
						contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
					)
				}
				2 -> Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
					DesignChipGroup(horizontalSpacing = 8.dp, verticalSpacing = 4.dp) {
						val filters = listOf(
							stringResource(R.string.all),
							stringResource(R.string.ktp_status_unsubmitted),
							stringResource(R.string.ktp_status_submitted),
							stringResource(R.string.ktp_status_graded),
							stringResource(R.string.ktp_status_returned),
						)
						filters.forEachIndexed { idx, label ->
							DesignFilterChip(
								selected = homeworkFilter == idx,
								onClick = { homeworkFilter = idx },
								label = { Text(label) },
							)
						}
					}
				}
				4 -> DesignSearchBar(
					query = noticeQuery,
					onQueryChange = { noticeQuery = it },
					placeholder = stringResource(R.string.rain_class_search_announcements),
					modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
				)
				5 -> DesignSearchBar(
					query = topicQuery,
					onQueryChange = { topicQuery = it },
					placeholder = stringResource(R.string.rain_class_search_discussions),
					modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
				)
			}
		},
		pageContent = { page ->
			when (page) {
				0 -> KetangpaiCourseInfoTab(courseItem = courseItem, courseId = navKey.courseId)
				1 -> KetangpaiCoursewareTab(courseId = navKey.courseId, backStack = backStack)
				2 -> KetangpaiHomeworkTab(
					courseId = navKey.courseId,
					filterIndex = homeworkFilter,
					backStack = backStack,
				)
				3 -> KetangpaiTestpaperTab(courseId = navKey.courseId, backStack = backStack)
				4 -> KetangpaiNoticeTab(courseId = navKey.courseId, query = noticeQuery)
				5 -> KetangpaiTopicTab(courseId = navKey.courseId, query = topicQuery)
				6 -> KetangpaiAttendanceTab(
					courseId = navKey.courseId,
					onOpenCheckin = { showCheckinDialog = true },
				)
				7 -> KetangpaiGradeTab(courseId = navKey.courseId)
				else -> KetangpaiAnalyticsTab(courseId = navKey.courseId)
			}
		},
	)

	if (showCheckinDialog) {
		var code by remember { mutableStateOf("") }
		DesignAlertDialog(
			title = stringResource(R.string.ktp_checkin),
			onDismissRequest = { showCheckinDialog = false },
			confirmText = stringResource(R.string.confirm),
			onConfirm = {
				if (code.isNotBlank()) {
					viewModel.checkin(navKey.courseId, code)
					showCheckinDialog = false
				}
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = { showCheckinDialog = false },
		) {
			DesignOutlinedTextField(
				value = code,
				onValueChange = { code = it },
				labelText = stringResource(R.string.ktp_checkin_code),
				singleLine = true,
				modifier = Modifier.fillMaxWidth(),
			)
		}
	}
}

internal fun downloadAttachment(context: android.content.Context, fileName: String, url: String) {
	val safeName = fileName.replace(Regex("""[\\/:*?"<>|\n\r\t]"""), "_")
	val path = "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)}/$safeName"
	DownloadManager.downloadFile(context, url, path, true, null)
}

@Composable
private fun KetangpaiCourseInfoTab(courseItem: JsonObject?, courseId: String) {
	val viewModel: KetangpaiViewModel = viewModel()
	val memberInfo by viewModel.courseUserInfo.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current
	val noneString = stringResource(R.string.none)
	val courseNameLabel = stringResource(R.string.course_name_label)
	val classLabel = stringResource(R.string.teaching_class_number)
	val semesterLabel = stringResource(R.string.semester)
	val teacherLabel = stringResource(R.string.teacher)
	val codeLabel = stringResource(R.string.ktp_course_code)
	val nameLabel = stringResource(R.string.name)
	val studentIdLabel = stringResource(R.string.student_id)

	val basicRows = remember(
		courseItem, courseId, noneString, courseNameLabel, classLabel, semesterLabel, teacherLabel, codeLabel,
	) {
		mutableStateListOf(
			RowData("ID", courseId),
			RowData(courseNameLabel, courseItem?.getString("coursename") ?: noneString),
			RowData(classLabel, courseItem?.getString("classname") ?: noneString),
			RowData(semesterLabel, courseItem?.let { getCourseSubtitle(it) }?.ifBlank { noneString } ?: noneString),
			RowData(teacherLabel, courseItem?.getString("username") ?: noneString),
			RowData(codeLabel, courseItem?.getString("code")?.ifBlank { noneString } ?: noneString),
		)
	}
	val memberRows = remember(memberInfo, noneString, nameLabel, studentIdLabel) {
		mutableStateListOf<RowData>().apply {
			memberInfo?.let { info ->
				add(RowData(nameLabel, info.getString("username") ?: noneString))
				add(RowData(studentIdLabel, info.getString("stno") ?: noneString))
			}
		}
	}

	val listState = rememberLazyListState()
	DesignFastScrollBarBox(
		state = listState,
		trackPadding = PaddingValues(bottom = bottomOverlay),
		modifier = Modifier.fillMaxSize(),
	) { mod ->
		LazyColumn(
			state = listState,
			modifier = Modifier.fillMaxSize().then(mod),
			contentPadding = PaddingValues(
				start = 16.dp,
				top = 16.dp,
				end = 16.dp,
				bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
			),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			item {
				SectionCard(
					section = SectionData(
						title = stringResource(R.string.rain_class_section_teacher_enrollment),
						rows = basicRows,
					),
					isExpandable = false,
					defaultExpanded = true,
				)
			}
			if (memberRows.isNotEmpty()) {
				item {
					SectionCard(
						section = SectionData(
							title = stringResource(R.string.account_info),
							rows = memberRows,
						),
						isExpandable = false,
						defaultExpanded = true,
					)
				}
			}
		}
	}
}

@Composable
private fun KetangpaiCoursewareTab(courseId: String, backStack: MutableList<NavKey>) {
	val viewModel: KetangpaiViewModel = viewModel()
	val context = LocalContext.current
	val items by viewModel.coursewareList.collectAsStateWithLifecycle()
	val state by viewModel.coursewareUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current
	val prefHPadding = LocalPreferenceStyleRenderer.current.screenHorizontalPadding()
	val folderLabel = stringResource(R.string.ktp_folder)
	val batchStartedFmt = stringResource(R.string.batch_download_started)

	var selectionMode by remember { mutableStateOf(false) }
	var selectedIds by remember(items) { mutableStateOf(setOf<String>()) }
	var pendingBatchFiles by remember { mutableStateOf<List<Pair<String, String>>?>(null) }

	val downloadableFiles = remember(items) {
		items.mapNotNull { item ->
			if (isCoursewareFolder(item)) return@mapNotNull null
			val id = item.getString("id").orEmpty()
			val title = item.getString("title") ?: item.getString("name").orEmpty()
			val primary = item.getJsonArray("attachment")?.jsonObjects()?.firstOrNull()
			val downloadUrl = normalizeUrl(
				primary?.getString("url")
					?: item.getString("url")
					?: item.getString("downloadUrl"),
			).orEmpty()
			if (!downloadUrl.startsWith("http") || id.isBlank()) return@mapNotNull null
			val fileName = primary?.getString("name") ?: title.ifBlank { "courseware" }
			Triple(id, fileName, downloadUrl)
		}
	}

	val batchDownloadLabel = stringResource(R.string.batch_download)
	val selectAllLabel = stringResource(R.string.batch_select_all)
	val cancelLabel = stringResource(R.string.cancel)
	val downloadLabel = stringResource(R.string.download)

	val toolbarActions = remember(
		downloadableFiles, selectionMode, selectedIds,
		batchDownloadLabel, selectAllLabel, cancelLabel, downloadLabel,
	) {
		when {
			downloadableFiles.isEmpty() -> emptyList()
			!selectionMode -> listOf(
				MenuItem(
					title = "$batchDownloadLabel (${downloadableFiles.size})",
					iconVector = Icons.Rounded.Download,
					onClick = {
						selectionMode = true
						selectedIds = downloadableFiles.map { it.first }.toSet()
					},
				),
			)
			else -> listOf(
				MenuItem(
					title = selectAllLabel,
					iconVector = Icons.Rounded.SelectAll,
					onClick = {
						selectedIds = if (selectedIds.size == downloadableFiles.size) {
							emptySet()
						} else {
							downloadableFiles.map { it.first }.toSet()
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
						val targets = downloadableFiles
							.filter { it.first in selectedIds }
							.map { it.second to it.third }
						if (targets.isNotEmpty()) {
							pendingBatchFiles = targets
						} else {
							ContextUtil.getInstance(context).toast(R.string.batch_download_empty)
						}
					},
				),
			)
		}
	}
	val listBottomPadding = (if (toolbarActions.isNotEmpty()) 96.dp else KTP_LIST_BOTTOM_EXTRA) + bottomOverlay

	DesignFloatingToolbarHost(
		actions = toolbarActions,
		modifier = Modifier
			.navigationBarsPadding()
			.padding(horizontal = 16.dp, vertical = 16.dp),
	) {
		StatePage(state = state, onRetry = { viewModel.getCoursewareList(courseId) }) {
			val listState = rememberLazyListState()
			DesignFastScrollBarBox(
				state = listState,
				trackPadding = PaddingValues(bottom = listBottomPadding),
				modifier = Modifier.fillMaxSize(),
			) { scrollBarModifier ->
				LazyColumn(
					state = listState,
					modifier = Modifier
						.fillMaxSize()
						.then(scrollBarModifier),
					contentPadding = PaddingValues(
						top = 8.dp,
						bottom = listBottomPadding,
					),
				) {
					item {
					PreferenceCategory(modifier = Modifier.padding(horizontal = prefHPadding)) {
						items(items) { item ->
							val itemId = item.getString("id").orEmpty()
							val title = item.getString("title") ?: item.getString("name").orEmpty()
							val isFolder = isCoursewareFolder(item)
							val time = formatTimestamp(getTimestampField(item, "createtime", "create_time", "updatetime"))

							if (isFolder) {
								val summary = listOf(folderLabel, time).filter { it.isNotBlank() }.joinToString(" · ")
								Preference(
									title = title.ifBlank { folderLabel },
									summary = summary.ifBlank { null },
									icon = {
										Icon(
											imageVector = Icons.Rounded.Folder,
											contentDescription = folderLabel,
											tint = MaterialTheme.colorScheme.primary,
										)
									},
									onClick = if (itemId.isNotBlank()) {
										{ viewModel.openCoursewareFolder(courseId, itemId, title.ifBlank { folderLabel }) }
									} else null,
									trailing = {
										Icon(
											imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
											contentDescription = null,
											tint = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									},
								)
							} else {
								val attachments = item.getJsonArray("attachment")?.jsonObjects().orEmpty()
								val primary = attachments.firstOrNull()
								val downloadUrl = normalizeUrl(
									primary?.getString("url")
										?: item.getString("url")
										?: item.getString("downloadUrl"),
								).orEmpty()
								val previewUrl = normalizeUrl(primary?.getString("playurl")).orEmpty()
								val sizeText = primary?.getString("size").orEmpty()
								val extText = primary?.getString("ext_type").orEmpty().uppercase()
								val fileName = primary?.getString("name") ?: title.ifBlank { "courseware" }
								val meta = listOf(extText, sizeText, time).filter { it.isNotBlank() }.joinToString(" · ")
								val canPreview = previewUrl.startsWith("http")
								val canDownload = downloadUrl.startsWith("http")
								val isMedia = extText in setOf("MP4", "MOV", "AVI", "MKV", "WEBM", "MP3", "WAV", "M4A")
								val isSelected = itemId in selectedIds

								Preference(
									title = title.ifBlank { stringResource(R.string.unknown) },
									summary = meta.ifBlank { null },
									icon = {
										if (selectionMode && canDownload && itemId.isNotBlank()) {
											DesignCheckbox(
												checked = isSelected,
												onCheckedChange = { checked ->
													selectedIds = if (checked) selectedIds + itemId else selectedIds - itemId
												},
											)
										} else {
											Icon(
												imageVector = if (isMedia) Icons.Rounded.PlayCircleOutline
												else Icons.Rounded.Description,
												contentDescription = null,
												tint = MaterialTheme.colorScheme.primary,
											)
										}
									},
									onClick = when {
										selectionMode && canDownload && itemId.isNotBlank() -> {
											{
												selectedIds = if (isSelected) selectedIds - itemId else selectedIds + itemId
											}
										}
										canPreview || canDownload -> {
											{ backStack.add(Browser(if (canPreview) previewUrl else downloadUrl)) }
										}
										else -> null
									},
									trailing = if (!selectionMode && (canPreview || canDownload)) {
										{
											Row(verticalAlignment = Alignment.CenterVertically) {
												if (canPreview) {
													IconButton(onClick = { backStack.add(Browser(previewUrl)) }) {
														Icon(
															imageVector = Icons.Rounded.Visibility,
															contentDescription = stringResource(R.string.ktp_preview),
														)
													}
												}
												if (canDownload) {
													IconButton(onClick = { downloadAttachment(context, fileName, downloadUrl) }) {
														Icon(
															imageVector = Icons.Rounded.Download,
															contentDescription = stringResource(R.string.download),
														)
													}
												}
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
	}

	pendingBatchFiles?.let { targets ->
		DesignAlertDialog(
			title = stringResource(R.string.batch_download),
			onDismissRequest = { pendingBatchFiles = null },
			confirmText = stringResource(R.string.confirm),
			onConfirm = {
				pendingBatchFiles = null
				selectionMode = false
				selectedIds = emptySet()
				ContextUtil.getInstance(context).toast(batchStartedFmt.format(targets.size))
				targets.forEach { [name, url] ->
					downloadAttachment(context, name, url)
				}
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = { pendingBatchFiles = null },
		) {
			Text(stringResource(R.string.batch_download_confirm, targets.size))
		}
	}
}

@Composable
private fun KetangpaiHomeworkTab(
	courseId: String,
	filterIndex: Int,
	backStack: MutableList<NavKey>,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val items by viewModel.homeworkList.collectAsStateWithLifecycle()
	val state by viewModel.homeworkUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	val filteredItems = remember(items, filterIndex) {
		when (filterIndex) {
			1 -> items.filter { resolveHomeworkStatusCode(it).let { s -> s == "0" || s.isEmpty() } }
			2 -> items.filter { resolveHomeworkStatusCode(it).let { s -> s == "1" || s == "4" } }
			3 -> items.filter { resolveHomeworkStatusCode(it) == "2" }
			4 -> items.filter { resolveHomeworkStatusCode(it) == "3" }
			else -> items
		}
	}

	StatePage(state = state, onRetry = { viewModel.getHomeworkList(courseId) }) {
		val listState = rememberLazyListState()
		val prefHPadding = LocalPreferenceStyleRenderer.current.screenHorizontalPadding()
		val listBottomPadding = KTP_LIST_BOTTOM_EXTRA + bottomOverlay
		val ddlLabel = stringResource(R.string.ddl)
		val groupLabel = stringResource(R.string.ktp_homework_type_group)
		val personalLabel = stringResource(R.string.ktp_homework_type_personal)
		DesignFastScrollBarBox(
			state = listState,
			trackPadding = PaddingValues(bottom = listBottomPadding),
			modifier = Modifier.fillMaxSize(),
		) { mod ->
			LazyColumn(
				state = listState,
				modifier = Modifier.fillMaxSize().then(mod),
				contentPadding = PaddingValues(
					top = 8.dp,
					bottom = listBottomPadding,
				),
			) {
				item {
					PreferenceCategory(modifier = Modifier.padding(horizontal = prefHPadding)) {
						items(filteredItems) { item ->
							val id = item.getString("id") ?: item.getString("homeworkid").orEmpty()
							val title = item.getString("title").orEmpty()
							val deadlineTs = getTimestampField(item, "endtime", "deadline")
							val deadline = formatTimestamp(deadlineTs)
							val overdue = isHomeworkOverdue(deadlineTs)
							val grade = item.getString("grade")?.takeIf { it.isNotBlank() }
							val fullScore = item.getString("fullscore")?.takeIf { it.isNotBlank() }
							val mstatus = resolveHomeworkStatusCode(item)
							val isGroup = (item.getString("type") ?: item.getInteger("type")?.toString()) == "1"
							val descPlain = remember(item) {
								val raw = item.getString("title_desc")
									?: item.getString("description")
									?: item.getString("content").orEmpty()
								if (raw.isBlank()) ""
								else Html.fromHtml(raw, Html.FROM_HTML_MODE_COMPACT).toString().trim()
							}
							val attachCount = item.getJsonArray("attachment")?.size ?: 0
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
							val statusText = statusPair.first
							val statusColor = statusPair.second
							val metaParts = buildList {
								if (deadline.isNotBlank()) add("$ddlLabel: $deadline")
								add(if (isGroup) groupLabel else personalLabel)
								if (attachCount > 0) add(attachCount.toString())
							}
							val summaryText = buildList {
								if (descPlain.isNotBlank()) add(descPlain.replace('\n', ' ').take(80))
								if (metaParts.isNotEmpty()) {
									val meta = buildString {
										if (deadline.isNotBlank()) append("$ddlLabel: $deadline · ")
										append(if (isGroup) groupLabel else personalLabel)
									}
									add(meta)
								}
							}.joinToString("\n").ifBlank { null }

							Preference(
								title = title.ifBlank { stringResource(R.string.unknown) },
								summary = summaryText,
								onClick = if (id.isNotBlank()) {
									{
										backStack.add(
											KetangpaiHomework(
												courseId = courseId,
												homeworkId = id,
												title = title,
												mstatus = mstatus,
												grade = grade.orEmpty(),
												fullscore = fullScore.orEmpty(),
												deadline = deadlineTs ?: 0L,
												type = if (isGroup) "1" else "0",
											),
										)
									}
								} else null,
								trailing = {
									Row(
										verticalAlignment = Alignment.CenterVertically,
										horizontalArrangement = Arrangement.spacedBy(4.dp),
									) {
										if (attachCount > 0) {
											Icon(
												imageVector = Icons.Rounded.AttachFile,
												contentDescription = null,
												modifier = Modifier.size(14.dp),
												tint = MaterialTheme.colorScheme.onSurfaceVariant,
											)
											Text(
												text = attachCount.toString(),
												style = MaterialTheme.typography.labelSmall,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
										}
										Text(
											text = statusText,
											style = MaterialTheme.typography.labelMedium,
											fontWeight = FontWeight.SemiBold,
											color = statusColor,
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
	}
}

@Composable
private fun KetangpaiTestpaperTab(courseId: String, backStack: MutableList<NavKey>) {
	val viewModel: KetangpaiViewModel = viewModel()
	val items by viewModel.testpaperList.collectAsStateWithLifecycle()
	val state by viewModel.testpaperUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	StatePage(state = state, onRetry = { viewModel.getTestpaperList(courseId) }) {
		val listState = rememberLazyListState()
		DesignFastScrollBarBox(
			state = listState,
			trackPadding = PaddingValues(bottom = bottomOverlay),
			modifier = Modifier.fillMaxSize(),
		) { mod ->
			LazyColumn(
				state = listState,
				modifier = Modifier.fillMaxSize().then(mod),
				contentPadding = PaddingValues(
					start = 16.dp,
					top = 16.dp,
					end = 16.dp,
					bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(items) { item ->
					val title = item.getString("title") ?: item.getString("name").orEmpty()
					val start = formatTimestamp(getTimestampField(item, "begintime", "starttime"))
					val end = formatTimestamp(getTimestampField(item, "endtime"))
					DesignElevatedCard(
						onClick = {
							backStack.add(Browser("https://www.ketangpai.com/#/main/classDetail?courseid=$courseId"))
						},
						modifier = Modifier.fillMaxWidth(),
					) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(4.dp),
						) {
							Text(
								text = title.ifBlank { stringResource(R.string.unknown) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Medium,
							)
							val range = listOf(start, end).filter { it.isNotBlank() }.joinToString(" ~ ")
							if (range.isNotBlank()) {
								Text(
									text = range,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KetangpaiNoticeTab(courseId: String, query: String) {
	val viewModel: KetangpaiViewModel = viewModel()
	val items by viewModel.noticeList.collectAsStateWithLifecycle()
	val state by viewModel.noticeUiState.collectAsStateWithLifecycle()
	val detail by viewModel.noticeDetail.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current
	var selected by remember { mutableStateOf<JsonObject?>(null) }

	val filtered = remember(items, query) {
		if (query.isBlank()) items
		else items.filter {
			it.getString("title").orEmpty().contains(query, ignoreCase = true) ||
				it.getString("content").orEmpty().contains(query, ignoreCase = true)
		}
	}

	StatePage(state = state, onRetry = { viewModel.getNoticeList(courseId) }) {
		val listState = rememberLazyListState()
		DesignFastScrollBarBox(
			state = listState,
			trackPadding = PaddingValues(bottom = bottomOverlay),
			modifier = Modifier.fillMaxSize(),
		) { mod ->
			LazyColumn(
				state = listState,
				modifier = Modifier.fillMaxSize().then(mod),
				contentPadding = PaddingValues(
					start = 16.dp,
					top = 16.dp,
					end = 16.dp,
					bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(filtered) { item ->
					val id = item.getString("id").orEmpty()
					val title = item.getString("title").orEmpty()
					val time = formatTimestamp(getTimestampField(item, "createtime", "create_time"))
					DesignElevatedCard(
						onClick = {
							selected = item
							if (id.isNotBlank()) viewModel.getNoticeDetail(courseId, id)
						},
						modifier = Modifier.fillMaxWidth(),
					) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(4.dp),
						) {
							Text(
								text = title.ifBlank { stringResource(R.string.unknown) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Medium,
							)
							if (time.isNotBlank()) {
								Text(
									text = time,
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

	selected?.let { item ->
		val content = detail?.getString("content") ?: item.getString("content").orEmpty()
		DesignBottomSheet(
			onDismissRequest = { selected = null },
			title = item.getString("title") ?: stringResource(R.string.announcement),
		) {
			KetangpaiRichHtmlContent(
				html = content,
				modifier = Modifier
					.fillMaxWidth()
					.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
			)
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KetangpaiTopicTab(courseId: String, query: String) {
	val viewModel: KetangpaiViewModel = viewModel()
	val items by viewModel.topicList.collectAsStateWithLifecycle()
	val state by viewModel.topicUiState.collectAsStateWithLifecycle()
	val detail by viewModel.topicDetail.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current
	var selected by remember { mutableStateOf<JsonObject?>(null) }

	val filtered = remember(items, query) {
		if (query.isBlank()) items
		else items.filter {
			it.getString("title").orEmpty().contains(query, ignoreCase = true) ||
				it.getString("content").orEmpty().contains(query, ignoreCase = true)
		}
	}

	StatePage(state = state, onRetry = { viewModel.getTopicList(courseId) }) {
		val listState = rememberLazyListState()
		DesignFastScrollBarBox(
			state = listState,
			trackPadding = PaddingValues(bottom = bottomOverlay),
			modifier = Modifier.fillMaxSize(),
		) { mod ->
			LazyColumn(
				state = listState,
				modifier = Modifier.fillMaxSize().then(mod),
				contentPadding = PaddingValues(
					start = 16.dp,
					top = 16.dp,
					end = 16.dp,
					bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(filtered) { item ->
					val id = item.getString("id").orEmpty()
					val title = item.getString("title").orEmpty()
					val time = formatTimestamp(getTimestampField(item, "createtime", "create_time"))
					DesignElevatedCard(
						onClick = {
							selected = item
							if (id.isNotBlank()) viewModel.getTopicDetail(courseId, id)
						},
						modifier = Modifier.fillMaxWidth(),
					) {
						Column(
							modifier = Modifier.fillMaxWidth().padding(16.dp),
							verticalArrangement = Arrangement.spacedBy(4.dp),
						) {
							Text(
								text = title.ifBlank { stringResource(R.string.unknown) },
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Medium,
							)
							if (time.isNotBlank()) {
								Text(
									text = time,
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

	selected?.let { item ->
		val content = detail?.getString("content") ?: item.getString("content").orEmpty()
		DesignBottomSheet(
			onDismissRequest = { selected = null },
			title = item.getString("title") ?: stringResource(R.string.discussion),
		) {
			KetangpaiRichHtmlContent(
				html = content,
				modifier = Modifier
					.fillMaxWidth()
					.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
			)
		}
	}
}

@Composable
private fun KetangpaiAttendanceTab(
	courseId: String,
	onOpenCheckin: () -> Unit,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val items by viewModel.attendanceList.collectAsStateWithLifecycle()
	val summaryObj by viewModel.attendanceSummary.collectAsStateWithLifecycle()
	val notFinishList by viewModel.notFinishAttendance.collectAsStateWithLifecycle()
	val state by viewModel.attendanceUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	Column(modifier = Modifier.fillMaxSize()) {
		DesignButton(
			onClick = onOpenCheckin,
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp, vertical = 8.dp),
		) {
			Text(stringResource(R.string.ktp_checkin))
		}
		if (notFinishList.isNotEmpty()) {
			val activeTitle = notFinishList.first().getString("title").orEmpty()
			DesignElevatedCard(
				onClick = onOpenCheckin,
				modifier = Modifier
					.fillMaxWidth()
					.padding(horizontal = 16.dp, vertical = 4.dp),
			) {
				Row(
					modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically,
				) {
					Text(
						text = activeTitle.ifBlank { stringResource(R.string.ktp_att_active_hint) },
						style = MaterialTheme.typography.titleSmall,
						color = MaterialTheme.colorScheme.primary,
						fontWeight = FontWeight.SemiBold,
						modifier = Modifier.weight(1f),
					)
					Text(
						text = stringResource(R.string.ktp_checkin),
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.primary,
					)
				}
			}
		}
		StatePage(state = state, onRetry = { viewModel.getAttendanceList(courseId) }) {
			val summary = remember(summaryObj) { extractAttendanceSummary(summaryObj) }
			val listState = rememberLazyListState()
			val totalLabel = stringResource(R.string.ktp_att_total)
			val presentLabel = stringResource(R.string.ktp_att_present)
			val lateLabel = stringResource(R.string.ktp_att_late)
			val absentLabel = stringResource(R.string.ktp_att_absent)
			val leaveEarlyLabel = stringResource(R.string.ktp_att_leave_early)
			val leaveLabel = stringResource(R.string.ktp_att_leave)
			DesignFastScrollBarBox(
				state = listState,
				trackPadding = PaddingValues(bottom = bottomOverlay),
				modifier = Modifier.fillMaxSize(),
			) { mod ->
				LazyColumn(
					state = listState,
					modifier = Modifier.fillMaxSize().then(mod),
					contentPadding = PaddingValues(
						start = 16.dp,
						top = 8.dp,
						end = 16.dp,
						bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
					),
					verticalArrangement = Arrangement.spacedBy(12.dp),
				) {
					item(key = "attendance_summary") {
						SelectionContainer {
							DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
								KtpStatFlowRow(
									modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
								) {
									KtpStatItem(totalLabel, summary.total.toString())
									KtpStatItem(presentLabel, summary.present.toString(), MaterialTheme.colorScheme.primary)
									KtpStatItem(lateLabel, summary.late.toString())
									KtpStatItem(absentLabel, summary.absent.toString(), if (summary.absent > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
									KtpStatItem(leaveEarlyLabel, summary.leaveEarly.toString())
									KtpStatItem(leaveLabel, summary.leave.toString())
								}
							}
						}
					}
					items(items) { item ->
						val title = item.getString("title") ?: item.getString("name").orEmpty()
						val time = formatTimestamp(
							getTimestampField(item, "signTime", "studentattence_createtime", "createtime", "create_time", "starttime"),
						)
						val typeCode = (item.getString("type") ?: item.getInteger("type")?.toString())?.trim().orEmpty()
						val typeLabel = when (typeCode) {
							"0" -> stringResource(R.string.ktp_att_type_traditional)
							"1" -> stringResource(R.string.ktp_att_type_digit)
							"2" -> stringResource(R.string.ktp_att_type_gps)
							"3" -> stringResource(R.string.ktp_att_type_qr)
							"4" -> stringResource(R.string.ktp_att_type_checkout)
							else -> ""
						}
						val stateCode = (item.getString("state") ?: item.getInteger("state")?.toString())?.trim().orEmpty()
						val statusPair = when (stateCode) {
							"0" -> presentLabel to MaterialTheme.colorScheme.primary
							"1" -> absentLabel to MaterialTheme.colorScheme.error
							"2" -> lateLabel to MaterialTheme.colorScheme.tertiary
							"3" -> leaveLabel to MaterialTheme.colorScheme.secondary
							"7" -> leaveEarlyLabel to MaterialTheme.colorScheme.tertiary
							else -> (item.getString("stateName") ?: item.getString("status").orEmpty()) to MaterialTheme.colorScheme.primary
						}
						val statusLabel = statusPair.first
						val statusColor = statusPair.second
						val subtitle = listOf(typeLabel, time).filter { it.isNotBlank() }.joinToString(" · ")
						DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
							Row(
								modifier = Modifier.fillMaxWidth().padding(16.dp),
								horizontalArrangement = Arrangement.SpaceBetween,
								verticalAlignment = Alignment.CenterVertically,
							) {
								Column(modifier = Modifier.weight(1f)) {
									Text(
										text = title.ifBlank { stringResource(R.string.ktp_tab_attendance) },
										style = MaterialTheme.typography.titleSmall,
										fontWeight = FontWeight.Medium,
									)
									if (subtitle.isNotBlank()) {
										Text(
											text = subtitle,
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
								}
								if (statusLabel.isNotBlank()) {
									Text(
										text = statusLabel,
										style = MaterialTheme.typography.labelMedium,
										color = statusColor,
										fontWeight = FontWeight.Medium,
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
private fun KtpStatItem(
	label: String,
	value: String,
	valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
	Column(horizontalAlignment = Alignment.CenterHorizontally) {
		Text(
			text = value,
			style = MaterialTheme.typography.titleMedium,
			fontWeight = FontWeight.Bold,
			color = valueColor,
		)
		Text(
			text = label,
			style = MaterialTheme.typography.labelSmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}

@Composable
private fun KetangpaiGradeTab(courseId: String) {
	val viewModel: KetangpaiViewModel = viewModel()
	val modules by viewModel.gradeModules.collectAsStateWithLifecycle()
	val selectedModuleId by viewModel.selectedGradeModuleId.collectAsStateWithLifecycle()
	val proportions by viewModel.gradeProportions.collectAsStateWithLifecycle()
	val gradeData by viewModel.gradeData.collectAsStateWithLifecycle()
	val state by viewModel.gradeUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	val selectedModule = remember(modules, selectedModuleId) {
		modules.firstOrNull { it.getString("id") == selectedModuleId }
	}
	val displayType = (selectedModule?.getString("displayType") ?: selectedModule?.getInteger("displayType")?.toString())?.trim().orEmpty()

	Column(modifier = Modifier.fillMaxSize()) {
		if (modules.isNotEmpty()) {
			LazyRow(
				modifier = Modifier.fillMaxWidth(),
				contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				items(modules, key = { it.getString("id").orEmpty() }) { module ->
					val id = module.getString("id").orEmpty()
					val title = module.getString("title").orEmpty()
					DesignFilterChip(
						selected = id == selectedModuleId,
						onClick = { viewModel.selectGradeModule(courseId, id) },
						label = { Text(title.ifBlank { stringResource(R.string.score) }) },
					)
				}
			}
		}

		StatePage(
			state = state,
			onRetry = {
				if (selectedModuleId.isNotBlank()) {
					viewModel.selectGradeModule(courseId, selectedModuleId)
				} else {
					viewModel.getGradeInfo(courseId)
				}
			},
		) {
			val list = remember(gradeData) { extractList(gradeData) }
			val stats = remember(gradeData) { extractGradeStatistics(gradeData) }
			val gradeLevelDisplay = gradeData?.getString("gradeLevelDisplay")
			val completedLabel = stringResource(R.string.completed)
			val learningLabel = stringResource(R.string.ktp_grade_learning)
			val unlearnedLabel = stringResource(R.string.ktp_grade_unlearned)
			val gradedLabel = stringResource(R.string.ktp_grade_graded)
			val ungradedLabel = stringResource(R.string.ktp_grade_ungraded)
			val unsubmittedLabel = stringResource(R.string.ktp_grade_unsubmitted)
			val participatedLabel = stringResource(R.string.ktp_grade_participated)
			val notParticipatedLabel = stringResource(R.string.ktp_grade_not_participated)
			val presentLabel = stringResource(R.string.ktp_att_present)
			val absentLabel = stringResource(R.string.ktp_att_absent)
			val lateLabel = stringResource(R.string.ktp_att_late)
			val leaveEarlyLabel = stringResource(R.string.ktp_att_leave_early)
			val leaveLabel = stringResource(R.string.ktp_att_leave)
			val unpublishedLabel = stringResource(R.string.ktp_grade_unpublished)

			val statPairs = remember(displayType, stats, completedLabel, learningLabel, unlearnedLabel, gradedLabel, ungradedLabel, unsubmittedLabel, participatedLabel, notParticipatedLabel, presentLabel, absentLabel, lateLabel, leaveEarlyLabel, leaveLabel) {
				when (displayType) {
					"1", "2" -> if (stats.size >= 3) listOf(
						completedLabel to stats[0],
						learningLabel to stats[1],
						unlearnedLabel to stats[2],
					) else emptyList()
					"3", "4", "6" -> if (stats.size >= 3) listOf(
						gradedLabel to stats[0],
						ungradedLabel to stats[1],
						unsubmittedLabel to stats[2],
					) else emptyList()
					"5" -> if (stats.size >= 2) listOf(
						participatedLabel to stats[0],
						notParticipatedLabel to stats[1],
					) else emptyList()
					"15" -> if (stats.size >= 5) listOf(
						presentLabel to stats[0],
						absentLabel to stats[1],
						lateLabel to stats[2],
						leaveEarlyLabel to stats[3],
						leaveLabel to stats[4],
					) else emptyList()
					else -> emptyList()
				}
			}

			val listState = rememberLazyListState()
			DesignFastScrollBarBox(
				state = listState,
				trackPadding = PaddingValues(bottom = bottomOverlay),
				modifier = Modifier.fillMaxSize(),
			) { mod ->
				LazyColumn(
					state = listState,
					modifier = Modifier.fillMaxSize().then(mod),
					contentPadding = PaddingValues(
						start = 16.dp,
						top = 8.dp,
						end = 16.dp,
						bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
					),
					verticalArrangement = Arrangement.spacedBy(12.dp),
				) {
					if (statPairs.isNotEmpty()) {
						item(key = "grade_stats") {
							SelectionContainer {
								DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
									KtpStatFlowRow(
										modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
									) {
										statPairs.forEach { [label, value] ->
											KtpStatItem(label = label, value = value)
										}
									}
								}
							}
						}
					}
					if (displayType == "0" && proportions.isNotEmpty()) {
						items(proportions) { prop ->
							val propTitle = prop.getString("title") ?: prop.getString("name").orEmpty()
							val propScore = formatGradeItemScore(prop, gradeLevelDisplay)
								?: prop.getString("proportion")?.takeIf { it.isNotBlank() }?.let { "$it%" }
								?: prop.getString("percentage")?.takeIf { it.isNotBlank() }?.let { "$it%" }
								?: stringResource(R.string.none)
							DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
								Row(
									modifier = Modifier.fillMaxWidth().padding(16.dp),
									horizontalArrangement = Arrangement.SpaceBetween,
									verticalAlignment = Alignment.CenterVertically,
								) {
									Text(
										text = propTitle.ifBlank { stringResource(R.string.score) },
										style = MaterialTheme.typography.titleSmall,
										modifier = Modifier.weight(1f),
									)
									Text(
										text = propScore,
										style = MaterialTheme.typography.titleMedium,
										color = MaterialTheme.colorScheme.primary,
										fontWeight = FontWeight.Bold,
									)
								}
							}
						}
					}
					items(list) { item ->
						val title = item.getString("title") ?: item.getString("name").orEmpty()
						val time = formatTimestamp(getTimestampField(item, "createtime", "create_time"))
						val attendanceState = item.getString("attendanceState").orEmpty()
						val scoreText = if (displayType == "15") {
							attendanceState.ifBlank { presentLabel }
						} else {
							formatGradeItemScore(item, gradeLevelDisplay)
						}
						DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
							Row(
								modifier = Modifier.fillMaxWidth().padding(16.dp),
								horizontalArrangement = Arrangement.SpaceBetween,
								verticalAlignment = Alignment.CenterVertically,
							) {
								Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
									Text(
										text = title.ifBlank { stringResource(R.string.score) },
										style = MaterialTheme.typography.titleSmall,
										fontWeight = FontWeight.Medium,
									)
									if (time.isNotBlank()) {
										Text(
											text = time,
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
								}
								if (scoreText != null) {
									Text(
										text = scoreText,
										style = MaterialTheme.typography.titleMedium,
										color = MaterialTheme.colorScheme.primary,
										fontWeight = FontWeight.Bold,
									)
								} else {
									Text(
										text = unpublishedLabel,
										style = MaterialTheme.typography.labelMedium,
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

@Composable
private fun KetangpaiAnalyticsTab(courseId: String) {
	val viewModel: KetangpaiViewModel = viewModel()
	val analytics by viewModel.learningAnalytics.collectAsStateWithLifecycle()
	val state by viewModel.analyticsUiState.collectAsStateWithLifecycle()
	val bottomOverlay = LocalBottomOverlayPadding.current

	StatePage(state = state, onRetry = { viewModel.getLearningAnalytics(courseId) }) {
		val data = analytics ?: return@StatePage
		val listState = rememberLazyListState()
		val selfLabel = stringResource(R.string.ktp_analytics_self)
		val classAvgLabel = stringResource(R.string.ktp_analytics_class_avg)
		val coursewareLabel = stringResource(R.string.courseware)
		val materialLabel = stringResource(R.string.ktp_analytics_materials)
		val interactCoursewareLabel = stringResource(R.string.ktp_analytics_interact_courseware)

		val progressItems = remember(data, coursewareLabel, materialLabel, interactCoursewareLabel) {
			val base = buildList {
				add(coursewareLabel to data.courseware)
				if (data.material != data.courseware) {
					add(materialLabel to data.material)
				}
				add(interactCoursewareLabel to data.interactCourseware)
			}
			base.filter { it.second.total > 0 }.ifEmpty { listOf(coursewareLabel to data.courseware) }
		}

		DesignFastScrollBarBox(
			state = listState,
			trackPadding = PaddingValues(bottom = bottomOverlay),
			modifier = Modifier.fillMaxSize(),
		) { mod ->
			LazyColumn(
				state = listState,
				modifier = Modifier.fillMaxSize().then(mod),
				contentPadding = PaddingValues(
					start = 16.dp,
					top = 12.dp,
					end = 16.dp,
					bottom = KTP_LIST_BOTTOM_EXTRA + bottomOverlay,
				),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				item(key = "analytics_overview") {
					KtpAnalyticsCard(title = stringResource(R.string.ktp_analytics_overview)) {
						KtpStatFlowRow {
							KtpStatItem(stringResource(R.string.ktp_tab_attendance), data.attendanceSummary, MaterialTheme.colorScheme.primary)
							KtpStatItem(stringResource(R.string.ktp_tab_homework), "${data.homework.completed}/${data.homework.total}")
							KtpStatItem(stringResource(R.string.ktp_tab_test), "${data.test.completed}/${data.test.total}")
							KtpStatItem(stringResource(R.string.ktp_analytics_interactive), data.participationSummary)
							KtpStatItem(stringResource(R.string.ktp_analytics_perform_star), data.performanceSummary)
						}
					}
				}

				item(key = "analytics_comparison") {
					KtpAnalyticsCard(
						title = stringResource(R.string.ktp_analytics_comparison),
						trailing = {
							Row(
								horizontalArrangement = Arrangement.spacedBy(12.dp),
								verticalAlignment = Alignment.CenterVertically,
							) {
								KtpLegendDot(color = MaterialTheme.colorScheme.primary, label = selfLabel)
								KtpLegendDot(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f), label = classAvgLabel)
							}
						},
					) {
						Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
							KtpRateCompareRow(
								label = stringResource(R.string.ktp_analytics_attendance_rate),
								selfValue = data.rates.attendanceSelf,
								avgValue = data.rates.attendanceAvg,
							)
							KtpRateCompareRow(
								label = stringResource(R.string.ktp_analytics_handup_rate),
								selfValue = data.rates.handupSelf,
								avgValue = data.rates.handupAvg,
							)
							KtpRateCompareRow(
								label = stringResource(R.string.ktp_analytics_interact_rate),
								selfValue = data.rates.interactSelf,
								avgValue = data.rates.interactAvg,
							)
							KtpRateCompareRow(
								label = stringResource(R.string.ktp_analytics_topic_rate),
								selfValue = data.rates.topicSelf,
								avgValue = data.rates.topicAvg,
							)
						}
					}
				}

				item(key = "analytics_progress") {
					KtpAnalyticsCard(title = stringResource(R.string.rain_class_study_progress)) {
						Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
							progressItems.forEach { [label, stat] ->
								Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
									Row(
										modifier = Modifier.fillMaxWidth(),
										horizontalArrangement = Arrangement.SpaceBetween,
										verticalAlignment = Alignment.CenterVertically,
									) {
										Text(
											text = label,
											style = MaterialTheme.typography.bodyMedium,
											fontWeight = FontWeight.Medium,
										)
										val meta = buildString {
											append("${stat.finished}/${stat.total} (${stat.progress}%)")
											if (stat.studyLength.isNotBlank() && stat.studyLength != "00:00:00") {
												append(" · ")
												append(stat.studyLength)
											}
										}
										Text(
											text = meta,
											style = MaterialTheme.typography.labelMedium,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
									DesignLinearProgressIndicator(
										progress = (stat.progress / 100f).coerceIn(0f, 1f),
										modifier = Modifier.fillMaxWidth(),
									)
								}
							}
						}
					}
				}

				item(key = "analytics_tasks") {
					KtpAnalyticsCard(title = stringResource(R.string.ktp_analytics_homework_test)) {
						KtpStatFlowRow {
							KtpStatItem(
								label = stringResource(R.string.ktp_analytics_hw_submitted),
								value = "${data.homework.completed}/${data.homework.total}",
							)
							KtpStatItem(
								label = stringResource(R.string.ktp_analytics_hw_avg),
								value = data.homework.average,
								valueColor = MaterialTheme.colorScheme.primary,
							)
							KtpStatItem(
								label = stringResource(R.string.ktp_analytics_test_submitted),
								value = "${data.test.completed}/${data.test.total}",
							)
							KtpStatItem(
								label = stringResource(R.string.ktp_analytics_test_avg),
								value = data.test.average,
								valueColor = MaterialTheme.colorScheme.primary,
							)
						}
					}
				}

				item(key = "analytics_interactive") {
					KtpAnalyticsCard(title = stringResource(R.string.ktp_analytics_interactive)) {
						KtpStatFlowRow {
							KtpStatItem(stringResource(R.string.ktp_analytics_overall_participation), formatRate(data.interactive.participationRate))
							KtpStatItem(stringResource(R.string.ktp_analytics_quiz_participation), formatRate(data.interactive.interactiveRate))
							KtpStatItem(stringResource(R.string.ktp_analytics_quiz_accuracy), formatRate(data.interactive.accuracyRate), MaterialTheme.colorScheme.primary)
							KtpStatItem(stringResource(R.string.ktp_analytics_rush_answer), formatRate(data.interactive.rushAnswerRate))
							KtpStatItem(stringResource(R.string.ktp_analytics_questions), data.interactive.questions.toString())
							KtpStatItem(stringResource(R.string.ktp_analytics_barrage), data.interactive.barrage.toString())
						}
					}
				}

				item(key = "analytics_topic") {
					KtpAnalyticsCard(title = stringResource(R.string.ktp_analytics_topic)) {
						KtpStatFlowRow {
							KtpStatItem(stringResource(R.string.ktp_analytics_topic_post), data.topic.posts.toString())
							KtpStatItem(stringResource(R.string.ktp_analytics_topic_reply), data.topic.replies.toString())
							KtpStatItem(stringResource(R.string.ktp_analytics_topic_like), data.topic.likes.toString())
							KtpStatItem(stringResource(R.string.ktp_analytics_topic_essence), data.topic.essence.toString())
						}
					}
				}

				item(key = "analytics_check") {
					KtpAnalyticsCard(title = stringResource(R.string.ktp_tab_attendance)) {
						KtpStatFlowRow {
							KtpStatItem(stringResource(R.string.ktp_att_present), data.check.present.toString(), MaterialTheme.colorScheme.primary)
							KtpStatItem(stringResource(R.string.ktp_att_late), data.check.late.toString())
							KtpStatItem(
								stringResource(R.string.ktp_att_absent),
								data.check.absent.toString(),
								if (data.check.absent > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
							)
							KtpStatItem(stringResource(R.string.ktp_att_leave), data.check.leave.toString())
						}
					}
				}
			}
		}
	}
}

@Composable
private fun KtpStatFlowRow(
	modifier: Modifier = Modifier,
	content: @Composable FlowRowScope.() -> Unit,
) {
	FlowRow(
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
		verticalArrangement = Arrangement.spacedBy(12.dp),
		content = content,
	)
}

@Composable
private fun KtpAnalyticsCard(
	title: String,
	trailing: (@Composable () -> Unit)? = null,
	content: @Composable () -> Unit,
) {
	SelectionContainer {
		DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
			Column(
				modifier = Modifier.fillMaxWidth().padding(16.dp),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically,
				) {
					Text(
						text = title,
						style = MaterialTheme.typography.bodyLarge,
						color = MaterialTheme.colorScheme.onSurface,
						modifier = Modifier.weight(1f).padding(end = 8.dp),
					)
					trailing?.invoke()
				}
				content()
			}
		}
	}
}

@Composable
private fun KtpLegendDot(
	color: androidx.compose.ui.graphics.Color,
	label: String,
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		Box(
			modifier = Modifier
				.size(8.dp)
				.clip(RoundedCornerShape(4.dp))
				.background(color),
		)
		Text(
			text = label,
			style = MaterialTheme.typography.labelSmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}

@Composable
private fun KtpRateCompareRow(
	label: String,
	selfValue: Double,
	avgValue: Double,
) {
	Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceBetween,
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(
				text = formatRate(selfValue),
				style = MaterialTheme.typography.labelMedium,
				color = MaterialTheme.colorScheme.primary,
				fontWeight = FontWeight.SemiBold,
			)
			Text(
				text = label,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurface,
			)
			Text(
				text = formatRate(avgValue),
				style = MaterialTheme.typography.labelMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
		}
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(2.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Box(
				modifier = Modifier
					.weight(1f)
					.height(8.dp)
					.clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
					.background(MaterialTheme.colorScheme.surfaceVariant),
				contentAlignment = Alignment.CenterEnd,
			) {
				Box(
					modifier = Modifier
						.fillMaxWidth((selfValue / 100.0).toFloat().coerceIn(0f, 1f))
						.height(8.dp)
						.clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
						.background(MaterialTheme.colorScheme.primary),
				)
			}
			Box(
				modifier = Modifier
					.width(1.dp)
					.height(10.dp)
					.background(MaterialTheme.colorScheme.outlineVariant),
			)
			Box(
				modifier = Modifier
					.weight(1f)
					.height(8.dp)
					.clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
					.background(MaterialTheme.colorScheme.surfaceVariant),
				contentAlignment = Alignment.CenterStart,
			) {
				Box(
					modifier = Modifier
						.fillMaxWidth((avgValue / 100.0).toFloat().coerceIn(0f, 1f))
						.height(8.dp)
						.clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
						.background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
				)
			}
		}
	}
}

private fun formatRate(value: Double): String {
	val rounded = kotlin.math.round(value * 10.0) / 10.0
	return if (rounded == rounded.toLong().toDouble()) "${rounded.toLong()}%" else "$rounded%"
}

private const val KTP_REFERER = "https://www.ketangpai.com/"

/** 复用 [htmlToMarkdown] 与 [ImageViewerDialog] 渲染包含图片、表格和链接的课堂派富文本 HTML */
@Composable
internal fun KetangpaiRichHtmlContent(
	html: String,
	modifier: Modifier = Modifier,
) {
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	val markdown = remember(html) {
		htmlToMarkdown(html = html, baseUri = KTP_REFERER)
	}
	var previewImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	var pendingSaveImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }

	val saveImageLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.CreateDocument("image/*"),
	) { uri ->
		val target = pendingSaveImage
		pendingSaveImage = null
		if (uri == null || target == null) return@rememberLauncherForActivityResult
		coroutineScope.launch {
			val saved = withContext(Dispatchers.IO) {
				val bytes = fetchImageBytes(target, referer = KTP_REFERER) ?: return@withContext false
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(bytes)
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	if (markdown.isBlank()) {
		Text(
			text = stringResource(R.string.no_data_available),
			style = MaterialTheme.typography.bodyMedium,
			modifier = modifier,
		)
		return
	}

	val blocks = remember(markdown) { splitMarkdownImageBlocks(markdown) }

	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		blocks.forEach { block ->
			when (block) {
				is MarkdownBlock.Text -> {
					SelectionContainer {
						Markdown(
							markdownState = rememberMarkdownState(block.markdown),
							colors = markdownColor(),
							typography = markdownTypography(),
							modifier = Modifier.fillMaxWidth(),
						)
					}
				}
				is MarkdownBlock.Image -> {
					val link = block.url
					val alt = block.alt.ifBlank { null }
					val decoded = remember(link) {
						if (link.startsWith("data:", ignoreCase = true)) decodeDataImage(link) else null
					}
					val requestModel: Any = remember(link, decoded, context) {
						decoded?.bytes ?: ImageRequest.Builder(context)
							.data(link)
							.addHeader("Referer", KTP_REFERER)
							.crossfade(true)
							.build()
					}
					AsyncImage(
						model = requestModel,
						contentDescription = alt,
						contentScale = ContentScale.Fit,
						modifier = Modifier
							.fillMaxWidth()
							.wrapContentHeight()
							.heightIn(max = 420.dp)
							.clip(RoundedCornerShape(12.dp))
							.background(MaterialTheme.colorScheme.surfaceContainerLow)
							.clickable {
								previewImage = MarkdownImagePreview(
									src = link,
									alt = alt,
									decoded = decoded,
									model = requestModel,
								)
							},
					)
				}
			}
		}
	}

	previewImage?.let { preview ->
		KetangpaiImageViewer(
			preview = preview,
			onDismiss = { previewImage = null },
			onRequestSave = { target ->
				val [_, ext] = resolveImageMimeAndExt(target)
				val baseName = (target.alt?.takeIf { it.isNotBlank() }
					?: target.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }
					?: "image")
					.replace(Regex("""[\\/:*?"<>|]"""), "_")
				val saveName = if (baseName.endsWith(".$ext", ignoreCase = true)) baseName else "$baseName.$ext"
				pendingSaveImage = target
				saveImageLauncher.launch(saveName)
			},
		)
	}
}

/** 加载课堂派远程图片（附加 Referer 头），点击复用 [ImageViewerDialog] 查看大图 */
@Composable
internal fun KetangpaiRemoteImage(
	url: String,
	modifier: Modifier = Modifier,
	thumbnailUrl: String? = null,
) {
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	var previewImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	var pendingSaveImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }

	val displayUrl = thumbnailUrl?.takeIf { it.isNotBlank() } ?: url
	val displayRequest = remember(displayUrl, context) {
		ImageRequest.Builder(context)
			.data(displayUrl)
			.addHeader("Referer", KTP_REFERER)
			.crossfade(true)
			.build()
	}
	val fullRequest = remember(url, context) {
		ImageRequest.Builder(context)
			.data(url)
			.addHeader("Referer", KTP_REFERER)
			.crossfade(true)
			.build()
	}

	val saveImageLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.CreateDocument("image/*"),
	) { uri ->
		val target = pendingSaveImage
		pendingSaveImage = null
		if (uri == null || target == null) return@rememberLauncherForActivityResult
		coroutineScope.launch {
			val saved = withContext(Dispatchers.IO) {
				val bytes = fetchImageBytes(target, referer = KTP_REFERER) ?: return@withContext false
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(bytes)
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	AsyncImage(
		model = displayRequest,
		contentDescription = null,
		contentScale = ContentScale.Fit,
		modifier = modifier
			.wrapContentHeight()
			.heightIn(max = 420.dp)
			.clip(RoundedCornerShape(12.dp))
			.background(MaterialTheme.colorScheme.surfaceContainerLow)
			.clickable {
				previewImage = MarkdownImagePreview(
					src = url,
					alt = null,
					decoded = null,
					model = fullRequest,
				)
			},
	)

	previewImage?.let { preview ->
		KetangpaiImageViewer(
			preview = preview,
			onDismiss = { previewImage = null },
			onRequestSave = { target ->
				val [_, ext] = resolveImageMimeAndExt(target)
				val baseName = (target.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }
					?: "image")
					.replace(Regex("""[\\/:*?"<>|]"""), "_")
				val saveName = if (baseName.endsWith(".$ext", ignoreCase = true)) baseName else "$baseName.$ext"
				pendingSaveImage = target
				saveImageLauncher.launch(saveName)
			},
		)
	}
}

@Composable
internal fun KetangpaiImageViewer(
	preview: MarkdownImagePreview,
	onDismiss: () -> Unit,
	onRequestSave: (MarkdownImagePreview) -> Unit,
) {
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	val [_, ext] = resolveImageMimeAndExt(preview)
	val displayFileName = preview.alt?.takeIf { it.isNotBlank() }
		?: if (preview.decoded != null) "image.$ext"
		else preview.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }

	ImageViewerDialog(
		model = preview.model,
		fileName = displayFileName,
		contentDescription = preview.alt,
		onDismiss = onDismiss,
		onOpenAs = {
			coroutineScope.launch {
				val cached = withContext(Dispatchers.IO) {
					cacheImageForAction(context, preview, referer = KTP_REFERER)
				}
				if (cached == null) {
					contextUtil.toast(R.string.save_failed)
					return@launch
				}
				AttachmentManager.openFileAs(context, cached.first, cached.second)
			}
		},
		onShare = {
			coroutineScope.launch {
				val cached = withContext(Dispatchers.IO) {
					cacheImageForAction(context, preview, referer = KTP_REFERER)
				}
				if (cached == null) {
					contextUtil.toast(R.string.save_failed)
					return@launch
				}
				AttachmentManager.shareFile(context, cached.first, cached.second)
			}
		},
		onSave = { onRequestSave(preview) },
	)
}

