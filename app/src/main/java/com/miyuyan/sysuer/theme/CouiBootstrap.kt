package com.miyuyan.sysuer.theme

import android.os.Build
import androidx.annotation.RequiresApi
import com.itos.coui.material3.CouiMaterial3Style
import com.itos.coui.theme.Coui

/**
 * 隔离 COUI (minSdk = 31) 初始化，避免低版本设备类校验失败。
 */
internal object CouiBootstrap {
	@RequiresApi(Build.VERSION_CODES.S)
	fun init() {
		runCatching {
			Coui.initialize(defaultStyle = CouiMaterial3Style())
		}
	}
}
