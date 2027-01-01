package com.miyuyan.sysuer.home

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ShortcutInfo
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.ClassIsland
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.api.HttpManager
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.api.ShortcutReader
import com.miyuyan.sysuer.api.SysuerJson
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.home.data.CollectionDatabase
import com.miyuyan.sysuer.home.data.DashboardShortcutEntity
import com.miyuyan.sysuer.home.data.REMOTE_NOTICE_URL
import com.miyuyan.sysuer.home.data.RemoteNotice
import com.miyuyan.sysuer.home.data.ServiceCollectionEntity
import com.miyuyan.sysuer.home.data.filterActiveNotices
import com.miyuyan.sysuer.home.data.parseRemoteNotices
import com.miyuyan.sysuer.home.data.shouldFetchNotices
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.widget.WidgetUpdateScheduler
import com.miyuyan.sysuer.preference.NoticePreference
import com.miyuyan.sysuer.preference.SettingPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

internal fun resolveDashboardShortcutConfig(
	entity: DashboardShortcutEntity,
	localizedItems: Map<Int, ServiceConfig>,
): ServiceConfig? {
	entity.shortcutId?.let { localizedItems[it] }?.let { return it }
	val raw = entity.shortcutJson ?: return null
	return runCatching { SysuerJson.decodeFromString<ServiceConfig>(raw) }.getOrNull()
}

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	private val db by lazy { CollectionDatabase.getDatabase(application) }
	private val _term = MutableStateFlow("")
	val term: StateFlow<String> = _term.asStateFlow()
	private val _week = MutableStateFlow("")
	val week: StateFlow<String> = _week.asStateFlow()
	private val _totalWeek = MutableStateFlow(18)
	val totalWeek: StateFlow<Int> = _totalWeek.asStateFlow()
	private val _finalExamWeek = MutableStateFlow("")
	val finalExamWeek: StateFlow<String> = _finalExamWeek.asStateFlow()
	private val _todayExamIndex = MutableStateFlow(-1)
	val todayExamIndex: StateFlow<Int> = _todayExamIndex.asStateFlow()
	private val _selectedCourses = MutableStateFlow<List<JsonObject>>(emptyList())
	private val _todayCourses = MutableStateFlow<List<CourseInfo>>(emptyList())
	val todayCourses: StateFlow<List<CourseInfo>> = _todayCourses.asStateFlow()
	private val _recentCourses = MutableStateFlow<List<CourseInfo>>(emptyList())
	val tomorrowCourses: StateFlow<List<CourseInfo>> = _recentCourses.asStateFlow()
	private val _week18Exams = MutableStateFlow<List<JsonObject>>(emptyList())
	val week18Exams: StateFlow<List<JsonObject>> = _week18Exams.asStateFlow()
	private val _week19Exams = MutableStateFlow<List<JsonObject>>(emptyList())
	val week19Exams: StateFlow<List<JsonObject>> = _week19Exams.asStateFlow()
	private val _progressMax = MutableStateFlow(0)
	val progressMax: StateFlow<Int> = _progressMax.asStateFlow()
	private val _progressCurrent = MutableStateFlow(0)
	val progressCurrent: StateFlow<Int> = _progressCurrent.asStateFlow()
	private val _nextClassInfo = MutableStateFlow<Map<String, String>>(emptyMap())
	val nextClassInfo: StateFlow<Map<String, String>> = _nextClassInfo.asStateFlow()
	private val _isShowWeek18 = MutableStateFlow(true)
	val isShowWeek18: StateFlow<Boolean> = _isShowWeek18.asStateFlow()
	val courseProgressState: StateFlow<ClassIsland.StateResult?> = ClassIsland.state
	private var examSubject = ""
	private val statusTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
	private val _navigateToCourseDetail = MutableStateFlow<JsonObject?>(null)
	val navigateToCourseDetail: StateFlow<JsonObject?> = _navigateToCourseDetail.asStateFlow()
	fun onNavigatedToCourseDetail() {
		_navigateToCourseDetail.value = null
	}

	private val termGuard = LoadGuard<Unit>()
	private val weekGuard = LoadGuard<String>()
	private val todayCoursesGuard = LoadGuard<Pair<String, LocalDate>>()
	private val examWeekGuard = LoadGuard<String>()
	private val examsGuard = LoadGuard<Pair<String, String>>()
	private val shortcutsGuard = LoadGuard<Unit>()
	private val noticeGuard = LoadGuard<Unit>()
	private val noticePreference by lazy { NoticePreference(application) }
	private val settingManager by lazy { SettingManager.getInstance(application) }
	private val noticeHttpManager by lazy { HttpManager() }
	private val _notices = MutableStateFlow<List<RemoteNotice>>(emptyList())
	val notices: StateFlow<List<RemoteNotice>> = _notices.asStateFlow()
	val noticePrefs: StateFlow<Preferences> get() = noticePreference.data
	private var pendingWeekTerm: String? = null
	private var pendingTodayKey: Pair<String, LocalDate>? = null
	private var pendingExamWeekTerm: String? = null
	private var pendingExamsKey: Pair<String, String>? = null
	private var examsLoaded = false
	private var lastBeforeSize = 0
	private var lastIsAfterEmpty = true

	private fun currentAppVersionCode(): Long = runCatching {
		PackageInfoCompat.getLongVersionCode(
			application.packageManager.getPackageInfo(application.packageName, 0)
		)
	}.getOrDefault(0L)

	private fun applyCachedNotices(rawJson: String = noticePreference.cachedJson) {
		if (!noticePreference.enabled || rawJson.isBlank()) {
			_notices.value = emptyList()
			return
		}
		_notices.value = filterActiveNotices(
			notices = parseRemoteNotices(rawJson),
			dismissedIds = noticePreference.dismissedIds,
			currentVersionCode = currentAppVersionCode(),
			nowMillis = System.currentTimeMillis(),
			isBetaUser = settingManager.developerMode && settingManager.betaCheck,
		)
	}

	fun refreshNoticeFilter() {
		applyCachedNotices()
	}

	fun loadRemoteNotices(force: Boolean = false) {
		if (!noticePreference.enabled) {
			_notices.value = emptyList()
			return
		}
		val cached = noticePreference.cachedJson
		if (cached.isNotBlank() && _notices.value.isEmpty()) {
			applyCachedNotices(cached)
		}
		val now = System.currentTimeMillis()
		if (!shouldFetchNotices(now, noticePreference.lastFetchMillis, cached, force = force)) {
			return
		}
		if (!noticeGuard.tryStart(Unit, force)) return
		viewModelScope.launch(Dispatchers.IO) {
			try {
				noticeHttpManager.client.newCall(
					noticeHttpManager.generateRequest(REMOTE_NOTICE_URL, null, null).build()
				).execute().use { response ->
					if (!response.isSuccessful) throw IOException("Unexpected code $response")
					val body = response.body.string()
					noticePreference.cachedJson = body
					noticePreference.lastFetchMillis = System.currentTimeMillis()
					if (noticePreference.enabled) {
						applyCachedNotices(body)
					} else {
						_notices.value = emptyList()
					}
					noticeGuard.markLoaded(Unit)
				}
			} catch (_: Exception) {
				noticeGuard.markFailed(Unit)
			}
		}
	}

	fun dismissNotice(id: String) {
		if (id.isBlank()) return
		noticePreference.dismissedIds += id
		applyCachedNotices()
	}

	private val _dashboardShortcuts = MutableStateFlow<List<DashboardShortcutEntity>>(emptyList())
	val dashboardShortcuts: StateFlow<List<DashboardShortcutEntity>> =
		_dashboardShortcuts.asStateFlow()

	private val _localizedServiceItems = MutableStateFlow<Map<Int, ServiceConfig>>(emptyMap())
	val localizedServiceItems: StateFlow<Map<Int, ServiceConfig>> =
		_localizedServiceItems.asStateFlow()
	private var loadedServiceLocales: String? = null
	private var loadingServiceLocales: String? = null
	private var loadServiceItemsJob: Job? = null
	private var currentLocales: LocaleListCompat? = null

	fun loadLocalizedServiceItems(fallbackLocales: LocaleListCompat? = null) {
		val targetLocales = resolveCurrentLocales(application, fallbackLocales)
		val normalized = targetLocales.toLanguageTags()
		val localeChanged = currentLocales?.toLanguageTags() != normalized
		currentLocales = targetLocales
		if (localeChanged && (_todayCourses.value.isNotEmpty() || _recentCourses.value.isNotEmpty() || _week18Exams.value.isNotEmpty() || _week19Exams.value.isNotEmpty())) {
			updateNextClassMarkdown(lastBeforeSize, lastIsAfterEmpty, targetLocales)
		}
		if (_localizedServiceItems.value.isNotEmpty() && normalized == loadedServiceLocales) return
		if (normalized == loadingServiceLocales && loadServiceItemsJob?.isActive == true) return
		loadServiceItemsJob?.cancel()
		loadingServiceLocales = normalized
		loadServiceItemsJob = viewModelScope.launch(Dispatchers.IO) {
			val items = loadServiceGroupsForLocales(application, targetLocales)
				.flatMap { it.items }
				.associateBy { it.id }
			_localizedServiceItems.value = items
			loadedServiceLocales = normalized
			loadingServiceLocales = null
		}
	}

	fun shouldEnqueueWidgetUpdate(term: String): Boolean =
		WidgetUpdateScheduler.shouldEnqueueImmediate(term)

	fun loadDashboardShortcuts(force: Boolean = false) {
		if (!shortcutsGuard.tryStart(Unit, force)) return
		viewModelScope.launch(Dispatchers.IO) {
			try {
				_dashboardShortcuts.value = db.collectionDao().getCollectedDashboardShortcuts()
				shortcutsGuard.markLoaded(Unit)
			} catch (_: Exception) {
				shortcutsGuard.markFailed(Unit)
			}
		}
	}

	suspend fun isServiceCollected(id: Int): Boolean = db.collectionDao().isServiceCollected(id)

	suspend fun isDashboardShortcutCollected(id: Int): Boolean =
		db.collectionDao().isDashboardShortcutCollected(id)

	fun collectService(serviceId: Int, serviceJson: String, position: Int?): Job =
		viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().addService(
					ServiceCollectionEntity(
							serviceId = serviceId, serviceJson = serviceJson, position = position
					)
			)
		}

	fun deleteService(serviceId: Int): Job =
		viewModelScope.launch(Dispatchers.IO) { db.collectionDao().deleteService(serviceId) }

	fun addDashboardShortcut(shortcutId: Int, shortcutJson: String, position: Int?) {
		shortcutsGuard.invalidate()
		viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().addDashboardShortcut(
					DashboardShortcutEntity(
							shortcutId = shortcutId,
							shortcutJson = shortcutJson,
							position = position
					)
			)
			loadDashboardShortcuts(force = true)
		}
	}

	fun deleteDashboardShortcut(shortcutId: Int) {
		shortcutsGuard.invalidate()
		viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().deleteDashboardShortcut(shortcutId)
			loadDashboardShortcuts(force = true)
		}
	}

	private val _orderShortcuts = MutableStateFlow<List<DashboardShortcutEntity>>(emptyList())
	val orderShortcuts: StateFlow<List<DashboardShortcutEntity>> = _orderShortcuts.asStateFlow()

	fun loadOrderShortcuts() {
		viewModelScope.launch(Dispatchers.IO) {
			_orderShortcuts.value = db.collectionDao().getCollectedDashboardShortcuts()
		}
	}

	fun moveOrderShortcut(from: Int, to: Int) {
		if (from == to) return
		val list = _orderShortcuts.value.toMutableList()
		val item = list.removeAt(from)
		list.add(to, item)
		_orderShortcuts.value = list
	}

	fun saveOrderShortcuts() {
		viewModelScope.launch(Dispatchers.IO) {
			_orderShortcuts.value.forEachIndexed { index, entity ->
				db.collectionDao().updateDashboardShortcutPosition(entity.shortcutId ?: 0, index)
			}
			loadDashboardShortcuts(force = true)
		}
	}

	fun setShowWeek18(showWeek18: Boolean) {
		_isShowWeek18.value = showWeek18
	}

	fun openWechatScan() {
		val context = getApplication<Application>()
		try {
			val intent = Intent().apply {
				component = ComponentName("com.tencent.mm", "com.tencent.mm.ui.LauncherUI")
				putExtra("LauncherUI.From.Scaner.Shortcut", true)
				flags = Intent.FLAG_ACTIVITY_NEW_TASK
				action = Intent.ACTION_VIEW
			}
			if (intent.resolveActivity(context.packageManager) != null) {
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				context.startActivity(intent)
			} else {
				model.toast(R.string.activity_not_found)
			}
		} catch (e: Exception) {
			e.printStackTrace()
			model.toast(R.string.activity_not_found)
		}
	}

	var sysuCardShortcutInfo: ShortcutInfo? = null
	fun openQrCode() {
		sysuCardShortcutInfo?.let {
			ShortcutReader.start(it)
			return
		}
		SettingPreference(application).qrCode.takeIf { it.isNotEmpty() }?.run {
			Intent(Intent.ACTION_VIEW, toUri()).takeIf {
				it.resolveActivity(application.packageManager) != null
			}?.let {
				it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				application.startActivity(it)
			} ?: model.toast(R.string.fix_sysu_code_warning)
		} ?: model.toast(R.string.set_sysu_code_warning)
	}

	private fun updateNextClassMarkdown(
		beforeSize: Int,
		isAfterEmpty: Boolean,
		fallbackLocales: LocaleListCompat? = currentLocales,
	) {
		lastBeforeSize = beforeSize
		lastIsAfterEmpty = isAfterEmpty
		val res = localizedResources(application, resolveCurrentLocales(application, fallbackLocales))
		if (isExamWeek(_week.value)) {
			_nextClassInfo.value = if (!examsLoaded && _week18Exams.value.isEmpty() && _week19Exams.value.isEmpty()) {
				mapOf("title" to res.getString(R.string.loading))
			} else {
				buildExamNextInfo(
					exams = _week18Exams.value + _week19Exams.value,
					noExamTodayTitle = res.getString(R.string.no_exam_today),
					noExamTitle = res.getString(R.string.no_exam),
					nextExamLabel = res.getString(R.string.next_exam),
					locationLabel = res.getString(R.string.location),
					timeLabel = res.getString(R.string.time),
					dateLabel = res.getString(R.string.date),
					noneText = res.getString(R.string.none),
				)
			}
			return
		}
		val info = if (isAfterEmpty) {
			val next = _recentCourses.value.getOrNull(0)
			mapOf(
					"title" to res.getString(R.string.no_class_today),
					res.getString(R.string.next_class) to (next?.courseName
						?: res.getString(R.string.none)),
					res.getString(R.string.location) to (next?.location
						?: res.getString(R.string.none)),
					res.getString(R.string.time) to (next?.let { "${it.startTime}~${it.endTime}" }
						?: res.getString(R.string.none)))
		} else {
			val current = _todayCourses.value.getOrNull(beforeSize)
			mapOf(
					"title" to (current?.courseName ?: res.getString(R.string.none)),
					res.getString(R.string.location) to (current?.location
						?: res.getString(R.string.none)),
					res.getString(R.string.time) to (current?.let { "${it.startTime}~${it.endTime}" }
						?: res.getString(R.string.none)),
					res.getString(R.string.date) to (current?.date ?: res.getString(
							R.string.none
					)))
		}
		_nextClassInfo.value = info
	}

	/** 按指定时间刷新今天课程的 status,同时同步进度与下一节信息。 */
	private fun applyCourseStatus(
		now: LocalDateTime = LocalDateTime.now(),
		onlyIfChanged: Boolean = false
	) {
		val todayList = _todayCourses.value.map { it.withStatus(now) }
		if (onlyIfChanged && todayList == _todayCourses.value) return
		_todayCourses.value = todayList
		val [finished, upcoming] = todayList.partition { it.status == CourseState.BEFORE }
		_progressMax.value = todayList.size
		_progressCurrent.value = finished.size
		updateNextClassMarkdown(finished.size, upcoming.isEmpty())
	}

	private fun CourseInfo.parseStatusBoundary(time: String): LocalDateTime? =
		runCatching { LocalDateTime.parse("$date $time", statusTimeFormatter) }.getOrNull()

	init {
		// 监听 ClassIsland 单一计时器的状态流,仅在课程状态/边界变化时刷新面板与顶栏进度
		viewModelScope.launch {
			ClassIsland.state
				.filterNotNull()
				.collect { result ->
					if (_todayCourses.value.isNotEmpty()) {
						applyCourseStatus(now = result.now, onlyIfChanged = true)
					}
				}
		}
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") != 200) {
					when (code) {
						1 -> pendingTodayKey?.let { todayCoursesGuard.markFailed(it) }
						2 -> pendingExamsKey?.let { examsGuard.markFailed(it) }
						3 -> termGuard.markFailed(Unit)
						4 -> pendingWeekTerm?.let { weekGuard.markFailed(it) }
						5 -> pendingExamWeekTerm?.let { examWeekGuard.markFailed(it) }
					}
					return@collect
				}
				when (code) {
					1 -> {
						pendingTodayKey?.let { todayCoursesGuard.markLoaded(it) }
						val now = LocalDateTime.now()
						// 单条数据异常不应让整份课表加载失败，解析失败的条目直接跳过。
						val courseList =
							response.getJsonArray("data")?.jsonObjects().orEmpty()
								.mapNotNull { item ->
									runCatching {
										SysuerJson.decodeFromString<CourseInfo>(item.toString())
									}.getOrNull()?.withStatus(now)
								}
						val todayList = courseList.filter { it.useflag == "TD" }
						val recentList = courseList.filter { it.useflag != "TD" }
						_todayCourses.value = todayList
						_recentCourses.value = recentList
						applyCourseStatus(now = now, onlyIfChanged = false)
						ClassIsland.updateCourseData(_todayCourses.value, _recentCourses.value)
						ClassIsland.triggerAndScheduleTick(application)
					}

					2 -> {
						pendingExamsKey?.let { examsGuard.markLoaded(it) }
						val week18List = mutableListOf<JsonObject>()
						val week19List = mutableListOf<JsonObject>()
						response.getJsonArray("data")?.forEachIndexed { i, v ->
							val exams = if (i == 0) week18List else week19List
							val timetable = (v as? JsonObject)?.getJsonObject("timetable") ?: return@forEachIndexed
							timetable.keys.sortedBy { it.toIntOrNull() ?: Int.MAX_VALUE }
								.forEach {
									(timetable[it] as? JsonArray)?.forEach { exam ->
										val examObj = exam as? JsonObject ?: return@forEach
										exams.add(
											examObj.withPut(
												"status",
												getDatePosition(examObj.getString("examDate").orEmpty())
											)
										)
									}
								}
						}
						_week18Exams.value = week18List
						_week19Exams.value = week19List
						examsLoaded = true
						_todayExamIndex.value = (week18List + week19List)
							.indexOfFirst { it.getString("status") == "in" }.let {
								if (it < 0) (week18List + week19List).indexOfFirst { e ->
									e.getString(
											"status"
									) == "after"
								} else it
							}
						_isShowWeek18.value = _week.value != "19"
						if (isExamWeek(_week.value)) {
							updateNextClassMarkdown(lastBeforeSize, lastIsAfterEmpty)
						}
					}

					3 -> {
						termGuard.markLoaded(Unit)
						_term.value =
							response.getJsonObject("data")?.getString("acadYearSemester").orEmpty()
					}

					4 -> {
						pendingWeekTerm?.let { weekGuard.markLoaded(it) }
						_week.value = response.getJsonObject("data")?.getString("nowWeekly").orEmpty()
						_totalWeek.value =
							response.getJsonObject("data")?.getJsonArray("weeklyList")?.size ?: 0
						if (isExamWeek(_week.value)) {
							updateNextClassMarkdown(lastBeforeSize, lastIsAfterEmpty)
						}
					}

					5 -> {
						pendingExamWeekTerm?.let { examWeekGuard.markLoaded(it) }
						_finalExamWeek.value =
							response.getJsonArray("data")?.jsonObjects().orEmpty()
								.firstOrNull { it.getString("examWeekName") == "18-19周期末考" }
								?.getString("examWeekId") ?: ""
					}

					6 -> {
						val newCourses = response.getJsonObject("data")?.getJsonArray("rows")
							?.jsonObjects().orEmpty()
						_selectedCourses.value += newCourses
						_selectedCourses.value
							.firstOrNull { it.getString("courseName") == examSubject }?.let {
								_navigateToCourseDetail.value = it
							}
					}
				}
			}
		}
	}

	fun getTerm(force: Boolean = false) {
		if (!termGuard.tryStart(Unit, force)) return
		model.enqueue("jwxt/base-info/acadyearterm/showNewAcadlist", 3)
	}

	fun getWeek(term: String?, force: Boolean = false) {
		if (term.isNullOrEmpty()) return
		if (!weekGuard.tryStart(term, force)) return
		pendingWeekTerm = term
		model.enqueue("jwxt/base-info/school-calender/weekly?academicYear=$term", 4)
	}

	fun getTodayCourses(term: String = "", force: Boolean = false) {
		// 按 (学期, 日期) 去重，跨天自动失效刷新今日课表
		val key = term to LocalDate.now()
		if (!todayCoursesGuard.tryStart(key, force)) return
		pendingTodayKey = key
		model.enqueue(
				"jwxt/timetable-search/classTableInfo/queryTodayStudentClassTable?academicYear=$term",
				1
		)
	}

	fun getExams(term: String, weekId: String?, force: Boolean = false) {
		if (term.isEmpty() || weekId.isNullOrEmpty()) return
		val key = term to weekId
		if (!examsGuard.tryStart(key, force)) return
		pendingExamsKey = key
		model.enqueue(
				"jwxt/examination-manage/classroomResource/queryStuEaxmInfo?code=jwxsd_ksxxck",
				"{\"acadYear\":\"$term\",\"examWeekId\":\"$weekId\",\"examWeekName\":\"18-19周期末考\",\"examDate\":\"\"}",
				2
		)
	}

	fun getExamWeekName(term: String, force: Boolean = false) {
		if (term.isEmpty()) return
		if (!examWeekGuard.tryStart(term, force)) return
		pendingExamWeekTerm = term
		model.enqueue(
				"jwxt/schedule/agg/commonScheduleExamTime/queryExamWeekName?yearTerm=$term", 5
		)
	}

	fun getSelectedCourses(courseName: String) {
		examSubject = courseName
		if (_selectedCourses.value.isEmpty()) model.enqueue(
				"jwxt/choose-course-front-server/electiveCourseResult/queryHistory",
				"{\"pageNo\":1,\"pageSize\":100,\"total\":true,\"param\":{\"yearTerm\":\"${_term.value}\",\"successStatus\":\"1\",\"failureStatus\":\"0\",\"retiredClass\":\"0\",\"waitingScreen\":\"0\"}}",
				6
		)
		else _selectedCourses.value.firstOrNull { it.getString("courseName") == examSubject }?.let {
			_navigateToCourseDetail.value = it
		}
	}

	fun CourseInfo.getTimePosition(now: LocalDateTime = LocalDateTime.now()): CourseState {
		val start = parseStatusBoundary(startTime)
		val end = parseStatusBoundary(endTime)
		return when {
			start == null || end == null -> CourseState.AFTER
			now.isBefore(start) -> CourseState.AFTER
			!now.isBefore(end) -> CourseState.BEFORE
			else -> CourseState.IN
		}
	}

	private fun CourseInfo.withStatus(now: LocalDateTime = LocalDateTime.now()): CourseInfo = copy(
			status = if (useflag == "TD") {
				getTimePosition(now)
			} else CourseState.TOMORROW
	)

	fun getDatePosition(date: String): String {
		val now = LocalDate.now()
		val target = DateTimeManager.toDate(date)
		return when {
			now.isBefore(target) -> "after"
			now.isAfter(target) -> "before"
			else -> "in"
		}
	}

	override fun onCleared() {
		model.dispose()
	}
}

enum class CourseState {
	/*今天未上*/AFTER, /*今天已上*/ BEFORE, /*今天在上*/ IN, /*明天要上*/ TOMORROW
}

internal fun isExamWeek(week: String): Boolean {
	val trimmed = week.trim()
	return trimmed == "18" || trimmed == "19"
}

internal fun buildExamNextInfo(
	exams: List<JsonObject>,
	noExamTodayTitle: String,
	noExamTitle: String,
	nextExamLabel: String,
	locationLabel: String,
	timeLabel: String,
	dateLabel: String,
	noneText: String,
): Map<String, String> {
	val todayExam = exams.firstOrNull { it.getString("status") == "in" }
	if (todayExam != null) {
		return mapOf(
			"title" to (todayExam.getString("examSubjectName")?.takeIf { it.isNotBlank() } ?: noneText),
			locationLabel to (todayExam.getString("classroomNumber")?.takeIf { it.isNotBlank() } ?: noneText),
			timeLabel to (todayExam.getString("durationTime")?.takeIf { it.isNotBlank() } ?: noneText),
			dateLabel to (todayExam.getString("examDate")?.takeIf { it.isNotBlank() } ?: noneText),
		)
	}
	val upcomingExam = exams.firstOrNull { it.getString("status") == "after" }
	if (upcomingExam != null) {
		return mapOf(
			"title" to noExamTodayTitle,
			nextExamLabel to (upcomingExam.getString("examSubjectName")?.takeIf { it.isNotBlank() } ?: noneText),
			locationLabel to (upcomingExam.getString("classroomNumber")?.takeIf { it.isNotBlank() } ?: noneText),
			timeLabel to (upcomingExam.getString("durationTime")?.takeIf { it.isNotBlank() } ?: noneText),
			dateLabel to (upcomingExam.getString("examDate")?.takeIf { it.isNotBlank() } ?: noneText),
		)
	}
	return mapOf(
		"title" to noExamTitle,
		nextExamLabel to noneText,
	)
}

/*{"schoolSemester":"2026-1","studentNum":"24308152","courseNum":"EIT317","classesNum":"202613608","courseName":"电磁场与电磁波","weekTimes":9,"week":1,"teachingDate":"2026-11-02","startClassTimes":3,"endClassTimes":4,"startTime":"10:10","endTime":"11:50","teacherName":"刘菊华","teachingPlace":"公共教学楼C栋/东C301","useflag":"RT"}*/
@Serializable
data class CourseInfo(
	val courseName: String,
	@SerialName("teacherName") val teacher: String = "",
	@SerialName("schoolSemester") val semester: String = "",
	@SerialName("teachingDate") val date: String = "",
	@SerialName("startTime") val startTime: String = "",
	@SerialName("endTime") val endTime: String = "",
	@SerialName("teachingPlace") val location: String = "",
	@SerialName("weekTimes") val week: Int = 0,
	@SerialName("week") val day: Int = 0,
	@SerialName("startClassTimes") val startSection: Int = 0,
	@SerialName("endClassTimes") val endSection: Int = 0,
	@SerialName("studentNum") val studentNum: String = "",
	@SerialName("courseNum") val courseCode: String = "",
	@SerialName("classesNum") val courseNum: String = "",
	@SerialName("useflag") val useflag: String = "",
	val status: CourseState = CourseState.AFTER
)