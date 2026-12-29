package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.model.JwxtModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

class PersonalTrainingProgramViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	private val _basicInfo = MutableLiveData<JsonObject?>()
	val basicInfo: LiveData<JsonObject?> = _basicInfo
	private val _courseTable = MutableLiveData<JsonObject?>()
	val courseTable: LiveData<JsonObject?> = _courseTable
	private val _creditList = MutableLiveData<List<JsonObject>>(emptyList())
	val creditList: LiveData<List<JsonObject>> = _creditList
	var programId: String? by mutableStateOf(null)
	
	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					when (code) {
						0 -> {
							val data = response.getJsonArray("data")?.getJsonObject(0)
							programId = data?.getString("TEACHPLANNUMBER") ?: ""
						}
						1 -> _courseTable.value = response.getJsonObject("data")
						2 -> {
							_basicInfo.value = response.getJsonObject("data")
							fetchCredit()
						}
						3 -> {
							_creditList.value = response.getJsonArray("data")?.jsonObjects().orEmpty()
							fetchCourseTable()
						}
					}
				}
			}
		}
	}
	
	fun fetchMyProgram() {
		model.enqueue("jwxt/training-programe/training-programe/undergradute/student/personalMainProgram", 0)
	}
	
	fun fetchBasicInfo() {
		model.enqueue("jwxt/training-programe/trainingBasicInfo/getBasicInformation?id=$programId", 2)
	}
	
	private fun fetchCourseTable() {
		model.enqueue("jwxt/training-programe/schemeSubmitAgg/getTableByProgramId?programId=$programId", 1)
	}
	
	private fun fetchCredit() {
		model.enqueue("jwxt/training-programe/trainingReqGraduate/showReqGraduateCreits?grade&cultivateId=$programId&cultivateCategoryId=01", 3)
	}
	
	override fun onCleared() {
		model.dispose()
	}
}