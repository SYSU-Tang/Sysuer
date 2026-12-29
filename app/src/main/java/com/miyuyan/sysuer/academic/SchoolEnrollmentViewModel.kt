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
import com.miyuyan.sysuer.api.jsonObjects

class SchoolEnrollmentViewModel(application: Application) : AndroidViewModel(application) {
	private val model: JwxtModel = JwxtModel(application)
	private val _basicInfo = MutableLiveData<JsonObject?>()
	val basicInfo: LiveData<JsonObject?> = _basicInfo
	private val _familyList = MutableLiveData<List<JsonObject>>(emptyList())
	val familyList: LiveData<List<JsonObject>> = _familyList
	private val _experienceList = MutableLiveData<List<JsonObject>>(emptyList())
	val experienceList: LiveData<List<JsonObject>> = _experienceList
	private val _exchangeList = MutableLiveData<List<JsonObject>>(emptyList())
	val exchangeList: LiveData<List<JsonObject>> = _exchangeList
	private val _changeList = MutableLiveData<List<JsonObject>>(emptyList())
	val changeList: LiveData<List<JsonObject>> = _changeList
	private val _minorList = MutableLiveData<List<JsonObject>>(emptyList())
	val minorList: LiveData<List<JsonObject>> = _minorList
	private val _registerList = MutableLiveData<List<JsonObject>>(emptyList())
	val registerList: LiveData<List<JsonObject>> = _registerList
	private val _punishList = MutableLiveData<List<JsonObject>>(emptyList())
	val punishList: LiveData<List<JsonObject>> = _punishList
	private val pages = IntArray(8)
	private val totals = IntArray(8)

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					val data = response.getJsonObject("data") ?: return@collect
					when (code) {
						0 -> {
							_basicInfo.value = data
							fetchFamily()
						}

						1 -> appendRows(data, _familyList, 1)
						2 -> appendRows(data, _experienceList, 2)
						3 -> appendRows(data, _exchangeList, 3)
						4 -> appendRows(data, _changeList, 4)
						5 -> appendRows(data, _minorList, 5)
						6 -> appendRows(data, _registerList, 6)
						7 -> appendRows(data, _punishList, 7)
					}
				}
			}
		}
	}

	private fun appendRows(
		data: JsonObject,
		liveData: MutableLiveData<List<JsonObject>>,
		tab: Int,
	) {
		totals[tab] = data.getInteger("total") ?: 0
		val newRows = data.getJsonArray("rows")?.jsonObjects().orEmpty()
		liveData.value = liveData.value?.plus(newRows)
		if ((liveData.value?.size ?: 0) < totals[tab]) fetchTab(tab)
		else if (tab < 7) fetchTab(tab + 1)
	}

	fun fetchBasicInfo() {
		model.enqueue("jwxt/student-status/countrystu/studentRollView", 0)
	}

	fun fetchFamily() {
		fetchPaginated("jwxt/student-status/stuFamily/showStudentFamily", 1)
	}

	fun fetchExperience() {
		fetchPaginated("jwxt/student-status/stuExperience/showStudentExperience", 2)
	}

	fun fetchExchange() {
		fetchPaginated("jwxt/student-status/abroadInformation/myStulistInformation", 3)
	}

	fun fetchChange() {
		fetchPaginated("jwxt/student-status-move/moveStuAgg/showStuChangeRoll", 4)
	}

	fun fetchMinor() {
		fetchPaginated("jwxt/minor-status/minDouDegMajRoll/queryMinDouDegMajRoll", 5)
	}

	fun fetchRegister() {
		fetchPaginated("jwxt/reports-register/stuRegistration/getSelfRegisterList", 6)
	}

	fun fetchPunish() {
		fetchPaginated("jwxt/student-status/stuRewPunish/showMyStudentRewPunish", 7)
	}

	private fun fetchPaginated(url: String, code: Int) {
		model.enqueue(
				url,
				"{\"pageNo\":${++pages[code]},\"pageSize\":10,\"total\":true,\"param\":{}}",
				code
		)
	}

	private fun fetchTab(tab: Int) {
		when (tab) {
			1 -> fetchFamily()
			2 -> fetchExperience()
			3 -> fetchExchange()
			4 -> fetchChange()
			5 -> fetchMinor()
			6 -> fetchRegister()
			7 -> fetchPunish()
		}
	}

	override fun onCleared() {
		model.dispose()
	}
}