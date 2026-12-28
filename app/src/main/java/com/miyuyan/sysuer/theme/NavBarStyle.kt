package com.miyuyan.sysuer.theme

import android.os.Build

/**
 * 底部导航栏样式选项（不做旧 `navigation_bar` 布尔偏好迁移）。
 * - [FOLLOW_THEME]: 跟随当前界面风格（Material 3 → M3；HyperOS 3 → Miuix HyperOS 3；HyperOS 4 → Miuix HyperOS 4；COUI → COUI）。
 * - [MATERIAL3]: Material 3 底部导航栏（FlexibleBottomAppBar）。
 * - [LIQUID_GLASS]: 浮动液态玻璃导航栏（仅 Android 12 / API 31+）。
 * - [MIUIX]: Miuix (HyperOS 3) 底部导航栏。
 * - [COUI]: COUI 底部导航栏（仅 Android 14 / API 34+）。
 * - [MIUIX_GLASS]: Miuix (HyperOS 4) 悬浮玻璃底部导航栏（仅 Android 13 / API 33+）。
 */
enum class NavBarStyle(val value: String) {
	FOLLOW_THEME("0"),
	MATERIAL3("1"),
	LIQUID_GLASS("2"),
	MIUIX("3"),
	COUI("4"),
	MIUIX_GLASS("5");

	fun isSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = when (this) {
		LIQUID_GLASS -> sdkInt >= Build.VERSION_CODES.S
		MIUIX_GLASS -> sdkInt >= Build.VERSION_CODES.TIRAMISU
		COUI -> sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE
		else -> true
	}

	companion object {
		fun fromValue(raw: String?): NavBarStyle =
			entries.firstOrNull { it.value == raw } ?: FOLLOW_THEME

		/**
		 * 解析实际生效的底栏样式（结果必不为 [FOLLOW_THEME]，且满足 API 等级要求）。
		 */
		fun resolveEffectiveStyle(
			selected: NavBarStyle,
			uiStyle: UiStyle,
			sdkInt: Int = Build.VERSION.SDK_INT,
		): NavBarStyle {
			val resolved = if (selected == FOLLOW_THEME) {
				when (uiStyle) {
					UiStyle.MIUIX -> MIUIX
					UiStyle.MIUIX_GLASS -> MIUIX_GLASS
					UiStyle.COUI -> COUI
					else -> MATERIAL3
				}
			} else {
				selected
			}
			return if (resolved.isSupported(sdkInt)) resolved else MATERIAL3
		}
	}
}
