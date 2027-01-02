package com.miyuyan.sysuer.extra

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.DownloadManager as SysuerDownloadManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

private val SHA256_HEX_REGEX = Regex("""\b([0-9a-fA-F]{64})\b""")

sealed interface ApkDownloadState {
	data object Idle : ApkDownloadState
	data class Downloading(val downloadedBytes: Long, val totalBytes: Long) : ApkDownloadState
	data object Verifying : ApkDownloadState
	data object ReadyToInstall : ApkDownloadState
}

sealed interface ApkVerificationResult {
	data object Verified : ApkVerificationResult
	data object NotRequired : ApkVerificationResult
	data object FileMissing : ApkVerificationResult
	data class Mismatch(val expected: String, val actual: String) : ApkVerificationResult
	data object ExpectedHashUnavailable : ApkVerificationResult
}

/**
 * GitHub APK 下载链接判定与 SHA-256 校验工具（供 [UpdateRoute]、[com.miyuyan.sysuer.MainActivity] 与通知下载共用）。
 */
object AppUpdateHelper {

	/** 判断 URL 是否为来自 GitHub（github.com / *.githubusercontent.com）的 APK 下载链接 */
	fun isGithubApkUrl(url: String): Boolean {
		val trimmed = url.trim()
		if (trimmed.isEmpty()) return false
		val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
		val host = uri.host?.lowercase(Locale.ROOT) ?: return false
		val path = uri.path?.lowercase(Locale.ROOT) ?: return false
		val isGithubHost = host == "github.com" ||
			host.endsWith(".github.com") ||
			host == "githubusercontent.com" ||
			host.endsWith(".githubusercontent.com")
		return isGithubHost && path.endsWith(".apk")
	}

	/** 构造 GitHub APK 对应的 `.sha256` 校验文件地址；非 GitHub APK 返回 `null` */
	fun sha256SidecarUrl(apkUrl: String): String? {
		if (!isGithubApkUrl(apkUrl)) return null
		val trimmed = apkUrl.trim()
		val hashIdx = trimmed.indexOf('#')
		val fragment = if (hashIdx >= 0) trimmed.substring(hashIdx) else ""
		val withoutFragment = if (hashIdx >= 0) trimmed.substring(0, hashIdx) else trimmed
		val queryIdx = withoutFragment.indexOf('?')
		val query = if (queryIdx >= 0) withoutFragment.substring(queryIdx) else ""
		val base = if (queryIdx >= 0) withoutFragment.substring(0, queryIdx) else withoutFragment
		return "$base.sha256$query$fragment"
	}

	/** 从裸哈希或 `sha256sum` 格式文本中提取小写 64 位 SHA-256 十六进制字符串 */
	fun parseSha256Text(raw: String?): String? {
		if (raw.isNullOrBlank()) return null
		val cleaned = raw.removePrefix("\uFEFF").trim()
		return SHA256_HEX_REGEX.find(cleaned)?.groupValues?.get(1)?.lowercase(Locale.ROOT)
	}

	/** 流式计算本地文件的 SHA-256（小写十六进制），文件不存在或读取失败返回 `null` */
	fun computeFileSha256(file: File): String? {
		if (!file.isFile) return null
		return runCatching {
			val digest = MessageDigest.getInstance("SHA-256")
			FileInputStream(file).use { input ->
				val buffer = ByteArray(64 * 1024)
				while (true) {
					val read = input.read(buffer)
					if (read <= 0) break
					digest.update(buffer, 0, read)
				}
			}
			digest.digest().joinToString("") { "%02x".format(it) }
		}.getOrNull()
	}

	/** 格式化下载大小/进度字符串（例如 `3.2MB/10.7MB` 或 `3.2MB`） */
	fun formatDownloadSize(bytes: Long): String {
		val safe = bytes.coerceAtLeast(0L)
		val mb = safe / (1024.0 * 1024.0)
		return if (mb >= 1.0) {
			String.format(Locale.US, "%.1fMB", mb)
		} else {
			String.format(Locale.US, "%.0fKB", safe / 1024.0)
		}
	}

	fun formatDownloadProgress(downloadedBytes: Long, totalBytes: Long): String =
		if (totalBytes > 0L) {
			"${formatDownloadSize(downloadedBytes)}/${formatDownloadSize(totalBytes)}"
		} else {
			formatDownloadSize(downloadedBytes)
		}

	/** 拉取 GitHub Release 附带的 `.sha256` 校验值 */
	suspend fun fetchExpectedSha256(
		apkUrl: String,
		client: OkHttpClient = SysuerDownloadManager.okHttpClient,
	): String? {
		val sidecarUrl = sha256SidecarUrl(apkUrl) ?: return null
		return withContext(Dispatchers.IO) {
			runCatching {
				val request = Request.Builder().url(sidecarUrl).build()
				client.newCall(request).execute().use { response ->
					if (!response.isSuccessful) return@use null
					parseSha256Text(response.body.string())
				}
			}.getOrNull()
		}
	}

	/** 校验本地 APK 文件的 SHA-256；非 GitHub APK 返回 [ApkVerificationResult.NotRequired] */
	suspend fun verifyApkSha256(
		apkUrl: String,
		file: File,
		expectedSha256: String? = null,
		client: OkHttpClient = SysuerDownloadManager.okHttpClient,
	): ApkVerificationResult {
		if (!isGithubApkUrl(apkUrl)) return ApkVerificationResult.NotRequired
		if (!file.isFile || file.length() <= 0L) return ApkVerificationResult.FileMissing
		val expected = expectedSha256?.let(::parseSha256Text)
			?: fetchExpectedSha256(apkUrl, client)
			?: return ApkVerificationResult.ExpectedHashUnavailable
		val actual = withContext(Dispatchers.IO) { computeFileSha256(file) }
			?: return ApkVerificationResult.FileMissing
		return if (actual.equals(expected, ignoreCase = true)) {
			ApkVerificationResult.Verified
		} else {
			ApkVerificationResult.Mismatch(expected = expected, actual = actual)
		}
	}

	/**
	 * 安装前执行 SHA-256 校验；通过时调起安装，不通过时阻止安装并提示错误（可选删除损坏文件）。
	 */
	suspend fun verifyAndOpenApk(
		context: Context,
		apkUrl: String,
		path: String,
		expectedSha256: String? = null,
		deleteOnMismatch: Boolean = false,
	): ApkVerificationResult {
		val file = File(path)
		val result = verifyApkSha256(apkUrl, file, expectedSha256)
		withContext(Dispatchers.Main) {
			val contextUtil = ContextUtil.getInstance(context)
			when (result) {
				ApkVerificationResult.Verified,
				ApkVerificationResult.NotRequired,
				-> SysuerDownloadManager.openFile(context, path)

				is ApkVerificationResult.Mismatch -> {
					if (deleteOnMismatch) file.delete()
					contextUtil.toast(R.string.apk_sha256_mismatch)
				}

				ApkVerificationResult.ExpectedHashUnavailable -> {
					contextUtil.toast(R.string.apk_sha256_fetch_failed)
				}

				ApkVerificationResult.FileMissing -> {
					contextUtil.toast(R.string.download_error)
				}
			}
		}
		return result
	}
}

@Stable
class UpdateApkController(
	private val context: Context,
	private val scope: CoroutineScope,
	val link: String,
	val path: String,
) {
	var state by mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle)
		private set

	private var cachedExpectedSha256: String? = null

	val isBusy: Boolean
		get() = state is ApkDownloadState.Downloading || state is ApkDownloadState.Verifying

	val progressFraction: Float?
		get() = when (val s = state) {
			is ApkDownloadState.Downloading ->
				if (s.totalBytes > 0L) (s.downloadedBytes.toFloat() / s.totalBytes.toFloat()).coerceIn(0f, 1f)
				else null
			ApkDownloadState.Verifying -> null
			else -> null
		}

	val showProgressBar: Boolean
		get() = isBusy

	suspend fun checkExistingFile() {
		if (link.isBlank() || path.isBlank() || isBusy) return
		val file = File(path)
		if (!file.isFile || file.length() <= 0L) {
			state = ApkDownloadState.Idle
			return
		}
		val expected = cachedExpectedSha256 ?: AppUpdateHelper.fetchExpectedSha256(link)?.also {
			cachedExpectedSha256 = it
		}
		val result = AppUpdateHelper.verifyApkSha256(link, file, expected)
		state = when (result) {
			ApkVerificationResult.Verified,
			ApkVerificationResult.NotRequired,
			-> ApkDownloadState.ReadyToInstall
			else -> ApkDownloadState.Idle
		}
	}

	fun onPrimaryAction() {
		if (link.isBlank() || path.isBlank() || isBusy) return
		when (state) {
			ApkDownloadState.ReadyToInstall -> {
				scope.launch {
					state = ApkDownloadState.Verifying
					val expected = cachedExpectedSha256 ?: AppUpdateHelper.fetchExpectedSha256(link)?.also {
						cachedExpectedSha256 = it
					}
					val result = AppUpdateHelper.verifyAndOpenApk(
						context = context,
						apkUrl = link,
						path = path,
						expectedSha256 = expected,
						deleteOnMismatch = true,
					)
					state = when (result) {
						ApkVerificationResult.Verified,
						ApkVerificationResult.NotRequired,
						-> ApkDownloadState.ReadyToInstall
						else -> ApkDownloadState.Idle
					}
				}
			}

			ApkDownloadState.Idle -> startDownload()
			is ApkDownloadState.Downloading,
			ApkDownloadState.Verifying,
			-> Unit
		}
	}

	private fun startDownload() {
		state = ApkDownloadState.Downloading(0L, -1L)
		val requiresSha256 = AppUpdateHelper.isGithubApkUrl(link)
		if (requiresSha256 && cachedExpectedSha256 == null) {
			scope.launch {
				cachedExpectedSha256 = AppUpdateHelper.fetchExpectedSha256(link)
			}
		}
		SysuerDownloadManager.downloadFile(
			context = context,
			url = link,
			path = path,
			notify = true,
			listener = object : SysuerDownloadManager.DownloadListener {
				override fun onDownloadProgress(progress: Long, total: Long) {
					scope.launch(Dispatchers.Main) {
						state = ApkDownloadState.Downloading(progress, total)
					}
				}

				override fun onDownloadComplete(path: String?) {
					val targetPath = path ?: this@UpdateApkController.path
					scope.launch {
						state = ApkDownloadState.Verifying
						val expected = cachedExpectedSha256 ?: AppUpdateHelper.fetchExpectedSha256(link)?.also {
							cachedExpectedSha256 = it
						}
						val result = AppUpdateHelper.verifyAndOpenApk(
							context = context,
							apkUrl = link,
							path = targetPath,
							expectedSha256 = expected,
							deleteOnMismatch = true,
						)
						state = when (result) {
							ApkVerificationResult.Verified,
							ApkVerificationResult.NotRequired,
							-> ApkDownloadState.ReadyToInstall
							else -> ApkDownloadState.Idle
						}
					}
				}

				override fun onDownloadError(code: Int, message: String?) {
					scope.launch(Dispatchers.Main) {
						state = ApkDownloadState.Idle
					}
				}
			},
			autoOpen = !requiresSha256,
		)
	}
}

@Composable
fun rememberUpdateApkController(link: String, path: String): UpdateApkController {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	val controller = remember(context, link, path) {
		UpdateApkController(context = context, scope = scope, link = link, path = path)
	}
	LaunchedEffect(controller) {
		controller.checkExistingFile()
	}
	return controller
}

@Composable
fun updatePrimaryButtonText(state: ApkDownloadState): String = when (state) {
	ApkDownloadState.ReadyToInstall -> stringResource(R.string.install_now)
	ApkDownloadState.Idle -> stringResource(R.string.download_in_app)
	is ApkDownloadState.Downloading -> stringResource(
		R.string.downloading_progress,
		AppUpdateHelper.formatDownloadProgress(state.downloadedBytes, state.totalBytes),
	)
	ApkDownloadState.Verifying -> stringResource(R.string.apk_sha256_verifying)
}
