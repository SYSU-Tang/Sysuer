package com.miyuyan.sysuer.theme.design

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.ProvideCouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.chip.ChipTabRow
import com.itos.coui.chip.CouiChipTabItem
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.NavBarStyle
import com.miyuyan.sysuer.theme.UiStyle
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.liquidglass.LiquidBottomTab
import com.miyuyan.sysuer.view.liquidglass.LiquidBottomTabs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import kotlin.math.roundToInt
import com.itos.coui.layout.Scaffold as CouiScaffold
import com.itos.coui.navigation.NavigationBar as CouiNavigationBar
import com.itos.coui.topappbar.LargeTopAppBar as CouiLargeTopAppBar
import com.itos.coui.topappbar.TopAppBar as CouiTopAppBar
import io.github.suqi8.coui.kmp.basic.NavigationRail as SuqiCouiNavigationRail
import io.github.suqi8.coui.kmp.basic.NavigationRailItem as SuqiCouiNavigationRailItem
import io.github.suqi8.coui.kmp.theme.COUITheme as SuqiCouiTheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode as SuqiColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController as SuqiThemeController
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.NavigationBar as MiuixNavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem as MiuixNavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail as MiuixNavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem as MiuixNavigationRailItem
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar as MiuixSmallTopAppBar
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.blur.Backdrop as MiuixBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop as miuixLayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop as rememberMiuixLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton as MiuixGlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar as MiuixGlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem as MiuixGlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow as MiuixGlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRow as MiuixGlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTopAppBar as MiuixGlassTopAppBar

/**
 * 底部悬浮导航栏（COUI / Liquid Glass）覆盖正文时应预留的底部滚动安全高度。
 * 悬浮底栏为 0.dp 以外值时，正文列表/滚动容器应将该值计入 bottom contentPadding，
 * 使最后一项停在悬浮栏上方，同时背景内容仍穿过毛玻璃底栏下方呈现模糊。
 */
val LocalBottomOverlayPadding = compositionLocalOf { 0.dp }

/**
 * 仅在采样源节点之外提供的 COUI 背景采样源，供顶栏 `CouiSearchBar` / 独立浮层工具栏安全读取，
 * 避免在采样源内部消费自身导致递归渲染。
 */
val LocalDesignCouiBackdrop = compositionLocalOf<CouiBackdrop?> { null }

/**
 * 仅在采样源节点之外提供的 Miuix `miuix-glass` 背景采样源，供顶栏/底栏/弹层/弹窗/工具栏共享；
 * 为 `null` 时各 Glass 组件自动回退为不透明配色。
 */
internal val LocalMiuixBackdrop = compositionLocalOf<MiuixBackdrop?> { null }

/**
 * 标记当前子树位于 Miuix `GlassBottomSheet` / `GlassDialog` 内部，
 * 供 `DesignCard` 与 `MiuixPreferenceStyleRenderer` 按官方语义切换为 `GlassCard`。
 */
internal val LocalInsideMiuixGlassSurface = compositionLocalOf { false }

/**
 * 是否应将底部导航栏切换为左侧导航栏（横屏或宽度 >= 600dp 的平板/展开折叠屏）。
 */
@Composable
fun shouldUseNavigationRail(): Boolean {
	val configuration = LocalConfiguration.current
	val windowWidthDp = with(LocalDensity.current) {
		LocalWindowInfo.current.containerSize.width.toDp()
	}
	return configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
			windowWidthDp >= 600.dp
}

/**
 * 统一的左侧导航栏渲染器，用于横屏/大屏场景替代底部导航栏。
 * 直接使用 [MiuixNavigationRail]、[SuqiCouiNavigationRail] 和 Material 3 [NavigationRail]。
 */
@Composable
fun DesignNavigationRail(
	navBarStyle: NavBarStyle,
	navs: List<MenuItem>,
	pagerState: PagerState,
	coroutineScope: CoroutineScope,
	isDarkTheme: Boolean,
	modifier: Modifier = Modifier,
) {
	if (navs.isEmpty()) return
	when (navBarStyle) {
		NavBarStyle.MIUIX, NavBarStyle.MIUIX_GLASS -> {
			val resolvedIcons = navs.map { it.resolveImageVector() }
			if (resolvedIcons.all { it != null }) {
				val railContent = @Composable {
					MiuixNavigationRail(
						modifier = modifier,
						defaultWindowInsetsPadding = false,
						showDivider = true,
					) {
						navs.forEachIndexed { index, navItem ->
							MiuixNavigationRailItem(
								selected = pagerState.currentPage == index,
								onClick = {
									coroutineScope.launch { pagerState.animateScrollToPage(index) }
								},
								icon = resolvedIcons[index]!!,
								label = navItem.title.orEmpty(),
							)
						}
					}
				}
				if (LocalUiStyle.current == UiStyle.MIUIX) {
					railContent()
				} else {
					val controller = remember(isDarkTheme) {
						ThemeController(
							colorSchemeMode = if (isDarkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light,
							isDark = isDarkTheme,
						)
					}
					MiuixTheme(controller = controller) {
						railContent()
					}
				}
			} else {
				MaterialNavigationRail(navs, pagerState, coroutineScope, modifier)
			}
		}

		NavBarStyle.COUI -> {
			val resolvedIcons = navs.map { it.resolveImageVector() }
			if (resolvedIcons.all { it != null }) {
				val railContent = @Composable {
					SuqiCouiNavigationRail(
						modifier = modifier,
						defaultWindowInsetsPadding = false,
						showDivider = true,
					) {
						navs.forEachIndexed { index, navItem ->
							SuqiCouiNavigationRailItem(
								selected = pagerState.currentPage == index,
								onClick = {
									coroutineScope.launch { pagerState.animateScrollToPage(index) }
								},
								icon = resolvedIcons[index]!!,
								label = navItem.title.orEmpty(),
							)
						}
					}
				}
				if (LocalUiStyle.current == UiStyle.COUI) {
					railContent()
				} else {
					val suqiController = remember(isDarkTheme) {
						SuqiThemeController(
							colorSchemeMode = if (isDarkTheme) SuqiColorSchemeMode.MonetDark else SuqiColorSchemeMode.MonetLight,
							isDark = isDarkTheme,
						)
					}
					SuqiCouiTheme(controller = suqiController) {
						railContent()
					}
				}
			} else {
				MaterialNavigationRail(navs, pagerState, coroutineScope, modifier)
			}
		}

		else -> MaterialNavigationRail(navs, pagerState, coroutineScope, modifier)
	}
}

/**
 * 支持左右拖动隐藏 / 恢复的左侧导航栏容器。
 * - 在导航栏上向左拖动可平滑收起隐藏；
 * - 隐藏后在左侧边缘保留极细拖拽手柄（支持向右拖出或点击展开）。
 */
@Composable
fun DraggableNavigationRailHost(
	navBarStyle: NavBarStyle,
	navs: List<MenuItem>,
	pagerState: PagerState,
	coroutineScope: CoroutineScope,
	isDarkTheme: Boolean,
	modifier: Modifier = Modifier,
	content: @Composable (Modifier) -> Unit,
) {
	val density = LocalDensity.current
	val defaultRailWidthPx = remember(density) { with(density) { 80.dp.roundToPx() } }
	var railWidthPx by remember { mutableIntStateOf(defaultRailWidthPx) }
	var isRailHidden by rememberSaveable { mutableStateOf(false) }
	var isDragging by remember { mutableStateOf(false) }
	var dragFraction by remember { mutableFloatStateOf(1f) }
	val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
	val dragSign = if (isRtl) -1f else 1f

	val animatedFraction by animateFloatAsState(
		targetValue = if (isRailHidden) 0f else 1f,
		animationSpec = spring(stiffness = 400f),
		label = "navRailReveal",
	)
	val effectiveFraction = if (isDragging) dragFraction else animatedFraction

	val dragState = rememberDraggableState { delta ->
		val width = railWidthPx.coerceAtLeast(1)
		dragFraction = (dragFraction + (delta * dragSign) / width).coerceIn(0f, 1f)
	}
	val onDragStarted: () -> Unit = {
		isDragging = true
		dragFraction = animatedFraction
	}
	val onDragStopped: (Float) -> Unit = { velocity ->
		val signedVelocity = velocity * dragSign
		isRailHidden = when {
			signedVelocity < -400f -> true
			signedVelocity > 400f -> false
			else -> dragFraction < 0.5f
		}
		isDragging = false
	}

	Box(modifier = modifier.fillMaxSize()) {
		Row(modifier = Modifier.fillMaxSize()) {
			Box(
				modifier = Modifier
					.fillMaxHeight()
					.clipToBounds()
					.layout { measurable, constraints ->
						val placeable = measurable.measure(constraints.copy(minWidth = 0))
						val visibleWidth = (placeable.width * effectiveFraction.coerceIn(0f, 1f)).roundToInt()
						layout(visibleWidth, placeable.height) {
							placeable.placeRelative(visibleWidth - placeable.width, 0)
						}
					},
			) {
				DesignNavigationRail(
					navBarStyle = navBarStyle,
					navs = navs,
					pagerState = pagerState,
					coroutineScope = coroutineScope,
					isDarkTheme = isDarkTheme,
					modifier = Modifier
						.onSizeChanged { if (it.width > 0) railWidthPx = it.width }
						.draggable(
							state = dragState,
							orientation = Orientation.Horizontal,
							onDragStarted = { onDragStarted() },
							onDragStopped = { velocity -> onDragStopped(velocity) },
						),
				)
			}
			content(
				Modifier
					.weight(1f)
					.fillMaxHeight(),
			)
		}

		// 隐藏或拖动时在左侧边缘显示轻巧手柄，支持向右拖出或轻点恢复
		if (isRailHidden || isDragging) {
			Box(
				modifier = Modifier
					.align(Alignment.CenterStart)
					.width(20.dp)
					.fillMaxHeight()
					.draggable(
						state = dragState,
						orientation = Orientation.Horizontal,
						onDragStarted = { onDragStarted() },
						onDragStopped = { velocity -> onDragStopped(velocity) },
					)
					.clickable(
						interactionSource = null,
						indication = null,
					) { isRailHidden = false },
				contentAlignment = Alignment.CenterStart,
			) {
				Box(
					modifier = Modifier
						.padding(start = 3.dp)
						.width(4.dp)
						.height(44.dp)
						.clip(CircleShape)
						.background(
							MaterialTheme.colorScheme.onSurfaceVariant.copy(
								alpha = if (isDragging) 0.65f else 0.35f,
							),
						),
				)
			}
		}
	}
}

@Composable
private fun MaterialNavigationRail(
	navs: List<MenuItem>,
	pagerState: PagerState,
	coroutineScope: CoroutineScope,
	modifier: Modifier = Modifier,
) {
	NavigationRail(
		modifier = modifier.fillMaxHeight(),
		windowInsets = WindowInsets(0),
	) {
		Column(
			modifier = Modifier
				.fillMaxHeight()
				.verticalScroll(rememberScrollState()),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center,
		) {
			navs.forEachIndexed { index, navItem ->
				NavigationRailItem(
					selected = pagerState.currentPage == index,
					onClick = {
						coroutineScope.launch { pagerState.animateScrollToPage(index) }
					},
					icon = { navItem.icon?.invoke() },
					label = navItem.title?.let { title ->
						{
							Text(
								text = title,
								maxLines = 1,
								overflow = TextOverflow.Ellipsis,
							)
						}
					},
				)
			}
		}
	}
}

/**
 * 统一的底栏渲染器，支持在任意页面壳内独立渲染 Material 3 / Miuix / COUI 底栏。
 * （[NavBarStyle.LIQUID_GLASS] 作为内容叠加层渲染，不占 bottomBar 槽位。）
 */
@Composable
internal fun DesignBottomBar(
	navBarStyle: NavBarStyle,
	navs: List<MenuItem>,
	pagerState: PagerState,
	coroutineScope: CoroutineScope,
	isDarkTheme: Boolean,
	couiBackdrop: CouiBackdrop? = null,
	miuixBackdrop: MiuixBackdrop? = null,
) {
	if (navs.isEmpty() || navBarStyle == NavBarStyle.LIQUID_GLASS) return

	when (navBarStyle) {
		NavBarStyle.MIUIX -> {
			val resolvedIcons = navs.map { it.resolveImageVector() }
			if (resolvedIcons.all { it != null }) {
				val barContent = @Composable {
					val barBg = MiuixTheme.colorScheme.surface
					MiuixNavigationBar(
						color = barBg,
						defaultWindowInsetsPadding = false,
						modifier = Modifier
							.background(barBg)
							.windowInsetsPadding(
								WindowInsets.navigationBars
									.union(WindowInsets.displayCutout)
									.union(WindowInsets.captionBar)
									.only(WindowInsetsSides.Bottom),
							),
					) {
						navs.forEachIndexed { index, navItem ->
							MiuixNavigationBarItem(
								selected = pagerState.currentPage == index,
								onClick = {
									coroutineScope.launch { pagerState.animateScrollToPage(index) }
								},
								icon = resolvedIcons[index]!!,
								label = navItem.title.orEmpty(),
							)
						}
					}
				}
				if (LocalUiStyle.current == UiStyle.MIUIX) {
					barContent()
				} else {
					val controller = remember(isDarkTheme) {
						ThemeController(
							colorSchemeMode = if (isDarkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light,
							isDark = isDarkTheme,
						)
					}
					MiuixTheme(controller = controller) {
						barContent()
					}
				}
			} else {
				MaterialBottomBar(navs, pagerState, coroutineScope)
			}
		}

		NavBarStyle.MIUIX_GLASS -> {
			val resolvedIcons = navs.map { it.resolveImageVector() }
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && resolvedIcons.all { it != null }) {
				val resolvedBackdrop = miuixBackdrop ?: LocalMiuixBackdrop.current
				val barContent = @Composable {
					Box(
						modifier = Modifier.fillMaxWidth(),
						contentAlignment = Alignment.Center,
					) {
						MiuixGlassNavigationBar(
							items = navs.mapIndexed { index, navItem ->
								MiuixGlassNavigationItem(
									icon = resolvedIcons[index]!!,
									label = navItem.title.orEmpty(),
								)
							},
							selectedIndex = pagerState.currentPage.coerceIn(0, navs.lastIndex),
							onSelect = { index ->
								coroutineScope.launch { pagerState.animateScrollToPage(index) }
							},
							backdrop = resolvedBackdrop,
							modifier = Modifier
								.widthIn(max = 420.dp)
								.padding(horizontal = 24.dp),
						)
					}
				}
				if (LocalUiStyle.current == UiStyle.MIUIX) {
					barContent()
				} else {
					val controller = remember(isDarkTheme) {
						ThemeController(
							colorSchemeMode = if (isDarkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light,
							isDark = isDarkTheme,
						)
					}
					MiuixTheme(controller = controller) {
						barContent()
					}
				}
			} else {
				MaterialBottomBar(navs, pagerState, coroutineScope)
			}
		}

		NavBarStyle.COUI -> {
			val resolvedIcons = navs.map { it.resolveImageVector() }
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
				couiBackdrop != null &&
				resolvedIcons.all { it != null }
			) {
				val extraPx = with(LocalDensity.current) { 136.dp.roundToPx() }
				val barContent = @Composable {
					// 原生 CouiNavigationBar 在无左右附件时仍固定扣除 136.dp 宽度；
					// 通过外扩测量宽度并居中放置，让中间毛玻璃胶囊铺满可用宽度且保留完整原生效果。
					CouiNavigationBar(
						modifier = Modifier.layout { measurable, constraints ->
							val expandedMaxWidth = if (constraints.hasBoundedWidth) {
								constraints.maxWidth + extraPx
							} else constraints.maxWidth
							val placeable = measurable.measure(
								constraints.copy(maxWidth = expandedMaxWidth)
							)
							val layoutWidth = if (constraints.hasBoundedWidth) {
								constraints.maxWidth
							} else placeable.width
							val offsetX = (layoutWidth - placeable.width) / 2
							layout(layoutWidth, placeable.height) {
								placeable.placeRelative(offsetX, 0)
							}
						},
						backdrop = couiBackdrop,
						dark = isDarkTheme,
						showSelectionIndicator = true,
						items = navs.mapIndexed { index, navItem ->
							CouiNavigationItem(
								title = navItem.title.orEmpty(),
								icon = resolvedIcons[index]!!,
							)
						},
						selectedIndex = pagerState.currentPage.coerceIn(0, navs.lastIndex),
						pagerState = pagerState,
						onSelection = { index ->
							coroutineScope.launch { pagerState.animateScrollToPage(index) }
						},
					)
				}
				if (LocalUiStyle.current == UiStyle.COUI) {
					barContent()
				} else {
					CouiTheme(
						darkTheme = isDarkTheme,
						colorScheme = if (isDarkTheme) CouiPresets.Dark else CouiPresets.Light,
					) {
						barContent()
					}
				}
			} else {
				MaterialBottomBar(navs, pagerState, coroutineScope)
			}
		}

		else -> MaterialBottomBar(navs, pagerState, coroutineScope)
	}
}

@Composable
private fun truncateMiuixSubtitle(raw: String?): String {
	if (raw.isNullOrEmpty()) return ""
	val density = LocalDensity.current
	val windowWidthPx = LocalWindowInfo.current.containerSize.width
	val screenWidthDp = with(density) { windowWidthPx.toDp().value.toInt() }
	val fontScale = density.fontScale.coerceAtLeast(1f)
	// Miuix TopAppBar 原生 subtitle 无 maxLines，按 2 行视觉宽度预算截断（ASCII 计 1、CJK 计 2）
	val usableDp = (screenWidthDp - 52).coerceAtLeast(180)
	val budget = ((usableDp / (7.5f * fontScale)) * 1.9f).toInt().coerceAtLeast(24)
	var units = 0
	val sb = StringBuilder(raw.length)
	for (ch in raw) {
		val w = if (ch.code in 0x20..0x7E) 1 else 2
		if (units + w > budget) {
			return sb.toString().trimEnd() + "…"
		}
		sb.append(ch)
		units += w
	}
	return raw
}

@Composable
private fun MenuItem.resolveImageVector(): ImageVector? =
	iconVector ?: iconResource?.let { ImageVector.vectorResource(it) }

/**
 * 为非 COUI 页面壳按需创建 [CouiBackdrop]，以支持跨壳层使用 COUI 底栏。
 */
@Composable
internal fun OptionalCouiBackdropHost(
	enabled: Boolean,
	content: @Composable (CouiBackdrop?, Modifier) -> Unit,
) {
	if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		val surface = MaterialTheme.colorScheme.surface
		val couiBackdrop = rememberCouiBackdrop {
			drawRect(surface)
			drawContent()
		}
		ProvideCouiBackdrop(couiBackdrop) {
			content(couiBackdrop, Modifier.couiBackdrop(couiBackdrop))
		}
	} else {
		content(null, Modifier)
	}
}

/**
 * 为非 HyperOS 4 页面壳按需创建 `miuix-glass` [MiuixBackdrop]，以支持跨壳层使用 HyperOS 4 玻璃底栏。
 */
@Composable
internal fun OptionalMiuixBackdropHost(
	enabled: Boolean,
	content: @Composable (MiuixBackdrop?, Modifier) -> Unit,
) {
	if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
		val surface = MaterialTheme.colorScheme.surface
		val miuixBackdrop = rememberMiuixLayerBackdrop(onDrawUnderlay = { drawRect(surface) })
		content(miuixBackdrop, Modifier.miuixLayerBackdrop(miuixBackdrop))
	} else {
		content(null, Modifier)
	}
}

/**
 * Miuix (HyperOS) 风格页面壳，供 [com.miyuyan.sysuer.view.ActivityPager] 调用。
 */
@Composable
internal fun MiuixActivityShell(
	modifier: Modifier,
	title: String,
	subtitle: String?,
	expandable: Boolean,
	tabs: List<MenuItem>,
	navs: List<MenuItem>,
	snackbar: SnackbarHostState,
	topBarContent: @Composable (Int) -> Unit,
	isTopBarContentFixed: Boolean,
	onNavigationClick: (() -> Unit)?,
	isNestedScrollEnabled: Boolean,
	sharedTransitionScope: SharedTransitionScope?,
	animatedVisibilityScope: AnimatedVisibilityScope?,
	sharedKey: Any,
	floatingActionButton: @Composable (Int) -> Unit,
	hasFab: Boolean = false,
	actions: @Composable (RowScope.() -> Unit)?,
	topBarMenus: @Composable ((Int) -> List<MenuItem>)?,
	pagerState: PagerState,
	userScrollEnabled: Boolean,
	beyondViewportPageCount: Int = 1,
	navBarStyle: NavBarStyle,
	isDarkTheme: Boolean,
	isNavBarVisible: Boolean,
	floatingNavBarScroll: NestedScrollConnection,
	backdrop: LayerBackdrop,
	coroutineScope: CoroutineScope,
	pageContent: @Composable (Int) -> Unit,
) {
	val scrollBehavior = MiuixScrollBehavior()
	val sharedModifier =
		modifier.sharedModifierFor(sharedTransitionScope, animatedVisibilityScope, sharedKey)
	val useGlass = LocalMiuixGlassEnabled.current
	val needCouiBackdrop = navBarStyle == NavBarStyle.COUI && navs.isNotEmpty()
	val needMiuixGlassBackdrop = useGlass || (navBarStyle == NavBarStyle.MIUIX_GLASS && navs.isNotEmpty())
	val miuixSurface = MiuixTheme.colorScheme.surface
	val miuixBackdrop = if (needMiuixGlassBackdrop) {
		rememberMiuixLayerBackdrop(onDrawUnderlay = { drawRect(miuixSurface) })
	} else null
	val shellGlassBackdrop = if (useGlass) miuixBackdrop else null

	val navIcon = @Composable {
		if (onNavigationClick != null) {
			if (useGlass) {
				MiuixGlassIconButton(onClick = onNavigationClick) {
					Icon(
						imageVector = Icons.AutoMirrored.Filled.ArrowBack,
						contentDescription = stringResource(R.string.back),
						tint = MiuixTheme.colorScheme.onSurface,
					)
				}
			} else {
				MiuixIconButton(
					onClick = onNavigationClick,
					modifier = Modifier.padding(start = 8.dp),
				) {
					Icon(
						imageVector = Icons.AutoMirrored.Filled.ArrowBack,
						contentDescription = stringResource(R.string.back),
						tint = MiuixTheme.colorScheme.onSurface,
					)
				}
			}
		}
	}
	val actionsContent: @Composable RowScope.() -> Unit = actions ?: topBarMenus?.run {
		{
			CompositionLocalProvider(
				LocalContentColor provides MiuixTheme.colorScheme.onSurface,
			) {
				val menus = invoke(pagerState.currentPage)
				Row(
					horizontalArrangement = Arrangement.spacedBy(if (useGlass) 6.dp else 0.dp),
					verticalAlignment = Alignment.CenterVertically,
				) {
					menus.forEach { menu ->
						var menuAnchor by remember { mutableStateOf(IntRect.Zero) }
						Box(modifier = Modifier.onAnchorBoundsChanged { menuAnchor = it }) {
							menu.icon?.let {
								if (useGlass) {
									MiuixGlassIconButton(onClick = { menu.onClick() }) { it() }
								} else {
									MiuixIconButton(onClick = { menu.onClick() }) { it() }
								}
							} ?: menu.title?.let {
								TextButton(onClick = { menu.onClick() }) {
									Text(
										text = it,
										color = MiuixTheme.colorScheme.primary,
									)
								}
							}
							CompositionLocalProvider(LocalDesignMenuAnchorBounds provides menuAnchor) {
								menu.content()
							}
						}
					}
				}
			}
		}
	} ?: {}

	val resolvedSubtitle = truncateMiuixSubtitle(subtitle)
	val bottomContent = @Composable {
		Column(modifier = Modifier.fillMaxWidth()) {
			if (tabs.isNotEmpty()) {
			val tabTitles = tabs.map { it.title.orEmpty() }
			if (shellGlassBackdrop != null) {
				if (tabTitles.size > 4) {
					MiuixGlassScrollableTabRow(
						tabs = tabTitles,
						selectedIndex = pagerState.currentPage,
						onSelect = { index ->
							coroutineScope.launch { pagerState.animateScrollToPage(index) }
						},
						backdrop = shellGlassBackdrop,
						contentPadding = PaddingValues(horizontal = 16.dp),
						modifier = Modifier
							.fillMaxWidth()
							.padding(vertical = 6.dp),
					)
				} else {
					MiuixGlassTabRow(
						tabs = tabTitles,
						selectedIndex = pagerState.currentPage,
						onSelect = { index ->
							coroutineScope.launch { pagerState.animateScrollToPage(index) }
						},
						backdrop = shellGlassBackdrop,
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = 16.dp, vertical = 6.dp),
					)
				}
			} else {
				val maxLen = tabTitles.maxOfOrNull { it.length } ?: 2
				val desiredMaxWidth = (maxLen * 18 + 32).coerceIn(98, 220).dp
				val desiredMinWidth = (maxLen * 18 + 28).coerceIn(76, 160).dp
				MiuixTabRow(
					tabs = tabTitles,
					selectedTabIndex = pagerState.currentPage,
					onTabSelected = { index ->
						coroutineScope.launch { pagerState.animateScrollToPage(index) }
					},
					minWidth = desiredMinWidth,
					maxWidth = desiredMaxWidth,
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = 16.dp, vertical = 6.dp),
				)
			}
		}
		CompositionLocalProvider(
			LocalContentColor provides MiuixTheme.colorScheme.onSurface,
		) {
			if (isTopBarContentFixed) {
				topBarContent(pagerState.currentPage)
			} else {
				AnimatedContent(
					targetState = pagerState.currentPage,
					transitionSpec = { expandVertically() + fadeIn() togetherWith shrinkVertically() + fadeOut() },
					label = "miuixTopBarExpand",
				) { page ->
					topBarContent(page)
				}
			}
		}
		}
	}

	OptionalCouiBackdropHost(enabled = needCouiBackdrop) { couiBackdrop, couiModifier ->
		CompositionLocalProvider(LocalMiuixBackdrop provides shellGlassBackdrop) {
			MiuixScaffold(
				modifier = modifier.fillMaxSize(),
				containerColor = miuixSurface,
				snackbarHost = { SnackbarHost(snackbar) },
				topBar = {
					if (shellGlassBackdrop != null) {
						MiuixGlassTopAppBar(
							title = title,
							subtitle = resolvedSubtitle,
							expandable = expandable,
							progressiveBlur = true,
							backdrop = shellGlassBackdrop,
							modifier = sharedModifier,
							navigationIcon = navIcon,
							actions = actionsContent,
							scrollBehavior = scrollBehavior,
							bottomContent = bottomContent,
						)
					} else if (expandable) {
						MiuixTopAppBar(
							title = title,
							subtitle = resolvedSubtitle,
							modifier = sharedModifier,
							navigationIcon = navIcon,
							actions = actionsContent,
							scrollBehavior = scrollBehavior,
							bottomContent = bottomContent,
						)
					} else {
						Column(modifier = sharedModifier) {
							MiuixSmallTopAppBar(
								title = title,
								subtitle = resolvedSubtitle,
								navigationIcon = navIcon,
								actions = actionsContent,
								scrollBehavior = scrollBehavior,
							)
							bottomContent()
						}
					}
				},
				bottomBar = {
					val isFloatingBar = navBarStyle == NavBarStyle.COUI || navBarStyle == NavBarStyle.MIUIX_GLASS
					if (!isFloatingBar && !shouldUseNavigationRail()) {
						DesignBottomBar(
							navBarStyle = navBarStyle,
							navs = navs,
							pagerState = pagerState,
							coroutineScope = coroutineScope,
							isDarkTheme = isDarkTheme,
							couiBackdrop = couiBackdrop,
							miuixBackdrop = miuixBackdrop,
						)
					}
				},
				floatingActionButton = {
					val useRailNow = shouldUseNavigationRail() && navs.isNotEmpty()
					val isFloatingOverlayBar = !useRailNow && navs.isNotEmpty() && (
						navBarStyle == NavBarStyle.COUI ||
							navBarStyle == NavBarStyle.MIUIX_GLASS ||
							(navBarStyle == NavBarStyle.LIQUID_GLASS && isNavBarVisible)
					)
					val fabBottomOffset by androidx.compose.animation.core.animateDpAsState(
						targetValue = if (isFloatingOverlayBar) 84.dp else 0.dp,
						label = "miuixFabBottomOffset",
					)
					Box(modifier = Modifier.padding(bottom = fabBottomOffset)) {
						floatingActionButton(pagerState.currentPage)
					}
				},
			) { innerPadding ->
				val useRail = shouldUseNavigationRail() && navs.isNotEmpty()
				val isFloatingCoui = !useRail && navBarStyle == NavBarStyle.COUI && navs.isNotEmpty()
				val isFloatingMiuixGlass = !useRail && navBarStyle == NavBarStyle.MIUIX_GLASS && navs.isNotEmpty()
				val bodyModifier = if (miuixBackdrop != null) {
					couiModifier.miuixLayerBackdrop(miuixBackdrop)
				} else couiModifier
				Box(
					modifier = Modifier
						.fillMaxSize()
						.nestedScroll(scrollBehavior.nestedScrollConnection)
						.nestedScroll(floatingNavBarScroll),
				) {
					SharedPagerBody(
						innerPadding = innerPadding,
						tabs = tabs,
						navs = navs,
						pagerState = pagerState,
						userScrollEnabled = userScrollEnabled,
						beyondViewportPageCount = beyondViewportPageCount,
						isNestedScrollEnabled = isNestedScrollEnabled,
						useLiquidGlass = !useRail && navBarStyle == NavBarStyle.LIQUID_GLASS,
						isFloatingBottomBar = isFloatingCoui || isFloatingMiuixGlass || (!useRail && navBarStyle == NavBarStyle.LIQUID_GLASS),
						showNavigationRail = useRail,
						navBarStyle = navBarStyle,
						hasFab = hasFab,
						isDarkTheme = isDarkTheme,
						isNavBarVisible = isNavBarVisible,
						backdrop = backdrop,
						coroutineScope = coroutineScope,
						modifier = bodyModifier,
						bottomOverlay = {
							if (isFloatingCoui || isFloatingMiuixGlass) {
								Box(
									modifier = Modifier
										.fillMaxWidth()
										.align(Alignment.BottomCenter),
									contentAlignment = Alignment.Center,
								) {
									DesignBottomBar(
										navBarStyle = navBarStyle,
										navs = navs,
										pagerState = pagerState,
										coroutineScope = coroutineScope,
										isDarkTheme = isDarkTheme,
										couiBackdrop = couiBackdrop,
										miuixBackdrop = miuixBackdrop,
									)
								}
							}
						},
						pageContent = pageContent,
					)
				}
			}
		}
	}
}

/**
 * COUI (ColorOS 17) 风格页面壳（仅 API 31+；FAB 在 Scaffold 的 BoxScope 中显式右下角对齐）。
 */
@RequiresApi(Build.VERSION_CODES.S)
@Composable
internal fun CouiActivityShell(
	modifier: Modifier,
	title: String,
	subtitle: String?,
	logo: @Composable (() -> Unit)?,
	expandable: Boolean,
	tabs: List<MenuItem>,
	navs: List<MenuItem>,
	snackbar: SnackbarHostState,
	topBarContent: @Composable (Int) -> Unit,
	isTopBarContentFixed: Boolean,
	onNavigationClick: (() -> Unit)?,
	isNestedScrollEnabled: Boolean,
	sharedTransitionScope: SharedTransitionScope?,
	animatedVisibilityScope: AnimatedVisibilityScope?,
	sharedKey: Any,
	floatingActionButton: @Composable (Int) -> Unit,
	hasFab: Boolean = false,
	actions: @Composable (RowScope.() -> Unit)?,
	topBarMenus: @Composable ((Int) -> List<MenuItem>)?,
	pagerState: PagerState,
	userScrollEnabled: Boolean,
	beyondViewportPageCount: Int = 1,
	navBarStyle: NavBarStyle,
	isDarkTheme: Boolean,
	isNavBarVisible: Boolean,
	floatingNavBarScroll: NestedScrollConnection,
	backdrop: LayerBackdrop,
	coroutineScope: CoroutineScope,
	pageContent: @Composable (Int) -> Unit,
) {
	val bg = CouiTheme.colorScheme.background
	val couiBackdrop = rememberCouiBackdrop {
		drawRect(bg)
		drawContent()
	}
	val scrollBehavior = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior()
	val sharedModifier =
		modifier.sharedModifierFor(sharedTransitionScope, animatedVisibilityScope, sharedKey)

	val titleSlot = @Composable {
		Row(verticalAlignment = Alignment.CenterVertically) {
			logo?.let {
				it()
				Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
			}
			Column {
				Text(
					text = title,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					color = CouiTheme.colorScheme.onSurface,
				)
				subtitle?.let {
					Text(
						text = it,
						style = MaterialTheme.typography.bodySmall,
						color = CouiTheme.colorScheme.onSurfaceVariant,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
					)
				}
			}
		}
	}
	val navIcon = @Composable {
		if (onNavigationClick != null) {
			IconButton(onClick = onNavigationClick) {
				Icon(
					imageVector = Icons.AutoMirrored.Filled.ArrowBack,
					contentDescription = stringResource(R.string.back),
					tint = CouiTheme.colorScheme.onSurface,
				)
			}
		}
	}
	val actionsContent: @Composable RowScope.() -> Unit = actions ?: topBarMenus?.run {
		{
			invoke(pagerState.currentPage).forEach { menu ->
				var menuAnchor by remember { mutableStateOf(IntRect.Zero) }
				Box(modifier = Modifier.onAnchorBoundsChanged { menuAnchor = it }) {
					menu.icon?.let {
						IconButton(onClick = { menu.onClick() }) {
							it()
						}
					} ?: menu.title?.let {
						TextButton(onClick = { menu.onClick() }) {
							Text(
								text = it,
								color = CouiTheme.colorScheme.accent,
							)
						}
					}
					CompositionLocalProvider(LocalDesignMenuAnchorBounds provides menuAnchor) {
						menu.content()
					}
				}
			}
		}
	} ?: {}

	val needMiuixGlassBackdrop = navBarStyle == NavBarStyle.MIUIX_GLASS && navs.isNotEmpty()
	ProvideCouiBackdrop(couiBackdrop) {
		OptionalMiuixBackdropHost(enabled = needMiuixGlassBackdrop) { miuixBackdrop, miuixModifier ->
			val density = LocalDensity.current
			val useRail = shouldUseNavigationRail() && navs.isNotEmpty()
			val isFloatingMiuixGlass = !useRail && navBarStyle == NavBarStyle.MIUIX_GLASS && navs.isNotEmpty()
			CouiScaffold(
				modifier = modifier.fillMaxSize(),
				containerColor = bg,
				topBar = {
					Column(modifier = sharedModifier) {
						if (expandable) {
							CouiLargeTopAppBar(
								title = titleSlot,
								navigationIcon = navIcon,
								actions = actionsContent,
								scrollBehavior = scrollBehavior,
								backdrop = couiBackdrop,
							)
						} else {
							CouiTopAppBar(
								title = titleSlot,
								navigationIcon = navIcon,
								actions = actionsContent,
								backdrop = couiBackdrop,
							)
						}
						if (tabs.isNotEmpty()) {
							val chipItems = tabs.mapIndexed { idx, item ->
								CouiChipTabItem(
									key = idx,
									label = item.title.orEmpty(),
									icon = item.icon,
								)
							}
							ChipTabRow(
								items = chipItems,
								selectedKey = pagerState.currentPage,
								onSelectedKeyChange = { key ->
									val index = key as? Int ?: return@ChipTabRow
									coroutineScope.launch { pagerState.animateScrollToPage(index) }
								},
								backdrop = couiBackdrop,
								modifier = Modifier
									.fillMaxWidth()
									.padding(horizontal = 12.dp, vertical = 4.dp),
							)
						}
						CompositionLocalProvider(LocalDesignCouiBackdrop provides couiBackdrop) {
							ProvideCouiBackdrop(couiBackdrop) {
								if (isTopBarContentFixed) {
									topBarContent(pagerState.currentPage)
								} else {
									AnimatedContent(
										targetState = pagerState.currentPage,
										transitionSpec = { expandVertically() + fadeIn() togetherWith shrinkVertically() + fadeOut() },
										label = "couiTopBarExpand",
									) { page ->
										topBarContent(page)
									}
								}
							}
						}
					}
				},
				bottomBar = {
					if (!shouldUseNavigationRail() && navBarStyle != NavBarStyle.MIUIX_GLASS) {
						DesignBottomBar(
							navBarStyle = navBarStyle,
							navs = navs,
							pagerState = pagerState,
							coroutineScope = coroutineScope,
							isDarkTheme = isDarkTheme,
							couiBackdrop = couiBackdrop,
							miuixBackdrop = miuixBackdrop,
						)
					}
				},
				floatingActionButton = {
					val isFloatingOverlayBar = !useRail && navs.isNotEmpty() && (
						isFloatingMiuixGlass ||
							(navBarStyle == NavBarStyle.LIQUID_GLASS && isNavBarVisible)
					)
					val fabBottomOffset by androidx.compose.animation.core.animateDpAsState(
						targetValue = if (isFloatingOverlayBar) 84.dp else 0.dp,
						label = "couiFabBottomOffset",
					)
					Box(
						modifier = Modifier
							.align(Alignment.BottomEnd)
							.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + fabBottomOffset),
					) {
						floatingActionButton(pagerState.currentPage)
					}
				},
			) { innerPadding ->
				val bodyPadding = if (expandable) {
					scrollBehavior.state.contentPadding(innerPadding, density)
				} else innerPadding
				val bodyScrollModifier = if (expandable) {
					Modifier
						.nestedScroll(scrollBehavior.nestedScrollConnection)
						.nestedScroll(floatingNavBarScroll)
				} else {
					Modifier.nestedScroll(floatingNavBarScroll)
				}
				Box(
					modifier = Modifier
						.fillMaxSize()
						.then(bodyScrollModifier),
				) {
					SharedPagerBody(
						innerPadding = bodyPadding,
						tabs = tabs,
						navs = navs,
						pagerState = pagerState,
						userScrollEnabled = userScrollEnabled,
						beyondViewportPageCount = beyondViewportPageCount,
						isNestedScrollEnabled = isNestedScrollEnabled,
						useLiquidGlass = !useRail && navBarStyle == NavBarStyle.LIQUID_GLASS,
						isFloatingBottomBar = !useRail && (navBarStyle == NavBarStyle.COUI || navBarStyle == NavBarStyle.MIUIX_GLASS || navBarStyle == NavBarStyle.LIQUID_GLASS) && navs.isNotEmpty(),
						showNavigationRail = useRail,
						navBarStyle = navBarStyle,
						hasFab = hasFab,
						isDarkTheme = isDarkTheme,
						isNavBarVisible = isNavBarVisible,
						backdrop = backdrop,
						coroutineScope = coroutineScope,
						modifier = Modifier
							.couiBackdrop(couiBackdrop)
							.then(miuixModifier),
						bottomOverlay = {
							if (isFloatingMiuixGlass) {
								Box(
									modifier = Modifier
										.fillMaxWidth()
										.align(Alignment.BottomCenter),
									contentAlignment = Alignment.Center,
								) {
									DesignBottomBar(
										navBarStyle = navBarStyle,
										navs = navs,
										pagerState = pagerState,
										coroutineScope = coroutineScope,
										isDarkTheme = isDarkTheme,
										couiBackdrop = couiBackdrop,
										miuixBackdrop = miuixBackdrop,
									)
								}
							}
						},
						pageContent = pageContent,
					)
					SnackbarHost(
						hostState = snackbar,
						modifier = Modifier
							.align(Alignment.BottomCenter)
							.padding(bottom = innerPadding.calculateBottomPadding()),
					)
				}
			}
		}
	}
}

@Composable
private fun SharedPagerBody(
	innerPadding: PaddingValues,
	tabs: List<MenuItem>,
	navs: List<MenuItem>,
	pagerState: PagerState,
	userScrollEnabled: Boolean,
	beyondViewportPageCount: Int = 1,
	isNestedScrollEnabled: Boolean,
	useLiquidGlass: Boolean,
	isFloatingBottomBar: Boolean = false,
	showNavigationRail: Boolean = false,
	navBarStyle: NavBarStyle = NavBarStyle.MATERIAL3,
	hasFab: Boolean = false,
	isDarkTheme: Boolean,
	isNavBarVisible: Boolean,
	backdrop: LayerBackdrop,
	coroutineScope: CoroutineScope,
	modifier: Modifier,
	bottomOverlay: @Composable BoxScope.() -> Unit = {},
	pageContent: @Composable (Int) -> Unit,
) {
	val layoutDirection = LocalLayoutDirection.current
	val pagerPadding = if (isFloatingBottomBar) {
		PaddingValues(
			start = innerPadding.calculateLeftPadding(layoutDirection),
			top = innerPadding.calculateTopPadding(),
			end = innerPadding.calculateRightPadding(layoutDirection),
		)
	} else innerPadding
	val overlayPadding = when {
		isFloatingBottomBar && hasFab -> 160.dp
		isFloatingBottomBar || hasFab -> 88.dp
		else -> 0.dp
	}
	CompositionLocalProvider(LocalBottomOverlayPadding provides overlayPadding) {
		if (tabs.isNotEmpty() || navs.isNotEmpty()) {
			Box(modifier = Modifier.fillMaxSize()) {
				val pagerNestedScroll = if (isNestedScrollEnabled) {
					Modifier.nestedScroll(rememberNestedScrollInteropConnection())
				} else Modifier
				if (showNavigationRail && navs.isNotEmpty()) {
					DraggableNavigationRailHost(
						navBarStyle = navBarStyle,
						navs = navs,
						pagerState = pagerState,
						coroutineScope = coroutineScope,
						isDarkTheme = isDarkTheme,
						modifier = Modifier
							.fillMaxSize()
							.padding(pagerPadding),
					) { contentModifier ->
						HorizontalPager(
							state = pagerState,
							userScrollEnabled = userScrollEnabled,
							beyondViewportPageCount = beyondViewportPageCount,
							modifier = contentModifier
								.then(modifier)
								.then(pagerNestedScroll)
								.layerBackdrop(backdrop),
						) { page ->
							pageContent(page)
						}
					}
				} else {
					HorizontalPager(
						state = pagerState,
						userScrollEnabled = userScrollEnabled,
						beyondViewportPageCount = beyondViewportPageCount,
						modifier = Modifier
							.fillMaxSize()
							.then(modifier)
							.padding(pagerPadding)
							.then(pagerNestedScroll)
							.layerBackdrop(backdrop),
					) { page ->
						pageContent(page)
					}
				}
				bottomOverlay()
				if (useLiquidGlass && navs.isNotEmpty()) {
					AnimatedVisibility(
						visible = isNavBarVisible,
						enter = slideInVertically(initialOffsetY = { it }),
						exit = slideOutVertically(targetOffsetY = { it }),
						modifier = Modifier.align(Alignment.BottomCenter),
					) {
						Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
							LiquidBottomTabs(
								selectedTabIndex = { pagerState.targetPage },
								onTabSelected = { index ->
									coroutineScope.launch { pagerState.animateScrollToPage(index) }
								},
								backdrop = backdrop,
								tabsCount = navs.size,
								modifier = Modifier
									.widthIn(max = 450.dp)
									.padding(horizontal = 24.dp)
									.padding(bottom = 24.dp),
								isLightTheme = !isDarkTheme,
								onTabDrag = { position ->
									val clamped = position.coerceIn(0f, (navs.size - 1).toFloat())
									val page = clamped.toInt()
									pagerState.requestScrollToPage(page, clamped - page)
								},
							) {
								val unselectedColor = MaterialTheme.colorScheme.tertiary
								navs.forEachIndexed { index, navItem ->
									LiquidBottomTab(onClick = {
										coroutineScope.launch { pagerState.animateScrollToPage(index) }
									}) {
										CompositionLocalProvider(LocalContentColor provides unselectedColor) {
											navItem.icon?.invoke()
										}
										navItem.title?.let {
											Text(
												text = it,
												color = unselectedColor,
												style = MaterialTheme.typography.labelMedium,
												maxLines = 1,
											)
										}
									}
								}
							}
						}
					}
				}
			}
		} else {
			val scrollModifier = if (isNestedScrollEnabled) {
				Modifier
					.verticalScroll(rememberScrollState())
					.nestedScroll(rememberNestedScrollInteropConnection())
			} else Modifier
			Box(
				modifier = Modifier
					.fillMaxSize()
					.then(modifier)
					.padding(innerPadding)
					.then(scrollModifier),
			) {
				pageContent(0)
			}
		}
	}
}

@Composable
internal fun MaterialBottomBar(
	navs: List<MenuItem>,
	pagerState: PagerState,
	coroutineScope: CoroutineScope,
) {
	FlexibleBottomAppBar(scrollBehavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()) {
		navs.forEachIndexed { index, navItem ->
			NavigationBarItem(
				selected = pagerState.currentPage == index,
				label = { Text(text = navItem.title.orEmpty()) },
				onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
				icon = navItem.icon ?: {},
			)
		}
	}
}

@Composable
private fun Modifier.sharedModifierFor(
	sharedTransitionScope: SharedTransitionScope?,
	animatedVisibilityScope: AnimatedVisibilityScope?,
	sharedKey: Any,
): Modifier = if (
	LocalSharedTransitionEnabled.current &&
	sharedTransitionScope != null &&
	animatedVisibilityScope != null
) {
	with(sharedTransitionScope) {
		this@sharedModifierFor.sharedBounds(
			sharedContentState = rememberSharedContentState(key = sharedKey),
			animatedVisibilityScope = animatedVisibilityScope,
		)
	}
} else this
