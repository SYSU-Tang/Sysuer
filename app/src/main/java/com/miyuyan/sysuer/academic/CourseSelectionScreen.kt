package com.miyuyan.sysuer.academic

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.trim
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.theme.design.DesignAssistChip
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignChipGroup
import com.miyuyan.sysuer.theme.design.DesignElevatedAssistChip
import com.miyuyan.sysuer.theme.design.DesignElevatedFilterChip
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.DesignHorizontalDivider
import com.miyuyan.sysuer.theme.design.DesignOutlinedButton
import com.miyuyan.sysuer.theme.design.DesignSheetAction
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import com.miyuyan.sysuer.view.shouldLoadMore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

/**
 * 主选课页：选课轮次/课程类别/筛选 chips + 瀑布流课程卡片，
 * 支持收藏、选课/退课（确认 Snackbar）、高级筛选跳转与体育课程志愿排序
 */
@Composable
fun CourseSelectionScreen(
	viewModel: CourseSelectionViewModel = viewModel(),
	onNavigateToDetail: (id: String, code: String, className: String) -> Unit = { _, _, _ -> },
) {
	val snackbarHostState = remember { SnackbarHostState() }
	val clipboard = LocalClipboard.current
	val scope = rememberCoroutineScope()
	val isLoading by viewModel.mainIsLoading.collectAsStateWithLifecycle()
	val courses = viewModel.mainCourses
	val gridState = rememberLazyStaggeredGridState()
	val copySuccessfully = stringResource(R.string.copy_successfully)

	fun showSnackbar(text: String) = scope.launch { snackbarHostState.showSnackbar(text) }
	fun copyText(text: String): Job {
		return scope.launch {
			clipboard.setClipEntry(ClipData.newPlainText("text", text).toClipEntry())
			snackbarHostState.showSnackbar(copySuccessfully)
		}
	}

	val confirm = stringResource(R.string.confirm)
	fun withConfirm(message: String, action: () -> Unit): Job {
		return scope.launch {
			if (snackbarHostState.showSnackbar(
						message,
						actionLabel = confirm,
						duration = SnackbarDuration.Long,
				) == SnackbarResult.ActionPerformed
			) action()
		}
	}

	LaunchedEffect(gridState) {
		snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
			.distinctUntilChanged().filterNotNull().collect { lastVisibleIndex ->
				if (shouldLoadMore(courses.size, lastVisibleIndex) && !isLoading) {
					viewModel.courseList()
				}
			}
	}

	Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
		DesignFastScrollBarBox(
			state = gridState,
			modifier = Modifier.fillMaxSize(),
		) { scrollBarModifier ->
			LazyVerticalStaggeredGrid(
					columns = StaggeredGridCells.Adaptive(240.dp),
					state = gridState,
					contentPadding = PaddingValues(
							dimensionResource(R.dimen.horizontal_margin),
							dimensionResource(R.dimen.vertical_margin)
					),
					horizontalArrangement = Arrangement.spacedBy(
							dimensionResource(R.dimen.horizontal_margin)
					),
					verticalItemSpacing = dimensionResource(R.dimen.vertical_margin),
					modifier = Modifier
						.fillMaxSize()
						.then(scrollBarModifier)
						.nestedScroll(rememberNestedScrollInteropConnection()),
			) {
				items(courses, key = { it.getString("teachingClassId") ?: it.hashCode() }) { item ->
					val selectedStatus = item.getInteger("selectedStatus") ?: 0
					val isSelected = selectedStatus == 3 || selectedStatus == 4
					val isLike = item.getInteger("collectionStatus") == 1
					val action = stringResource(
							if (isLike) R.string.uncollected else R.string.collected
					)
					val message =
						stringResource(if (isSelected) R.string.drop_course else R.string.select_course)
					CourseCard(
							item = item,
							isSelected = isSelected,
							isLike = isLike,
							onOpen = {
								onNavigateToDetail(
										item.getString("courseId").orEmpty(),
										item.getString("courseNum").orEmpty(),
										item.getString("clazzNum").orEmpty(),
								)
							},
							onToggleSelect = {
								val message = "$message? ${
									trim(item.getString("courseName"))
								}"
								withConfirm(message) {
									if (isSelected) {
										viewModel.unselectCourse(
												item.getString("courseId").orEmpty(),
												item.getString("teachingClassId"),
										)
									} else {
										viewModel.selectCourse(item.getString("teachingClassId"))
									}
								}
							},
							onLike = {
								showSnackbar(
										action
								)
								viewModel.likeMain(item.getString("teachingClassId"))
							},
							onChipClick = { showSnackbar(it) },
							onChipLongClick = { copyText(it) },
					)
				}
				if (isLoading) {
					item(span = StaggeredGridItemSpan.FullLine) {
						Box(
								modifier = Modifier
									.fillMaxWidth()
									.padding(16.dp),
								contentAlignment = Alignment.Center,
						) {
							LinearWavyProgressIndicator()
						}
					}
				}
			}
		}
	}
}

/** 筛选面板：选课轮次/类别/筛选 chips + 高级筛选生效项 + 体育课程排序入口（置于 topBarContent） */
@Composable
internal fun CourseSelectionFilterPanel(
	viewModel: CourseSelectionViewModel,
	onNavigateToFilter: (CourseFilterNameData, CourseFilterValueData) -> Unit,
	onShowPeDialog: () -> Unit,
) {
	val type by viewModel.selectionType.collectAsStateWithLifecycle()
	val category by viewModel.selectionCategory.collectAsStateWithLifecycle()
	val hideSelected by viewModel.hideSelected.collectAsStateWithLifecycle()
	val vacancySort by viewModel.vacancySort.collectAsStateWithLifecycle()
	val hideVacancy by viewModel.hideVacancy.collectAsStateWithLifecycle()
	val onlyCollection by viewModel.onlyCollection.collectAsStateWithLifecycle()
	val showPeSort by viewModel.showPeSort.collectAsStateWithLifecycle()
	val filterName by viewModel.mainFilterName.collectAsStateWithLifecycle()
	val filterValue by viewModel.mainFilterValue.collectAsStateWithLifecycle()
	Column(
			verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_gap)),
	) {
		// 选课轮次单选
		DesignChipGroup(
				modifier = Modifier
					.fillMaxWidth()
					.padding(horizontal = dimensionResource(R.dimen.horizontal_margin)),
				horizontalSpacing = dimensionResource(R.dimen.horizontal_gap),
		) {
			DesignAssistChip(
					onClick = {},
					label = { Text(stringResource(R.string.type)) },
			)
			listOf(
					R.string.my_major to 1,
					R.string.public_selection to 4,
					R.string.transdisciplinary to 2,
			).forEach { [label, code] ->
				DesignElevatedFilterChip(
						selected = type == code,
						onClick = { viewModel.setType(code) },
						label = { Text(stringResource(label)) },
				)
			}
		}
		// 课程类别单选（仅本专业轮次）
		AnimatedVisibility(visible = type == 1) {
			DesignChipGroup(
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = dimensionResource(R.dimen.horizontal_margin)),
					horizontalSpacing = dimensionResource(R.dimen.horizontal_gap),
			) {
				DesignAssistChip(
						onClick = {},
						label = { Text(stringResource(R.string.category)) },
				)
				listOf(
						R.string.major_compulsory to (1 to 11),
						R.string.major_selective to (1 to 21),
						R.string.school_public_selective to (1 to 30),
						R.string.pe to (3 to 10),
						R.string.en to (5 to 1),
						R.string.public_compulsory to (1 to 10),
						R.string.honor to (1 to 31),
				).forEach { [label, pair] ->
					DesignElevatedFilterChip(
							selected = category == pair.second && type == pair.first,
							onClick = { viewModel.setCategory(pair.first, pair.second) },
							label = { Text(stringResource(label)) },
					)
				}
			}
		}
		// 筛选 chips
		DesignChipGroup(
				modifier = Modifier
					.fillMaxWidth()
					.padding(horizontal = dimensionResource(R.dimen.horizontal_margin)),
				horizontalSpacing = dimensionResource(R.dimen.horizontal_gap),
		) {
			DesignAssistChip(
					onClick = {},
					label = { Text(stringResource(R.string.filter)) },
			)
			listOf(
					R.string.hide_selected to hideSelected,
					R.string.filter_by_vacancy to vacancySort,
					R.string.hide_vacancy to hideVacancy,
					R.string.only_collection to onlyCollection,
			).forEachIndexed { index, [label, checked] ->
				DesignElevatedFilterChip(
						selected = checked,
						onClick = {
							val flags =
								listOf(hideSelected, vacancySort, hideVacancy, onlyCollection)
							val new = flags.toMutableList().also { it[index] = !it[index] }
							viewModel.setFlags(new[0], new[1], new[2], new[3])
						},
						label = { Text(stringResource(label)) },
				)
			}
			DesignElevatedAssistChip(
					onClick = { onNavigateToFilter(filterName, filterValue) },
					label = { Text(stringResource(R.string.add_filter)) },
			)
		}
		// 高级筛选生效项
		val activeFilters = listOf(
				filterName.courseName,
				filterName.studyCampusId,
				filterName.week,
				filterName.classTimes,
				filterName.courseUnitNum,
				filterName.teachingTeacherNum,
				filterName.teachingLanguageCode,
				filterName.specialClassCode,
		).filter { !it.isNullOrEmpty() }
		if (activeFilters.isNotEmpty()) {
			DesignChipGroup(
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = dimensionResource(R.dimen.horizontal_margin)),
					horizontalSpacing = dimensionResource(R.dimen.horizontal_gap),
			) {
				activeFilters.forEach { filter ->
					DesignElevatedAssistChip(
							onClick = {},
							label = { Text("$filter") },
					)
				}
			}
		}
		// 体育课程志愿排序入口
		if (showPeSort) {
			DesignOutlinedButton(
					onClick = onShowPeDialog,
					modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.horizontal_margin)),
			) {
				Text(stringResource(R.string.rank))
			}
		}
	}
}

/** 体育课程志愿排序弹层：上下移动调整顺序，确认提交 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PeSortDialog(
	viewModel: CourseSelectionViewModel,
	onDismiss: () -> Unit,
) {
	val courses = remember {
		mutableStateListOf<JsonObject>().apply { addAll(viewModel.peCourses) }
	}
	DesignBottomSheet(
		onDismissRequest = onDismiss,
		title = stringResource(R.string.rank),
		leadingAction = DesignSheetAction(
			label = stringResource(R.string.cancel),
			onClick = onDismiss,
		),
		trailingAction = DesignSheetAction(
			label = stringResource(R.string.confirm),
			onClick = {
				viewModel.submitPeOrder(courses)
				onDismiss()
			},
			isPrimary = true,
		),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.bottomSheetVerticalScroll()
				.padding(horizontal = dimensionResource(R.dimen.horizontal_padding)),
		) {
			courses.forEachIndexed { index, course ->
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.padding(vertical = dimensionResource(R.dimen.vertical_margin)),
					verticalAlignment = Alignment.CenterVertically,
				) {
					Column(modifier = Modifier.weight(1f)) {
						Text(
							"${index + 1}. ${course.getString("courseNum")}-${
								course.getString("courseName")
							}",
							style = MaterialTheme.typography.titleSmall,
						)
						Text(
							course.getString("teachingTimePlace", ""),
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
						)
					}
					IconButton(
						onClick = { courses.add(index - 1, courses.removeAt(index)) },
						enabled = index > 0,
					) {
						Icon(
							Icons.Rounded.KeyboardArrowUp,
							contentDescription = stringResource(R.string.up),
						)
					}
					IconButton(
						onClick = {
							courses.add(index + 1, courses.removeAt(index))
						},
						enabled = index < courses.size - 1,
					) {
						Icon(
							Icons.Rounded.KeyboardArrowDown,
							contentDescription = stringResource(R.string.down),
						)
					}
				}
			}
		}
	}
}

/** 一条候选课程卡片 */
@Composable
private fun CourseCard(
	item: JsonObject,
	isSelected: Boolean,
	isLike: Boolean,
	onOpen: () -> Unit,
	onToggleSelect: () -> Unit,
	onLike: () -> Unit,
	onChipClick: (String) -> Unit,
	onChipLongClick: (String) -> Unit,
) {
	val selectedStatus = item.getInteger("selectedStatus") ?: 0
	val infoLabels = stringArrayResource(R.array.course_info_labels)
	val seatLabels = stringArrayResource(R.array.seat_info_labels)
	val statusName = stringResource(
			when (selectedStatus) {
				4 -> R.string.status_selected
				3 -> R.string.filtering
				1 -> R.string.retired
				else -> R.string.unselected
			}
	)

	fun conv(key: String): String = trim(item.getString(key)).replace("\n\n", "\n")
	val divider = @Composable {
		DesignHorizontalDivider(
				modifier = Modifier.padding(vertical = dimensionResource(R.dimen.vertical_margin))
		)
	}
	DesignCard(
			onClick = onOpen,
			colors = CardDefaults.cardColors(
					containerColor = MaterialTheme.colorScheme.surfaceContainer,
			),
	) {
		Column(modifier = Modifier.padding(dimensionResource(R.dimen.content_padding))) {
			Text(
					"${conv("courseNum")}-${conv("courseName")}",
					style = MaterialTheme.typography.titleMedium,
					color = MaterialTheme.colorScheme.primary,
			)
			divider()
			Text(
					conv("teachingTimePlace").replace(";", " | ").replace(",", "\n"),
					style = MaterialTheme.typography.bodyMedium,
			)
			divider()
			DesignChipGroup(
					horizontalSpacing = dimensionResource(R.dimen.horizontal_gap),
			) {
				val keys = arrayOf(
						"credit", "clazzNum", "scheduleExamTime", "examFormName"
				)
				keys.forEachIndexed { index, key ->
					InfoChip(
							text = "${infoLabels[index]}：${conv(key)}",
							onClick = onChipClick,
							onLongClick = onChipLongClick,
					)
				}
				InfoChip(
						text = "${infoLabels[4]}：$statusName",
						onClick = onChipClick,
						onLongClick = onChipLongClick,
				)
			}
			divider()
			Row(modifier = Modifier.fillMaxWidth()) {
				Text(
						"${seatLabels[0]}\n${conv("baseReceiveNum")}",
						style = MaterialTheme.typography.bodyMedium,
						modifier = Modifier.weight(1f),
				)
				Text(
						"${seatLabels[1]}\n${conv("filterSelectedNum")}",
						style = MaterialTheme.typography.bodyMedium,
						textAlign = TextAlign.Center,
						modifier = Modifier.weight(1f),
				)
				Text(
						"${seatLabels[2]}\n${conv("courseSelectedNum")}",
						style = MaterialTheme.typography.bodyMedium,
						textAlign = TextAlign.End,
						modifier = Modifier.weight(1f),
				)
			}
			divider()
			Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.spacedBy(
							dimensionResource(R.dimen.horizontal_gap)
					),
			) {
				DesignFilledTonalButton(
						modifier = Modifier.weight(1f),
						shapes = ButtonDefaults.shapes(),
						colors = ButtonDefaults.filledTonalButtonColors(
								containerColor = if (isLike) MaterialTheme.colorScheme.primaryContainer
								else MaterialTheme.colorScheme.surfaceContainerHigh,
								contentColor = if (isLike) MaterialTheme.colorScheme.onPrimaryContainer
								else MaterialTheme.colorScheme.onSurface,
						),
						onClick = onLike,
				) {
					Text(stringResource(if (isLike) R.string.unlike else R.string.like))
				}
				DesignFilledTonalButton(
						modifier = Modifier.weight(1f),
						shapes = ButtonDefaults.shapes(),
						colors = ButtonDefaults.filledTonalButtonColors(
								containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
								else MaterialTheme.colorScheme.surfaceContainerHigh,
								contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
								else MaterialTheme.colorScheme.onSurface,
						),
						onClick = onToggleSelect,
				) {
					Text(stringResource(if (isSelected) R.string.drop_course else R.string.select_course))
				}
				DesignFilledTonalButton(
						modifier = Modifier.weight(1f),
						shapes = ButtonDefaults.shapes(),
						onClick = onOpen,
				) {
					Text(stringResource(R.string.open))
				}
			}
		}
	}
}

/** 课程信息小标签：点击弹出完整内容，长按复制 */
@Composable
private fun InfoChip(
	text: String,
	onClick: (String) -> Unit,
	onLongClick: (String) -> Unit,
) {
	Surface(
			shape = RoundedCornerShape(8.dp),
			color = MaterialTheme.colorScheme.surfaceContainerHighest,
			modifier = Modifier.combinedClickable(
					onClick = { onClick(text) },
					onLongClick = { onLongClick(text) },
			),
	) {
		Text(
				text,
				style = MaterialTheme.typography.labelMedium,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
				modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
		)
	}
}
