package com.miyuyan.sysuer.theme.design

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.theme.CouiTheme
import com.miyuyan.preference.Material3PreferenceStyleRenderer
import com.miyuyan.preference.PreferenceStyleRenderer
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.UiStyle
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.PopupPositionProvider as MiuixPopupPositionProvider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.preference.WindowDropdownPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout
import top.yukonga.miuix.kmp.window.WindowListPopup
import com.itos.coui.checkbox.Checkbox as CouiCheckbox
import com.itos.coui.layout.Divider as CouiDivider
import com.itos.coui.layout.Group as CouiGroup
import com.itos.coui.layout.Item as CouiItem
import com.itos.coui.menu.Menu as CouiMenu
import com.itos.coui.progressbar.ProgressBar as CouiProgressBar
import com.itos.coui.segmentbutton.SegmentedControl as CouiSegmentedControl
import com.itos.coui.slider.Slider as CouiSlider
import com.itos.coui.switch.Switch as CouiSwitch
import com.itos.coui.text.Text as CouiText
import io.github.suqi8.coui.kmp.basic.CardListPosition as CouiCardListPosition
import io.github.suqi8.coui.kmp.basic.DropdownEntry as CouiDropdownEntry
import io.github.suqi8.coui.kmp.basic.DropdownItem as CouiDropdownItem
import io.github.suqi8.coui.kmp.basic.RangeSlider as CouiRangeSlider
import io.github.suqi8.coui.kmp.preference.ArrowPreference as CouiArrowPreference
import io.github.suqi8.coui.kmp.preference.CheckboxLocation as CouiCheckboxLocation
import io.github.suqi8.coui.kmp.preference.CheckboxPreference as CouiCheckboxPreference
import io.github.suqi8.coui.kmp.preference.SliderPreference as CouiSliderPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference as CouiSwitchPreference
import io.github.suqi8.coui.kmp.preference.WindowDropdownPreference as CouiWindowDropdownPreference
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.RangeSlider as MiuixRangeSlider
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.glass.GlassCard as MiuixGlassCard
import top.yukonga.miuix.kmp.preference.ArrowPreference as MiuixArrowPreference
import top.yukonga.miuix.kmp.preference.CheckboxPreference as MiuixCheckboxPreference
import top.yukonga.miuix.kmp.preference.SliderPreference as MiuixSliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference as MiuixSwitchPreference

/**
 * Miuix (HyperOS) 风格偏好渲染器。
 */
object MiuixPreferenceStyleRenderer : PreferenceStyleRenderer {
	override fun screenHorizontalPadding(): Dp = 12.dp

	override fun chipGroupVerticalSpacing(): Dp = 8.dp

	@Composable
	override fun ChipGroupContainer(
		modifier: Modifier,
		horizontalSpacing: Dp,
		verticalSpacing: Dp,
		content: @Composable () -> Unit,
	) {
		DesignChipGroup(
			modifier = modifier,
			horizontalSpacing = horizontalSpacing,
			verticalSpacing = verticalSpacing,
			content = content,
		)
	}

	@Composable
	override fun CategoryHeader(title: String, modifier: Modifier) {
		SmallTitle(
			text = title,
			modifier = modifier,
		)
	}

	@Composable
	override fun CategoryContainer(
		modifier: Modifier,
		content: @Composable ColumnScope.() -> Unit,
	) {
		val cardContent: @Composable ColumnScope.() -> Unit = {
			CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
				content()
			}
		}
		if (LocalInsideMiuixGlassSurface.current) {
			MiuixGlassCard(
				modifier = modifier.fillMaxWidth(),
				insideMargin = PaddingValues(0.dp),
				content = cardContent,
			)
		} else {
			MiuixCard(
				modifier = modifier.fillMaxWidth(),
				insideMargin = PaddingValues(0.dp),
				content = cardContent,
			)
		}
		Spacer(modifier = Modifier.height(12.dp))
	}

	@Composable
	override fun ItemContainer(
		modifier: Modifier,
		index: Int,
		count: Int,
		onClick: (() -> Unit)?,
		title: String,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		trailing: (@Composable () -> Unit)?,
		summary: String?,
		titleModifier: Modifier,
		content: (@Composable () -> Unit)?,
	) {
		BasicComponent(
			modifier = modifier.fillMaxWidth(),
			title = title,
			summary = summary,
			startAction = icon,
			endActions = trailing?.let { t -> { t() } },
			bottomAction = content,
			onClick = onClick,
			enabled = enabled,
		)
	}

	@Composable
	override fun EditItemContainer(
		modifier: Modifier,
		index: Int,
		count: Int,
		onClick: (() -> Unit)?,
		enabled: Boolean,
		verticalAlignment: Alignment.Vertical,
		leading: (@Composable () -> Unit)?,
		overline: (@Composable () -> Unit)?,
		trailing: (@Composable () -> Unit)?,
		content: @Composable () -> Unit,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.then(
						if (onClick != null && enabled) Modifier.clickable(onClick = onClick)
						else Modifier
					)
					.padding(horizontal = 16.dp, vertical = 14.dp),
				verticalAlignment = verticalAlignment,
			) {
				if (leading != null) {
					Box(modifier = Modifier.padding(end = 16.dp)) {
						leading()
					}
				}
				Column(
					modifier = Modifier.weight(1f),
					verticalArrangement = Arrangement.spacedBy(2.dp),
				) {
					overline?.invoke()
					content()
				}
				if (trailing != null) {
					Box(modifier = Modifier.padding(start = 8.dp)) {
						trailing()
					}
				}
			}
		}
	}

	@Composable
	override fun JumpTrailingIcon() {
		Icon(
			imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
			tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
			contentDescription = null,
			modifier = Modifier.size(20.dp),
		)
	}

	@Composable
	override fun MenuPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
		entries: List<String>,
		selectedIndex: Int?,
		required: Boolean,
		titleModifier: Modifier,
		entryEnabled: List<Boolean>?,
		onSelect: (Int) -> Unit,
		onClear: () -> Unit,
	) {
		val hasDisabledEntry = entryEnabled?.any { !it } == true
		val showClearAction = selectedIndex != null && !required
		val safeIndex = selectedIndex?.takeIf { it in entries.indices } ?: 0
		val showSummary = if (selectedIndex == null || (summary != null && summary != entries.getOrNull(selectedIndex))) {
			summary
		} else null
		Column(modifier = modifier.fillMaxWidth()) {
			if (entries.isNotEmpty() && !hasDisabledEntry && !showClearAction) {
				val backdrop = LocalMiuixBackdrop.current
				if (LocalMiuixGlassEnabled.current && backdrop != null) {
					GlassDropdownPreference(
						items = entries,
						selectedIndex = safeIndex,
						title = title,
						backdrop = backdrop,
						summary = showSummary,
						startAction = icon,
						enabled = enabled,
						showValue = selectedIndex != null && showSummary == null,
						onSelectedIndexChange = onSelect,
					)
				} else {
					WindowDropdownPreference(
						items = entries,
						selectedIndex = safeIndex,
						title = title,
						summary = showSummary,
						startAction = icon,
						enabled = enabled,
						showValue = selectedIndex != null && showSummary == null,
						onSelectedIndexChange = onSelect,
					)
				}
			} else {
				var expanded by remember { mutableStateOf(false) }
				var anchorBounds by remember { mutableStateOf(Rect.Zero) }
				val backdrop = LocalMiuixBackdrop.current
				val canOpenMenu = enabled && entries.isNotEmpty()
				val displaySummary = if (showClearAction) {
					summary
				} else {
					showSummary ?: entries.getOrNull(safeIndex)
				}
				LaunchedEffect(canOpenMenu) {
					if (!canOpenMenu) expanded = false
				}
				Box(modifier = Modifier.onGloballyPositioned { anchorBounds = it.boundsInWindow() }) {
					BasicComponent(
						modifier = Modifier.fillMaxWidth(),
						title = title,
						summary = displaySummary,
						startAction = icon,
						enabled = enabled,
						onClick = if (canOpenMenu) { { expanded = true } } else null,
						endActions = when {
							showClearAction -> {
								{
									IconButton(onClick = onClear) {
										Icon(
											imageVector = Icons.Rounded.Close,
											tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
											contentDescription = stringResource(R.string.clear),
										)
									}
								}
							}
							entries.isNotEmpty() -> {
								{
									Icon(
										imageVector = Icons.Rounded.KeyboardArrowDown,
										tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
										contentDescription = null,
										modifier = Modifier.size(20.dp),
									)
								}
							}
							else -> null
						},
					)
					if (canOpenMenu) {
						if (LocalMiuixGlassEnabled.current && backdrop != null) {
							if (expanded) {
								val mounted = remember { mutableStateOf(true) }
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
											onDismissRequest = { expanded = false },
											anchorBounds = anchorBounds,
											backdrop = backdrop,
										) {
											entries.forEachIndexed { idx, label ->
												val itemEnabled = entryEnabled?.getOrNull(idx) ?: true
												GlassPopupItem(
													text = label,
													selected = idx == selectedIndex,
													enabled = itemEnabled,
													onClick = {
														expanded = false
														onSelect(idx)
													},
												)
											}
										}
									}
								}
							}
						} else {
							WindowListPopup(
								show = expanded,
								alignment = MiuixPopupPositionProvider.Align.End,
								onDismissRequest = { expanded = false },
							) {
								Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
									entries.forEachIndexed { idx, label ->
										val itemEnabled = entryEnabled?.getOrNull(idx) ?: true
										DropdownImpl(
											text = label,
											optionSize = entries.size,
											isSelected = idx == selectedIndex,
											index = idx,
											enabled = itemEnabled,
											onSelectedIndexChange = {
												expanded = false
												onSelect(idx)
											},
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
	override fun FilterChipControl(
		selected: Boolean,
		onClick: () -> Unit,
		label: String,
		enabled: Boolean,
		modifier: Modifier,
	) {
		val bgColor = when {
			!enabled -> MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
			selected -> MiuixTheme.colorScheme.primary
			else -> MiuixTheme.colorScheme.secondaryContainer
		}
		val contentColor = when {
			!enabled -> MiuixTheme.colorScheme.disabledOnSecondaryVariant
			selected -> MiuixTheme.colorScheme.onPrimary
			else -> MiuixTheme.colorScheme.onSecondaryContainer
		}
		Row(
			modifier = modifier
				.clip(RoundedCornerShape(10.dp))
				.background(bgColor)
				.clickable(enabled = enabled, onClick = onClick)
				.padding(horizontal = 12.dp, vertical = 6.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(4.dp),
		) {
			if (selected) {
				Icon(
					imageVector = Icons.Rounded.Check,
					contentDescription = null,
					tint = contentColor,
					modifier = Modifier.size(14.dp),
				)
			}
			Text(
				text = label,
				color = contentColor,
				fontSize = 13.sp,
				fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
	}

	@Composable
	override fun ChoiceControl(
		entries: List<String>,
		selections: Set<Int>,
		onItemClick: (Int) -> Unit,
		singleSelection: Boolean,
		enabled: Boolean,
	) {
		if (singleSelection && entries.size in 2..4) {
			val selectedIndex = selections.firstOrNull()?.takeIf { it in entries.indices } ?: 0
			val tabW = estimateSegmentTabWidth(entries, horizontalPadding = 22.dp)
			val itemSpacing = 5.dp
			val contourPadding = 5.dp
			val totalW = (tabW * entries.size + itemSpacing * (entries.size - 1) + contourPadding * 2)
				.coerceIn(112.dp, 280.dp)
			Box(modifier = Modifier.width(totalW)) {
				MiuixTabRowWithContour(
					tabs = entries,
					selectedTabIndex = selectedIndex,
					onTabSelected = { if (enabled) onItemClick(it) },
					minWidth = tabW.coerceAtMost((totalW - contourPadding * 2) / entries.size),
					maxWidth = tabW.coerceAtLeast(60.dp),
					height = 36.dp,
					itemSpacing = itemSpacing,
				)
			}
		} else {
			Row(
				modifier = Modifier.horizontalScroll(rememberScrollState()),
				horizontalArrangement = Arrangement.spacedBy(6.dp),
			) {
				entries.forEachIndexed { i, entry ->
					FilterChipControl(
						selected = i in selections,
						onClick = { onItemClick(i) },
						label = entry,
						enabled = enabled,
						modifier = Modifier,
					)
				}
			}
		}
	}

	@Composable
	override fun SwitchControl(
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
	) {
		MiuixSwitch(
			checked = checked,
			onCheckedChange = onCheckedChange,
			enabled = enabled,
		)
	}

	@Composable
	override fun CheckBoxControl(
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
	) {
		MiuixCheckbox(
			state = if (checked) ToggleableState.On else ToggleableState.Off,
			onClick = { onCheckedChange(!checked) },
			enabled = enabled,
		)
	}

	@Composable
	override fun SliderControl(
		state: SliderState,
		onValueChange: (Float) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		modifier: Modifier,
	) {
		val keyPoints = remember(state.trackRange, state.steps) {
			computeSliderKeyPoints(state.trackRange, state.steps)
		}
		MiuixSlider(
			value = state.value,
			onValueChange = onValueChange,
			modifier = modifier,
			enabled = enabled,
			valueRange = state.trackRange,
			steps = state.steps,
			onValueChangeFinished = onValueChangeFinished,
			showKeyPoints = keyPoints != null,
			keyPoints = keyPoints,
		)
	}

	@Composable
	override fun RangeSliderControl(
		state: RangeSliderState,
		onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		modifier: Modifier,
	) {
		val keyPoints = remember(state.trackRange, state.steps) {
			computeSliderKeyPoints(state.trackRange, state.steps)
		}
		MiuixRangeSlider(
			value = state.startValue..state.endValue,
			onValueChange = onValueChange,
			modifier = modifier,
			enabled = enabled,
			valueRange = state.trackRange,
			steps = state.steps,
			onValueChangeFinished = onValueChangeFinished,
			showKeyPoints = keyPoints != null,
			keyPoints = keyPoints,
		)
	}

	@Composable
	override fun ProgressBarControl(progress: Float?, modifier: Modifier) {
		MiuixLinearProgressIndicator(
			progress = progress?.coerceIn(0f, 1f),
			modifier = modifier,
		)
	}

	@Composable
	override fun WheelPickerControl(
		entries: List<String>,
		selectedIndex: Int?,
		onSelected: (Int) -> Unit,
		modifier: Modifier,
		enabled: Boolean,
		itemHeight: Dp,
		visibleCount: Int,
	) {
		DesignWheelPicker(
			entries = entries,
			selectedIndex = selectedIndex ?: 0,
			onSelected = onSelected,
			modifier = modifier,
			visibleCount = visibleCount,
		)
	}

	@Composable
	override fun SwitchPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
	) {
		MiuixSwitchPreference(
			modifier = modifier.fillMaxWidth(),
			checked = checked,
			onCheckedChange = onCheckedChange,
			title = title,
			summary = summary,
			startAction = icon,
			enabled = enabled,
		)
	}

	@Composable
	override fun CheckBoxPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
		trailing: (@Composable () -> Unit)?,
		summary: String?,
	) {
		MiuixCheckboxPreference(
			modifier = modifier.fillMaxWidth(),
			title = title,
			checked = checked,
			onCheckedChange = onCheckedChange,
			summary = summary,
			endActions = trailing?.let { t -> { t() } },
			enabled = enabled,
		)
	}

	@Composable
	override fun JumpPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		onClick: (() -> Unit)?,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
	) {
		MiuixArrowPreference(
			modifier = modifier.fillMaxWidth(),
			title = title,
			summary = summary,
			startAction = icon,
			onClick = onClick,
			enabled = enabled,
		)
	}

	@Composable
	override fun SliderPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		state: SliderState,
		onValueChange: (Float) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		valueText: String,
	) {
		val keyPoints = remember(state.trackRange, state.steps) {
			computeSliderKeyPoints(state.trackRange, state.steps)
		}
		MiuixSliderPreference(
			modifier = modifier.fillMaxWidth(),
			value = state.value,
			onValueChange = onValueChange,
			title = title,
			startAction = icon,
			valueText = valueText,
			enabled = enabled,
			valueRange = state.trackRange,
			steps = state.steps,
			onValueChangeFinished = onValueChangeFinished,
			showKeyPoints = keyPoints != null,
			keyPoints = keyPoints,
		)
	}
}

/**
 * COUI (ColorOS 17) 风格偏好渲染器（仅 Android 12 / API 31+）。
 */
@RequiresApi(Build.VERSION_CODES.S)
object CouiPreferenceStyleRenderer : PreferenceStyleRenderer {
	override fun screenHorizontalPadding(): Dp = 0.dp

	override fun chipGroupVerticalSpacing(): Dp = 8.dp

	@Composable
	override fun ChipGroupContainer(
		modifier: Modifier,
		horizontalSpacing: Dp,
		verticalSpacing: Dp,
		content: @Composable () -> Unit,
	) {
		DesignChipGroup(
			modifier = modifier,
			horizontalSpacing = horizontalSpacing,
			verticalSpacing = verticalSpacing,
			content = content,
		)
	}

	@Composable
	override fun CategoryHeader(title: String, modifier: Modifier) {
		CouiText(
			text = title,
			kind = CouiTextKind.GroupTitle,
			color = CouiTheme.colorScheme.onSurfaceVariant,
			modifier = modifier.padding(horizontal = 32.dp, vertical = 8.dp),
		)
	}

	@Composable
	override fun CategoryContainer(
		modifier: Modifier,
		content: @Composable ColumnScope.() -> Unit,
	) {
		CouiGroup(
			modifier = modifier,
			title = null,
		) {
			CompositionLocalProvider(LocalContentColor provides CouiTheme.colorScheme.onSurface) {
				content()
			}
		}
	}

	@Composable
	override fun CategorySection(
		title: String?,
		modifier: Modifier,
		content: @Composable ColumnScope.() -> Unit,
	) {
		CouiGroup(
			modifier = modifier,
			title = title,
		) {
			CompositionLocalProvider(LocalContentColor provides CouiTheme.colorScheme.onSurface) {
				content()
			}
		}
	}

	@Composable
	override fun ItemContainer(
		modifier: Modifier,
		index: Int,
		count: Int,
		onClick: (() -> Unit)?,
		title: String,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		trailing: (@Composable () -> Unit)?,
		summary: String?,
		titleModifier: Modifier,
		content: (@Composable () -> Unit)?,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			CouiItem(
				modifier = Modifier.fillMaxWidth(),
				icon = icon,
				onClick = onClick,
				enabled = enabled,
				title = {
					CouiText(
						text = title,
						kind = CouiTextKind.ItemTitle,
						color = if (enabled) CouiTheme.colorScheme.onSurface
						else CouiTheme.colorScheme.onSurfaceVariant,
						modifier = titleModifier,
					)
				},
				summary = if (summary != null || content != null) {
					{
						Column {
							if (summary != null) {
								CouiText(
									text = summary,
									kind = CouiTextKind.ItemSummary,
									color = CouiTheme.colorScheme.onSurfaceVariant,
								)
							}
							content?.invoke()
						}
					}
				} else null,
				trailing = { trailing?.invoke() },
			)
			if (index < count - 1) {
				CouiDivider(
					startIndent = if (icon != null) 56.dp else CouiPageDefaults.rowPadding,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun EditItemContainer(
		modifier: Modifier,
		index: Int,
		count: Int,
		onClick: (() -> Unit)?,
		enabled: Boolean,
		verticalAlignment: Alignment.Vertical,
		leading: (@Composable () -> Unit)?,
		overline: (@Composable () -> Unit)?,
		trailing: (@Composable () -> Unit)?,
		content: @Composable () -> Unit,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.then(
						if (onClick != null && enabled) Modifier.clickable(onClick = onClick)
						else Modifier
					)
					.padding(horizontal = CouiPageDefaults.rowPadding, vertical = 12.dp),
				verticalAlignment = verticalAlignment,
			) {
				if (leading != null) {
					Box(
						modifier = Modifier
							.padding(end = CouiPageDefaults.iconSpacing)
							.size(CouiPageDefaults.iconSize),
						contentAlignment = Alignment.Center,
					) {
						leading()
					}
				}
				Column(
					modifier = Modifier.weight(1f),
					verticalArrangement = Arrangement.spacedBy(CouiPageDefaults.summarySpacing),
				) {
					overline?.invoke()
					content()
				}
				if (trailing != null) {
					Box(modifier = Modifier.padding(start = 8.dp)) {
						trailing()
					}
				}
			}
			if (index < count - 1) {
				CouiDivider(
					startIndent = if (leading != null) 56.dp else CouiPageDefaults.rowPadding,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun JumpTrailingIcon() {
		Icon(
			imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
			tint = CouiTheme.colorScheme.onSurfaceVariant,
			contentDescription = null,
			modifier = Modifier.size(20.dp),
		)
	}

	@Composable
	override fun MenuPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
		entries: List<String>,
		selectedIndex: Int?,
		required: Boolean,
		titleModifier: Modifier,
		entryEnabled: List<Boolean>?,
		onSelect: (Int) -> Unit,
		onClear: () -> Unit,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			if (entries.isNotEmpty() && (required || selectedIndex == null)) {
				val showSummary = if (selectedIndex == null || (summary != null && summary != entries.getOrNull(selectedIndex))) {
					summary
				} else null
				val dropdownEntry = remember(entries, selectedIndex, entryEnabled, onSelect) {
					CouiDropdownEntry(
						entries.mapIndexed { idx, label ->
							CouiDropdownItem(
								text = label,
								enabled = entryEnabled?.getOrNull(idx) ?: true,
								selected = idx == selectedIndex,
								onClick = { onSelect(idx) },
							)
						},
					)
				}
				CouiWindowDropdownPreference(
					entry = dropdownEntry,
					title = title,
					summary = showSummary,
					startAction = icon,
					enabled = enabled,
					showValue = selectedIndex != null && showSummary == null,
					cardListPosition = CouiCardListPosition.None,
				)
			} else {
				var expanded by remember { mutableStateOf(false) }
				val menuItems = remember(entries, selectedIndex, entryEnabled) {
					entries.mapIndexed { idx, label ->
						CouiMenuItem(
							value = idx,
							text = label,
							selected = idx == selectedIndex,
							enabled = entryEnabled?.getOrNull(idx) ?: true,
						)
					}
				}
				Box {
					CouiItem(
						modifier = Modifier.fillMaxWidth(),
						icon = icon,
						onClick = if (enabled && entries.isNotEmpty()) {
							{ expanded = true }
						} else null,
						enabled = enabled,
						title = {
							CouiText(
								text = title,
								kind = CouiTextKind.ItemTitle,
								color = if (enabled) CouiTheme.colorScheme.onSurface
								else CouiTheme.colorScheme.onSurfaceVariant,
								modifier = titleModifier,
							)
						},
						summary = summary?.let {
							{
								CouiText(
									text = it,
									kind = CouiTextKind.ItemSummary,
									color = CouiTheme.colorScheme.onSurfaceVariant,
								)
							}
						},
						trailing = {
							if (selectedIndex != null && !required) {
								IconButton(onClick = onClear) {
									Icon(
										imageVector = Icons.Rounded.Close,
										tint = CouiTheme.colorScheme.onSurfaceVariant,
										contentDescription = stringResource(R.string.clear),
									)
								}
							} else {
								Icon(
									imageVector = Icons.Rounded.KeyboardArrowDown,
									tint = CouiTheme.colorScheme.onSurfaceVariant,
									contentDescription = null,
									modifier = Modifier.size(20.dp),
								)
							}
						},
					)
					CouiMenu(
						modifier = Modifier.heightIn(max = couiMenuMaxHeight()),
						expanded = expanded,
						onDismissRequest = { expanded = false },
						items = menuItems,
						showSelectionCheckmark = true,
						onItemClick = { item ->
							expanded = false
							onSelect(item.value)
						},
					)
				}
			}
			if (index < count - 1) {
				CouiDivider(
					startIndent = if (icon != null) 56.dp else CouiPageDefaults.rowPadding,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun SwitchPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			CouiSwitchPreference(
				checked = checked,
				onCheckedChange = onCheckedChange,
				title = title,
				summary = summary,
				startAction = icon,
				enabled = enabled,
				cardListPosition = CouiCardListPosition.None,
			)
			if (index < count - 1) {
				CouiDivider(
					startIndent = if (icon != null) 56.dp else CouiPageDefaults.rowPadding,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun CheckBoxPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
		trailing: (@Composable () -> Unit)?,
		summary: String?,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			CouiCheckboxPreference(
				title = title,
				checked = checked,
				onCheckedChange = onCheckedChange,
				summary = summary,
				checkboxLocation = CouiCheckboxLocation.Start,
				endActions = trailing?.let { t -> { t() } },
				enabled = enabled,
				cardListPosition = CouiCardListPosition.None,
			)
			if (index < count - 1) {
				CouiDivider(
					startIndent = 56.dp,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun JumpPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		onClick: (() -> Unit)?,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			CouiArrowPreference(
				title = title,
				summary = summary,
				startAction = icon,
				onClick = onClick,
				enabled = enabled,
				cardListPosition = CouiCardListPosition.None,
			)
			if (index < count - 1) {
				CouiDivider(
					startIndent = if (icon != null) 56.dp else CouiPageDefaults.rowPadding,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun SliderPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		state: SliderState,
		onValueChange: (Float) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		valueText: String,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			CouiSliderPreference(
				value = state.value,
				onValueChange = onValueChange,
				title = title,
				startAction = icon,
				valueText = valueText,
				enabled = enabled,
				valueRange = state.trackRange,
				steps = state.steps,
				onValueChangeFinished = onValueChangeFinished,
				cardListPosition = CouiCardListPosition.None,
			)
			if (index < count - 1) {
				CouiDivider(
					startIndent = if (icon != null) 56.dp else CouiPageDefaults.rowPadding,
					endIndent = CouiPageDefaults.rowPadding,
				)
			}
		}
	}

	@Composable
	override fun FilterChipControl(
		selected: Boolean,
		onClick: () -> Unit,
		label: String,
		enabled: Boolean,
		modifier: Modifier,
	) {
		val dark = CouiTheme.isDark
		val accent = CouiTheme.colorScheme.accent
		val unselectedBg = if (dark) Color(0x1FFFFFFF) else Color(0x0D000000)
		val selectedBg = accent.copy(alpha = if (dark) 0.24f else 0.14f)
			.compositeOver(CouiTheme.colorScheme.card)
		val bgColor = when {
			!enabled -> unselectedBg.copy(alpha = 0.5f)
			selected -> selectedBg
			else -> unselectedBg
		}
		val contentColor = when {
			!enabled -> CouiTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
			selected -> CouiTheme.colorScheme.accentOnSurface
			else -> CouiTheme.colorScheme.onSurface
		}
		Row(
			modifier = modifier
				.clip(CouiCapsuleShape)
				.background(bgColor)
				.clickable(enabled = enabled, onClick = onClick)
				.padding(horizontal = 12.dp, vertical = 6.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(4.dp),
		) {
			if (selected) {
				Icon(
					imageVector = Icons.Rounded.Check,
					contentDescription = null,
					tint = contentColor,
					modifier = Modifier.size(14.dp),
				)
			}
			Text(
				text = label,
				color = contentColor,
				fontSize = 13.sp,
				fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
	}

	@Composable
	override fun ChoiceControl(
		entries: List<String>,
		selections: Set<Int>,
		onItemClick: (Int) -> Unit,
		singleSelection: Boolean,
		enabled: Boolean,
	) {
		if (singleSelection && entries.size in 2..4) {
			val selectedIndex = selections.firstOrNull()?.takeIf { it in entries.indices } ?: 0
			CouiSegmentedControl(
				labels = entries,
				selectedIndex = selectedIndex,
				onSelected = onItemClick,
				enabled = enabled,
				small = true,
			)
		} else {
			Row(
				modifier = Modifier.horizontalScroll(rememberScrollState()),
				horizontalArrangement = Arrangement.spacedBy(6.dp),
			) {
				entries.forEachIndexed { i, entry ->
					FilterChipControl(
						selected = i in selections,
						onClick = { onItemClick(i) },
						label = entry,
						enabled = enabled,
						modifier = Modifier,
					)
				}
			}
		}
	}

	@Composable
	override fun SwitchControl(
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
	) {
		CouiSwitch(
			checked = checked,
			onCheckedChange = onCheckedChange,
			enabled = enabled,
		)
	}

	@Composable
	override fun CheckBoxControl(
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
	) {
		Box(
			modifier = Modifier.clickable(
				enabled = enabled,
				role = Role.Checkbox,
				onClick = { onCheckedChange(!checked) },
			)
		) {
			CouiCheckbox(
				checked = checked,
				enabled = enabled,
			)
		}
	}

	@Composable
	override fun SliderControl(
		state: SliderState,
		onValueChange: (Float) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		modifier: Modifier,
	) {
		CouiSlider(
			value = state.value,
			onValueChange = onValueChange,
			modifier = modifier,
			valueRange = state.trackRange,
			steps = state.steps,
			enabled = enabled,
			onValueChangeFinished = { onValueChangeFinished?.invoke() },
		)
	}

	@Composable
	override fun RangeSliderControl(
		state: RangeSliderState,
		onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		modifier: Modifier,
	) {
		CouiRangeSlider(
			value = state.startValue..state.endValue,
			onValueChange = onValueChange,
			modifier = modifier,
			enabled = enabled,
			valueRange = state.trackRange,
			steps = state.steps,
			onValueChangeFinished = onValueChangeFinished,
		)
	}

	@Composable
	override fun ProgressBarControl(progress: Float?, modifier: Modifier) {
		val safeProgress = progress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && safeProgress != null) {
			CouiProgressBar(
				progress = safeProgress,
				playing = false,
				modifier = modifier,
			)
		} else {
			Material3PreferenceStyleRenderer.ProgressBarControl(
				progress = safeProgress,
				modifier = modifier,
			)
		}
	}

	@Composable
	override fun WheelPickerControl(
		entries: List<String>,
		selectedIndex: Int?,
		onSelected: (Int) -> Unit,
		modifier: Modifier,
		enabled: Boolean,
		itemHeight: Dp,
		visibleCount: Int,
	) {
		DesignWheelPicker(
			entries = entries,
			selectedIndex = selectedIndex ?: 0,
			onSelected = onSelected,
			modifier = modifier,
			visibleCount = visibleCount,
		)
	}
}

internal fun preferenceRendererFor(style: UiStyle): PreferenceStyleRenderer =
	when (style) {
		UiStyle.MIUIX, UiStyle.MIUIX_GLASS -> MiuixPreferenceStyleRenderer
		UiStyle.COUI ->
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) CouiPreferenceStyleRenderer
			else Material3PreferenceStyleRenderer

		else -> Material3PreferenceStyleRenderer
	}
