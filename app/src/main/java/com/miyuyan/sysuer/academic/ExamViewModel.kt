package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray

class ExamViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	val termList: MutableStateFlow<JsonArray?> = MutableStateFlow(null)
	val examWeekList: MutableStateFlow<JsonArray?> = MutableStateFlow(null)
	val term: MutableStateFlow<String?> = MutableStateFlow(null)
	val examWeek: MutableStateFlow<String?> = MutableStateFlow(null)
	val examWeekId: MutableStateFlow<String?> = MutableStateFlow(null)
	private val _sections = mutableStateListOf<SectionData>()
	val sections: SnapshotStateList<SectionData> = _sections
	private val _uiState: MutableStateFlow<UiState> = model.getUiState(4)
	val uiState = _uiState.asStateFlow()
	private val termsGuard = LoadGuard<Unit>()
	private val termGuard = LoadGuard<Unit>()
	private val examWeekGuard = LoadGuard<String>()
	private val resultGuard = LoadGuard<Pair<String?, String?>>()
	private var pendingExamWeekTerm: String? = null
	private var pendingResultKey: Pair<String?, String?>? = null

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					when (code) {
						1 -> {
							termsGuard.markLoaded(Unit)
							termList.value = response.getJsonArray("data")
						}

						2 -> {
							termGuard.markLoaded(Unit)
							term.value =
								response.getJsonObject("data")?.getString("acadYearSemester")
						}

						3 -> {
							pendingExamWeekTerm?.let { examWeekGuard.markLoaded(it) }
							examWeekList.value = response.getJsonArray("data")
							val finalExamWeek = response.getJsonArray("data")
								?.firstOrNull { (it as? JsonObject)?.getString("examWeekName") == "18-19周期末考" } as? JsonObject
							examWeekId.value = finalExamWeek?.getString("examWeekId")
							examWeek.value = finalExamWeek?.getString("examWeekName")
						}

						4 -> {
							pendingResultKey?.let { resultGuard.markLoaded(it) }
							_sections.clear()
							response.getJsonArray("data")?.forEach { a ->
								val timeTable = (a as? JsonObject)?.getJsonObject("timetable")
									?: return@forEach
								timeTable.keys.sorted().forEach { key ->
									timeTable.getJsonArray(key)?.forEach { o ->
										val obj = o as? JsonObject ?: return@forEach
										_sections.add(
											SectionData(
												obj.getString("examSubjectName"),
												rows = extractValue(
													application, obj, intArrayOf(
														R.string.subject,
														R.string.exam_classroom,
														R.string.duration,
														R.string.date,
														R.string.year
													), arrayOf(
														"examSubjectName",
														"classroomNumber",
														"durationTime",
														"examDate",
														"acadYear"
													)
												)
											)
										)
									}
								}
							}
							_uiState.value =
								if (_sections.isEmpty()) UiState.Empty else UiState.Content
						}
					}
				} else {
					when (code) {
						1 -> termsGuard.markFailed(Unit)
						2 -> termGuard.markFailed(Unit)
						3 -> pendingExamWeekTerm?.let { examWeekGuard.markFailed(it) }
						4 -> pendingResultKey?.let { resultGuard.markFailed(it) }
					}
					_uiState.value = UiState.Error
				}
			}

		}
	}

	fun getTerms(force: Boolean = false) {
		if (!termsGuard.tryStart(Unit, force)) return
		model.enqueue("jwxt/base-info/acadyearterm/findAcadyeartermNamesBox", 1)
	}

	fun getTerm(force: Boolean = false) {
		if (!termGuard.tryStart(Unit, force)) return
		model.enqueue("jwxt/base-info/acadyearterm/showNewAcadlist", 2)
	}

	fun getExamWeek(term: String?, force: Boolean = false) {
		if (term.isNullOrEmpty()) return
		if (!examWeekGuard.tryStart(term, force)) return
		pendingExamWeekTerm = term
		model.enqueue(
			"jwxt/schedule/agg/commonScheduleExamTime/queryExamWeekName?yearTerm=$term", 3
		)
	}

	fun getResult(force: Boolean = false) {
		val key = term.value to examWeekId.value
		if (key.first == null || key.second == null) return
		if (!resultGuard.tryStart(key, force)) return
		pendingResultKey = key
		val data = buildJsonObject {
			if (term.value != null) put("acadYear", term.value)
			if (examWeekId.value != null) put("examWeekName", examWeekId.value)
		}
		_uiState.value = UiState.Loading
		model.enqueue("jwxt/examination-manage/classroomResource/queryStuEaxmInfo", "$data", 4)
	}
}
