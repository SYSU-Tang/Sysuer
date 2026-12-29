package com.miyuyan.sysuer.home

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Shortcut
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Output
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ChipColors
import androidx.compose.material3.ChipElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.navigation3.runtime.NavKey
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.MainActivity
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.SysuerJson
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.DesignHorizontalDivider
import com.miyuyan.sysuer.theme.design.DesignIndexBar
import com.miyuyan.sysuer.theme.design.DesignSheetAction
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.reflect.full.primaryConstructor
import kotlin.time.Duration.Companion.milliseconds
import io.github.suqi8.coui.kmp.basic.Card as CouiCard
import io.github.suqi8.coui.kmp.basic.CardDefaults as CouiCardDefaults
import io.github.suqi8.coui.kmp.basic.ChipGroup as CouiChipGroup
import io.github.suqi8.coui.kmp.basic.ExpandableGroupArrow as CouiExpandableGroupArrow
import io.github.suqi8.coui.kmp.basic.ExpandableGroupContent as CouiExpandableGroupContent
import io.github.suqi8.coui.kmp.basic.SmallTitle as CouiSmallTitle
import io.github.suqi8.coui.kmp.basic.SmallTitleDefaults as CouiSmallTitleDefaults
import io.github.suqi8.coui.kmp.basic.TagView as CouiTagView
import io.github.suqi8.coui.kmp.basic.TagViewDefaults as CouiTagViewDefaults
import io.github.suqi8.coui.kmp.basic.Text as CouiText
import io.github.suqi8.coui.kmp.utils.PressFeedbackType as CouiPressFeedbackType
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.SmallTitleDefaults as MiuixSmallTitleDefaults
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassCard as MiuixGlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults as MiuixGlassCardDefaults
import top.yukonga.miuix.kmp.utils.PressFeedbackType as MiuixPressFeedbackType

@Composable
internal fun ServiceScreen(
	homeViewModel: HomeViewModel,
	serviceViewModel: ServiceViewModel,
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val context = LocalContext.current
	val config = remember(context) { ContextUtil(context) }
	DisposableEffect(config) {
		onDispose { config.dispose() }
	}
	var showActionItem by remember { mutableStateOf<ServiceConfig?>(null) }
	var showOrderDialog by rememberSaveable { mutableStateOf(false) }
	val collection = serviceViewModel.collection
	val serviceData = serviceViewModel.serviceData
	val alphabetData = serviceViewModel.alphabetData
	val sortMode = serviceViewModel.sortMode
	val layoutMode = serviceViewModel.layoutMode
	val activeGroups = if (sortMode == ServiceSortMode.ALPHABET) alphabetData else serviceData
	val listState = rememberLazyListState()
	val coroutineScope = rememberCoroutineScope()

	// 使用 derivedStateOf 响应 SnapshotStateList 内容变化，并保证收藏区优先参与共享元素过渡、不与分组区重 key
	val uniqueCollectionKeys by remember {
		derivedStateOf {
			val counts = mutableMapOf<String, Int>()
			collection.forEach { item ->
				item.route?.takeIf { it.isNotBlank() }?.let { counts.merge(it, 1, Int::plus) }
			}
			counts.filterValues { it == 1 }.keys
		}
	}
	val uniqueGroupKeys by remember(sortMode) {
		derivedStateOf {
			val collectedSet = collection.mapNotNull { it.route?.takeIf(String::isNotBlank) }.toSet()
			val counts = mutableMapOf<String, Int>()
			activeGroups.flatMap { it.second }.forEach { item ->
				item.route?.takeIf { it.isNotBlank() }?.let { counts.merge(it, 1, Int::plus) }
			}
			counts.filter { [key, count] -> count == 1 && key !in collectedSet }.keys
		}
	}

	LaunchedEffect(Unit) {
		serviceViewModel.loadServiceData()
		serviceViewModel.loadCollection()
	}
	LaunchedEffect(Unit) {
		homeViewModel.updateServiceCollection.collect {
			serviceViewModel.loadCollection(force = true)
		}
	}
	ServiceActionDialog(
			item = showActionItem,
			onDismiss = { showActionItem = null },
			onShowOrder = { _ -> showActionItem = null; showOrderDialog = true },
			serviceViewModel = serviceViewModel,
			homeViewModel = homeViewModel,
			config = config,
			backStack = backStack,
	)

	ServiceOrderDialog(
			show = showOrderDialog,
			onDismiss = { showOrderDialog = false },
			serviceViewModel = serviceViewModel,
	)
	val nestedScrollConnection = rememberNestedScrollInteropConnection()

	val bottomOverlay = LocalBottomOverlayPadding.current
	val hasCollection = collection.isNotEmpty()
	// LazyColumn 索引：若存在收藏，0 为收藏；其余分组从 headerOffset 开始
	val headerOffset = if (hasCollection) 1 else 0
	val categoryKeys = remember(serviceData.size, serviceData.map { it.first }) {
		ServiceIndexHelper.categoryIndexKeys(serviceData)
	}
	val indexKeys = if (sortMode == ServiceSortMode.ALPHABET) {
		ServiceIndexHelper.ALPHABET_KEYS
	} else {
		categoryKeys
	}
	val availableIndexKeys: Set<String>? = if (sortMode == ServiceSortMode.ALPHABET) {
		remember(alphabetData.size, alphabetData.map { it.first }, hasCollection) {
			buildSet {
				if (hasCollection) add(ServiceIndexHelper.COLLECT_KEY)
				alphabetData.forEach { add(it.first) }
			}
		}
	} else {
		null
	}
	val selectedIndexKey by remember(sortMode, hasCollection, categoryKeys, alphabetData.size) {
		derivedStateOf {
			val first = listState.firstVisibleItemIndex
			if (hasCollection && first == 0) {
				ServiceIndexHelper.COLLECT_KEY
			} else {
				val groupIdx = (first - headerOffset).coerceAtLeast(0)
				if (sortMode == ServiceSortMode.ALPHABET) {
					alphabetData.getOrNull(groupIdx)?.first
				} else {
					categoryKeys.getOrNull(groupIdx)
				}
			}
		}
	}

	// 切换排序方式时回到列表顶部
	LaunchedEffect(sortMode) {
		listState.scrollToItem(0)
	}

	// 仅在滚动、触摸拖动或焦点落在滑动条上时显示快速滑动条，闲置后自动淡出
	var isIndexBarInteracting by remember { mutableStateOf(false) }
	var isIndexBarFocused by remember { mutableStateOf(false) }
	var showIndexBar by remember { mutableStateOf(false) }
	val isScrolling = listState.isScrollInProgress
	LaunchedEffect(isScrolling, isIndexBarInteracting, isIndexBarFocused) {
		if (isScrolling || isIndexBarInteracting || isIndexBarFocused) {
			showIndexBar = true
		} else if (showIndexBar) {
			delay(1600.milliseconds)
			showIndexBar = false
		}
	}

	Box(modifier = Modifier.fillMaxSize()) {
		LazyColumn(
				state = listState,
				modifier = Modifier
					.fillMaxSize()
					.nestedScroll(nestedScrollConnection),
				contentPadding = PaddingValues(bottom = bottomOverlay),
				verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin)),
		) {
			if (hasCollection) {
				item(key = "collection") {
					ServiceBox(
							title = stringResource(R.string.collect),
							items = serviceViewModel.collection,
							uniqueKeys = uniqueCollectionKeys,
							layoutMode = layoutMode,
							isCollection = true,
							onItemClick = {
								navigateToServiceItem(
										context, backStack, it, homeViewModel.actionMap
								)
							},
							onItemLongClick = { showActionItem = it },
							onTitleClick = { showOrderDialog = true },
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope,
					)
				}
			}

			items(activeGroups, key = { "${sortMode.name}_${it.first}" }) { [name, items] ->
				var expanded by rememberSaveable(sortMode, name) { mutableStateOf(true) }
				ServiceBox(
						title = name,
						items = items,
						uniqueKeys = uniqueGroupKeys,
						layoutMode = layoutMode,
						onItemClick = {
							navigateToServiceItem(
									context, backStack, it, homeViewModel.actionMap
							)
						},
						expanded = expanded,
						onTitleClick = { expanded = !expanded },
						onItemLongClick = { showActionItem = it },
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				)
			}
		}

		AnimatedVisibility(
			visible = showIndexBar,
			enter = fadeIn() + slideInHorizontally { it / 2 },
			exit = fadeOut() + slideOutHorizontally { it / 2 },
			modifier = Modifier
				.align(Alignment.CenterEnd)
				.padding(top = 8.dp, bottom = bottomOverlay + 8.dp),
		) {
			DesignIndexBar(
				keys = indexKeys,
				selectedKey = selectedIndexKey,
				availableKeys = availableIndexKeys,
				showCollectKey = hasCollection,
				collectKey = ServiceIndexHelper.COLLECT_KEY,
				onInteractionChange = { isIndexBarInteracting = it },
				modifier = Modifier.onFocusChanged { isIndexBarFocused = it.hasFocus },
				onKeySelected = { key ->
					val targetIndex = when {
						key == ServiceIndexHelper.COLLECT_KEY && hasCollection -> 0
						sortMode == ServiceSortMode.ALPHABET -> {
							val idx = alphabetData.indexOfFirst { it.first == key }
							if (idx >= 0) headerOffset + idx else null
						}
						else -> {
							val idx = categoryKeys.indexOf(key)
							if (idx >= 0) headerOffset + idx else null
						}
					}
					if (targetIndex != null) {
						coroutineScope.launch { listState.scrollToItem(targetIndex) }
					}
				},
			)
		}
	}
}

fun navigateToServiceItem(
	context: Context,
	backStack: MutableList<NavKey>,
	item: ServiceConfig,
	actionMap: MutableMap<in Int, (Context) -> Unit>
) {
	if (!item.route.isNullOrBlank()) {
		runCatching {
			val kClass = Class.forName("${context.packageName}.nav.${item.route}").kotlin
			kClass.objectInstance as? NavKey
				?: kClass.primaryConstructor?.callBy(emptyMap()) as? NavKey
		}.getOrNull()?.let {
			backStack.add(it)
			return
		}
	}
	getServiceItemIntent(context, item, null)?.let {
		(context as FragmentActivity).startActivity(
				it, ActivityOptionsCompat.makeSceneTransitionAnimation(context).toBundle()
		)
		return
	}
	if (!item.url.isNullOrBlank()) {
		backStack.add(Browser(item.url, item.name))
		return
	}
	if (actionMap.containsKey(item.id)) actionMap[item.id]?.invoke(context) ?: ContextUtil
		.getInstance(context).toast(R.string.activity_not_found)

}

private fun getServiceItemIntent(context: Context, item: ServiceConfig, intent: Intent?): Intent? {
	return when {
		!item.activity.isNullOrBlank() -> {
			try {
				Intent(context, Class.forName(context.packageName + item.activity)).takeIf {
					it.resolveActivity(context.packageManager) != null
				} ?: intent
			} catch (_: Exception) {
				intent
			}
		}

		else -> intent
	}
}

@Composable
private fun ServiceBox(
	title: String,
	items: List<ServiceConfig>,
	expanded: Boolean = true,
	uniqueKeys: Set<String>,
	layoutMode: ServiceLayoutMode = ServiceLayoutMode.AUTO,
	isCollection: Boolean = false,
	onItemClick: (ServiceConfig) -> Unit,
	onItemLongClick: (ServiceConfig) -> Unit,
	onTitleClick: (() -> Unit) = {},
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val uiStyle = LocalUiStyle.current
	val isMiuixGlass = uiStyle == UiStyle.MIUIX && LocalMiuixGlassEnabled.current
	val effectiveLayout = when (layoutMode) {
		ServiceLayoutMode.AUTO -> if (uiStyle == UiStyle.MIUIX && !isMiuixGlass) {
			ServiceLayoutMode.TWO_COLUMN
		} else {
			ServiceLayoutMode.FLOW
		}
		else -> layoutMode
	}
	val sharedFor: @Composable (ServiceConfig) -> Modifier = { item ->
		Modifier.serviceSharedBounds(item, uniqueKeys, sharedTransitionScope, animatedVisibilityScope)
	}

	when {
		isMiuixGlass -> MiuixGlassServiceBox(
			title = title,
			items = items,
			expanded = expanded,
			layout = effectiveLayout,
			isCollection = isCollection,
			sharedFor = sharedFor,
			onItemClick = onItemClick,
			onItemLongClick = onItemLongClick,
			onTitleClick = onTitleClick,
		)

		uiStyle == UiStyle.MIUIX -> MiuixServiceBox(
			title = title,
			items = items,
			expanded = expanded,
			layout = effectiveLayout,
			isCollection = isCollection,
			sharedFor = sharedFor,
			onItemClick = onItemClick,
			onItemLongClick = onItemLongClick,
			onTitleClick = onTitleClick,
		)

		uiStyle == UiStyle.COUI && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> CouiServiceBox(
			title = title,
			items = items,
			expanded = expanded,
			layout = effectiveLayout,
			isCollection = isCollection,
			sharedFor = sharedFor,
			onItemClick = onItemClick,
			onItemLongClick = onItemLongClick,
			onTitleClick = onTitleClick,
		)

		else -> MaterialServiceBox(
			title = title,
			items = items,
			expanded = expanded,
			layout = effectiveLayout,
			isCollection = isCollection,
			sharedFor = sharedFor,
			onItemClick = onItemClick,
			onItemLongClick = onItemLongClick,
			onTitleClick = onTitleClick,
		)
	}
	Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun Modifier.serviceSharedBounds(
	item: ServiceConfig,
	uniqueKeys: Set<String>,
	sharedTransitionScope: SharedTransitionScope?,
	animatedVisibilityScope: AnimatedVisibilityScope?,
): Modifier {
	val key = item.route?.takeIf { it.isNotBlank() }
	// key 全局唯一才参与共享过渡；同 key 的多个项会使过渡错乱
	return if (LocalSharedTransitionEnabled.current &&
		sharedTransitionScope != null &&
		animatedVisibilityScope != null &&
		key != null &&
		key in uniqueKeys
	) {
		with(sharedTransitionScope) {
			this@serviceSharedBounds.sharedBounds(
				sharedContentState = rememberSharedContentState(key = key),
				animatedVisibilityScope = animatedVisibilityScope,
			)
		}
	} else {
		this
	}
}

private fun ServiceConfig.isWebOnly(): Boolean =
	route.isNullOrBlank() && activity.isNullOrBlank()

/** Material 3：表达感分组卡片，支持流体 / 双栏 / 网格 / 列表 */
@Composable
private fun MaterialServiceBox(
	title: String,
	items: List<ServiceConfig>,
	expanded: Boolean,
	layout: ServiceLayoutMode,
	isCollection: Boolean,
	sharedFor: @Composable (ServiceConfig) -> Modifier,
	onItemClick: (ServiceConfig) -> Unit,
	onItemLongClick: (ServiceConfig) -> Unit,
	onTitleClick: () -> Unit,
) {
	val arrowRotation by animateFloatAsState(
		targetValue = if (expanded) 0f else -90f,
		label = "m3ServiceExpand",
	)
	val hMargin = dimensionResource(R.dimen.horizontal_margin)
	val vMargin = dimensionResource(R.dimen.vertical_margin)
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onTitleClick)
			.padding(horizontal = hMargin, vertical = vMargin),
	) {
		Text(
			text = title,
			style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
			color = MaterialTheme.colorScheme.primary,
			modifier = Modifier.weight(1f),
		)
		Text(
			text = "${items.size}",
			style = MaterialTheme.typography.labelMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			modifier = Modifier.padding(end = 4.dp),
		)
		Icon(
			imageVector = if (isCollection) Icons.Rounded.SwapVert else Icons.Rounded.KeyboardArrowDown,
			contentDescription = null,
			tint = MaterialTheme.colorScheme.primary,
			modifier = Modifier
				.size(20.dp)
				.graphicsLayer { if (!isCollection) rotationZ = arrowRotation },
		)
	}
	AnimatedVisibility(
		visible = expanded,
		enter = expandVertically() + fadeIn(),
		exit = shrinkVertically() + fadeOut(),
	) {
		ElevatedCard(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = hMargin),
			shape = MaterialTheme.shapes.large,
			colors = CardDefaults.elevatedCardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
			),
		) {
			when (layout) {
				ServiceLayoutMode.FLOW, ServiceLayoutMode.AUTO -> FlowRow(
					modifier = Modifier
						.fillMaxWidth()
						.padding(
							horizontal = dimensionResource(R.dimen.horizontal_padding),
							vertical = dimensionResource(R.dimen.vertical_padding),
						),
					horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_gap)),
					verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin)),
				) {
					items.forEach { item ->
						val webOnly = item.isWebOnly()
						LongClickableElevatedAssistChip(
							modifier = sharedFor(item),
							onClick = { onItemClick(item) },
							onLongClick = { onItemLongClick(item) },
							label = item.name,
							leadingIcon = if (webOnly) {
								{
									Icon(
										imageVector = Icons.Rounded.Link,
										contentDescription = null,
										modifier = Modifier.size(16.dp),
										tint = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
							} else null,
							colors = if (webOnly) AssistChipDefaults.elevatedAssistChipColors(
								containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
								labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
							) else AssistChipDefaults.elevatedAssistChipColors(),
						)
					}
				}

				ServiceLayoutMode.TWO_COLUMN -> Column(
					modifier = Modifier
						.fillMaxWidth()
						.padding(12.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					items.chunked(2).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val label = item.name.orEmpty()
								Surface(
									shape = MaterialTheme.shapes.medium,
									color = if (webOnly) MaterialTheme.colorScheme.surfaceContainerHigh
									else MaterialTheme.colorScheme.surfaceContainerLowest,
									modifier = sharedFor(item)
										.weight(1f)
										.combinedClickable(
											role = Role.Button,
											onClick = { onItemClick(item) },
											onLongClick = { onItemLongClick(item) },
										),
								) {
									ServiceTwoColContent(
										label = label,
										webOnly = webOnly,
										badgeBg = if (webOnly) MaterialTheme.colorScheme.surfaceContainerHighest
										else MaterialTheme.colorScheme.primaryContainer,
										badgeFg = if (webOnly) MaterialTheme.colorScheme.onSurfaceVariant
										else MaterialTheme.colorScheme.onPrimaryContainer,
										textColor = if (webOnly) MaterialTheme.colorScheme.onSurfaceVariant
										else MaterialTheme.colorScheme.onSurface,
									)
								}
							}
							if (rowItems.size == 1) Spacer(Modifier.weight(1f))
						}
					}
				}

				ServiceLayoutMode.GRID -> Column(
					modifier = Modifier
						.fillMaxWidth()
						.padding(12.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					items.chunked(3).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val label = item.name.orEmpty()
								Surface(
									shape = MaterialTheme.shapes.medium,
									color = if (webOnly) MaterialTheme.colorScheme.surfaceContainerHigh
									else MaterialTheme.colorScheme.surfaceContainerLowest,
									modifier = sharedFor(item)
										.weight(1f)
										.combinedClickable(
											role = Role.Button,
											onClick = { onItemClick(item) },
											onLongClick = { onItemLongClick(item) },
										),
								) {
									ServiceGridContent(
										label = label,
										webOnly = webOnly,
										badgeBg = if (webOnly) MaterialTheme.colorScheme.surfaceContainerHighest
										else MaterialTheme.colorScheme.primaryContainer,
										badgeFg = if (webOnly) MaterialTheme.colorScheme.onSurfaceVariant
										else MaterialTheme.colorScheme.onPrimaryContainer,
										textColor = if (webOnly) MaterialTheme.colorScheme.onSurfaceVariant
										else MaterialTheme.colorScheme.onSurface,
									)
								}
							}
							repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
						}
					}
				}

				ServiceLayoutMode.LIST -> Column(modifier = Modifier.fillMaxWidth()) {
					items.forEachIndexed { index, item ->
						if (index > 0) {
							DesignHorizontalDivider(modifier = Modifier.padding(start = 56.dp, end = 16.dp))
						}
						val webOnly = item.isWebOnly()
						ServiceListContent(
							item = item,
							webOnly = webOnly,
							badgeBg = if (webOnly) MaterialTheme.colorScheme.surfaceContainerHigh
							else MaterialTheme.colorScheme.primaryContainer,
							badgeFg = if (webOnly) MaterialTheme.colorScheme.onSurfaceVariant
							else MaterialTheme.colorScheme.onPrimaryContainer,
							titleColor = if (webOnly) MaterialTheme.colorScheme.onSurfaceVariant
							else MaterialTheme.colorScheme.onSurface,
							subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
							modifier = sharedFor(item)
								.fillMaxWidth()
								.combinedClickable(
									role = Role.Button,
									onClick = { onItemClick(item) },
									onLongClick = { onItemLongClick(item) },
								),
						)
					}
				}
			}
		}
	}
}

/** Miuix (HyperOS 3)：原生 SmallTitle + Squircle Card，支持流体 / 双栏 / 网格 / 列表 */
@Composable
private fun MiuixServiceBox(
	title: String,
	items: List<ServiceConfig>,
	expanded: Boolean,
	layout: ServiceLayoutMode,
	isCollection: Boolean,
	sharedFor: @Composable (ServiceConfig) -> Modifier,
	onItemClick: (ServiceConfig) -> Unit,
	onItemLongClick: (ServiceConfig) -> Unit,
	onTitleClick: () -> Unit,
) {
	val arrowRotation by animateFloatAsState(
		targetValue = if (expanded) 0f else -90f,
		label = "miuixServiceExpand",
	)
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onTitleClick)
			.padding(end = 20.dp),
	) {
		MiuixSmallTitle(
			text = title,
			modifier = Modifier.weight(1f),
			insideMargin = MiuixSmallTitleDefaults.InsideMargin,
		)
		MiuixText(
			text = "${items.size}",
			style = MiuixTheme.textStyles.footnote1,
			color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
			modifier = Modifier.padding(end = 6.dp),
		)
		Icon(
			imageVector = if (isCollection) Icons.Rounded.SwapVert else Icons.Rounded.KeyboardArrowDown,
			contentDescription = null,
			tint = MiuixTheme.colorScheme.onBackgroundVariant,
			modifier = Modifier
				.size(18.dp)
				.graphicsLayer { if (!isCollection) rotationZ = arrowRotation },
		)
	}
	AnimatedVisibility(
		visible = expanded,
		enter = expandVertically() + fadeIn(),
		exit = shrinkVertically() + fadeOut(),
	) {
		MiuixCard(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 12.dp),
			cornerRadius = MiuixCardDefaults.CornerRadius,
			insideMargin = if (layout == ServiceLayoutMode.LIST) PaddingValues(0.dp) else PaddingValues(10.dp),
		) {
			when (layout) {
				ServiceLayoutMode.FLOW -> FlowRow(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					items.forEach { item ->
						val webOnly = item.isWebOnly()
						val pillBg = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.05f)
						else MiuixTheme.colorScheme.surfaceContainerHigh
						val pillFg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
						else MiuixTheme.colorScheme.onSurface
						MiuixCard(
							modifier = sharedFor(item),
							cornerRadius = 18.dp,
							insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
							colors = MiuixCardDefaults.defaultColors(color = pillBg, contentColor = pillFg),
							pressFeedbackType = MiuixPressFeedbackType.Sink,
							onClick = { onItemClick(item) },
							onLongPress = { onItemLongClick(item) },
						) {
							Row(
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(4.dp),
							) {
								if (webOnly) {
									Icon(Icons.Rounded.Link, contentDescription = null, tint = pillFg, modifier = Modifier.size(14.dp))
								}
								MiuixText(
									text = item.name.orEmpty(),
									style = MiuixTheme.textStyles.body2,
									fontWeight = if (webOnly) FontWeight.Normal else FontWeight.Medium,
									color = pillFg,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
								)
							}
						}
					}
				}

				ServiceLayoutMode.TWO_COLUMN, ServiceLayoutMode.AUTO -> Column(
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					items.chunked(2).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val tileColor = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.045f)
								else MiuixTheme.colorScheme.surfaceContainerHigh
								val badgeColor = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f)
								else MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
								val badgeTint = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
								else MiuixTheme.colorScheme.primary
								val fg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
								else MiuixTheme.colorScheme.onSurface
								MiuixCard(
									modifier = sharedFor(item).weight(1f),
									cornerRadius = 12.dp,
									insideMargin = PaddingValues(0.dp),
									colors = MiuixCardDefaults.defaultColors(color = tileColor, contentColor = fg),
									pressFeedbackType = MiuixPressFeedbackType.Sink,
									onClick = { onItemClick(item) },
									onLongPress = { onItemLongClick(item) },
								) {
									ServiceTwoColContent(
										label = item.name.orEmpty(),
										webOnly = webOnly,
										badgeBg = badgeColor,
										badgeFg = badgeTint,
										textColor = fg,
									)
								}
							}
							if (rowItems.size == 1) Spacer(Modifier.weight(1f))
						}
					}
				}

				ServiceLayoutMode.GRID -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					items.chunked(3).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val tileColor = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.045f)
								else MiuixTheme.colorScheme.surfaceContainerHigh
								val badgeColor = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f)
								else MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
								val badgeTint = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
								else MiuixTheme.colorScheme.primary
								val fg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
								else MiuixTheme.colorScheme.onSurface
								MiuixCard(
									modifier = sharedFor(item).weight(1f),
									cornerRadius = 12.dp,
									insideMargin = PaddingValues(0.dp),
									colors = MiuixCardDefaults.defaultColors(color = tileColor, contentColor = fg),
									pressFeedbackType = MiuixPressFeedbackType.Sink,
									onClick = { onItemClick(item) },
									onLongPress = { onItemLongClick(item) },
								) {
									ServiceGridContent(
										label = item.name.orEmpty(),
										webOnly = webOnly,
										badgeBg = badgeColor,
										badgeFg = badgeTint,
										textColor = fg,
									)
								}
							}
							repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
						}
					}
				}

				ServiceLayoutMode.LIST -> Column(modifier = Modifier.fillMaxWidth()) {
					items.forEachIndexed { index, item ->
						if (index > 0) {
							DesignHorizontalDivider(modifier = Modifier.padding(start = 56.dp, end = 16.dp))
						}
						val webOnly = item.isWebOnly()
						val badgeColor = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f)
						else MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)
						val badgeTint = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
						else MiuixTheme.colorScheme.primary
						ServiceListContent(
							item = item,
							webOnly = webOnly,
							badgeBg = badgeColor,
							badgeFg = badgeTint,
							titleColor = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
							else MiuixTheme.colorScheme.onSurface,
							subtitleColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
							modifier = sharedFor(item)
								.fillMaxWidth()
								.combinedClickable(
									role = Role.Button,
									onClick = { onItemClick(item) },
									onLongClick = { onItemLongClick(item) },
								),
						)
					}
				}
			}
		}
	}
}

/** Miuix Glass (HyperOS 4)：原生 SmallTitle + GlassCard，支持流体 / 双栏 / 网格 / 列表 */
@Composable
private fun MiuixGlassServiceBox(
	title: String,
	items: List<ServiceConfig>,
	expanded: Boolean,
	layout: ServiceLayoutMode,
	isCollection: Boolean,
	sharedFor: @Composable (ServiceConfig) -> Modifier,
	onItemClick: (ServiceConfig) -> Unit,
	onItemLongClick: (ServiceConfig) -> Unit,
	onTitleClick: () -> Unit,
) {
	val arrowRotation by animateFloatAsState(
		targetValue = if (expanded) 0f else -90f,
		label = "miuixGlassServiceExpand",
	)
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onTitleClick)
			.padding(end = 20.dp),
	) {
		MiuixSmallTitle(
			text = title,
			modifier = Modifier.weight(1f),
			insideMargin = MiuixSmallTitleDefaults.InsideMargin,
		)
		MiuixText(
			text = "${items.size}",
			style = MiuixTheme.textStyles.footnote1,
			color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
			modifier = Modifier.padding(end = 6.dp),
		)
		Icon(
			imageVector = if (isCollection) Icons.Rounded.SwapVert else Icons.Rounded.KeyboardArrowDown,
			contentDescription = null,
			tint = MiuixTheme.colorScheme.onBackgroundVariant,
			modifier = Modifier
				.size(18.dp)
				.graphicsLayer { if (!isCollection) rotationZ = arrowRotation },
		)
	}
	AnimatedVisibility(
		visible = expanded,
		enter = expandVertically() + fadeIn(),
		exit = shrinkVertically() + fadeOut(),
	) {
		MiuixGlassCard(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 12.dp),
			cornerRadius = MiuixGlassCardDefaults.CornerRadius,
			insideMargin = if (layout == ServiceLayoutMode.LIST) PaddingValues(0.dp) else PaddingValues(12.dp),
		) {
			when (layout) {
				ServiceLayoutMode.FLOW, ServiceLayoutMode.AUTO -> FlowRow(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					items.forEach { item ->
						val webOnly = item.isWebOnly()
						val pillBg = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f)
						else MiuixTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
						val pillFg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
						else MiuixTheme.colorScheme.onTertiaryContainer
						MiuixGlassCard(
							modifier = sharedFor(item),
							cornerRadius = 18.dp,
							insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
							colors = MiuixCardDefaults.defaultColors(color = pillBg, contentColor = pillFg),
							pressFeedbackType = MiuixPressFeedbackType.Sink,
							onClick = { onItemClick(item) },
							onLongPress = { onItemLongClick(item) },
						) {
							Row(
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(4.dp),
							) {
								if (webOnly) {
									Icon(Icons.Rounded.Link, contentDescription = null, tint = pillFg, modifier = Modifier.size(14.dp))
								}
								MiuixText(
									text = item.name.orEmpty(),
									style = MiuixTheme.textStyles.body2,
									fontWeight = if (webOnly) FontWeight.Normal else FontWeight.Medium,
									color = pillFg,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
								)
							}
						}
					}
				}

				ServiceLayoutMode.TWO_COLUMN -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					items.chunked(2).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val tileBg = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.06f)
								else MiuixTheme.colorScheme.tertiaryContainer.copy(alpha = 0.62f)
								val fg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
								else MiuixTheme.colorScheme.onTertiaryContainer
								MiuixGlassCard(
									modifier = sharedFor(item).weight(1f),
									cornerRadius = 14.dp,
									insideMargin = PaddingValues(0.dp),
									colors = MiuixCardDefaults.defaultColors(color = tileBg, contentColor = fg),
									pressFeedbackType = MiuixPressFeedbackType.Sink,
									onClick = { onItemClick(item) },
									onLongPress = { onItemLongClick(item) },
								) {
									ServiceTwoColContent(
										label = item.name.orEmpty(),
										webOnly = webOnly,
										badgeBg = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f),
										badgeFg = fg,
										textColor = fg,
									)
								}
							}
							if (rowItems.size == 1) Spacer(Modifier.weight(1f))
						}
					}
				}

				ServiceLayoutMode.GRID -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					items.chunked(3).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val tileBg = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.06f)
								else MiuixTheme.colorScheme.tertiaryContainer.copy(alpha = 0.62f)
								val fg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
								else MiuixTheme.colorScheme.onTertiaryContainer
								MiuixGlassCard(
									modifier = sharedFor(item).weight(1f),
									cornerRadius = 14.dp,
									insideMargin = PaddingValues(0.dp),
									colors = MiuixCardDefaults.defaultColors(color = tileBg, contentColor = fg),
									pressFeedbackType = MiuixPressFeedbackType.Sink,
									onClick = { onItemClick(item) },
									onLongPress = { onItemLongClick(item) },
								) {
									ServiceGridContent(
										label = item.name.orEmpty(),
										webOnly = webOnly,
										badgeBg = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f),
										badgeFg = fg,
										textColor = fg,
									)
								}
							}
							repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
						}
					}
				}

				ServiceLayoutMode.LIST -> Column(modifier = Modifier.fillMaxWidth()) {
					items.forEachIndexed { index, item ->
						if (index > 0) {
							DesignHorizontalDivider(modifier = Modifier.padding(start = 56.dp, end = 16.dp))
						}
						val webOnly = item.isWebOnly()
						val badgeFg = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
						else MiuixTheme.colorScheme.onTertiaryContainer
						val badgeBg = if (webOnly) MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f)
						else MiuixTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
						ServiceListContent(
							item = item,
							webOnly = webOnly,
							badgeBg = badgeBg,
							badgeFg = badgeFg,
							titleColor = if (webOnly) MiuixTheme.colorScheme.onSurfaceVariantSummary
							else MiuixTheme.colorScheme.onSurface,
							subtitleColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
							modifier = sharedFor(item)
								.fillMaxWidth()
								.combinedClickable(
									role = Role.Button,
									onClick = { onItemClick(item) },
									onLongClick = { onItemLongClick(item) },
								),
						)
					}
				}
			}
		}
	}
}

/** COUI (ColorOS)：原生 SmallTitle + ExpandableGroupArrow/Content + Card，支持流体 / 双栏 / 网格 / 列表 */
@Composable
private fun CouiServiceBox(
	title: String,
	items: List<ServiceConfig>,
	expanded: Boolean,
	layout: ServiceLayoutMode,
	isCollection: Boolean,
	sharedFor: @Composable (ServiceConfig) -> Modifier,
	onItemClick: (ServiceConfig) -> Unit,
	onItemLongClick: (ServiceConfig) -> Unit,
	onTitleClick: () -> Unit,
) {
	val dark = COUITheme.isDark
	val webTagText = stringResource(R.string.link)
	Row(
		verticalAlignment = Alignment.CenterVertically,
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onTitleClick)
			.padding(end = 24.dp),
	) {
		CouiSmallTitle(
			text = title,
			modifier = Modifier.weight(1f),
			insideMargin = CouiSmallTitleDefaults.InsideMargin,
		)
		CouiText(
			text = "${items.size}",
			style = COUITheme.textStyles.bodyXS,
			color = COUITheme.colorScheme.labelSecondary,
			modifier = Modifier.padding(end = 4.dp),
		)
		if (isCollection) {
			Icon(
				imageVector = Icons.Rounded.SwapVert,
				contentDescription = null,
				tint = COUITheme.colorScheme.labelSecondary,
				modifier = Modifier.size(18.dp),
			)
		} else {
			CouiExpandableGroupArrow(
				expanded = expanded,
				color = COUITheme.colorScheme.labelSecondary,
			)
		}
	}
	CouiExpandableGroupContent(expanded = expanded) {
		CouiCard(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp),
			cornerRadius = CouiCardDefaults.CornerRadius,
			insideMargin = if (layout == ServiceLayoutMode.LIST) PaddingValues(0.dp) else PaddingValues(12.dp),
		) {
			when (layout) {
				ServiceLayoutMode.FLOW, ServiceLayoutMode.AUTO -> CouiChipGroup(
					modifier = Modifier.fillMaxWidth(),
					horizontalSpacing = 8.dp,
					verticalSpacing = 8.dp,
				) {
					items.forEach { item ->
						val webOnly = item.isWebOnly()
						val cardBg = if (webOnly) {
							COUITheme.colorScheme.labelPrimary.copy(alpha = if (dark) 0.10f else 0.05f)
						} else {
							COUITheme.colorScheme.primary
								.copy(alpha = if (dark) 0.22f else 0.10f)
								.compositeOver(COUITheme.colorScheme.cardBackground)
						}
						val textColor = if (webOnly) COUITheme.colorScheme.labelSecondary
						else COUITheme.colorScheme.primary
						CouiCard(
							modifier = sharedFor(item),
							cornerRadius = 999.dp,
							insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
							colors = CouiCardDefaults.defaultColors(color = cardBg, contentColor = textColor),
							pressFeedbackType = CouiPressFeedbackType.Sink,
							onClick = { onItemClick(item) },
							onLongPress = { onItemLongClick(item) },
						) {
							Row(
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(6.dp),
							) {
								CouiText(
									text = item.name.orEmpty(),
									style = COUITheme.textStyles.bodyS,
									fontWeight = if (webOnly) FontWeight.Normal else FontWeight.Medium,
									color = textColor,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
								)
								if (webOnly) {
									CouiTagView(
										text = webTagText,
										colors = CouiTagViewDefaults.tagViewColors(
											containerColor = COUITheme.colorScheme.labelPrimary.copy(alpha = 0.10f),
											contentColor = COUITheme.colorScheme.labelSecondary,
										),
									)
								}
							}
						}
					}
				}

				ServiceLayoutMode.TWO_COLUMN -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					items.chunked(2).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val tileBg = if (webOnly) COUITheme.colorScheme.labelPrimary.copy(alpha = if (dark) 0.08f else 0.04f)
								else COUITheme.colorScheme.primary.copy(alpha = if (dark) 0.18f else 0.08f)
									.compositeOver(COUITheme.colorScheme.cardBackground)
								val fg = if (webOnly) COUITheme.colorScheme.labelSecondary
								else COUITheme.colorScheme.labelPrimary
								val badgeFg = if (webOnly) COUITheme.colorScheme.labelSecondary
								else COUITheme.colorScheme.primary
								CouiCard(
									modifier = sharedFor(item).weight(1f),
									cornerRadius = 14.dp,
									insideMargin = PaddingValues(0.dp),
									colors = CouiCardDefaults.defaultColors(color = tileBg, contentColor = fg),
									pressFeedbackType = CouiPressFeedbackType.Sink,
									onClick = { onItemClick(item) },
									onLongPress = { onItemLongClick(item) },
								) {
									ServiceTwoColContent(
										label = item.name.orEmpty(),
										webOnly = webOnly,
										badgeBg = badgeFg.copy(alpha = 0.12f),
										badgeFg = badgeFg,
										textColor = fg,
									)
								}
							}
							if (rowItems.size == 1) Spacer(Modifier.weight(1f))
						}
					}
				}

				ServiceLayoutMode.GRID -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
					items.chunked(3).forEach { rowItems ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp),
						) {
							rowItems.forEach { item ->
								val webOnly = item.isWebOnly()
								val tileBg = if (webOnly) COUITheme.colorScheme.labelPrimary.copy(alpha = if (dark) 0.08f else 0.04f)
								else COUITheme.colorScheme.primary.copy(alpha = if (dark) 0.18f else 0.08f)
									.compositeOver(COUITheme.colorScheme.cardBackground)
								val fg = if (webOnly) COUITheme.colorScheme.labelSecondary
								else COUITheme.colorScheme.labelPrimary
								val badgeFg = if (webOnly) COUITheme.colorScheme.labelSecondary
								else COUITheme.colorScheme.primary
								CouiCard(
									modifier = sharedFor(item).weight(1f),
									cornerRadius = 14.dp,
									insideMargin = PaddingValues(0.dp),
									colors = CouiCardDefaults.defaultColors(color = tileBg, contentColor = fg),
									pressFeedbackType = CouiPressFeedbackType.Sink,
									onClick = { onItemClick(item) },
									onLongPress = { onItemLongClick(item) },
								) {
									ServiceGridContent(
										label = item.name.orEmpty(),
										webOnly = webOnly,
										badgeBg = badgeFg.copy(alpha = 0.12f),
										badgeFg = badgeFg,
										textColor = fg,
									)
								}
							}
							repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
						}
					}
				}

				ServiceLayoutMode.LIST -> Column(modifier = Modifier.fillMaxWidth()) {
					items.forEachIndexed { index, item ->
						if (index > 0) {
							DesignHorizontalDivider(modifier = Modifier.padding(start = 56.dp, end = 16.dp))
						}
						val webOnly = item.isWebOnly()
						val badgeFg = if (webOnly) COUITheme.colorScheme.labelSecondary
						else COUITheme.colorScheme.primary
						ServiceListContent(
							item = item,
							webOnly = webOnly,
							badgeBg = badgeFg.copy(alpha = 0.12f),
							badgeFg = badgeFg,
							titleColor = if (webOnly) COUITheme.colorScheme.labelSecondary
							else COUITheme.colorScheme.labelPrimary,
							subtitleColor = COUITheme.colorScheme.labelSecondary,
							modifier = sharedFor(item)
								.fillMaxWidth()
								.combinedClickable(
									role = Role.Button,
									onClick = { onItemClick(item) },
									onLongClick = { onItemLongClick(item) },
								),
						)
					}
				}
			}
		}
	}
}

@Composable
private fun ServiceBadge(
	label: String,
	webOnly: Boolean,
	backgroundColor: androidx.compose.ui.graphics.Color,
	contentColor: androidx.compose.ui.graphics.Color,
	size: androidx.compose.ui.unit.Dp,
) {
	Box(
		modifier = Modifier
			.size(size)
			.clip(CircleShape)
			.background(backgroundColor),
		contentAlignment = Alignment.Center,
	) {
		if (webOnly) {
			Icon(
				imageVector = Icons.Rounded.Link,
				contentDescription = null,
				tint = contentColor,
				modifier = Modifier.size(size * 0.5f),
			)
		} else {
			Text(
				text = label.take(1),
				style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
				color = contentColor,
				maxLines = 1,
			)
		}
	}
}

@Composable
private fun ServiceTwoColContent(
	label: String,
	webOnly: Boolean,
	badgeBg: androidx.compose.ui.graphics.Color,
	badgeFg: androidx.compose.ui.graphics.Color,
	textColor: androidx.compose.ui.graphics.Color,
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 10.dp, vertical = 10.dp),
	) {
		ServiceBadge(label = label, webOnly = webOnly, backgroundColor = badgeBg, contentColor = badgeFg, size = 26.dp)
		Text(
			text = label,
			style = MaterialTheme.typography.bodyMedium.copy(
				fontWeight = if (webOnly) FontWeight.Normal else FontWeight.Medium,
			),
			color = textColor,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)
	}
}

@Composable
private fun ServiceGridContent(
	label: String,
	webOnly: Boolean,
	badgeBg: androidx.compose.ui.graphics.Color,
	badgeFg: androidx.compose.ui.graphics.Color,
	textColor: androidx.compose.ui.graphics.Color,
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(6.dp),
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 6.dp, vertical = 12.dp),
	) {
		ServiceBadge(label = label, webOnly = webOnly, backgroundColor = badgeBg, contentColor = badgeFg, size = 34.dp)
		Text(
			text = label,
			style = MaterialTheme.typography.labelMedium.copy(
				fontWeight = if (webOnly) FontWeight.Normal else FontWeight.Medium,
			),
			color = textColor,
			textAlign = TextAlign.Center,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)
	}
}

@Composable
private fun ServiceListContent(
	item: ServiceConfig,
	webOnly: Boolean,
	badgeBg: androidx.compose.ui.graphics.Color,
	badgeFg: androidx.compose.ui.graphics.Color,
	titleColor: androidx.compose.ui.graphics.Color,
	subtitleColor: androidx.compose.ui.graphics.Color,
	modifier: Modifier = Modifier,
) {
	val label = item.name.orEmpty()
	val desc = item.description?.takeIf { it.isNotBlank() }
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		modifier = modifier.padding(horizontal = 14.dp, vertical = 11.dp),
	) {
		ServiceBadge(label = label, webOnly = webOnly, backgroundColor = badgeBg, contentColor = badgeFg, size = 32.dp)
		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = label,
				style = MaterialTheme.typography.bodyMedium.copy(
					fontWeight = if (webOnly) FontWeight.Normal else FontWeight.Medium,
				),
				color = titleColor,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
			if (desc != null) {
				Text(
					text = desc,
					style = MaterialTheme.typography.bodySmall,
					color = subtitleColor,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
		Icon(
			imageVector = if (webOnly) Icons.Rounded.Link else Icons.Rounded.ChevronRight,
			contentDescription = null,
			tint = subtitleColor.copy(alpha = 0.6f),
			modifier = Modifier.size(18.dp),
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceActionDialog(
	item: ServiceConfig?,
	onDismiss: () -> Unit,
	onShowOrder: (ServiceConfig?) -> Unit,
	serviceViewModel: ServiceViewModel,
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
	val description = item.description
	val url = item.url
	val bodyMarkdown = buildString {
		if (!description.isNullOrBlank()) append(description)
		if (!url.isNullOrBlank()) {
			if (isNotEmpty()) append("\n")
			append("`$url`")
		}
	}
	LaunchedEffect(item) {
		isServiceCollected = serviceViewModel.isServiceCollected(itemId)
		isShortcutCollected = serviceViewModel.isDashboardShortcutCollected(itemId)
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
				) {
					SelectionContainer {
						Markdown(
								rememberMarkdownState(bodyMarkdown),
								colors = markdownColor(),
								typography = markdownTypography(h3 = MaterialTheme.typography.titleMediumEmphasized),
								modifier = Modifier.padding(dimensionResource(R.dimen.content_padding)),
						)
					}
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
							serviceViewModel.addService(itemId, SysuerJson.encodeToString(item))
							config.toast(R.string.collect_success)
						} else {
							serviceViewModel.deleteService(itemId)
							config.toast(R.string.cancel_collect_success)
						}
					}
				}

				GenericTonalButton(
						image = if (isShortcutCollected) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.Shortcut,
						text = stringResource(if (isShortcutCollected) R.string.cancel_add_shortcut else R.string.add_to_dashboard)
				) {
					isShortcutCollected = !isShortcutCollected
					coroutineScope.launch {
						if (isShortcutCollected) {
							serviceViewModel.addDashboardShortcut(itemId, SysuerJson.encodeToString(item), null)
								.join()
							config.toast(R.string.add_shortcut_success)
						} else {
							serviceViewModel.deleteDashboardShortcut(itemId).join()
							config.toast(R.string.cancel_add_shortcut_success)
						}
						homeViewModel.triggerUpdateDashboardShortcut()
					}
				}

				GenericTonalButton(
						image = Icons.Rounded.Output,
						text = stringResource(R.string.add_to_launcher)
				) {
					if (ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
						getServiceItemIntent(
								context, item, Intent(context, MainActivity::class.java)
						)?.let { intent ->
							ShortcutInfoCompat.Builder(context, "$itemId").setShortLabel(name)
								.setLongLabel(name)
								.setIcon(IconCompat.createWithResource(context, R.mipmap.icon))
								.setIntent(intent.setAction(Intent.ACTION_VIEW)).build()
						}?.let { info ->
							ShortcutManagerCompat.requestPinShortcut(
									context, info,
									PendingIntent.getBroadcast(
											context, 0,
											ShortcutManagerCompat.createShortcutResultIntent(
													context, info
											),
											PendingIntent.FLAG_IMMUTABLE,
									).intentSender,
							)
						}
					} else config.toast(R.string.fail_to_add_shortcut)
				}

				GenericTonalButton(
						image = Icons.Rounded.ClearAll,
						text = stringResource(R.string.service_order)
				) {
					onShowOrder(item)
				}

				GenericTonalButton(
						image = Icons.Rounded.KeyboardVoice,
						text = stringResource(R.string.feedback)
				) {
					context.startActivity(
							Intent(Intent.ACTION_VIEW)
								.setData("https://github.com/SYSU-Tang/Sysuer/issues/new?title=反馈：服务->$name&labels=bug,crash-report".toUri())
								.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
					)
				}

				GenericTonalButton(
						image = Icons.Rounded.Link, text = stringResource(R.string.open_as_url)
				) {
					val itemUrl = item.url
					if (!itemUrl.isNullOrBlank()) backStack.add(Browser(itemUrl, name))
				}

				GenericTonalButton(
						image = Icons.Rounded.Book, text = stringResource(R.string.guide)
				) {
					if (!item.doc.isNullOrBlank()) backStack.add(
							Browser(
									"https://sysu-tang.github.io/sysuer-website${
										CommonUtil.trim(
												item.doc
										)
									}", name
							)
					)
					else config.toast(R.string.undeveloped_warning)
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceOrderDialog(
	show: Boolean,
	onDismiss: () -> Unit,
	serviceViewModel: ServiceViewModel,
) {
	if (!show) return
	val orderCollection = serviceViewModel.orderCollection

	LaunchedEffect(Unit) {
		serviceViewModel.loadOrderCollection()
	}

	DesignBottomSheet(
		onDismissRequest = onDismiss,
		title = stringResource(R.string.service_order),
		trailingAction = DesignSheetAction(
			label = stringResource(R.string.confirm),
			onClick = {
				serviceViewModel.saveOrderCollection()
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
			orderCollection.forEachIndexed { index, item ->
				key(item.id) {
					ListItem(
							overlineContent = {
								item.name?.let {
									Text(
											it,
											maxLines = 1,
											overflow = TextOverflow.Ellipsis,
											style = MaterialTheme.typography.titleMedium,
									)
								}
							},
							leadingContent = {
								Row {
									IconButton(
											onClick = {
												if (index > 0) serviceViewModel.moveOrderCollection(
														index, index - 1
												)
											},
											enabled = index > 0,
									) {
										Icon(
												Icons.Rounded.KeyboardArrowUp,
												contentDescription = null
										)
									}
									IconButton(
											onClick = {
												if (index < orderCollection.lastIndex) serviceViewModel.moveOrderCollection(
														index, index + 1
												)
											},
											enabled = index < orderCollection.lastIndex,
									) {
										Icon(
												Icons.Rounded.KeyboardArrowDown,
												contentDescription = null
										)
									}
								}
							},
					) {}
				}
			}
		}
	}
}

@Composable
fun LongClickableElevatedAssistChip(
	modifier: Modifier = Modifier,
	label: String? = null,
	onClick: () -> Unit = {},
	onLongClick: () -> Unit = {},
	leadingIcon: (@Composable () -> Unit)? = null,
	colors: ChipColors = AssistChipDefaults.elevatedAssistChipColors(),
	elevation: ChipElevation = AssistChipDefaults.elevatedAssistChipElevation(),
	enabled: Boolean = true,
	content: @Composable RowScope.() -> Unit = {},
) {
	Surface(
			shape = AssistChipDefaults.shape,
			modifier = modifier.height(AssistChipDefaults.Height),
			color = if (enabled) colors.containerColor else colors.disabledContainerColor,
			contentColor = if (enabled) colors.labelColor else colors.disabledLabelColor,
			shadowElevation = if (enabled) elevation.elevation else elevation.disabledElevation,
			tonalElevation = if (enabled) elevation.elevation else elevation.disabledElevation,
	) {
		Row(
				modifier = Modifier
					.combinedClickable(
							interactionSource = remember { MutableInteractionSource() },
							role = Role.Button,
							enabled = enabled,
							onClick = onClick,
							onLongClick = onLongClick,
					)
					.padding(AssistChipDefaults.ContentPadding),
				verticalAlignment = Alignment.CenterVertically
		) {
			if (leadingIcon != null) {
				leadingIcon()
			}
			if (label != null && leadingIcon != null) {
				Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
			}
			label?.let {
				Text(text = it, style = MaterialTheme.typography.labelLarge)
			}
			content()
		}
	}
}

@Composable
fun GenericTonalButton(
	image: ImageVector,
	text: String = "",
	enable: Boolean = true,
	onClick: () -> Unit = {},
) {
	DesignFilledTonalButton(onClick = onClick, enabled = enable, shapes = ButtonDefaults.shapes()) {
		Icon(image, contentDescription = text, modifier = Modifier.size(ButtonDefaults.IconSize))
		Spacer(Modifier.size(ButtonDefaults.IconSpacing))
		Text(text)
	}
}