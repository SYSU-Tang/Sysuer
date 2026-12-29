package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.model.XgxtModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

class PersonalInformationViewModel(application: Application) : AndroidViewModel(application) {
	private val model: XgxtModel = XgxtModel(application)

	private val _infoList = MutableLiveData<List<JsonObject>>(emptyList())
	val infoList: LiveData<List<JsonObject>> = _infoList

	init {
		viewModelScope.launch {
			model.message.collect { [_, response] ->
				if (response.containsKey("code") && response.getInteger("code") == 200) {
					_infoList.value = response.getJsonArray("data")?.jsonObjects().orEmpty()
				}
			}
		}
	}

	fun fetchPersonalInfo() {
		model.enqueue("xsxx/api/sm-xsxx/info/student/view", 0)
	}

	override fun onCleared() {
		model.dispose()
	}
}