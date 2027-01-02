package com.miyuyan.sysuer

import android.Manifest
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.miyuyan.sysuer.academic.AcademyNotificationRoute
import com.miyuyan.sysuer.academic.AgendaRoute
import com.miyuyan.sysuer.academic.AssistantEvaluationRoute
import com.miyuyan.sysuer.academic.AssistantInfoRoute
import com.miyuyan.sysuer.academic.CETRoute
import com.miyuyan.sysuer.academic.ClassroomQueryRoute
import com.miyuyan.sysuer.academic.CourseCompletionRoute
import com.miyuyan.sysuer.academic.CourseDetailRoute
import com.miyuyan.sysuer.academic.CourseQueryRoute
import com.miyuyan.sysuer.academic.CourseScheduleRoute
import com.miyuyan.sysuer.academic.CourseSelectedRoute
import com.miyuyan.sysuer.academic.CourseSelectionRoute
import com.miyuyan.sysuer.academic.DormRoute
import com.miyuyan.sysuer.academic.EvaluationRoute
import com.miyuyan.sysuer.academic.ExamRoute
import com.miyuyan.sysuer.academic.GradeForLevelRoute
import com.miyuyan.sysuer.academic.GradeRoute
import com.miyuyan.sysuer.academic.HomeworkRoute
import com.miyuyan.sysuer.academic.LeaveReturnRegistrationDetailRoute
import com.miyuyan.sysuer.academic.LeaveReturnRegistrationRoute
import com.miyuyan.sysuer.academic.LeaveSlipRoute
import com.miyuyan.sysuer.academic.MajorInfoRoute
import com.miyuyan.sysuer.academic.PersonalInformationRoute
import com.miyuyan.sysuer.academic.PersonalTrainingProgramRoute
import com.miyuyan.sysuer.academic.PhysicalFitnessTestResultRoute
import com.miyuyan.sysuer.academic.RegistrationRoute
import com.miyuyan.sysuer.academic.RoomQueryRoute
import com.miyuyan.sysuer.academic.SchoolCalendarRoute
import com.miyuyan.sysuer.academic.SchoolEnrollmentRoute
import com.miyuyan.sysuer.academic.SchoolWorkWarningRoute
import com.miyuyan.sysuer.academic.TrainingProgramRoute
import com.miyuyan.sysuer.api.PreferenceViewModel
import com.miyuyan.sysuer.api.ShortcutReader
import com.miyuyan.sysuer.api.getBooleanValue
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.browser.BrowserRoute
import com.miyuyan.sysuer.browser.JsDetailRoute
import com.miyuyan.sysuer.browser.JsListRoute
import com.miyuyan.sysuer.browser.RichTextRoute
import com.miyuyan.sysuer.extra.AboutRoute
import com.miyuyan.sysuer.extra.DevelopRoute
import com.miyuyan.sysuer.extra.PrivacyRoute
import com.miyuyan.sysuer.extra.SettingRoute
import com.miyuyan.sysuer.extra.UpdateRoute
import com.miyuyan.sysuer.home.DashboardViewModel
import com.miyuyan.sysuer.home.ServiceConfig
import com.miyuyan.sysuer.ketangpai.KetangpaiDetailRoute
import com.miyuyan.sysuer.ketangpai.KetangpaiHomeworkRoute
import com.miyuyan.sysuer.ketangpai.KetangpaiRoute
import com.miyuyan.sysuer.life.EnergyRoute
import com.miyuyan.sysuer.life.GymRoute
import com.miyuyan.sysuer.life.NetPayRoute
import com.miyuyan.sysuer.life.NewsRoute
import com.miyuyan.sysuer.life.PayRoute
import com.miyuyan.sysuer.life.SchoolBusRoute
import com.miyuyan.sysuer.nav.About
import com.miyuyan.sysuer.nav.AcademyNotification
import com.miyuyan.sysuer.nav.Agenda
import com.miyuyan.sysuer.nav.AssistantEvaluation
import com.miyuyan.sysuer.nav.AssistantInfo
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.CET
import com.miyuyan.sysuer.nav.ClassroomQuery
import com.miyuyan.sysuer.nav.CourseCompletion
import com.miyuyan.sysuer.nav.CourseDetail
import com.miyuyan.sysuer.nav.CourseQuery
import com.miyuyan.sysuer.nav.CourseSchedule
import com.miyuyan.sysuer.nav.CourseSelected
import com.miyuyan.sysuer.nav.CourseSelection
import com.miyuyan.sysuer.nav.DetailPanePlaceholder
import com.miyuyan.sysuer.nav.Developer
import com.miyuyan.sysuer.nav.Dorm
import com.miyuyan.sysuer.nav.EnergyFee
import com.miyuyan.sysuer.nav.Evaluation
import com.miyuyan.sysuer.nav.Exam
import com.miyuyan.sysuer.nav.Grade
import com.miyuyan.sysuer.nav.GradeForLevel
import com.miyuyan.sysuer.nav.GymReservation
import com.miyuyan.sysuer.nav.Home
import com.miyuyan.sysuer.nav.Homework
import com.miyuyan.sysuer.nav.JsDetail
import com.miyuyan.sysuer.nav.JsList
import com.miyuyan.sysuer.nav.Ketangpai
import com.miyuyan.sysuer.nav.KetangpaiDetail
import com.miyuyan.sysuer.nav.KetangpaiHomework
import com.miyuyan.sysuer.nav.LeaveReturnRegistration
import com.miyuyan.sysuer.nav.LeaveReturnRegistrationDetail
import com.miyuyan.sysuer.nav.LeaveSlip
import com.miyuyan.sysuer.nav.MajorInfo
import com.miyuyan.sysuer.nav.NetPay
import com.miyuyan.sysuer.nav.News
import com.miyuyan.sysuer.nav.Pay
import com.miyuyan.sysuer.nav.PersonalInformation
import com.miyuyan.sysuer.nav.PersonalTrainingProgram
import com.miyuyan.sysuer.nav.PhysicalFitnessTestResult
import com.miyuyan.sysuer.nav.Privacy
import com.miyuyan.sysuer.nav.RainClass
import com.miyuyan.sysuer.nav.RainClassDetail
import com.miyuyan.sysuer.nav.RainClassHomework
import com.miyuyan.sysuer.nav.Registration
import com.miyuyan.sysuer.nav.RichText
import com.miyuyan.sysuer.nav.RoomQuery
import com.miyuyan.sysuer.nav.SchoolBus
import com.miyuyan.sysuer.nav.SchoolCalendar
import com.miyuyan.sysuer.nav.SchoolEnrollment
import com.miyuyan.sysuer.nav.SchoolWorkWarning
import com.miyuyan.sysuer.nav.Setting
import com.miyuyan.sysuer.nav.StudentPartTime
import com.miyuyan.sysuer.nav.SysuerNavDisplay
import com.miyuyan.sysuer.nav.Todo
import com.miyuyan.sysuer.nav.TrainingProgram
import com.miyuyan.sysuer.nav.Update
import com.miyuyan.sysuer.rainClass.RainClassDetailRoute
import com.miyuyan.sysuer.rainClass.RainClassHomeworkRoute
import com.miyuyan.sysuer.rainClass.RainClassRoute
import com.miyuyan.sysuer.studentAffair.StudentPartTimeRoute
import com.miyuyan.sysuer.theme.SysuerTheme
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DialogAction
import com.miyuyan.sysuer.theme.design.DialogActionRole
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import com.miyuyan.sysuer.todo.TodoRoute
import com.miyuyan.sysuer.widget.TomorrowClassWidget
import com.miyuyan.sysuer.widget.WidgetUpdateScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import rikka.shizuku.Shizuku
import java.io.File

class MainActivity : BaseActivity() {
	var downloadId: Long = 0
	var downloadLink: String = ""
	var receiver: BroadcastReceiver? = null
	var receiverRegistered: Boolean = false
	var path: String = ""

	private val shizukuPermissionRequestCode = 0
	private val requestPermissionResultListener: Shizuku.OnRequestPermissionResultListener =
		{ requestCode: Int, grantResult: Int ->
			if (requestCode == shizukuPermissionRequestCode) {
				val granted = grantResult == PERMISSION_GRANTED
				if (!granted) config.toast(R.string.please_grant_shizuku_permission)
				else {
					Shizuku.removeRequestPermissionResultListener(requestPermissionResultListener)
					Shizuku.removeBinderReceivedListener(binderReceivedListener)
					dashboardViewModel?.let { queryShortcuts(it) }
				}
			}
		}

	private val binderReceivedListener: Shizuku.OnBinderReceivedListener =
		Shizuku.OnBinderReceivedListener {
			if (checkPermission()) {
				Shizuku.removeBinderReceivedListener(binderReceivedListener)
				Shizuku.removeRequestPermissionResultListener(requestPermissionResultListener)
				dashboardViewModel?.let { queryShortcuts(it) }
			}
		}

	private var dashboardViewModel: DashboardViewModel? = null

	private fun checkPermission(): Boolean = when {
		// Shizuku 未运行或 binder 尚未送达时，任何权限 API 都会抛 "binder haven't been received"
		!Shizuku.pingBinder() -> false

		Shizuku.isPreV11() -> false

		Shizuku.checkSelfPermission() == PERMISSION_GRANTED -> true

		Shizuku.shouldShowRequestPermissionRationale() -> false

		else -> {
			Shizuku.requestPermission(shizukuPermissionRequestCode)
			false
		}
	}

	private fun queryShortcuts(dashboardViewModel: DashboardViewModel) {
		lifecycleScope.launch(Dispatchers.IO) {
			runCatching { ShortcutReader.query("com.tencent.mm") }.onSuccess {
				it.firstOrNull { info ->
					info.shortLabel?.contains("中山大学校园卡") == true
				}?.let { info ->
					dashboardViewModel.sysuCardShortcutInfo = info
				}
			}.onFailure { println("${it::class.java.simpleName}: ${it.message}") }
		}
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		installSplashScreen()
		super.onCreate(savedInstanceState)
		val spm: PreferenceViewModel by viewModels()
		spm.isFirstLaunch = false
		setContent {
			// backStack 与副作用必须放在 SysuerTheme 外层：否则切换 UI 风格（when 分支切换）会重建子树，导致退回首页及重复注册广播
			val backStack = rememberNavBackStack(Home)
			val dashboardViewModel: DashboardViewModel = viewModel()
			val mainViewModel: MainViewModel = viewModel()
			this@MainActivity.dashboardViewModel = dashboardViewModel
			val isAgree by spm.isAgreeLiveData.observeAsState()
			val updateData by mainViewModel.update.collectAsStateWithLifecycle()
			LaunchedEffect(isAgree) {
				if (isAgree == true) {
					if (spm.update) mainViewModel.getLatestVersion()
					listOf(                            /*NextClassWidget::class.java,*/  /*TodayClassWidget.class, */
							TomorrowClassWidget::class.java/*, RecentClassWidget::class.java*/
					).forEach {
						WidgetUpdateScheduler.broadcastUpdate(this@MainActivity, it)
					}
					receiver = object : BroadcastReceiver() {
						override fun onReceive(context: Context?, intent: Intent) {
							if (DownloadManager.ACTION_DOWNLOAD_COMPLETE == intent.action && intent.getLongExtra(
										DownloadManager.EXTRA_DOWNLOAD_ID, -1
								) == downloadId
							) {
								config.toast(R.string.download_complete)
								val completedLink = downloadLink
								val completedPath = path
								lifecycleScope.launch {
									com.miyuyan.sysuer.extra.AppUpdateHelper.verifyAndOpenApk(
										context = this@MainActivity,
										apkUrl = completedLink,
										path = completedPath,
										deleteOnMismatch = true,
									)
								}
							}
						}
					}
					ContextCompat.registerReceiver(
							this@MainActivity,
							receiver,
							IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
							ContextCompat.RECEIVER_NOT_EXPORTED
					)
					receiverRegistered = true
					if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PERMISSION_GRANTED) if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) requestPermissions(
							arrayOf(Manifest.permission.POST_NOTIFICATIONS), PERMISSION_GRANTED
					)

					if (checkPermission()) {
						queryShortcuts(dashboardViewModel)
					} else {
						Shizuku.addBinderReceivedListener(binderReceivedListener)
						Shizuku.addRequestPermissionResultListener(requestPermissionResultListener)
					}
				}
			}
			SysuerTheme(settingManager) {
				updateData?.let { UpdateDialog(it) }
				if (isAgree == true) {
					MainScreen(backStack)
				} else {
					DesignAlertDialog(
						title = stringResource(R.string.user_agreement_and_privacy_policy),
						onDismissRequest = {},
						dismissText = stringResource(R.string.exit),
						onDismiss = { supportFinishAfterTransition() },
						confirmText = stringResource(R.string.confirm),
						onConfirm = { spm.isAgree = true },
					) {
						Markdown(
							"请认真阅读[用户协议](https://sysu-tang.github.io/sysuer-website/docs/userAgreement)和[隐私政策](https://sysu-tang.github.io/sysuer-website/docs/privacyPolicy)",
							modifier = Modifier,
						)
					}
				}
			}
		}
	}

	@OptIn(ExperimentalMaterial3AdaptiveApi::class)
	@Composable
	private fun MainScreen(backStack: NavBackStack<NavKey>) {
		run {
			SharedTransitionLayout {
				SysuerNavDisplay(backStack = backStack, entryProvider = entryProvider {
					entry<Home>(
						metadata = ListDetailSceneStrategy.listPane(
							detailPlaceholder = { DetailPanePlaceholder() },
						),
					) {
						HomeRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CourseSelected>(metadata = ListDetailSceneStrategy.detailPane()) {
						CourseSelectedRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CourseDetail>(metadata = ListDetailSceneStrategy.extraPane()) {
						CourseDetailRoute(
								backStack,
								it,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CourseCompletion>(metadata = ListDetailSceneStrategy.detailPane()) {
						CourseCompletionRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<LeaveReturnRegistrationDetail>(metadata = ListDetailSceneStrategy.extraPane()) { key ->
						LeaveReturnRegistrationDetailRoute(
								backStack = backStack,
								key = key,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<RichText> {
						RichTextRoute(
								backStack,
								it,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Browser> { key ->
						BrowserRoute(
								backStack = backStack,
								navKey = key,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<JsList>(metadata = ListDetailSceneStrategy.detailPane()) { key ->
						JsListRoute(
								backStack,
								key,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<JsDetail>(metadata = ListDetailSceneStrategy.extraPane()) { key ->
						JsDetailRoute(
								backStack,
								key,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CET>(metadata = ListDetailSceneStrategy.detailPane()) {
						CETRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<ClassroomQuery>(metadata = ListDetailSceneStrategy.detailPane()) {
						ClassroomQueryRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Evaluation>(metadata = ListDetailSceneStrategy.detailPane()) {
						EvaluationRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Dorm>(metadata = ListDetailSceneStrategy.detailPane()) {
						DormRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Exam>(metadata = ListDetailSceneStrategy.detailPane()) {
						ExamRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CourseSchedule>(metadata = ListDetailSceneStrategy.detailPane()) {
						CourseScheduleRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CourseSelection>(metadata = ListDetailSceneStrategy.detailPane()) {
						CourseSelectionRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Grade>(metadata = ListDetailSceneStrategy.detailPane()) {
						GradeRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<GradeForLevel>(metadata = ListDetailSceneStrategy.detailPane()) {
						GradeForLevelRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<LeaveReturnRegistration>(metadata = ListDetailSceneStrategy.detailPane()) {
						LeaveReturnRegistrationRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<PhysicalFitnessTestResult>(metadata = ListDetailSceneStrategy.detailPane()) {
						PhysicalFitnessTestResultRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<LeaveSlip>(metadata = ListDetailSceneStrategy.detailPane()) {
						LeaveSlipRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<NetPay>(metadata = ListDetailSceneStrategy.detailPane()) {
						NetPayRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<SchoolBus>(metadata = ListDetailSceneStrategy.detailPane()) {
						SchoolBusRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<SchoolCalendar>(metadata = ListDetailSceneStrategy.detailPane()) {
						SchoolCalendarRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Homework>(metadata = ListDetailSceneStrategy.detailPane()) {
						HomeworkRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Agenda>(metadata = ListDetailSceneStrategy.detailPane()) {
						AgendaRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Todo>(metadata = ListDetailSceneStrategy.detailPane()) {
						TodoRoute(backStack)
					}
					entry<EnergyFee>(metadata = ListDetailSceneStrategy.detailPane()) {
						EnergyRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<GymReservation>(metadata = ListDetailSceneStrategy.detailPane()) {
						GymRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Pay>(metadata = ListDetailSceneStrategy.detailPane()) {
						PayRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Registration>(metadata = ListDetailSceneStrategy.detailPane()) {
						RegistrationRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<MajorInfo>(metadata = ListDetailSceneStrategy.detailPane()) {
						MajorInfoRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<PersonalInformation>(metadata = ListDetailSceneStrategy.detailPane()) {
						PersonalInformationRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<PersonalTrainingProgram>(metadata = ListDetailSceneStrategy.extraPane()) { key ->
						PersonalTrainingProgramRoute(
								backStack,
								key,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<TrainingProgram>(metadata = ListDetailSceneStrategy.detailPane()) {
						TrainingProgramRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<SchoolWorkWarning>(metadata = ListDetailSceneStrategy.detailPane()) {
						SchoolWorkWarningRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<SchoolEnrollment>(metadata = ListDetailSceneStrategy.detailPane()) {
						SchoolEnrollmentRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<AcademyNotification>(metadata = ListDetailSceneStrategy.detailPane()) {
						AcademyNotificationRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<RainClass>(metadata = ListDetailSceneStrategy.detailPane()) {
						RainClassRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<About>(metadata = ListDetailSceneStrategy.detailPane()) {
						AboutRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Setting>(metadata = ListDetailSceneStrategy.detailPane()) {
						SettingRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Developer>(metadata = ListDetailSceneStrategy.detailPane()) {
						DevelopRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Privacy>(metadata = ListDetailSceneStrategy.detailPane()) {
						PrivacyRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<Update>(metadata = ListDetailSceneStrategy.detailPane()) {
						UpdateRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<RainClassDetail>(metadata = ListDetailSceneStrategy.extraPane()) {
						RainClassDetailRoute(
								backStack,
								it,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<RainClassHomework>(metadata = ListDetailSceneStrategy.extraPane()) {
						RainClassHomeworkRoute(
								backStack = backStack,
								navKey = it,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current,
						)
					}
					entry<Ketangpai>(metadata = ListDetailSceneStrategy.detailPane()) {
						KetangpaiRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<KetangpaiDetail>(metadata = ListDetailSceneStrategy.extraPane()) {
						KetangpaiDetailRoute(
								backStack,
								it,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<KetangpaiHomework>(metadata = ListDetailSceneStrategy.extraPane()) {
						KetangpaiHomeworkRoute(
								backStack = backStack,
								navKey = it,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current,
						)
					}
					entry<AssistantEvaluation>(metadata = ListDetailSceneStrategy.detailPane()) {
						AssistantEvaluationRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<AssistantInfo>(metadata = ListDetailSceneStrategy.detailPane()) {
						AssistantInfoRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<RoomQuery>(metadata = ListDetailSceneStrategy.detailPane()) {
						RoomQueryRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<CourseQuery>(metadata = ListDetailSceneStrategy.detailPane()) {
						CourseQueryRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<News>(metadata = ListDetailSceneStrategy.detailPane()) {
						NewsRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
					entry<StudentPartTime>(metadata = ListDetailSceneStrategy.detailPane()) {
						StudentPartTimeRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
						)
					}
				})
			}
		}
	}

	@Composable
	fun UpdateDialog(response: JsonObject) {
		var showUpdateDialog by remember { mutableStateOf(false) }
		var dismissed by remember { mutableStateOf(false) }
		var title = R.string.release_version_detected
		var content = ""
		var link = ""
		var enforce = false
		if (dismissed) return
		if (PackageInfoCompat.getLongVersionCode(
					packageManager.getPackageInfo(
							packageName, 0
					)
			) < (response.getInteger("version") ?: 0)
		) {
			path = "${
				Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
			}/${getString(R.string.app_name)}${response.getString("versionName")}.apk"
			link = response.getString(
					"link",
					"https://github.com/SYSU-Tang/Sysuer/releases/latest/download/app-release.apk"
			)
			content = response.getString("description", "暂无更新描述")
			title = R.string.release_version_detected
			enforce = response.getBooleanValue("enforce", false)
			showUpdateDialog = true
		} else if (settingManager.developerMode && settingManager.betaCheck) {
			if (response.containsKey("minorVersion") && response.containsKey("majorVersion") && response.containsKey(
						"generationVersion"
				)
			) {
				val minorVersion = response.getInteger("minorVersion") ?: 0
				val majorVersion = response.getInteger("majorVersion") ?: 0
				val generationVersion = response.getInteger("generationVersion") ?: 0
				val isBeta = response.getBooleanValue("isBeta", true)
				if (generationVersion > BuildConfig.VERSION_GENERATION || (generationVersion == BuildConfig.VERSION_GENERATION && majorVersion > BuildConfig.VERSION_MAJOR) || (generationVersion == BuildConfig.VERSION_GENERATION && majorVersion == BuildConfig.VERSION_MAJOR && minorVersion > BuildConfig.VERSION_MINOR) && isBeta) {
					val versionName = "${generationVersion}.${majorVersion}.${minorVersion}-beta"
					path = "${
						Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
					}/${getString(R.string.app_name)}$versionName.apk"
					link = response.getString(
							"previewLink",
							"https://github.com/SYSU-Tang/Sysuer/releases/download/$versionName/app-release.apk"
					)
					title = R.string.beta_version_detected
					content = response.getString("previewDescription", "暂无更新描述")
					showUpdateDialog = true
				}
			}
		}
		fun close() {
			if (!enforce) {
				dismissed = true
				showUpdateDialog = false
			}
		}

		if (showUpdateDialog) {
			val apkController = com.miyuyan.sysuer.extra.rememberUpdateApkController(
				link = link,
				path = path,
			)
			val primaryLabel = com.miyuyan.sysuer.extra.updatePrimaryButtonText(apkController.state)
			val updateActions = buildList {
				add(
					DialogAction(
						text = primaryLabel,
						role = DialogActionRole.Primary,
						enabled = !apkController.isBusy,
						onClick = { apkController.onPrimaryAction() },
					)
				)
				add(
					DialogAction(
						text = stringResource(R.string.download_in_browser),
						onClick = {
							startActivity(Intent(Intent.ACTION_VIEW, link.toUri()))
							close()
						},
					)
				)
				add(
					DialogAction(
						text = stringResource(R.string.download_in_system),
						onClick = {
							downloadLink = link
							downloadId = getSystemService(DownloadManager::class.java).enqueue(
								DownloadManager.Request(link.toUri())
									.setDestinationUri(Uri.fromFile(File(path)))
									.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
							)
							close()
						},
					)
				)
				if (!enforce) {
					add(
						DialogAction(
							text = stringResource(R.string.cancel),
							onClick = { close() },
						)
					)
				}
			}
			DesignAlertDialog(
				title = stringResource(title),
				onDismissRequest = { close() },
				actions = updateActions,
			) {
				Column(
					modifier = Modifier.fillMaxWidth(),
					verticalArrangement = Arrangement.spacedBy(8.dp),
				) {
					Box(
						modifier = Modifier.weight(1f, fill = false),
					) {
						Markdown(
							content,
							modifier = Modifier.bottomSheetVerticalScroll(),
							typography = markdownTypography(
								h3 = MaterialTheme.typography.titleLarge
							),
						)
					}
					if (apkController.showProgressBar) {
						com.miyuyan.sysuer.theme.design.DesignLinearProgressIndicator(
							progress = apkController.progressFraction,
							modifier = Modifier.fillMaxWidth(),
						)
					}
				}
			}
		}
	}

	override fun onRequestPermissionsResult(
		requestCode: Int,
		permissions: Array<String>,
		grantResults: IntArray,
	) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults)
		if (requestCode == PERMISSION_GRANTED) {
			if (grantResults.isNotEmpty() && grantResults[0] == PERMISSION_GRANTED) config.toast(
					R.string.permission_granted
			)
		}
	}

	override fun onDestroy() {
		super.onDestroy()
		if (receiverRegistered) {
			unregisterReceiver(receiver)
			receiver = null
			receiverRegistered = false
		}
		Shizuku.removeBinderReceivedListener(binderReceivedListener)
		Shizuku.removeRequestPermissionResultListener(requestPermissionResultListener)
	}
}

@Composable
fun ServiceSearchResults(
	results: List<ServiceConfig>, onResultClick: (ServiceConfig) -> Unit

) {
	if (results.isEmpty()) Text(
			text = stringResource(R.string.search),
			modifier = Modifier.padding(dimensionResource(R.dimen.content_padding)),
			style = MaterialTheme.typography.bodyMedium,
	)
	else LazyColumn(modifier = Modifier.fillMaxSize()) {
		items(results, key = { it.id }) { item ->
			ListItem(
					overlineContent = {
						item.name?.let {
							Text(
									it,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
									style = MaterialTheme.typography.titleMedium,
							)
						}
					},
					modifier = Modifier.clickable(onClick = { onResultClick(item) }),
			) {
				item.description?.let {
					Text(
							it,
							overflow = TextOverflow.Ellipsis,
							style = MaterialTheme.typography.bodySmall,
					)
				}
			}
		}
	}
}
