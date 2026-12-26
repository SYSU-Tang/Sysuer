package com.miyuyan.sysuer.theme

import android.os.Build
import androidx.compose.runtime.compositionLocalOf

/**
 * 应用界面设计语言选项。
 * - [AUTO]: 跟随设备厂商/ROM 自动选择（Xiaomi/Redmi/POCO → Miuix；OPPO/OnePlus/realme → COUI；其余 → Material 3）。
 * - [MATERIAL3]: 始终使用 Material 3。
 * - [MIUIX]: 始终使用 Miuix (HyperOS)。
 * - [COUI]: 始终使用 COUI (ColorOS)，仅 Android 12 (API 31) 及以上可用，低版本自动降级为 Material 3。
 */
enum class UiStyle(val value: String) {
	AUTO("0"),
	MATERIAL3("1"),
	MIUIX("2"),
	COUI("3");

	fun isSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
		this != COUI || sdkInt >= Build.VERSION_CODES.S

	companion object {
		fun fromValue(raw: String?): UiStyle =
			entries.firstOrNull { it.value == raw } ?: AUTO

		/**
		 * 根据设备厂商/品牌与系统属性推断默认设计语言。
		 * 纯参数重载便于单元测试覆盖。
		 */
		fun detectDeviceStyle(
			manufacturer: String = Build.MANUFACTURER.orEmpty(),
			brand: String = Build.BRAND.orEmpty(),
			hasHyperOsOrMiuiProp: Boolean = detectMiuiRom(),
			hasColorOsProp: Boolean = detectColorOsRom(),
			sdkInt: Int = Build.VERSION.SDK_INT,
		): UiStyle {
			val mfg = manufacturer.lowercase()
			val brd = brand.lowercase()
			return when {
				hasHyperOsOrMiuiProp || mfg in XIAOMI_BRANDS || brd in XIAOMI_BRANDS -> MIUIX
				(hasColorOsProp || mfg in OPLUS_BRANDS || brd in OPLUS_BRANDS) && sdkInt >= Build.VERSION_CODES.S -> COUI
				else -> MATERIAL3
			}
		}

		/**
		 * 将用户偏好解析为实际生效的具体风格（结果必不为 [AUTO]）。
		 */
		fun resolveEffectiveStyle(
			selected: UiStyle,
			sdkInt: Int = Build.VERSION.SDK_INT,
			deviceStyle: UiStyle = detectDeviceStyle(sdkInt = sdkInt),
		): UiStyle {
			val resolved = if (selected == AUTO) deviceStyle else selected
			return if (resolved.isSupported(sdkInt)) resolved else MATERIAL3
		}

		private val XIAOMI_BRANDS = setOf("xiaomi", "redmi", "poco", "blackshark")
		private val OPLUS_BRANDS = setOf("oppo", "oneplus", "realme")

		private fun readSystemProperty(key: String): String {
			return runCatching {
				val clazz = Class.forName("android.os.SystemProperties")
				val method = clazz.getMethod("get", String::class.java, String::class.java)
				method.invoke(null, key, "") as? String ?: ""
			}.getOrDefault("")
		}

		private fun detectMiuiRom(): Boolean =
			readSystemProperty("ro.mi.os.version.name").isNotBlank() ||
				readSystemProperty("ro.miui.ui.version.name").isNotBlank()

		private fun detectColorOsRom(): Boolean =
			readSystemProperty("ro.build.version.oplusrom").isNotBlank() ||
				readSystemProperty("ro.build.version.opporom").isNotBlank()
	}
}

/**
 * 当前实际生效的界面风格（已解析 [UiStyle.AUTO] 与 API 版本降级）。
 */
val LocalUiStyle = compositionLocalOf { UiStyle.MATERIAL3 }
