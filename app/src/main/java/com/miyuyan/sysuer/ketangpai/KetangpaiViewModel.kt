package com.miyuyan.sysuer.ketangpai

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.AccountManager
import com.miyuyan.sysuer.api.AuthorizationJar
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.api.LoginManager
import com.miyuyan.sysuer.api.StoredAccount
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.toJsonArray
import com.miyuyan.sysuer.model.KetangpaiModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

data class CoursewareBreadcrumb(val id: String, val title: String)

data class AttendanceSummary(
	val total: Int,
	val present: Int,
	val late: Int,
	val absent: Int,
	val leave: Int,
	val leaveEarly: Int,
)

data class LearningProgressStat(
	val finished: Int,
	val total: Int,
	val progress: Int,
	val studyLength: String,
)

data class LearningRateComparison(
	val attendanceSelf: Double,
	val attendanceAvg: Double,
	val handupSelf: Double,
	val handupAvg: Double,
	val interactSelf: Double,
	val interactAvg: Double,
	val topicSelf: Double,
	val topicAvg: Double,
	val performStarSelf: Double,
	val performStarAvg: Double,
)

data class LearningTaskStat(
	val completed: Int,
	val total: Int,
	val average: String,
)

data class LearningInteractiveStat(
	val participationRate: Double,
	val interactiveRate: Double,
	val accuracyRate: Double,
	val rushAnswerRate: Double,
	val questions: Int,
	val barrage: Int,
)

data class LearningTopicStat(
	val posts: Int,
	val replies: Int,
	val likes: Int,
	val essence: Int,
)

data class LearningCheckStat(
	val present: Int,
	val late: Int,
	val absent: Int,
	val leave: Int,
)

data class KetangpaiLearningAnalytics(
	val attendanceSummary: String,
	val participationSummary: String,
	val performanceSummary: String,
	val check: LearningCheckStat,
	val rates: LearningRateComparison,
	val courseware: LearningProgressStat,
	val material: LearningProgressStat,
	val interactCourseware: LearningProgressStat,
	val homework: LearningTaskStat,
	val test: LearningTaskStat,
	val interactive: LearningInteractiveStat,
	val topic: LearningTopicStat,
)

/**
 * 课堂派状态持有者（接口字段已与 Chrome 抓包实时响应逐一对齐）。
 */
class KetangpaiViewModel(application: Application) : AndroidViewModel(application) {
	private val model = KetangpaiModel(application) {
		handleLoginRequired()
	}
	private val accountManager = AccountManager.getInstance(application)
	private val authorizationJar = AuthorizationJar(application)

	/** 已保存在个人信息页中的课堂派账户列表 */
	val savedAccounts: StateFlow<List<StoredAccount>> = accountManager.observeAccounts()
		.map { list -> list.filter { it.domain == TargetHost.KE_TANG_PIE && !it.isDisabled } }
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

	// ==================== 首页：课程 / 待办 / 消息 / 我的 ====================

	private val _courseList = MutableStateFlow<List<JsonObject>>(emptyList())
	val courseList: StateFlow<List<JsonObject>> = _courseList.asStateFlow()
	val courseUiState = model.getUiState(GET_SEMESTER_LIST)

	private val _todoList = MutableStateFlow<List<JsonObject>>(emptyList())
	val todoList: StateFlow<List<JsonObject>> = _todoList.asStateFlow()
	val todoUiState = model.getUiState(GET_TODO_LIST)

	private val _messageList = MutableStateFlow<List<JsonObject>>(emptyList())
	val messageList: StateFlow<List<JsonObject>> = _messageList.asStateFlow()
	val messageUiState = model.getUiState(GET_MESSAGE_LIST)

	private val _unreadCount = MutableStateFlow(0)
	val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

	private val _userInfo = MutableStateFlow<JsonObject?>(null)
	val userInfo: StateFlow<JsonObject?> = _userInfo.asStateFlow()
	val userUiState = model.getUiState(GET_USER_INFO)

	private val _isLoginRequired = MutableStateFlow(false)
	val isLoginRequired: StateFlow<Boolean> = _isLoginRequired.asStateFlow()

	private val _isLoggingIn = MutableStateFlow(false)
	val isLoggingIn: StateFlow<Boolean> = _isLoggingIn.asStateFlow()

	private val _isRefreshing = MutableStateFlow(false)
	val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

	// ==================== 课程详情 ====================

	private val _coursewareList = MutableStateFlow<List<JsonObject>>(emptyList())
	val coursewareList: StateFlow<List<JsonObject>> = _coursewareList.asStateFlow()
	val coursewareUiState = model.getUiState(GET_COURSEWARE_LIST)

	/** 资料面包屑路径（空列表表示根目录） */
	private val _coursewareBreadcrumbs = MutableStateFlow<List<CoursewareBreadcrumb>>(emptyList())
	val coursewareBreadcrumbs: StateFlow<List<CoursewareBreadcrumb>> = _coursewareBreadcrumbs.asStateFlow()

	private val _homeworkList = MutableStateFlow<List<JsonObject>>(emptyList())
	val homeworkList: StateFlow<List<JsonObject>> = _homeworkList.asStateFlow()
	val homeworkUiState = model.getUiState(GET_HOMEWORK_LIST)

	private val _homeworkDetail = MutableStateFlow<JsonObject?>(null)
	val homeworkDetail: StateFlow<JsonObject?> = _homeworkDetail.asStateFlow()

	private val _homeworkSimple = MutableStateFlow<JsonObject?>(null)
	val homeworkSimple: StateFlow<JsonObject?> = _homeworkSimple.asStateFlow()

	private val _handupHomework = MutableStateFlow<JsonObject?>(null)
	val handupHomework: StateFlow<JsonObject?> = _handupHomework.asStateFlow()

	private val _homeworkAttachmentDraft = MutableStateFlow<List<JsonObject>>(emptyList())
	val homeworkAttachmentDraft: StateFlow<List<JsonObject>> = _homeworkAttachmentDraft.asStateFlow()

	private val _homeworkComments = MutableStateFlow<List<JsonObject>>(emptyList())
	val homeworkComments: StateFlow<List<JsonObject>> = _homeworkComments.asStateFlow()

	private val _isUploadingHomework = MutableStateFlow(false)
	val isUploadingHomework: StateFlow<Boolean> = _isUploadingHomework.asStateFlow()

	private val _isSubmittingHomework = MutableStateFlow(false)
	val isSubmittingHomework: StateFlow<Boolean> = _isSubmittingHomework.asStateFlow()

	private val _homeworkDetailLoading = MutableStateFlow(false)
	val homeworkDetailLoading: StateFlow<Boolean> = _homeworkDetailLoading.asStateFlow()

	private val _testpaperList = MutableStateFlow<List<JsonObject>>(emptyList())
	val testpaperList: StateFlow<List<JsonObject>> = _testpaperList.asStateFlow()
	val testpaperUiState = model.getUiState(GET_TESTPAPER_LIST)

	private val _noticeList = MutableStateFlow<List<JsonObject>>(emptyList())
	val noticeList: StateFlow<List<JsonObject>> = _noticeList.asStateFlow()
	val noticeUiState = model.getUiState(GET_NOTICE_LIST)

	private val _noticeDetail = MutableStateFlow<JsonObject?>(null)
	val noticeDetail: StateFlow<JsonObject?> = _noticeDetail.asStateFlow()

	private val _topicList = MutableStateFlow<List<JsonObject>>(emptyList())
	val topicList: StateFlow<List<JsonObject>> = _topicList.asStateFlow()
	val topicUiState = model.getUiState(GET_TOPIC_LIST)

	private val _topicDetail = MutableStateFlow<JsonObject?>(null)
	val topicDetail: StateFlow<JsonObject?> = _topicDetail.asStateFlow()

	private val _attendanceList = MutableStateFlow<List<JsonObject>>(emptyList())
	val attendanceList: StateFlow<List<JsonObject>> = _attendanceList.asStateFlow()
	val attendanceUiState = model.getUiState(GET_ATTENDANCE_LIST)

	private val _attendanceSummary = MutableStateFlow<JsonObject?>(null)
	val attendanceSummary: StateFlow<JsonObject?> = _attendanceSummary.asStateFlow()

	private val _notFinishAttendance = MutableStateFlow<List<JsonObject>>(emptyList())
	val notFinishAttendance: StateFlow<List<JsonObject>> = _notFinishAttendance.asStateFlow()

	private val _gradeModules = MutableStateFlow<List<JsonObject>>(emptyList())
	val gradeModules: StateFlow<List<JsonObject>> = _gradeModules.asStateFlow()

	private val _selectedGradeModuleId = MutableStateFlow("")
	val selectedGradeModuleId: StateFlow<String> = _selectedGradeModuleId.asStateFlow()

	private val _gradeProportions = MutableStateFlow<List<JsonObject>>(emptyList())
	val gradeProportions: StateFlow<List<JsonObject>> = _gradeProportions.asStateFlow()

	private val _gradeData = MutableStateFlow<JsonObject?>(null)
	val gradeData: StateFlow<JsonObject?> = _gradeData.asStateFlow()
	val gradeUiState = model.getUiState(GET_GRADE_INFO)

	private val _learningAnalytics = MutableStateFlow<KetangpaiLearningAnalytics?>(null)
	val learningAnalytics: StateFlow<KetangpaiLearningAnalytics?> = _learningAnalytics.asStateFlow()
	val analyticsUiState = model.getUiState(GET_LEARNING_ANALYTICS)

	private val _courseUserInfo = MutableStateFlow<JsonObject?>(null)
	val courseUserInfo: StateFlow<JsonObject?> = _courseUserInfo.asStateFlow()

	private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
	val toastEvent = _toastEvent.asSharedFlow()

	private val _loginRequired = Channel<Unit>(Channel.CONFLATED)
	val loginRequired = _loginRequired.receiveAsFlow()

	private var currentDetailCourseId: String? = null
	private var currentHomeworkId: String? = null
	private var currentHomeworkCourseId: String? = null
	private val mergedCourses = linkedMapOf<String, JsonObject>()
	private var pendingSemesterRequests = 0

	private fun handleLoginRequired() {
		val wasRequired = _isLoginRequired.value
		_isLoginRequired.value = true
		if (!wasRequired) {
			_loginRequired.trySend(Unit)
		}
	}

	init {
		viewModelScope.launch {
			model.message.collect { [what, response] ->
				if (KetangpaiModel.isUnauthorized(response)) {
					when (what) {
						GET_SEMESTER_LIST, GET_SEMESTER_COURSES -> courseUiState.value = UiState.Error
						GET_TODO_LIST -> todoUiState.value = UiState.Error
						GET_MESSAGE_LIST -> messageUiState.value = UiState.Error
						GET_USER_INFO -> userUiState.value = UiState.Content
						GET_COURSEWARE_LIST -> coursewareUiState.value = UiState.Error
						GET_HOMEWORK_LIST -> homeworkUiState.value = UiState.Error
						GET_TESTPAPER_LIST -> testpaperUiState.value = UiState.Error
						GET_NOTICE_LIST -> noticeUiState.value = UiState.Error
						GET_TOPIC_LIST -> topicUiState.value = UiState.Error
						GET_ATTENDANCE_LIST -> attendanceUiState.value = UiState.Error
						GET_GRADE_INFO -> gradeUiState.value = UiState.Error
					}
					_isRefreshing.value = false
					_isUploadingHomework.value = false
					_isSubmittingHomework.value = false
					_homeworkDetailLoading.value = false
					handleLoginRequired()
					return@collect
				}

				val status = response.getInteger("status")
				val msg = response.getString("message").orEmpty()

				when (what) {
					GET_SEMESTER_LIST -> {
						if (status == 1) {
							val data = response.getJsonObject("data")
							mergedCourses.clear()
							data?.getJsonArray("topcourses")?.jsonObjects()?.forEach { course ->
								courseKey(course)?.let { mergedCourses[it] = course }
							}
							val semesters = data?.getJsonArray("semester")?.jsonObjects().orEmpty()
							pendingSemesterRequests = semesters.size
							if (semesters.isEmpty()) {
								_isRefreshing.value = false
								publishMergedCourses()
							} else {
								semesters.forEach { sem ->
									val s = sem.getString("semester").orEmpty()
									val t = sem.getString("term").orEmpty()
									model.enqueuePost(
										"/CourseApi/semesterCourseList",
										jsonObjectOf(
											"isstudy" to "1",
											"search" to "",
											"semester" to s,
											"term" to t,
										),
										GET_SEMESTER_COURSES,
									)
								}
							}
						} else {
							_isRefreshing.value = false
							courseUiState.value = UiState.Error
						}
					}

					GET_SEMESTER_COURSES -> {
						if (status == 1) {
							extractList(response["data"]).forEach { course ->
								courseKey(course)?.let { key ->
									if (key !in mergedCourses) mergedCourses[key] = course
								}
							}
						}
						pendingSemesterRequests = (pendingSemesterRequests - 1).coerceAtLeast(0)
						if (pendingSemesterRequests == 0) {
							_isRefreshing.value = false
							publishMergedCourses()
						}
					}

					GET_TODO_LIST -> {
						_isRefreshing.value = false
						if (status == 1) {
							val list = extractList(response["data"])
							_todoList.value = list
							todoUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							todoUiState.value = UiState.Error
						}
					}

					GET_MESSAGE_LIST -> {
						_isRefreshing.value = false
						if (status == 1) {
							val list = extractList(response["data"])
							_messageList.value = list
							messageUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							messageUiState.value = UiState.Error
						}
					}

					GET_UNREAD_COUNT -> {
						if (status == 1) {
							val data = response["data"]
							_unreadCount.value = when (data) {
								is JsonObject -> data.getString("noReadCount")?.toIntOrNull()
									?: data.getInteger("noReadCount")
									?: data.getInteger("count")
									?: data.getInteger("total")
									?: 0
								else -> 0
							}
						}
					}

					GET_USER_INFO -> {
						userUiState.value = UiState.Content
						if (status == 1) {
							val data = response.getJsonObject("data")
							val hasToken = hasStoredToken()
							val uid = data?.getString("uid").orEmpty()
							val isAnon = uid.isBlank() || uid == ANON_UID
							if (data != null && hasToken && !isAnon) {
								_userInfo.value = data
								_isLoginRequired.value = false
							} else {
								handleLoginRequired()
							}
						} else {
							handleLoginRequired()
						}
					}

					JOIN_COURSE -> {
						if (status == 1) {
							_toastEvent.tryEmit(getApplication<Application>().getString(R.string.ktp_join_success))
							getCourseList(force = true)
						} else {
							_toastEvent.tryEmit(msg.ifBlank { getApplication<Application>().getString(R.string.ktp_action_failed) })
						}
					}

					TODO_FINISH, TODO_IGNORE -> {
						if (status == 1) {
							getTodoList()
						} else if (msg.isNotBlank()) {
							_toastEvent.tryEmit(msg)
						}
					}

					GET_COURSEWARE_LIST -> {
						if (status == 1) {
							val list = extractList(response["data"])
							_coursewareList.value = list
							coursewareUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							coursewareUiState.value = UiState.Error
						}
					}

					GET_HOMEWORK_LIST -> {
						if (status == 1) {
							val list = extractList(response["data"])
							_homeworkList.value = list
							homeworkUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							homeworkUiState.value = UiState.Error
						}
					}

					GET_HOMEWORK_DETAIL -> {
						_homeworkDetailLoading.value = false
						if (status == 1) {
							_homeworkDetail.value = response.getJsonObject("data")
						}
					}

					GET_HOMEWORK_SIMPLE -> {
						if (status == 1) {
							_homeworkSimple.value = response.getJsonObject("data")
						}
					}

					GET_HANDUP_HOMEWORK -> {
						_homeworkDetailLoading.value = false
						if (status == 1) {
							_handupHomework.value = response
							val submission = extractHandupSubmission(response)
							val submitted = submission?.getJsonArray("attachment")?.jsonObjects().orEmpty()
							if (_homeworkAttachmentDraft.value.isEmpty() && submitted.isNotEmpty()) {
								_homeworkAttachmentDraft.value = submitted
							}
						}
					}

					UPLOAD_HOMEWORK_FILE -> {
						_isUploadingHomework.value = false
						if (status == 1) {
							val fileObj = response.getJsonObject("data")
							if (fileObj != null) {
								_homeworkAttachmentDraft.value = _homeworkAttachmentDraft.value + fileObj
								_toastEvent.tryEmit(
									getApplication<Application>().getString(R.string.ktp_homework_upload_success),
								)
							} else {
								_toastEvent.tryEmit(
									msg.ifBlank { getApplication<Application>().getString(R.string.ktp_homework_upload_failed) },
								)
							}
						} else {
							_toastEvent.tryEmit(
								msg.ifBlank { getApplication<Application>().getString(R.string.ktp_homework_upload_failed) },
							)
						}
					}

					SUBMIT_HOMEWORK -> {
						_isSubmittingHomework.value = false
						if (status == 1) {
							_toastEvent.tryEmit(
								getApplication<Application>().getString(R.string.ktp_homework_submit_success),
							)
							currentHomeworkId?.let { hwId ->
								getHandupHomework(hwId)
								getHomeworkSimple(hwId)
							}
							(currentHomeworkCourseId ?: currentDetailCourseId)?.let { cId ->
								getHomeworkList(cId)
							}
						} else {
							_toastEvent.tryEmit(
								msg.ifBlank { getApplication<Application>().getString(R.string.ktp_action_failed) },
							)
						}
					}

					GET_HOMEWORK_COMMENTS -> {
						if (status == 1) {
							_homeworkComments.value = extractList(response["data"])
						}
					}

					ADD_HOMEWORK_COMMENT -> {
						if (status == 1) {
							currentHomeworkId?.let { getHomeworkComments(it) }
						} else {
							_toastEvent.tryEmit(
								msg.ifBlank { getApplication<Application>().getString(R.string.ktp_action_failed) },
							)
						}
					}

					LIKE_HOMEWORK_COMMENT -> {
						if (status == 1) {
							currentHomeworkId?.let { getHomeworkComments(it) }
						}
					}

					GET_TESTPAPER_LIST -> {
						if (status == 1) {
							val list = extractList(response["data"])
							_testpaperList.value = list
							testpaperUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							testpaperUiState.value = UiState.Error
						}
					}

					GET_NOTICE_LIST -> {
						if (status == 1) {
							val list = extractList(response["data"])
							_noticeList.value = list
							noticeUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							noticeUiState.value = UiState.Error
						}
					}

					GET_NOTICE_DETAIL -> {
						if (status == 1) {
							_noticeDetail.value = response.getJsonObject("data")
						}
					}

					GET_TOPIC_LIST -> {
						if (status == 1) {
							val list = extractList(response["data"])
							_topicList.value = list
							topicUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
						} else {
							topicUiState.value = UiState.Error
						}
					}

					GET_TOPIC_DETAIL -> {
						if (status == 1) {
							_topicDetail.value = response.getJsonObject("data")
						}
					}

					GET_ATTENDANCE_LIST -> {
						if (status == 1) {
							val dataObj = response.getJsonObject("data")
							val list = extractAttendanceList(dataObj)
							_attendanceSummary.value = dataObj
							_attendanceList.value = list
							val total = extractAttendanceSummary(dataObj).total
							attendanceUiState.value = if (list.isEmpty() && total == 0) UiState.Empty else UiState.Content
						} else {
							attendanceUiState.value = UiState.Error
						}
					}

					GET_NOT_FINISH_ATTENDANCE -> {
						if (status == 1) {
							_notFinishAttendance.value = extractList(response["data"])
						}
					}

					CHECKIN -> {
						if (status == 1) {
							_toastEvent.tryEmit(getApplication<Application>().getString(R.string.ktp_checkin_success))
							currentDetailCourseId?.let { getAttendanceList(it) }
						} else {
							_toastEvent.tryEmit(msg.ifBlank { getApplication<Application>().getString(R.string.ktp_action_failed) })
						}
					}

					GET_GRADE_MODULES -> {
						if (status == 1) {
							val modules = extractList(response["data"])
							_gradeModules.value = modules
							val currentId = _selectedGradeModuleId.value
							val target = modules.firstOrNull { it.getString("id") == currentId }
								?: findDefaultGradeModule(modules)
							val targetId = target?.getString("id").orEmpty()
							val courseId = currentDetailCourseId
							if (targetId.isNotBlank() && !courseId.isNullOrBlank()) {
								selectGradeModule(courseId, targetId)
							} else {
								_selectedGradeModuleId.value = ""
								_gradeData.value = null
								gradeUiState.value = if (_gradeProportions.value.isEmpty()) UiState.Empty else UiState.Content
							}
						} else {
							gradeUiState.value = UiState.Error
						}
					}

					GET_GRADE_PROPORTIONS -> {
						if (status == 1) {
							val proportions = response.getJsonObject("data")
								?.getJsonArray("gradeProportion")
								?.jsonObjects()
								.orEmpty()
							_gradeProportions.value = proportions
							if (proportions.isNotEmpty() && isTotalGradeModuleSelected() && gradeUiState.value == UiState.Empty) {
								gradeUiState.value = UiState.Content
							}
						}
					}

					GET_GRADE_INFO -> {
						if (status == 1) {
							val data = response.getJsonObject("data")
							_gradeData.value = data
							val list = extractList(data)
							val hasProportions = isTotalGradeModuleSelected() && _gradeProportions.value.isNotEmpty()
							gradeUiState.value = if (list.isEmpty() && !hasProportions) UiState.Empty else UiState.Content
						} else {
							gradeUiState.value = UiState.Error
						}
					}

					GET_LEARNING_ANALYTICS -> {
						if (status == 1) {
							val parsed = parseLearningAnalytics(response.getJsonObject("data"))
							_learningAnalytics.value = parsed
							analyticsUiState.value = if (parsed == null) UiState.Empty else UiState.Content
						} else {
							analyticsUiState.value = UiState.Error
						}
					}

					GET_COURSE_USER_INFO -> {
						if (status == 1) {
							_courseUserInfo.value = response.getJsonObject("data")
						}
					}
				}
			}
		}
	}

	private fun publishMergedCourses() {
		val list = mergedCourses.values.toList()
		_courseList.value = list
		courseUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
	}

	// ==================== 鉴权与账号 ====================

	fun hasStoredToken(): Boolean =
		authorizationJar.getToken(KetangpaiModel.API_HOST).isNotBlank() ||
			authorizationJar.getToken(KetangpaiModel.LEGACY_HOST).isNotBlank()

	/** 从内置浏览器 Cookie 同步课堂派 `token`（适配网页登录后返回） */
	fun syncTokenFromWebView(): Boolean {
		val rawCookies = android.webkit.CookieManager.getInstance()
			.getCookie("https://www.ketangpai.com").orEmpty()
		val token = rawCookies.split(';')
			.map { it.trim() }
			.firstOrNull { it.startsWith("token=") }
			?.substringAfter("token=")
			?.takeIf { it.isNotBlank() }
			?: return false
		val current = authorizationJar.getToken(KetangpaiModel.API_HOST)
		if (token == current) return false
		authorizationJar.setToken(KetangpaiModel.API_HOST, token)
		authorizationJar.setToken(KetangpaiModel.LEGACY_HOST, token)
		_isLoginRequired.value = false
		getUserInfo()
		getCourseList(force = true)
		getTodoList()
		getMessageList()
		getUnreadCount()
		return true
	}

	fun loginWithPassword(email: String, password: String, saveAccount: Boolean = true) {
		val trimmedEmail = email.trim()
		if (trimmedEmail.isEmpty() || password.isEmpty()) {
			_toastEvent.tryEmit(getApplication<Application>().getString(R.string.username_password_warning))
			return
		}
		if (_isLoggingIn.value) return
		_isLoggingIn.value = true
		viewModelScope.launch {
			var errorMsg: String? = null
			val success = withContext(Dispatchers.IO) {
				val manager = LoginManager(getApplication())
				manager.loginListener = object : LoginManager.LoginListener {
					override fun onSuccess() = Unit
					override fun onError(code: String?, message: String?) {
						errorMsg = message
					}
				}
				try {
					manager.loginForKTP(trimmedEmail, password)
				} catch (e: Exception) {
					errorMsg = e.message
					false
				}
			}
			_isLoggingIn.value = false
			if (success) {
				if (saveAccount) {
					accountManager.setAccount(TargetHost.KE_TANG_PIE, trimmedEmail, password, true)
				}
				_isLoginRequired.value = false
				getUserInfo()
				getCourseList(force = true)
				getTodoList()
				getMessageList()
				getUnreadCount()
			} else {
				_toastEvent.tryEmit(
					errorMsg?.takeIf { it.isNotBlank() }
						?: getApplication<Application>().getString(R.string.ktp_login_failed),
				)
			}
		}
	}

	fun logout() {
		authorizationJar.setToken(KetangpaiModel.API_HOST, "")
		authorizationJar.setToken(KetangpaiModel.LEGACY_HOST, "")
		_userInfo.value = null
		_courseList.value = emptyList()
		_todoList.value = emptyList()
		_messageList.value = emptyList()
		_unreadCount.value = 0
		courseUiState.value = UiState.Unstarted
		todoUiState.value = UiState.Unstarted
		messageUiState.value = UiState.Unstarted
		_isLoginRequired.value = true
	}

	// ==================== 首页接口 ====================

	fun getUserInfo() {
		if (!hasStoredToken()) {
			userUiState.value = UiState.Content
			handleLoginRequired()
			return
		}
		if (_userInfo.value == null) userUiState.value = UiState.Loading
		model.enqueuePost("/UserApi/getUserBasinInfo", jsonObjectOf(), GET_USER_INFO)
	}

	fun getCourseList(force: Boolean = false) {
		if (!hasStoredToken()) {
			courseUiState.value = UiState.Error
			handleLoginRequired()
			return
		}
		if (force) _isRefreshing.value = true
		else if (_courseList.value.isEmpty()) courseUiState.value = UiState.Loading
		model.enqueuePost(
			"/CourseApi/semesterList",
			jsonObjectOf("isstudy" to "1", "search" to ""),
			GET_SEMESTER_LIST,
		)
	}

	fun getTodoList(refresh: Boolean = false) {
		if (!hasStoredToken()) {
			todoUiState.value = UiState.Error
			handleLoginRequired()
			return
		}
		if (refresh) _isRefreshing.value = true
		else if (_todoList.value.isEmpty()) todoUiState.value = UiState.Loading
		model.enqueuePost(
			"/Futurev2/Todo/getTodoList",
			jsonObjectOf("page" to 1, "limit" to 50, "type" to "", "classid" to ""),
			GET_TODO_LIST,
		)
	}

	fun getMessageList(refresh: Boolean = false) {
		if (!hasStoredToken()) {
			messageUiState.value = UiState.Error
			handleLoginRequired()
			return
		}
		if (refresh) _isRefreshing.value = true
		else if (_messageList.value.isEmpty()) messageUiState.value = UiState.Loading
		model.enqueuePost(
			"/MessageApi/lists",
			jsonObjectOf("page" to 1, "limit" to 50),
			GET_MESSAGE_LIST,
		)
	}

	fun getUnreadCount() {
		if (!hasStoredToken()) return
		model.enqueuePost(
			"/MessageApi/getNoReadMessageCount",
			jsonObjectOf("type" to 100),
			GET_UNREAD_COUNT,
		)
	}

	fun joinCourseByCode(code: String) {
		val trimmed = code.trim()
		if (trimmed.isEmpty()) return
		model.enqueuePost(
			"/CourseApi/joinCourseByCode",
			jsonObjectOf("code" to trimmed),
			JOIN_COURSE,
		)
	}

	fun markTodoFinished(id: String) {
		if (id.isBlank()) return
		model.enqueuePost(
			"/Futurev2/Todo/tagFinishedTodo",
			jsonObjectOf("id" to id),
			TODO_FINISH,
		)
	}

	fun ignoreTodo(id: String) {
		if (id.isBlank()) return
		model.enqueuePost(
			"/Futurev2/Todo/ignoreTodo",
			jsonObjectOf("id" to id),
			TODO_IGNORE,
		)
	}

	// ==================== 课程详情接口（统一走 CourseMeans/getCourseContent） ====================

	fun loadCourseDetailAll(courseId: String) {
		if (currentDetailCourseId != courseId) {
			_attendanceList.value = emptyList()
			_attendanceSummary.value = null
			_notFinishAttendance.value = emptyList()
			_gradeModules.value = emptyList()
			_selectedGradeModuleId.value = ""
			_gradeData.value = null
			_gradeProportions.value = emptyList()
			_learningAnalytics.value = null
		}
		currentDetailCourseId = courseId
		_coursewareBreadcrumbs.value = emptyList()
		getCourseUserInfo(courseId)
		getCoursewareList(courseId, dirId = "0")
		getHomeworkList(courseId)
		getTestpaperList(courseId)
		getNoticeList(courseId)
		getTopicList(courseId)
		getAttendanceList(courseId)
		getGradeInfo(courseId)
		getLearningAnalytics(courseId)
	}

	private fun courseContentBody(
		courseId: String,
		contentType: JsonElement,
		dirId: String = "0",
	): JsonObject {
		val dirElement: JsonElement = if (dirId.isBlank() || dirId == "0") {
			kotlinx.serialization.json.JsonPrimitive(0)
		} else {
			kotlinx.serialization.json.JsonPrimitive(dirId)
		}
		return jsonObjectOf(
			"courseid" to courseId,
			"contenttype" to contentType,
			"dirid" to dirElement,
			"lessonlink" to emptyList<String>().toJsonArray(),
			"sort" to emptyList<String>().toJsonArray(),
			"page" to 1,
			"limit" to 50,
			"desc" to 3,
			"courserole" to null,
			"vtr_type" to "",
		)
	}

	fun getCourseUserInfo(courseId: String) {
		model.enqueuePost(
			"/UserApi/getUserInfoInCourse",
			jsonObjectOf("courseid" to courseId),
			GET_COURSE_USER_INFO,
		)
	}

	fun getCoursewareList(courseId: String, dirId: String = currentCoursewareDirId()) {
		coursewareUiState.value = UiState.Loading
		model.enqueuePost(
			"/FutureV2/CourseMeans/getCourseContent",
			courseContentBody(courseId, listOf("2", "8").toJsonArray(), dirId),
			GET_COURSEWARE_LIST,
		)
	}

	fun currentCoursewareDirId(): String =
		_coursewareBreadcrumbs.value.lastOrNull()?.id ?: "0"

	fun openCoursewareFolder(courseId: String, folderId: String, folderTitle: String) {
		if (folderId.isBlank()) return
		_coursewareBreadcrumbs.value = _coursewareBreadcrumbs.value +
			CoursewareBreadcrumb(id = folderId, title = folderTitle.ifBlank { folderId })
		getCoursewareList(courseId, folderId)
	}

	/** 点击面包屑跳转（index == 0 表示根目录，index >= 1 表示对应层级文件夹） */
	fun navigateCoursewareBreadcrumb(courseId: String, index: Int) {
		val current = _coursewareBreadcrumbs.value
		val target = if (index <= 0) emptyList() else current.take(index.coerceAtMost(current.size))
		if (target == current) return
		_coursewareBreadcrumbs.value = target
		getCoursewareList(courseId, target.lastOrNull()?.id ?: "0")
	}

	fun getHomeworkList(courseId: String) {
		homeworkUiState.value = UiState.Loading
		model.enqueuePost(
			"/FutureV2/CourseMeans/getCourseContent",
			courseContentBody(courseId, kotlinx.serialization.json.JsonPrimitive(4)),
			GET_HOMEWORK_LIST,
		)
	}

	fun getHomeworkDetail(homeworkId: String) {
		_homeworkDetail.value = null
		model.enqueuePost(
			"/Futurev2/Homework/getHomework",
			jsonObjectOf("homeworkid" to homeworkId),
			GET_HOMEWORK_DETAIL,
		)
	}

	fun getHomeworkSimple(homeworkId: String) {
		_homeworkSimple.value = null
		model.enqueuePost(
			"/Futurev2/Homework/getHomeworkSimple",
			jsonObjectOf("homeworkid" to homeworkId),
			GET_HOMEWORK_SIMPLE,
		)
	}

	fun getHandupHomework(homeworkId: String) {
		model.enqueuePost(
			"/HomeworkApi/getHandupHomework",
			jsonObjectOf("homeworkid" to homeworkId),
			GET_HANDUP_HOMEWORK,
		)
	}

	fun getHomeworkComments(homeworkId: String) {
		model.enqueuePost(
			"/Futurev2/Comment/getCommentPage",
			jsonObjectOf(
				"contentid" to homeworkId,
				"contenttype" to 4,
				"page" to 1,
				"limit" to 50,
			),
			GET_HOMEWORK_COMMENTS,
		)
	}

	fun loadHomeworkDetailAll(courseId: String, homeworkId: String) {
		currentHomeworkCourseId = courseId
		currentHomeworkId = homeworkId
		_homeworkDetail.value = null
		_homeworkSimple.value = null
		_handupHomework.value = null
		_homeworkAttachmentDraft.value = emptyList()
		_homeworkComments.value = emptyList()
		_homeworkDetailLoading.value = true
		getHomeworkDetail(homeworkId)
		getHomeworkSimple(homeworkId)
		getHandupHomework(homeworkId)
		getHomeworkComments(homeworkId)
	}

	fun clearHomeworkDetailState() {
		currentHomeworkId = null
		currentHomeworkCourseId = null
		_homeworkDetail.value = null
		_homeworkSimple.value = null
		_handupHomework.value = null
		_homeworkAttachmentDraft.value = emptyList()
		_homeworkComments.value = emptyList()
		_homeworkDetailLoading.value = false
	}

	fun uploadHomeworkAttachment(fileName: String, bytes: ByteArray, mimeType: String) {
		if (_isUploadingHomework.value) return
		_isUploadingHomework.value = true
		model.enqueueMultipartUpload(
			path = "/UploadApi/uploadV2",
			fileName = fileName,
			bytes = bytes,
			mimeType = mimeType,
			code = UPLOAD_HOMEWORK_FILE,
		)
	}

	fun removePendingAttachment(index: Int) {
		val current = _homeworkAttachmentDraft.value
		if (index in current.indices) {
			_homeworkAttachmentDraft.value = current.toMutableList().apply { removeAt(index) }
		}
	}

	fun submitHomework(courseId: String, homeworkId: String, comment: String) {
		val attachmentIds = _homeworkAttachmentDraft.value.mapNotNull { obj ->
			obj.getString("fileid")?.takeIf { it.isNotBlank() }
				?: obj.getString("id")?.takeIf { it.isNotBlank() }
		}
		if (attachmentIds.isEmpty()) {
			_toastEvent.tryEmit(
				getApplication<Application>().getString(R.string.ktp_homework_no_attachment_warning),
			)
			return
		}
		if (_isSubmittingHomework.value) return
		currentHomeworkCourseId = courseId
		currentHomeworkId = homeworkId
		_isSubmittingHomework.value = true
		model.enqueuePost(
			"/HomeworkApi/submitHomework",
			buildSubmitHomeworkPayload(homeworkId, attachmentIds, comment),
			SUBMIT_HOMEWORK,
		)
	}

	fun addHomeworkComment(courseId: String, homeworkId: String, content: String) {
		val trimmed = content.trim()
		if (trimmed.isEmpty()) return
		currentHomeworkId = homeworkId
		model.enqueuePost(
			"/Futurev2/Comment/addComment",
			jsonObjectOf(
				"courseid" to courseId,
				"content" to trimmed,
				"contentid" to homeworkId,
				"contenttype" to 4,
				"replyid" to "0",
				"anonymous" to 0,
				"attachment" to emptyList<String>().toJsonArray(),
				"firstdepthid" to "0",
				"id" to "",
				"toid" to "",
			),
			ADD_HOMEWORK_COMMENT,
		)
	}

	fun likeHomeworkComment(commentId: String, homeworkId: String) {
		if (commentId.isBlank()) return
		currentHomeworkId = homeworkId
		model.enqueuePost(
			"/Futurev2/Comment/like",
			jsonObjectOf("id" to commentId),
			LIKE_HOMEWORK_COMMENT,
		)
	}

	fun getTestpaperList(courseId: String) {
		testpaperUiState.value = UiState.Loading
		model.enqueuePost(
			"/FutureV2/CourseMeans/getCourseContent",
			courseContentBody(courseId, kotlinx.serialization.json.JsonPrimitive(6)),
			GET_TESTPAPER_LIST,
		)
	}

	fun getNoticeList(courseId: String) {
		noticeUiState.value = UiState.Loading
		model.enqueuePost(
			"/FutureV2/CourseMeans/getCourseContent",
			courseContentBody(courseId, kotlinx.serialization.json.JsonPrimitive(7)),
			GET_NOTICE_LIST,
		)
	}

	fun getNoticeDetail(courseId: String, notifyId: String) {
		_noticeDetail.value = null
		model.enqueuePost(
			"/Futurev2/CourseNotify/query",
			jsonObjectOf("courseid" to courseId, "id" to notifyId),
			GET_NOTICE_DETAIL,
		)
	}

	fun getTopicList(courseId: String) {
		topicUiState.value = UiState.Loading
		model.enqueuePost(
			"/FutureV2/CourseMeans/getCourseContent",
			courseContentBody(courseId, kotlinx.serialization.json.JsonPrimitive(5)),
			GET_TOPIC_LIST,
		)
	}

	fun getTopicDetail(courseId: String, topicId: String) {
		_topicDetail.value = null
		model.enqueuePost(
			"/FutureV2/CourseTopic/query",
			jsonObjectOf("courseid" to courseId, "id" to topicId),
			GET_TOPIC_DETAIL,
		)
	}

	fun getAttendanceList(courseId: String) {
		attendanceUiState.value = UiState.Loading
		model.enqueuePost(
			"/SummaryApi/attence",
			jsonObjectOf("courseid" to courseId, "page" to 1, "size" to 50),
			GET_ATTENDANCE_LIST,
		)
		model.enqueuePost(
			"/AttenceApi/getNotFinishAttence",
			jsonObjectOf("courseid" to courseId),
			GET_NOT_FINISH_ATTENDANCE,
		)
	}

	fun checkin(courseId: String, code: String) {
		model.enqueuePost(
			"/AttenceApi/checkin",
			jsonObjectOf("courseid" to courseId, "code" to code.trim()),
			CHECKIN,
		)
	}

	fun getGradeInfo(courseId: String) {
		gradeUiState.value = UiState.Loading
		model.enqueuePost(
			"/Futurev2/ClassGrade/getGradeModuleList",
			jsonObjectOf("classid" to courseId),
			GET_GRADE_MODULES,
		)
		model.enqueuePost(
			"/Futurev2/ClassGrade/getStudentGradeProportionList",
			jsonObjectOf("classid" to courseId),
			GET_GRADE_PROPORTIONS,
		)
	}

	fun selectGradeModule(courseId: String, moduleId: String) {
		if (moduleId.isBlank()) return
		_selectedGradeModuleId.value = moduleId
		gradeUiState.value = UiState.Loading
		model.enqueuePost(
			"/Futurev2/ClassGrade/getStudentGradeInfo",
			jsonObjectOf("classid" to courseId, "grademoduleid" to moduleId),
			GET_GRADE_INFO,
		)
	}

	fun getLearningAnalytics(courseId: String) {
		analyticsUiState.value = UiState.Loading
		model.enqueuePost(
			"/AnalysisApi/getOnlyData",
			jsonObjectOf("courseid" to courseId),
			GET_LEARNING_ANALYTICS,
		)
	}

	private fun isTotalGradeModuleSelected(): Boolean {
		val current = _gradeModules.value.firstOrNull { it.getString("id") == _selectedGradeModuleId.value }
		val displayType = current?.getString("displayType") ?: current?.getInteger("displayType")?.toString()
		return displayType == "0"
	}

	override fun onCleared() {
		model.dispose()
	}

	companion object {
		private const val ANON_UID = "MDAwMDAwMDAwMA"
		private const val GET_SEMESTER_LIST = 0
		private const val GET_SEMESTER_COURSES = 1
		private const val GET_TODO_LIST = 2
		private const val GET_MESSAGE_LIST = 3
		private const val GET_UNREAD_COUNT = 4
		private const val GET_USER_INFO = 5
		private const val JOIN_COURSE = 6
		private const val TODO_FINISH = 7
		private const val TODO_IGNORE = 8
		private const val GET_COURSEWARE_LIST = 9
		private const val GET_HOMEWORK_LIST = 10
		private const val GET_HOMEWORK_DETAIL = 11
		private const val GET_TESTPAPER_LIST = 12
		private const val GET_NOTICE_LIST = 13
		private const val GET_NOTICE_DETAIL = 14
		private const val GET_TOPIC_LIST = 15
		private const val GET_TOPIC_DETAIL = 16
		private const val GET_ATTENDANCE_LIST = 17
		private const val CHECKIN = 18
		private const val GET_GRADE_INFO = 19
		private const val GET_COURSE_USER_INFO = 20
		private const val GET_HOMEWORK_SIMPLE = 21
		private const val GET_HANDUP_HOMEWORK = 22
		private const val UPLOAD_HOMEWORK_FILE = 23
		private const val SUBMIT_HOMEWORK = 24
		private const val GET_HOMEWORK_COMMENTS = 25
		private const val ADD_HOMEWORK_COMMENT = 26
		private const val LIKE_HOMEWORK_COMMENT = 27
		private const val GET_NOT_FINISH_ATTENDANCE = 28
		private const val GET_GRADE_MODULES = 29
		private const val GET_GRADE_PROPORTIONS = 30
		private const val GET_LEARNING_ANALYTICS = 31

		const val MAX_UPLOAD_BYTES: Long = 20L * 1024L * 1024L

		private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

		private fun courseKey(item: JsonObject): String? =
			item.getString("id")?.takeIf { it.isNotBlank() }
				?: item.getString("courseid")?.takeIf { it.isNotBlank() }

		/** 构建提交作业接口 `/HomeworkApi/submitHomework` 的 JSON 载荷 */
		internal fun buildSubmitHomeworkPayload(
			homeworkId: String,
			attachmentIds: List<String>,
			comment: String,
		): JsonObject = jsonObjectOf(
			"homeworkid" to homeworkId,
			"attachment" to attachmentIds.filter { it.isNotBlank() }.joinToString("|"),
			"comment" to comment.trim(),
		)

		/**
		 * 规范化课堂派作业状态码（对齐前端 `Homework.cec2de23.js`）：
		 * - `"0"`：未提交
		 * - `"1"`：已提交
		 * - `"2"`：已批改（含得分）
		 * - `"3"`：已打回 / 需重新提交
		 * - `"4"`：成绩未公布
		 */
		internal fun resolveHomeworkStatusCode(item: JsonObject): String =
			(item.getString("mstatus") ?: item.getInteger("mstatus")?.toString())?.trim().orEmpty()

		/** 判断截止时间戳（兼容秒/毫秒）是否已过期 */
		internal fun isHomeworkOverdue(deadlineTimestamp: Long?, nowMillis: Long = System.currentTimeMillis()): Boolean {
			if (deadlineTimestamp == null || deadlineTimestamp <= 0L) return false
			val deadlineMillis = if (deadlineTimestamp > 10_000_000_000L) deadlineTimestamp else deadlineTimestamp * 1000L
			return nowMillis > deadlineMillis
		}

		/** 组装附件副标题元数据（扩展名 · 大小） */
		internal fun formatAttachmentMeta(attachment: JsonObject): String {
			val ext = attachment.getString("ext_type")
				?.ifBlank { null }
				?.uppercase()
				?: attachment.getString("name")
					?.substringAfterLast('.', "")
					?.takeIf { it.isNotBlank() && it.length <= 8 }
					?.uppercase()
					.orEmpty()
			val size = attachment.getString("size").orEmpty()
			return listOf(ext, size).filter { it.isNotBlank() }.joinToString(" · ")
		}

		/** 判断是否为资料文件夹或章节节点（对齐 `ClassDetail` 中 `item_type == "3"` / `"2"`） */
		internal fun isCoursewareFolder(item: JsonObject): Boolean {
			val itemType = (item.getString("item_type") ?: item.getInteger("item_type")?.toString())?.trim()
			return itemType == "3" || itemType == "2"
		}

		/**
		 * 解包 `/HomeworkApi/getHandupHomework` 原始响应中的学生提交对象：
		 * 服务端返回双层嵌套 `response.data.data`，同时兼容单层 `response.data`。
		 */
		internal fun extractHandupSubmission(response: JsonObject?): JsonObject? {
			if (response == null) return null
			val outer = response.getJsonObject("data") ?: return null
			return outer.getJsonObject("data")
				?: outer.takeIf { it.containsKey("mstatus") || it.containsKey("attachment") }
		}

		/**
		 * 解包 `/HomeworkApi/getHandupHomework` 原始响应中的作业元信息：
		 * 服务端返回 `response.data.homework`，同时兼容单层 `response.homework`。
		 */
		internal fun extractHandupHomeworkInfo(response: JsonObject?): JsonObject? {
			if (response == null) return null
			return response.getJsonObject("data")?.getJsonObject("homework")
				?: response.getJsonObject("homework")
		}

		/** 解析附件主 URL（兼容 `url` / `rurl` / `src`） */
		internal fun resolveAttachmentUrl(attachment: JsonObject): String? =
			normalizeUrl(
				attachment.getString("url")?.ifBlank { null }
					?: attachment.getString("rurl")?.ifBlank { null }
					?: attachment.getString("src"),
			)

		/** 解析附件缩略图 URL（优先 `thumb_src`，回退到 `src` / `url` / `rurl`） */
		internal fun resolveAttachmentThumbUrl(attachment: JsonObject): String? =
			normalizeUrl(
				attachment.getString("thumb_src")?.ifBlank { null }
					?: attachment.getString("src")?.ifBlank { null }
					?: attachment.getString("url")?.ifBlank { null }
					?: attachment.getString("rurl"),
			)

		/** 判断附件是否为常见图片类型（优先识别课堂派返回的 `isPic` 字段） */
		internal fun isImageAttachment(attachment: JsonObject): Boolean {
			val isPic = (attachment.getString("isPic") ?: attachment.getInteger("isPic")?.toString())?.trim()
			if (isPic == "1" || isPic.equals("true", ignoreCase = true)) return true
			val ext = (attachment.getString("ext_type")
				?.ifBlank { null }
				?: attachment.getString("ext")?.ifBlank { null }
				?: attachment.getString("name")?.substringAfterLast('.', ""))
				?.lowercase()
				.orEmpty()
			return ext in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp")
		}

		/** 规范化课堂派返回的相对路径或协议相对 URL */
		internal fun normalizeUrl(raw: String?): String? {
			val trimmed = raw?.trim().orEmpty()
			if (trimmed.isEmpty()) return null
			return when {
				trimmed.startsWith("https://", ignoreCase = true) ||
					trimmed.startsWith("http://", ignoreCase = true) -> trimmed
				trimmed.startsWith("//") -> "https:$trimmed"
				trimmed.startsWith("/") -> "https://www.ketangpai.com$trimmed"
				else -> trimmed
			}
		}

		/** 解析 `/SummaryApi/attence` 的考勤列表（优先读取 `data.data`） */
		internal fun extractAttendanceList(dataObj: JsonObject?): List<JsonObject> {
			if (dataObj == null) return emptyList()
			return dataObj.getJsonArray("data")?.jsonObjects()
				?: extractList(dataObj)
		}

		/** 解析 `/SummaryApi/attence` 的汇总统计字段 */
		internal fun extractAttendanceSummary(dataObj: JsonObject?): AttendanceSummary {
			if (dataObj == null) return AttendanceSummary(0, 0, 0, 0, 0, 0)
			fun intField(vararg keys: String): Int {
				for (key in keys) {
					val value = dataObj.getInteger(key)
					if (value != null) return value
					val str = dataObj.getString(key)?.toIntOrNull()
					if (str != null) return str
				}
				return 0
			}
			val listSize = extractAttendanceList(dataObj).size
			val totalRaw = intField("total")
			val leave = if (dataObj.containsKey("totalPleaseCount")) {
				intField("totalPleaseCount")
			} else {
				intField("pleaseCount")
			}
			return AttendanceSummary(
				total = if (totalRaw > 0) totalRaw else listSize,
				present = intField("attenceCount"),
				late = intField("lateCount"),
				absent = intField("absentCount"),
				leave = leave,
				leaveEarly = intField("leaveEarlyCount"),
			)
		}

		/** 提取 `/Futurev2/ClassGrade/getGradeModuleList` 默认选中的模块（优先总成绩 `displayType == "0"`） */
		internal fun findDefaultGradeModule(modules: List<JsonObject>): JsonObject? =
			modules.firstOrNull { module ->
				val displayType = (module.getString("displayType") ?: module.getInteger("displayType")?.toString())?.trim()
				val typeenum = (module.getString("typeenum") ?: module.getInteger("typeenum")?.toString())?.trim()
				displayType == "0" || typeenum == "0" || module.getString("title") == "总成绩"
			} ?: modules.firstOrNull()

		/** 提取 `/Futurev2/ClassGrade/getStudentGradeInfo` 的 `statistics` 字符串列表 */
		internal fun extractGradeStatistics(data: JsonObject?): List<String> =
			data?.getJsonArray("statistics")
				?.map { (it as? JsonPrimitive)?.contentOrNull.orEmpty() }
				.orEmpty()

		/**
		 * 格式化单条成绩记录的显示分数：
		 * - 若未公布（`display == "0"` 或 `studentGrade == "未公布"`），返回 `null`（由 UI 显示本地化文案）
		 * - 当 `gradeLevelDisplay != "1"` 且 `fullScore > 0` 时显示 `studentGrade/fullScore`
		 */
		internal fun formatGradeItemScore(item: JsonObject, gradeLevelDisplay: String?): String? {
			val display = (item.getString("display") ?: item.getInteger("display")?.toString())?.trim()
			val gradeElem = item["studentGrade"]
			val rawGrade = (gradeElem as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
			if (display == "0" || rawGrade == "未公布") return null
			if (rawGrade.isBlank()) return null
			val fullScore = (item["fullScore"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
			val hasPositiveFull = (fullScore.toDoubleOrNull() ?: 0.0) > 0.0
			return if (gradeLevelDisplay != "1" && hasPositiveFull) {
				"$rawGrade/$fullScore"
			} else {
				rawGrade
			}
		}

		/**
		 * 解析 `/AnalysisApi/getOnlyData` 响应中的个人学情分析数据（仅提取非 PII 统计字段）。
		 */
		internal fun parseLearningAnalytics(data: JsonObject?): KetangpaiLearningAnalytics? {
			if (data == null) return null
			val userObj = data.getJsonObject("user")
			val listObj = data.getJsonObject("list")
			if (userObj == null && listObj == null) return null

			fun JsonObject?.raw(key: String): String =
				(this?.get(key) as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()

			fun JsonObject?.intVal(key: String): Int =
				raw(key).toIntOrNull() ?: raw(key).toDoubleOrNull()?.toInt() ?: 0

			fun JsonObject?.doubleVal(key: String): Double =
				raw(key).toDoubleOrNull() ?: 0.0

			fun parseProgress(obj: JsonObject?): LearningProgressStat = LearningProgressStat(
				finished = obj.intVal("learnFinished"),
				total = obj.intVal("totalCount"),
				progress = obj.intVal("progress").coerceIn(0, 100),
				studyLength = obj.raw("studyLength").ifBlank { "00:00:00" },
			)

			val userCheck = userObj?.getJsonObject("user_check")
			val userSummary = userObj?.getJsonObject("user_summary")
			val radar = listObj?.getJsonObject("radar")
			val radarSelf = radar?.getJsonObject("self")
			val radarAvg = radar?.getJsonObject("avg")
			val hw = listObj?.getJsonObject("homework")
			val test = listObj?.getJsonObject("test")
			val interactive = listObj?.getJsonObject("interactive")
			val topic = listObj?.getJsonObject("topic") ?: listObj?.getJsonObject("discuss")

			return KetangpaiLearningAnalytics(
				attendanceSummary = userSummary.raw("attendance").ifBlank { "0/0" },
				participationSummary = userSummary.raw("participation").ifBlank { "0/0" },
				performanceSummary = userSummary.raw("performance").ifBlank { "0" },
				check = LearningCheckStat(
					present = userCheck.intVal("checkInCount"),
					late = userCheck.intVal("lateCount"),
					absent = userCheck.intVal("absenceCount"),
					leave = userCheck.intVal("pleaseCount"),
				),
				rates = LearningRateComparison(
					attendanceSelf = radarSelf.doubleVal("attenceRate"),
					attendanceAvg = radarAvg.doubleVal("attenceRate"),
					handupSelf = radarSelf.doubleVal("handupRate"),
					handupAvg = radarAvg.doubleVal("handupRate"),
					interactSelf = radarSelf.doubleVal("interactRate"),
					interactAvg = radarAvg.doubleVal("interactRate"),
					topicSelf = radarSelf.doubleVal("topicRate"),
					topicAvg = radarAvg.doubleVal("topicRate"),
					performStarSelf = radarSelf.doubleVal("performStar"),
					performStarAvg = radarAvg.doubleVal("performStar"),
				),
				courseware = parseProgress(listObj?.getJsonObject("courseware")),
				material = parseProgress(listObj?.getJsonObject("material")),
				interactCourseware = parseProgress(listObj?.getJsonObject("interactCourseware")),
				homework = LearningTaskStat(
					completed = hw.intVal("homework_for"),
					total = hw.intVal("homework_num"),
					average = hw.raw("homework_average").ifBlank { "--" },
				),
				test = LearningTaskStat(
					completed = test.intVal("test_for"),
					total = test.intVal("test_num"),
					average = test.raw("test_average").ifBlank { "--" },
				),
				interactive = LearningInteractiveStat(
					participationRate = interactive.doubleVal("participation"),
					interactiveRate = interactive.doubleVal("interactive"),
					accuracyRate = interactive.doubleVal("interactive_success"),
					rushAnswerRate = interactive.doubleVal("answer"),
					questions = interactive.intVal("questions"),
					barrage = interactive.intVal("barrage"),
				),
				topic = LearningTopicStat(
					posts = topic.intVal("discuss_num"),
					replies = topic.intVal("reply_num"),
					likes = topic.intVal("give_num"),
					essence = topic.intVal("essence_num"),
				),
			)
		}

		/** 兼容课堂派返回数组、`data.list`、`data.lists` 等包装形态 */
		internal fun extractList(element: JsonElement?): List<JsonObject> = when (element) {
			is JsonArray -> element.jsonObjects()
			is JsonObject -> {
				element.getJsonArray("list")?.jsonObjects()
					?: element.getJsonArray("lists")?.jsonObjects()
					?: element.getJsonArray("records")?.jsonObjects()
					?: element.getJsonArray("rows")?.jsonObjects()
					?: emptyList()
			}
			else -> emptyList()
		}

		/** 兼容秒级与毫秒级 Unix 时间戳格式化 */
		internal fun formatTimestamp(timestamp: Long?): String {
			if (timestamp == null || timestamp <= 0L) return ""
			val unit = if (timestamp > 10_000_000_000L) TimeUnit.MILLISECONDS else TimeUnit.SECONDS
			return DateTimeManager.toDateTimeString(timestamp, formatter, unit)
		}

		internal fun getTermColor(term: String?): Color = when {
			term == null -> Color(0xFF1565C0)
			term.contains("秋") || term.contains("一") || term.endsWith("1") -> Color(0xFF1A237E)
			term.contains("春") || term.contains("二") || term.endsWith("2") -> Color(0xFF1B5E20)
			term.contains("夏") || term.contains("三") || term.endsWith("3") -> Color(0xFFB71C1C)
			else -> Color(0xFF37474F)
		}

		internal fun getCourseSubtitle(item: JsonObject): String {
			val semester = item.getString("semester").orEmpty()
			val termRaw = item.getString("term").orEmpty()
			val termLabel = when (termRaw) {
				"1" -> "第1学期"
				"2" -> "第2学期"
				"3" -> "第3学期"
				else -> termRaw
			}
			return listOf(semester, termLabel).filter { it.isNotBlank() }.joinToString(" ")
		}

		internal fun getTimestampField(item: JsonObject, vararg keys: String): Long? {
			for (key in keys) {
				val value = item.getLong(key)
				if (value != null && value > 0L) return value
				val strValue = item.getString(key)?.toLongOrNull()
				if (strValue != null && strValue > 0L) return strValue
			}
			return null
		}
	}
}
