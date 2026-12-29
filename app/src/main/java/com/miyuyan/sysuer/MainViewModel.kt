package com.miyuyan.sysuer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.miyuyan.sysuer.api.HttpManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.parseJsonObject

class MainViewModel(application: Application) : AndroidViewModel(application) {
	val httpManager = HttpManager()
	private val _update = MutableStateFlow<JsonObject?>(null)
	val update = _update.asStateFlow()

	/**
	 * 获取最新版本信息
	 * @return Result<JsonObject> 成功时包含版本信息，失败时包含异常
	 */
	suspend fun getLatestVersion() = runCatching {
		withContext(Dispatchers.IO) {
			httpManager.client.newCall(
					httpManager.generateRequest(
							"https://sysu-tang.github.io/latest.json", null, null
					).build()
			).execute()
		}
	}.onSuccess { response ->
		if (response.isSuccessful) {
			_update.value = parseJsonObject(response.body.string())
		}
	}
}
