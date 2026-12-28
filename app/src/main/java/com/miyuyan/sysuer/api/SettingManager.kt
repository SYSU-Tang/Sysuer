package com.miyuyan.sysuer.api

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.datastore.preferences.core.Preferences
import com.miyuyan.sysuer.preference.SettingPreference
import com.miyuyan.sysuer.theme.AppThemeColor
import com.miyuyan.sysuer.theme.NavBarStyle
import com.miyuyan.sysuer.theme.UiStyle
import kotlinx.coroutines.flow.StateFlow
import kotlin.concurrent.Volatile

class SettingManager(private val context: Context) {
	private val settingPreference = SettingPreference(context)

	init {
		if (defaultFontSize == 0.0f) defaultFontSize =
			context.resources.configuration.fontScale
	}

	/**
	 * 获取语言编码
	 * @return 语言编码
	 * @default "zh-CN"
	 * @range "zh-CN" "en" ""
	 * @description "zh-CN": 中文 "en": 英文 ""
	 * */
	fun getLanguageCode(): String =
		arrayOf("zh-CN", "en", "")[settingPreference.language.toInt()]

	/**
	 * 设置语言
	 * 0: 中文
	 * 1: 英文
	 * 2: 系统语言
	 * */
	fun setLanguage() {
		AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(getLanguageCode()))
	}

	/**
	 * 设置主题
	 * 0: 浅色主题
	 * 1: 深色主题
	 * 2: 系统主题
	 * */
	fun setTheme(theme: Int = getTheme()) {
		AppCompatDelegate.setDefaultNightMode(
			(intArrayOf(
				AppCompatDelegate.MODE_NIGHT_NO,
				AppCompatDelegate.MODE_NIGHT_YES,
				AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
			))[theme.coerceIn(0, 2)]
		)
	}

	/**
	 * 获取主题
	 * 0: 浅色主题
	 * 1: 深色主题
	 * 2: 系统主题
	 * @return 主题
	 * @default 2
	 * @range 0 - 2
	 * @description 0: 浅色主题 1: 深色主题 2: 系统主题
	 * */
	fun getTheme(): Int = settingPreference.theme.toIntOrNull() ?: 2

	/**
	 * 是否开启深色主题（实时计算，避免缓存旧值）
	 * @return 是否开启深色主题
	 * @default false
	 * */
	val isDarkTheme: Boolean
		get() = getTheme() == 1 || (getTheme() == 2 && (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)

	/** 是否开启动态取色（实时读取） */
	val isDynamicColor: Boolean
		get() = settingPreference.dynamicColor

	/** 主题色（关闭动态取色时生效，默认中大绿） */
	var themeColor: AppThemeColor
		get() = AppThemeColor.fromValue(settingPreference.themeColor)
		set(value) {
			settingPreference.themeColor = value.value
		}

	/**
	 * 是否开启导航栏模糊效果（实时读取）
	 * @return 是否开启导航栏模糊效果
	 * @default true
	 * */
	val isBlurNavigationBar: Boolean
		get() = settingPreference.blurNavigationBar

	/**
	 * 界面风格（0: 跟随设备 1: Material 3 2: Miuix 3: COUI）
	 */
	var uiStyle: UiStyle
		get() = UiStyle.fromValue(settingPreference.uiStyle)
		set(value) {
			settingPreference.uiStyle = value.value
		}

	/**
	 * 底部导航栏样式（0: 跟随主题 1: Material 3 2: 浮动液态玻璃 3: Miuix 4: COUI）
	 */
	var navBarStyle: NavBarStyle
		get() = NavBarStyle.fromValue(settingPreference.navBarStyle)
		set(value) {
			settingPreference.navBarStyle = value.value
		}

	/** 是否开启共享元素动画（双栏模式下自动关闭） */
	var sharedAnimation: Boolean
		get() = settingPreference.sharedAnimation
		set(value) {
			settingPreference.sharedAnimation = value
		}

	/** 供 Compose 实时订阅设置变化，驱动无缝运行时切换 */
	val settingData: StateFlow<Preferences>
		get() = settingPreference.data

	companion object {
		@JvmStatic
		var defaultFontSize: Float = 0.0f

		@SuppressLint("StaticFieldLeak")
		@Volatile
		private var INSTANCE: SettingManager? = null
		fun getInstance(context: Context): SettingManager =
			INSTANCE ?: synchronized(SettingManager::class.java) {
				INSTANCE ?: SettingManager(context.applicationContext).also { INSTANCE = it }
			}
	}

	/**
	 * 设置字体大小
	 * @param fontSize 字体大小
	 * */
fun setFontSize(fontSize: Float): Context {
	val config = Configuration(context.resources.configuration)
	config.fontScale = fontSize
	return context.createConfigurationContext(config)
}

	/**
	 * 字体大小
	 * @return 字体大小
	 * @default 1.0f
	 * @range 0.5f - 1.5f
	 * */
	var fontSize: Float
		get() = settingPreference.fontSize.takeIf { "0" != it }
			?.let { floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f)[it.toInt() - 1] }
			?: defaultFontSize
		set(value) {
			settingPreference.fontSize = "$value"
		}

	/**
	 * 开发者模式
	 * @return 是否开启开发者模式
	 * */
	var developerMode: Boolean = false
		get() = settingPreference.developerMode
		set(value) {
			field = value
			settingPreference.developerMode = value
		}

	/**
	 * 检测测试版本更新
	 * @return 是否开启检测测试版本更新
	 * */
	var betaCheck: Boolean
		get() = settingPreference.betaCheck
		set(value) {
			settingPreference.betaCheck = value
		}

	/**
	 * 逸仙码小程序的捷径链接
	 * @return 逸仙码小程序的捷径连接
	 * */
	var qrCode: String
		get() = settingPreference.qrCode
		set(value) {
			settingPreference.qrCode = value
		}

	/**
	 * 课程日期
	 * 0: 今天
	 * 1: 最近
	 * */
	var courseDate: Int
		get() = settingPreference.courseDate
		set(value) {
			settingPreference.courseDate = value
		}
}
