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
import com.miyuyan.sysuer.nav.CourseDetail
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionData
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
import java.util.regex.Pattern
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray

@OptIn(FlowPreview::class)
class CourseSelectedViewModel(application: Application) : AndroidViewModel(application) {
	private val model: JwxtModel = JwxtModel(application)
	private val _sections: SnapshotStateList<SectionData> = mutableStateListOf()
	val sections: SnapshotStateList<SectionData> = _sections
	private val _searchQuery = MutableStateFlow("")
	val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
	private val _navigationEvents = MutableSharedFlow<CourseDetail>()
	val navigationEvents: SharedFlow<CourseDetail> = _navigationEvents.asSharedFlow()
	private var page = 0
	private var total = -1
	private val queryGuard = LoadGuard<String>()
	private var activeQuery: String = ""

	fun updateSearchQuery(query: String) {
		_searchQuery.value = query
	}
	
	init {
		viewModelScope.launch {
			model.message.collect { [_, response] ->
			if (response.getInteger("code") == 200) {
				queryGuard.markLoaded(activeQuery)
				val data = response.getJsonObject("data")
				if (total == -1) total = data?.getInteger("total") ?: -1
				data?.getJsonArray("rows")?.forEach { rawItem ->
					val item = rawItem as? JsonObject ?: return@forEach
					val rows = mutableStateListOf<RowData>()
					val teachingTimePlace = item.getString("teachingTimePlace")
					if (teachingTimePlace.isNullOrEmpty()) {
						rows.add(RowData(application.getString(R.string.course_arrangement), application.getString(R.string.none)))
					}
					else {
						Pattern.compile(",").splitAsStream(teachingTimePlace).forEach { s ->
							rows.add(RowData(application.getString(R.string.course_arrangement), s.replace(";", "/")))
						}
					}
					rows.addAll(extractValue(application,
					                         item,
					                         intArrayOf(R.string.course_name,
					                                    R.string.course_category,
					                                    R.string.open_unit,
					                                    R.string.exam_time,
					                                    R.string.exam_mode,
					                                    R.string.credit,
					                                    R.string.teaching_class_id,
					                                    R.string.class_number,
					                                    R.string.class_name,
					                                    R.string.course_number),
					                         arrayOf("courseName", "courseCategoryName", "courseUnitName", "scheduleExamTime", "examFormName", "credit", "teachingClassId", "teachingClassNum", "teachingClassName", "courseNum")))
					_sections.add(SectionData(title = item.getString("courseName"),
					                          rows = rows,
					                          key = "course_${item.getString("teachingClassId")}_${item.getString("courseNum")}",
					                          footerMenus = mutableStateListOf(com.miyuyan.sysuer.view.MenuItem(title = application.getString(R.string.course_detail), onClick = {
						                          viewModelScope.launch {
							                          _navigationEvents.emit(CourseDetail(item.getString("teachingClassId").orEmpty(), item.getString("courseNum").orEmpty()))
						                          }
					                          }))))
				}
			} else {
				queryGuard.markFailed(activeQuery)
			}
		}
		}
		// 首屏立即拉取未筛选列表，后续输入变化等待 300ms 稳定后再筛选
		reFetchCourseList("")
		viewModelScope.launch {
			_searchQuery
				.drop(1)
				.debounce(300.milliseconds)
				.distinctUntilChanged()
				.collect { query -> reFetchCourseList(query) }
		}
	}
	
	fun fetchCourseList(courseName: String = activeQuery) {
		activeQuery = courseName
		model.enqueue("jwxt/choose-course-front-server/selectedCourse/list",
		                 "{\"pageNo\":${++page},\"pageSize\":10,\"total\":true,\"param\":{\"courseName\":\"$courseName\",\"successStatus\":\"1\",\"failureStatus\":\"0\",\"retiredClass\":\"0\",\"waitingScreen\":\"0\"}}",
		                 1)
	}
	
	fun reFetchCourseList(courseName: String = _searchQuery.value, force: Boolean = false) {
		if (!queryGuard.tryStart(courseName, force)) return
		activeQuery = courseName
		sections.clear()
		page = 0
		total = -1
		fetchCourseList(courseName)
	}
	
	fun hasMore(): Boolean = page * 10 < total
	override fun onCleared() {
		model.dispose()
	}
}