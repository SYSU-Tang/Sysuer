package com.miyuyan.sysuer.theme.design

import android.content.res.Configuration
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.graphics.drawable.toDrawable
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.theme.CouiTheme
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import io.github.suqi8.coui.kmp.theme.COUITheme
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.window.WindowDialog
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.progressbar.ProgressBar as CouiProgressBar
import com.itos.coui.text.Text as CouiText
import io.github.suqi8.coui.kmp.basic.Card as SuqiCard
import io.github.suqi8.coui.kmp.basic.CardDefaults as SuqiCardDefaults
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator as SuqiLinearProgressIndicator
import io.github.suqi8.coui.kmp.utils.PressFeedbackType as SuqiPressFeedbackType
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.glass.GlassCard as MiuixGlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults as MiuixGlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog as MiuixGlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton as MiuixGlassDialogButton

/**
 * 三风格统一的卡片原语：
 * - Material 3：透传原生 [Card] / [ElevatedCard] / [OutlinedCard]。
 * - Miuix：使用原生 squircle [MiuixCard]（点击态使用 [PressFeedbackType.Sink]）。
 * - COUI (API 31+)：使用 ColorOS [CouiPageDefaults.shape] 圆角表面与 [couiButtonFeedback]。
 *
 * 若调用方显式指定了自定义 `containerColor`（不同于当前 Material 默认卡片色），在 Miuix/COUI 下也会予以保留。
 */
@Composable
fun DesignCard(
	modifier: Modifier = Modifier,
	shape: Shape = CardDefaults.shape,
	colors: CardColors = CardDefaults.cardColors(),
	elevation: CardElevation = CardDefaults.cardElevation(),
	border: BorderStroke? = null,
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val defaultM3 = CardDefaults.cardColors().containerColor
			val hasCustomColor = colors.containerColor != defaultM3 && colors.containerColor != Color.Unspecified
			val isSharp = shape == RoundedCornerShape(0.dp)
			val insideGlass = LocalInsideMiuixGlassSurface.current
			val cornerRadius = if (isSharp) 0.dp else if (insideGlass) MiuixGlassCardDefaults.CornerRadius else MiuixCardDefaults.CornerRadius
			val cardModifier = modifier.then(
				if (border != null) Modifier.border(border, RoundedCornerShape(cornerRadius))
				else Modifier
			)
			val cardContent: @Composable ColumnScope.() -> Unit = {
				CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
					content()
				}
			}
			if (insideGlass) {
				MiuixGlassCard(
					modifier = cardModifier,
					cornerRadius = cornerRadius,
					insideMargin = PaddingValues(0.dp),
					colors = if (hasCustomColor) MiuixGlassCardDefaults.colors(color = colors.containerColor) else MiuixGlassCardDefaults.colors(),
					content = cardContent,
				)
			} else {
				val resolvedColor = if (hasCustomColor) colors.containerColor else MiuixTheme.colorScheme.surfaceContainer
				MiuixCard(
					modifier = cardModifier,
					cornerRadius = cornerRadius,
					insideMargin = PaddingValues(0.dp),
					colors = MiuixCardDefaults.defaultColors(color = resolvedColor),
					content = cardContent,
				)
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultM3 = CardDefaults.cardColors().containerColor
			val resolvedColor = if (colors.containerColor != defaultM3 && colors.containerColor != Color.Unspecified) {
				colors.containerColor
			} else CouiTheme.colorScheme.card
			CouiCardSurface(
				modifier = modifier,
				containerColor = resolvedColor,
				shapeOverride = shape.takeIf { it == RoundedCornerShape(0.dp) },
				border = border,
				onClick = null,
				enabled = true,
				content = content,
			)
		} else {
			Card(modifier = modifier, shape = shape, colors = colors, elevation = elevation, border = border, content = content)
		}

		else -> Card(
			modifier = modifier,
			shape = shape,
			colors = colors,
			elevation = elevation,
			border = border,
			content = content,
		)
	}
}

@Composable
fun DesignCard(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = CardDefaults.shape,
	colors: CardColors = CardDefaults.cardColors(),
	elevation: CardElevation = CardDefaults.cardElevation(),
	border: BorderStroke? = null,
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val defaultM3 = CardDefaults.cardColors().containerColor
			val resolvedColor = if (colors.containerColor != defaultM3 && colors.containerColor != Color.Unspecified) {
				colors.containerColor
			} else MiuixTheme.colorScheme.surfaceContainer
			val isSharp = shape == RoundedCornerShape(0.dp)
			MiuixCard(
				modifier = modifier,
				cornerRadius = if (isSharp) 0.dp else MiuixCardDefaults.CornerRadius,
				insideMargin = PaddingValues(0.dp),
				colors = MiuixCardDefaults.defaultColors(color = resolvedColor),
				pressFeedbackType = if (enabled) PressFeedbackType.Sink else PressFeedbackType.None,
				showIndication = enabled,
				onClick = if (enabled) onClick else null,
				content = {
					CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
						content()
					}
				},
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultM3 = CardDefaults.cardColors().containerColor
			val resolvedColor = if (colors.containerColor != defaultM3 && colors.containerColor != Color.Unspecified) {
				colors.containerColor
			} else CouiTheme.colorScheme.card
			CouiCardSurface(
				modifier = modifier,
				containerColor = resolvedColor,
				shapeOverride = shape.takeIf { it == RoundedCornerShape(0.dp) },
				border = border,
				onClick = onClick,
				enabled = enabled,
				content = content,
			)
		} else {
			Card(onClick = onClick, modifier = modifier, enabled = enabled, shape = shape, colors = colors, elevation = elevation, border = border, content = content)
		}

		else -> Card(
			onClick = onClick,
			modifier = modifier,
			enabled = enabled,
			shape = shape,
			colors = colors,
			elevation = elevation,
			border = border,
			content = content,
		)
	}
}

@Composable
fun DesignElevatedCard(
	modifier: Modifier = Modifier,
	shape: Shape = CardDefaults.elevatedShape,
	colors: CardColors = CardDefaults.elevatedCardColors(),
	elevation: CardElevation = CardDefaults.elevatedCardElevation(),
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> {
			val defaultElevated = CardDefaults.elevatedCardColors().containerColor
			val customColor = colors.containerColor.takeIf { it != defaultElevated && it != Color.Unspecified }
			DesignCard(
				modifier = modifier,
				shape = shape,
				colors = if (customColor != null) CardDefaults.cardColors(containerColor = customColor) else CardDefaults.cardColors(),
				content = content,
			)
		}

		else -> ElevatedCard(
			modifier = modifier,
			shape = shape,
			colors = colors,
			elevation = elevation,
			content = content,
		)
	}
}

@Composable
fun DesignElevatedCard(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = CardDefaults.elevatedShape,
	colors: CardColors = CardDefaults.elevatedCardColors(),
	elevation: CardElevation = CardDefaults.elevatedCardElevation(),
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> {
			val defaultElevated = CardDefaults.elevatedCardColors().containerColor
			val customColor = colors.containerColor.takeIf { it != defaultElevated && it != Color.Unspecified }
			DesignCard(
				onClick = onClick,
				modifier = modifier,
				enabled = enabled,
				shape = shape,
				colors = if (customColor != null) CardDefaults.cardColors(containerColor = customColor) else CardDefaults.cardColors(),
				content = content,
			)
		}

		else -> ElevatedCard(
			onClick = onClick,
			modifier = modifier,
			enabled = enabled,
			shape = shape,
			colors = colors,
			elevation = elevation,
			content = content,
		)
	}
}

@Composable
fun DesignOutlinedCard(
	modifier: Modifier = Modifier,
	shape: Shape = CardDefaults.outlinedShape,
	colors: CardColors = CardDefaults.outlinedCardColors(),
	elevation: CardElevation = CardDefaults.outlinedCardElevation(),
	border: BorderStroke = CardDefaults.outlinedCardBorder(),
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val defaultOutlined = CardDefaults.outlinedCardColors().containerColor
			val customColor = colors.containerColor.takeIf { it != defaultOutlined && it != Color.Unspecified }
			DesignCard(
				modifier = modifier,
				shape = shape,
				colors = if (customColor != null) CardDefaults.cardColors(containerColor = customColor) else CardDefaults.cardColors(),
				border = BorderStroke(border.width, MiuixTheme.colorScheme.dividerLine),
				content = content,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultOutlined = CardDefaults.outlinedCardColors().containerColor
			val customColor = colors.containerColor.takeIf { it != defaultOutlined && it != Color.Unspecified }
			DesignCard(
				modifier = modifier,
				shape = shape,
				colors = if (customColor != null) CardDefaults.cardColors(containerColor = customColor) else CardDefaults.cardColors(),
				border = BorderStroke(border.width, CouiTheme.colorScheme.outlineVariant),
				content = content,
			)
		} else {
			OutlinedCard(modifier = modifier, shape = shape, colors = colors, elevation = elevation, border = border, content = content)
		}

		else -> OutlinedCard(
			modifier = modifier,
			shape = shape,
			colors = colors,
			elevation = elevation,
			border = border,
			content = content,
		)
	}
}

@Composable
fun DesignOutlinedCard(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = CardDefaults.outlinedShape,
	colors: CardColors = CardDefaults.outlinedCardColors(),
	elevation: CardElevation = CardDefaults.outlinedCardElevation(),
	border: BorderStroke = CardDefaults.outlinedCardBorder(enabled),
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val defaultOutlined = CardDefaults.outlinedCardColors().containerColor
			val customColor = colors.containerColor.takeIf { it != defaultOutlined && it != Color.Unspecified }
			DesignCard(
				onClick = onClick,
				modifier = modifier,
				enabled = enabled,
				shape = shape,
				colors = if (customColor != null) CardDefaults.cardColors(containerColor = customColor) else CardDefaults.cardColors(),
				border = BorderStroke(border.width, MiuixTheme.colorScheme.dividerLine),
				content = content,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultOutlined = CardDefaults.outlinedCardColors().containerColor
			val customColor = colors.containerColor.takeIf { it != defaultOutlined && it != Color.Unspecified }
			DesignCard(
				onClick = onClick,
				modifier = modifier,
				enabled = enabled,
				shape = shape,
				colors = if (customColor != null) CardDefaults.cardColors(containerColor = customColor) else CardDefaults.cardColors(),
				border = BorderStroke(border.width, CouiTheme.colorScheme.outlineVariant),
				content = content,
			)
		} else {
			OutlinedCard(onClick = onClick, modifier = modifier, enabled = enabled, shape = shape, colors = colors, elevation = elevation, border = border, content = content)
		}

		else -> OutlinedCard(
			onClick = onClick,
			modifier = modifier,
			enabled = enabled,
			shape = shape,
			colors = colors,
			elevation = elevation,
			border = border,
			content = content,
		)
	}
}

@Composable
private fun CouiCardSurface(
	modifier: Modifier,
	containerColor: Color,
	shapeOverride: Shape? = null,
	border: BorderStroke?,
	onClick: (() -> Unit)?,
	enabled: Boolean,
	content: @Composable ColumnScope.() -> Unit,
) {
	if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
	val cornerRadius = if (shapeOverride == RoundedCornerShape(0.dp)) 0.dp else SuqiCardDefaults.CornerRadius
	val borderShape = shapeOverride ?: RoundedCornerShape(cornerRadius)
	val bg = containerColor.takeOrElse { COUITheme.colorScheme.cardBackground }
	val cardModifier = modifier.then(
		if (border != null) Modifier.border(border, borderShape) else Modifier
	)
	val cardContent: @Composable ColumnScope.() -> Unit = {
		CompositionLocalProvider(LocalContentColor provides CouiTheme.colorScheme.onSurface) {
			content()
		}
	}
	if (onClick != null) {
		SuqiCard(
			modifier = cardModifier,
			cornerRadius = cornerRadius,
			insideMargin = PaddingValues(0.dp),
			colors = SuqiCardDefaults.defaultColors(
				color = bg,
				contentColor = COUITheme.colorScheme.labelPrimary,
			),
			pressFeedbackType = if (enabled) SuqiPressFeedbackType.Sink else SuqiPressFeedbackType.None,
			onClick = if (enabled) onClick else null,
			content = cardContent,
		)
	} else {
		SuqiCard(
			modifier = cardModifier,
			cornerRadius = cornerRadius,
			insideMargin = PaddingValues(0.dp),
			colors = SuqiCardDefaults.defaultColors(
				color = bg,
				contentColor = COUITheme.colorScheme.labelPrimary,
			),
			content = cardContent,
		)
	}
}

/**
 * 弹窗按钮语义层级，统一映射至 Material 3 / Miuix / COUI 原生样式。
 */
enum class DialogActionRole {
	Normal,
	Primary,
	Destructive,
}

/**
 * 统一的弹窗动作描述，供 [DesignAlertDialog] 底部按钮区规范渲染。
 */
data class DialogAction(
	val text: String,
	val onClick: () -> Unit,
	val enabled: Boolean = true,
	val role: DialogActionRole = DialogActionRole.Normal,
)

/**
 * 将动作列表编排为 COUI `Dialog(actionRows = ...)` 合法的 1..[maxRows] 行结构：
 * - 1~2 个按钮单行横排；
 * - 3~[maxRows] 个按钮单列竖排；
 * - 超出 [maxRows] 个时将多余项两两合并，确保绝不触发行数越界异常。
 */
internal fun <T> buildDialogActionRows(actions: List<T>, maxRows: Int = 4): List<List<T>> {
	if (actions.isEmpty()) return emptyList()
	if (actions.size <= 2) return listOf(actions)
	if (actions.size <= maxRows) return actions.map { listOf(it) }
	val rows = mutableListOf<List<T>>()
	var index = 0
	while (index < actions.size) {
		val remainingItems = actions.size - index
		val remainingRows = maxRows - rows.size
		if (remainingRows <= 1) {
			rows.add(actions.subList(index, actions.size))
			break
		}
		val takeCount = if (remainingItems > remainingRows) 2 else 1
		rows.add(actions.subList(index, index + takeCount))
		index += takeCount
	}
	return rows
}

/**
 * 规避 `coui:17.0.2` 原生 `Dialog` 在横屏下硬编码 `landscapeMaxHeight = 306.dp`（平板与多按钮弹窗会被压到 274.dp，
 * 导致 3~4 行竖排按钮占满高度、正文被挤没/遮住）的布局参数。
 */
internal data class CouiDialogLayoutPolicy(
	val useAdaptiveDialog: Boolean,
	val maxCardHeightDp: Int,
	val maxActionRows: Int,
	val centerPlacement: Boolean,
)

internal fun resolveCouiDialogLayout(
	isLandscape: Boolean,
	screenHeightDp: Int,
	actionCount: Int,
): CouiDialogLayoutPolicy {
	if (!isLandscape) {
		return CouiDialogLayoutPolicy(
			useAdaptiveDialog = false,
			maxCardHeightDp = 600,
			maxActionRows = 4,
			centerPlacement = false,
		)
	}
	val isTallLandscape = screenHeightDp >= 560
	if (isTallLandscape) {
		val maxHeight = minOf(632, (screenHeightDp * 0.85f).toInt()).coerceAtLeast(306)
		return CouiDialogLayoutPolicy(
			useAdaptiveDialog = true,
			maxCardHeightDp = maxHeight,
			maxActionRows = 4,
			centerPlacement = true,
		)
	}
	val compactMaxHeight = minOf(306, (screenHeightDp * 0.85f).toInt()).coerceAtLeast(240)
	return CouiDialogLayoutPolicy(
		useAdaptiveDialog = actionCount >= 3,
		maxCardHeightDp = compactMaxHeight,
		maxActionRows = if (actionCount >= 3) 2 else 4,
		centerPlacement = true,
	)
}

/**
 * 三风格（Material 3 / Miuix HyperOS 3 & 4 / COUI）统一的弹窗与底部弹层内边距规范。
 */
object DesignOverlayDefaults {
	/** 弹窗正文水平内边距（对齐 M3 AlertDialog、Miuix DialogDefaults 与 COUI contentPadding） */
	val DialogContentHorizontalPadding = 24.dp

	/** COUI 弹窗正文上边距：与 titleBottom(6dp) 叠加为 12dp，对齐 Miuix title→content 间距 */
	val DialogContentTopPadding = 6.dp

	/** COUI 弹窗正文下边距：与 buttonTopPadding(4dp) 叠加为 16dp，对齐 Miuix 正文→按钮间距 */
	val DialogContentBottomPadding = 12.dp

	/** 弹窗正文与操作按钮区的统一垂直间距 */
	val DialogContentToActionsSpacing = 16.dp

	/** Miuix 弹窗统一内边距 */
	val DialogInsideMargin = DpSize(DialogContentHorizontalPadding, DialogContentHorizontalPadding)

	/** 底部弹层正文容器内边距：统一置 0dp，由子内容自行控制水平边距，避免 Miuix 默认 24dp 叠加双层留白 */
	val SheetBodyInsideMargin = DpSize(0.dp, 0.dp)

	/** 底部弹层标题栏水平内边距（对齐 COUI SheetToolbar.toolbarHorizontalPadding） */
	val SheetHeaderHorizontalPadding = 16.dp

	/** 底部弹层底部安全留白（位于系统导航栏 inset 之上） */
	val SheetBottomPadding = 16.dp
}

/**
 * 三风格统一的弹窗原语（常规 1~3 按钮便捷重载），按 [LocalUiStyle] 自动分派至
 * Material 3 / Miuix / COUI 原生弹窗，并保证 COUI 弹窗内置规范内边距与主次按钮层级。
 */
@Composable
fun DesignAlertDialog(
	title: String,
	onDismissRequest: () -> Unit,
	confirmText: String,
	onConfirm: () -> Unit,
	confirmEnabled: Boolean = true,
	dismissText: String? = null,
	onDismiss: (() -> Unit)? = null,
	dismissEnabled: Boolean = true,
	neutralText: String? = null,
	onNeutral: (() -> Unit)? = null,
	neutralRole: DialogActionRole = DialogActionRole.Normal,
	properties: DialogProperties = DialogProperties(),
	content: @Composable () -> Unit,
) {
	val confirmAction = DialogAction(
		text = confirmText,
		onClick = onConfirm,
		enabled = confirmEnabled,
		role = DialogActionRole.Primary,
	)
	val dismissAction = if (dismissText != null && onDismiss != null) {
		DialogAction(
			text = dismissText,
			onClick = onDismiss,
			enabled = dismissEnabled,
			role = DialogActionRole.Normal,
		)
	} else null
	val neutralAction = if (neutralText != null && onNeutral != null) {
		DialogAction(
			text = neutralText,
			onClick = onNeutral,
			role = neutralRole,
		)
	} else null

	val actions = if (neutralAction == null) {
		listOfNotNull(dismissAction, confirmAction)
	} else {
		listOfNotNull(confirmAction, neutralAction, dismissAction)
	}

	DesignAlertDialog(
		title = title,
		onDismissRequest = onDismissRequest,
		actions = actions,
		properties = properties,
		content = content,
	)
}

/**
 * 支持任意数量动作按钮的统一弹窗原语：
 * - Material 3：≤2 个按钮使用原生 `dismissButton`/`confirmButton`；≥3 个使用右对齐 `FlowRow`。
 * - Miuix (HyperOS 3 / 4)：≤2 个按钮横向等分；≥3 个按钮纵向堆叠。
 * - COUI (API 31+)：正文自动内置 `CouiDialogDefaults.contentPadding`（24dp）水平内边距与上下留白，
 *   按钮区使用官方 `actionRows` 与 `Primary` / `Secondary` / 警示色层级。
 */
@Composable
fun DesignAlertDialog(
	title: String,
	onDismissRequest: () -> Unit,
	actions: List<DialogAction>,
	properties: DialogProperties = DialogProperties(),
	content: @Composable () -> Unit,
) {
	require(actions.isNotEmpty()) { "Dialog actions must not be empty" }
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val miuixBackdrop = LocalMiuixBackdrop.current
			if (LocalMiuixGlassEnabled.current && miuixBackdrop != null) {
				MiuixGlassDialog(
					show = true,
					title = title,
					backdrop = miuixBackdrop,
					insideMargin = DesignOverlayDefaults.DialogInsideMargin,
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						Box(modifier = Modifier.weight(1f, fill = false)) {
							CompositionLocalProvider(
								LocalInsideMiuixGlassSurface provides true,
								LocalContentColor provides MiuixTheme.colorScheme.onSurface,
							) {
								content()
							}
						}
						Spacer(modifier = Modifier.height(DesignOverlayDefaults.DialogContentToActionsSpacing))
						MiuixGlassDialogActions(actions)
					}
				}
			} else {
				WindowDialog(
					show = true,
					title = title,
					insideMargin = DesignOverlayDefaults.DialogInsideMargin,
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						Box(modifier = Modifier.weight(1f, fill = false)) {
							CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
								content()
							}
						}
						Spacer(modifier = Modifier.height(DesignOverlayDefaults.DialogContentToActionsSpacing))
						MiuixWindowDialogActions(actions)
					}
				}
			}
		}

		UiStyle.COUI -> {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				val dark = CouiTheme.isDark
				val dialogColors = CouiDialogDefaults.themeColors(dark)
				val neutralSurface = if (dark) Color(0x1AFFFFFF) else Color(0x14000000)
				val destructiveColors = CouiButtonColors(
					surface = neutralSurface,
					content = dialogColors.destructive,
					disabledSurface = neutralSurface,
					disabledContent = dialogColors.disabledAction,
				)
				val couiActions = actions.map { action ->
					when (action.role) {
						DialogActionRole.Primary -> CouiDialogAction(
							text = action.text,
							onClick = action.onClick,
							enabled = action.enabled,
							style = CouiDialogActionStyle.Primary,
						)
						DialogActionRole.Destructive -> CouiDialogAction(
							text = action.text,
							onClick = action.onClick,
							enabled = action.enabled,
							style = CouiDialogActionStyle.Secondary,
							colors = destructiveColors,
						)
						DialogActionRole.Normal -> CouiDialogAction(
							text = action.text,
							onClick = action.onClick,
							enabled = action.enabled,
							style = CouiDialogActionStyle.Secondary,
						)
					}
				}
				val configuration = LocalConfiguration.current
				val layoutPolicy = resolveCouiDialogLayout(
					isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE,
					screenHeightDp = configuration.screenHeightDp,
					actionCount = couiActions.size,
				)
				val actionRows = buildDialogActionRows(couiActions, maxRows = layoutPolicy.maxActionRows)
				if (layoutPolicy.useAdaptiveDialog) {
					CouiAdaptiveDialog(
						onDismissRequest = onDismissRequest,
						title = title,
						actionRows = actionRows,
						dark = dark,
						maxCardHeightDp = layoutPolicy.maxCardHeightDp,
						centerPlacement = layoutPolicy.centerPlacement,
						properties = properties,
						content = content,
					)
				} else {
					CouiDialog(
						onDismissRequest = onDismissRequest,
						title = title,
						properties = DialogProperties(
							dismissOnBackPress = properties.dismissOnBackPress,
							dismissOnClickOutside = properties.dismissOnClickOutside,
							usePlatformDefaultWidth = false,
						),
						actionRows = actionRows,
					) {
						Box(
							modifier = Modifier
								.fillMaxWidth()
								.padding(
									start = DesignOverlayDefaults.DialogContentHorizontalPadding,
									end = DesignOverlayDefaults.DialogContentHorizontalPadding,
									top = DesignOverlayDefaults.DialogContentTopPadding,
									bottom = DesignOverlayDefaults.DialogContentBottomPadding,
								),
						) {
							CompositionLocalProvider(
								LocalBottomSheetProvidesScroll provides true,
								LocalContentColor provides CouiTheme.colorScheme.onSurface,
							) {
								content()
							}
						}
					}
				}
			} else {
				Material3DialogFallback(title, onDismissRequest, actions, properties, content)
			}
		}

		else -> {
			Material3DialogFallback(title, onDismissRequest, actions, properties, content)
		}
	}
}

@Composable
private fun CouiAdaptiveDialog(
	onDismissRequest: () -> Unit,
	title: String,
	actionRows: List<List<CouiDialogAction>>,
	dark: Boolean,
	maxCardHeightDp: Int,
	centerPlacement: Boolean,
	properties: DialogProperties,
	content: @Composable () -> Unit,
) {
	val dialogColors = CouiDialogDefaults.themeColors(dark)
	val primaryColors = CouiButtonDefaults.primaryColors(dark)
	val secondaryColors = CouiButtonDefaults.secondaryColors(dark)
	val maxCardHeight = maxCardHeightDp.dp
	Dialog(
		onDismissRequest = onDismissRequest,
		properties = DialogProperties(
			dismissOnBackPress = properties.dismissOnBackPress,
			dismissOnClickOutside = properties.dismissOnClickOutside,
			usePlatformDefaultWidth = false,
		),
	) {
		val window = (LocalView.current.parent as? DialogWindowProvider)?.window
		SideEffect {
			window?.apply {
				setGravity(
					if (centerPlacement) Gravity.CENTER
					else Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
				)
				setBackgroundDrawable(android.graphics.Color.TRANSPARENT.toDrawable())
				setDimAmount(dialogColors.dimAmount)
				addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
			}
		}
		Box(
			modifier = Modifier
				.widthIn(max = CouiDialogDefaults.maxWidth)
				.fillMaxWidth()
				.padding(
					horizontal = CouiDialogDefaults.horizontalMargin,
					vertical = if (centerPlacement) 16.dp else CouiDialogDefaults.bottomMargin,
				)
				.heightIn(max = maxCardHeight)
				.clip(CouiDialogDefaults.shape)
				.background(dialogColors.surface),
		) {
			Column(modifier = Modifier.fillMaxWidth()) {
				if (title.isNotEmpty()) {
					Box(
						modifier = Modifier
							.fillMaxWidth()
							.padding(
								start = CouiDialogDefaults.contentPadding,
								end = CouiDialogDefaults.contentPadding,
								top = CouiDialogDefaults.titleTop,
								bottom = CouiDialogDefaults.titleBottom,
							),
					) {
						Text(
							text = title,
							color = dialogColors.title,
							fontSize = 18.sp,
							fontWeight = FontWeight.SemiBold,
							textAlign = TextAlign.Center,
							modifier = Modifier
								.fillMaxWidth()
								.heightIn(max = 120.dp)
								.verticalScroll(rememberScrollState()),
						)
					}
				}
				Box(
					modifier = Modifier
						.weight(1f, fill = false)
						.fillMaxWidth()
						.verticalScroll(rememberScrollState())
						.padding(
							start = DesignOverlayDefaults.DialogContentHorizontalPadding,
							end = DesignOverlayDefaults.DialogContentHorizontalPadding,
							top = DesignOverlayDefaults.DialogContentTopPadding,
							bottom = DesignOverlayDefaults.DialogContentBottomPadding,
						),
				) {
					CompositionLocalProvider(
						LocalBottomSheetProvidesScroll provides true,
						LocalContentColor provides CouiTheme.colorScheme.onSurface,
					) {
						content()
					}
				}
				Column(
					modifier = Modifier
						.fillMaxWidth()
						.heightIn(max = maxCardHeight * 0.55f)
						.verticalScroll(rememberScrollState())
						.padding(
							start = CouiDialogDefaults.buttonEdgePadding,
							end = CouiDialogDefaults.buttonEdgePadding,
							top = CouiDialogDefaults.buttonTopPadding,
							bottom = CouiDialogDefaults.buttonBottomPadding,
						),
					verticalArrangement = Arrangement.spacedBy(CouiDialogDefaults.buttonInsidePadding * 2),
				) {
					actionRows.forEach { row ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(CouiDialogDefaults.buttonInsidePadding * 2),
						) {
							row.forEach { action ->
								val actionColors = action.colors ?: when (action.style) {
									CouiDialogActionStyle.Primary -> primaryColors
									else -> secondaryColors
								}
								CouiButton(
									onClick = action.onClick,
									enabled = action.enabled,
									dark = dark,
									style = action.style,
									colors = actionColors,
									modifier = Modifier
										.weight(1f)
										.heightIn(min = CouiDialogDefaults.buttonHeight),
								) {
									CouiText(
										text = action.text,
										kind = CouiTextKind.Button,
										color = if (action.enabled) actionColors.content else actionColors.disabledContent,
										maxLines = 2,
										overflow = TextOverflow.Ellipsis,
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
private fun MiuixGlassDialogActions(actions: List<DialogAction>) {
	val itemContent: @Composable (DialogAction, Modifier) -> Unit = { action, itemModifier ->
		val glassRole = when (action.role) {
			DialogActionRole.Primary -> GlassDialogButtonRole.Primary
			DialogActionRole.Destructive -> GlassDialogButtonRole.Destructive
			DialogActionRole.Normal -> GlassDialogButtonRole.Normal
		}
		val buttonColors = GlassDialogButtonDefaults.buttonColors(glassRole)
		val textColor = if (action.enabled) buttonColors.contentColor else buttonColors.disabledContentColor
		MiuixGlassDialogButton(
			onClick = action.onClick,
			enabled = action.enabled,
			role = glassRole,
			colors = buttonColors,
			modifier = itemModifier,
		) {
			CompositionLocalProvider(LocalContentColor provides textColor) {
				Text(
					text = action.text,
					color = textColor,
					style = MiuixTheme.textStyles.button,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
	if (actions.size <= 2) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(12.dp),
		) {
			actions.forEach { action -> itemContent(action, Modifier.weight(1f)) }
		}
	} else {
		Column(
			modifier = Modifier.fillMaxWidth(),
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			actions.forEach { action -> itemContent(action, Modifier.fillMaxWidth()) }
		}
	}
}

@Composable
private fun MiuixWindowDialogActions(actions: List<DialogAction>) {
	val itemContent: @Composable (DialogAction, Modifier) -> Unit = { action, itemModifier ->
		MiuixTextButton(
			text = action.text,
			onClick = action.onClick,
			enabled = action.enabled,
			modifier = itemModifier,
			colors = when (action.role) {
				DialogActionRole.Primary -> MiuixButtonDefaults.textButtonColorsPrimary()
				DialogActionRole.Destructive -> MiuixButtonDefaults.textButtonColors(
					textColor = MiuixTheme.colorScheme.error,
				)
				DialogActionRole.Normal -> MiuixButtonDefaults.textButtonColors()
			},
		)
	}
	if (actions.size <= 2) {
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(12.dp),
		) {
			actions.forEach { action -> itemContent(action, Modifier.weight(1f)) }
		}
	} else {
		Column(
			modifier = Modifier.fillMaxWidth(),
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			actions.forEach { action -> itemContent(action, Modifier.fillMaxWidth()) }
		}
	}
}

/**
 * 供需要自定义多按钮行/复杂布局的弹窗使用，Miuix 下呈现原生 [WindowDialog]，COUI/M3 下呈现同步配色的 [AlertDialog]。
 */
@Composable
fun DesignCustomDialog(
	onDismissRequest: () -> Unit,
	title: String? = null,
	properties: DialogProperties = DialogProperties(),
	confirmButton: @Composable () -> Unit,
	dismissButton: (@Composable () -> Unit)? = null,
	content: @Composable () -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val miuixBackdrop = LocalMiuixBackdrop.current
			if (LocalMiuixGlassEnabled.current && miuixBackdrop != null) {
				MiuixGlassDialog(
					show = true,
					title = title,
					backdrop = miuixBackdrop,
					insideMargin = DesignOverlayDefaults.DialogInsideMargin,
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						CompositionLocalProvider(
							LocalInsideMiuixGlassSurface provides true,
							LocalContentColor provides MiuixTheme.colorScheme.onSurface,
						) {
							content()
						}
						Spacer(modifier = Modifier.height(DesignOverlayDefaults.DialogContentToActionsSpacing))
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.End,
						) {
							dismissButton?.invoke()
							confirmButton()
						}
					}
				}
			} else {
				WindowDialog(
					show = true,
					title = title,
					insideMargin = DesignOverlayDefaults.DialogInsideMargin,
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
							content()
						}
						Spacer(modifier = Modifier.height(DesignOverlayDefaults.DialogContentToActionsSpacing))
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.End,
						) {
							dismissButton?.invoke()
							confirmButton()
						}
					}
				}
			}
		}

		else -> {
			AlertDialog(
				onDismissRequest = onDismissRequest,
				properties = properties,
				title = title?.let { { Text(it) } },
				text = content,
				dismissButton = dismissButton,
				confirmButton = confirmButton,
			)
		}
	}
}

@Composable
private fun Material3DialogFallback(
	title: String,
	onDismissRequest: () -> Unit,
	actions: List<DialogAction>,
	properties: DialogProperties,
	content: @Composable () -> Unit,
) {
	@Composable
	fun DialogTextButton(action: DialogAction) {
		val contentColor = when (action.role) {
			DialogActionRole.Primary -> MaterialTheme.colorScheme.primary
			DialogActionRole.Destructive -> MaterialTheme.colorScheme.error
			DialogActionRole.Normal -> MaterialTheme.colorScheme.onSurfaceVariant
		}
		TextButton(
			onClick = action.onClick,
			enabled = action.enabled,
			colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
			shapes = ButtonDefaults.shapes(),
		) {
			Text(action.text)
		}
	}

	if (actions.size <= 2) {
		AlertDialog(
			onDismissRequest = onDismissRequest,
			properties = properties,
			title = { Text(title) },
			text = content,
			dismissButton = if (actions.size == 2) {
				{ DialogTextButton(actions[0]) }
			} else null,
			confirmButton = { DialogTextButton(actions.last()) },
		)
	} else {
		AlertDialog(
			onDismissRequest = onDismissRequest,
			properties = properties,
			title = { Text(title) },
			text = content,
			confirmButton = {
				FlowRow(
					horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
					verticalArrangement = Arrangement.spacedBy(4.dp),
				) {
					actions.forEach { action -> DialogTextButton(action) }
				}
			},
		)
	}
}

/**
 * 三风格统一的线性进度条。
 */
@Composable
fun DesignLinearProgressIndicator(
	progress: Float?,
	modifier: Modifier = Modifier,
) {
	val safeProgress = progress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			MiuixLinearProgressIndicator(
				progress = safeProgress,
				modifier = modifier,
			)
		}

		UiStyle.COUI -> {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && safeProgress != null) {
				CouiProgressBar(
					progress = safeProgress,
					playing = false,
					modifier = modifier,
				)
			} else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				SuqiLinearProgressIndicator(
					modifier = modifier,
					progress = safeProgress,
				)
			} else if (safeProgress == null) {
				LinearProgressIndicator(modifier = modifier)
			} else {
				LinearProgressIndicator(
					progress = { safeProgress },
					modifier = modifier,
				)
			}
		}

		else -> {
			if (safeProgress == null) {
				LinearProgressIndicator(modifier = modifier)
			} else {
				LinearProgressIndicator(
					progress = { safeProgress },
					modifier = modifier,
				)
			}
		}
	}
}
