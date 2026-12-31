package com.miyuyan.sysuer.academic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownTable
import com.mikepenz.markdown.compose.elements.MarkdownTableHeader
import com.mikepenz.markdown.compose.elements.MarkdownTableRow
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignChipGroup
import com.miyuyan.sysuer.theme.design.DesignElevatedAssistChip
import com.miyuyan.sysuer.theme.design.DesignElevatedFilterChip
import com.miyuyan.sysuer.view.shouldLoadMore
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.DesignSegmentedControl
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.serialization.json.JsonObject

@Composable
fun CourseSelectionPreviewScreen(
    viewModel: CourseSelectionViewModel = viewModel(),
    onNavigateToDetail: (id: String, code: String, className: String) -> Unit = { _, _, _ -> },
) {
    val courses = viewModel.previewCourses
    val gridState = rememberLazyStaggeredGridState()
    LaunchedEffect(Unit) {
        viewModel.loadMorePreview()
    }

    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }.distinctUntilChanged()
            .filterNotNull().collect { lastVisibleIndex ->
            if (shouldLoadMore(courses.size, lastVisibleIndex) && !viewModel.previewIsLoading.value) {
                viewModel.loadMorePreview()
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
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
	            modifier = Modifier
					.fillMaxSize()
					.then(scrollBarModifier)
					.nestedScroll(rememberNestedScrollInteropConnection()),
	            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_margin)),
	            verticalItemSpacing = dimensionResource(R.dimen.vertical_margin),
	        ) {
	            items(courses, key = { it.getString("teachingClassId") ?: it.hashCode() }) { item ->
	                CourseCard(
	                    item = item,
	                    onClick = {
	                        onNavigateToDetail(
	                            item.getString("teachingClassId").orEmpty(),
	                            item.getString("courseNum").orEmpty(),
	                            item.getString("teachingClassNum").orEmpty(),
	                        )
	                    },
	                    onCollect = { viewModel.likePreview(item.getString("teachingClassId")) },
	                )
	            }

	            if (viewModel.previewIsLoading.value) {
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

@Composable
private fun CourseCard(
    item: JsonObject,
    onClick: () -> Unit,
    onCollect: () -> Unit,
) {
    val key = arrayOf(
        "courseCategoryName",
        "courseUnitName",
        "scheduleExamTime",
        "examFormName",
        "credit",
        "teachingClassId",
        "teachingClassNum",
        "teachingClassName",
        "courseNum",
        "baseReceiveNum",
        "addReceiveNum",
        "courseSelectedNum",
        "filterSelectedNum",
        "remainNum",
        "minorReceiveNum"
    )
    val name = arrayOf(
        "课程类别",
        "开设学院",
        "考试时间",
        "考核方式",
        "学分",
        "教学班ID",
        "教学班号",
        "教学班名",
        "课程号",
        "基本接收人数",
        "新增接收人数",
        "已选人数",
        "筛选中人数",
        "剩余人数",
        "辅修接收人数"
    )
    val none = stringResource(R.string.none)
    val teachingTimePlace = item.getString("teachingTimePlace", "")
    val markdown = remember(item) {
        val md = StringBuilder("|老师|时间|地点|\n|:-----:|:----:|:----:|\n|").append(
            teachingTimePlace.replace(
                ";",
                " | "
            ).replace(",", " |\n| ")
        ).append("|\n")
        key.forEachIndexed { i, v ->
            val value = item.getString(v, none)
            md.append("\n${name[i]}：**${value}**\n")
        }
        "$md"
    }
    val isCollect = item.getString("collectionStatus") == "1"
    val isSelect = item.getString("selectedStatus") == "1"
    DesignCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.content_padding)),
        ) {
            println(item)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isCollect) Icon(
                    Icons.Rounded.Bookmark,
                    contentDescription = stringResource(R.string.collect),
                    tint = MaterialTheme.colorScheme.primary
                )
                if (isSelect) Icon(
                    Icons.Rounded.Check,
                    contentDescription = stringResource(R.string.select),
                    tint = MaterialTheme.colorScheme.primary
                )
                if (isCollect || isSelect) Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                Text(
                    text = item.getString("courseName", ""),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.vertical_margin)))
            Markdown(
                rememberMarkdownState(markdown),
                modifier = Modifier.fillMaxWidth(),
                colors = markdownColor(),
                typography = markdownTypography(),
                components = markdownComponents(table = { model ->
                    MarkdownTable(
                        content = model.content,
                        node = model.node,
                        style = model.typography.table,
                        headerBlock = { content, header, tableWidth, style ->
                            MarkdownTableHeader(
                                content = content,
                                header = header,
                                tableWidth = tableWidth,
                                style = style,
                                maxLines = Int.MAX_VALUE,
                                overflow = TextOverflow.Clip,
                            )
                        },
                        rowBlock = { content, row, tableWidth, style ->
                            MarkdownTableRow(
                                content = content,
                                header = row,
                                tableWidth = tableWidth,
                                style = style,
                                maxLines = Int.MAX_VALUE,
                                overflow = TextOverflow.Clip,
                            )
                        },
                    )
                }),
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.vertical_margin)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_gap)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DesignFilledTonalButton(
                    modifier = Modifier.weight(1f),
                    shapes = ButtonDefaults.shapes(),
                    onClick = onCollect
                ) { Text(stringResource(if (isCollect) R.string.cancel_collect else R.string.collect)) }
                DesignFilledTonalButton(
                    modifier = Modifier.weight(1f),
                    shapes = ButtonDefaults.shapes(),
                    onClick = onClick
                ) { Text(stringResource(R.string.open)) }
            }
        }
    }
}

/** 预览筛选面板：轮次分段按钮 + 隐藏已选/生效筛选/添加筛选 chips（置于 topBarContent） */
@Composable
internal fun CourseSelectionPreviewFilterPanel(
    viewModel: CourseSelectionViewModel,
    onNavigateToFilter: (CourseFilterNameData, CourseFilterValueData) -> Unit,
) {
    val filterName by viewModel.previewFilterName.collectAsStateWithLifecycle()
    val filterValue by viewModel.previewFilterValue.collectAsStateWithLifecycle()
    val hiddenSelectedStatus by viewModel.hiddenSelectedStatus.collectAsStateWithLifecycle()
    val previewType by viewModel.previewType.collectAsStateWithLifecycle()
    Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_gap)),
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.horizontal_margin), vertical = dimensionResource(R.dimen.vertical_margin)),
    ) {
        val previewTypes = intArrayOf(1, 4, 2)
        val previewLabels = listOf(
            stringResource(R.string.my_major),
            stringResource(R.string.public_selection),
            stringResource(R.string.transdisciplinary),
        )
        DesignSegmentedControl(
            labels = previewLabels,
            selectedIndex = previewTypes.indexOf(previewType).coerceAtLeast(0),
            onSelected = { viewModel.setPreviewType(previewTypes[it]) },
            small = false,
                modifier = Modifier.fillMaxWidth(),
        )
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
        DesignChipGroup(
            modifier = Modifier
				.fillMaxWidth(),
            horizontalSpacing = dimensionResource(R.dimen.horizontal_gap),
        ) {
            DesignElevatedFilterChip(
                leadingIcon = if (hiddenSelectedStatus) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = stringResource(R.string.hidden_selected),
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                selected = hiddenSelectedStatus,
                onClick = { viewModel.setHiddenSelectedStatus(!hiddenSelectedStatus) },
                label = { Text(stringResource(R.string.hidden_selected)) },
            )
            activeFilters.forEach { filter ->
                DesignElevatedFilterChip(
                    selected = true,
                    onClick = {},
                    label = { Text("$filter") },
                )
            }
            DesignElevatedAssistChip(
                onClick = {
                    onNavigateToFilter(filterName, filterValue)
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.add_filter)
                    )
                },
                label = { Text(stringResource(R.string.add_filter)) },
            )
        }
    }
}
