package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionData
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray

class GradeViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	val scores = mutableStateListOf<JsonObject>()
	val sections = mutableStateListOf<SectionData>()

	var trainType: String? by mutableStateOf(null)
	var trainTypeName: String by mutableStateOf("")
	var year: String? by mutableStateOf(null)
	var yearName: String by mutableStateOf("")
	var termIndex: Int by mutableIntStateOf(0)

	val trainTypes = mutableStateListOf<JsonObject>()
	val years = mutableStateListOf<JsonObject>()
	val terms = application.resources.getStringArray(R.array.terms)
	var isRefreshing by mutableStateOf(false)
		private set

	private var isFetchingGrade = false
	private var gradeManager = GradeManager()

	inner class GradeManager {
		var classNumber: String? = null
		var grade: Int = -1
		var position: Int = -1
		var maxGrade: Int = -1

		fun getGrade(classNumber: String, pos: Int, maxGrade: Int) {
			this.classNumber = classNumber
			this.grade = maxGrade
			isFetchingGrade = true
			if (this.maxGrade < 0) this.maxGrade = maxGrade
			if (position < 0) position = pos
			model.enqueue(
				"jwxt/gradua-degree/graduatemsg/studentsGraduationExamination/studentCourse",
				"{\"pageNo\":1,\"pageSize\":10,\"total\":true,\"param\":{\"achievementCourseNumber\":\"$classNumber\",\"beforeAchievementPoint\":\"$maxGrade\",\"afterAchievementPoint\":\"$maxGrade\",\"cultureTypeCode\":\"01\"}}",
				5
			)
		}

		fun getGrade() {
			if (maxGrade - grade < 60) getGrade(classNumber!!, position, --grade)
			else isFetchingGrade = false
		}

		fun setGrade() {
			if (position in scores.indices) {
				scores[position] = scores[position].withPut("originalScore", "$grade")
			}
			model.contextUtil.toast("$grade")
			grade = -1
			position = -1
			maxGrade = -1
			classNumber = ""
			isFetchingGrade = false
		}
	}

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
			if (response.getInteger("code") == 200) {
				when (code) {
					1 -> {
						isRefreshing = false
						scores.clear()
						response.getJsonArray("data")?.forEach { (it as? JsonObject)?.let { obj -> scores.add(obj) } }
					}

					2 -> {
						val pull = response.getJsonObject("data") ?: return@collect
						val type = pull.getJsonArray("selectTrainType")
						trainTypes.clear()
						type?.forEach { (it as? JsonObject)?.let { obj -> trainTypes.add(obj) } }

						if (trainTypes.isNotEmpty()) {
							trainTypeName = trainTypes[0].getString("dataName").orEmpty()
							trainType = trainTypes[0].getString("dataNumber")
						}

						years.clear()
						val selectYearPull = pull.getJsonArray("selectYearPull")
						if (selectYearPull != null) {
							selectYearPull.forEach { (it as? JsonObject)?.let { obj -> years.add(obj) } }
						}
						fetchNow()
					}

					3 -> {
						val pull = response.getJsonObject("data") ?: return@collect
						year = pull.getString("acadYear")
						yearName = pull.getString("acadYear").orEmpty()
						termIndex = pull.getInteger("acadSemester") ?: 0
						fetchScore()
					}

					4 -> {
						val pull = response.getJsonObject("data") ?: return@collect
						val compulsorySelectTotal =
							pull.getJsonArray("compulsorySelectTotal")?.getJsonObject(0)
						val totalRank = compulsorySelectTotal?.getString("rank").orEmpty()
						val totalPoint = compulsorySelectTotal?.getString("vegPoint").orEmpty()
						val totalCredit = compulsorySelectTotal?.getString("totalCredit").orEmpty()
						var rank = ""
						var point = ""
						val compulsorySelectList = pull.getJsonArray("compulsorySelectList")
						if (!compulsorySelectList.isNullOrEmpty()) {
							rank = compulsorySelectList.getJsonObject(0)?.getString("rank").orEmpty()
							point = compulsorySelectList.getJsonObject(0)?.getString("vegPoint").orEmpty()
						}
						val total = pull.getString("stuTotal").orEmpty()
						sections.clear()

						fun createRows(
							names: IntArray,
							values: List<String?>
						): SnapshotStateList<RowData> {
							val rows = mutableStateListOf<RowData>()
							names.forEachIndexed { index, nameRes ->
								rows.add(
									RowData(
										application.getString(nameRes),
										values.getOrNull(index) ?: ""
									)
								)
							}
							return rows
						}

						sections.add(
							SectionData(
								title = application.getString(R.string.total_year),
								rows = createRows(
									intArrayOf(
										R.string.total_rank,
										R.string.total_credit,
										R.string.total_point
									),
									listOf(
										"$totalRank/$total=${(totalRank.toFloatOrNull() ?: 0f) / (total.toFloatOrNull() ?: 1f)}",
										totalCredit,
										totalPoint
									)
								)
							)
						)
						sections.add(
							SectionData(
								title = terms[termIndex],
								rows = createRows(
									intArrayOf(R.string.current_rank, R.string.current_point),
									listOf(
										"$rank/$total${if (rank.isNotEmpty()) "(=${(rank.toFloatOrNull() ?: 0f) / (total.toFloatOrNull() ?: 1f)})" else ""}",
										point
									)
								)
							)
						)
						sections.add(
							SectionData(
								title = application.getString(R.string.credit),
								rows = extractValue(
									application,
									pull.getJsonObject("stuCredit") ?: JsonObject(emptyMap()),
									intArrayOf(
										R.string.term_credit,
										R.string.public_compulsory_credit,
										R.string.public_select_credit,
										R.string.major_compulsory_credit,
										R.string.major_select_credit,
										R.string.honor_credit
									),
									arrayOf(
										"allGetCredit",
										"publicGetCredit",
										"publicSelectGetCredit",
										"majorGetCredit",
										"majorSelectGetCredit",
										"honorCourseGetCredit"
									)
								)
							)
						)
					}

					5 -> {
						if (response.containsKey("data") && response.getJsonObject("data")
								?.getInteger("total") != 0
						) gradeManager.setGrade()
						else gradeManager.getGrade()
					}
				}
			} else if (response.getInteger("code") == 52011421) {
				isRefreshing = false
				model.contextUtil.toast(
					String.format(
						application.getString(R.string.arrears_warning),
						response.getString("message")
					)
				)
			} else {
				isRefreshing = false
			}
		}
		}
	}

	fun fetchPull() {
		model.enqueue("jwxt/achievement-manage/score-check/getPull", 2)
	}

	fun fetchNow() {
		model.enqueue("jwxt/base-info/acadyearterm/showNewAcadlist", 3)
	}

	fun refresh() {
		isRefreshing = true
		if (year != null && trainType != null) fetchScore() else fetchAllYear()
	}

	fun fetchScore() {
		if (year != null && trainType != null) {
			val termValue = if (termIndex == 0) "" else termIndex.toString()
			model.enqueue(
				"jwxt/achievement-manage/score-check/list?scoSchoolYear=$year&trainTypeCode=$trainType&addScoreFlag=true&scoSemester=$termValue",
				1
			)
			model.enqueue(
				"jwxt/achievement-manage/score-check/getSortByYear?scoSchoolYear=${year ?: ""}&trainTypeCode=$trainType&addScoreFlag=true&scoSemester=$termValue",
				4
			)
		}
	}

	fun fetchAllYear() {
		if (trainType != null) {
			model.enqueue(
				"jwxt/achievement-manage/score-check/list?trainTypeCode=$trainType&addScoreFlag=true",
				1
			)
			model.enqueue(
				"jwxt/achievement-manage/score-check/getSortByYear?trainTypeCode=$trainType&addScoreFlag=true",
				4
			)
		}
	}

	fun requestGrade(position: Int) {
		if (isFetchingGrade) {
			model.contextUtil.toast(R.string.grade_fetching)
			return
		}
		val info = scores[position]
		val level = info.getString("scoFinalScore")
		if (!level.isNullOrEmpty()) {
			val gradeMap = mapOf('A' to 100, 'B' to 90, 'C' to 80, 'D' to 70, 'F' to 60)
			val minGrade =
				gradeMap.getOrDefault(level[0], 0).minus((if (level.length == 2) 0 else 6))
			info.getString("scoCourseNumber")?.let { gradeManager.getGrade(it, position, minGrade) }
		}
	}

	override fun onCleared() {
		model.dispose()
	}
}