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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class RainClassViewModel(application: Application) : AndroidViewModel(application) {
	private val model = RainClassModel(application) {
		handleLoginRequired()
	}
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

	private val _isRefreshing = MutableStateFlow(false)
	val isRefreshing = _isRefreshing.asStateFlow()

	/** 未完成 / 讨论 / 公告专用活动列表（避免与学习日志分页互相覆盖） */
	private val _unfinishedList = MutableStateFlow<List<JsonObject>>(emptyList())
	val unfinishedList = _unfinishedList.asStateFlow()
	val unfinishedUiState = model.getUiState(GET_UNFINISHED)

	private val _discussionList = MutableStateFlow<List<JsonObject>>(emptyList())
	val discussionList = _discussionList.asStateFlow()
	val discussionUiState = model.getUiState(GET_DISCUSSIONS)

	private val _announcementList = MutableStateFlow<List<JsonObject>>(emptyList())
	val announcementList = _announcementList.asStateFlow()
	val announcementUiState = model.getUiState(GET_ANNOUNCEMENTS)

	private val _studyStat = MutableStateFlow<JsonObject?>(null)
	val studyStat = _studyStat.asStateFlow()

	private val _todoCount = MutableStateFlow<JsonObject?>(null)
	val todoCount = _todoCount.asStateFlow()

	private val _topicDetail = MutableStateFlow<JsonObject?>(null)
	val topicDetail = _topicDetail.asStateFlow()

	private val _topicComments = MutableStateFlow<List<JsonObject>>(emptyList())
	val topicComments = _topicComments.asStateFlow()

	private val _topicDetailLoading = MutableStateFlow(false)
	val topicDetailLoading = _topicDetailLoading.asStateFlow()

	private val _groupData = MutableStateFlow<JsonObject?>(null)
	val groupData = _groupData.asStateFlow()
	val groupUiState = model.getUiState(GET_GROUP_LIST)

	private val _mistakeStat = MutableStateFlow<JsonObject?>(null)
	val mistakeStat = _mistakeStat.asStateFlow()

	private val _mistakeList = MutableStateFlow<List<JsonObject>>(emptyList())
	val mistakeList = _mistakeList.asStateFlow()
	val mistakeUiState = model.getUiState(GET_MISTAKE_LIST)

	private val _scoreStat = MutableStateFlow<JsonObject?>(null)
	val scoreStat = _scoreStat.asStateFlow()

	private val _scoreDetail = MutableStateFlow<JsonObject?>(null)
	val scoreDetail = _scoreDetail.asStateFlow()
	val scoreUiState = model.getUiState(GET_SCORE_DETAIL)

	private val _materialFolders = MutableStateFlow<List<JsonObject>>(emptyList())
	val materialFolders = _materialFolders.asStateFlow()

	private val _materialFiles = MutableStateFlow<List<JsonObject>>(emptyList())
	val materialFiles = _materialFiles.asStateFlow()

	private val _materialSoftware = MutableStateFlow<List<JsonObject>>(emptyList())
	val materialSoftware = _materialSoftware.asStateFlow()
	val materialUiState = model.getUiState(GET_MATERIALS_FILES)

	/** 缓存每门课程的 (skuId, universityId)，供 todo_list / study_stat / 成绩单 等接口复用 */
	private val courseContextCache = mutableMapOf<String, Pair<Long, String?>>()

	private val _loginRequired = Channel<Unit>(Channel.CONFLATED)
	val loginRequired = _loginRequired.receiveAsFlow()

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
				when (what) {
					GET_COURSE_LIST -> {
						_isRefreshing.value = false
						if (response.containsKey("errcode") && response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
							courseUiState.value = UiState.Error
							handleLoginRequired()
						} else if (response.containsKey("errcode") && response.getInteger("errcode") == 0) {
							response.getJsonObject("data")?.getJsonArray("list")?.let { list ->
								courseUiState.value =
									if (list.isEmpty()) UiState.Empty else UiState.Content
								_courseList.value = list.jsonObjects()
							}
						}
					}

					GET_EXAMS_LIST -> {
						_isRefreshing.value = false
						if (response.containsKey("errcode") && response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
							examsUiState.value = UiState.Error
							handleLoginRequired()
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
							problemUiState.value = if (it.isEmpty()) UiState.Empty else UiState.Content
							_problemList.value = it.jsonObjects()
						}
					}

					GET_USER_INFO -> {
						userUiState.value = UiState.Content
						if ((response.containsKey("op") && response.getString("op") == "web_redirect") ||
							(response.containsKey("errcode") && response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE)
						) {
							handleLoginRequired()
						} else {
							val profile =
								response.getJsonObject("data")?.getJsonObject("user_profile")
							if (profile != null) {
								_userInfo.value = profile
								_isLoginRequired.value = false
							} else {
								handleLoginRequired()
							}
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
						if (response.containsKey("errcode") && response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
							pendingStudyLogKey?.let { studyLogGuards[it]?.markFailed(Unit) }
							handleLoginRequired()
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

					GET_UNFINISHED -> {
						if (response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
							unfinishedUiState.value = UiState.Error
							handleLoginRequired()
						} else if (response.getInteger("errcode") == 0) {
							val activities = response.getJsonObject("data")
								?.getJsonArray("activities")?.jsonObjects().orEmpty()
							val unfinished = filterUnfinished(activities)
							_unfinishedList.value = unfinished
							unfinishedUiState.value =
								if (unfinished.isEmpty()) UiState.Empty else UiState.Content
						} else {
							unfinishedUiState.value = UiState.Error
						}
					}

					GET_DISCUSSIONS -> {
						if (response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
							discussionUiState.value = UiState.Error
							handleLoginRequired()
						} else if (response.getBoolean("success") == true || response.getInteger("code") == 0) {
							val results = response.getJsonObject("data")
								?.getJsonArray("results")?.jsonObjects().orEmpty()
							_discussionList.value = results
							discussionUiState.value =
								if (results.isEmpty()) UiState.Empty else UiState.Content
						} else if (response.getInteger("errcode") == 0) {
							val activities = response.getJsonObject("data")
								?.getJsonArray("activities")?.jsonObjects().orEmpty()
							_discussionList.value = activities
							discussionUiState.value =
								if (activities.isEmpty()) UiState.Empty else UiState.Content
						} else {
							discussionUiState.value = UiState.Error
						}
					}

					GET_ANNOUNCEMENTS -> {
						if (response.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
							announcementUiState.value = UiState.Error
							handleLoginRequired()
						} else if (response.getBoolean("success") == true || response.getInteger("code") == 0) {
							val announcements = extractAnnouncements(response.getJsonObject("data"))
							_announcementList.value = announcements
							announcementUiState.value =
								if (announcements.isEmpty()) UiState.Empty else UiState.Content
						} else {
							announcementUiState.value = UiState.Error
						}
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
		const val GET_UNFINISHED: Int = 10
		const val GET_DISCUSSIONS: Int = 11
		const val GET_ANNOUNCEMENTS: Int = 12
		const val GET_EXERCISE_LIST: Int = 13
		const val GET_BASIC_INFO: Int = 14
		const val GET_SKU_LIST: Int = 15
		const val GET_STUDY_STAT: Int = 16
		const val GET_TODO_LIST: Int = 17
		const val GET_TOPIC_DETAIL: Int = 18
		const val GET_TOPIC_COMMENTS: Int = 19
		const val GET_GROUP_LIST: Int = 20
		const val GET_MISTAKE_STAT: Int = 21
		const val GET_MISTAKE_LIST: Int = 22
		const val GET_SCORE_STAT: Int = 23
		const val GET_SCORE_DETAIL: Int = 24
		const val GET_MATERIALS_FILES: Int = 25
		const val GET_MATERIALS_SOFTWARE: Int = 26
		const val GET_MATERIALS_FOLDERS: Int = 27

		/** 讨论区子 Tab 映射到 `/v/discussion/v2/topics/` 的 `ol` 参数（抓包确认：1=全部, 4=学习, 8=记分, 5=普通） */
		internal fun discussionOlForTab(tabIndex: Int): Int = when (tabIndex) {
			1 -> 4
			2 -> 8
			3 -> 5
			else -> 1
		}

		/** 合并精选与最新评论列表，按 id 去重保持顺序 */
		internal fun extractDiscussionComments(data: JsonObject?): List<JsonObject> {
			if (data == null) return emptyList()
			val seen = linkedMapOf<String, JsonObject>()
			listOf("good_comment_list", "new_comment_list").forEach { key ->
				data.getJsonObject(key)?.getJsonArray("results")?.jsonObjects().orEmpty().forEach { c ->
					val id = c.getString("id") ?: c.getLong("id")?.toString()
					if (id != null) seen.putIfAbsent(id, c)
				}
			}
			return seen.values.toList()
		}

		/** 解析 `/v/discussion/v2/announcements/` 返回列表（兼容 `data.data` 与 `data.results`） */
		internal fun extractAnnouncements(data: JsonObject?): List<JsonObject> {
			if (data == null) return emptyList()
			return data.getJsonArray("data")?.jsonObjects()
				?: data.getJsonArray("results")?.jsonObjects()
				?: emptyList()
		}

		/** 合并分组接口返回的三种分组数组 */
		internal fun extractGroupItems(groupData: JsonObject?): List<JsonObject> {
			if (groupData == null) return emptyList()
			return buildList {
				addAll(groupData.getJsonArray("team_list")?.jsonObjects().orEmpty())
				addAll(groupData.getJsonArray("self_chosen_group")?.jsonObjects().orEmpty())
				addAll(groupData.getJsonArray("activating_free_group")?.jsonObjects().orEmpty())
			}
		}

		/** 格式化文件大小 */
		internal fun formatFileSize(bytes: Long?): String {
			if (bytes == null || bytes <= 0L) return ""
			return when {
				bytes < 1024L -> "$bytes B"
				bytes < 1024L * 1024L -> "%.1f KB".format(bytes / 1024.0)
				else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
			}
		}

		/** 筛选未完成的学习活动 */
		internal fun filterUnfinished(activities: List<JsonObject>): List<JsonObject> =
			activities.filter { activity ->
				val unfinished = activity.getInteger("unfinished")
				val status = activity.getInteger("status")
				unfinished == 1 || (status != null && status in 0..1)
			}

		/** 判断活动是否已截止超时（兼容 `is_expired`、`deadline`、`score_deadline`、`end_time` 与 `content.score_d`） */
		internal fun isActivityOverdue(activity: JsonObject, nowMillis: Long): Boolean {
			if (activity.getBoolean("is_expired") == true) return true
			val deadline = activity.getLong("deadline")?.takeIf { it > 0L }
				?: activity.getLong("score_deadline")?.takeIf { it > 0L }
				?: activity.getLong("end_time")?.takeIf { it > 0L }
				?: activity.getJsonObject("content")?.getLong("score_d")?.takeIf { it > 0L }
				?: return false
			val deadlineMillis = if (deadline > 10_000_000_000L) deadline else deadline * 1000L
			return deadlineMillis < nowMillis
		}

		/** 按关键词筛选标题或内容 */
		internal fun filterActivitiesByQuery(
			activities: List<JsonObject>,
			query: String,
		): List<JsonObject> {
			if (query.isBlank()) return activities
			return activities.filter { item ->
				item.getString("title").orEmpty().contains(query, ignoreCase = true) ||
					item.getString("content").orEmpty().contains(query, ignoreCase = true)
			}
		}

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

		/** 递归收集章节树中全部课件叶子（`leaf_type == 3`），按 id 去重保持顺序 */
		internal fun collectCoursewareLeaves(chapterList: List<JsonObject>): List<JsonObject> {
			val result = linkedMapOf<Long, JsonObject>()
			chapterList.forEach { chapter ->
				val sectionLeaves = chapter.getJsonArray("section_leaf_list")?.jsonObjects().orEmpty()
				sectionLeaves.forEach { leaf ->
					val children = leaf.getJsonArray("leaf_list")?.jsonObjects().orEmpty()
					if (children.isEmpty()) {
						val id = leaf.getLong("id")
						if (id != null && leaf.getInteger("leaf_type") == 3) result.putIfAbsent(id, leaf)
					} else {
						children.forEach { child ->
							val id = child.getLong("id")
							if (id != null && child.getInteger("leaf_type") == 3) result.putIfAbsent(id, child)
						}
					}
				}
			}
			return result.values.toList()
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

	/** 从内置浏览器同步雨课堂 sessionid / csrftoken（适配网页登录后返回） */
	fun syncCookiesFromWebView(): Boolean {
		val webCm = android.webkit.CookieManager.getInstance()
		val raw = webCm.getCookie("https://www.yuketang.cn").orEmpty()
		if (raw.isBlank()) return false
		val cookies = raw.split(';').map { it.trim() }.filter { it.isNotEmpty() }
		val sessionCookie = cookies.firstOrNull { it.startsWith("sessionid=") } ?: return false
		val currentSession = model.cookieManager?.get(model.host, "sessionid").orEmpty()
		val incomingSession = sessionCookie.substringAfter("sessionid=")
		if (incomingSession.isBlank() || incomingSession == currentSession) return false
		model.cookieManager?.set(model.host, cookies.toMutableSet())
		_isLoginRequired.value = false
		getUserInfo()
		getCourseList()
		getExams()
		return true
	}

	fun getCourseList(refresh: Boolean = false) {
		if (refresh) _isRefreshing.value = true
		model.enqueue("v2/api/web/courses/list?identity=2", GET_COURSE_LIST)
	}

	fun getUserInfo() {
		model.enqueue("v/course_meta/user_info", GET_USER_INFO)
	}

	fun getExams(refresh: Boolean = false) {
		if (refresh) _isRefreshing.value = true
		model.enqueue("api/v3/classroom/on-lesson-upcoming-exam", GET_EXAMS_LIST)
	}

	private fun buildYktRequest(path: String, classId: String, universityId: String? = null) =
		model.http.generateRequest("https://${model.host}/$path")
			.header("xtbz", "ykt")
			.header("xt-agent", "web")
			.header("x-client", "web")
			.header("classroom-id", classId)
			.header("x-csrftoken", model.cookieManager?.get(model.host, "csrftoken") ?: "")
			.apply {
				val uvId = universityId?.takeIf { it.isNotBlank() }
					?: courseContextCache[classId]?.second
				if (!uvId.isNullOrBlank()) {
					header("uv-id", uvId)
					header("university-id", uvId)
				}
			}
			.build()

	/** 拉取并缓存课程上下文 `(skuId, universityId)`，供未完成/学习统计/成绩单接口共用 */
	suspend fun ensureCourseContext(classId: String): Pair<Long, String?> {
		courseContextCache[classId]?.let { if (it.first > 0L) return it }
		return withContext(Dispatchers.IO) {
			val basicResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/course/classroom/$classId/get_basic_info/?classroom_id=$classId&notSetParamsUvId=true",
						classId,
					),
					GET_BASIC_INFO,
				)
			}.getOrNull()
			val uvId = basicResp?.getJsonObject("data")?.getString("university_id")
				?: basicResp?.getJsonObject("data")?.getLong("university_id")?.toString()
			val skuResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/course/classroom/$classId/0/sku_list/?term=latest&classroom_id=$classId",
						classId,
						uvId,
					),
					GET_SKU_LIST,
				)
			}.getOrNull()
			val skuId = skuResp?.getJsonObject("data")
				?.getJsonArray("data_list")?.jsonObjects()
				?.firstOrNull()?.getLong("sku_id") ?: 0L
			val ctx = skuId to uvId
			if (skuId > 0L || !uvId.isNullOrBlank()) {
				courseContextCache[classId] = ctx
			}
			ctx
		}
	}

	/**
	 * 拉取未完成列表与学习统计（真实接口：`todo_list/?client_type=web` + `study_stat/`）。
	 * 若当前课程无有效 `skuId` 或接口失败，则回退 `logs/learn?actype=-1`。
	 */
	fun getUnfinishedActivities(courseId: String) {
		unfinishedUiState.value = UiState.Loading
		viewModelScope.launch {
			val [skuId, uvId] = ensureCourseContext(courseId)
			if (skuId > 0L) {
				val statResp = runCatching {
					model.executeAndWait(
						buildYktRequest(
							"c27/online_courseware/course/classroom/$courseId/$skuId/study_stat/",
							courseId,
							uvId,
						),
						GET_STUDY_STAT,
					)
				}.getOrNull()
				statResp?.getJsonObject("data")?.let { _studyStat.value = it }

				val todoResp = runCatching {
					model.executeAndWait(
						buildYktRequest(
							"c27/online_courseware/course/classroom/$courseId/$skuId/todo_list/?client_type=web",
							courseId,
							uvId,
						),
						GET_TODO_LIST,
					)
				}.getOrNull()
				val todoData = todoResp?.getJsonObject("data")
				if (todoResp?.getBoolean("success") == true && todoData != null) {
					_todoCount.value = todoData.getJsonObject("count")
					val items = todoData.getJsonArray("result")?.jsonObjects().orEmpty()
					_unfinishedList.value = items
					unfinishedUiState.value = if (items.isEmpty()) UiState.Empty else UiState.Content
					return@launch
				}
			}
			model.enqueue(
				"v2/api/web/logs/learn/$courseId?actype=-1&page=0&offset=100&sort=-1",
				GET_UNFINISHED,
			)
		}
	}

	/** 讨论区列表（真实接口：`/v/discussion/v2/topics/`，支持 `ol` 类型筛选与关键词搜索） */
	fun getDiscussions(courseId: String, ol: Int = 1, query: String = "") {
		discussionUiState.value = UiState.Loading
		val encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
		model.enqueue(
			buildYktRequest(
				"v/discussion/v2/topics/?limit=50&offset=0&cid=$courseId&ol=$ol&rank=1&name=$encoded",
				courseId,
			),
			GET_DISCUSSIONS,
		)
	}

	/** 加载讨论详情与评论列表 */
	fun loadTopicDetail(courseId: String, topicId: Long) {
		_topicDetailLoading.value = true
		_topicDetail.value = null
		_topicComments.value = emptyList()
		viewModelScope.launch {
			try {
				val detailResp = runCatching {
					model.executeAndWait(
						buildYktRequest("v/discussion/v2/topic/detail/$topicId/", courseId),
						GET_TOPIC_DETAIL,
					)
				}.getOrNull()
				val outerData = detailResp?.getJsonObject("data")
				_topicDetail.value = outerData?.getJsonObject("data") ?: outerData

				val commentsResp = runCatching {
					model.executeAndWait(
						buildYktRequest(
							"v/discussion/v2/comment/list/$topicId/?offset=0&limit=50&web=true",
							courseId,
						),
						GET_TOPIC_COMMENTS,
					)
				}.getOrNull()
				_topicComments.value = extractDiscussionComments(commentsResp?.getJsonObject("data"))
			} finally {
				_topicDetailLoading.value = false
			}
		}
	}

	/** 课程公告（真实接口：`/v/discussion/v2/announcements/?type=9`） */
	fun getAnnouncements(courseId: String, query: String = "") {
		announcementUiState.value = UiState.Loading
		val encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
		model.enqueue(
			buildYktRequest(
				"v/discussion/v2/announcements/?content=$encoded&cid=$courseId&limit=50&offset=0&type=9",
				courseId,
			),
			GET_ANNOUNCEMENTS,
		)
	}

	/** 课程分组列表（真实接口：`/group/student/get_all_group_list/`） */
	fun getGroups(courseId: String) {
		groupUiState.value = UiState.Loading
		viewModelScope.launch {
			val resp = runCatching {
				model.executeAndWait(
					buildYktRequest("group/student/get_all_group_list/?classroom_id=$courseId", courseId),
					GET_GROUP_LIST,
				)
			}.getOrNull()
			if (resp?.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
				groupUiState.value = UiState.Error
				handleLoginRequired()
				return@launch
			}
			val data = resp?.getJsonObject("data")
			if (resp?.getBoolean("success") == true && data != null) {
				_groupData.value = data
				val items = extractGroupItems(data)
				groupUiState.value = if (items.isEmpty()) UiState.Empty else UiState.Content
			} else {
				groupUiState.value = UiState.Error
			}
		}
	}

	/** 错题集统计与列表（真实接口：`/mooc-api/v1/lms/mistake_notebook/`） */
	fun getMistakes(courseId: String) {
		mistakeUiState.value = UiState.Loading
		viewModelScope.launch {
			val statResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"mooc-api/v1/lms/mistake_notebook/get_problem_statistic/?classroom_id=$courseId&view_type=2",
						courseId,
					),
					GET_MISTAKE_STAT,
				)
			}.getOrNull()
			statResp?.getJsonObject("data")?.let { _mistakeStat.value = it }

			val listResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"mooc-api/v1/lms/mistake_notebook/get_problem_list/?classroom_id=$courseId&view_type=2&tab_type=1&page=1&size=50",
						courseId,
					),
					GET_MISTAKE_LIST,
				)
			}.getOrNull()
			if (listResp?.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
				mistakeUiState.value = UiState.Error
				handleLoginRequired()
				return@launch
			}
			val data = listResp?.getJsonObject("data")
			if (listResp?.getBoolean("success") == true && data != null) {
				val list = data.getJsonArray("list")?.jsonObjects()
					?: data.getJsonArray("results")?.jsonObjects()
					?: data.getJsonArray("problems")?.jsonObjects()
					?: emptyList()
				_mistakeList.value = list
				mistakeUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
			} else {
				mistakeUiState.value = UiState.Error
			}
		}
	}

	/** 课程成绩单（真实接口：`score_statistic` + `score_detail/single`） */
	fun getScoreReport(courseId: String) {
		scoreUiState.value = UiState.Loading
		viewModelScope.launch {
			val [skuId, uvId] = ensureCourseContext(courseId)
			if (skuId <= 0L) {
				scoreUiState.value = UiState.Empty
				return@launch
			}
			val statResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/schedule/score_statistic/$courseId/$skuId/",
						courseId,
						uvId,
					),
					GET_SCORE_STAT,
				)
			}.getOrNull()
			statResp?.getJsonObject("data")?.getJsonObject("data")?.let { _scoreStat.value = it }

			val detailResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/schedule/score_detail/single/$skuId/0/",
						courseId,
						uvId,
					),
					GET_SCORE_DETAIL,
				)
			}.getOrNull()
			val data = detailResp?.getJsonObject("data")
			if (detailResp?.getBoolean("success") == true && data != null) {
				_scoreDetail.value = data
				scoreUiState.value = UiState.Content
			} else {
				scoreUiState.value = UiState.Error
			}
		}
	}

	/** 学习资料（真实接口：`learn-materials/folders|files|software`） */
	fun getLearningMaterials(courseId: String) {
		materialUiState.value = UiState.Loading
		viewModelScope.launch {
			val [_, uvId] = ensureCourseContext(courseId)
			val foldersResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/classroom/$courseId/learn-materials/folders/",
						courseId,
						uvId,
					),
					GET_MATERIALS_FOLDERS,
				)
			}.getOrNull()
			_materialFolders.value = foldersResp?.getJsonObject("data")
				?.getJsonArray("folders")?.jsonObjects().orEmpty()

			val softwareResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/classroom/$courseId/learn-materials/software/?page=1&page_size=100",
						courseId,
						uvId,
					),
					GET_MATERIALS_SOFTWARE,
				)
			}.getOrNull()
			val software = softwareResp?.getJsonObject("data")
				?.getJsonArray("results")?.jsonObjects().orEmpty()
			_materialSoftware.value = software

			val filesResp = runCatching {
				model.executeAndWait(
					buildYktRequest(
						"c27/online_courseware/classroom/$courseId/learn-materials/files/?page=1&page_size=50",
						courseId,
						uvId,
					),
					GET_MATERIALS_FILES,
				)
			}.getOrNull()
			val files = filesResp?.getJsonObject("data")
				?.getJsonArray("results")?.jsonObjects().orEmpty()
			_materialFiles.value = files
			materialUiState.value = if (files.isEmpty() && software.isEmpty()) UiState.Empty else UiState.Content
		}
	}

	/** 直接下载学习资料或讨论区附件 */
	fun downloadDirectFile(fileName: String, url: String) {
		val safeName = sanitizeFileName(fileName)
		val path = "${Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)}/$safeName"
		DownloadManager.downloadFile(getApplication(), url, path, true, null)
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

	/** 挂起拉取学习日志列表（避免快速切换子 Tab 时共享状态串页） */
	suspend fun fetchStudyLogActivities(
		courseId: String,
		type: Int,
		page: Int = 0,
	): List<JsonObject> = withContext(Dispatchers.IO) {
		val resp = model.executeAndWait(
			buildYktRequest(
				"v2/api/web/logs/learn/$courseId?actype=$type&page=$page&offset=20&sort=-1",
				courseId,
			),
			GET_STUDY_LOG,
		)
		if (resp.getInteger("errcode") == RainClassModel.UNAUTHORIZED_ERRCODE) {
			handleLoginRequired()
			return@withContext emptyList()
		}
		resp.getJsonObject("data")?.getJsonArray("activities")?.jsonObjects().orEmpty()
	}

	/** 挂起拉取学习日志完成状态（失败时返回 null，不影响日志卡片渲染） */
	suspend fun fetchStudyLogStatus(
		courseId: String,
		activityIds: JsonArray,
	): JsonObject? = withContext(Dispatchers.IO) {
		runCatching {
			model.executeAndWait(
				model.http.generateRequest(
					"https://${model.host}/mooc-api/v1/lms/learn/course/pub_new_pro",
					jsonObjectOf("cid" to courseId, "new_id" to activityIds).toString(),
					null,
				)
					.header("xtbz", "ykt")
					.header("classroom-id", courseId)
					.header("x-csrftoken", model.cookieManager?.get(model.host, "csrftoken") ?: "")
					.build(),
				GET_STUDY_LOG_STATUS,
			).getJsonObject("data")
		}.getOrNull()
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

	/** 批量下载课件（依次请求 `leaf_info` 拿直链并提交下载队列，最后汇总提示） */
	fun downloadAllCourseware(classId: String, leaves: List<JsonObject>) {
		val targets = leaves.filter { (it.getLong("id") ?: 0L) > 0L }
		if (targets.isEmpty()) {
			_toastEvent.tryEmit(getApplication<Application>().getString(R.string.batch_download_empty))
			return
		}
		_toastEvent.tryEmit(
			getApplication<Application>().getString(R.string.batch_download_started, targets.size),
		)
		viewModelScope.launch {
			var succeeded = 0
			var skipped = 0
			var failed = 0
			targets.forEach { leaf ->
				val leafId = leaf.getLong("id") ?: return@forEach
				val leafName = leaf.getString("name") ?: "课件"
				if (leafId in _downloadingLeafIds.value) {
					skipped++
					return@forEach
				}
				_downloadingLeafIds.update { it + leafId }
				try {
					val response = fetchLeafInfo(classId, leafId)
					val contentInfo = response.getJsonObject("data")?.getJsonObject("content_info")
					val fileUrl = contentInfo?.let { findFileUrl(it) }
					if (fileUrl == null) {
						skipped++
						_downloadingLeafIds.update { it - leafId }
						return@forEach
					}
					val path = "${
						Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
					}/${sanitizeFileName(leafName)}${fileUrl.extensionPart()}"
					val ok = kotlinx.coroutines.suspendCancellableCoroutine<Boolean> { cont ->
						DownloadManager.downloadFile(
							getApplication(),
							model.http.generateRequest(fileUrl, null, null)
								.header("xtbz", "ykt").build(),
							path,
							true,
							object : DownloadManager.DownloadListener {
								override fun onDownloadProgress(progress: Long, total: Long) {}
								override fun onDownloadComplete(path: String?) {
									if (cont.isActive) cont.resumeWith(Result.success(true))
								}
								override fun onDownloadError(code: Int, message: String?) {
									if (cont.isActive) cont.resumeWith(Result.success(false))
								}
							},
						)
					}
					if (ok) succeeded++ else failed++
				} catch (_: Exception) {
					failed++
				} finally {
					_downloadingLeafIds.update { it - leafId }
				}
			}
			_toastEvent.tryEmit(
				getApplication<Application>().getString(
					R.string.batch_download_summary,
					succeeded,
					skipped,
					failed,
				),
			)
		}
	}

	/** 拉取叶子详情（供课件下载与作业详情页复用，挂起等待登录重试后的最终响应） */
	suspend fun fetchLeafInfo(classId: String, leafId: Long): JsonObject =
		withContext(Dispatchers.IO) {
			model.executeAndWait(
				model.http.generateRequest(
						"https://${model.host}/mooc-api/v1/lms/learn/leaf_info/$classId/$leafId/?term=latest&classroom_id=$classId",
				).header("xtbz", "ykt").header("classroom-id", classId).build(), GET_LEAF_INFO
			)
		}

	/**
	 * 拉取雨课堂作业题目列表（协议源自 `pc.6007c53f.js`）：
	 * `GET /mooc-api/v1/lms/exercise/get_exercise_list/{exercise_id}/{sku_id}/`
	 * 小组作业可切换为 `get_exercise_group_list`。
	 */
	suspend fun fetchExerciseList(
		classId: String,
		exerciseId: Long,
		skuId: Long,
		universityId: String? = null,
		isGroup: Boolean = false,
	): JsonObject = withContext(Dispatchers.IO) {
		val segment = if (isGroup) "get_exercise_group_list" else "get_exercise_list"
		val builder = model.http.generateRequest(
			"https://${model.host}/mooc-api/v1/lms/exercise/$segment/$exerciseId/$skuId/?classroom_id=$classId",
		)
			.header("xtbz", "ykt")
			.header("classroom-id", classId)
		if (!universityId.isNullOrBlank()) {
			builder.header("uv-id", universityId)
			builder.header("university-id", universityId)
		}
		model.executeAndWait(builder.build(), GET_EXERCISE_LIST)
	}

	/** 拉取试卷封面信息（`GET /v/exam/cover?exam_id=...&classroom_id=...`） */
	suspend fun fetchExamCover(classId: String, examId: Long): JsonObject =
		withContext(Dispatchers.IO) {
			model.executeAndWait(
				model.http.generateRequest(
					"https://${model.host}/v/exam/cover?exam_id=$examId&classroom_id=$classId",
				)
					.header("xtbz", "ykt")
					.header("classroom-id", classId)
					.build(),
				GET_EXAM_INFO,
			)
		}

	/** 拉取雨课堂试卷题目与详情（`examination.xuetangx.com/exam_room/show_paper`） */
	suspend fun fetchExamPaper(examId: Long): JsonObject =
		withContext(Dispatchers.IO) {
			model.executeAndWait(
				model.http.generateRequest(
					"https://examination.xuetangx.com/exam_room/show_paper?exam_id=$examId",
				)
					.header("Referer", "https://${model.host}/")
					.build(),
				GET_PROBLEM_INFO,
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