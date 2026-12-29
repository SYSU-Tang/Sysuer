package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

@OptIn(FlowPreview::class)
class AcademyNotificationViewModel(application: Application) : AndroidViewModel(application) {
	private val model: JwxtModel = JwxtModel(application)

	private val _academicNotices = MutableStateFlow<List<JsonObject>>(emptyList())
	val academicNotices: StateFlow<List<JsonObject>> = _academicNotices

	private val _schoolNotices = MutableStateFlow<List<JsonObject>>(emptyList())
	val schoolNotices: StateFlow<List<JsonObject>> = _schoolNotices

	private val _academicQuery = MutableStateFlow("")
	val academicQuery: StateFlow<String> = _academicQuery.asStateFlow()

	private val _schoolQuery = MutableStateFlow("")
	val schoolQuery: StateFlow<String> = _schoolQuery.asStateFlow()

	private val _noticeContent = MutableSharedFlow<String?>(extraBufferCapacity = 1)
	val noticeContent: SharedFlow<String?> = _noticeContent.asSharedFlow()

	private val _academicNoticesUiState = model.getUiState(0)
	val academicNoticesUiState: StateFlow<UiState> = _academicNoticesUiState.asStateFlow()
	private val _schoolNoticesUiState = model.getUiState(1)
	val schoolNoticesUiState: StateFlow<UiState> = _schoolNoticesUiState.asStateFlow()

	private val academicGuard = LoadGuard<String>()
	private val schoolGuard = LoadGuard<String>()
	private var pendingAcademicQuery = ""
	private var pendingSchoolQuery = ""

	fun updateAcademicQuery(query: String) {
		_academicQuery.value = query
	}

	fun updateSchoolQuery(query: String) {
		_schoolQuery.value = query
	}

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					when (code) {
						0 -> {
							academicGuard.markLoaded(pendingAcademicQuery)
							val list = response.getJsonObject("data")?.getJsonArray("list") ?: JsonArray(emptyList())
							_academicNoticesUiState.value =
								if (list.isEmpty()) UiState.Empty else UiState.Content
							_academicNotices.tryEmit(list.jsonObjects())
						}

						1 -> {
							schoolGuard.markLoaded(pendingSchoolQuery)
							val list = response.getJsonObject("data")?.getJsonArray("list") ?: JsonArray(emptyList())
							_schoolNoticesUiState.value =
								if (list.isEmpty()) UiState.Empty else UiState.Content
							_schoolNotices.tryEmit(list.jsonObjects())
						}

						2 -> {
							val data = response.getString("data")
							_noticeContent.tryEmit(data)
						}
					}
				} else {
					when (code) {
						0 -> academicGuard.markFailed(pendingAcademicQuery)
						1 -> schoolGuard.markFailed(pendingSchoolQuery)
					}
				}
			}
		}
		// 首屏立即拉取未筛选列表，后续输入变化等待 300ms 稳定后再筛选
		fetchAcademicNotice("")
		fetchSchoolNotice("")
		viewModelScope.launch {
			_academicQuery
				.drop(1)
				.debounce(300.milliseconds)
				.distinctUntilChanged()
				.collect { query -> fetchAcademicNotice(query) }
		}
		viewModelScope.launch {
			_schoolQuery
				.drop(1)
				.debounce(300.milliseconds)
				.distinctUntilChanged()
				.collect { query -> fetchSchoolNotice(query) }
		}
	}

	fun fetchAcademicNotice(keyword: String = _academicQuery.value, force: Boolean = false) {
		if (!academicGuard.tryStart(keyword, force)) return
		pendingAcademicQuery = keyword
		_academicNoticesUiState.value = UiState.Loading
		model.enqueue(
				"jwxt/system-manage/info-delivery?column=01&deliveryObject=02&status=1&resourceCode=jwgld&title=$keyword",
				0
		)
	}

	fun fetchSchoolNotice(keyword: String = _schoolQuery.value, force: Boolean = false) {
		if (!schoolGuard.tryStart(keyword, force)) return
		pendingSchoolQuery = keyword
		_schoolNoticesUiState.value = UiState.Loading
		model.enqueue(
				"jwxt/system-manage/info-delivery?column=02&deliveryObject=02&status=1&resourceCode=jwgld&title=$keyword",
				1
		)
	}

	fun fetchContent(id: String) {
		model.enqueue("jwxt/system-manage/info-delivery/noticeId?id=$id", 2)
	}

	override fun onCleared() {
		model.dispose()
	}
}
