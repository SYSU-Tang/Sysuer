package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.api.TargetUrl
import com.miyuyan.sysuer.model.LmsModel
import com.miyuyan.sysuer.view.RecyclerStateViewModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

/** 一条作业日程：所属课程弹窗名 + 事件详情 */
data class HomeworkItem(val course: String, val event: JsonObject)

/**
 * 学习平台作业：拉取 Moodle 近期日程并按事件逐条展示，登录失效时重新登录后自动重试
 */
class HomeworkViewModel(application: Application) : AndroidViewModel(application),
	RecyclerStateViewModel {
	private val model = LmsModel(application)

	val items = mutableStateListOf<HomeworkItem>()

	private val _uiState = model.getUiState(LmsModel.EVENTS_REQUEST)
	override val uiState: StateFlow<UiState> = _uiState.asStateFlow()

	private val _isRefreshing = MutableStateFlow(false)
	val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

	private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 16)
	val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (code != LmsModel.EVENTS_REQUEST) return@collect
				val refreshed = mutableListOf<HomeworkItem>()
				var hasError = false
				response.getJsonArray("data")?.jsonObjects()?.forEach { item ->
					if (item.getBoolean("error") == true) {
						hasError = true
						_snackbarMessage.tryEmit(
								item.getJsonObject("exception")?.getString("message") ?: ""
						)
					} else {
						item.getJsonObject("data")?.getJsonArray("events")
							?.jsonObjects()?.forEach { event ->
								refreshed.add(HomeworkItem(event.getString("popupname") ?: "", event))
							}
					}
				}
				if (!hasError || refreshed.isNotEmpty()) {
					items.clear()
					items.addAll(refreshed)
				}
				_isRefreshing.value = false
				_uiState.value = if (items.isEmpty()) {
					if (hasError) UiState.Error else UiState.Empty
				} else UiState.Content
				if (hasError) {
					model.contextUtil.login(TargetUrl.LMS) {
						model.getUpcomingEvents()
					}
				}
			}
		}
	}

	fun fetch() {
		if (_uiState.value == UiState.Loading) return
		if (items.isEmpty()) _uiState.value = UiState.Loading
		model.getUpcomingEvents()
	}

	fun refresh() {
		if (_isRefreshing.value) return
		_isRefreshing.value = true
		model.getUpcomingEvents()
	}

	override fun retry() {
		fetch()
	}
}
