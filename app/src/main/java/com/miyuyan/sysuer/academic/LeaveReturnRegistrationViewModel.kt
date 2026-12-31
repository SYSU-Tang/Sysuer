package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.model.XgxtModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

class LeaveReturnRegistrationViewModel(application: Application) : AndroidViewModel(application) {
	private val model: XgxtModel = XgxtModel(application)

	private val _years = MutableStateFlow<List<JsonObject>>(emptyList())
	val years = _years.asStateFlow()

	private val _selectedYear = MutableStateFlow<String?>(null)
	val selectedYear = _selectedYear.asStateFlow()

	private val _workList = MutableStateFlow<List<JsonObject>>(emptyList())
	val workList = _workList.asStateFlow()

	private val _uiState = MutableStateFlow(UiState.Loading)
	val uiState = _uiState.asStateFlow()

	private val _isRefreshing = MutableStateFlow(false)
	val isRefreshing = _isRefreshing.asStateFlow()

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					when (code) {
						0 -> {
							response.getJsonArray("data")?.let { array ->
								val list = array.jsonObjects()
								_years.value = list
								list.firstOrNull()?.getString("value")?.let { firstYear ->
									if (_selectedYear.value == null) {
										selectYear(firstYear)
									}
								}
							}
						}

						1 -> {
							_isRefreshing.value = false
							response.getJsonArray("data")?.let { array ->
								_workList.value = array.jsonObjects()
								_uiState.value = UiState.Content
							}
						}
					}
				} else if (code == 1) {
					_isRefreshing.value = false
				}
			}
		}
		fetchYears()
	}

	fun selectYear(yearStr: String) {
		_selectedYear.value = yearStr
		_uiState.value = UiState.Loading
		model.enqueue("jjrlfx/api/sm-jjrlfx/student/work-list?blxn=$yearStr", 1)
	}

	fun refresh() {
		val yearStr = _selectedYear.value
		if (yearStr.isNullOrEmpty()) {
			_isRefreshing.value = true
			fetchYears()
			return
		}
		_isRefreshing.value = true
		model.enqueue("jjrlfx/api/sm-jjrlfx/student/work-list?blxn=$yearStr", 1)
	}

	fun fetchYears() {
		model.enqueue("jjrlfx/api/sm-jjrlfx/student/school-year", 0)
	}

	companion object {
		@Volatile
		private var needsRefresh: Boolean = false

		fun markNeedsRefresh() {
			needsRefresh = true
		}

		fun consumeNeedsRefresh(): Boolean {
			if (!needsRefresh) return false
			needsRefresh = false
			return true
		}
	}
}
