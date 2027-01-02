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
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.Update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.File
import kotlin.reflect.full.primaryConstructor

/**
 * 将远程通知中的 route 键名动态解析为 `com.miyuyan.sysuer.nav` 下的 [NavKey]。
 * 支持直接传类名（如 `LeaveReturnRegistration`、`CourseSchedule`）或 snake_case（如 `leave_return_registration`）。
 */
fun resolveNoticeRoute(rawKey: String): NavKey? {
	val trimmed = rawKey.trim()
	if (trimmed.isEmpty() || '.' in trimmed || '/' in trimmed) return null
	val candidates = buildList {
		add(trimmed)
		val pascal = trimmed.split('_', '-', ' ')
			.filter { it.isNotEmpty() }
			.joinToString("") { part -> part.lowercase().replaceFirstChar { it.uppercaseChar() } }
		if (pascal.isNotEmpty() && pascal != trimmed) add(pascal)
		when (trimmed.lowercase()) {
			"settings" -> add("Setting")
			"exams" -> add("Exam")
			"grades" -> add("Grade")
			"todos" -> add("Todo")
			"schedule" -> add("CourseSchedule")
			"notification" -> add("AcademyNotification")
			"calendar" -> add("SchoolCalendar")
			"energy" -> add("EnergyFee")
			"gym" -> add("GymReservation")
			"js" -> add("JsList")
			"leave_return" -> add("LeaveReturnRegistration")
		}
	}
	for (name in candidates) {
		val key = runCatching {
			val kClass = Class.forName("com.miyuyan.sysuer.nav.$name").kotlin
			kClass.objectInstance as? NavKey
				?: kClass.primaryConstructor?.callBy(emptyMap()) as? NavKey
		}.getOrNull()
		if (key != null) return key
	}
	return null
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
			val requiresSha256 = com.miyuyan.sysuer.extra.AppUpdateHelper.isGithubApkUrl(action.url)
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
							if (requiresSha256) {
								val verifyResult = com.miyuyan.sysuer.extra.AppUpdateHelper.verifyAndOpenApk(
									context = context,
									apkUrl = action.url,
									path = savedPath,
									deleteOnMismatch = true,
								)
								if (verifyResult != com.miyuyan.sysuer.extra.ApkVerificationResult.Verified) {
									return@launch
								}
							}
							val result = snackbarHostState.showSnackbar(
								message = context.getString(R.string.notice_download_complete, safeName),
								actionLabel = context.getString(R.string.open),
								duration = SnackbarDuration.Long,
							)
							if (result == SnackbarResult.ActionPerformed) {
								if (requiresSha256) {
									com.miyuyan.sysuer.extra.AppUpdateHelper.verifyAndOpenApk(
										context = context,
										apkUrl = action.url,
										path = savedPath,
										deleteOnMismatch = true,
									)
								} else {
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
					}

					override fun onDownloadError(code: Int, message: String?) {
						coroutineScope.launch {
							snackbarHostState.showSnackbar(
								context.getString(R.string.notice_download_failed, safeName)
							)
						}
					}
				},
				autoOpen = !requiresSha256,
			)
		}
	}
}
