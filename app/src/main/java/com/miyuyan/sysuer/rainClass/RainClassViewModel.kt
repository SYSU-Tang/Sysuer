package com.miyuyan.sysuer.rainClass

import android.app.Application
import android.os.Environment
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.api.DownloadManager
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getBooleanValue
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.model.RainClassModel
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class RainClassViewModel(application: Application) : AndroidViewModel(application) {
	private val model = RainClassModel(application)
	private val _courseList = MutableStateFlow<List<JsonObject>>(emptyList())
	val courseList = _courseList.asStateFlow()
	val courseUiState = model.getUiState(GET_COURSE_LIST)

	private val _examList = MutableStateFlow<List<JsonObject>>(emptyList())
	val examList = _examList.asStateFlow()
	val examsUiState = model.getUiState(GET_EXAMS_LIST)

	private val _examInfo = MutableStateFlow<JsonObject?>(null)
	val examInfo = _examInfo.asStateFlow()
	val examInfoUiState = model.getUiState(GET_EXAM_INFO)

	private val _problemList = MutableStateFlow<List<JsonObject>>(emptyList())
	val problemList = _problemList.asStateFlow()
	val problemUiState = model.getUiState(GET_PROBLEM_INFO)

	private val _studyLogList = MutableSharedFlow<List<JsonObject>>(1)
	val studyLogList = _studyLogList.asSharedFlow()
//	val _studyLogUiState = model.getUiState(GET_STUDY_LOG)

	private val _hasMore = MutableStateFlow(false)
	val hasMore = _hasMore.asStateFlow()

	private val _studyLogStatus = MutableSharedFlow<JsonObject>(1)
	val studyLogStatus = _studyLogStatus.asSharedFlow()

	private val _userInfo = MutableStateFlow<JsonObject?>(null)
	val userInfo = _userInfo.asStateFlow()
	private val _isLoginRequired = MutableStateFlow(false)
	val isLoginRequired = _isLoginRequired.asStateFlow()
	val userUiState = model.getUiState(GET_USER_INFO)

	private val _courseInfo = MutableStateFlow<JsonObject?>(null)
	val courseInfo = _courseInfo.asStateFlow()
	val courseInfoUiState = model.getUiState(GET_CLASSROOM_INFO)
	private val courseInfoGuard = LoadGuard<String>()
	private var pendingCourseInfoId: String? = null

	private val _chapterList = MutableStateFlow<List<JsonObject>>(emptyList())
	val chapterList = _chapterList.asStateFlow()
	val chapterUiState = model.getUiState(GET_CHAPTER)
	private val chapterGuard = LoadGuard<String>()
	private var pendingChapterCourseId: String? = null

	// 学习日志缓存提升至 ViewModel，避免子 Tab 切走销毁后重拉
	val studyLogSections: SnapshotStateMap<Int, SnapshotStateList<SectionData>> = mutableStateMapOf()
	val studyLogUiStates: SnapshotStateMap<Int, UiState> = mutableStateMapOf()
	private val studyLogGuards = mutableMapOf<Triple<String, Int, Int>, LoadGuard<Unit>>()
	private var pendingStudyLogKey: Triple<String, Int, Int>? = null

	/** 正在下载的课件叶子 id 集合，用于在列表项上显示进度 */
	private val _downloadingLeafIds = MutableStateFlow<Set<Long>>(emptySet())
	val downloadingLeafIds = _downloadingLeafIds.asStateFlow()

	/** 提示消息 */
	private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
	val toastEvent = _toastEvent.asSharedFlow()

	/** 无法直接下载时需要跳转浏览器的地址 */
	private val _browserEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
	val browserEvent = _browserEvent.asSharedFlow()

	private val _loginRequired = MutableSharedFlow<Unit>()
	val loginRequired = _loginRequired.asSharedFlow()

	init {
		viewModelScope.launch {
			model.message.collect { [what, response] ->
				when (what) {
					GET_COURSE_LIST -> if (response.containsKey("errcode") && response.getInteger("errcode") == 401002) {
						_loginRequired.tryEmit(Unit)
						courseUiState.value = UiState.Error
					} else if (response.containsKey("errcode") && response.getInteger("errcode") == 0) {
						response.getJsonObject("data")?.getJsonArray("list")?.let { list ->
							courseUiState.value =
								if (list.isEmpty()) UiState.Empty else UiState.Content
							_courseList.value = list.jsonObjects()
						}
					}

					GET_EXAMS_LIST -> {
						if (response.containsKey("errcode") && response.getInteger("errcode") == 401002) {
							_loginRequired.tryEmit(Unit)
							examsUiState.value = UiState.Error
						} else if (response.containsKey("code") && response.getInteger("code") == 0) {
							response.getJsonObject("data")?.getJsonArray("upcomingExam")
								?.let { upcoming ->
									examsUiState.value =
										if (upcoming.isEmpty()) UiState.Empty else UiState.Content
									_examList.value = upcoming.jsonObjects()
								}
						}
					}

					GET_EXAM_INFO -> if (response.containsKey("success") && response.getBoolean("success") == true) {
						_examInfo.value = response.getJsonObject("data")
					}

					GET_PROBLEM_INFO -> if (response.containsKey("errcode") && response.getInteger("errcode") == 0) {
						response.getJsonObject("data")?.getJsonArray("problems")?.let {
							if (it.isEmpty()) UiState.Empty else UiState.Content
							_problemList.value = it.jsonObjects()
						}
					}

					GET_USER_INFO -> {
						userUiState.value = UiState.Content
						if (response.containsKey("op") && response.getString("op") == "web_redirect") {
							_isLoginRequired.value = true
						} else {
							_userInfo.value =
								response.getJsonObject("data")?.getJsonObject("user_profile")
							_isLoginRequired.value = false
						}
					}

					GET_CLASSROOM_INFO -> {
						if (response.containsKey("errcode") && response.getInteger("errcode") == 0) {
							pendingCourseInfoId?.let { courseInfoGuard.markLoaded(it) }
							_courseInfo.value = response.getJsonObject("data")
							courseInfoUiState.value = UiState.Content
						} else {
							pendingCourseInfoId?.let { courseInfoGuard.markFailed(it) }
						}
					}

					GET_STUDY_LOG -> {
						if (response.containsKey("errcode") && response.getInteger("errcode") == 401002) {
							pendingStudyLogKey?.let { studyLogGuards[it]?.markFailed(Unit) }
							_loginRequired.tryEmit(Unit)
						} else if (response.containsKey("errcode") && response.getInteger("errcode") == 0) {
							pendingStudyLogKey?.let { studyLogGuards[it]?.markLoaded(Unit) }
							response.getJsonObject("data")?.let { data ->
								data.getJsonArray("activities")?.jsonObjects()
									?.let { _studyLogList.tryEmit(it) }
								_hasMore.value = data.getBooleanValue("has_more", false)
							}
						} else {
							pendingStudyLogKey?.let { studyLogGuards[it]?.markFailed(Unit) }
						}
					}

					GET_STUDY_LOG_STATUS -> {
						response.getJsonObject("data")?.let { _studyLogStatus.tryEmit(it) }
					}

					GET_CHAPTER -> {
						if (response.containsKey("success") && response.getBoolean("success") == true) {
							pendingChapterCourseId?.let { chapterGuard.markLoaded(it) }
							response.getJsonObject("data")?.getJsonArray("course_chapter")
								?.jsonObjects()?.let { chapters ->
									chapterUiState.value =
										if (chapters.isEmpty()) UiState.Empty else UiState.Content
									_chapterList.value = chapters
								}
						} else {
							pendingChapterCourseId?.let { chapterGuard.markFailed(it) }
						}
					}
				}
			}
		}
	}

	companion object {
		const val GET_COURSE_LIST: Int = 0
		const val GET_USER_INFO: Int = 1
		const val GET_EXAMS_LIST: Int = 2
		const val GET_EXAM_INFO: Int = 3
		const val GET_CLASSROOM_INFO: Int = 4
		const val GET_PROBLEM_INFO: Int = 5
		const val GET_STUDY_LOG: Int = 6
		const val GET_STUDY_LOG_STATUS: Int = 7
		const val GET_CHAPTER: Int = 8
		const val GET_LEAF_INFO: Int = 9

		/** 可当作可下载文件后缀的判定表 */
		private val FILE_EXTENSIONS = listOf(
				"pdf", "ppt", "pptx", "doc", "docx", "xls", "xlsx", "zip", "rar", "7z",
				"txt", "mp4", "m4v", "mp3", "jpg", "jpeg", "png",
		)

		internal fun findFileUrl(contentInfo: JsonObject): String? {
			val queue = ArrayDeque<JsonElement>().apply { add(contentInfo) }
			while (queue.isNotEmpty()) {
				when (val node = queue.removeFirst()) {
					is JsonObject -> queue.addAll(node.values)
					is JsonArray -> queue.addAll(node)
					is JsonPrimitive -> {
						if (node.isString) {
							val value = node.content
							if ((value.startsWith("https://", ignoreCase = true) ||
									value.startsWith("http://", ignoreCase = true)) &&
								value.isFileUrl()
							) {
								return value
							}
						}
					}
				}
			}
			return null
		}

		private fun String.isFileUrl(): Boolean {
			val path = substringBefore('?').substringBefore('#')
			return FILE_EXTENSIONS.any { path.endsWith(".$it", ignoreCase = true) }
		}

		val STUDY_LOG_TYPES = mapOf(
				0 to -1,  // 全部日志
				1 to 14,  // 课堂
				2 to 15,  // 线上学习
				3 to 5,   // 试卷
				4 to 9    // 公告
		)

		fun getStudyLogTypeText(type: Int?): String = when (type) {
			14 -> "课堂"
			15 -> "线上学习"
			5 -> "试卷"
			9 -> "公告"
			16 -> "课件"
			19 -> "作业"
			else -> "其他"
		}

		fun getLeafTypeText(type: Int?): String = when (type) {
			3 -> "课件"
			4 -> "视频"
			5 -> "试卷"
			6 -> "作业"
			7 -> "讨论"
			else -> "其他"
		}

		fun getLeafTypeIcon(type: Int?): Int = when (type) {
			3 -> R.drawable.book
			4 -> R.drawable.voice
			5 -> R.drawable.exam
			6 -> R.drawable.todo
			7 -> R.drawable.forum
			else -> R.drawable.course
		}

		fun formatTerm(term: Int?): String = term?.let {
			"${term / 100} ${
				when (val semester = term % 100) {
					1 -> "秋"
					2 -> "春"
					3 -> "夏"
					else -> "$semester"
				}
			}"
		} ?: ""

		fun getTermColor(term: Int?): Color = Color(term?.let {
			when (term % 100) {
				1 -> 0xFF1A237E // 秋季 - 深蓝
				2 -> 0xFF1B5E20 // 春季 - 深绿
				3 -> 0xFFB71C1C // 夏季 - 深红
				else -> 0xFF424242
			}
		} ?: 0xFF212121)

		val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
		fun formatTimestampSecond(timestamp: Long?): String = timestamp?.let {
			DateTimeManager.toDateTimeString(
					timestamp, formatter, TimeUnit.SECONDS
			)
		} ?: ""

		fun formatTimestampMillie(timestamp: Long?): String =
			timestamp?.let { DateTimeManager.toDateTimeString(timestamp) } ?: ""
	}

	fun getCourseList() {
		model.enqueue("v2/api/web/courses/list?identity=2", GET_COURSE_LIST)
	}

	fun getUserInfo() {
		model.enqueue("v/course_meta/user_info", GET_USER_INFO)
	}

	fun getExams() {
		model.enqueue("api/v3/classroom/on-lesson-upcoming-exam", GET_EXAMS_LIST)
	}

	fun getExamInfo(examId: Int, classroomId: Int) {
		model.enqueue("v/exam/cover?exam_id=$examId&classroom_id=$classroomId", GET_EXAM_INFO)
	}

	fun getCourseInfo(courseId: String, force: Boolean = false) {
		if (!courseInfoGuard.tryStart(courseId, force)) return
		pendingCourseInfoId = courseId
		model.enqueue("v2/api/web/classrooms/$courseId?role=5", GET_CLASSROOM_INFO)
	}

	fun getProblem(examId: Int) {
		model.enqueueUrl(
				"https://examination.xuetangx.com/exam_room/show_paper?exam_id=$examId",
				code = GET_PROBLEM_INFO
		)
	}

	fun getStudyLog(courseId: String, type: Int, page: Int = 0, force: Boolean = false) {
		val key = Triple(courseId, type, page)
		if (!studyLogGuards.getOrPut(key) { LoadGuard() }.tryStart(Unit, force)) return
		pendingStudyLogKey = key
		model.enqueue(
				"v2/api/web/logs/learn/$courseId?actype=$type&page=$page&offset=20&sort=-1",
				GET_STUDY_LOG
		)
	}

	fun getStudyLogStatus(courseId: String, activityId: JsonArray) {
		model.enqueue(
				model.http.generateRequest(
						"https://${model.host}/mooc-api/v1/lms/learn/course/pub_new_pro",
						jsonObjectOf(
								"cid" to courseId, "new_id" to activityId
						).toString(),
						null
				).header("xtbz", "ykt").header("classroom-id", courseId)
					.header("x-csrftoken", model.cookieManager?.get(model.host, "csrftoken") ?: "")
					.build(), GET_STUDY_LOG_STATUS
		)
	}

	fun getChapter(courseId: String, force: Boolean = false) {
		if (!chapterGuard.tryStart(courseId, force)) return
		pendingChapterCourseId = courseId
		model.enqueue(
				model.http.generateRequest(
						"https://${model.host}/mooc-api/v1/lms/learn/course/chapter?cid=$courseId",
				).header("xtbz", "ykt").build(), GET_CHAPTER
		)
	}

	/**
	 * 下载课件（leaf_type = 3）。
	 *
	 * 雨课堂的课件叶子没有固定直链，流程为：
	 * 1. 请求 `leaf_info` 拿叶子详情，从 `content_info` 中找出文件直链；
	 * 2. 找到直链就直接下载到系统下载目录；
	 * 3. 找不到直链则回退到站内课件页，交给浏览器（已同步 Cookie）打开。
	 */
	fun downloadCourseware(classId: String, leaf: JsonObject) {
		val leafId = leaf.getLong("id") ?: return
		val leafName = leaf.getString("name") ?: "课件"
		if (leafId in _downloadingLeafIds.value) return
		_downloadingLeafIds.update { it + leafId }

		viewModelScope.launch {
			try {
				val response = fetchLeafInfo(classId, leafId)
				val contentInfo = response.getJsonObject("data")?.getJsonObject("content_info")
				val fileUrl = contentInfo?.let { findFileUrl(it) }
				if (fileUrl == null) {
					_downloadingLeafIds.update { it - leafId }
					_toastEvent.tryEmit(
							getApplication<Application>().getString(R.string.courseware_no_direct_link)
					)
					_browserEvent.tryEmit(
							"https://${model.host}/v2/web/lms/$classId/graph/$leafId"
					)
					return@launch
				}
				val path = "${
					Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
				}/${sanitizeFileName(leafName)}${fileUrl.extensionPart()}"
				DownloadManager.downloadFile(
						getApplication(),
						model.http.generateRequest(fileUrl, null, null)
							.header("xtbz", "ykt").build(),
						path,
						true,
						object : DownloadManager.DownloadListener {
							override fun onDownloadProgress(progress: Long, total: Long) {}

							override fun onDownloadComplete(path: String?) {
								viewModelScope.launch {
									_toastEvent.emit(
										"${
											getApplication<Application>().getString(R.string.download_complete)
										}: $path"
									)
									_downloadingLeafIds.update { it - leafId }
								}
							}

							override fun onDownloadError(code: Int, message: String?) {
								viewModelScope.launch {
									_toastEvent.emit(
										message
											?: getApplication<Application>().getString(R.string.download_error)
									)
									_downloadingLeafIds.update { it - leafId }
								}
							}
						})
			} catch (e: Exception) {
				_toastEvent.tryEmit(
					(e.message ?: getApplication<Application>().getString(R.string.download_error))
				)
				_downloadingLeafIds.update { it - leafId }
			}
		}
	}

	/** 拉取叶子详情（挂起，等待登录重试后的最终响应） */
	private suspend fun fetchLeafInfo(classId: String, leafId: Long): JsonObject =
		withContext(Dispatchers.IO) {
			model.executeAndWait(
				model.http.generateRequest(
						"https://${model.host}/mooc-api/v1/lms/learn/leaf_info/$classId/$leafId/?term=latest&classroom_id=$classId",
				).header("xtbz", "ykt").build(), GET_LEAF_INFO
			)
		}

	private fun String.extensionPart(): String {
		val path = substringBefore('?').substringBefore('#')
		val ext = path.substringAfterLast('.', "")
		return if (ext.isEmpty()) "" else ".$ext"
	}

	private fun sanitizeFileName(name: String): String =
		name.replace(Regex("""[\\/:*?"<>|\n\r\t]"""), "_").trim().ifEmpty { "课件" }
}