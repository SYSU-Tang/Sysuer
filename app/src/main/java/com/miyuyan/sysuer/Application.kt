package com.miyuyan.sysuer

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.api.ShizukuHelper
import com.miyuyan.sysuer.api.TelemetryManager
import com.miyuyan.sysuer.model.McpForegroundService
import com.miyuyan.sysuer.preference.PreferenceStore
import com.miyuyan.sysuer.preference.SettingPreference
import com.miyuyan.sysuer.preference.sharedPreferencesMigration
import com.miyuyan.sysuer.theme.CouiBootstrap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.lsposed.hiddenapibypass.HiddenApiBypass

class Application : Application() {
	var currentActivity: FragmentActivity? = null
		private set

	override fun onCreate() {
		super.onCreate()
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			CouiBootstrap.init()
		}
		SettingManager.getInstance(this).setTheme()
		TelemetryManager.scheduleInit(this)

		val appContext = this
		CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
			listOf("cookie", "privacy").forEach { name ->
				PreferenceStore.getInstance(appContext, name) {
					listOf(sharedPreferencesMigration(appContext, name))
				}
			}
			// 不在后台唤醒（如小组件广播）时拉起前台服务，避免被系统拒绝后退化为 60s 被杀的普通后台服务；
			// 回到前台（onActivityStarted）时再以 TOP 状态正式启动。
		}
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			HiddenApiBypass.addHiddenApiExemptions("L")
		}
		ShizukuHelper.register()
		ShizukuHelper.refresh()
		registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
			override fun onActivityStarted(activity: Activity) {
				currentActivity = activity as? FragmentActivity
				val sp = SettingPreference(appContext)
				if (sp.developerMode && sp.mcpEnabled && !McpForegroundService.isRunning) {
					McpForegroundService.start(appContext, sp.mcpPort, sp.mcpReadOnly, sp.mcpToken)
				}
			}

			override fun onActivityResumed(activity: Activity) {
				currentActivity = activity as? FragmentActivity
			}

			override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
			override fun onActivityPaused(activity: Activity) {}
			override fun onActivityStopped(activity: Activity) {}
			override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
			override fun onActivityDestroyed(activity: Activity) {
				if (currentActivity == activity) currentActivity = null
			}
		})
	}
}