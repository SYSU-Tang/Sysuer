package com.miyuyan.sysuer.extra

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.api.CookieManager
import com.miyuyan.sysuer.api.StoredAccount
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.hasNonNull
import com.miyuyan.sysuer.model.PayModel
import com.miyuyan.sysuer.model.RainClassModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject

class PrivacyViewModel(application: Application) : AndroidViewModel(application) {
	val model: PayModel = PayModel(application)
	private val rainClassModel: RainClassModel = RainClassModel(application)
	private val accountManager = model.contextUtil.accountManager

	val accounts: StateFlow<List<StoredAccount>> = accountManager.observeAccounts()
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

	private val _personData = MutableStateFlow<JsonObject?>(null)
	val personData: StateFlow<JsonObject?> = _personData.asStateFlow()

	private val _rainClassUserInfo = MutableStateFlow<JsonObject?>(null)
	val rainClassUserInfo: StateFlow<JsonObject?> = _rainClassUserInfo.asStateFlow()

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					if (response.hasNonNull("data")) {
						if (code == PERSON_REQUEST) {
							_personData.value = response.getJsonObject("data")
						}
					}
				}
			}
		}

		viewModelScope.launch {
			rainClassModel.message.collect { [code, response] ->
				if (code == RAIN_CLASS_USER_REQUEST) {
					val errcode = response.getInteger("errcode")
					val data = response.getJsonObject("data")
					if ((errcode == 0 || response.containsKey("data")) && data != null) {
						_rainClassUserInfo.value = data
					}
				}
			}
		}

		fetchPersonData()
		fetchRainClassUserInfo()
	}

	fun fetchPersonData() {
		model.enqueue("client/api/client/person/get", "{}", PERSON_REQUEST)
	}

	fun fetchRainClassUserInfo() {
		val cm = CookieManager.getInstance(getApplication())
		val hasSession = !cm.get("www.yuketang.cn", "sessionid").isNullOrBlank() ||
			!cm.get("yuketang.cn", "sessionid").isNullOrBlank()
		if (!hasSession) {
			_rainClassUserInfo.value = null
			return
		}
		rainClassModel.enqueue("v/course_meta/user_info", RAIN_CLASS_USER_REQUEST)
	}

	fun logoutRainClass() {
		val cm = CookieManager.getInstance(getApplication())
		listOf("www.yuketang.cn", "yuketang.cn", "xuetangx.com", "examination.xuetangx.com").forEach {
			cm.clear(it)
		}
		_rainClassUserInfo.value = null
	}

	fun saveAccount(
		oldAccount: StoredAccount?,
		host: String,
		username: String,
		password: String,
	) {
		if (host == TargetHost.YU_KE_TANG) return
		viewModelScope.launch {
			if (oldAccount == null) {
				accountManager.setAccount(host, username, password, active = false)
			} else {
				val keepActive = oldAccount.isActive
				accountManager.setAccount(host, username, password, active = keepActive)
				if (oldAccount.isDisabled && !keepActive) {
					accountManager.setAccountDisabled(host, username, true)
				}
				if (oldAccount.domain != host || oldAccount.username != username) {
					accountManager.removeAccount(oldAccount.domain, oldAccount.username)
				}
			}
			if (host == TargetHost.SYSU && (oldAccount?.isActive != false)) {
				fetchPersonData()
			}
		}
	}

	fun activateAccount(account: StoredAccount) {
		viewModelScope.launch {
			accountManager.setActiveAccount(account.domain, account.username)
			if (account.domain == TargetHost.SYSU) {
				fetchPersonData()
			}
		}
	}

	fun setAccountDisabled(account: StoredAccount, disabled: Boolean) {
		viewModelScope.launch {
			accountManager.setAccountDisabled(account.domain, account.username, disabled)
		}
	}

	fun deleteAccount(account: StoredAccount) {
		viewModelScope.launch {
			accountManager.removeAccount(account.domain, account.username)
		}
	}

	override fun onCleared() {
		model.dispose()
		rainClassModel.dispose()
	}

	companion object {
		private const val PERSON_REQUEST = 0
		private const val RAIN_CLASS_USER_REQUEST = 1
	}
}