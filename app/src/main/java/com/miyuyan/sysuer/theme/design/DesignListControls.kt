package com.miyuyan.sysuer.theme.design

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import top.yukonga.miuix.kmp.basic.ScrollBarColors
import top.yukonga.miuix.kmp.basic.ScrollBarDefaults
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
import io.github.suqi8.coui.kmp.basic.PullToRefresh as CouiPullToRefresh
import io.github.suqi8.coui.kmp.basic.ScrollBarAdapter as CouiScrollBarAdapter
import io.github.suqi8.coui.kmp.basic.ScrollBarDefaults as CouiScrollBarDefaults
import io.github.suqi8.coui.kmp.basic.VerticalScrollBar as CouiVerticalScrollBar
import io.github.suqi8.coui.kmp.basic.rememberScrollBarAdapter as rememberCouiScrollBarAdapter
import io.github.suqi8.coui.kmp.interfaces.ExperimentalScrollBarApi as ExperimentalCouiScrollBarApi
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh

/**
 * 三风格统一的交互式快速滚动条容器：
 * - COUI：使用 `io.github.suqi8.coui.kmp` 自带的 [CouiVerticalScrollBar]（`COUIScrollBar`），
 *   并通过适配器兼容 [LazyStaggeredGridState]。
 * - Miuix / Material 3：使用 [designFastScrollBar] 修饰符（基于 Miuix `verticalScrollBar`）。
 */
@OptIn(ExperimentalCouiScrollBarApi::class)
@Composable
fun DesignFastScrollBarBox(
	state: ScrollableState,
	modifier: Modifier = Modifier,
	trackPadding: PaddingValues = PaddingValues(0.dp),
	endPadding: Dp = 2.dp,
	thumbWidth: Dp = 4.dp,
	isFadeEnabled: Boolean = true,
	interactive: Boolean = true,
	content: @Composable (scrollBarModifier: Modifier) -> Unit,
) {
	if (LocalUiStyle.current == UiStyle.COUI) {
		val adapter = rememberCouiAdapterFor(state)
		Box(modifier = modifier) {
			content(Modifier)
			if (adapter != null) {
				CouiVerticalScrollBar(
					adapter = adapter,
					modifier = Modifier.matchParentSize(),
					trackPadding = trackPadding,
					colors = CouiScrollBarDefaults.scrollBarColors(),
				)
			}
		}
	} else {
		Box(modifier = modifier) {
			content(
				Modifier.designFastScrollBar(
					state = state,
					trackPadding = trackPadding,
					endPadding = endPadding,
					thumbWidth = thumbWidth,
					isFadeEnabled = isFadeEnabled,
					interactive = interactive,
				),
			)
		}
	}
}

@OptIn(ExperimentalCouiScrollBarApi::class)
@Composable
private fun rememberCouiAdapterFor(state: ScrollableState): CouiScrollBarAdapter? =
	when (state) {
		is ScrollState -> rememberCouiScrollBarAdapter(state)
		is LazyListState -> rememberCouiScrollBarAdapter(state)
		is LazyGridState -> rememberCouiScrollBarAdapter(state)
		is LazyStaggeredGridState -> remember(state) { LazyStaggeredGridCouiScrollBarAdapter(state) }
		else -> null
	}

@OptIn(ExperimentalCouiScrollBarApi::class)
private class LazyStaggeredGridCouiScrollBarAdapter(
	private val scrollState: LazyStaggeredGridState,
) : CouiScrollBarAdapter {

	private val isVertical: Boolean
		get() = scrollState.layoutInfo.orientation == Orientation.Vertical

	private val lineSpacing: Int
		get() = scrollState.layoutInfo.mainAxisItemSpacing

	private fun laneCount(): Int {
		val items = scrollState.layoutInfo.visibleItemsInfo
		if (items.isEmpty()) return 1
		return (items.maxOf { it.lane } + 1).coerceAtLeast(1)
	}

	private fun averageItemSize(): Double {
		val items = scrollState.layoutInfo.visibleItemsInfo
		if (items.isEmpty()) return 0.0
		val first = items.first()
		val last = items.last()
		val firstOffset = if (isVertical) first.offset.y else first.offset.x
		val lastEnd = if (isVertical) last.offset.y + last.size.height else last.offset.x + last.size.width
		val lanes = laneCount()
		val lineCount = ((last.index - first.index) / lanes + 1).coerceAtLeast(1)
		return ((lastEnd - firstOffset - (lineCount - 1) * lineSpacing).toDouble() / lineCount)
			.coerceAtLeast(1.0)
	}

	override val viewportSize: Double
		get() = with(scrollState.layoutInfo) {
			if (orientation == Orientation.Vertical) viewportSize.height else viewportSize.width
		}.toDouble()

	override val contentSize: Double
		get() {
			val total = scrollState.layoutInfo.totalItemsCount
			if (total == 0) return 0.0
			val lanes = laneCount()
			val totalLines = (total + lanes - 1) / lanes
			val padding = with(scrollState.layoutInfo) {
				beforeContentPadding + afterContentPadding
			}
			return averageItemSize() * totalLines + lineSpacing * (totalLines - 1).coerceAtLeast(0) + padding
		}

	override val scrollOffset: Double
		get() {
			val first = scrollState.layoutInfo.visibleItemsInfo.firstOrNull() ?: return 0.0
			val lanes = laneCount()
			val lineIndex = first.index / lanes
			val offset = if (isVertical) first.offset.y else first.offset.x
			return (lineIndex * (averageItemSize() + lineSpacing) - offset).coerceAtLeast(0.0)
		}

	override suspend fun scrollTo(scrollOffset: Double) {
		val distance = scrollOffset - this.scrollOffset
		if (abs(distance) <= viewportSize) {
			scrollState.scrollBy(distance.toFloat())
		} else {
			val maxOffset = (contentSize - viewportSize).coerceAtLeast(0.0)
			val target = scrollOffset.coerceIn(0.0, maxOffset)
			val avgWithSpacing = averageItemSize() + lineSpacing
			if (avgWithSpacing <= 0.0) return
			val lanes = laneCount()
			val lineIndex = (target / avgWithSpacing).toInt()
			val itemIndex = (lineIndex * lanes).coerceIn(0, (scrollState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
			val itemOffset = (target - lineIndex * avgWithSpacing).toInt().coerceAtLeast(0)
			scrollState.scrollToItem(itemIndex, itemOffset)
		}
	}
}

/**
 * Miuix / Material 3 快速滚动条修饰符（底层基于 Miuix `verticalScrollBar`）。
 * 如需在 COUI 风格下使用原生 `COUIScrollBar`，请优先使用 [DesignFastScrollBarBox]。
 */
@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun Modifier.designFastScrollBar(
	state: ScrollableState,
	trackPadding: PaddingValues = PaddingValues(0.dp),
	endPadding: Dp = 2.dp,
	thumbWidth: Dp = 4.dp,
	isFadeEnabled: Boolean = true,
	interactive: Boolean = true,
): Modifier {
	val thumbColor = when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.48f)
		else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
	}
	val colors = remember(thumbColor) {
		ScrollBarColors(
			thumbColor = thumbColor,
			trackColor = Color.Transparent,
		)
	}
	return this.verticalScrollBar(
		state = state,
		trackPadding = trackPadding,
		colors = colors,
		thumbWidth = thumbWidth,
		cornerRadius = Dp.Unspecified,
		thumbMinLength = ScrollBarDefaults.ThumbMinLength,
		endPadding = endPadding,
		isFadeEnabled = isFadeEnabled,
		interactive = interactive,
	)
}

/**
 * 三风格统一的下拉刷新容器：
 * - Miuix：使用原生 [MiuixPullToRefresh]。
 * - COUI：使用自带 [CouiPullToRefresh]。
 * - Material 3：使用原生 [PullToRefreshBox]。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignPullToRefresh(
	isRefreshing: Boolean,
	onRefresh: () -> Unit,
	modifier: Modifier = Modifier,
	content: @Composable () -> Unit,
) {
	val pullingText = stringResource(R.string.pull_to_refresh_pulling)
	val releaseText = stringResource(R.string.pull_to_refresh_release)
	val refreshingText = stringResource(R.string.pull_to_refresh_refreshing)
	val completeText = stringResource(R.string.pull_to_refresh_complete)
	val refreshTexts = remember(pullingText, releaseText, refreshingText, completeText) {
		listOf(pullingText, releaseText, refreshingText, completeText)
	}

	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			MiuixPullToRefresh(
				isRefreshing = isRefreshing,
				onRefresh = onRefresh,
				modifier = modifier,
				refreshTexts = refreshTexts,
				content = content,
			)
		}

		UiStyle.COUI -> {
			CouiPullToRefresh(
				isRefreshing = isRefreshing,
				onRefresh = onRefresh,
				modifier = modifier,
				refreshTexts = refreshTexts,
				content = content,
			)
		}

		else -> {
			PullToRefreshBox(
				isRefreshing = isRefreshing,
				onRefresh = onRefresh,
				modifier = modifier,
			) {
				content()
			}
		}
	}
}
