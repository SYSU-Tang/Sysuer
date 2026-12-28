package com.miyuyan.sysuer.theme

import android.os.Build
import androidx.compose.runtime.compositionLocalOf

/**
 * 应用界面设计语言选项。
 * - [AUTO]: 跟随设备厂商/ROM 自动选择（Xiaomi/Redmi/POCO → Miuix HyperOS 3；OPPO/OnePlus/realme → COUI；其余 → Material 3）。
 * - [MATERIAL3]: 始终使用 Material 3。
 * - [MIUIX]: 始终使用 Miuix (HyperOS 3，无玻璃效果)。
 * - [MIUIX_GLASS]: 始终使用 Miuix (HyperOS 4，玻璃效果)，仅 Android 13 (API 33) 及以上可用，低版本自动降级为 Material 3。
 * - [COUI]: 始终使用 COUI (ColorOS)，仅 Android 12 (API 31) 及以上可用，低版本自动降级为 Material 3。
 */
enum class UiStyle(val value: String) {
	AUTO("0"),
	MATERIAL3("1"),
	MIUIX("2"),
	COUI("3"),
	MIUIX_GLASS("4");

	fun isSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean = when (this) {
		COUI -> sdkInt >= Build.VERSION_CODES.S
		MIUIX_GLASS -> sdkInt >= Build.VERSION_CODES.TIRAMISU
		else -> true
	}

	companion object {
		fun fromValue(raw: String?): UiStyle =
			entries.firstOrNull { it.value == raw } ?: AUTO

		/**
		 * 从 `ro.mi.os.version.name`（如 `"OS3.0"`、`"OS4.0.1.0"`）解析 HyperOS 主版本号。
		 */
		internal fun parseHyperOsMajorVersion(versionName: String): Int? {
			val match = HYPER_OS_VERSION_REGEX.find(versionName.trim().uppercase()) ?: return null
			return match.groupValues[1].toIntOrNull()
		}

		/**
		 * 根据设备厂商/品牌与系统属性推断默认设计语言。
		 * 小米系设备在 HyperOS 4+ 且 Android 13+ 时默认选择 [MIUIX_GLASS]，其余选择 [MIUIX]。
		 * 纯参数重载便于单元测试覆盖。
		 */
		fun detectDeviceStyle(
			manufacturer: String = Build.MANUFACTURER.orEmpty(),
			brand: String = Build.BRAND.orEmpty(),
			hasHyperOsOrMiuiProp: Boolean = detectMiuiRom(),
			hasColorOsProp: Boolean = detectColorOsRom(),
			sdkInt: Int = Build.VERSION.SDK_INT,
			hyperOsVersionName: String = readSystemProperty("ro.mi.os.version.name"),
		): UiStyle {
			val mfg = manufacturer.lowercase()
			val brd = brand.lowercase()
			val isXiaomi = hasHyperOsOrMiuiProp || mfg in XIAOMI_BRANDS || brd in XIAOMI_BRANDS
			return when {
				isXiaomi -> {
					val major = parseHyperOsMajorVersion(hyperOsVersionName) ?: 0
					if (major >= 4 && sdkInt >= Build.VERSION_CODES.TIRAMISU) MIUIX_GLASS else MIUIX
				}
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

		private val HYPER_OS_VERSION_REGEX = Regex("^OS(\\d+)")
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
 * [UiStyle.MIUIX] 与 [UiStyle.MIUIX_GLASS] 均向下提供 [UiStyle.MIUIX]，
 * 具体是否启用 HyperOS 4 玻璃效果由 [LocalMiuixGlassEnabled] 区分。
 */
val LocalUiStyle = compositionLocalOf { UiStyle.MATERIAL3 }

/**
 * 当前是否启用了 Miuix (HyperOS 4) 的 `miuix-glass` 玻璃效果。
 */
val LocalMiuixGlassEnabled = compositionLocalOf { false }

/**
 * 综合用户开关与双栏状态计算共享元素动画是否生效。
 */
fun isSharedAnimationAllowed(enabledByUser: Boolean, isDualPane: Boolean): Boolean =
	enabledByUser && !isDualPane
