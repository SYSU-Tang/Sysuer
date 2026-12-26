package com.miyuyan.sysuer.theme

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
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
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.preference.SettingPreference
import com.miyuyan.sysuer.theme.design.preferenceRendererFor
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

private val LightColorScheme = lightColorScheme(
	primary = LightPrimary,
	onPrimary = LightOnPrimary,
	primaryContainer = LightPrimaryContainer,
	onPrimaryContainer = LightOnPrimaryContainer,
	secondary = LightSecondary,
	onSecondary = LightOnSecondary,
	secondaryContainer = LightSecondaryContainer,
	onSecondaryContainer = LightOnSecondaryContainer,
	background = LightBackground,
	onBackground = LightOnBackground,
	surface = LightSurface,
	onSurface = LightOnSurface,
	surfaceVariant = LightSurfaceVariant,
	onSurfaceVariant = LightOnSurfaceVariant,
	outline = LightOutline
)

private val DarkColorScheme = darkColorScheme(
	primary = DarkPrimary,
	onPrimary = DarkOnPrimary,
	primaryContainer = DarkPrimaryContainer,
	onPrimaryContainer = DarkOnPrimaryContainer,
	secondary = DarkSecondary,
	onSecondary = DarkOnSecondary,
	secondaryContainer = DarkSecondaryContainer,
	onSecondaryContainer = DarkOnSecondaryContainer,
	background = DarkBackground,
	onBackground = DarkOnBackground,
	surface = DarkSurface,
	onSurface = DarkOnSurface,
	surfaceVariant = DarkSurfaceVariant,
	onSurfaceVariant = DarkOnSurfaceVariant,
	outline = DarkOutline
)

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

	val baseM3Scheme = if (effectiveDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		if (effectiveDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
	} else if (effectiveDark) DarkColorScheme
	else LightColorScheme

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

	when (effectiveStyle) {
		UiStyle.MIUIX -> {
			val mode = when {
				effectiveDynamic && effectiveDark -> ColorSchemeMode.MonetDark
				effectiveDynamic -> ColorSchemeMode.MonetLight
				effectiveDark -> ColorSchemeMode.Dark
				else -> ColorSchemeMode.Light
			}
			val seedColor = if (effectiveDark) DarkPrimary else LightPrimary
			val controller = remember(mode, effectiveDark, seedColor) {
				ThemeController(
					colorSchemeMode = mode,
					keyColor = if (effectiveDynamic) seedColor else null,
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
						LocalContentColor provides syncedM3.onSurface,
						LocalPreferenceStyleRenderer provides preferenceRenderer,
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
					baseM3Scheme = baseM3Scheme,
					preferenceRenderer = preferenceRenderer,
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
					content = content,
				)
			}
		}
	}
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun CouiThemeHost(
	darkTheme: Boolean,
	dynamicColor: Boolean,
	baseM3Scheme: ColorScheme,
	preferenceRenderer: com.miyuyan.preference.PreferenceStyleRenderer,
	content: @Composable () -> Unit,
) {
	val preset = if (darkTheme) CouiPresets.Dark else CouiPresets.Light
	val couiScheme = remember(darkTheme, dynamicColor, baseM3Scheme) {
		if (dynamicColor) {
			CouiColorScheme(
				accent = baseM3Scheme.primary,
				onAccent = baseM3Scheme.onPrimary,
				surface = preset.surface,
				container = preset.container,
				onSurface = preset.onSurface,
				onSurfaceVariant = preset.onSurfaceVariant,
				outlineVariant = preset.outlineVariant,
				accentOnSurface = baseM3Scheme.primary,
				menuSurface = preset.menuSurface,
				checkboxAccent = baseM3Scheme.primary,
				menuCheckboxAccent = baseM3Scheme.primary,
				background = preset.background,
				card = preset.card,
			)
		} else {
			preset
		}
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
			CompositionLocalProvider(
				LocalUiStyle provides UiStyle.COUI,
				LocalContentColor provides syncedM3.onSurface,
				LocalPreferenceStyleRenderer provides preferenceRenderer,
				content = content,
			)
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
