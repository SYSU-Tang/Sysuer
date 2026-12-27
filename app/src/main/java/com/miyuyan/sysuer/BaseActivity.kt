package com.miyuyan.sysuer

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.miyuyan.sysuer.api.Config
import com.miyuyan.sysuer.api.SettingManager

open class BaseActivity : AppCompatActivity() {
	val settingManager: SettingManager by lazy { SettingManager.getInstance(this) }
	val config: Config by lazy { Config(this) }
	override fun attachBaseContext(newBase: Context) {
		super.attachBaseContext(newBase)
		// 保留原始 Activity UI Context，仅通过 applyOverrideConfiguration 覆盖字体缩放，
		// 避免替换成 Application 配置上下文导致 WindowInfoTracker 校验失败闪退。
		val fontSize = SettingManager.getInstance(newBase).fontSize
		if (fontSize > 0f && fontSize != newBase.resources.configuration.fontScale) {
			applyOverrideConfiguration(Configuration().apply { fontScale = fontSize })
		}
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
	}

	override fun onDestroy() {
		super.onDestroy()
		config.contextUtil.dispose()
	}
}