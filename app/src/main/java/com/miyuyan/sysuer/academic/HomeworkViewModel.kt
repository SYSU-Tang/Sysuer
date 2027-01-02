package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.api.AuthorizationJar
import com.miyuyan.sysuer.api.TargetUrl
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.toJsonArray
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel
import com.miyuyan.sysuer.model.KetangpaiModel
import com.miyuyan.sysuer.model.LmsModel
import com.miyuyan.sysuer.model.RainClassModel
import com.miyuyan.sysuer.preference.HomeworkPreference
import com.miyuyan.sysuer.view.RecyclerStateViewModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/** 一条在线教学平台作业日程：所属课程弹窗名 + 事件详情 */
data class HomeworkItem(val course: String, val event: JsonObject)

/** 一条课堂派课程作业条目 */
data class KetangpaiHomeworkEntry(
	val courseId: String,
	val courseName: String,
	val item: JsonObject,
)

/** 一条雨课堂作业/试卷条目 */
data class RainClassHomeworkEntry(
	val classId: String,
	val courseName: String,
	val activity: JsonObject,
)

/**
 * 统一作业聚合：同时展示「在线教学平台 (LMS)」「课堂派」「雨课堂」。
 * 课堂派与雨课堂仅加载用户在「设置」中勾选的课程，按顺序查询，不做全量并发扫描。
 */
class HomeworkViewModel(application: Application) : AndroidViewModel(application),
	RecyclerStateViewModel {
	private val homeworkPreference = HomeworkPreference(application)
	private val lmsModel = LmsModel(application)
	private val authorizationJar = AuthorizationJar(application)
	private val ktpModel = KetangpaiModel(application) {
		_ktpNeedsLogin.value = true
		_ktpUiState.value = UiState.Empty
		_ktpCoursesUiState.value = UiState.Empty
		markRefreshDone(REFRESH_KTP)
	}
	private val rainClassModel = RainClassModel(application) {
		_rainClassNeedsLogin.value = true
		_rainClassUiState.value = UiState.Empty
		_yktCoursesUiState.value = UiState.Empty
		markRefreshDone(REFRESH_YKT)
	}

	val items = mutableStateListOf<HomeworkItem>()
	val ktpItems = mutableStateListOf<KetangpaiHomeworkEntry>()
	val rainClassItems = mutableStateListOf<RainClassHomeworkEntry>()

	private val _uiState = lmsModel.getUiState(LmsModel.EVENTS_REQUEST)
	override val uiState: StateFlow<UiState> = _uiState.asStateFlow()

	private val _ktpUiState = MutableStateFlow(UiState.Unstarted)
	val ktpUiState: StateFlow<UiState> = _ktpUiState.asStateFlow()

	private val _ktpNeedsLogin = MutableStateFlow(false)
	val ktpNeedsLogin: StateFlow<Boolean> = _ktpNeedsLogin.asStateFlow()

	private val _rainClassUiState = MutableStateFlow(UiState.Unstarted)
	val rainClassUiState: StateFlow<UiState> = _rainClassUiState.asStateFlow()

	private val _rainClassNeedsLogin = MutableStateFlow(false)
	val rainClassNeedsLogin: StateFlow<Boolean> = _rainClassNeedsLogin.asStateFlow()

	// 设置页：课程列表与勾选状态
	private val _ktpCourses = MutableStateFlow<List<JsonObject>>(emptyList())
	val ktpCourses: StateFlow<List<JsonObject>> = _ktpCourses.asStateFlow()

	private val _ktpCoursesUiState = MutableStateFlow(UiState.Unstarted)
	val ktpCoursesUiState: StateFlow<UiState> = _ktpCoursesUiState.asStateFlow()

	private val _ktpSelectedCourseIds = MutableStateFlow(homeworkPreference.ktpSelectedCourseIds)
	val ktpSelectedCourseIds: StateFlow<Set<String>> = _ktpSelectedCourseIds.asStateFlow()

	private val _yktCourses = MutableStateFlow<List<JsonObject>>(emptyList())
	val yktCourses: StateFlow<List<JsonObject>> = _yktCourses.asStateFlow()

	private val _yktCoursesUiState = MutableStateFlow(UiState.Unstarted)
	val yktCoursesUiState: StateFlow<UiState> = _yktCoursesUiState.asStateFlow()

	private val _yktSelectedCourseIds = MutableStateFlow(homeworkPreference.yktSelectedCourseIds)
	val yktSelectedCourseIds: StateFlow<Set<String>> = _yktSelectedCourseIds.asStateFlow()

	private val _isRefreshing = MutableStateFlow(false)
	val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

	private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 16)
	val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

	private val activeRefreshes = mutableSetOf<Int>()
	private var ktpJob: Job? = null
	private var ktpCoursesJob: Job? = null
	private var rainClassJob: Job? = null
	private var yktCoursesJob: Job? = null

	init {
		viewModelScope.launch {
			lmsModel.message.collect { [code, response] ->
				if (code != LmsModel.EVENTS_REQUEST) return@collect
				val refreshed = mutableListOf<HomeworkItem>()
				var hasError = false
				response.getJsonArray("data")?.jsonObjects()?.forEach { item ->
					if (item.getBoolean("error") == true) {
						hasError = true
						_snackbarMessage.tryEmit(
							item.getJsonObject("exception")?.getString("message") ?: "",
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
				_uiState.value = if (items.isEmpty()) {
					if (hasError) UiState.Error else UiState.Empty
				} else UiState.Content
				markRefreshDone(REFRESH_LMS)
				if (hasError) {
					lmsModel.contextUtil.login(TargetUrl.LMS) {
						lmsModel.getUpcomingEvents()
					}
				}
			}
		}
	}

	private fun hasKtpToken(): Boolean =
		authorizationJar.getToken(KetangpaiModel.API_HOST).isNotBlank() ||
			authorizationJar.getToken(KetangpaiModel.LEGACY_HOST).isNotBlank()

	private fun markRefreshDone(hostFlag: Int) {
		activeRefreshes.remove(hostFlag)
		if (activeRefreshes.isEmpty()) {
			_isRefreshing.value = false
		}
	}

	fun fetch() {
		fetchLms()
		fetchKetangpai()
		fetchRainClass()
	}

	fun fetchLms() {
		if (_uiState.value == UiState.Loading) return
		if (items.isEmpty()) _uiState.value = UiState.Loading
		lmsModel.getUpcomingEvents()
	}

	private suspend fun ktpPostAndWait(
		path: String,
		body: JsonObject,
		requestCode: Int,
	): JsonObject? = withContext(Dispatchers.IO) {
		val normalizedPath = path.trimStart('/')
		val payload = body.withPut("reqtimestamp", System.currentTimeMillis()).toString()
		val request = ktpModel.http.generateRequest(
			"https://${KetangpaiModel.API_HOST}/$normalizedPath",
			payload,
			"application/json",
		).build()
		runCatching { ktpModel.executeAndWait(request, requestCode) }.getOrNull()
	}

	fun loadCourseOptions(force: Boolean = false) {
		if (force || _ktpCourses.value.isEmpty()) loadKetangpaiCourses()
		if (force || _yktCourses.value.isEmpty()) loadRainClassCourses()
	}

	private suspend fun fetchKetangpaiCoursesList(): List<JsonObject>? {
		val semesterResp = ktpPostAndWait(
			"/CourseApi/semesterList",
			jsonObjectOf("isstudy" to "1", "search" to ""),
			KTP_SEMESTER_REQUEST,
		)
		if (semesterResp == null) {
			_ktpCoursesUiState.value = if (_ktpCourses.value.isEmpty()) UiState.Error else UiState.Content
			return null
		}
		if (KetangpaiModel.isUnauthorized(semesterResp)) {
			_ktpCourses.value = emptyList()
			_ktpNeedsLogin.value = true
			_ktpCoursesUiState.value = UiState.Empty
			return null
		}
		if (semesterResp.getInteger("status") != 1) {
			_ktpCoursesUiState.value = if (_ktpCourses.value.isEmpty()) UiState.Error else UiState.Content
			return null
		}
		val data = semesterResp.getJsonObject("data")
		val merged = linkedMapOf<String, JsonObject>()
		data?.getJsonArray("topcourses")?.jsonObjects()?.forEach { course ->
			val id = (course.getString("id") ?: course.getString("courseid"))?.takeIf { it.isNotBlank() }
			if (id != null) merged[id] = course
		}
		val semesters = data?.getJsonArray("semester")?.jsonObjects().orEmpty()
		for (sem in semesters) {
			val s = sem.getString("semester").orEmpty()
			val t = sem.getString("term").orEmpty()
			val resp = ktpPostAndWait(
				"/CourseApi/semesterCourseList",
				jsonObjectOf(
					"isstudy" to "1",
					"search" to "",
					"semester" to s,
					"term" to t,
				),
				KTP_SEMESTER_COURSES_REQUEST,
			)
			if (resp?.getInteger("status") == 1) {
				KetangpaiViewModel.extractList(resp["data"]).forEach { course ->
					val id = (course.getString("id") ?: course.getString("courseid"))?.takeIf { it.isNotBlank() }
					if (id != null && id !in merged) merged[id] = course
				}
			}
		}
		val list = merged.values.toList()
		_ktpCourses.value = list
		_ktpCoursesUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
		return list
	}

	fun loadKetangpaiCourses() {
		if (!hasKtpToken()) {
			_ktpCourses.value = emptyList()
			_ktpNeedsLogin.value = true
			_ktpCoursesUiState.value = UiState.Empty
			return
		}
		if (ktpCoursesJob?.isActive == true) return
		_ktpNeedsLogin.value = false
		if (_ktpCourses.value.isEmpty()) _ktpCoursesUiState.value = UiState.Loading
		ktpCoursesJob = viewModelScope.launch {
			fetchKetangpaiCoursesList()
		}
	}

	fun loadRainClassCourses() {
		if (yktCoursesJob?.isActive == true) return
		if (_yktCourses.value.isEmpty()) _yktCoursesUiState.value = UiState.Loading
		yktCoursesJob = viewModelScope.launch {
			val coursesResp = withContext(Dispatchers.IO) {
				runCatching {
					rainClassModel.executeAndWait(
						rainClassModel.http.generateRequest(
							"https://${rainClassModel.host}/v2/api/web/courses/list?identity=2",
						).build(),
						YKT_COURSES_REQUEST,
					)
				}.getOrNull()
			}
			if (coursesResp == null) {
				_yktCoursesUiState.value = if (_yktCourses.value.isEmpty()) UiState.Error else UiState.Content
				return@launch
			}
			if (coursesResp.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
				_yktCourses.value = emptyList()
				_rainClassNeedsLogin.value = true
				_yktCoursesUiState.value = UiState.Empty
				return@launch
			}
			if (coursesResp.getInteger("errcode") != 0) {
				_yktCoursesUiState.value = if (_yktCourses.value.isEmpty()) UiState.Error else UiState.Content
				return@launch
			}
			_rainClassNeedsLogin.value = false
			val list = coursesResp.getJsonObject("data")
				?.getJsonArray("list")?.jsonObjects().orEmpty()
				.sortedByDescending { it.getInteger("term") ?: 0 }
			_yktCourses.value = list
			_yktCoursesUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
		}
	}

	fun setKetangpaiCourses(courseIds: Set<String>) {
		val cleaned = courseIds.filter { it.isNotBlank() }.toSet()
		homeworkPreference.ktpSelectedCourseIds = cleaned
		_ktpSelectedCourseIds.value = cleaned
		fetchKetangpai()
	}

	fun setRainClassCourses(classIds: Set<String>) {
		val cleaned = classIds.filter { it.isNotBlank() }.toSet()
		homeworkPreference.yktSelectedCourseIds = cleaned
		_yktSelectedCourseIds.value = cleaned
		fetchRainClass()
	}

	fun fetchKetangpai() {
		if (!hasKtpToken()) {
			ktpItems.clear()
			_ktpNeedsLogin.value = true
			_ktpUiState.value = UiState.Empty
			markRefreshDone(REFRESH_KTP)
			return
		}
		val selectedIds = _ktpSelectedCourseIds.value
		if (selectedIds.isEmpty()) {
			ktpItems.clear()
			_ktpNeedsLogin.value = false
			_ktpUiState.value = UiState.Empty
			markRefreshDone(REFRESH_KTP)
			return
		}
		if (ktpJob?.isActive == true) return
		_ktpNeedsLogin.value = false
		if (ktpItems.isEmpty()) _ktpUiState.value = UiState.Loading

		ktpJob = viewModelScope.launch {
			try {
				if (_ktpCourses.value.isEmpty()) {
					fetchKetangpaiCoursesList()
					if (_ktpNeedsLogin.value) {
						ktpItems.clear()
						_ktpUiState.value = UiState.Empty
						return@launch
					}
				}
				val courseNames = _ktpCourses.value.associate { course ->
					val id = (course.getString("id") ?: course.getString("courseid")).orEmpty()
					val name = course.getString("coursename").orEmpty()
					id to name
				}

				val seen = mutableSetOf<String>()
				val collected = mutableListOf<KetangpaiHomeworkEntry>()
				var anySuccess = false
				var anyError = false

				// 仅顺序查询用户选中的课程的作业列表（与课程详情页使用同一接口，包含已提交/已批改/已过期作业）
				for (courseId in selectedIds) {
					val homeworkResp = ktpPostAndWait(
						"/FutureV2/CourseMeans/getCourseContent",
						jsonObjectOf(
							"courseid" to courseId,
							"contenttype" to JsonPrimitive(4),
							"dirid" to JsonPrimitive(0),
							"lessonlink" to emptyList<String>().toJsonArray(),
							"sort" to emptyList<String>().toJsonArray(),
							"page" to 1,
							"limit" to 50,
							"desc" to 3,
							"courserole" to null,
							"vtr_type" to "",
						),
						KTP_HOMEWORK_LIST_REQUEST,
					)
					if (homeworkResp == null) {
						anyError = true
						continue
					}
					if (KetangpaiModel.isUnauthorized(homeworkResp)) {
						ktpItems.clear()
						_ktpNeedsLogin.value = true
						_ktpUiState.value = UiState.Empty
						return@launch
					}
					if (homeworkResp.getInteger("status") == 1) {
						anySuccess = true
						val courseName = courseNames[courseId].orEmpty()
						KetangpaiViewModel.extractList(homeworkResp["data"]).forEach { hw ->
							val hwId = (hw.getString("id")
								?: hw.getString("homeworkid")
								?: hw.getString("contentid")
								?: hw.getString("title")).orEmpty()
							val dedupKey = "${courseId}_$hwId"
							if (seen.add(dedupKey)) {
								val resolvedName = courseName.ifBlank { hw.getString("coursename").orEmpty() }
								collected.add(KetangpaiHomeworkEntry(courseId, resolvedName, hw))
							}
						}
					} else {
						anyError = true
					}
				}

				if (anySuccess || !anyError) {
					ktpItems.clear()
					ktpItems.addAll(collected)
					_ktpNeedsLogin.value = false
					_ktpUiState.value = if (collected.isEmpty()) UiState.Empty else UiState.Content
				} else {
					_ktpUiState.value = if (ktpItems.isEmpty()) UiState.Error else UiState.Content
				}
			} finally {
				markRefreshDone(REFRESH_KTP)
			}
		}
	}

	fun fetchRainClass() {
		val selectedIds = _yktSelectedCourseIds.value
		if (selectedIds.isEmpty()) {
			rainClassItems.clear()
			_rainClassUiState.value = UiState.Empty
			markRefreshDone(REFRESH_YKT)
			return
		}
		if (rainClassJob?.isActive == true) return
		if (rainClassItems.isEmpty()) _rainClassUiState.value = UiState.Loading
		rainClassJob = viewModelScope.launch {
			try {
				// 仅按需补拉课程名称，不再并发扫描全部课程
				if (_yktCourses.value.isEmpty()) {
					val coursesResp = withContext(Dispatchers.IO) {
						runCatching {
							rainClassModel.executeAndWait(
								rainClassModel.http.generateRequest(
									"https://${rainClassModel.host}/v2/api/web/courses/list?identity=2",
								).build(),
								YKT_COURSES_REQUEST,
							)
						}.getOrNull()
					}
					if (coursesResp == null) {
						_rainClassUiState.value = if (rainClassItems.isEmpty()) UiState.Error else UiState.Content
						return@launch
					}
					if (coursesResp.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
						rainClassItems.clear()
						_rainClassNeedsLogin.value = true
						_rainClassUiState.value = UiState.Empty
						return@launch
					}
					if (coursesResp.getInteger("errcode") == 0) {
						_rainClassNeedsLogin.value = false
						_yktCourses.value = coursesResp.getJsonObject("data")
							?.getJsonArray("list")?.jsonObjects().orEmpty()
							.sortedByDescending { it.getInteger("term") ?: 0 }
						_yktCoursesUiState.value = if (_yktCourses.value.isEmpty()) UiState.Empty else UiState.Content
					}
				}

				val courseNames = _yktCourses.value.associate { course ->
					val id = (course.getInteger("classroom_id")?.toString()
						?: course.getLong("classroom_id")?.toString()).orEmpty()
					val name = course.getJsonObject("course")?.getString("name")
						?: course.getString("name").orEmpty()
					id to name
				}

				val collected = withContext(Dispatchers.IO) {
					val seen = mutableSetOf<String>()
					val result = mutableListOf<RainClassHomeworkEntry>()

					// 仅顺序查询用户选中的课程
					for (classId in selectedIds) {
						val courseName = courseNames[classId].orEmpty()
						val entries = fetchRainClassCourseHomeworks(classId, courseName)
						entries.forEach { entry ->
							val leafKey = entry.activity.getLong("leaf_id")?.toString()
								?: entry.activity.getLong("id")?.toString()
								?: entry.activity.getString("title").orEmpty()
							val dedupKey = "${entry.classId}_$leafKey"
							if (seen.add(dedupKey)) {
								result.add(entry)
							}
						}
					}
					result
				}
				rainClassItems.clear()
				rainClassItems.addAll(collected)
				_rainClassUiState.value = if (collected.isEmpty()) UiState.Empty else UiState.Content
			} finally {
				markRefreshDone(REFRESH_YKT)
			}
		}
	}

	private fun buildYktRequest(path: String, classId: String, universityId: String? = null) =
		rainClassModel.http.generateRequest("https://${rainClassModel.host}/$path")
			.header("xtbz", "ykt")
			.header("xt-agent", "web")
			.header("x-client", "web")
			.header("classroom-id", classId)
			.header("x-csrftoken", rainClassModel.cookieManager?.get(rainClassModel.host, "csrftoken") ?: "")
			.apply {
				if (!universityId.isNullOrBlank()) {
					header("uv-id", universityId)
					header("university-id", universityId)
				}
			}
			.build()

	private suspend fun fetchRainClassCourseHomeworks(
		classId: String,
		courseName: String,
	): List<RainClassHomeworkEntry> {
		val basicResp = runCatching {
			rainClassModel.executeAndWait(
				buildYktRequest(
					"c27/online_courseware/course/classroom/$classId/get_basic_info/?classroom_id=$classId&notSetParamsUvId=true",
					classId,
				),
				YKT_BASIC_INFO,
			)
		}.getOrNull()
		if (basicResp?.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
			_rainClassNeedsLogin.value = true
			return emptyList()
		}
		val uvId = basicResp?.getJsonObject("data")?.getString("university_id")
			?: basicResp?.getJsonObject("data")?.getLong("university_id")?.toString()
		val skuResp = runCatching {
			rainClassModel.executeAndWait(
				buildYktRequest(
					"c27/online_courseware/course/classroom/$classId/0/sku_list/?term=latest&classroom_id=$classId",
					classId,
					uvId,
				),
				YKT_SKU_LIST,
			)
		}.getOrNull()
		val skuId = skuResp?.getJsonObject("data")
			?.getJsonArray("data_list")?.jsonObjects()
			?.firstOrNull()?.getLong("sku_id") ?: 0L

		val todoActivities = if (skuId > 0L) {
			val todoResp = runCatching {
				rainClassModel.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/course/classroom/$classId/$skuId/todo_list/?client_type=web",
						classId,
						uvId,
					),
					YKT_TODO_LIST,
				)
			}.getOrNull()
			val todoData = todoResp?.getJsonObject("data")
			if (todoResp?.getBoolean("success") == true && todoData != null) {
				todoData.getJsonArray("result")?.jsonObjects().orEmpty()
					.filter { isRainClassHomeworkActivity(it) }
			} else emptyList()
		} else emptyList()

		// 同时拉取章节树中的全部作业/试卷叶子（包含已完成与已过期），并用 todo_list 的截止时间等字段补全
		val chapterResp = runCatching {
			rainClassModel.executeAndWait(
				buildYktRequest(
					"mooc-api/v1/lms/learn/course/chapter?cid=$classId",
					classId,
					uvId,
				),
				YKT_CHAPTER,
			)
		}.getOrNull()
		val chapterLeaves = if (chapterResp?.getBoolean("success") == true) {
			val chapters = chapterResp.getJsonObject("data")
				?.getJsonArray("course_chapter")?.jsonObjects().orEmpty()
			collectRainClassHomeworkLeaves(chapters)
		} else emptyList()

		val merged = mergeRainClassHomeworkActivities(chapterLeaves, todoActivities)
		if (merged.isNotEmpty()) {
			return merged.map { RainClassHomeworkEntry(classId, courseName, it) }
		}

		// 兜底：从学习日志提取作业/试卷条目（不再过滤已完成项，交给顶部筛选栏决定是否展示已过期）
		val fallbackResp = runCatching {
			rainClassModel.executeAndWait(
				buildYktRequest(
					"v2/api/web/logs/learn/$classId?actype=-1&page=0&offset=50&sort=-1",
					classId,
					uvId,
				),
				YKT_LOGS_FALLBACK,
			)
		}.getOrNull()
		if (fallbackResp?.getInteger("errcode") != 0) return emptyList()
		val activities = fallbackResp.getJsonObject("data")
			?.getJsonArray("activities")?.jsonObjects().orEmpty()
		return activities
			.filter { isRainClassHomeworkActivity(it) }
			.map { RainClassHomeworkEntry(classId, courseName, it) }
	}

	fun refresh() {
		if (_isRefreshing.value) return
		activeRefreshes.clear()
		activeRefreshes.add(REFRESH_LMS)
		if (hasKtpToken() && _ktpSelectedCourseIds.value.isNotEmpty()) activeRefreshes.add(REFRESH_KTP)
		if (_yktSelectedCourseIds.value.isNotEmpty()) activeRefreshes.add(REFRESH_YKT)
		_isRefreshing.value = true
		lmsModel.getUpcomingEvents()
		fetchKetangpai()
		fetchRainClass()
	}

	override fun retry() {
		fetch()
	}

	override fun onCleared() {
		ktpModel.dispose()
		rainClassModel.dispose()
	}

	companion object {
		private const val KTP_SEMESTER_REQUEST = 1000
		private const val KTP_HOMEWORK_LIST_REQUEST = 1001
		private const val KTP_SEMESTER_COURSES_REQUEST = 1002
		private const val YKT_COURSES_REQUEST = 2001
		private const val YKT_BASIC_INFO = 2002
		private const val YKT_SKU_LIST = 2003
		private const val YKT_TODO_LIST = 2004
		private const val YKT_LOGS_FALLBACK = 2005
		private const val YKT_CHAPTER = 2006

		private const val REFRESH_LMS = 1
		private const val REFRESH_KTP = 2
		private const val REFRESH_YKT = 3

		/** 筛选课堂派待办中的作业类条目 */
		internal fun isKetangpaiHomeworkTodo(item: JsonObject): Boolean {
			val typeLabel = item.getString("contenttypename")
				?: item.getString("activitylabel").orEmpty()
			val contentType = (item.getString("contenttype") ?: item.getInteger("contenttype")?.toString()).orEmpty()
			return typeLabel.contains("作业") || contentType == "1" || contentType == "4"
		}

		/** 计算学年字符串（如 `"2026-2027"`）的起始毫秒时间戳（默认 8 月 1 日） */
		internal fun academicYearStartMillis(academicYear: String?): Long? {
			val startYear = academicYear?.trim()?.substringBefore('-')?.toIntOrNull() ?: return null
			return LocalDate.of(startYear, 8, 1)
				.atStartOfDay(ZoneId.of("Asia/Shanghai"))
				.toInstant()
				.toEpochMilli()
		}

		/** 判断课堂派待办是否属于当前学年（优先按学年字段与课程 ID，兜底按时间戳） */
		internal fun isInCurrentAcademicYear(
			item: JsonObject,
			latestAcademicYear: String?,
			currentYearCourseIds: Set<String>,
			nowMillis: Long = System.currentTimeMillis(),
		): Boolean {
			val itemSemester = item.getString("semester")?.trim().orEmpty()
			if (!latestAcademicYear.isNullOrBlank() && itemSemester.isNotEmpty()) {
				return itemSemester.startsWith(latestAcademicYear)
			}
			val courseId = (item.getString("courseid") ?: item.getString("classid"))?.trim().orEmpty()
			if (currentYearCourseIds.isNotEmpty() && courseId.isNotEmpty()) {
				return courseId in currentYearCourseIds
			}
			val ts = KetangpaiViewModel.getTimestampField(item, "endtime", "deadline", "starttime", "createtime", "create_time")
			val cutoffMillis = academicYearStartMillis(latestAcademicYear)
				?: (nowMillis - TimeUnit.DAYS.toMillis(180))
			if (ts != null && ts > 0L) {
				val itemMillis = if (ts > 10_000_000_000L) ts else ts * 1000L
				return itemMillis >= cutoffMillis
			}
			return currentYearCourseIds.isEmpty()
		}

		/** 按过期状态筛选（0=全部，1=未过期，2=已过期） */
		internal fun matchesOverdueFilter(isOverdue: Boolean, filterIndex: Int): Boolean = when (filterIndex) {
			1 -> !isOverdue
			2 -> isOverdue
			else -> true
		}

		/** 筛选雨课堂未完成活动中的作业/试卷条目（兼容 `leaf_type` 5/6 与学习日志 `type` 5/6/19） */
		internal fun isRainClassHomeworkActivity(item: JsonObject): Boolean {
			val leafType = item.getInteger("leaf_type")
			if (leafType == 5 || leafType == 6) return true
			val type = item.getInteger("type")
			if (type == 5 || type == 6 || type == 19) return true
			val title = item.getString("title").orEmpty()
			return title.contains("作业") || title.contains("试卷")
		}

		/** 递归收集雨课堂章节树中的全部作业/试卷叶子（`leaf_type == 5 || 6`），按 id 去重保持顺序 */
		internal fun collectRainClassHomeworkLeaves(chapterList: List<JsonObject>): List<JsonObject> {
			val result = linkedMapOf<Long, JsonObject>()
			chapterList.forEach { chapter ->
				val sectionLeaves = chapter.getJsonArray("section_leaf_list")?.jsonObjects().orEmpty()
				sectionLeaves.forEach { leaf ->
					val children = leaf.getJsonArray("leaf_list")?.jsonObjects().orEmpty()
					if (children.isEmpty()) {
						val id = leaf.getLong("id")
						val leafType = leaf.getInteger("leaf_type")
						if (id != null && (leafType == 5 || leafType == 6)) {
							result.putIfAbsent(id, leaf)
						}
					} else {
						children.forEach { child ->
							val id = child.getLong("id")
							val leafType = child.getInteger("leaf_type")
							if (id != null && (leafType == 5 || leafType == 6)) {
								result.putIfAbsent(id, child)
							}
						}
					}
				}
			}
			return result.values.toList()
		}

		/** 合并章节叶子与 `todo_list` 条目：保留全部作业/试卷，并用 `todo_list` 中的截止时间/过期状态补全 */
		internal fun mergeRainClassHomeworkActivities(
			chapterLeaves: List<JsonObject>,
			todoActivities: List<JsonObject>,
		): List<JsonObject> {
			val merged = linkedMapOf<String, JsonObject>()
			fun keyOf(obj: JsonObject): String =
				obj.getLong("leaf_id")?.toString()
					?: obj.getLong("id")?.toString()
					?: obj.getString("title")
					?: obj.getString("name").orEmpty()

			chapterLeaves.forEach { leaf ->
				val key = keyOf(leaf)
				if (key.isNotBlank()) merged[key] = leaf
			}
			todoActivities.forEach { todo ->
				val key = keyOf(todo)
				if (key.isBlank()) return@forEach
				val existing = merged[key]
				if (existing == null) {
					merged[key] = todo
				} else {
					val combined = LinkedHashMap<String, JsonElement>(existing)
					todo.forEach { (k, v) ->
						if (v !is JsonNull) combined[k] = v
					}
					merged[key] = JsonObject(combined)
				}
			}
			return merged.values.toList()
		}
	}
}
