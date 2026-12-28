package com.miyuyan.preference

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.miyuyan.preference.simplemenu.SimpleMenuPopup
import kotlin.math.roundToInt

/**
 * 可插拔偏好界面风格渲染器。
 * 默认使用 Material 3（[Material3PreferenceStyleRenderer]，完全沿用本模块原生实现），
 * 宿主 App 可通过 [LocalPreferenceStyleRenderer] 注入 Miuix / COUI 实现，
 * 无需让本模块依赖额外 UI 库或提升 minSdk。
 */
interface PreferenceStyleRenderer {
	fun screenHorizontalPadding(): Dp = 16.dp

	/** ChipGroup（如 [FilterPreference]）的纵向间距；M3 默认 0.dp，其他风格可覆写。 */
	fun chipGroupVerticalSpacing(): Dp = 0.dp

	/** ChipGroup 容器；M3 默认使用 [FlowRow]，宿主可覆写为各主题原生 ChipGroup。 */
	@Composable
	fun ChipGroupContainer(
		modifier: Modifier,
		horizontalSpacing: Dp,
		verticalSpacing: Dp,
		content: @Composable () -> Unit,
	) {
		FlowRow(
			modifier = modifier,
			horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
			verticalArrangement = Arrangement.spacedBy(verticalSpacing),
		) {
			content()
		}
	}

	@Composable
	fun CategoryHeader(
		title: String,
		modifier: Modifier,
	)

	@Composable
	fun CategoryContainer(
		modifier: Modifier,
		content: @Composable ColumnScope.() -> Unit,
	)

	@Composable
	fun CategorySection(
		title: String?,
		modifier: Modifier,
		content: @Composable ColumnScope.() -> Unit,
	) {
		Column(modifier = modifier.fillMaxWidth()) {
			if (title != null) {
				CategoryHeader(title = title, modifier = Modifier)
			}
			CategoryContainer(modifier = Modifier, content = content)
		}
	}

	@Composable
	fun SwitchPreferenceItem(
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
		ItemContainer(
			modifier = modifier,
			index = index,
			count = count,
			onClick = { onCheckedChange(!checked) },
			title = title,
			enabled = enabled,
			icon = icon,
			trailing = {
				SwitchControl(
					checked = checked,
					onCheckedChange = onCheckedChange,
					enabled = enabled,
				)
			},
			summary = summary,
			titleModifier = Modifier,
			content = null,
		)
	}

	@Composable
	fun CheckBoxPreferenceItem(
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
		ItemContainer(
			modifier = modifier,
			index = index,
			count = count,
			onClick = { onCheckedChange(!checked) },
			title = title,
			enabled = enabled,
			icon = {
				CheckBoxControl(
					checked = checked,
					onCheckedChange = onCheckedChange,
					enabled = enabled,
				)
			},
			trailing = trailing,
			summary = summary,
			titleModifier = Modifier,
			content = null,
		)
	}

	@Composable
	fun JumpPreferenceItem(
		modifier: Modifier,
		index: Int,
		count: Int,
		title: String,
		onClick: (() -> Unit)?,
		enabled: Boolean,
		icon: (@Composable () -> Unit)?,
		summary: String?,
	) {
		ItemContainer(
			modifier = modifier,
			index = index,
			count = count,
			onClick = onClick,
			title = title,
			enabled = enabled,
			icon = icon,
			trailing = { JumpTrailingIcon() },
			summary = summary,
			titleModifier = Modifier,
			content = null,
		)
	}

	@Composable
	fun SliderPreferenceItem(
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
		ItemContainer(
			modifier = modifier,
			index = index,
			count = count,
			onClick = null,
			title = title,
			enabled = enabled,
			icon = icon,
			trailing = {
				Text(
					valueText,
					style = MaterialTheme.typography.labelMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			},
			summary = null,
			titleModifier = Modifier,
			content = {
				SliderControl(
					state = state,
					onValueChange = onValueChange,
					onValueChangeFinished = onValueChangeFinished,
					enabled = enabled,
					modifier = Modifier.fillMaxWidth(),
				)
			},
		)
	}

	@Composable
	fun ItemContainer(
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
	)

	@Composable
	fun EditItemContainer(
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
		val colors =
			ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
		SegmentedListItem(
			onClick = onClick ?: {},
			enabled = enabled,
			verticalAlignment = verticalAlignment,
			modifier = modifier.fillMaxWidth(),
			shapes = ListItemDefaults.segmentedShapes(index, count),
			colors = colors,
			leadingContent = { leading?.invoke() },
			overlineContent = overline,
			trailingContent = trailing,
			content = content,
		)
	}

	@Composable
	fun JumpTrailingIcon() {
		Icon(
			imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
			tint = MaterialTheme.colorScheme.primary,
			contentDescription = null,
			modifier = Modifier.size(20.dp),
		)
	}

	@Composable
	fun MenuPreferenceItem(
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
		entryEnabled: List<Boolean>? = null,
		onSelect: (Int) -> Unit,
		onClear: () -> Unit,
	) {
		var popupVisible by remember { mutableStateOf(false) }
		var itemBounds by remember { mutableStateOf(IntRect.Zero) }
		var titleBounds by remember { mutableStateOf(IntRect.Zero) }

		val clickAction = if (enabled && entries.isNotEmpty()) {
			{ popupVisible = true }
		} else null

		Box(
			modifier.onGloballyPositioned { coordinates ->
				val bounds = coordinates.boundsInWindow()
				itemBounds = IntRect(
					bounds.left.roundToInt(),
					bounds.top.roundToInt(),
					bounds.right.roundToInt(),
					bounds.bottom.roundToInt(),
				)
			}
		) {
			ItemContainer(
				modifier = Modifier.fillMaxWidth(),
				index = index,
				count = count,
				onClick = clickAction,
				title = title,
				enabled = enabled,
				icon = icon,
				summary = summary,
				titleModifier = titleModifier.onGloballyPositioned { coordinates ->
					val bounds = coordinates.boundsInWindow()
					titleBounds = IntRect(
						bounds.left.roundToInt(),
						bounds.top.roundToInt(),
						bounds.right.roundToInt(),
						bounds.bottom.roundToInt(),
					)
				},
				trailing = if (selectedIndex != null && !required) {
					{
						IconButton(onClick = onClear) {
							Icon(
								imageVector = Icons.Rounded.Close,
								tint = MaterialTheme.colorScheme.primary,
								contentDescription = stringResource(R.string.clear),
							)
						}
					}
				} else {
					{
						Icon(
							imageVector = Icons.Rounded.ArrowDropDown,
							tint = MaterialTheme.colorScheme.primary,
							contentDescription = null,
						)
					}
				},
				content = null,
			)
			if (popupVisible) {
				SimpleMenuPopup(
					entries = entries,
					selectedIndex = selectedIndex,
					anchorBounds = if (titleBounds != IntRect.Zero) titleBounds else itemBounds,
					entryEnabled = entryEnabled,
					onDismiss = { popupVisible = false },
				) { selected ->
					onSelect(selected)
				}
			}
		}
	}

	@Composable
	fun FilterChipControl(
		selected: Boolean,
		onClick: () -> Unit,
		label: String,
		enabled: Boolean,
		modifier: Modifier,
	) {
		FilterChip(
			selected = selected,
			onClick = onClick,
			modifier = modifier,
			label = {
				Text(
					text = label,
					style = MaterialTheme.typography.labelMedium,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			},
			leadingIcon = if (selected) {
				{
					Icon(
						imageVector = Icons.Rounded.Check,
						contentDescription = null,
						modifier = Modifier.size(18.dp),
					)
				}
			} else null,
			enabled = enabled,
		)
	}

	@Composable
	fun ChoiceControl(
		entries: List<String>,
		selections: Set<Int>,
		onItemClick: (Int) -> Unit,
		singleSelection: Boolean,
		enabled: Boolean,
	) {
		if (singleSelection) {
			SingleChoiceSegmentedButtonRow {
				entries.forEachIndexed { i, entry ->
					SegmentedButton(
						modifier = Modifier.width(IntrinsicSize.Max),
						selected = i in selections,
						onClick = { onItemClick(i) },
						shape = SegmentedButtonDefaults.itemShape(index = i, count = entries.size),
						label = {
							Text(
								entry,
								style = MaterialTheme.typography.labelMedium,
								maxLines = 1,
								softWrap = false,
							)
						},
						enabled = enabled,
					)
				}
			}
		} else {
			MultiChoiceSegmentedButtonRow {
				entries.forEachIndexed { i, entry ->
					SegmentedButton(
						checked = i in selections,
						modifier = Modifier.width(IntrinsicSize.Max),
						onCheckedChange = { onItemClick(i) },
						shape = SegmentedButtonDefaults.itemShape(index = i, count = entries.size),
						label = {
							Text(
								entry,
								maxLines = 1,
								softWrap = false,
								style = MaterialTheme.typography.labelMedium,
							)
						},
						enabled = enabled,
					)
				}
			}
		}
	}

	@Composable
	fun SwitchControl(
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
	)

	@Composable
	fun CheckBoxControl(
		checked: Boolean,
		onCheckedChange: (Boolean) -> Unit,
		enabled: Boolean,
	)

	@Composable
	fun SliderControl(
		state: SliderState,
		onValueChange: (Float) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		modifier: Modifier,
	)

	@Composable
	fun RangeSliderControl(
		state: RangeSliderState,
		onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
		onValueChangeFinished: (() -> Unit)?,
		enabled: Boolean,
		modifier: Modifier,
	)

	@Composable
	fun ProgressBarControl(
		progress: Float?,
		modifier: Modifier,
	)

	@Composable
	fun WheelPickerControl(
		entries: List<String>,
		selectedIndex: Int?,
		onSelected: (Int) -> Unit,
		modifier: Modifier,
		enabled: Boolean,
		itemHeight: Dp,
		visibleCount: Int,
	) {
		WheelPicker(
			entries = entries,
			selectedIndex = selectedIndex,
			onSelected = onSelected,
			modifier = modifier,
			enabled = enabled,
			itemHeight = itemHeight,
			visibleCount = visibleCount,
		)
	}
}

object Material3PreferenceStyleRenderer : PreferenceStyleRenderer {
	@Composable
	override fun CategoryHeader(title: String, modifier: Modifier) {
		Text(
			text = title,
			style = MaterialTheme.typography.titleSmall,
			color = MaterialTheme.colorScheme.secondary,
			modifier = modifier.padding(horizontal = 16.dp, vertical = 4.dp),
		)
	}

	@Composable
	override fun CategoryContainer(
		modifier: Modifier,
		content: @Composable ColumnScope.() -> Unit,
	) {
		Column(
			modifier = modifier.fillMaxWidth(),
			verticalArrangement = Arrangement.spacedBy(2.dp),
			content = content,
		)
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
		val colors =
			ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
		SegmentedListItem(
			onClick = onClick ?: {},
			enabled = enabled,
			verticalAlignment = Alignment.CenterVertically,
			modifier = modifier.fillMaxWidth(),
			shapes = ListItemDefaults.segmentedShapes(index, count),
			colors = colors,
			leadingContent = {
				if (icon != null) {
					icon()
				}
			},
			overlineContent = if (summary != null || content != null) {
				{
					Text(
						modifier = titleModifier,
						text = title,
						style = MaterialTheme.typography.bodyLarge,
					)
				}
			} else null,
			trailingContent = trailing,
		) {
			when {
				content != null -> content()
				summary != null -> {
					Text(
						summary,
						style = MaterialTheme.typography.labelMedium,
					)
				}

				else -> {
					Text(
						modifier = titleModifier,
						text = title,
						style = MaterialTheme.typography.bodyLarge,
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
		Switch(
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
		Checkbox(
			checked = checked,
			onCheckedChange = onCheckedChange,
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
		val interactionSource = remember { MutableInteractionSource() }
		Slider(
			state = state,
			onValueChange = onValueChange,
			modifier = modifier,
			enabled = enabled,
			onValueChangeFinished = onValueChangeFinished,
			colors = SliderDefaults.colors(),
			interactionSource = interactionSource,
			thumb = {
				SliderDefaults.Thumb(
					interactionSource = interactionSource,
					colors = SliderDefaults.colors(),
					enabled = enabled,
					thumbSize = SliderThumbSize,
				)
			},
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
		val startThumbInteractionSource = remember { MutableInteractionSource() }
		val endThumbInteractionSource = remember { MutableInteractionSource() }
		RangeSlider(
			state = state,
			onValueChange = onValueChange,
			modifier = modifier,
			enabled = enabled,
			onValueChangeFinished = onValueChangeFinished,
			colors = SliderDefaults.colors(),
			startThumbInteractionSource = startThumbInteractionSource,
			endThumbInteractionSource = endThumbInteractionSource,
			startThumb = {
				SliderDefaults.Thumb(
					interactionSource = startThumbInteractionSource,
					colors = SliderDefaults.colors(),
					enabled = enabled,
					thumbSize = SliderThumbSize,
				)
			},
			endThumb = {
				SliderDefaults.Thumb(
					interactionSource = endThumbInteractionSource,
					colors = SliderDefaults.colors(),
					enabled = enabled,
					thumbSize = SliderThumbSize,
				)
			},
		)
	}

	@Composable
	override fun ProgressBarControl(progress: Float?, modifier: Modifier) {
		if (progress == null) {
			LinearProgressIndicator(modifier = modifier)
		} else {
			LinearProgressIndicator(
				progress = { progress.coerceIn(0f, 1f) },
				modifier = modifier,
			)
		}
	}
}

val LocalPreferenceStyleRenderer = compositionLocalOf<PreferenceStyleRenderer> {
	Material3PreferenceStyleRenderer
}

/**
 * 是否启用共享元素过渡动画（SharedTransitionLayout / sharedBounds）。
 * 宿主 App 可在用户关闭动画或处于双栏布局时提供 `false`。
 */
val LocalSharedTransitionEnabled = compositionLocalOf { true }
