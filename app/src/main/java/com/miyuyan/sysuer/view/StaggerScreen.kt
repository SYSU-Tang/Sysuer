package com.miyuyan.sysuer.view

import android.content.ClipData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.DesignPullToRefresh
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import kotlinx.coroutines.launch

data class RowData(
	val key: String?,
	var value: String?,
	var onClick: (() -> Unit)? = null,
)

enum class RowOrientation { Horizontal, Vertical }
data class SectionData(
	val title: String?,
	val icon: Int? = null,
	val rows: SnapshotStateList<RowData> = mutableStateListOf(),
	val rowOrientation: RowOrientation = RowOrientation.Horizontal,
	val footerMenus: SnapshotStateList<MenuItem> = mutableStateListOf(),
	var footer: (@Composable ColumnScope.() -> Unit)? = null,
	val key: String? = null,
)

@Composable
fun SectionCard(
	section: SectionData,
	isExpandable: Boolean = true,
	defaultExpanded: Boolean = true,
	isHideNull: Boolean = false,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	var expanded by rememberSaveable { mutableStateOf(defaultExpanded) }

	SelectionContainer {
		DesignElevatedCard(
				modifier = Modifier
					.fillMaxWidth()
					.then(
							if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null && section.key != null) {
						with(sharedTransitionScope) {
							Modifier.sharedBounds(
									sharedContentState = rememberSharedContentState(
											key = section.key
									),
									animatedVisibilityScope = animatedVisibilityScope,
							)
						}
					} else Modifier)) {
			Column(
					modifier = Modifier
						.fillMaxWidth()
						.padding(vertical = dimensionResource(R.dimen.vertical_padding))
			) {
				Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.fillMaxWidth()
							.clickable(enabled = isExpandable) {
								expanded = !expanded
							}
							.padding(
									horizontal = dimensionResource(R.dimen.horizontal_padding),
									vertical = dimensionResource(R.dimen.vertical_padding)
							)) {
					section.icon?.let {
						Icon(
								painter = painterResource(it),
								contentDescription = null,
								modifier = Modifier.size(ButtonDefaults.IconSize),
								tint = MaterialTheme.colorScheme.primary
						)
						Spacer(modifier = Modifier.width(dimensionResource(R.dimen.icon_text_gap)))
					}
					section.title?.let {
						Text(
								text = it,
								style = MaterialTheme.typography.titleLarge,
								color = MaterialTheme.colorScheme.primary,
								modifier = Modifier.weight(1f)
						)
					}
					if (isExpandable) {
						val rotation by animateFloatAsState(
								targetValue = if (expanded) 180f else 0f,
								label = "ExpandIconRotation"
						)
						Icon(
								imageVector = Icons.Default.KeyboardArrowDown,
								contentDescription = stringResource(if (expanded) R.string.collapse else R.string.expand),
								modifier = Modifier.rotate(rotation),
								tint = MaterialTheme.colorScheme.primary
						)
					}
				}
				AnimatedVisibility(
						visible = expanded,
						enter = expandVertically() + fadeIn(),
						exit = shrinkVertically() + fadeOut()
				) {
					Column {
						section.rows.forEach { row ->
							if (!isHideNull || !row.value.isNullOrEmpty()) {
								KeyValueRow(row, section.rowOrientation)
							}
						}
					}
				}

				if (section.footerMenus.isNotEmpty()) {
					Row(
							modifier = Modifier
								.fillMaxWidth()
								.padding(
										horizontal = dimensionResource(R.dimen.horizontal_padding),
										vertical = dimensionResource(R.dimen.vertical_padding)
								),
							horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_margin))
					) {
						section.footerMenus.forEach { item ->
							DesignFilledTonalButton(
									onClick = { item.onClick() },
									modifier = Modifier
										.weight(1f)
										.then(
												if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null && item.key != null) {
											with(sharedTransitionScope) {
												Modifier.sharedBounds(
														sharedContentState = rememberSharedContentState(
																key = item.key
														),
														animatedVisibilityScope = animatedVisibilityScope,
												)
											}
										} else Modifier),
									shapes = ButtonDefaults.shapes(),
									enabled = item.enabled) {
								item.iconVector?.let {
									Icon(
											it,
											contentDescription = item.title,
											modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
									)
									Spacer(modifier = Modifier.width(dimensionResource(R.dimen.icon_text_gap)))
								}
								item.title?.let {
									Text(it)
								}
							}
						}
					}
				}
				section.footer?.let {
					Column(
							modifier = Modifier
								.fillMaxWidth()
								.padding(
										horizontal = dimensionResource(R.dimen.horizontal_padding),
										vertical = dimensionResource(R.dimen.vertical_padding)
								), content = it
					)
				}
			}
		}
	}
}

@Composable
fun KeyValueRow(row: RowData, orientation: RowOrientation = RowOrientation.Horizontal) {
	val coroutineScope = rememberCoroutineScope()
	val clipboard = LocalClipboard.current
	val modifier = Modifier
		.fillMaxWidth()
		.clickable {
			if (row.onClick != null) {
				row.onClick?.invoke()
			} else {
				coroutineScope.launch {
					clipboard.setClipEntry(ClipData.newPlainText(row.key, row.value).toClipEntry())
				}
			}
		}
		.padding(
				horizontal = dimensionResource(R.dimen.horizontal_padding),
				vertical = dimensionResource(R.dimen.vertical_padding)
		)
	if (orientation == RowOrientation.Horizontal) {
		SelectionContainer {
			Row(
					modifier = modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.SpaceBetween,
					verticalAlignment = Alignment.CenterVertically
			) {
				row.key?.let {
					Text(
							text = it,
							style = MaterialTheme.typography.bodyLarge,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							modifier = Modifier.weight(1f, fill = false)
					)
				}

				if (row.value != null && row.key != null) {
					Spacer(
							modifier = Modifier.width(
									dimensionResource(R.dimen.horizontal_margin)
							)
					)
				}

				row.value?.let {
					Text(
							text = it,
							style = MaterialTheme.typography.bodyLarge,
							textAlign = TextAlign.End,
							color = MaterialTheme.colorScheme.primary,
							modifier = Modifier.weight(1.2f, fill = false)
					)
				}
			}
		}
	} else {
		SelectionContainer {
			Column(modifier = modifier) {
				Text(
						text = row.key ?: "",
						style = MaterialTheme.typography.bodyLarge,
						color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				if (row.value != null && row.key != null) Spacer(
						modifier = Modifier.height(
								dimensionResource(R.dimen.vertical_margin)
						)
				)
				Text(
						text = row.value ?: "",
						style = MaterialTheme.typography.bodyLarge,
						color = MaterialTheme.colorScheme.primary,
						modifier = Modifier.fillMaxWidth()
				)
			}
		}
	}
}

/** 列表剩余不可见项不超过该数量时提前请求下一页。 */
internal const val LOAD_MORE_REMAINING_ITEMS = 3

/**
 * 判断懒加载列表是否已滚到需要请求下一页的位置：
 * 当最后一个可见项之后剩余的不可见项数量 `<= remainingThreshold`（默认 3）时返回 true。
 */
internal fun shouldLoadMore(
	totalItemsCount: Int,
	lastVisibleIndex: Int?,
	remainingThreshold: Int = LOAD_MORE_REMAINING_ITEMS,
): Boolean {
	if (totalItemsCount <= 0 || lastVisibleIndex == null) return false
	return (totalItemsCount - 1 - lastVisibleIndex) <= remainingThreshold
}

@Composable
fun StaggerScreen(
	modifier: Modifier = Modifier,
	sections: SnapshotStateList<SectionData> = mutableStateListOf(),
	isHideNull: Boolean = false,
	isNestedEnabled: Boolean = true,
	isRefreshing: Boolean = false,
	onRefresh: (() -> Unit)? = null,
	onScrollBottom: (() -> Unit)? = null,
	onScrollTopChanged: ((Boolean) -> Unit)? = null,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val state = rememberLazyStaggeredGridState()
	val isTop =
		remember { derivedStateOf { state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0 } }

	LaunchedEffect(isTop.value) {
		onScrollTopChanged?.invoke(isTop.value)
	}
	val shouldTriggerLoadMore = remember {
		derivedStateOf {
			val info = state.layoutInfo
			shouldLoadMore(info.totalItemsCount, info.visibleItemsInfo.lastOrNull()?.index)
		}
	}
	LaunchedEffect(shouldTriggerLoadMore.value, sections.size) {
		if (shouldTriggerLoadMore.value && sections.isNotEmpty()) {
			onScrollBottom?.invoke()
		}
	}
	val nestedScrollConnection = rememberNestedScrollInteropConnection()
	if (!isNestedEnabled) {
		FlowRow(
				modifier = modifier
					.fillMaxWidth()
					.padding(
							dimensionResource(R.dimen.horizontal_padding),
							dimensionResource(R.dimen.vertical_padding)
					),
				verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin))
		) {
			sections.forEach { section ->
				SectionCard(section, isHideNull = isHideNull)
			}
		}
		return
	}

	val margin = dimensionResource(R.dimen.horizontal_margin)
	val gap = dimensionResource(R.dimen.horizontal_gap)
	val bottomOverlay = LocalBottomOverlayPadding.current
	val density = LocalDensity.current
	val minColumnWidth = 280.dp
	BoxWithConstraints(modifier = modifier.fillMaxSize()) {
		val maxColumns = remember(constraints.maxWidth, constraints.hasBoundedWidth, margin, gap, density) {
			if (!constraints.hasBoundedWidth) {
				1
			} else {
				with(density) {
					val availablePx = constraints.maxWidth - margin.roundToPx() * 2
					val gapPx = gap.roundToPx()
					val minWidthPx = minColumnWidth.roundToPx()
					((availablePx + gapPx) / (minWidthPx + gapPx)).coerceAtLeast(1)
				}
			}
		}
		val columns = minOf(maxColumns, sections.size.coerceAtLeast(1))
		val gridContent: @Composable () -> Unit = {
			DesignFastScrollBarBox(
				state = state,
						trackPadding = PaddingValues(top = 4.dp, bottom = bottomOverlay + 4.dp),
				modifier = Modifier.fillMaxSize(),
			) { scrollBarModifier ->
				LazyVerticalStaggeredGrid(
					state = state,
					columns = StaggeredGridCells.Fixed(columns),
					modifier = Modifier
						.fillMaxSize()
						.then(scrollBarModifier)
						.nestedScroll(nestedScrollConnection),
					contentPadding = PaddingValues(
						start = margin,
						top = margin,
						end = margin,
						bottom = margin + bottomOverlay,
					),
					verticalItemSpacing = dimensionResource(R.dimen.vertical_margin),
					horizontalArrangement = Arrangement.spacedBy(gap),
				) {
					itemsIndexed(sections) { _, section ->
						SectionCard(
							section,
							isHideNull = isHideNull,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope,
						)
					}
				}
			}
		}
		if (onRefresh != null) {
			DesignPullToRefresh(
				isRefreshing = isRefreshing,
				onRefresh = onRefresh,
				modifier = Modifier.fillMaxSize(),
				content = gridContent,
			)
		} else {
			gridContent()
		}
	}
}

fun List<SectionData>.toMarkdown(): String {
	val markdown = StringBuilder()
	var keys: List<String?> = emptyList()
	forEachIndexed { i, section ->
		val sectionKeys = section.rows.map { it.key }
		if (keys.isEmpty() || !sectionKeys.containsAll(keys)) {
			keys = sectionKeys
			markdown.append("\n").append("序号 | ")
				.append(keys.joinToString(" | ") { it?.trim() ?: "" }).append("\n")
				.append("--- | ".repeat(keys.size + 1)).append("\n")
		}
		markdown.append(i + 1).append(" | ").append(section.rows.map { it.value }
			.joinToString(" | ") { it?.trim()?.replace("\n", "<br>")?.replace("\r", "") ?: "" })
			.append(" |\n")
	}
	return "$markdown"
}

fun List<SectionData>.toHtml(): String {
	val html = StringBuilder()
	html.append("<table border=\"1\" style=\"border-collapse: collapse; width: 100%;\">")
	var keys: List<String?> = emptyList()

	forEachIndexed { i, section ->
		val sectionKeys = section.rows.map { it.key }
		if (keys.isEmpty() || !sectionKeys.containsAll(keys)) {
			keys = sectionKeys
			html.append("<tr><th>序号</th>")
			keys.forEach { key ->
				html.append("<th>").append(key?.trim() ?: "").append("</th>")
			}
			html.append("</tr>")
		}
		html.append("<tr><td align=\"center\">").append(i + 1).append("</td>")
		section.rows.forEach { row ->
			html.append("<td>").append(row.value?.trim() ?: "").append("</td>")
		}
		html.append("</tr>")
	}
	html.append("</table>")
	return "$html"
}