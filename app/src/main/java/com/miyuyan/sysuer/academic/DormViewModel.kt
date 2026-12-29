package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.model.XgxtModel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject

class DormViewModel(application: Application) : AndroidViewModel(application) {
	private val model: XgxtModel = XgxtModel(application)
	
	private val _dormInfo = MutableLiveData<JsonObject>()
	val dormInfo: MutableLiveData<JsonObject> = _dormInfo
	
	init {
		viewModelScope.launch {
			model.message.collect { [code, data] ->
				if (data.containsKey("code") && data.getInteger("code") == 200) {
					_dormInfo.value = data.getJsonObject("data")
				}
			}
		}
	}
	
	fun fetchDormInfo() {
		model.enqueue("ssgl/api/sm-ssgl/stu-info", 0)
	}
	
	override fun onCleared() {
		model.dispose()
	}
}