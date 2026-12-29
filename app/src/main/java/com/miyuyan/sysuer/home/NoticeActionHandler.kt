package com.miyuyan.sysuer.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.core.net.toUri
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.DownloadManager
import com.miyuyan.sysuer.home.data.NoticeAction
import com.miyuyan.sysuer.home.data.NoticeActionType
import com.miyuyan.sysuer.home.data.RemoteNotice
import com.miyuyan.sysuer.home.data.isHttpUrl
import com.miyuyan.sysuer.home.data.sanitizeDownloadFileName
import com.miyuyan.sysuer.nav.About
import com.miyuyan.sysuer.nav.AcademyNotification
import com.miyuyan.sysuer.nav.Agenda
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.CET
import com.miyuyan.sysuer.nav.ClassroomQuery
import com.miyuyan.sysuer.nav.Complaint
import com.miyuyan.sysuer.nav.CourseSchedule
import com.miyuyan.sysuer.nav.CourseSelection
import com.miyuyan.sysuer.nav.Developer
import com.miyuyan.sysuer.nav.Dorm
import com.miyuyan.sysuer.nav.EnergyFee
import com.miyuyan.sysuer.nav.Evaluation
import com.miyuyan.sysuer.nav.Exam
import com.miyuyan.sysuer.nav.Grade
import com.miyuyan.sysuer.nav.GymReservation
import com.miyuyan.sysuer.nav.Homework
import com.miyuyan.sysuer.nav.JsList
import com.miyuyan.sysuer.nav.LeaveReturnRegistration
import com.miyuyan.sysuer.nav.LeaveSlip
import com.miyuyan.sysuer.nav.NetPay
import com.miyuyan.sysuer.nav.News
import com.miyuyan.sysuer.nav.Pay
import com.miyuyan.sysuer.nav.Privacy
import com.miyuyan.sysuer.nav.RainClass
import com.miyuyan.sysuer.nav.SchoolBus
import com.miyuyan.sysuer.nav.SchoolCalendar
import com.miyuyan.sysuer.nav.Setting
import com.miyuyan.sysuer.nav.Todo
import com.miyuyan.sysuer.nav.Update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File

/**
 * 白名单映射远程通知中的 route 键名到应用内 [NavKey]，避免任意反射跳转。
 */
fun resolveNoticeRoute(rawKey: String): NavKey? = when (rawKey.trim().lowercase()) {
	"update" -> Update
	"setting", "settings" -> Setting
	"about" -> About
	"privacy" -> Privacy
	"developer" -> Developer
	"course_schedule", "schedule" -> CourseSchedule
	"exam", "exams" -> Exam
	"grade", "grades" -> Grade
	"todo", "todos" -> Todo
	"agenda" -> Agenda
	"homework" -> Homework
	"news" -> News
	"academy_notification", "notification" -> AcademyNotification
	"evaluation" -> Evaluation
	"course_selection" -> CourseSelection
	"school_calendar", "calendar" -> SchoolCalendar
	"classroom_query" -> ClassroomQuery
	"school_bus" -> SchoolBus
	"energy_fee", "energy" -> EnergyFee
	"pay" -> Pay
	"net_pay" -> NetPay
	"gym", "gym_reservation" -> GymReservation
	"complaint" -> Complaint
	"js_list", "js" -> JsList()
	"rain_class" -> RainClass
	"leave_return_registration", "leave_return" -> LeaveReturnRegistration
	"leave_slip" -> LeaveSlip
	"dorm" -> Dorm
	"cet" -> CET
	else -> null
}

fun executeNoticeAction(
	context: Context,
	backStack: MutableList<NavKey>,
	notice: RemoteNotice,
	action: NoticeAction,
	isEnglish: Boolean,
	coroutineScope: CoroutineScope,
	snackbarHostState: SnackbarHostState,
) {
	fun showMessage(message: String) {
		coroutineScope.launch {
			snackbarHostState.showSnackbar(message)
		}
	}

	val title = notice.localizedTitle(isEnglish)
	when (action.type) {
		NoticeActionType.NONE -> Unit

		NoticeActionType.VIEW -> {
			if (isHttpUrl(action.url)) {
				backStack.add(Browser(action.url, title))
			} else {
				showMessage(context.getString(R.string.notice_invalid_action))
			}
		}

		NoticeActionType.EXTERNAL -> {
			val opened = runCatching {
				val intent = Intent(Intent.ACTION_VIEW, action.url.toUri())
					.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				context.startActivity(intent)
			}.isSuccess
			if (!opened) {
				showMessage(context.getString(R.string.notice_invalid_action))
			}
		}

		NoticeActionType.UPDATE -> {
			backStack.add(Update)
		}

		NoticeActionType.ROUTE -> {
			val dest = resolveNoticeRoute(action.target)
			if (dest != null) {
				backStack.add(dest)
			} else {
				showMessage(context.getString(R.string.notice_invalid_action))
			}
		}

		NoticeActionType.COPY -> {
			val text = action.target.ifBlank { action.url }.ifBlank { notice.localizedContent(isEnglish) }
			if (text.isNotBlank()) {
				val clipboard = context.getSystemService(ClipboardManager::class.java)
				clipboard?.setPrimaryClip(ClipData.newPlainText(title, text))
				showMessage(context.getString(R.string.copy_successfully))
			} else {
				showMessage(context.getString(R.string.notice_invalid_action))
			}
		}

		NoticeActionType.SHARE -> {
			val text = action.target.ifBlank { action.url }.ifBlank { notice.localizedContent(isEnglish) }
			if (text.isNotBlank()) {
				val sent = runCatching {
					val shareIntent = Intent(Intent.ACTION_SEND).apply {
						type = "text/plain"
						putExtra(Intent.EXTRA_SUBJECT, title)
						putExtra(Intent.EXTRA_TEXT, text)
					}
					context.startActivity(
						Intent.createChooser(shareIntent, context.getString(R.string.share))
							.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
					)
				}.isSuccess
				if (!sent) showMessage(context.getString(R.string.notice_invalid_action))
			} else {
				showMessage(context.getString(R.string.notice_invalid_action))
			}
		}

		NoticeActionType.DOWNLOAD -> {
			if (!isHttpUrl(action.url)) {
				showMessage(context.getString(R.string.notice_invalid_action))
				return
			}
			val safeName = sanitizeDownloadFileName(action.fileName, action.url)
			val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
			val destPath = File(downloadDir, safeName).absolutePath
			showMessage(context.getString(R.string.notice_download_started, safeName))
			DownloadManager.downloadFile(
				context = context,
				url = action.url,
				path = destPath,
				notify = true,
				listener = object : DownloadManager.DownloadListener {
					override fun onDownloadProgress(progress: Long, total: Long) = Unit

					override fun onDownloadComplete(path: String?) {
						val savedPath = path ?: destPath
						coroutineScope.launch {
							val result = snackbarHostState.showSnackbar(
								message = context.getString(R.string.notice_download_complete, safeName),
								actionLabel = context.getString(R.string.notice_open_file),
								duration = SnackbarDuration.Long,
							)
							if (result == SnackbarResult.ActionPerformed) {
								val opened = runCatching {
									DownloadManager.openFile(context, savedPath)
								}.isSuccess
								if (!opened) {
									snackbarHostState.showSnackbar(
										context.getString(R.string.notice_invalid_action)
									)
								}
							}
						}
					}

					override fun onDownloadError(code: Int, message: String?) {
						coroutineScope.launch {
							snackbarHostState.showSnackbar(
								context.getString(R.string.notice_download_failed, safeName)
							)
						}
					}
				},
			)
		}
	}
}
