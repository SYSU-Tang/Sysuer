package com.miyuyan.sysuer.extra

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.model.PayModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.hasNonNull

class PrivacyViewModel(application: Application) : AndroidViewModel(application) {
	val model: PayModel = PayModel(application)

	private val _netId = MutableStateFlow("")
	val netId: StateFlow<String> = _netId.asStateFlow()

	private val _password = MutableStateFlow("")
	val password: StateFlow<String> = _password.asStateFlow()

	private val _personData = MutableStateFlow<JsonObject?>(null)
	val personData: StateFlow<JsonObject?> = _personData.asStateFlow()

	init {
		viewModelScope.launch {
			val [id, pwd] = model.contextUtil.accountManager.getActiveAccount(TargetHost.SYSU)
			_netId.value = id
			_password.value = pwd
		}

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

		fetchPersonData()
	}

	fun fetchPersonData() {
		model.enqueue("client/api/client/person/get", "{}", PERSON_REQUEST)
	}

	override fun onCleared() {
		model.dispose()
	}

	companion object {
		private const val PERSON_REQUEST = 0
	}
}