package com.miyuyan.sysuer.nav

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneExpansionAnchor
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.miyuyan.sysuer.R

private val FullScreenListAnchor = PaneExpansionAnchor.Proportion(1f)
private val DefaultSplitAnchor = PaneExpansionAnchor.Proportion(0.4f)
private val DefaultPaneAnchors = listOf(
	PaneExpansionAnchor.Proportion(0f),
	PaneExpansionAnchor.Proportion(0.3f),
	DefaultSplitAnchor,
	PaneExpansionAnchor.Proportion(0.5f),
	PaneExpansionAnchor.Proportion(0.6f),
	PaneExpansionAnchor.Proportion(0.7f),
	FullScreenListAnchor,
)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun <T : Any> rememberSysuerListDetailSceneStrategy(
	stackSize: Int = 1,
): ListDetailSceneStrategy<T> {
	val hasDetail = stackSize > 1
	val paneExpansionState = rememberPaneExpansionState(
		anchors = DefaultPaneAnchors,
		initialAnchoredIndex = if (hasDetail) 2 else DefaultPaneAnchors.lastIndex,
	)
	var lastHasDetail by rememberSaveable { mutableStateOf(hasDetail) }
	var lastStackSize by rememberSaveable { mutableIntStateOf(stackSize) }
	LaunchedEffect(stackSize) {
		val pushedNewScreen = stackSize > lastStackSize
		val shouldExpand = (hasDetail && !lastHasDetail) ||
			(hasDetail && pushedNewScreen && paneExpansionState.currentAnchor == FullScreenListAnchor)
		val shouldCollapse = !hasDetail && lastHasDetail
		lastHasDetail = hasDetail
		lastStackSize = stackSize
		when {
			shouldExpand -> paneExpansionState.animateTo(DefaultSplitAnchor)
			shouldCollapse -> paneExpansionState.animateTo(FullScreenListAnchor)
		}
	}
	return rememberListDetailSceneStrategy(
		backNavigationBehavior = BackNavigationBehavior.PopLatest,
		paneExpansionState = paneExpansionState,
		paneExpansionDragHandle = { state ->
			val interactionSource = remember { MutableInteractionSource() }
			VerticalDragHandle(
				modifier = Modifier.paneExpansionDraggable(
					state = state,
					minTouchTargetSize = LocalMinimumInteractiveComponentSize.current,
					interactionSource = interactionSource,
				),
				interactionSource = interactionSource,
			)
		},
	)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun <T : Any> SysuerNavDisplay(
	backStack: List<T>,
	sceneStrategies: List<SceneStrategy<T>> = listOf(
		rememberSysuerListDetailSceneStrategy(stackSize = backStack.size),
	),
	entryProvider: (key: T) -> NavEntry<T>,
) {
	NavDisplay(
			backStack = backStack,
			entryDecorators = listOf(
					rememberSaveableStateHolderNavEntryDecorator(),
					rememberViewModelStoreNavEntryDecorator(),
			),
			sceneStrategies = sceneStrategies,
			predictivePopTransitionSpec = {
				fadeIn() togetherWith fadeOut()
			},
			entryProvider = entryProvider,
	)
}

/**
 * 宽屏 / 横屏双栏布局下，尚未选中详情项时右侧详情面板的占位视图。
 */
@Composable
fun DetailPanePlaceholder(
	modifier: Modifier = Modifier,
	title: String = stringResource(R.string.app_name),
) {
	Column(
			modifier = modifier
				.fillMaxSize()
				.padding(24.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
	) {
		Icon(
				imageVector = Icons.Rounded.Dashboard,
				contentDescription = null,
				modifier = Modifier.size(48.dp),
				tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
		)
		Text(
				text = title,
				style = MaterialTheme.typography.titleMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				textAlign = TextAlign.Center,
		)
	}
}
