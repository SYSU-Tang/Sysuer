package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.model.JwxtModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.hasNonNull
import com.miyuyan.sysuer.api.jsonObjects

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {
	private val model: JwxtModel = JwxtModel(application)

	private val _registerInfo = MutableLiveData<JsonObject?>()
	val registerInfo: LiveData<JsonObject?> = _registerInfo

	private val _payList = MutableLiveData<List<JsonObject>>(emptyList())
	val payList: LiveData<List<JsonObject>> = _payList

	private val _historyList = MutableLiveData<List<JsonObject>>(emptyList())
	val historyList: LiveData<List<JsonObject>> = _historyList

	private var historyPage = 0
	private var historyTotal = 0

	private var currentYear = "2025"

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200 && response.hasNonNull("data")) {
					when (code) {
						0 -> _registerInfo.value = response.getJsonObject("data")
						1 -> _payList.value = response.getJsonArray("data")?.jsonObjects().orEmpty()
						2 -> {
							val data = response.getJsonObject("data")
							historyTotal = data?.getInteger("total") ?: 0
							val newRows = data?.getJsonArray("rows")?.jsonObjects().orEmpty()
							_historyList.value = _historyList.value?.plus(newRows)
						}
					}
				}
			}
		}
	}

	fun fetchRegisterInfo() {
		model.enqueue("jwxt/reports-register/stuRegistration/getSelfRegisterInfo", 0)
	}

	fun fetchPayInfo(year: String = currentYear) {
		currentYear = year
		model.enqueue("jwxt/reports-register/stuRegistration/getSelfPayInfoDetail?acadYear=$year", 1)
	}

	fun fetchHistoryNextPage() {
		model.enqueue("jwxt/reports-register/stuRegistration/getSelfRegisterList",
			"{\"pageNo\":${++historyPage},\"pageSize\":10,\"total\":true,\"param\":{}}", 2)
	}

	fun hasMoreHistory(): Boolean = (_historyList.value?.size ?: 0) < historyTotal

	override fun onCleared() {
		model.dispose()
	}
}