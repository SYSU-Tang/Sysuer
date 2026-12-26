package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExamViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	val termList: MutableStateFlow<JSONArray?> = MutableStateFlow(null)
	val examWeekList: MutableStateFlow<JSONArray?> = MutableStateFlow(null)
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
							termList.value = response.getJSONArray("data")
						}

						2 -> {
							termGuard.markLoaded(Unit)
							term.value =
								response.getJSONObject("data").getString("acadYearSemester")
						}

						3 -> {
							pendingExamWeekTerm?.let { examWeekGuard.markLoaded(it) }
							examWeekList.value = response.getJSONArray("data")
							val finalExamWeek = response.getJSONArray("data")
								.firstOrNull { (it as JSONObject).getString("examWeekName") == "18-19周期末考" } as? JSONObject
							examWeekId.value = finalExamWeek?.getString("examWeekId")
							examWeek.value = finalExamWeek?.getString("examWeekName")
						}

						4 -> {
							pendingResultKey?.let { resultGuard.markLoaded(it) }
							_sections.clear()
							if (response.getJSONArray("data").isEmpty()) _uiState.value =
								UiState.Empty else response.getJSONArray("data")
								?.forEach { a: Any? ->
									val timeTable = (a as JSONObject).getJSONObject("timetable")
									if (timeTable.isEmpty()) _uiState.value = UiState.Empty
									else _uiState.value = UiState.Content
									timeTable.keys.sorted().forEach {
										timeTable[it]?.let { item ->
											(item as JSONArray).forEach { o: Any? ->
												_sections.add(
													SectionData(
														(o as JSONObject).getString("examSubjectName"),
														rows = extractValue(
															application, o, intArrayOf(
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
								}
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
		val data = JSONObject()
		_uiState.value = UiState.Loading
		if (term.value != null) data["acadYear"] = term.value
		if (examWeekId.value != null) data["examWeekName"] = examWeekId.value
		model.enqueue("jwxt/examination-manage/classroomResource/queryStuEaxmInfo", "$data", 4)
	}
}
