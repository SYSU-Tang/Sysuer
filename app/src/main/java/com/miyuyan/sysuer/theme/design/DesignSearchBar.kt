package com.miyuyan.sysuer.theme.design

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.search.CouiSearchBarDefaults
import com.itos.coui.search.rememberCouiSearchBarState
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.theme.CouiTheme
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.LocalMiuixGlassEnabled
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.glass.GlassSearchOverlay
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout
import kotlin.time.Duration.Companion.milliseconds
import com.itos.coui.search.SearchBar as CouiNativeSearchBar
import top.yukonga.miuix.kmp.basic.InputField as MiuixInputField
import top.yukonga.miuix.kmp.basic.SearchBar as MiuixSearchBar
import top.yukonga.miuix.kmp.glass.GlassTextField as MiuixGlassTextField

/**
 * 三风格统一搜索框：
 * - Material 3：原生 [AppBarWithSearch] + [SearchBarDefaults.InputField]（带 [expandedContent] 时使用全屏展开搜索页）。
 * - Miuix：原生 [MiuixSearchBar] + [MiuixInputField]。
 * - COUI (API 31+)：对齐 [CouiSearchBarDefaults] 的胶囊搜索框（不强依赖 `LocalCouiBackdrop`，避免跨壳层崩溃）。
 */
@Composable
fun DesignSearchBar(
	query: String,
	onQueryChange: (String) -> Unit,
	placeholder: String,
	modifier: Modifier = Modifier,
	onSearch: (String) -> Unit = {},
	trailingActions: (@Composable RowScope.() -> Unit)? = null,
	expandedContent: (@Composable ColumnScope.(onCollapse: () -> Unit) -> Unit)? = null,
) {
	when (LocalUiStyle.current) {
		UiStyle.MIUIX -> MiuixDesignSearchBar(
			query = query,
			onQueryChange = onQueryChange,
			placeholder = placeholder,
			modifier = modifier,
			onSearch = onSearch,
			trailingActions = trailingActions,
			expandedContent = expandedContent,
		)

		UiStyle.COUI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiDesignSearchBar(
				query = query,
				onQueryChange = onQueryChange,
				placeholder = placeholder,
				modifier = modifier,
				onSearch = onSearch,
				trailingActions = trailingActions,
				expandedContent = expandedContent,
			)
		} else {
			MaterialDesignSearchBar(query, onQueryChange, placeholder, modifier, onSearch, trailingActions, expandedContent)
		}

		else -> MaterialDesignSearchBar(query, onQueryChange, placeholder, modifier, onSearch, trailingActions, expandedContent)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialDesignSearchBar(
	query: String,
	onQueryChange: (String) -> Unit,
	placeholder: String,
	modifier: Modifier,
	onSearch: (String) -> Unit,
	trailingActions: (@Composable RowScope.() -> Unit)?,
	expandedContent: (@Composable ColumnScope.(onCollapse: () -> Unit) -> Unit)?,
) {
	val searchBarState = rememberContainedSearchBarState()
	val textFieldState = rememberTextFieldState(initialText = query)
	val scope = rememberCoroutineScope()
	val scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
	val appBarWithSearchColors = SearchBarDefaults.appBarWithSearchColors(
		searchBarColors = SearchBarDefaults.containedColors(state = searchBarState)
	)

	LaunchedEffect(query) {
		if (textFieldState.text.toString() != query) {
			textFieldState.setTextAndPlaceCursorAtEnd(query)
		}
	}
	LaunchedEffect(textFieldState) {
		snapshotFlow { textFieldState.text.toString() }
			.distinctUntilChanged()
			.collect { if (it != query) onQueryChange(it) }
	}

	val collapse: () -> Unit = {
		scope.launch { searchBarState.animateToCollapsed() }
	}

	AppBarWithSearch(
		modifier = modifier,
		scrollBehavior = scrollBehavior,
		windowInsets = SearchBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal),
		state = searchBarState,
		colors = SearchBarDefaults.appBarWithSearchColors(
			appBarContainerColor = Color.Transparent,
		),
		inputField = {
			SearchBarDefaults.InputField(
				textFieldState = if (expandedContent != null) rememberTextFieldState() else textFieldState,
				searchBarState = searchBarState,
				colors = appBarWithSearchColors.searchBarColors.inputFieldColors,
				onSearch = { keyword ->
					onSearch(keyword)
					if (expandedContent != null && keyword.isNotBlank()) collapse()
				},
				placeholder = {
					Text(
						modifier = Modifier.clearAndSetSemantics {},
						text = placeholder,
					)
				},
				leadingIcon = {
					Icon(
						Icons.Rounded.Search,
						contentDescription = stringResource(R.string.search),
					)
				},
				trailingIcon = if (trailingActions != null || (expandedContent == null && query.isNotEmpty())) {
					{
						Row(verticalAlignment = Alignment.CenterVertically) {
							if (expandedContent == null && query.isNotEmpty()) {
								IconButton(onClick = {
									textFieldState.setTextAndPlaceCursorAtEnd("")
									onQueryChange("")
								}) {
									Icon(
										Icons.Rounded.Close,
										contentDescription = stringResource(R.string.clear),
									)
								}
							}
							trailingActions?.invoke(this)
						}
					}
				} else null,
			)
		},
	)

	if (expandedContent != null) {
		ExpandedFullScreenContainedSearchBar(
			state = searchBarState,
			inputField = {
				SearchBarDefaults.InputField(
					textFieldState = textFieldState,
					searchBarState = searchBarState,
					colors = appBarWithSearchColors.searchBarColors.inputFieldColors,
					onSearch = { keyword ->
						onSearch(keyword)
						if (keyword.isNotBlank()) collapse()
					},
					placeholder = {
						Text(
							modifier = Modifier.clearAndSetSemantics {},
							text = placeholder,
						)
					},
					leadingIcon = {
						IconButton(onClick = collapse) {
							Icon(
								Icons.AutoMirrored.Rounded.ArrowBack,
								contentDescription = stringResource(R.string.back),
							)
						}
					},
					trailingIcon = if (query.isNotEmpty()) {
						{
							IconButton(onClick = {
								textFieldState.setTextAndPlaceCursorAtEnd("")
								onQueryChange("")
							}) {
								Icon(
									Icons.Rounded.Close,
									contentDescription = stringResource(R.string.clear),
								)
							}
						}
					} else null,
				)
			},
		) {
			expandedContent(collapse)
		}
	}
}

@Composable
private fun MiuixDesignSearchBar(
	query: String,
	onQueryChange: (String) -> Unit,
	placeholder: String,
	modifier: Modifier,
	onSearch: (String) -> Unit,
	trailingActions: (@Composable RowScope.() -> Unit)?,
	expandedContent: (@Composable ColumnScope.(onCollapse: () -> Unit) -> Unit)?,
) {
	val miuixBackdrop = LocalMiuixBackdrop.current
	if (LocalMiuixGlassEnabled.current && miuixBackdrop != null) {
		MiuixGlassDesignSearchBar(
			query = query,
			onQueryChange = onQueryChange,
			placeholder = placeholder,
			modifier = modifier,
			onSearch = onSearch,
			trailingActions = trailingActions,
			expandedContent = expandedContent,
		)
		return
	}
	var expanded by remember { mutableStateOf(false) }
	val focusManager = LocalFocusManager.current
	val collapse: () -> Unit = {
		expanded = false
		focusManager.clearFocus()
	}

	MiuixSearchBar(
		modifier = modifier.fillMaxWidth(),
		expanded = expanded && expandedContent != null,
		onExpandedChange = { expanded = it },
		inputField = {
			MiuixInputField(
				query = query,
				onQueryChange = onQueryChange,
				onSearch = { keyword ->
					onSearch(keyword)
					collapse()
				},
				expanded = expanded && expandedContent != null,
				onExpandedChange = { expanded = it },
				label = placeholder,
				leadingIcon = {
					Icon(
						Icons.Rounded.Search,
						contentDescription = stringResource(R.string.search),
						tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
						modifier = Modifier
							.padding(start = 14.dp, end = 6.dp)
							.size(20.dp),
					)
				},
				trailingIcon = if (trailingActions != null || query.isNotEmpty()) {
					{
						Row(
							verticalAlignment = Alignment.CenterVertically,
							modifier = Modifier.padding(end = 6.dp),
						) {
							if (query.isNotEmpty()) {
								Box(
									modifier = Modifier
										.size(28.dp)
										.clip(CircleShape)
										.clickable { onQueryChange("") },
									contentAlignment = Alignment.Center,
								) {
									Icon(
										Icons.Rounded.Close,
										contentDescription = stringResource(R.string.clear),
										tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
										modifier = Modifier.size(16.dp),
									)
								}
							}
							trailingActions?.invoke(this)
						}
					}
				} else null,
			)
		},
		outsideEndAction = if (expandedContent != null) {
			{
				Text(
					text = stringResource(R.string.cancel),
					color = MiuixTheme.colorScheme.primary,
					fontSize = 15.sp,
					fontWeight = FontWeight.Medium,
					modifier = Modifier
						.padding(end = 16.dp)
						.clickable(
								interactionSource = null,
								indication = null
						) { collapse() },
				)
			}
		} else null,
	) {
		expandedContent?.invoke(this, collapse)
	}
}

@Composable
private fun MiuixGlassDesignSearchBar(
	query: String,
	onQueryChange: (String) -> Unit,
	placeholder: String,
	modifier: Modifier,
	onSearch: (String) -> Unit,
	trailingActions: (@Composable RowScope.() -> Unit)?,
	expandedContent: (@Composable ColumnScope.(onCollapse: () -> Unit) -> Unit)?,
) {
	val backdrop = LocalMiuixBackdrop.current
	val barHeight = GlassSearchOverlayDefaults.BarHeight
	val pillShape = remember(barHeight) { GlassShape(barHeight / 2) }

	if (expandedContent == null) {
		// 无展开页（直接过滤列表）时保持内联玻璃胶囊输入框，避免遮挡下方实时结果
		val textFieldState = rememberTextFieldState(query)
		val currentQuery by rememberUpdatedState(query)
		val currentOnQueryChange by rememberUpdatedState(onQueryChange)
		LaunchedEffect(query) {
			if (textFieldState.text.toString() != query) {
				textFieldState.setTextAndPlaceCursorAtEnd(query)
			}
		}
		LaunchedEffect(textFieldState) {
			snapshotFlow { textFieldState.text.toString() }
				.distinctUntilChanged()
				.collect { newText ->
					if (newText != currentQuery) currentOnQueryChange(newText)
				}
		}
		MiuixGlassTextField(
			state = textFieldState,
			modifier = modifier
				.fillMaxWidth()
				.padding(horizontal = GlassSearchOverlayDefaults.HorizontalPadding),
			cornerRadius = barHeight / 2,
			insideMargin = DpSize(14.dp, 10.dp),
			label = placeholder,
			useLabelAsPlaceholder = true,
			lineLimits = TextFieldLineLimits.SingleLine,
			keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
			onKeyboardAction = { onSearch(textFieldState.text.toString()) },
			leadingIcon = {
				Icon(
					Icons.Rounded.Search,
					contentDescription = stringResource(R.string.search),
					tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
					modifier = Modifier
						.padding(start = 14.dp, end = 6.dp)
						.size(20.dp),
				)
			},
			trailingIcon = if (trailingActions != null || query.isNotEmpty()) {
				{
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier.padding(end = 6.dp),
					) {
						if (query.isNotEmpty()) {
							Box(
								modifier = Modifier
									.size(28.dp)
									.clip(CircleShape)
									.clickable {
										textFieldState.setTextAndPlaceCursorAtEnd("")
										onQueryChange("")
									},
								contentAlignment = Alignment.Center,
							) {
								Icon(
									Icons.Rounded.Close,
									contentDescription = stringResource(R.string.clear),
									tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
									modifier = Modifier.size(16.dp),
								)
							}
						}
						trailingActions?.invoke(this)
					}
				}
			} else null,
		)
		return
	}

	var expanded by remember { mutableStateOf(false) }
	val mounted = remember { mutableStateOf(false) }
	val collapse: () -> Unit = { expanded = false }
	LaunchedEffect(expanded) {
		if (expanded) {
			mounted.value = true
		} else if (mounted.value) {
			// 等待 GlassSearchOverlay 的 400ms 退场动画完成后再卸载宿主层
			delay(420.milliseconds)
			if (!expanded) mounted.value = false
		}
	}

	val pillModifier = if (backdrop != null) {
		Modifier.glass(
			backdrop = backdrop,
			shape = pillShape,
			material = GlassSearchOverlayDefaults.material(),
			stroke = GlassSearchOverlayDefaults.stroke(),
			shading = false,
		)
	} else {
		Modifier.background(MiuixTheme.colorScheme.surfaceContainerHigh, CircleShape)
	}
	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(
				horizontal = GlassSearchOverlayDefaults.HorizontalPadding,
				vertical = GlassSearchOverlayDefaults.VerticalPadding,
			)
			.height(barHeight)
			.then(pillModifier)
			.clip(CircleShape)
			.clickable {
				expanded = true
				mounted.value = true
			}
			.padding(horizontal = 16.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		Icon(
			Icons.Rounded.Search,
			contentDescription = stringResource(R.string.search),
			tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
			modifier = Modifier.size(20.dp),
		)
		Text(
			text = query.ifEmpty { placeholder },
			color = if (query.isEmpty()) MiuixTheme.colorScheme.onSurfaceVariantSummary else MiuixTheme.colorScheme.onSurface,
			fontSize = 15.sp,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)
		if (query.isNotEmpty()) {
			Box(
				modifier = Modifier
					.size(28.dp)
					.clip(CircleShape)
					.clickable { onQueryChange("") },
				contentAlignment = Alignment.Center,
			) {
				Icon(
					Icons.Rounded.Close,
					contentDescription = stringResource(R.string.clear),
					tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
					modifier = Modifier.size(16.dp),
				)
			}
		}
		trailingActions?.invoke(this)
	}

	if (mounted.value) {
		PopupLayout(
			visible = mounted,
			enableWindowDim = false,
			enableBackHandler = false,
			enterTransition = EnterTransition.None,
			exitTransition = ExitTransition.None,
		) {
			GlassSearchOverlay(
				expanded = expanded,
				onDismissRequest = collapse,
				label = placeholder,
				content = { overlayQuery ->
					LaunchedEffect(overlayQuery) {
						if (overlayQuery != query) onQueryChange(overlayQuery)
					}
					expandedContent(this, collapse)
				},
			)
		}
	}
}

@Composable
private fun CouiDesignSearchBar(
	query: String,
	onQueryChange: (String) -> Unit,
	placeholder: String,
	modifier: Modifier,
	onSearch: (String) -> Unit,
	trailingActions: (@Composable RowScope.() -> Unit)?,
	expandedContent: (@Composable ColumnScope.(onCollapse: () -> Unit) -> Unit)?,
) {
	val backdrop = LocalDesignCouiBackdrop.current
	var expanded by remember { mutableStateOf(false) }
	val focusManager = LocalFocusManager.current
	val collapse: () -> Unit = {
		expanded = false
		focusManager.clearFocus()
	}

	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && backdrop != null) {
		val searchState = rememberCouiSearchBarState(expanded = expanded)
		Column(modifier = modifier.fillMaxWidth()) {
			Box(modifier = Modifier.fillMaxWidth()) {
				CouiNativeSearchBar(
					state = searchState,
					query = query,
					onQueryChange = onQueryChange,
					onExpandedChange = { next ->
						expanded = next
						if (!next) focusManager.clearFocus()
					},
					placeholder = placeholder,
					cancelText = stringResource(R.string.cancel),
					clearDescription = stringResource(R.string.clear),
					backdrop = backdrop,
					onSearch = {
						onSearch(query)
						collapse()
					},
				)
				if (trailingActions != null) {
					androidx.compose.animation.AnimatedVisibility(
						visible = !expanded,
						enter = fadeIn(),
						exit = fadeOut(),
						modifier = Modifier
							.align(Alignment.CenterEnd)
							.padding(end = CouiSearchBarDefaults.horizontalMargin + 6.dp),
					) {
						Row(verticalAlignment = Alignment.CenterVertically) {
							trailingActions()
						}
					}
				}
			}
			AnimatedVisibility(visible = expanded && expandedContent != null) {
				Column(modifier = Modifier.fillMaxWidth()) {
					expandedContent?.invoke(this, collapse)
				}
			}
		}
		return
	}

	val dark = CouiTheme.isDark
	val colors = CouiSearchBarDefaults.colors(dark)
	val pillBg = if (dark) Color(0x1FFFFFFF) else Color(0x0D000000)

	Column(modifier = modifier.fillMaxWidth()) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = CouiSearchBarDefaults.horizontalMargin, vertical = 6.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(CouiSearchBarDefaults.cancelGap),
		) {
			Row(
				modifier = Modifier
					.weight(1f)
					.height(CouiSearchBarDefaults.surfaceHeight)
					.clip(CouiCapsuleShape)
					.background(pillBg)
					.padding(horizontal = 12.dp),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Icon(
					imageVector = Icons.Rounded.Search,
					contentDescription = stringResource(R.string.search),
					tint = colors.secondary,
					modifier = Modifier.size(CouiSearchBarDefaults.iconSize),
				)
				Box(
					modifier = Modifier.weight(1f),
					contentAlignment = Alignment.CenterStart,
				) {
					if (query.isEmpty()) {
						Text(
							text = placeholder,
							color = colors.secondary,
							style = MaterialTheme.typography.bodyMedium,
							maxLines = 1,
						)
					}
					BasicTextField(
						value = query,
						onValueChange = onQueryChange,
						singleLine = true,
						textStyle = CouiTextFieldDefaults.textStyle().copy(
							color = colors.foreground,
							fontSize = 15.sp,
						),
						cursorBrush = SolidColor(CouiTheme.colorScheme.accent),
						keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
						keyboardActions = KeyboardActions(onSearch = {
							onSearch(query)
							collapse()
						}),
						modifier = Modifier
							.fillMaxWidth()
							.onFocusChanged { if (it.isFocused) expanded = true },
					)
				}
				if (query.isNotEmpty()) {
					Box(
						modifier = Modifier
							.size(22.dp)
							.clip(CircleShape)
							.background(colors.clear.copy(alpha = 0.25f))
							.clickable { onQueryChange("") },
						contentAlignment = Alignment.Center,
					) {
						Icon(
							imageVector = Icons.Rounded.Close,
							contentDescription = stringResource(R.string.clear),
							tint = colors.foreground,
							modifier = Modifier.size(14.dp),
						)
					}
				}
				trailingActions?.invoke(this)
			}

			AnimatedVisibility(
				visible = expanded && expandedContent != null,
				enter = expandHorizontally() + fadeIn(),
				exit = shrinkHorizontally() + fadeOut(),
			) {
				Box(
					modifier = Modifier
						.height(CouiSearchBarDefaults.surfaceHeight)
						.clip(CouiCapsuleShape)
						.background(pillBg)
						.clickable { collapse() }
						.padding(horizontal = 16.dp),
					contentAlignment = Alignment.Center,
				) {
					Text(
						text = stringResource(R.string.cancel),
						color = colors.foreground,
						style = MaterialTheme.typography.labelLarge,
					)
				}
			}
		}

		AnimatedVisibility(visible = expanded && expandedContent != null) {
			Column(modifier = Modifier.fillMaxWidth()) {
				expandedContent?.invoke(this, collapse)
			}
		}
	}
}
