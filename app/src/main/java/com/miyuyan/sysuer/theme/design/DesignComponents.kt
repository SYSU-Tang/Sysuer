package com.miyuyan.sysuer.theme.design

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ChipColors
import androidx.compose.material3.ChipElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.floatingtoolbar.CouiFloatingToolbarItem
import com.itos.coui.picker.CouiPickerDefaults
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.sheet.CouiSheetDefaults
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.theme.CouiTheme
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import com.miyuyan.sysuer.view.MenuItem
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.checkbox.Checkbox as CouiCheckbox
import com.itos.coui.floatingtoolbar.FloatingToolbar as CouiFloatingToolbar
import com.itos.coui.layout.Divider as CouiDivider
import com.itos.coui.picker.WheelPicker as CouiWheelPicker
import com.itos.coui.radiobutton.RadioButton as CouiRadioButton
import com.itos.coui.segmentbutton.SegmentedControl as CouiSegmentedControl
import com.itos.coui.sheet.BottomSheet as CouiBottomSheet
import com.itos.coui.slider.Slider as CouiSlider
import com.itos.coui.textfield.UnderlinedTextField as CouiUnderlinedTextField
import com.miyuyan.preference.WheelPicker as PreferenceWheelPicker
import io.github.suqi8.coui.kmp.basic.AlphabetIndexBar as SuqiAlphabetIndexBar
import io.github.suqi8.coui.kmp.basic.AlphabetIndexBarDefaults as SuqiAlphabetIndexBarDefaults
import io.github.suqi8.coui.kmp.basic.BreadcrumbBar as SuqiBreadcrumbBar
import io.github.suqi8.coui.kmp.basic.BreadcrumbItem as SuqiBreadcrumbItem
import io.github.suqi8.coui.kmp.basic.ChipGroup as SuqiChipGroup
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator as SuqiCircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.FloatingActionButton as SuqiFloatingActionButton
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults as SuqiProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.VerticalDivider as SuqiVerticalDivider
import top.yukonga.miuix.kmp.basic.BreadcrumbBar as MiuixBreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbBarDefaults as MiuixBreadcrumbBarDefaults
import top.yukonga.miuix.kmp.basic.BreadcrumbItem as MiuixBreadcrumbItem
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingActionButton as MiuixFloatingActionButton
import top.yukonga.miuix.kmp.basic.FloatingToolbar as MiuixFloatingToolbar
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.NumberPicker as MiuixNumberPicker
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.VerticalDivider as MiuixVerticalDivider
import top.yukonga.miuix.kmp.glass.GlassBottomSheet as MiuixGlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar as MiuixGlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassTextField as MiuixGlassTextField

// ==================== TextField / OutlinedTextField ====================

private val PasswordOutputTransformation = OutputTransformation {
	replace(0, length, "\u2022".repeat(length))
}

@Composable
private fun rememberSyncedTextFieldState(
	value: String,
	onValueChange: (String) -> Unit,
): TextFieldState {
	val textFieldState = rememberTextFieldState(value)
	val currentValue by rememberUpdatedState(value)
	val currentOnValueChange by rememberUpdatedState(onValueChange)
	LaunchedEffect(value) {
		if (textFieldState.text.toString() != value) {
			textFieldState.setTextAndPlaceCursorAtEnd(value)
		}
	}
	LaunchedEffect(textFieldState) {
		snapshotFlow { textFieldState.text.toString() }.collect { newText ->
			if (newText != currentValue) {
				currentOnValueChange(newText)
			}
		}
	}
	return textFieldState
}

@Composable
private fun rememberKeyboardActionHandler(
	keyboardOptions: KeyboardOptions,
	keyboardActions: KeyboardActions,
): KeyboardActionHandler? {
	val currentKeyboardActions by rememberUpdatedState(keyboardActions)
	return if (keyboardActions != KeyboardActions.Default) {
		KeyboardActionHandler { performDefaultAction ->
			val scope = object : KeyboardActionScope {
				override fun defaultKeyboardAction(imeAction: ImeAction) {
					performDefaultAction()
				}
			}
			when (keyboardOptions.imeAction) {
				ImeAction.Done -> currentKeyboardActions.onDone?.invoke(scope)
				ImeAction.Go -> currentKeyboardActions.onGo?.invoke(scope)
				ImeAction.Next -> currentKeyboardActions.onNext?.invoke(scope)
				ImeAction.Previous -> currentKeyboardActions.onPrevious?.invoke(scope)
				ImeAction.Search -> currentKeyboardActions.onSearch?.invoke(scope)
				ImeAction.Send -> currentKeyboardActions.onSend?.invoke(scope)
				else -> currentKeyboardActions.onDone?.invoke(scope)
			}
		}
	} else null
}

@Composable
private fun M3OutlinedTextField(
	value: String,
	onValueChange: (String) -> Unit,
	modifier: Modifier,
	enabled: Boolean,
	readOnly: Boolean,
	textStyle: TextStyle,
	label: (@Composable () -> Unit)?,
	placeholder: (@Composable () -> Unit)?,
	leadingIcon: (@Composable () -> Unit)?,
	trailingIcon: (@Composable () -> Unit)?,
	prefix: (@Composable () -> Unit)?,
	suffix: (@Composable () -> Unit)?,
	supportingText: (@Composable () -> Unit)?,
	isError: Boolean,
	isPassword: Boolean,
	passwordVisible: Boolean,
	keyboardOptions: KeyboardOptions,
	keyboardActions: KeyboardActions,
	singleLine: Boolean,
	maxLines: Int,
	minLines: Int,
	interactionSource: MutableInteractionSource?,
	shape: Shape,
	colors: TextFieldColors,
) {
	if (isPassword) {
		val textFieldState = rememberSyncedTextFieldState(value, onValueChange)
		val onKeyboardAction = rememberKeyboardActionHandler(keyboardOptions, keyboardActions)
		OutlinedSecureTextField(
				state = textFieldState,
				modifier = modifier,
				enabled = enabled,
				textStyle = textStyle,
				label = label?.let { content -> { content() } },
				placeholder = placeholder,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				prefix = prefix,
				suffix = suffix,
				supportingText = supportingText,
				isError = isError,
				textObfuscationMode = if (passwordVisible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
				keyboardOptions = keyboardOptions,
				onKeyboardAction = onKeyboardAction,
				shape = shape,
				colors = colors,
				interactionSource = interactionSource,
		)
	} else {
		OutlinedTextField(
				value = value,
				onValueChange = onValueChange,
				modifier = modifier,
				enabled = enabled,
				readOnly = readOnly,
				textStyle = textStyle,
				label = label,
				placeholder = placeholder,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				prefix = prefix,
				suffix = suffix,
				supportingText = supportingText,
				isError = isError,
				keyboardOptions = keyboardOptions,
				keyboardActions = keyboardActions,
				singleLine = singleLine,
				maxLines = maxLines,
				minLines = minLines,
				interactionSource = interactionSource,
				shape = shape,
				colors = colors,
		)
	}
}

@Composable
fun DesignOutlinedTextField(
	value: String,
	onValueChange: (String) -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	readOnly: Boolean = false,
	textStyle: TextStyle = LocalTextStyle.current,
	label: (@Composable () -> Unit)? = null,
	labelText: String? = null,
	placeholder: (@Composable () -> Unit)? = null,
	placeholderText: String? = null,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	prefix: (@Composable () -> Unit)? = null,
	suffix: (@Composable () -> Unit)? = null,
	supportingText: (@Composable () -> Unit)? = null,
	isError: Boolean = false,
	isPassword: Boolean = false,
	passwordVisible: Boolean = false,
	keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
	keyboardActions: KeyboardActions = KeyboardActions.Default,
	singleLine: Boolean = false,
	maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
	minLines: Int = 1,
	interactionSource: MutableInteractionSource? = null,
	shape: Shape = OutlinedTextFieldDefaults.shape,
	colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val resolvedLabel = labelText ?: placeholderText ?: ""
			Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
				val textFieldState = rememberSyncedTextFieldState(value, onValueChange)
				val lineLimits = if (singleLine || isPassword) {
					TextFieldLineLimits.SingleLine
				} else {
					TextFieldLineLimits.MultiLine(
							minHeightInLines = minLines,
							maxHeightInLines = maxLines.coerceAtLeast(minLines),
					)
				}
				val outputTransformation: OutputTransformation? =
					if (isPassword && !passwordVisible) PasswordOutputTransformation else null
				val onKeyboardAction =
					rememberKeyboardActionHandler(keyboardOptions, keyboardActions)
				val paddedLeadingIcon: (@Composable () -> Unit)? = leadingIcon?.let { icon ->
					{
						Box(
								modifier = Modifier.padding(start = 16.dp, end = 12.dp),
								contentAlignment = Alignment.Center,
						) {
							icon()
						}
					}
				}
				if (LocalMiuixGlassEnabled.current) {
					MiuixGlassTextField(
							state = textFieldState,
							modifier = Modifier.fillMaxWidth(),
							label = resolvedLabel,
							useLabelAsPlaceholder = labelText == null && placeholderText != null,
							enabled = enabled,
							readOnly = readOnly,
							lineLimits = lineLimits,
							leadingIcon = paddedLeadingIcon,
							trailingIcon = trailingIcon ?: suffix,
							keyboardOptions = keyboardOptions,
							onKeyboardAction = onKeyboardAction,
							outputTransformation = outputTransformation,
							interactionSource = interactionSource,
					)
				} else {
					MiuixTextField(
							state = textFieldState,
							modifier = Modifier.fillMaxWidth(),
							label = resolvedLabel,
							useLabelAsPlaceholder = labelText == null && placeholderText != null,
							enabled = enabled,
							readOnly = readOnly,
							lineLimits = lineLimits,
							leadingIcon = paddedLeadingIcon,
							trailingIcon = trailingIcon ?: suffix,
							keyboardOptions = keyboardOptions,
							onKeyboardAction = onKeyboardAction,
							outputTransformation = outputTransformation,
							interactionSource = interactionSource,
					)
				}
				supportingText?.let {
					CompositionLocalProvider(
							LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
							LocalTextStyle provides MiuixTheme.textStyles.footnote1,
					) { it() }
				}
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
				val dark = CouiTheme.isDark
				val baseColors = CouiTextFieldDefaults.underlinedColors(dark)
				val resolvedColors = if (isError) {
					baseColors.copy(
							indicator = baseColors.errorCounter,
							focusedIndicator = baseColors.errorCounter
					)
				} else baseColors
				val resolvedLeading: (@Composable () -> Unit)? = when {
					leadingIcon != null && prefix != null -> {
						{
							Row(
									verticalAlignment = Alignment.CenterVertically,
									horizontalArrangement = Arrangement.spacedBy(4.dp),
							) {
								leadingIcon()
								prefix()
							}
						}
					}

					prefix != null -> prefix
					else -> leadingIcon
				}
				if (isPassword) {
					val textFieldState = rememberSyncedTextFieldState(value, onValueChange)
					val onKeyboardAction =
						rememberKeyboardActionHandler(keyboardOptions, keyboardActions)
					val outputTransformation: OutputTransformation? =
						if (passwordVisible) null else PasswordOutputTransformation
					CouiUnderlinedTextField(
							state = textFieldState,
							modifier = Modifier.fillMaxWidth(),
							enabled = enabled,
							readOnly = readOnly,
							clearable = !readOnly && enabled,
							minLines = 1,
							maxLines = 1,
							keyboardOptions = keyboardOptions,
							onKeyboardAction = onKeyboardAction,
							outputTransformation = outputTransformation,
							interactionSource = interactionSource,
							colors = resolvedColors,
							title = null,
							placeholder = labelText ?: placeholderText,
							leading = resolvedLeading,
							trailing = trailingIcon ?: suffix,
					)
				} else {
					CouiUnderlinedTextField(
							value = value,
							onValueChange = onValueChange,
							modifier = Modifier.fillMaxWidth(),
							enabled = enabled,
							readOnly = readOnly,
							clearable = !readOnly && enabled,
							minLines = if (singleLine) 1 else minLines,
							maxLines = if (singleLine) 1 else maxLines.coerceAtLeast(minLines),
							keyboardOptions = keyboardOptions,
							keyboardActions = keyboardActions,
							interactionSource = interactionSource,
							colors = resolvedColors,
							title = null,
							placeholder = labelText ?: placeholderText,
							leading = resolvedLeading,
							trailing = trailingIcon ?: suffix,
					)
				}
				supportingText?.let {
					CompositionLocalProvider(
							LocalContentColor provides CouiTheme.colorScheme.onSurfaceVariant,
							LocalTextStyle provides MaterialTheme.typography.labelSmall,
					) { it() }
				}
			}
		} else {
			M3OutlinedTextField(
					value = value,
					onValueChange = onValueChange,
					modifier = modifier,
					enabled = enabled,
					readOnly = readOnly,
					textStyle = textStyle,
					label = label,
					placeholder = placeholder,
					leadingIcon = leadingIcon,
					trailingIcon = trailingIcon,
					prefix = prefix,
					suffix = suffix,
					supportingText = supportingText,
					isError = isError,
					isPassword = isPassword,
					passwordVisible = passwordVisible,
					keyboardOptions = keyboardOptions,
					keyboardActions = keyboardActions,
					singleLine = singleLine,
					maxLines = maxLines,
					minLines = minLines,
					interactionSource = interactionSource,
					shape = shape,
					colors = colors,
			)
		}

		else -> M3OutlinedTextField(
				value = value,
				onValueChange = onValueChange,
				modifier = modifier,
				enabled = enabled,
				readOnly = readOnly,
				textStyle = textStyle,
				label = label,
				placeholder = placeholder,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				prefix = prefix,
				suffix = suffix,
				supportingText = supportingText,
				isError = isError,
				isPassword = isPassword,
				passwordVisible = passwordVisible,
				keyboardOptions = keyboardOptions,
				keyboardActions = keyboardActions,
				singleLine = singleLine,
				maxLines = maxLines,
				minLines = minLines,
				interactionSource = interactionSource,
				shape = shape,
				colors = colors,
		)
	}
}

@Composable
fun DesignOutlinedTextField(
	value: TextFieldValue,
	onValueChange: (TextFieldValue) -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	readOnly: Boolean = false,
	textStyle: TextStyle = LocalTextStyle.current,
	label: (@Composable () -> Unit)? = null,
	labelText: String? = null,
	placeholder: (@Composable () -> Unit)? = null,
	placeholderText: String? = null,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	prefix: (@Composable () -> Unit)? = null,
	suffix: (@Composable () -> Unit)? = null,
	supportingText: (@Composable () -> Unit)? = null,
	isError: Boolean = false,
	keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
	keyboardActions: KeyboardActions = KeyboardActions.Default,
	singleLine: Boolean = false,
	maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
	minLines: Int = 1,
	interactionSource: MutableInteractionSource? = null,
	shape: Shape = OutlinedTextFieldDefaults.shape,
	colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignOutlinedTextField(
				value = value.text,
				onValueChange = { onValueChange(value.copy(text = it)) },
				modifier = modifier,
				enabled = enabled,
				readOnly = readOnly,
				textStyle = textStyle,
				label = label,
				labelText = labelText,
				placeholder = placeholder,
				placeholderText = placeholderText,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				prefix = prefix,
				suffix = suffix,
				supportingText = supportingText,
				isError = isError,
				keyboardOptions = keyboardOptions,
				keyboardActions = keyboardActions,
				singleLine = singleLine,
				maxLines = maxLines,
				minLines = minLines,
				interactionSource = interactionSource,
				shape = shape,
				colors = colors,
		)

		else -> OutlinedTextField(
				value = value,
				onValueChange = onValueChange,
				modifier = modifier,
				enabled = enabled,
				readOnly = readOnly,
				textStyle = textStyle,
				label = label,
				placeholder = placeholder,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				prefix = prefix,
				suffix = suffix,
				supportingText = supportingText,
				isError = isError,
				keyboardOptions = keyboardOptions,
				keyboardActions = keyboardActions,
				singleLine = singleLine,
				maxLines = maxLines,
				minLines = minLines,
				interactionSource = interactionSource,
				shape = shape,
				colors = colors,
		)
	}
}

@Composable
fun DesignTextField(
	value: String,
	onValueChange: (String) -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	readOnly: Boolean = false,
	textStyle: TextStyle = LocalTextStyle.current,
	label: (@Composable () -> Unit)? = null,
	labelText: String? = null,
	placeholder: (@Composable () -> Unit)? = null,
	placeholderText: String? = null,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	supportingText: (@Composable () -> Unit)? = null,
	isError: Boolean = false,
	keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
	keyboardActions: KeyboardActions = KeyboardActions.Default,
	singleLine: Boolean = false,
	maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
	minLines: Int = 1,
	interactionSource: MutableInteractionSource? = null,
	shape: Shape = TextFieldDefaults.shape,
	colors: TextFieldColors = TextFieldDefaults.colors(),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignOutlinedTextField(
				value = value,
				onValueChange = onValueChange,
				modifier = modifier,
				enabled = enabled,
				readOnly = readOnly,
				textStyle = textStyle,
				label = label,
				labelText = labelText,
				placeholder = placeholder,
				placeholderText = placeholderText,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				supportingText = supportingText,
				isError = isError,
				keyboardOptions = keyboardOptions,
				keyboardActions = keyboardActions,
				singleLine = singleLine,
				maxLines = maxLines,
				minLines = minLines,
				interactionSource = interactionSource,
				shape = shape,
				colors = colors,
		)

		else -> TextField(
				value = value,
				onValueChange = onValueChange,
				modifier = modifier,
				enabled = enabled,
				readOnly = readOnly,
				textStyle = textStyle,
				label = label,
				placeholder = placeholder,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				supportingText = supportingText,
				isError = isError,
				keyboardOptions = keyboardOptions,
				keyboardActions = keyboardActions,
				singleLine = singleLine,
				maxLines = maxLines,
				minLines = minLines,
				interactionSource = interactionSource,
				shape = shape,
				colors = colors,
		)
	}
}

// ==================== RadioButton / Checkbox / Slider ====================

@Composable
fun DesignRadioButton(
	selected: Boolean,
	onClick: (() -> Unit)?,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> Box(
				modifier = modifier
					.clip(CircleShape)
					.padding(4.dp),
				contentAlignment = Alignment.Center,
		) {
			MiuixRadioButton(
					selected = selected,
					onClick = onClick,
					enabled = enabled,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			Box(
					modifier = modifier
						.sizeIn(minWidth = 40.dp, minHeight = 40.dp)
						.clip(CircleShape)
						.then(
								if (onClick != null) Modifier.clickable(
										enabled = enabled,
										role = Role.RadioButton,
										onClick = onClick
								)
								else Modifier
						)
						.padding(8.dp),
					contentAlignment = Alignment.Center,
			) {
				CouiRadioButton(selected = selected, enabled = enabled)
			}
		} else {
			RadioButton(
					selected = selected,
					onClick = onClick,
					modifier = modifier,
					enabled = enabled
			)
		}

		else -> RadioButton(
				selected = selected,
				onClick = onClick,
				modifier = modifier,
				enabled = enabled
		)
	}
}

@Composable
fun DesignCheckbox(
	checked: Boolean,
	onCheckedChange: ((Boolean) -> Unit)?,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixCheckbox(
				state = if (checked) ToggleableState.On else ToggleableState.Off,
				onClick = onCheckedChange?.let { cb -> { cb(!checked) } },
				modifier = modifier,
				enabled = enabled,
		)

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			Box(
					modifier = modifier.then(
							if (onCheckedChange != null) Modifier.clickable(
							enabled = enabled,
							role = Role.Checkbox
					) {
						onCheckedChange(!checked)
					} else Modifier),
					contentAlignment = Alignment.Center,
			) {
				CouiCheckbox(checked = checked, enabled = enabled)
			}
		} else {
			Checkbox(
					checked = checked,
					onCheckedChange = onCheckedChange,
					modifier = modifier,
					enabled = enabled
			)
		}

		else -> Checkbox(
				checked = checked,
				onCheckedChange = onCheckedChange,
				modifier = modifier,
				enabled = enabled
		)
	}
}

/**
 * 为离散步进滑块生成关键点列表（包含起止端点，最多 15 个中间步进点，避免密集粘连）。
 * 连续滑块（`steps == 0`）或步进过密（如百分制 `steps = 99`）时返回 `null`。
 */
internal fun computeSliderKeyPoints(
	valueRange: ClosedFloatingPointRange<Float>,
	steps: Int,
): List<Float>? {
	if (steps !in 1..15) return null
	val start = valueRange.start
	val span = valueRange.endInclusive - start
	if (span <= 0f) return null
	return List(steps + 2) { index ->
		start + span * index / (steps + 1)
	}
}

@Composable
fun DesignSlider(
	value: Float,
	onValueChange: (Float) -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
	steps: Int = 0,
	onValueChangeFinished: (() -> Unit)? = null,
	colors: SliderColors = SliderDefaults.colors(),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val keyPoints =
				remember(valueRange, steps) { computeSliderKeyPoints(valueRange, steps) }
			MiuixSlider(
					value = value,
					onValueChange = onValueChange,
					modifier = modifier,
					enabled = enabled,
					valueRange = valueRange,
					steps = steps,
					onValueChangeFinished = onValueChangeFinished,
					showKeyPoints = keyPoints != null,
					keyPoints = keyPoints,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiSlider(
					value = value,
					onValueChange = onValueChange,
					modifier = modifier,
					valueRange = valueRange,
					steps = steps,
					enabled = enabled,
					onValueChangeFinished = { onValueChangeFinished?.invoke() },
			)
		} else {
			val sliderState = rememberSliderState(
					value = value,
					steps = steps,
					trackRange = valueRange,
			)
			LaunchedEffect(value) {
				if (sliderState.value != value) sliderState.value = value
			}
			Slider(
					state = sliderState,
					onValueChange = {
						sliderState.value = it
						onValueChange(it)
					},
					modifier = modifier,
					enabled = enabled,
					onValueChangeFinished = onValueChangeFinished,
					colors = colors,
			)
		}

		else -> {
			val sliderState = rememberSliderState(
					value = value,
					steps = steps,
					trackRange = valueRange,
			)
			LaunchedEffect(value) {
				if (sliderState.value != value) sliderState.value = value
			}
			Slider(
					state = sliderState,
					onValueChange = {
						sliderState.value = it
						onValueChange(it)
					},
					modifier = modifier,
					enabled = enabled,
					onValueChangeFinished = onValueChangeFinished,
					colors = colors,
			)
		}
	}
}

@Composable
fun DesignSlider(
	state: SliderState,
	modifier: Modifier = Modifier,
	onValueChange: (Float) -> Unit = { state.value = it },
	enabled: Boolean = true,
	onValueChangeFinished: (() -> Unit)? = null,
	colors: SliderColors = SliderDefaults.colors(),
	interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
	thumb: @Composable (SliderState) -> Unit = {
		SliderDefaults.Thumb(
				interactionSource = interactionSource,
				colors = colors,
				enabled = enabled,
		)
	},
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val keyPoints = remember(state.trackRange, state.steps) {
				computeSliderKeyPoints(state.trackRange, state.steps)
			}
			MiuixSlider(
					value = state.value,
					onValueChange = {
						state.value = it
						onValueChange(it)
					},
					modifier = modifier,
					enabled = enabled,
					valueRange = state.trackRange,
					steps = state.steps,
					onValueChangeFinished = onValueChangeFinished,
					showKeyPoints = keyPoints != null,
					keyPoints = keyPoints,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiSlider(
					value = state.value,
					onValueChange = {
						state.value = it
						onValueChange(it)
					},
					modifier = modifier,
					valueRange = state.trackRange,
					steps = state.steps,
					enabled = enabled,
					onValueChangeFinished = { onValueChangeFinished?.invoke() },
			)
		} else {
			Slider(
					state = state,
					onValueChange = onValueChange,
					modifier = modifier,
					enabled = enabled,
					onValueChangeFinished = onValueChangeFinished,
					colors = colors,
					interactionSource = interactionSource,
					thumb = thumb,
			)
		}

		else -> Slider(
				state = state,
				onValueChange = onValueChange,
				modifier = modifier,
				enabled = enabled,
				onValueChangeFinished = onValueChangeFinished,
				colors = colors,
				interactionSource = interactionSource,
				thumb = thumb,
		)
	}
}

// ==================== WheelPicker / NumberPicker ====================

@Composable
fun DesignWheelPicker(
	entries: List<String>,
	selectedIndex: Int,
	onSelected: (Int) -> Unit,
	modifier: Modifier = Modifier,
	visibleCount: Int = 3,
	label: String = "",
) {
	if (entries.isEmpty()) return
	val safeIndex = selectedIndex.coerceIn(entries.indices)
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixNumberPicker(
				value = safeIndex,
				onValueChange = onSelected,
				modifier = modifier,
				range = entries.indices,
				label = { entries.getOrElse(it) { "" } },
				visibleItemCount = visibleCount,
		)

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiWheelPicker(
					modifier = modifier.widthIn(min = CouiPickerDefaults.columnWidth),
					value = safeIndex,
					onValueChange = onSelected,
					valueRange = entries.indices,
					label = label,
					wrap = false,
					colors = CouiPickerDefaults.wheelColors(dark = CouiTheme.isDark),
					formatter = { entries.getOrElse(it) { "" } },
			)
		} else {
			PreferenceWheelPicker(
					entries = entries,
					selectedIndex = safeIndex,
					onSelected = onSelected,
					modifier = modifier,
					visibleCount = visibleCount,
			)
		}

		else -> PreferenceWheelPicker(
				entries = entries,
				selectedIndex = safeIndex,
				onSelected = onSelected,
				modifier = modifier,
				visibleCount = visibleCount,
		)
	}
}

// ==================== Progress Indicators ====================

@Composable
fun DesignCircularProgressIndicator(
	modifier: Modifier = Modifier,
	progress: (() -> Float)? = null,
	color: Color = ProgressIndicatorDefaults.circularColor,
	trackColor: Color = ProgressIndicatorDefaults.circularDeterminateTrackColor,
	strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth,
	strokeCap: StrokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> if (progress != null) {
			MiuixCircularProgressIndicator(
					progress = progress,
					modifier = modifier,
					strokeWidth = strokeWidth,
			)
		} else {
			MiuixCircularProgressIndicator(
					modifier = modifier,
					strokeWidth = strokeWidth,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultColor = ProgressIndicatorDefaults.circularColor
			val defaultTrack = ProgressIndicatorDefaults.circularDeterminateTrackColor
			val resolvedColor =
				if (color != defaultColor && color != Color.Unspecified) color else COUITheme.colorScheme.primary
			val resolvedTrack =
				if (trackColor != defaultTrack && trackColor != Color.Unspecified) trackColor else COUITheme.colorScheme.divider
			BoxWithConstraints(
					modifier = modifier,
					contentAlignment = Alignment.Center,
			) {
				val boundedDiameter =
					if (constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
						minOf(maxWidth, maxHeight)
					} else {
						null
					}
				if (progress != null) {
					// SuqiCircularProgressIndicator 内置 outerDiameter = size - 8.dp（两端各 4.dp padding），
					// 传 size = diameter + 8.dp 并用 requiredSize(diameter) 才能与调用方 Modifier.size(...) 对齐。
					val diameter = boundedDiameter
						?: SuqiProgressIndicatorDefaults.LargeCircularProgressIndicatorSize
					val progressValue = progress()
					SuqiCircularProgressIndicator(
							modifier = Modifier.requiredSize(diameter),
							progress = progressValue,
							colors = SuqiProgressIndicatorDefaults.circularProgressIndicatorColors(
									foregroundColor = resolvedColor,
									backgroundColor = resolvedTrack,
							),
							strokeWidth = strokeWidth,
							size = diameter + 8.dp,
					)
				} else {
					val diameter =
						boundedDiameter ?: SuqiProgressIndicatorDefaults.DefaultLoadingViewSize
					SuqiCircularProgressIndicator(
							modifier = Modifier.size(diameter),
							progress = null,
							colors = SuqiProgressIndicatorDefaults.loadingViewColors(
									foregroundColor = resolvedColor,
									backgroundColor = resolvedTrack,
							),
							strokeWidth = strokeWidth,
							size = diameter,
					)
				}
			}
		} else if (progress != null) {
			CircularProgressIndicator(
					progress = progress,
					modifier = modifier,
					color = color,
					trackColor = trackColor,
					strokeWidth = strokeWidth,
					strokeCap = strokeCap,
			)
		} else {
			CircularProgressIndicator(
					modifier = modifier,
					color = color,
					strokeWidth = strokeWidth,
					strokeCap = strokeCap,
			)
		}

		else -> if (progress != null) {
			CircularProgressIndicator(
					progress = progress,
					modifier = modifier,
					color = color,
					trackColor = trackColor,
					strokeWidth = strokeWidth,
					strokeCap = strokeCap,
			)
		} else {
			CircularProgressIndicator(
					modifier = modifier,
					color = color,
					strokeWidth = strokeWidth,
					strokeCap = strokeCap,
			)
		}
	}
}

// ==================== Dividers ====================

@Composable
fun DesignHorizontalDivider(
	modifier: Modifier = Modifier,
	thickness: Dp = 1.dp,
	color: Color = MaterialTheme.colorScheme.outlineVariant,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixHorizontalDivider(modifier = modifier, thickness = thickness)
		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiDivider(modifier = modifier, startIndent = 0.dp, endIndent = 0.dp)
		} else {
			HorizontalDivider(modifier = modifier, thickness = thickness, color = color)
		}

		else -> HorizontalDivider(modifier = modifier, thickness = thickness, color = color)
	}
}

@Composable
fun DesignVerticalDivider(
	modifier: Modifier = Modifier,
	thickness: Dp = 1.dp,
	color: Color = MaterialTheme.colorScheme.outlineVariant,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixVerticalDivider(modifier = modifier, thickness = thickness)
		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			SuqiVerticalDivider(modifier = modifier, thickness = thickness)
		} else {
			VerticalDivider(modifier = modifier, thickness = thickness, color = color)
		}

		else -> VerticalDivider(modifier = modifier, thickness = thickness, color = color)
	}
}

// ==================== ModalBottomSheet ====================

/**
 * 标记当前 [DesignBottomSheet] 外层容器是否已提供垂直滚动（例如 `CouiBottomSheet` 内置 `verticalScroll`），
 * 避免子内容重复嵌套 `verticalScroll` 或 `LazyColumn`/`LazyVerticalGrid` 触发无限高度约束崩溃。
 */
val LocalBottomSheetProvidesScroll = compositionLocalOf { false }

/**
 * 底部弹层内的垂直滚动修饰符：若外层弹层已自带滚动（COUI），则直接透传避免嵌套崩溃；
 * 否则启用 [verticalScroll] 保证 Material 3 / Miuix 长内容可正常滚动。
 */
@Composable
fun Modifier.bottomSheetVerticalScroll(): Modifier =
	if (LocalBottomSheetProvidesScroll.current) this
	else this.verticalScroll(rememberScrollState())

data class DesignSheetAction(
	val label: String,
	val onClick: () -> Unit,
	val enabled: Boolean = true,
	val isPrimary: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignBottomSheet(
	onDismissRequest: () -> Unit,
	modifier: Modifier = Modifier,
	title: String? = null,
	leadingAction: DesignSheetAction? = null,
	trailingAction: DesignSheetAction? = null,
	sheetState: SheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
	dragHandle: (@Composable () -> Unit)? = { BottomSheetDefaults.DragHandle() },
	content: @Composable ColumnScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val miuixBackdrop = LocalMiuixBackdrop.current
			if (LocalMiuixGlassEnabled.current && miuixBackdrop != null) {
				MiuixGlassBottomSheet(
						show = true,
						backdrop = miuixBackdrop,
						modifier = modifier,
						title = title,
						insideMargin = DesignOverlayDefaults.SheetBodyInsideMargin,
						startAction = leadingAction?.let { action ->
							{
								Box(Modifier.padding(start = DesignOverlayDefaults.SheetHeaderHorizontalPadding)) {
									MiuixSheetActionButton(action)
								}
							}
						},
						endAction = trailingAction?.let { action ->
							{
								Box(Modifier.padding(end = DesignOverlayDefaults.SheetHeaderHorizontalPadding)) {
									MiuixSheetActionButton(action)
								}
							}
						},
						onDismissRequest = onDismissRequest,
				) { _ ->
					CompositionLocalProvider(
							LocalInsideMiuixGlassSurface provides true,
							LocalContentColor provides MiuixTheme.colorScheme.onSurface,
					) {
						Column(
								modifier = Modifier
									.fillMaxWidth()
									.navigationBarsPadding()
									.padding(bottom = DesignOverlayDefaults.SheetBottomPadding),
								content = content,
						)
					}
				}
			} else {
				WindowBottomSheet(
						show = true,
						modifier = modifier,
						title = title,
						insideMargin = DesignOverlayDefaults.SheetBodyInsideMargin,
						startAction = leadingAction?.let { action ->
							{
								Box(Modifier.padding(start = DesignOverlayDefaults.SheetHeaderHorizontalPadding)) {
									MiuixSheetActionButton(action)
								}
							}
						},
						endAction = trailingAction?.let { action ->
							{
								Box(Modifier.padding(end = DesignOverlayDefaults.SheetHeaderHorizontalPadding)) {
									MiuixSheetActionButton(action)
								}
							}
						},
						onDismissRequest = onDismissRequest,
				) {
					CompositionLocalProvider(
							LocalContentColor provides MiuixTheme.colorScheme.onSurface,
					) {
						Column(
								modifier = Modifier
									.fillMaxWidth()
									.navigationBarsPadding()
									.padding(bottom = DesignOverlayDefaults.SheetBottomPadding),
								content = content,
						)
					}
				}
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val visibleState = remember { mutableStateOf(true) }
			val dark = CouiTheme.isDark
			// CouiSheetDefaults.colors(false) 与 CouiPresets.Light.card 同为纯白，导致弹窗内 Preference 卡片无边界；
			// 统一使用页面底色 background，与卡片保持清晰分层，并关闭 material 混色避免浅色下被洗白。
			val sheetColors = CouiSheetDefaults.colors(dark).copy(
					surface = CouiTheme.colorScheme.background,
			)
			LaunchedEffect(visibleState.value) {
				if (!visibleState.value) onDismissRequest()
			}
			CouiBottomSheet(
					visible = visibleState,
					modifier = modifier,
					onDismissRequest = onDismissRequest,
					colors = sheetColors,
					material = null,
					leadingButton = leadingAction?.let { action ->
						CouiSheetButton(
								onClick = action.onClick,
								label = action.label,
								enabled = action.enabled,
						)
					},
					titleContent = title?.let { t ->
						{
							Text(
									text = t,
									style = MaterialTheme.typography.titleMedium,
									color = CouiTheme.colorScheme.onSurface,
							)
						}
					},
					trailingButton = trailingAction?.let { action ->
						CouiSheetButton(
								onClick = action.onClick,
								label = action.label,
								enabled = action.enabled,
						)
					},
					showDragHandle = dragHandle != null,
			) {
				CompositionLocalProvider(
						LocalBottomSheetProvidesScroll provides true,
						LocalContentColor provides CouiTheme.colorScheme.onSurface,
				) {
					Column(
							modifier = Modifier
								.fillMaxWidth()
								.padding(bottom = DesignOverlayDefaults.SheetBottomPadding),
							content = content,
					)
				}
			}
		} else {
			ModalBottomSheet(
					onDismissRequest = onDismissRequest,
					modifier = modifier,
					sheetState = sheetState,
					containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
					dragHandle = dragHandle,
					content = {
						Material3SheetHeader(
								title = title,
								leadingAction = leadingAction,
								trailingAction = trailingAction,
						)
						Column(
								modifier = Modifier
									.fillMaxWidth()
									.padding(bottom = DesignOverlayDefaults.SheetBottomPadding),
								content = content,
						)
					},
			)
		}

		else -> ModalBottomSheet(
				onDismissRequest = onDismissRequest,
				modifier = modifier,
				sheetState = sheetState,
				containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
				dragHandle = dragHandle,
				content = {
					Material3SheetHeader(
							title = title,
							leadingAction = leadingAction,
							trailingAction = trailingAction,
					)
					Column(
							modifier = Modifier
								.fillMaxWidth()
								.padding(bottom = DesignOverlayDefaults.SheetBottomPadding),
							content = content,
					)
				},
		)
	}
}

@Composable
private fun MiuixSheetActionButton(action: DesignSheetAction) {
	val color = when {
		!action.enabled -> MiuixTheme.colorScheme.disabledOnSecondaryVariant
		action.isPrimary -> MiuixTheme.colorScheme.primary
		else -> MiuixTheme.colorScheme.onSurface
	}
	Box(
			modifier = Modifier
				.clip(RoundedCornerShape(10.dp))
				.clickable(enabled = action.enabled, onClick = action.onClick)
				.sizeIn(minWidth = 44.dp, minHeight = 40.dp)
				.padding(horizontal = 10.dp, vertical = 6.dp),
			contentAlignment = Alignment.Center,
	) {
		Text(
				text = action.label,
				style = MiuixTheme.textStyles.button,
				color = color,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
		)
	}
}

@Composable
private fun ColumnScope.Material3SheetHeader(
	title: String?,
	leadingAction: DesignSheetAction?,
	trailingAction: DesignSheetAction?,
) {
	if (leadingAction == null && trailingAction == null) {
		if (title != null) {
			Text(
					text = title,
					style = MaterialTheme.typography.titleMedium,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier
						.align(Alignment.CenterHorizontally)
						.padding(
								horizontal = DesignOverlayDefaults.SheetHeaderHorizontalPadding,
								vertical = 4.dp,
						),
			)
		}
		return
	}
	Box(
			modifier = Modifier
				.fillMaxWidth()
				.padding(
						horizontal = DesignOverlayDefaults.SheetHeaderHorizontalPadding,
						vertical = 4.dp,
				),
	) {
		if (leadingAction != null) {
			TextButton(
					onClick = leadingAction.onClick,
					enabled = leadingAction.enabled,
					modifier = Modifier.align(Alignment.CenterStart),
			) {
				Text(
						text = leadingAction.label,
						color = if (leadingAction.isPrimary && leadingAction.enabled) {
							MaterialTheme.colorScheme.primary
						} else if (leadingAction.enabled) {
							MaterialTheme.colorScheme.onSurfaceVariant
						} else {
							MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
						},
				)
			}
		}
		if (title != null) {
			Text(
					text = title,
					style = MaterialTheme.typography.titleMedium,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier
						.align(Alignment.Center)
						.padding(horizontal = 72.dp),
			)
		}
		if (trailingAction != null) {
			TextButton(
					onClick = trailingAction.onClick,
					enabled = trailingAction.enabled,
					modifier = Modifier.align(Alignment.CenterEnd),
			) {
				Text(
						text = trailingAction.label,
						color = if (trailingAction.isPrimary && trailingAction.enabled) {
							MaterialTheme.colorScheme.primary
						} else if (trailingAction.enabled) {
							MaterialTheme.colorScheme.onSurface
						} else {
							MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
						},
				)
			}
		}
	}
}

// ==================== Buttons ====================

@Composable
fun DesignButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = ButtonDefaults.shape,
	shapes: ButtonShapes? = null,
	colors: ButtonColors = ButtonDefaults.buttonColors(),
	elevation: ButtonElevation? = ButtonDefaults.buttonElevation(),
	border: BorderStroke? = null,
	contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
	content: @Composable RowScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixButton(
				onClick = onClick,
				modifier = modifier,
				enabled = enabled,
				colors = MiuixButtonDefaults.buttonColorsPrimary(),
				insideMargin = contentPadding,
				content = {
					CompositionLocalProvider(
							LocalContentColor provides if (enabled) MiuixTheme.colorScheme.onPrimary
							else MiuixTheme.colorScheme.disabledOnPrimaryButton,
					) {
						content()
					}
				},
		)

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					style = CouiButtonStyle.Primary,
					contentPadding = contentPadding,
					content = {
						CompositionLocalProvider(
								LocalContentColor provides CouiTheme.colorScheme.onAccent,
						) {
							content()
						}
					},
			)
		} else if (shapes != null) {
			Button(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			Button(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		}

		else -> if (shapes != null) {
			Button(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			Button(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		}
	}
}

@Composable
fun DesignFilledTonalButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = ButtonDefaults.filledTonalShape,
	shapes: ButtonShapes? = null,
	colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
	elevation: ButtonElevation? = ButtonDefaults.filledTonalButtonElevation(),
	border: BorderStroke? = null,
	contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
	content: @Composable RowScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val defaultColors = ButtonDefaults.filledTonalButtonColors()
			val isCustom =
				colors.containerColor != defaultColors.containerColor && colors.containerColor != Color.Unspecified
			val container =
				if (isCustom) colors.containerColor else MiuixTheme.colorScheme.tertiaryContainer
			val contentColor =
				if (isCustom) colors.contentColor else MiuixTheme.colorScheme.onTertiaryContainer
			MiuixButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					colors = MiuixButtonDefaults.buttonColors(
							color = container,
							contentColor = contentColor
					),
					insideMargin = contentPadding,
					content = {
						CompositionLocalProvider(
								LocalContentColor provides if (enabled) contentColor
								else MiuixTheme.colorScheme.disabledOnSecondaryVariant,
						) {
							content()
						}
					},
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultColors = ButtonDefaults.filledTonalButtonColors()
			val isCustom =
				colors.containerColor != defaultColors.containerColor && colors.containerColor != Color.Unspecified
			CouiButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					style = CouiButtonStyle.Secondary,
					colors = if (isCustom) CouiButtonDefaults.secondaryColors().copy(
							surface = colors.containerColor,
							content = colors.contentColor,
					) else CouiButtonDefaults.secondaryColors(),
					contentPadding = contentPadding,
					content = content,
			)
		} else if (shapes != null) {
			FilledTonalButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			FilledTonalButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		}

		else -> if (shapes != null) {
			FilledTonalButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			FilledTonalButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		}
	}
}

@Composable
fun DesignOutlinedButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = ButtonDefaults.outlinedShape,
	shapes: ButtonShapes? = null,
	colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
	elevation: ButtonElevation? = null,
	border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
	contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
	content: @Composable RowScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixButton(
				onClick = onClick,
				modifier = modifier.border(
						BorderStroke(1.dp, MiuixTheme.colorScheme.outline),
						RoundedCornerShape(16.dp),
				),
				enabled = enabled,
				colors = MiuixButtonDefaults.buttonColors(
						color = Color.Transparent,
						contentColor = MiuixTheme.colorScheme.onSurface,
				),
				insideMargin = contentPadding,
				content = {
					CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurface) {
						content()
					}
				},
		)

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiButton(
					onClick = onClick,
					modifier = modifier,
					/*.border(
										BorderStroke(1.dp, CouiTheme.colorScheme.outlineVariant),
										CouiCapsuleShape,
									)*/
					enabled = enabled,
//				style = CouiButtonStyle.Transparent,
					contentPadding = contentPadding,
					content = {
						CompositionLocalProvider(
								LocalContentColor provides CouiTheme.colorScheme.onSurface,
						) {
							content()
						}
					},
			)
		} else if (shapes != null) {
			OutlinedButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			OutlinedButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		}

		else -> if (shapes != null) {
			OutlinedButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			OutlinedButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border,
					contentPadding = contentPadding,
					content = content
			)
		}
	}
}

@Composable
fun DesignTextButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	shape: Shape = ButtonDefaults.textShape,
	shapes: ButtonShapes? = null,
	colors: ButtonColors = ButtonDefaults.textButtonColors(),
	contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
	content: @Composable RowScope.() -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val defaultColors = ButtonDefaults.textButtonColors()
			val isCustom =
				colors.contentColor != defaultColors.contentColor && colors.contentColor != Color.Unspecified
			val contentColor = if (isCustom) colors.contentColor else MiuixTheme.colorScheme.primary
			MiuixButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					colors = MiuixButtonDefaults.buttonColors(
							color = Color.Transparent,
							contentColor = contentColor,
					),
					insideMargin = contentPadding,
					content = {
						CompositionLocalProvider(
								LocalContentColor provides if (enabled) contentColor else MiuixTheme.colorScheme.disabledOnSurface,
						) {
							content()
						}
					},
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val defaultColors = ButtonDefaults.textButtonColors()
			val isCustom =
				colors.contentColor != defaultColors.contentColor && colors.contentColor != Color.Unspecified
			val contentColor =
				if (isCustom) colors.contentColor else CouiTheme.colorScheme.accentOnSurface
			CouiButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					style = CouiButtonStyle.Transparent,
					contentPadding = contentPadding,
					content = {
						CompositionLocalProvider(
								LocalContentColor provides if (enabled) contentColor else CouiTheme.colorScheme.onSurfaceVariant.copy(
										alpha = 0.45f
								),
						) {
							content()
						}
					},
			)
		} else if (shapes != null) {
			TextButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			TextButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					contentPadding = contentPadding,
					content = content
			)
		}

		else -> if (shapes != null) {
			TextButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shapes = shapes,
					colors = colors,
					contentPadding = contentPadding,
					content = content
			)
		} else {
			TextButton(
					onClick = onClick,
					modifier = modifier,
					enabled = enabled,
					shape = shape,
					colors = colors,
					contentPadding = contentPadding,
					content = content
			)
		}
	}
}

// ==================== Chips ====================

@Composable
fun DesignFilterChip(
	selected: Boolean,
	onClick: () -> Unit,
	label: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	shape: Shape = FilterChipDefaults.shape,
	colors: SelectableChipColors = FilterChipDefaults.filterChipColors(),
	elevation: SelectableChipElevation? = FilterChipDefaults.filterChipElevation(),
	border: BorderStroke? = FilterChipDefaults.filterChipBorder(enabled, selected),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val bg =
				if (selected) MiuixTheme.colorScheme.tertiaryContainer else MiuixTheme.colorScheme.surfaceContainerHigh
			val fg =
				if (selected) MiuixTheme.colorScheme.onTertiaryContainer else MiuixTheme.colorScheme.onSurface
			Row(
					modifier = modifier
						.clip(RoundedCornerShape(10.dp))
						.background(if (enabled) bg else bg.copy(alpha = 0.5f))
						.clickable(enabled = enabled, onClick = onClick)
						.padding(horizontal = 12.dp, vertical = 6.dp),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(4.dp),
			) {
				CompositionLocalProvider(
						LocalContentColor provides fg,
						LocalTextStyle provides MaterialTheme.typography.labelMedium,
				) {
					leadingIcon?.invoke()
					label()
					trailingIcon?.invoke()
				}
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val dark = CouiTheme.isDark
			val unselectedBg = if (dark) Color(0x1FFFFFFF) else Color(0x0D000000)
			val selectedBg = CouiTheme.colorScheme.accent.copy(alpha = if (dark) 0.24f else 0.14f)
				.compositeOver(CouiTheme.colorScheme.card)
			val bg = if (selected) selectedBg else unselectedBg
			val fg =
				if (selected) CouiTheme.colorScheme.accentOnSurface else CouiTheme.colorScheme.onSurface
			val interactionSource = remember { MutableInteractionSource() }
			Row(
					modifier = modifier
						.clip(CouiCapsuleShape)
						.background(if (enabled) bg else bg.copy(alpha = 0.5f))
						.couiButtonFeedback(dark, interactionSource, enabled)
						.clickable(
								interactionSource = interactionSource,
								indication = null,
								enabled = enabled,
								onClick = onClick,
						)
						.padding(horizontal = 12.dp, vertical = 6.dp),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(4.dp),
			) {
				CompositionLocalProvider(
						LocalContentColor provides if (enabled) fg else CouiTheme.colorScheme.onSurfaceVariant.copy(
								alpha = 0.5f
						),
						LocalTextStyle provides MaterialTheme.typography.labelMedium,
				) {
					leadingIcon?.invoke()
					label()
					trailingIcon?.invoke()
				}
			}
		} else {
			FilterChip(
					selected = selected,
					onClick = onClick,
					label = label,
					modifier = modifier,
					enabled = enabled,
					leadingIcon = leadingIcon,
					trailingIcon = trailingIcon,
					shape = shape,
					colors = colors,
					elevation = elevation,
					border = border
			)
		}

		else -> FilterChip(
				selected = selected,
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				shape = shape,
				colors = colors,
				elevation = elevation,
				border = border,
		)
	}
}

@Composable
fun DesignAssistChip(
	onClick: () -> Unit,
	label: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	shape: Shape = AssistChipDefaults.shape,
	colors: ChipColors = AssistChipDefaults.assistChipColors(),
	elevation: ChipElevation? = AssistChipDefaults.assistChipElevation(),
	border: BorderStroke? = AssistChipDefaults.assistChipBorder(enabled),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignFilterChip(
				selected = false,
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
		)

		else -> AssistChip(
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				shape = shape,
				colors = colors,
				elevation = elevation,
				border = border,
		)
	}
}

@Composable
fun DesignElevatedFilterChip(
	selected: Boolean,
	onClick: () -> Unit,
	label: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	shape: Shape = FilterChipDefaults.shape,
	colors: SelectableChipColors = FilterChipDefaults.elevatedFilterChipColors(),
	elevation: SelectableChipElevation? = FilterChipDefaults.elevatedFilterChipElevation(),
	border: BorderStroke? = null,
	contentPadding: PaddingValues = FilterChipDefaults.ContentPadding,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignFilterChip(
				selected = selected,
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
		)

		else -> ElevatedFilterChip(
				selected = selected,
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				shape = shape,
				colors = colors,
				elevation = elevation,
				border = border,
				contentPadding = contentPadding,
		)
	}
}

@Composable
fun DesignElevatedAssistChip(
	onClick: () -> Unit,
	label: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	leadingIcon: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	shape: Shape = AssistChipDefaults.shape,
	colors: ChipColors = AssistChipDefaults.elevatedAssistChipColors(),
	elevation: ChipElevation? = AssistChipDefaults.elevatedAssistChipElevation(),
	border: BorderStroke? = null,
	contentPadding: PaddingValues = AssistChipDefaults.ContentPadding,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignAssistChip(
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
		)

		else -> ElevatedAssistChip(
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				trailingIcon = trailingIcon,
				shape = shape,
				colors = colors,
				elevation = elevation,
				border = border,
				contentPadding = contentPadding,
		)
	}
}

@Composable
fun DesignInputChip(
	selected: Boolean,
	onClick: () -> Unit,
	label: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	leadingIcon: (@Composable () -> Unit)? = null,
	avatar: (@Composable () -> Unit)? = null,
	trailingIcon: (@Composable () -> Unit)? = null,
	shape: Shape = InputChipDefaults.shape,
	colors: SelectableChipColors = InputChipDefaults.inputChipColors(),
	elevation: SelectableChipElevation? = InputChipDefaults.inputChipElevation(),
	border: BorderStroke? = InputChipDefaults.inputChipBorder(enabled, selected),
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignFilterChip(
				selected = selected,
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon ?: avatar,
				trailingIcon = trailingIcon,
		)

		else -> InputChip(
				selected = selected,
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = leadingIcon,
				avatar = avatar,
				trailingIcon = trailingIcon,
				shape = shape,
				colors = colors,
				elevation = elevation,
				border = border,
		)
	}
}

@Composable
fun DesignSuggestionChip(
	onClick: () -> Unit,
	label: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	icon: (@Composable () -> Unit)? = null,
	shape: Shape = SuggestionChipDefaults.shape,
	colors: ChipColors = SuggestionChipDefaults.suggestionChipColors(),
	elevation: ChipElevation? = SuggestionChipDefaults.suggestionChipElevation(),
	border: BorderStroke? = SuggestionChipDefaults.suggestionChipBorder(enabled),
	contentPadding: PaddingValues = SuggestionChipDefaults.ContentPadding,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX, UiStyle.COUI -> DesignAssistChip(
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				leadingIcon = icon,
		)

		else -> SuggestionChip(
				onClick = onClick,
				label = label,
				modifier = modifier,
				enabled = enabled,
				icon = icon,
				shape = shape,
				colors = colors,
				elevation = elevation,
				border = border,
				contentPadding = contentPadding,
		)
	}
}

// ==================== FloatingToolbar ====================

/**
 * 三风格统一的悬浮工具栏（用于评教问卷、崩溃页等底部动作条）：
 * - Material 3：使用原生 [HorizontalFloatingToolbar]（与图片查看器一致）。
 * - Miuix：使用圆角胶囊悬浮栏，带细边与阴影，窄屏支持横向滚动。
 * - COUI (API 31+)：使用 [CouiCapsuleShape] 胶囊悬浮栏与 [couiButtonFeedback] 触感反馈。
 */
@Composable
fun DesignFloatingToolbar(
	actions: List<MenuItem>,
	modifier: Modifier = Modifier,
	backdrop: CouiBackdrop? = null,
) {
	if (actions.isEmpty()) return
	val resolvedBackdrop = backdrop ?: LocalDesignCouiBackdrop.current
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val toolbarContent: @Composable () -> Unit = {
				Row(
						modifier = Modifier
							.horizontalScroll(rememberScrollState())
							.padding(horizontal = 8.dp, vertical = 6.dp),
						horizontalArrangement = Arrangement.spacedBy(4.dp),
						verticalAlignment = Alignment.CenterVertically,
				) {
					actions.forEach { action ->
						val contentColor = if (action.enabled) MiuixTheme.colorScheme.onSurface
						else MiuixTheme.colorScheme.disabledOnSurface
						val iconVec: ImageVector? = action.iconVector
							?: action.iconResource?.let { ImageVector.vectorResource(it) }
						Row(
								modifier = Modifier
									.clip(CircleShape)
									.clickable(enabled = action.enabled, onClick = action.onClick)
									.padding(horizontal = 12.dp, vertical = 8.dp),
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(6.dp),
						) {
							iconVec?.let {
								Icon(
										imageVector = it,
										contentDescription = action.title,
										tint = contentColor,
										modifier = Modifier.size(18.dp),
								)
							}
							action.title?.let { title ->
								Text(
										text = title,
										style = MaterialTheme.typography.labelLarge,
										color = contentColor,
										maxLines = 1,
										overflow = TextOverflow.Ellipsis,
								)
							}
						}
					}
				}
			}
			if (LocalMiuixGlassEnabled.current) {
				MiuixGlassFloatingToolbar(
						modifier = modifier,
						backdrop = LocalMiuixBackdrop.current,
						content = toolbarContent,
				)
			} else {
				MiuixFloatingToolbar(
						modifier = modifier,
						showDivider = true,
						content = toolbarContent,
				)
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && resolvedBackdrop != null) {
			val toolbarItems = actions.mapIndexed { idx, action ->
				val iconVec: ImageVector =
					action.iconVector ?: action.iconResource?.let { ImageVector.vectorResource(it) }
					?: Icons.Rounded.MoreHoriz
				CouiFloatingToolbarItem(
						value = idx,
						label = action.title.orEmpty(),
						icon = iconVec,
						enabled = action.enabled,
				)
			}
			CouiFloatingToolbar(
					modifier = modifier,
					items = toolbarItems,
					backdrop = resolvedBackdrop,
					onItemClick = { index -> actions.getOrNull(index)?.onClick?.invoke() },
			)
		} else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			Surface(
					modifier = modifier,
					shape = CouiCapsuleShape,
					color = CouiTheme.colorScheme.card,
					shadowElevation = 6.dp,
					border = BorderStroke(0.5.dp, CouiTheme.colorScheme.outlineVariant),
			) {
				Row(
						modifier = Modifier
							.horizontalScroll(rememberScrollState())
							.padding(horizontal = 8.dp, vertical = 6.dp),
						horizontalArrangement = Arrangement.spacedBy(4.dp),
						verticalAlignment = Alignment.CenterVertically,
				) {
					actions.forEach { action ->
						val interactionSource = remember { MutableInteractionSource() }
						val contentColor = if (action.enabled) CouiTheme.colorScheme.onSurface
						else CouiTheme.colorScheme.onSurfaceVariant
						val iconVec: ImageVector? = action.iconVector
							?: action.iconResource?.let { ImageVector.vectorResource(it) }
						Row(
								modifier = Modifier
									.clip(CouiCapsuleShape)
									.couiButtonFeedback(
											CouiTheme.isDark, interactionSource, action.enabled
									)
									.clickable(
											interactionSource = interactionSource,
											indication = null,
											enabled = action.enabled,
											onClick = action.onClick,
									)
									.padding(horizontal = 12.dp, vertical = 8.dp),
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(6.dp),
						) {
							iconVec?.let {
								Icon(
										imageVector = it,
										contentDescription = action.title,
										tint = contentColor,
										modifier = Modifier.size(18.dp),
								)
							}
							action.title?.let { title ->
								Text(
										text = title,
										style = MaterialTheme.typography.labelLarge,
										color = contentColor,
										maxLines = 1,
										overflow = TextOverflow.Ellipsis,
								)
							}
						}
					}
				}
			}
		} else {
			MaterialFloatingToolbar(actions, modifier)
		}

		else -> MaterialFloatingToolbar(actions, modifier)
	}
}

/**
 * 为悬浮在滚动内容上方的 [DesignFloatingToolbar] 提供独立、无递归的 COUI 玻璃采样源。
 */
@Composable
fun DesignFloatingToolbarHost(
	actions: List<MenuItem>,
	modifier: Modifier = Modifier,
	content: @Composable () -> Unit,
) {
	if (LocalUiStyle.current == UiStyle.COUI && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
		val bg = CouiTheme.colorScheme.background
		val toolbarBackdrop = rememberCouiBackdrop {
			drawRect(bg)
			drawContent()
		}
		Box(modifier = Modifier.fillMaxSize()) {
			Box(modifier = Modifier
				.fillMaxSize()
				.couiBackdrop(toolbarBackdrop)) {
				content()
			}
			DesignFloatingToolbar(
					actions = actions,
					modifier = modifier.align(Alignment.BottomCenter),
					backdrop = toolbarBackdrop,
			)
		}
	} else {
		Box(modifier = Modifier.fillMaxSize()) {
			content()
			DesignFloatingToolbar(
					actions = actions,
					modifier = modifier.align(Alignment.BottomCenter),
			)
		}
	}
}

@Composable
private fun MaterialFloatingToolbar(
	actions: List<MenuItem>,
	modifier: Modifier = Modifier,
) {
	HorizontalFloatingToolbar(
			expanded = false,
			modifier = modifier,
	) {
		Row(
				modifier = Modifier.horizontalScroll(rememberScrollState()),
				verticalAlignment = Alignment.CenterVertically,
		) {
			actions.forEach { action ->
				val iconVec: ImageVector? =
					action.iconVector ?: action.iconResource?.let { ImageVector.vectorResource(it) }
				TextButton(
						onClick = action.onClick,
						enabled = action.enabled,
						shapes = ButtonDefaults.shapes(),
						contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
				) {
					iconVec?.let {
						Icon(
								imageVector = it,
								contentDescription = action.title,
								modifier = Modifier.size(18.dp),
						)
						Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
					}
					action.title?.let { title ->
						Text(
								text = title,
								maxLines = 1,
								overflow = TextOverflow.Ellipsis,
						)
					}
				}
			}
		}
	}
}

// ==================== SegmentedControl / SegmentedActionRow ====================

/**
 * 三风格统一单选分段控件：
 * - Material 3：原生 [SingleChoiceSegmentedButtonRow] + [SegmentedButton]。
 * - Miuix：原生 [MiuixTabRowWithContour]（按最长标签动态计算宽度，防止中文截断）。
 * - COUI (API 31+)：原生 [CouiSegmentedControl]。
 */
@Composable
fun DesignSegmentedControl(
	labels: List<String>,
	selectedIndex: Int,
	onSelected: (Int) -> Unit,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	small: Boolean = true,
	fillMaxWidth: Boolean = false,
) {
	if (labels.isEmpty()) return
	val safeIndex = selectedIndex.coerceIn(labels.indices)
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val tabW = estimateSegmentTabWidth(labels, horizontalPadding = 22.dp)
			val height = if (small) 36.dp else 40.dp
			val itemSpacing = 5.dp
			val contourPadding = 5.dp
			if (fillMaxWidth) {
				MiuixTabRowWithContour(
						tabs = labels,
						selectedTabIndex = safeIndex,
						onTabSelected = { if (enabled) onSelected(it) },
						minWidth = tabW,
						maxWidth = tabW.coerceAtLeast(100.dp),
						height = height,
						itemSpacing = itemSpacing,
						modifier = modifier.fillMaxWidth(),
				)
			} else {
				val totalW =
					(tabW * labels.size + itemSpacing * (labels.size - 1) + contourPadding * 2).coerceIn(
								112.dp,
								280.dp
						)
				Box(modifier = modifier.width(totalW)) {
					MiuixTabRowWithContour(
							tabs = labels,
							selectedTabIndex = safeIndex,
							onTabSelected = { if (enabled) onSelected(it) },
							minWidth = tabW.coerceAtMost((totalW - contourPadding * 2) / labels.size),
							maxWidth = tabW.coerceAtLeast(60.dp),
							height = height,
							itemSpacing = itemSpacing,
					)
				}
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			// CouiSegmentedControl 内部硬编码了 0x1F0080FF（浅色）/0x331A8CFF（深色）的焦点蒙层，
			// 在横屏/平板启动时首个可聚焦项会被系统自动赋予焦点而出现浅蓝色背景。
//			val inputMode = LocalInputModeManager.current.inputMode
//			val focusManager = LocalFocusManager.current
//			var hasStrayFocus by remember { mutableStateOf(false) }
//			LaunchedEffect(hasStrayFocus, inputMode) {
//				if (hasStrayFocus && inputMode == InputMode.Touch) {
//					focusManager.clearFocus()
//				}
//			}
//			val baseModifier = if (fillMaxWidth) modifier.fillMaxWidth() else modifier
//			val controlModifier = if (inputMode == InputMode.Touch) {
//				baseModifier
//					.focusProperties { onEnter = { cancelFocusChange() } }
//					.onFocusChanged { hasStrayFocus = it.hasFocus }
//			} else {
//				baseModifier
//			}
			CouiSegmentedControl(
					labels = labels,
					selectedIndex = safeIndex,
					onSelected = onSelected,
					enabled = enabled,
					small = small,
					modifier = modifier,
			)
		} else {
			MaterialSegmentedControlFallback(
					labels,
					safeIndex,
					onSelected,
					modifier,
					enabled,
					fillMaxWidth
			)
		}

		else -> MaterialSegmentedControlFallback(
				labels,
				safeIndex,
				onSelected,
				modifier,
				enabled,
				fillMaxWidth
		)
	}
}

@Composable
private fun MaterialSegmentedControlFallback(
	labels: List<String>,
	selectedIndex: Int,
	onSelected: (Int) -> Unit,
	modifier: Modifier,
	enabled: Boolean,
	fillMaxWidth: Boolean,
) {
	SingleChoiceSegmentedButtonRow(
			modifier = if (fillMaxWidth) modifier.fillMaxWidth() else modifier,
	) {
		labels.forEachIndexed { index, label ->
			SegmentedButton(
					modifier = if (fillMaxWidth) Modifier else Modifier.width(IntrinsicSize.Max),
					selected = index == selectedIndex,
					enabled = enabled,
					onClick = { onSelected(index) },
					icon = {},
					shape = SegmentedButtonDefaults.itemShape(index = index, count = labels.size),
			) {
				Text(
						text = label,
						maxLines = 1,
						softWrap = false,
						overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

data class DesignSegmentAction(
	val onClick: () -> Unit,
	val enabled: Boolean = true,
	val onLongClick: (() -> Unit)? = null,
	val content: @Composable () -> Unit,
)

/**
 * 三风格统一无状态分段操作按钮组（用于所有项均为 `selected = false` 的图标/动作按钮）。
 */
@Composable
fun DesignSegmentedActionRow(
	items: List<DesignSegmentAction>,
	modifier: Modifier = Modifier,
	fillMaxWidth: Boolean = false,
	contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
) {
	if (items.isEmpty()) return
	val haptic = LocalHapticFeedback.current
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			Row(
					modifier = modifier
						.then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
						.clip(RoundedCornerShape(10.dp))
						.background(MiuixTheme.colorScheme.surfaceContainerHigh)
						.height(IntrinsicSize.Min),
					verticalAlignment = Alignment.CenterVertically,
			) {
				items.forEachIndexed { index, action ->
					if (index > 0) {
						MiuixVerticalDivider(
								modifier = Modifier
									.fillMaxHeight()
									.padding(vertical = 7.dp),
								thickness = 0.5.dp,
						)
					}
					val clickMod = if (action.onLongClick != null) {
						Modifier.combinedClickable(
								enabled = action.enabled,
								onClick = action.onClick,
								onLongClick = {
									haptic.performHapticFeedback(HapticFeedbackType.LongPress)
									action.onLongClick.invoke()
								},
						)
					} else {
						Modifier.clickable(enabled = action.enabled, onClick = action.onClick)
					}
					Box(
							modifier = (if (fillMaxWidth) Modifier.weight(1f) else Modifier)
								.then(clickMod)
								.padding(contentPadding),
							contentAlignment = Alignment.Center,
					) {
						CompositionLocalProvider(
								LocalContentColor provides if (action.enabled) {
									MiuixTheme.colorScheme.onSurface
								} else {
									MiuixTheme.colorScheme.disabledOnSurface
								}
						) {
							action.content()
						}
					}
				}
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val dark = CouiTheme.isDark
			val pillBg = if (dark) Color(0x1FFFFFFF) else Color(0x0D000000)
			Row(
					modifier = modifier
						.then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
						.clip(CouiCapsuleShape)
						.background(pillBg)
						.height(IntrinsicSize.Min),
					verticalAlignment = Alignment.CenterVertically,
			) {
				items.forEachIndexed { index, action ->
					if (index > 0) {
						Box(
								modifier = Modifier
									.fillMaxHeight()
									.padding(vertical = 8.dp)
									.width(0.5.dp)
									.background(CouiTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
						)
					}
					val interactionSource = remember { MutableInteractionSource() }
					val clickMod = if (action.onLongClick != null) {
						Modifier.combinedClickable(
								interactionSource = interactionSource,
								indication = null,
								enabled = action.enabled,
								onClick = action.onClick,
								onLongClick = {
									haptic.performHapticFeedback(HapticFeedbackType.LongPress)
									action.onLongClick.invoke()
								},
						)
					} else {
						Modifier.clickable(
								interactionSource = interactionSource,
								indication = null,
								enabled = action.enabled,
								onClick = action.onClick,
						)
					}
					Box(
							modifier = (if (fillMaxWidth) Modifier.weight(1f) else Modifier)
								.couiButtonFeedback(dark, interactionSource, action.enabled)
								.then(clickMod)
								.padding(contentPadding),
							contentAlignment = Alignment.Center,
					) {
						CompositionLocalProvider(
								LocalContentColor provides if (action.enabled) {
									CouiTheme.colorScheme.onSurface
								} else {
									CouiTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
								}
						) {
							action.content()
						}
					}
				}
			}
		} else {
			MaterialSegmentedActionFallback(items, modifier, fillMaxWidth, contentPadding)
		}

		else -> MaterialSegmentedActionFallback(items, modifier, fillMaxWidth, contentPadding)
	}
}

@Composable
private fun MaterialSegmentedActionFallback(
	items: List<DesignSegmentAction>,
	modifier: Modifier,
	fillMaxWidth: Boolean,
	contentPadding: PaddingValues,
) {
	val hasLongClick = items.any { it.onLongClick != null }
	if (!hasLongClick) {
		SingleChoiceSegmentedButtonRow(
				modifier = if (fillMaxWidth) modifier.fillMaxWidth() else modifier,
		) {
			items.forEachIndexed { index, action ->
				SegmentedButton(
						selected = false,
						enabled = action.enabled,
						onClick = action.onClick,
						contentPadding = contentPadding,
						icon = {},
						shape = SegmentedButtonDefaults.itemShape(
								index = index,
								count = items.size
						),
				) {
					action.content()
				}
			}
		}
		return
	}
	val haptic = LocalHapticFeedback.current
	Row(
			modifier = (if (fillMaxWidth) modifier.fillMaxWidth() else modifier).height(
						IntrinsicSize.Min
				),
			horizontalArrangement = Arrangement.spacedBy((-1).dp),
			verticalAlignment = Alignment.CenterVertically,
	) {
		items.forEachIndexed { index, action ->
			val itemShape = SegmentedButtonDefaults.itemShape(index = index, count = items.size)
			Surface(
					modifier = (if (fillMaxWidth) Modifier.weight(1f) else Modifier).fillMaxHeight(),
					shape = itemShape,
					color = MaterialTheme.colorScheme.surface,
					contentColor = if (action.enabled) {
						MaterialTheme.colorScheme.onSurface
					} else {
						MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
					},
					border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
			) {
				Box(
						modifier = Modifier
							.combinedClickable(
									enabled = action.enabled,
									onClick = action.onClick,
									onLongClick = action.onLongClick?.let { cb ->
										{
											haptic.performHapticFeedback(HapticFeedbackType.LongPress)
											cb()
										}
									},
							)
							.padding(contentPadding),
						contentAlignment = Alignment.Center,
				) {
					action.content()
				}
			}
		}
	}
}

/**
 * 按 CJK 全角（14dp）与 ASCII 半角（8dp）估算单个分段标签宽度，避免混合文本（如「第18周」）过宽或截断。
 */
internal fun estimateSegmentTabWidth(labels: List<String>, horizontalPadding: Dp = 22.dp): Dp {
	val maxTextDp = labels.maxOfOrNull { label ->
		label.sumOf { ch -> if (ch.code > 0xFF) 15 else 9 }
	} ?: 30
	return (maxTextDp.dp + horizontalPadding).coerceIn(50.dp, 150.dp)
}

// ==================== ChipGroup ====================

/**
 * 主题化 Chip 容器，用于接收任意 Chip 子项（[DesignFilterChip]、[com.miyuyan.sysuer.view.SingleSelectChipDropdown]、
 * [com.miyuyan.sysuer.view.InputDialogChip]、[DesignAssistChip] 等）：
 * - COUI (API 31+)：使用 `io.github.suqi8.coui.kmp.basic.ChipGroup`（自带弹性排版动画与折叠能力）。
 * - Material 3（及 COUI API < 31 回退）：使用 [FlowRow]（默认纵向 `0.dp`）。
 * - Miuix：因 `miuix 0.9.5-rc06` 无内置 ChipGroup，使用 `8.dp` 间距的 [FlowRow] 适配。
 */
@Composable
fun DesignChipGroup(
	modifier: Modifier = Modifier,
	horizontalSpacing: Dp = 8.dp,
	verticalSpacing: Dp = if (LocalUiStyle.current == UiStyle.MATERIAL3) 0.dp else 8.dp,
	singleLine: Boolean = false,
	collapsable: Boolean = false,
	content: @Composable () -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			SuqiChipGroup(
					modifier = modifier,
					singleLine = singleLine,
					collapsable = collapsable,
					horizontalSpacing = horizontalSpacing,
					verticalSpacing = verticalSpacing,
					content = content,
			)
		} else {
			FlowChipGroupLayout(
					modifier = modifier,
					horizontalSpacing = horizontalSpacing,
					verticalSpacing = verticalSpacing,
					singleLine = singleLine,
					content = content,
			)
		}

		else -> FlowChipGroupLayout(
				modifier = modifier,
				horizontalSpacing = horizontalSpacing,
				verticalSpacing = verticalSpacing,
				singleLine = singleLine,
				content = content,
		)
	}
}

@Composable
private fun FlowChipGroupLayout(
	modifier: Modifier,
	horizontalSpacing: Dp,
	verticalSpacing: Dp,
	singleLine: Boolean,
	content: @Composable () -> Unit,
) {
	if (singleLine) {
		Row(
				modifier = modifier.horizontalScroll(rememberScrollState()),
				horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
				verticalAlignment = Alignment.CenterVertically,
		) {
			content()
		}
	} else {
		FlowRow(
				modifier = modifier,
				horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
				verticalArrangement = Arrangement.spacedBy(verticalSpacing),
		) {
			content()
		}
	}
}

// ==================== Breadcrumb ====================

/**
 * 三风格统一的面包屑导航栏（优先使用各主题库原生组件）：
 * - Miuix (HyperOS 3 / HyperOS 4 玻璃)：使用原生 [top.yukonga.miuix.kmp.basic.BreadcrumbBar]（玻璃态调整背景透明度以适配毛玻璃顶栏）。
 * - COUI (API 31+)：使用原生 [io.github.suqi8.coui.kmp.basic.BreadcrumbBar]。
 * - Material 3（及 COUI API < 31 回退）：Material 3 无内置面包屑组件，使用 [CircleShape] 胶囊与 `primaryContainer` / `onPrimaryContainer` 渲染。
 */
@Composable
fun DesignBreadcrumb(
	items: List<String>,
	onItemClick: (Int) -> Unit,
	modifier: Modifier = Modifier,
	selectedIndex: Int = items.lastIndex,
	contentPadding: PaddingValues = PaddingValues(0.dp),
) {
	if (items.isEmpty()) return
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> {
			val miuixItems = remember(items) {
				items.map { MiuixBreadcrumbItem(path = it, text = it) }
			}
			val isGlass = LocalMiuixGlassEnabled.current
			val colors = if (isGlass) {
				MiuixBreadcrumbBarDefaults.breadcrumbBarColors(
						backgroundColor = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.08f),
						highlightBackgroundColor = if (MiuixTheme.isDynamicColor) {
							MiuixTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
						} else {
							MiuixTheme.colorScheme.primary.copy(alpha = 0.18f)
						},
				)
			} else {
				MiuixBreadcrumbBarDefaults.breadcrumbBarColors()
			}
			MiuixBreadcrumbBar(
					items = miuixItems,
					onItemClick = { index -> if (index != selectedIndex) onItemClick(index) },
					modifier = modifier.fillMaxWidth(),
					highlightIndex = selectedIndex,
					colors = colors,
					insideMargin = contentPadding,
			)
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val couiItems = remember(items) {
				items.map { SuqiBreadcrumbItem(path = it, text = it) }
			}
			SuqiBreadcrumbBar(
					items = couiItems,
					onItemClick = { index -> if (index != selectedIndex) onItemClick(index) },
					modifier = modifier.fillMaxWidth(),
					highlightIndex = selectedIndex,
					insideMargin = contentPadding,
			)
		} else {
			MaterialBreadcrumb(items, onItemClick, modifier, selectedIndex, contentPadding)
		}

		else -> MaterialBreadcrumb(items, onItemClick, modifier, selectedIndex, contentPadding)
	}
}

@Composable
private fun MaterialBreadcrumb(
	items: List<String>,
	onItemClick: (Int) -> Unit,
	modifier: Modifier,
	selectedIndex: Int,
	contentPadding: PaddingValues,
) {
	val scrollState = rememberScrollState()
	LaunchedEffect(items.size, selectedIndex) {
		if (selectedIndex == items.lastIndex && scrollState.maxValue > 0) {
			scrollState.animateScrollTo(scrollState.maxValue)
		}
	}
	Row(
			verticalAlignment = Alignment.CenterVertically,
			modifier = modifier
				.fillMaxWidth()
				.horizontalScroll(scrollState)
				.padding(contentPadding),
	) {
		items.forEachIndexed { index, label ->
			if (index > 0) {
				Icon(
						imageVector = Icons.Rounded.ChevronRight,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
						modifier = Modifier
							.padding(horizontal = 2.dp)
							.size(16.dp),
				)
			}
			val selected = index == selectedIndex
			Box(
					modifier = Modifier
						.clip(CircleShape)
						.background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
						.clickable(
								enabled = !selected,
								role = Role.Button,
								onClick = { onItemClick(index) },
						)
						.padding(horizontal = 10.dp, vertical = 6.dp),
					contentAlignment = Alignment.Center,
			) {
				Text(
						text = label,
						style = if (selected) MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
						else MaterialTheme.typography.labelLarge,
						color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
						else MaterialTheme.colorScheme.onSurfaceVariant,
						maxLines = 1,
						softWrap = false,
						overflow = TextOverflow.Ellipsis,
				)
			}
		}
	}
}

// ==================== IndexBar ====================

/**
 * 三风格统一的快速滑动索引条：
 * - COUI (API 31+)：使用原生 [io.github.suqi8.coui.kmp.basic.AlphabetIndexBar]（含速度缩放震动、气泡预览与星标收藏键）。
 * - Miuix (HyperOS 3 / HyperOS 4 玻璃)：适配 Miuix 色板与半透明玻璃气泡，支持点击/拖动与触觉反馈。
 * - Material 3（及 COUI API < 31 回退）：使用 Material 3 色板与胶囊预览气泡，支持点击/拖动与触觉反馈。
 */
@Composable
fun DesignIndexBar(
	keys: List<String>,
	onKeySelected: (String) -> Unit,
	modifier: Modifier = Modifier,
	selectedKey: String? = null,
	availableKeys: Set<String>? = null,
	showCollectKey: Boolean = false,
	collectKey: String = "*",
	onInteractionChange: ((Boolean) -> Unit)? = null,
) {
	if (keys.isEmpty() && !showCollectKey) return
	val interactionModifier = if (onInteractionChange != null) {
		val currentCallback by rememberUpdatedState(onInteractionChange)
		Modifier.pointerInput(Unit) {
			awaitEachGesture {
				awaitFirstDown(requireUnconsumed = false)
				currentCallback(true)
				while (true) {
					val event =
						awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
					if (event.changes.none { it.pressed }) break
				}
				currentCallback(false)
			}
		}
	} else {
		Modifier
	}
	val mergedModifier = modifier.then(interactionModifier)
	when (LocalUiStyle.current) {
		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			val couiAvailable = if (availableKeys != null && showCollectKey) {
				availableKeys + SuqiAlphabetIndexBarDefaults.CollectKey
			} else {
				availableKeys
			}
			val couiSelected = if (selectedKey == collectKey) {
				SuqiAlphabetIndexBarDefaults.CollectKey
			} else {
				selectedKey
			}
			SuqiAlphabetIndexBar(
					onKeySelected = { key ->
						onKeySelected(if (key == SuqiAlphabetIndexBarDefaults.CollectKey) collectKey else key)
					},
					modifier = mergedModifier,
					selectedKey = couiSelected,
					keys = keys,
					availableKeys = couiAvailable,
					showCollectKey = showCollectKey,
			)
		} else {
			ThemeIndexBar(
					keys = keys,
					onKeySelected = onKeySelected,
					modifier = mergedModifier,
					selectedKey = selectedKey,
					availableKeys = availableKeys,
					showCollectKey = showCollectKey,
					collectKey = collectKey,
					isMiuix = false,
					isMiuixGlass = false,
			)
		}

		UiStyle.MIUIX -> ThemeIndexBar(
				keys = keys,
				onKeySelected = onKeySelected,
				modifier = mergedModifier,
				selectedKey = selectedKey,
				availableKeys = availableKeys,
				showCollectKey = showCollectKey,
				collectKey = collectKey,
				isMiuix = true,
				isMiuixGlass = LocalMiuixGlassEnabled.current,
		)

		else -> ThemeIndexBar(
				keys = keys,
				onKeySelected = onKeySelected,
				modifier = mergedModifier,
				selectedKey = selectedKey,
				availableKeys = availableKeys,
				showCollectKey = showCollectKey,
				collectKey = collectKey,
				isMiuix = false,
				isMiuixGlass = false,
		)
	}
}

@Composable
private fun ThemeIndexBar(
	keys: List<String>,
	onKeySelected: (String) -> Unit,
	modifier: Modifier,
	selectedKey: String?,
	availableKeys: Set<String>?,
	showCollectKey: Boolean,
	collectKey: String,
	isMiuix: Boolean,
	isMiuixGlass: Boolean,
) {
	val allKeys = remember(keys, showCollectKey, collectKey) {
		if (showCollectKey) listOf(collectKey) + keys else keys
	}
	if (allKeys.isEmpty()) return
	val haptic = LocalHapticFeedback.current
	val currentOnKeySelected by rememberUpdatedState(onKeySelected)
	var barHeightPx by remember { mutableIntStateOf(0) }
	var activeIndex by remember { mutableIntStateOf(-1) }
	var touchY by remember { mutableFloatStateOf(0f) }
	var isDragging by remember { mutableStateOf(false) }
	var showBubble by remember { mutableStateOf(false) }

	LaunchedEffect(isDragging, activeIndex) {
		if (isDragging && activeIndex >= 0) {
			showBubble = true
		} else if (!isDragging && showBubble) {
			delay(550.milliseconds)
			showBubble = false
		}
	}

	val activeColor =
		if (isMiuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
	val inactiveColor = if (isMiuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
	else MaterialTheme.colorScheme.onSurfaceVariant
	val dotColor = inactiveColor.copy(alpha = 0.35f)
	val bubbleColor = when {
		isMiuixGlass -> MiuixTheme.colorScheme.tertiaryContainer.copy(alpha = 0.86f)
		isMiuix -> MiuixTheme.colorScheme.surfaceContainerHigh
		else -> MaterialTheme.colorScheme.primaryContainer
	}
	val bubbleTextColor = when {
		isMiuixGlass -> MiuixTheme.colorScheme.onTertiaryContainer
		isMiuix -> MiuixTheme.colorScheme.onSurface
		else -> MaterialTheme.colorScheme.onPrimaryContainer
	}
	val keyTextStyle =
		if (isMiuix) MiuixTheme.textStyles.footnote1 else MaterialTheme.typography.labelSmall

	Box(modifier = modifier, contentAlignment = Alignment.CenterEnd) {
		Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
				modifier = Modifier
					.width(26.dp)
					.padding(vertical = 8.dp)
					.onSizeChanged { barHeightPx = it.height }
					.pointerInput(allKeys, availableKeys) {
						awaitEachGesture {
							val down = awaitFirstDown(requireUnconsumed = false)
							isDragging = true
							fun pick(y: Float) {
								if (barHeightPx <= 0 || allKeys.isEmpty()) return
								val fraction = (y / barHeightPx.toFloat()).coerceIn(0f, 0.9999f)
								val idx =
									(fraction * allKeys.size).toInt().coerceIn(allKeys.indices)
								val candidate = allKeys[idx]
								val enabled = availableKeys == null || candidate in availableKeys
								if (enabled && idx != activeIndex) {
									activeIndex = idx
									touchY = y.coerceIn(0f, barHeightPx.toFloat())
									haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
									currentOnKeySelected(candidate)
								} else if (enabled) {
									touchY = y.coerceIn(0f, barHeightPx.toFloat())
								}
							}
							pick(down.position.y)
							down.consume()
							while (true) {
								val event = awaitPointerEvent()
								val change = event.changes.firstOrNull { it.id == down.id } ?: break
								if (!change.pressed) break
								pick(change.position.y)
								change.consume()
							}
							isDragging = false
						}
					},
		) {
			allKeys.forEach { key ->
				val enabled = availableKeys == null || key in availableKeys
				val isSelected = if (isDragging && activeIndex in allKeys.indices) {
					allKeys[activeIndex] == key
				} else {
					selectedKey == key
				}
				Box(
						modifier = Modifier
							.fillMaxWidth()
							.height(16.dp),
						contentAlignment = Alignment.Center,
				) {
					if (key == collectKey) {
						Icon(
								imageVector = Icons.Rounded.Star,
								contentDescription = null,
								tint = when {
									isSelected -> activeColor
									enabled -> inactiveColor
									else -> dotColor
								},
								modifier = Modifier.size(11.dp),
						)
					} else if (enabled) {
						Text(
								text = key,
								style = keyTextStyle.copy(
										fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
								),
								color = if (isSelected) activeColor else inactiveColor,
								maxLines = 1,
								softWrap = false,
						)
					} else {
						Box(
								modifier = Modifier
									.size(3.dp)
									.clip(CircleShape)
									.background(dotColor),
						)
					}
				}
			}
		}

		// 浮动预览气泡：随手指纵向位置跟随移动
		val bubbleKey = activeIndex.takeIf { it in allKeys.indices }?.let { allKeys[it] }
		AnimatedVisibility(
				visible = showBubble && bubbleKey != null,
				enter = fadeIn() + scaleIn(initialScale = 0.8f),
				exit = fadeOut() + scaleOut(targetScale = 0.8f),
				modifier = Modifier
					.align(Alignment.TopEnd)
					.offset {
						val yPx = (touchY - 24.dp.toPx()).roundToInt()
							.coerceIn(0, (barHeightPx - 48.dp.roundToPx()).coerceAtLeast(0))
						IntOffset(x = (-34.dp).roundToPx(), y = yPx)
					},
		) {
			Box(
					modifier = Modifier
						.size(48.dp)
						.clip(if (isMiuix) RoundedCornerShape(14.dp) else CircleShape)
						.background(bubbleColor),
					contentAlignment = Alignment.Center,
			) {
				if (bubbleKey == collectKey) {
					Icon(
							imageVector = Icons.Rounded.Star,
							contentDescription = null,
							tint = bubbleTextColor,
							modifier = Modifier.size(22.dp),
					)
				} else if (bubbleKey != null) {
					Text(
							text = bubbleKey,
							style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
							color = bubbleTextColor,
							maxLines = 1,
					)
				}
			}
		}
	}
}

// ==================== FloatingActionButton ====================

/**
 * 主题自适应的悬浮操作按钮：
 * - Miuix (HyperOS 3 / 4)：原生 [MiuixFloatingActionButton]（圆形主色与阴影）。
 * - COUI (API 31+)：原生 [SuqiFloatingActionButton]（COUI 17 材质光影与触觉反馈）。
 * - Material 3：标准 [FloatingActionButton]。
 */
@Composable
fun DesignFloatingActionButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	content: @Composable () -> Unit,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixFloatingActionButton(
			onClick = onClick,
			modifier = modifier,
		) {
			CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onPrimary) {
				content()
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			SuqiFloatingActionButton(
				onClick = onClick,
				modifier = modifier,
			) {
				CompositionLocalProvider(LocalContentColor provides COUITheme.colorScheme.onPrimary) {
					content()
				}
			}
		} else {
			FloatingActionButton(
				onClick = onClick,
				modifier = modifier,
				content = content,
			)
		}

		else -> FloatingActionButton(
			onClick = onClick,
			modifier = modifier,
			content = content,
		)
	}
}

/**
 * 主题自适应的扩展悬浮操作按钮（图标 + 可折叠文本标签）：
 * - Miuix (HyperOS 3 / 4)：原生 [MiuixFloatingActionButton] 搭配胶囊形状与展开动画。
 * - COUI (API 31+)：原生 [SuqiFloatingActionButton] 搭配胶囊形状与 COUI 17 材质/震动反馈。
 * - Material 3：标准 [ExtendedFloatingActionButton]。
 */
@Composable
fun DesignExtendedFloatingActionButton(
	onClick: () -> Unit,
	icon: @Composable () -> Unit,
	text: @Composable () -> Unit,
	modifier: Modifier = Modifier,
	expanded: Boolean = true,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixFloatingActionButton(
			onClick = onClick,
			modifier = modifier,
			shape = CircleShape,
			minWidth = 56.dp,
			minHeight = 56.dp,
		) {
			CompositionLocalProvider(
				LocalContentColor provides MiuixTheme.colorScheme.onPrimary,
				LocalTextStyle provides MiuixTheme.textStyles.button,
			) {
				Row(
					modifier = Modifier.padding(horizontal = if (expanded) 18.dp else 0.dp),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.Center,
				) {
					icon()
					AnimatedVisibility(visible = expanded) {
						Row(verticalAlignment = Alignment.CenterVertically) {
							Spacer(modifier = Modifier.width(8.dp))
							text()
						}
					}
				}
			}
		}

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			SuqiFloatingActionButton(
				onClick = onClick,
				modifier = modifier,
				shape = CircleShape,
				minWidth = 56.dp,
				minHeight = 56.dp,
			) {
				CompositionLocalProvider(
					LocalContentColor provides COUITheme.colorScheme.onPrimary,
					LocalTextStyle provides MaterialTheme.typography.labelLarge,
				) {
					Row(
						modifier = Modifier.padding(horizontal = if (expanded) 18.dp else 0.dp),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.Center,
					) {
						icon()
						AnimatedVisibility(visible = expanded) {
							Row(verticalAlignment = Alignment.CenterVertically) {
								Spacer(modifier = Modifier.width(8.dp))
								text()
							}
						}
					}
				}
			}
		} else {
			ExtendedFloatingActionButton(
				onClick = onClick,
				icon = icon,
				text = text,
				modifier = modifier,
				expanded = expanded,
			)
		}

		else -> ExtendedFloatingActionButton(
			onClick = onClick,
			icon = icon,
			text = text,
			modifier = modifier,
			expanded = expanded,
		)
	}
}
