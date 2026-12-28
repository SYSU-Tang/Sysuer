package com.miyuyan.sysuer.theme.design

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog as CouiDialog
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.progressbar.ProgressBar as CouiProgressBar
import com.itos.coui.theme.CouiTheme
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import androidx.compose.ui.text.style.TextOverflow
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.glass.GlassCard as MiuixGlassCard
import top.yukonga.miuix.kmp.glass.GlassCardDefaults as MiuixGlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog as MiuixGlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton as MiuixGlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.window.WindowDialog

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
	val shape = shapeOverride ?: CouiPageDefaults.shape
	val bg = containerColor.takeOrElse { CouiTheme.colorScheme.card }
	val clickModifier = if (onClick != null) {
		val interaction = remember { MutableInteractionSource() }
		Modifier
			.couiButtonFeedback(CouiTheme.isDark, interaction, enabled, list = true)
			.clickable(interaction, null, enabled, onClick = onClick)
	} else Modifier
	Column(
		modifier = modifier
			.clip(shape)
			.background(bg)
			.then(if (border != null) Modifier.border(border, shape) else Modifier)
			.then(clickModifier),
		content = {
			CompositionLocalProvider(LocalContentColor provides CouiTheme.colorScheme.onSurface) {
				content()
			}
		},
	)
}

/**
 * 三风格统一的弹窗原语，按 [LocalUiStyle] 自动分派至 Material 3 / Miuix / COUI 原生弹窗。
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
	properties: DialogProperties = DialogProperties(),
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
						Spacer(modifier = Modifier.height(16.dp))
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(12.dp),
						) {
							if (dismissText != null && onDismiss != null) {
								MiuixGlassDialogButton(
									onClick = onDismiss,
									enabled = dismissEnabled,
									modifier = Modifier.weight(1f),
								) {
									Text(
										text = dismissText,
										style = MiuixTheme.textStyles.button,
										maxLines = 1,
										overflow = TextOverflow.Ellipsis,
									)
								}
							}
							if (neutralText != null && onNeutral != null) {
								MiuixGlassDialogButton(
									onClick = onNeutral,
									modifier = Modifier.weight(1f),
								) {
									Text(
										text = neutralText,
										style = MiuixTheme.textStyles.button,
										maxLines = 1,
										overflow = TextOverflow.Ellipsis,
									)
								}
							}
							MiuixGlassDialogButton(
								onClick = onConfirm,
								enabled = confirmEnabled,
								role = GlassDialogButtonRole.Primary,
								modifier = Modifier.weight(1f),
							) {
								Text(
									text = confirmText,
									style = MiuixTheme.textStyles.button,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
								)
							}
						}
					}
				}
			} else {
				WindowDialog(
					show = true,
					title = title,
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						Box(modifier = Modifier.weight(1f, fill = false)) {
							CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
								content()
							}
						}
						Spacer(modifier = Modifier.height(16.dp))
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(12.dp),
						) {
							if (dismissText != null && onDismiss != null) {
								MiuixTextButton(
									text = dismissText,
									onClick = onDismiss,
									enabled = dismissEnabled,
									modifier = Modifier.weight(1f),
								)
							}
							if (neutralText != null && onNeutral != null) {
								MiuixTextButton(
									text = neutralText,
									onClick = onNeutral,
									modifier = Modifier.weight(1f),
								)
							}
							MiuixTextButton(
								text = confirmText,
								onClick = onConfirm,
								enabled = confirmEnabled,
								modifier = Modifier.weight(1f),
								colors = MiuixButtonDefaults.textButtonColorsPrimary(),
							)
						}
					}
				}
			}
		}

		UiStyle.COUI -> {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				CouiDialog(
					onDismissRequest = onDismissRequest,
					title = title,
					properties = DialogProperties(
						dismissOnBackPress = properties.dismissOnBackPress,
						dismissOnClickOutside = properties.dismissOnClickOutside,
						usePlatformDefaultWidth = false,
					),
					confirmAction = CouiDialogAction(
						text = confirmText,
						onClick = onConfirm,
						enabled = confirmEnabled,
					),
					dismissAction = if (dismissText != null && onDismiss != null) {
						CouiDialogAction(
							text = dismissText,
							onClick = onDismiss,
							enabled = dismissEnabled,
						)
					} else null,
					neutralAction = if (neutralText != null && onNeutral != null) {
						CouiDialogAction(text = neutralText, onClick = onNeutral)
					} else null,
				) {
					CompositionLocalProvider(
						LocalBottomSheetProvidesScroll provides true,
						LocalContentColor provides CouiTheme.colorScheme.onSurface,
					) {
						content()
					}
				}
			} else {
				Material3DialogFallback(
					title, onDismissRequest, confirmText, onConfirm, confirmEnabled,
					dismissText, onDismiss, dismissEnabled, neutralText, onNeutral, properties, content,
				)
			}
		}

		else -> {
			Material3DialogFallback(
				title, onDismissRequest, confirmText, onConfirm, confirmEnabled,
				dismissText, onDismiss, dismissEnabled, neutralText, onNeutral, properties, content,
			)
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
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						CompositionLocalProvider(
							LocalInsideMiuixGlassSurface provides true,
							LocalContentColor provides MiuixTheme.colorScheme.onSurface,
						) {
							content()
						}
						Spacer(modifier = Modifier.height(12.dp))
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
					onDismissRequest = onDismissRequest,
				) {
					Column(modifier = Modifier.fillMaxWidth()) {
						CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
							content()
						}
						Spacer(modifier = Modifier.height(12.dp))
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
	confirmText: String,
	onConfirm: () -> Unit,
	confirmEnabled: Boolean,
	dismissText: String?,
	onDismiss: (() -> Unit)?,
	dismissEnabled: Boolean,
	neutralText: String?,
	onNeutral: (() -> Unit)?,
	properties: DialogProperties,
	content: @Composable () -> Unit,
) {
	AlertDialog(
		onDismissRequest = onDismissRequest,
		properties = properties,
		title = { Text(title) },
		text = content,
		dismissButton = if (dismissText != null && onDismiss != null) {
			{
				TextButton(
					onClick = onDismiss,
					enabled = dismissEnabled,
					shapes = ButtonDefaults.shapes(),
				) {
					Text(dismissText)
				}
			}
		} else null,
		confirmButton = {
			FlowRow(horizontalArrangement = Arrangement.End) {
				if (neutralText != null && onNeutral != null) {
					TextButton(
						onClick = onNeutral,
						shapes = ButtonDefaults.shapes(),
					) {
						Text(neutralText)
					}
				}
				TextButton(
					onClick = onConfirm,
					enabled = confirmEnabled,
					shapes = ButtonDefaults.shapes(),
				) {
					Text(confirmText)
				}
			}
		},
	)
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
