package com.miyuyan.sysuer.theme.design

import android.os.Build
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as CouiMenu
import com.miyuyan.preference.simplemenu.SimpleMenuPopup
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout
import top.yukonga.miuix.kmp.window.WindowListPopup

/**
 * 顶栏/容器菜单槽位自动注入的锚点窗口坐标，供未显式传递 `anchorBounds` 的 [DesignPopupMenu] 使用。
 */
internal val LocalDesignMenuAnchorBounds = compositionLocalOf<IntRect?> { null }

/**
 * 监听组件在窗口坐标系内的矩形边界并回调为 [IntRect]，供 [DesignPopupMenu] 定位。
 */
fun Modifier.onAnchorBoundsChanged(onChanged: (IntRect) -> Unit): Modifier =
	onGloballyPositioned { coordinates ->
		val bounds = coordinates.boundsInWindow()
		onChanged(
			IntRect(
				bounds.left.roundToInt(),
				bounds.top.roundToInt(),
				bounds.right.roundToInt(),
				bounds.bottom.roundToInt(),
			)
		)
	}

/**
 * 计算 COUI 菜单在 edge-to-edge 窗口下的安全最大高度，避免 `CouiMenuPositionProvider`
 * 在菜单过高时回退到屏幕垂直居中导致顶部被状态栏遮挡。
 */
@Composable
internal fun couiMenuMaxHeight(): Dp {
	val density = LocalDensity.current
	val windowHeightDp = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
	val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
	val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
	val safeMargin = maxOf(statusTop + 16.dp, 48.dp) + maxOf(navBottom + 16.dp, 48.dp)
	return (windowHeightDp - safeMargin).coerceAtLeast(160.dp)
}

/**
 * 统一弹窗菜单项模型。
 */
data class DesignMenuItem(
	val text: String,
	val selected: Boolean = false,
	val enabled: Boolean = true,
	val onClick: () -> Unit,
)

/**
 * 三风格统一弹窗菜单：
 * - Material 3：使用 `:compose-preference` 提供的 [SimpleMenuPopup]（Compose 版 MaterialPopupMenu）。
 * - Miuix：使用原生 [WindowListPopup] + [DropdownImpl]。
 * - COUI (API 31+)：使用原生 [CouiMenu]。
 */
@Composable
fun DesignPopupMenu(
	expanded: Boolean,
	onDismissRequest: () -> Unit,
	items: List<DesignMenuItem>,
	anchorBounds: IntRect = IntRect.Zero,
) {
	if (!expanded || items.isEmpty()) return
	val effectiveAnchor = if (anchorBounds != IntRect.Zero) anchorBounds
	else LocalDesignMenuAnchorBounds.current ?: IntRect.Zero

	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val backdrop = LocalMiuixBackdrop.current
			if (LocalMiuixGlassEnabled.current && backdrop != null) {
				val mounted = remember { mutableStateOf(true) }
				val anchorRect = Rect(
					left = effectiveAnchor.left.toFloat(),
					top = effectiveAnchor.top.toFloat(),
					right = effectiveAnchor.right.toFloat(),
					bottom = effectiveAnchor.bottom.toFloat(),
				)
				PopupLayout(
					visible = mounted,
					enableWindowDim = false,
					enableBackHandler = false,
					enterTransition = EnterTransition.None,
					exitTransition = ExitTransition.None,
				) {
					Box(modifier = Modifier.fillMaxSize()) {
						GlassDropdownPopup(
							show = true,
							onDismissRequest = onDismissRequest,
							anchorBounds = anchorRect,
							backdrop = backdrop,
						) {
							items.forEach { item ->
								GlassPopupItem(
									text = item.text,
									selected = item.selected,
									enabled = item.enabled,
									onClick = {
										onDismissRequest()
										item.onClick()
									},
								)
							}
						}
					}
				}
			} else {
				WindowListPopup(
					show = true,
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
						items.forEachIndexed { index, item ->
							DropdownImpl(
								text = item.text,
								optionSize = items.size,
								isSelected = item.selected,
								index = index,
								enabled = item.enabled,
								onSelectedIndexChange = {
									onDismissRequest()
									item.onClick()
								},
							)
						}
					}
				}
			}
		}

		UiStyle.COUI -> {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				val menuItems = remember(items) {
					items.mapIndexed { idx, item ->
						CouiMenuItem(
							value = idx,
							text = item.text,
							selected = item.selected,
							enabled = item.enabled,
						)
					}
				}
				CouiMenu(
					modifier = Modifier.heightIn(max = couiMenuMaxHeight()),
					expanded = true,
					onDismissRequest = onDismissRequest,
					items = menuItems,
					showSelectionCheckmark = items.any { it.selected },
					onItemClick = { clicked ->
						onDismissRequest()
						items.getOrNull(clicked.value)?.onClick?.invoke()
					},
				)
			} else {
				MaterialSimplePopupFallback(items, effectiveAnchor, onDismissRequest)
			}
		}

		else -> MaterialSimplePopupFallback(items, effectiveAnchor, onDismissRequest)
	}
}

@Composable
private fun MaterialSimplePopupFallback(
	items: List<DesignMenuItem>,
	anchorBounds: IntRect,
	onDismissRequest: () -> Unit,
) {
	val entries = remember(items) { items.map { it.text } }
	val selectedIndex = remember(items) { items.indexOfFirst { it.selected }.takeIf { it >= 0 } }
	SimpleMenuPopup(
		entries = entries,
		selectedIndex = selectedIndex,
		anchorBounds = anchorBounds,
		onDismiss = onDismissRequest,
	) { index ->
		items.getOrNull(index)?.takeIf { it.enabled }?.onClick?.invoke()
	}
}
