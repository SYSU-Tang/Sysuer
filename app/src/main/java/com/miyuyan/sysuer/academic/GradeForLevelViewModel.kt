package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

class GradeForLevelViewModel(application: Application) : AndroidViewModel(application) {
	private val model: JwxtModel = JwxtModel(application)
	private val _sections = mutableStateListOf<SectionData>()
	val sections: SnapshotStateList<SectionData> = _sections
	private val _trainTypeOptions = mutableStateListOf<JsonObject>()
	val trainTypeOptions: SnapshotStateList<JsonObject> = _trainTypeOptions
	private val _yearOptions = mutableStateListOf<JsonObject>()
	val yearOptions: SnapshotStateList<JsonObject> = _yearOptions
	private val _courseTypeOptions = mutableStateListOf<JsonObject>()
	val courseTypeOptions: SnapshotStateList<JsonObject> = _courseTypeOptions
	var trainType: String? = null
	var year: String? = null
	var courseType: String? = null
	var courseName: String? = null
	var courseNumber: String? = null
	var minGrade: String? = null
	private var page = 1
	private var total = -1

	var uiState = model.getUiState(3)

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) {
					when (code) {
						0 -> _trainTypeOptions.addAll(
								response.getJsonArray("data")?.jsonObjects().orEmpty()
						)

						1 -> _yearOptions.addAll(
								response.getJsonArray("data")?.jsonObjects().orEmpty()
						)

						2 -> _courseTypeOptions.addAll(
								response.getJsonArray("data")?.jsonObjects().orEmpty()
						)

						3 -> {
							if (total == -1) total =
								response.getJsonObject("data")?.getInteger("total") ?: 0
							if (total == 0) uiState.value = UiState.Empty else uiState.value =
								UiState.Content
							response.getJsonObject("data")?.getJsonArray("rows")?.forEach { rawItem ->
								val item = rawItem as? JsonObject ?: return@forEach
								sections.add(
										SectionData(
												title = item.getString("courseName"),
												rows = extractValue(
														application, item, intArrayOf(
														R.string.gpa,
														R.string.class_number,
														R.string.course_category,
														R.string.course_id,
														R.string.course_name,
														R.string.course_number,
														R.string.credit,
														R.string.exam_nature,
														R.string.level,
														R.string.grade,
														R.string.department,
														R.string.semester,
														R.string.total_hours,
														R.string.training_category,
														R.string.total_achievement
												), arrayOf(
														"achievementPoint",
														"classesNum",
														"courseCategoryName",
														"courseId",
														"courseName",
														"courseNum",
														"credit",
														"examNatureName",
														"finalAchievementStr",
														"grade",
														"openClassUnitName",
														"schoolSemester",
														"sumHours",
														"trainingCategoryName",
														"totalAchievement"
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
	}

	fun fetchOptions() {
		model.enqueue("jwxt/base-info/codedata/findcodedataNames?datableNumber=97", 0)
		model.enqueue("jwxt/base-info/acadyearterm/findAcadyeartermNamesBox", 1)
		model.enqueue("jwxt/base-info/base-category/SfqyBox", 2)
	}

	fun fetchGrade() {
		uiState.value = if (page == 1) UiState.Loading else UiState.LoadMore
		model.enqueue(
				"jwxt/achievement-manage/achievement/selfPageList",
				"{\"pageNo\":${page++},\"pageSize\":10,\"total\":true,\"param\":$args}",
				3
		)
	}

	fun reFetchGrade() {
		sections.clear()
		page = 1
		total = -1
		fetchGrade()
	}

	fun fetchMoreGrade() {
		if (hasMore()) {
			fetchGrade()
		}
	}

	fun hasMore(): Boolean = (page - 1) * 10 < total
	private val args: JsonObject
		get() = buildJsonObject {
			if (!trainType.isNullOrEmpty()) put("categoryCode", trainType)
			if (!year.isNullOrEmpty()) put("schoolSemester", year)
			if (!courseType.isNullOrEmpty()) put("courseTypeCode", courseType)
			if (!courseName.isNullOrEmpty()) put("courseName", courseName)
			if (!courseNumber.isNullOrEmpty()) put("courseNum", courseNumber)
			if (!minGrade.isNullOrEmpty() && minGrade?.isDigitsOnly() == true) {
				put("finalAchievement", minGrade?.toInt())
			}
		}

	override fun onCleared() {
		model.dispose()
	}
}