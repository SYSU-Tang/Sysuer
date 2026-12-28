package com.miyuyan.sysuer.theme

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme
import com.miyuyan.preference.LocalPreferenceStyleRenderer
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.preference.SettingPreference
import com.miyuyan.sysuer.theme.design.preferenceRendererFor
import io.github.suqi8.coui.kmp.theme.COUITheme as SuqiCouiTheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode as SuqiColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController as SuqiThemeController
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun SysuerTheme(
	settingManager: SettingManager? = null,
	darkTheme: Boolean? = null,
	dynamicColor: Boolean? = null,
	uiStyle: UiStyle? = null,
	content: @Composable () -> Unit,
) {
	val context = LocalContext.current
	val isPreview = LocalInspectionMode.current
	val resolvedManager = settingManager ?: remember(context, isPreview) {
		if (isPreview) null else SettingManager.getInstance(context)
	}
	val prefs = resolvedManager?.settingData?.collectAsStateWithLifecycle()?.value
	val systemDark = isSystemInDarkTheme()

	val effectiveDark = darkTheme ?: when (prefs?.get(SettingPreference.THEME)?.toIntOrNull()
		?: resolvedManager?.getTheme() ?: 2) {
		0 -> false
		1 -> true
		else -> systemDark
	}
	val effectiveDynamic = dynamicColor ?: prefs?.get(SettingPreference.DYNAMIC_COLOR)
		?: resolvedManager?.isDynamicColor ?: true
	val selectedStyle = uiStyle ?: UiStyle.fromValue(prefs?.get(SettingPreference.UI_STYLE))
	val effectiveStyle = remember(selectedStyle) {
		UiStyle.resolveEffectiveStyle(selectedStyle)
	}
	val selectedThemeColor = AppThemeColor.fromValue(prefs?.get(SettingPreference.THEME_COLOR))

	val baseM3Scheme = if (effectiveDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		if (effectiveDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
	} else {
		selectedThemeColor.colorScheme(effectiveDark)
	}

	val view = LocalView.current
	if (!view.isInEditMode) {
		SideEffect {
			val window = (view.context as? Activity)?.window ?: return@SideEffect
			val controller = WindowCompat.getInsetsController(window, view)
			controller.isAppearanceLightStatusBars = !effectiveDark
			controller.isAppearanceLightNavigationBars = !effectiveDark
		}
	}

	val preferenceRenderer = remember(effectiveStyle) {
		preferenceRendererFor(effectiveStyle)
	}
	val sharedAnimationPref = prefs?.get(SettingPreference.SHARED_ANIMATION)
		?: resolvedManager?.sharedAnimation ?: true
	val isDualPane = isDualPaneLayout()
	val effectiveSharedAnimation = isSharedAnimationAllowed(
		enabledByUser = sharedAnimationPref,
		isDualPane = isDualPane,
	)

	when (effectiveStyle) {
		UiStyle.MIUIX, UiStyle.MIUIX_GLASS -> {
			val useGlass = effectiveStyle == UiStyle.MIUIX_GLASS
			val mode = if (effectiveDark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
			val seedColor = if (effectiveDynamic) null else selectedThemeColor.seedColor(effectiveDark)
			val controller = remember(mode, effectiveDark, seedColor) {
				ThemeController(
					colorSchemeMode = mode,
					keyColor = seedColor,
					isDark = effectiveDark,
				)
			}
			MiuixTheme(controller = controller) {
				val syncedM3 = mapMiuixToMaterial3(MiuixTheme.colorScheme, baseM3Scheme)
				MaterialTheme(
					colorScheme = syncedM3,
					typography = Typography,
					shapes = ExpressiveShapes,
				) {
					CompositionLocalProvider(
						LocalUiStyle provides UiStyle.MIUIX,
						LocalMiuixGlassEnabled provides useGlass,
						LocalContentColor provides syncedM3.onSurface,
						LocalPreferenceStyleRenderer provides preferenceRenderer,
						LocalSharedTransitionEnabled provides effectiveSharedAnimation,
						content = content,
					)
				}
			}
		}

		UiStyle.COUI -> {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				CouiThemeHost(
					darkTheme = effectiveDark,
					dynamicColor = effectiveDynamic,
					themeColor = selectedThemeColor,
					baseM3Scheme = baseM3Scheme,
					preferenceRenderer = preferenceRenderer,
					sharedTransitionEnabled = effectiveSharedAnimation,
					content = content,
				)
			} else {
				MaterialTheme(
					colorScheme = baseM3Scheme,
					typography = Typography,
					shapes = ExpressiveShapes,
				) {
					CompositionLocalProvider(
						LocalUiStyle provides UiStyle.MATERIAL3,
						LocalContentColor provides baseM3Scheme.onSurface,
						LocalPreferenceStyleRenderer provides preferenceRendererFor(UiStyle.MATERIAL3),
						LocalSharedTransitionEnabled provides effectiveSharedAnimation,
						content = content,
					)
				}
			}
		}

		else -> {
			MaterialTheme(
				colorScheme = baseM3Scheme,
				typography = Typography,
				shapes = ExpressiveShapes,
			) {
				CompositionLocalProvider(
					LocalUiStyle provides UiStyle.MATERIAL3,
					LocalContentColor provides baseM3Scheme.onSurface,
					LocalPreferenceStyleRenderer provides preferenceRenderer,
					LocalSharedTransitionEnabled provides effectiveSharedAnimation,
					content = content,
				)
			}
		}
	}
}

/**
 * 与 `ListDetailSceneStrategy` 保持一致，判断当前窗口是否处于双栏/多栏模式。
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun isDualPaneLayout(): Boolean {
	if (LocalInspectionMode.current) return false
	return calculatePaneScaffoldDirective(currentWindowAdaptiveInfoV2()).maxHorizontalPartitions > 1
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun CouiThemeHost(
	darkTheme: Boolean,
	dynamicColor: Boolean,
	themeColor: AppThemeColor,
	baseM3Scheme: ColorScheme,
	preferenceRenderer: com.miyuyan.preference.PreferenceStyleRenderer,
	sharedTransitionEnabled: Boolean,
	content: @Composable () -> Unit,
) {
	val preset = if (darkTheme) CouiPresets.Dark else CouiPresets.Light
	val accent = if (dynamicColor) baseM3Scheme.primary else themeColor.seedColor(darkTheme)
	val onAccent = if (dynamicColor) baseM3Scheme.onPrimary else themeColor.onSeedColor(darkTheme)
	val couiScheme = remember(darkTheme, dynamicColor, accent, onAccent, preset) {
		CouiColorScheme(
			accent = accent,
			onAccent = onAccent,
			surface = preset.surface,
			container = preset.container,
			onSurface = preset.onSurface,
			onSurfaceVariant = preset.onSurfaceVariant,
			outlineVariant = preset.outlineVariant,
			accentOnSurface = accent,
			menuSurface = preset.menuSurface,
			checkboxAccent = accent,
			menuCheckboxAccent = accent,
			background = preset.background,
			card = preset.card,
		)
	}
	val suqiMode = if (darkTheme) SuqiColorSchemeMode.MonetDark else SuqiColorSchemeMode.MonetLight
	val suqiController = remember(suqiMode, darkTheme, accent) {
		SuqiThemeController(
			colorSchemeMode = suqiMode,
			keyColor = accent,
			isDark = darkTheme,
		)
	}
	val syncedM3 = remember(couiScheme, baseM3Scheme, darkTheme) {
		mapCouiToMaterial3(couiScheme, baseM3Scheme, darkTheme)
	}
	MaterialTheme(
		colorScheme = syncedM3,
		typography = Typography,
		shapes = ExpressiveShapes,
	) {
		CouiTheme(
			darkTheme = darkTheme,
			colorScheme = couiScheme,
		) {
			SuqiCouiTheme(
				controller = suqiController,
			) {
				CompositionLocalProvider(
					LocalUiStyle provides UiStyle.COUI,
					LocalContentColor provides syncedM3.onSurface,
					LocalPreferenceStyleRenderer provides preferenceRenderer,
					LocalSharedTransitionEnabled provides sharedTransitionEnabled,
					content = content,
				)
			}
		}
	}
}

internal fun mapCouiToMaterial3(
	couiScheme: CouiColorScheme,
	base: ColorScheme,
	darkTheme: Boolean,
): ColorScheme {
	val surfaceCard = if (darkTheme) Color(0xFF1C1C1E) else Color.White
	val surfaceHigh = if (darkTheme) Color(0xFF262629) else Color(0xFFF3F4F6)
	val surfaceHighest = if (darkTheme) Color(0xFF323236) else Color(0xFFE7E9EC)
	val softPrimary = couiScheme.accent
		.copy(alpha = if (darkTheme) 0.22f else 0.12f)
		.compositeOver(surfaceCard)
	val softSecondary = couiScheme.accent
		.copy(alpha = if (darkTheme) 0.16f else 0.08f)
		.compositeOver(surfaceCard)
	return base.copy(
		primary = couiScheme.accent,
		onPrimary = couiScheme.onAccent,
		primaryContainer = softPrimary,
		onPrimaryContainer = couiScheme.accentOnSurface,
		secondary = couiScheme.accentOnSurface,
		onSecondary = couiScheme.onAccent,
		secondaryContainer = softSecondary,
		onSecondaryContainer = couiScheme.accentOnSurface,
		tertiary = couiScheme.onSurfaceVariant,
		onTertiary = surfaceCard,
		tertiaryContainer = surfaceHigh,
		onTertiaryContainer = couiScheme.onSurface,
		background = couiScheme.background,
		onBackground = couiScheme.onSurface,
		surface = couiScheme.background,
		onSurface = couiScheme.onSurface,
		surfaceVariant = surfaceHigh,
		onSurfaceVariant = couiScheme.onSurfaceVariant,
		surfaceContainer = surfaceCard,
		surfaceContainerLow = if (darkTheme) Color(0xFF141416) else Color(0xFFF6F7F9),
		surfaceContainerHigh = surfaceHigh,
		surfaceContainerHighest = surfaceHighest,
		outline = if (darkTheme) Color(0xFF48484C) else Color(0xFFC8CBD0),
		outlineVariant = couiScheme.outlineVariant,
		primaryFixed = softPrimary,
		onPrimaryFixed = couiScheme.accentOnSurface,
		primaryFixedDim = softSecondary,
		secondaryFixed = surfaceHigh,
		onSecondaryFixed = couiScheme.onSurface,
		secondaryFixedDim = surfaceHighest,
		tertiaryFixed = softSecondary,
		onTertiaryFixed = couiScheme.accentOnSurface,
		tertiaryFixedDim = surfaceHigh,
	)
}

internal fun mapMiuixToMaterial3(
	miuix: MiuixColors,
	base: ColorScheme,
): ColorScheme {
	// Miuix 中 primaryContainer 是高饱和亮蓝 (#5D9BFF)，secondary/secondaryContainer 是灰色；
	// 映射到 M3 时统一采用柔和的 tertiaryContainer 与低饱和混色，避免 UI 刺眼。
	val softPrimary = miuix.tertiaryContainer
	val softSecondary = miuix.primary.copy(alpha = 0.10f).compositeOver(miuix.surfaceContainer)
	return base.copy(
		primary = miuix.primary,
		onPrimary = miuix.onPrimary,
		primaryContainer = softPrimary,
		onPrimaryContainer = miuix.onTertiaryContainer,
		secondary = miuix.onTertiaryContainer,
		onSecondary = miuix.onPrimary,
		secondaryContainer = softSecondary,
		onSecondaryContainer = miuix.onTertiaryContainer,
		tertiary = miuix.onSurfaceSecondary,
		onTertiary = miuix.surfaceContainer,
		tertiaryContainer = miuix.surfaceContainerHigh,
		onTertiaryContainer = miuix.onSurfaceSecondary,
		background = miuix.surface,
		onBackground = miuix.onBackground,
		surface = miuix.surface,
		onSurface = miuix.onSurface,
		surfaceVariant = miuix.surfaceContainerHigh,
		onSurfaceVariant = miuix.onSurfaceVariantSummary,
		surfaceContainer = miuix.surfaceContainer,
		surfaceContainerLow = miuix.surface,
		surfaceContainerHigh = miuix.surfaceContainerHigh,
		surfaceContainerHighest = miuix.surfaceContainerHighest,
		outline = miuix.outline,
		outlineVariant = miuix.dividerLine,
		primaryFixed = softPrimary,
		onPrimaryFixed = miuix.onTertiaryContainer,
		primaryFixedDim = softSecondary,
		secondaryFixed = miuix.surfaceContainerHigh,
		onSecondaryFixed = miuix.onSurface,
		secondaryFixedDim = miuix.surfaceContainerHighest,
		tertiaryFixed = softSecondary,
		onTertiaryFixed = miuix.onTertiaryContainer,
		tertiaryFixedDim = miuix.surfaceContainerHigh,
	)
}
