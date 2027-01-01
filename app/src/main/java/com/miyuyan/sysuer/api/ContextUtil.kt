package com.miyuyan.sysuer.api

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.google.android.material.color.MaterialColors
import com.miyuyan.sysuer.Application
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.LoginManager.LoginListener
import com.miyuyan.sysuer.preference.PrivacyPreference
import com.miyuyan.sysuer.rainClass.QrCode
import com.miyuyan.sysuer.theme.SysuerTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import okhttp3.Cookie
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import java.io.IOException
import java.lang.ref.WeakReference
import java.util.Base64
import java.util.UUID
import java.util.concurrent.CompletableFuture
import kotlin.concurrent.Volatile
import kotlin.math.roundToInt

class ContextUtil(val context: Context) {

	fun getAvailableActivity(): FragmentActivity? =
		if (context is FragmentActivity && !context.isFinishing && !context.isDestroyed) context
		else (context.applicationContext as? Application)?.currentActivity?.let {
			if (!it.isFinishing && !it.isDestroyed) it else null
		}

	private val privacyPreference = PrivacyPreference(context.applicationContext)
	// 惰性初始化：避免随 ContextUtil 构造而提前创建 OkHttpClient / CookieStore（及触发 WebView 初始化）
	private val loginManager: LoginManager by lazy { LoginManager(context.applicationContext) }
	// 惰性初始化：Tink AndroidKeysetManager 需访问 AndroidKeyStore（数百 ms），
	// 避免在冷启动关键路径上随 ContextUtil 构造而同步执行
	val accountManager: AccountManager by lazy { AccountManager.getInstance(context.applicationContext) }
//	private val handler = Handler(Looper.getMainLooper())
	//	val disposable: CompositeDisposable = CompositeDisposable()
	private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
	private val accountDialogState = mutableStateOf<AccountDialogState?>(null)
	private var accountDialogView: ComposeView? = null
	private var accountDialogActivityRef: WeakReference<FragmentActivity>? = null
	private var accountDialogVersion = 0
	private var activeDialogService: String? = null
	private var activeDialogHost: String = TargetHost.SYSU
	private var activeDialogAfterLogin: Runnable? = null
	private var activeDialogOnAccountLocked: (() -> Unit)? = null

	init {
		if (userName.isNotEmpty() && password.isNotEmpty()) coroutineScope.launch(Dispatchers.IO) {
			accountManager.setAccount(
					TargetHost.SYSU, userName, password, true
			)
			privacyPreference.clearCredentials()
		}
	}

	fun getColorFromAttr(attr: Int): Int
//		val typedValue = TypedValue()
//		context.theme.resolveAttribute(attr, typedValue, true)
			= MaterialColors.getColor(context, attr, context.getColor(R.color.md_theme_primary))


	/**
	 * 将 dp 值转换为 px 值
	 * 
	 * @param dps dp 值
	 * @return 对应的 px 值
	 */
	fun dpToPx(dps: Int): Int = (context.resources.displayMetrics.density * dps).roundToInt()
	private val userName: String
		/**
		 * 获取用户名
		 * 
		 * @return 用户名
		 */
		get() = privacyPreference.username
	private val password: String
		/**
		 * 获取密码
		 * 
		 * @return 密码
		 */
		get() = privacyPreference.password

	/**
	 * 复制文本到剪贴板
	 * 
	 * @param tag  剪贴板标签
	 * @param text 要复制的文本
	 */
	fun copy(tag: String?, text: String?) {
		context.getSystemService(ClipboardManager::class.java)
			.setPrimaryClip(ClipData.newPlainText(tag, text))
	}

	/**
	 * 显示 Toast 消息（自动切换到主线程）
	 *
	 * @param resource 字符串资源 ID
	 */
	fun toast(resource: Int) {
		ContextCompat.getMainExecutor(context).execute {
			Toast.makeText(context, resource, Toast.LENGTH_LONG).show()
		}
	}

	/**
	 * 显示 Toast 消息（自动切换到主线程）
	 *
	 * @param toast 要显示的文本
	 */
	fun toast(toast: String?) {
		ContextCompat.getMainExecutor(context).execute {
			Toast.makeText(context, toast, Toast.LENGTH_LONG).show()
		}
	}

	/**
	 * 登录
	 * 
	 * @param service    登录 URL,建议使用 TargeterURL 中的默认登录 URL
	 * @param afterLogin 登录成功后的回调 Runnable 对象
	 */
	fun loginForUrl(
		service: String,
		host: String,
		captcha: String?,
		afterLogin: Runnable?,
		onAccountLocked: (() -> Unit)? = null,
	) {
		coroutineScope.launch {
			val [username, password] = accountManager.getActiveAccount(host)
			if (username.isNotEmpty() && password.isNotEmpty() && service.isNotEmpty()) performLogin(
					service, host, username, password, captcha, afterLogin, onAccountLocked
			)
			else changeAccount(service, host, captcha, afterLogin, onAccountLocked)
		}
	}

	fun loginByQrCode(
		host: String,
		imageView: ImageView,
		onQrCodeBitmap: ((Bitmap) -> Unit)? = null,
		afterLogin: Runnable?,
	): QrCode? {
		val qrCode = when (host) {
			TargetHost.YU_KE_TANG -> loginManager.loginForYuketang(imageView, onQrCodeBitmap)
			else -> null
		}
		loginManager.loginListener = object : LoginListener {
			override fun onSuccess() {
				afterLogin?.run()
			}

			override fun onError(code: String?, message: String?) {
				toast(message ?: "")
			}
		}
		return qrCode
	}

	private fun performLogin(
		service: String,
		host: String,
		username: String,
		password: String,
		captcha: String?,
		afterLogin: Runnable?,
		onAccountLocked: (() -> Unit)? = null,
	) {
		loginManager.loginListener = object : LoginListener {
			override fun onSuccess() {
				afterLogin?.run()
			}

			override fun onError(code: String?, message: String?) {
				println("Login error: $code, $message")
				when (code) {
					"SSO10002", "30506" -> {
						changeAccount(service, host, null, afterLogin, onAccountLocked)
						toast(message)
					}

					"SSO10093" -> {
						changeAccount(service, host, captcha ?: "", afterLogin, onAccountLocked)
					}

					"SSO10023" -> {
						changeAccount(service, host, "", afterLogin, onAccountLocked)
						toast(message)
					}

					LoginManager.CODE_ACCOUNT_LOCKED -> {
						onAccountLocked?.invoke()
						toast(
							message?.takeIf { it.isNotBlank() }
								?: context.getString(R.string.jwxt_account_locked)
						)
					}

					else -> toast(message)
				}
			}
		}
		loginManager.loginForSysu(username, password, service, captcha)
	}

	fun login(service: String, afterLogin: Runnable?) {
		login(service = service, afterLogin = afterLogin, onAccountLocked = null)
	}

	fun login(
		service: String,
		afterLogin: Runnable?,
		onAccountLocked: (() -> Unit)?,
	) {
		loginForUrl(service, TargetHost.SYSU, null, afterLogin, onAccountLocked)
	}

	private fun loadCaptchaBytes(onLoaded: (ByteArray) -> Unit) {
		CompletableFuture.supplyAsync {
			try {
				loginManager.client.newCall(
						Request.Builder()
							.url("https://cas.sysu.edu.cn/esc-sso/api/v1/image/getRandcode")
							.build()
				).execute().use { response ->
					if (response.isSuccessful) response.body.bytes()
					else null
				}
			} catch (_: IOException) {
				null
			}
		}.thenAccept { bytes ->
			if (bytes != null) ContextCompat.getMainExecutor(context).execute {
				onLoaded(bytes)
			}
		}
	}

	private fun detachAccountDialogHost() {
		accountDialogView?.let { view ->
			(view.parent as? ViewGroup)?.removeView(view)
		}
		accountDialogView = null
		accountDialogActivityRef = null
	}

	private fun dismissAccountDialog() {
		accountDialogState.value = null
		detachAccountDialogHost()
	}

	private fun ensureAccountDialogHost(activity: FragmentActivity) {
		if (accountDialogView != null && accountDialogActivityRef?.get() === activity) return
		detachAccountDialogHost()
		val root = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
		val hostView = ComposeView(activity).apply {
			setViewTreeLifecycleOwner(activity)
			setViewTreeViewModelStoreOwner(activity)
			setViewTreeSavedStateRegistryOwner(activity)
			setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
			setContent {
				val state = accountDialogState.value ?: return@setContent
				SysuerTheme {
					AccountDialog(
							state = state,
							onDismiss = { dismissAccountDialog() },
							onRefreshCaptcha = {
								loadCaptchaBytes { bytes ->
									accountDialogState.value = accountDialogState.value?.copy(
											captchaBytes = bytes
									)
								}
							},
							onConfirm = { username, password, captcha ->
								if (username.isEmpty() || password.isEmpty()) {
									toast(R.string.username_password_warning)
									false
								} else {
									val host = activeDialogHost
									val service = activeDialogService
									val afterLogin = activeDialogAfterLogin
									val onAccountLocked = activeDialogOnAccountLocked
									coroutineScope.launch {
										accountManager.setAccount(host, username, password, true)
										service?.let {
											performLogin(
													it,
													host,
													username,
													password,
													captcha,
													afterLogin,
													onAccountLocked,
											)
										}
									}
									true
								}
							},
					)
				}
			}
		}
		root.addView(
				hostView,
				ViewGroup.LayoutParams(
						ViewGroup.LayoutParams.MATCH_PARENT,
						ViewGroup.LayoutParams.MATCH_PARENT,
				),
		)
		accountDialogView = hostView
		accountDialogActivityRef = WeakReference(activity)
	}

	fun changeAccount(
		service: String?,
		host: String,
		captcha: String? = null,
		afterLogin: Runnable? = null,
		onAccountLocked: (() -> Unit)? = null,
	) {
		val activity = getAvailableActivity() ?: return
		activeDialogService = service
		activeDialogHost = host
		activeDialogAfterLogin = afterLogin
		activeDialogOnAccountLocked = onAccountLocked

		ContextCompat.getMainExecutor(activity).execute {
			if (activity.isFinishing || activity.isDestroyed) return@execute
			if (captcha != null) {
				loginManager.cookieJar.saveFromResponse(
						"https://cas.sysu.edu.cn/esc-sso/api/v1/image/getRandcode".toHttpUrl(),
						listOf(
								Cookie.Builder().name("SESSION").value(
										Base64.getEncoder().encodeToString(
												UUID.randomUUID().toString().toByteArray()
										)
								).domain("cas.sysu.edu.cn").build()
						)
				)
			}
			coroutineScope.launch {
				val [savedUsername, savedPassword] = accountManager.getActiveAccount(host)
				if (activity.isFinishing || activity.isDestroyed) return@launch
				val version = ++accountDialogVersion
				accountDialogState.value = AccountDialogState(
						initialUsername = savedUsername,
						initialPassword = savedPassword,
						showCaptcha = captcha != null,
						initialCaptcha = captcha ?: "",
						captchaBytes = null,
						version = version,
				)
				ensureAccountDialogHost(activity)
				if (captcha != null) {
					loadCaptchaBytes { bytes ->
						val current = accountDialogState.value
						if (current != null && current.version == version) {
							accountDialogState.value = current.copy(captchaBytes = bytes)
						}
					}
				}
			}
		}
	}

	fun dispose() {
		dismissAccountDialog()
		coroutineScope.cancel()
	}

	val width
		get() = if (SDK_INT >= Build.VERSION_CODES.R) ContextCompat.getSystemService(
				context, WindowManager::class.java
		)?.currentWindowMetrics?.bounds?.width()
		else context.resources.displayMetrics.widthPixels

	val height
		get() = if (SDK_INT >= Build.VERSION_CODES.R) ContextCompat.getSystemService(
				context, WindowManager::class.java
		)?.currentWindowMetrics?.bounds?.height()
		else context.resources.displayMetrics.heightPixels

	val column: Int
		/**
		 * 获取列数，根据屏幕宽度动态调整，手机屏幕为一列，以此类推
		 *
		 * @return 列数（1、2 或 3）
		 */
		get() = width?.let {
			if (it < dpToPx(540)) 1 else if (it < dpToPx(900)) 2 else 3
		} ?: 1

	companion object {
		@SuppressLint("StaticFieldLeak")
		@Volatile
		private var INSTANCE: ContextUtil? = null
		fun getInstance(context: Context): ContextUtil =
			INSTANCE ?: synchronized(ContextUtil::class.java) {
				INSTANCE ?: ContextUtil(context.applicationContext).also { INSTANCE = it }
			}
	}
}



