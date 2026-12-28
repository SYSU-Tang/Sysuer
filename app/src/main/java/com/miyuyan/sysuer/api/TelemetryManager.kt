package com.miyuyan.sysuer.api

import android.content.Context
import android.os.Looper
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.miyuyan.sysuer.preference.SettingPreference

/**
 * 统一管理 Firebase 遥测（Analytics 与 Crashlytics）的初始化与开关状态。
 * 配合清单中移除 FirebaseInitProvider 与默认关闭采集，实现：
 * 1. 关闭遥测时完全不初始化 Firebase，零后台线程与零采集；
 * 2. 开启遥测时延迟到主线程空闲（首帧之后）再初始化，避免 bindApplication
 *    阶段 fire-sessions / MultiProcessDataStore 与 ProfileInstallerInitializer 发生锁竞争。
 */
object TelemetryManager {

	/**
	 * 在主线程空闲后按用户设置决定是否初始化 Firebase。
	 */
	fun scheduleInit(context: Context) {
		val appContext = context.applicationContext
		if (!SettingPreference(appContext).telemetry) return
		Looper.myQueue().addIdleHandler {
			if (SettingPreference(appContext).telemetry) {
				apply(appContext, enabled = true)
			}
			false
		}
	}

	/**
	 * 立即应用遥测开关状态。若开启且 Firebase 尚未初始化，则先初始化再开启采集。
	 */
	fun apply(context: Context, enabled: Boolean) {
		val appContext = context.applicationContext
		runCatching {
			val initialized = FirebaseApp.getApps(appContext).isNotEmpty()
			if (!initialized) {
				if (!enabled) return
				FirebaseApp.initializeApp(appContext) ?: return
			}
			FirebaseAnalytics.getInstance(appContext).setAnalyticsCollectionEnabled(enabled)
			FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(enabled)
		}
	}
}
