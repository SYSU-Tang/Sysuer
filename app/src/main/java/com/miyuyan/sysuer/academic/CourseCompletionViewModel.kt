package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.nav.CourseDetail
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.SectionData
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
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.hasNonNull
import com.miyuyan.sysuer.api.jsonObjects

@OptIn(FlowPreview::class)
class CourseCompletionViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	private val _creditHours = MutableStateFlow<List<JsonObject>>(emptyList())
	val creditHours: StateFlow<List<JsonObject>> = _creditHours.asStateFlow()
	private val _courseName = MutableStateFlow("")
	val courseName: StateFlow<String> = _courseName.asStateFlow()
	private val creditGuard = LoadGuard<Unit>()
	private val courseQueryGuard = LoadGuard<String>()
	private var activeCourseQuery = ""
	private val _courseList = mutableStateListOf<SectionData>()
	val courseList: SnapshotStateList<SectionData> = _courseList
	private val _navigationEvents = MutableSharedFlow<CourseDetail>()
	val navigationEvents: SharedFlow<CourseDetail> = _navigationEvents.asSharedFlow()
	private var page = 0
	private var total = -1

	private val _creditUiState = model.getUiState(0)
	val creditUiState = _creditUiState.asStateFlow()

	private val _courseUiState = model.getUiState(1)

	val courseUiState = _courseUiState.asStateFlow()

	fun updateCourseName(name: String) {
		_courseName.value = name
	}

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200 && response.hasNonNull("data")) {
					when (code) {
						0 -> {
							creditGuard.markLoaded(Unit)
							_creditUiState.value =
								if (response.getJsonArray("data").isNullOrEmpty()) UiState.Empty else {
									_creditHours.value = response.getJsonArray("data")
										?.jsonObjects().orEmpty()
									UiState.Content
								}
						}

						1 -> {
							courseQueryGuard.markLoaded(activeCourseQuery)
							val data = response.getJsonObject("data")
							if (total == -1) total = data?.getInteger("total") ?: -1
							if (total == 0) _courseUiState.value = UiState.Empty
							else {
								_courseUiState.value = UiState.Content
								data?.getJsonArray("rows")?.jsonObjects().orEmpty()
									.forEach { item ->
										_courseList.add(
												SectionData(
														title = item.getString("courseName"),
														key = "course__${item.getString("courseNumber")}",
														footerMenus = mutableStateListOf(
																MenuItem(application.getString(R.string.course_outline)) {
																	viewModelScope.launch {
																		_navigationEvents.emit(
																				CourseDetail(
																						courseNum = item.getString(
																								"courseNumber"
																						).orEmpty()
																				)
																		)
																	}
																},
														),
														rows = CommonUtil.extractValue(
																application, item, intArrayOf(
																R.string.academic_year_semester,
																R.string.course_number,
																R.string.course_name,
																R.string.course_category,
																R.string.credit,
																R.string.academic_year_semester,
																R.string.achievement_course_number,
																R.string.achievement_course_name,
																R.string.achievement_course_category,
																R.string.achievement_credit,
																R.string.is_passed,
																R.string.achievement_point
														), arrayOf(
																"acadYearSemester",
																"courseNumber",
																"courseName",
																"courseCategoryName",
																"credit",
																"achievementAcadYearSemester",
																"achievementCourseNumber",
																"achievementCourseName",
																"achievementCourseCategoryName",
																"achievementCredit",
																"ispassed",
																"achievementPoint"
														)
														)
												)
										)
									}
							}
						}
					}
				} else {
					when (code) {
						0 -> creditGuard.markFailed(Unit)
						1 -> courseQueryGuard.markFailed(activeCourseQuery)
					}
				}
			}
		}
		// 首屏立即拉取未筛选列表，后续输入变化等待 300ms 稳定后再筛选
		refetchCourseList("")
		viewModelScope.launch {
			_courseName
				.drop(1)
				.debounce(300.milliseconds)
				.distinctUntilChanged()
				.collect { query -> refetchCourseList(query) }
		}
	}

	fun fetchCreditHours(force: Boolean = false) {
		if (!creditGuard.tryStart(Unit, force)) return
		_creditUiState.value = UiState.Loading
		model.enqueue(
				"jwxt/gradua-degree/graduatemsg/studentsGraduationExamination/creditHoursStu?cultureTypeCode=01",
				"",
				0
		)
	}

	fun fetchCourseList(courseName: String = activeCourseQuery, force: Boolean = false) {
		if (page == 0 && !courseQueryGuard.tryStart(courseName, force)) return
		activeCourseQuery = courseName
		_courseUiState.value = if (page == 0) UiState.Loading
		else UiState.LoadMore
		model.enqueue(
				"jwxt/gradua-degree/graduatemsg/studentsGraduationExamination/studentCourse",
				"""{"pageNo":${++page},"pageSize":10,"total":true,"param":{"cultureTypeCode":"01","courseName":"$courseName"}}""",
				1
		)
	}

	fun refetchCourseList(courseName: String = _courseName.value, force: Boolean = false) {
		if (!courseQueryGuard.tryStart(courseName, force)) return
		_courseList.clear()
		page = 0
		total = -1
		activeCourseQuery = courseName
		_courseUiState.value = UiState.Loading
		model.enqueue(
				"jwxt/gradua-degree/graduatemsg/studentsGraduationExamination/studentCourse",
				"""{"pageNo":${++page},"pageSize":10,"total":true,"param":{"cultureTypeCode":"01","courseName":"$courseName"}}""",
				1
		)
	}

	fun hasMore(): Boolean = page * 10 < total
	override fun onCleared() {
		model.dispose()
	}
}