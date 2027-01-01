package com.miyuyan.sysuer.model

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.extra.DeveloperActivity
import com.miyuyan.sysuer.preference.SettingPreference

/**
 * 托管 [SysuerMcpServer] 的 `specialUse` 前台服务。
 *
 * 在 Android 15/16 及部分定制系统（如 HyperOS）上，退到后台的普通进程会触发 `APP_BACKGROUND`
 * 出站网络与 DNS 拦截，虽然 `127.0.0.1` 回环端口仍可响应，但访问校内或公网域名会报
 * `UnknownHostException`。通过前台服务维持 `FGS` 进程状态即可保持后台 MCP 调用正常联网。
 */
class McpForegroundService : Service() {

	override fun onBind(intent: Intent?): IBinder? = null

	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		when (intent?.action) {
			ACTION_STOP -> {
				SettingPreference(this).mcpEnabled = false
				SysuerMcpServer.stop()
				stopForegroundAndSelf()
				return START_NOT_STICKY
			}

			else -> {
				val sp = SettingPreference(this)
				val port = intent?.getIntExtra(EXTRA_PORT, sp.mcpPort) ?: sp.mcpPort
				val readOnly = intent?.getBooleanExtra(EXTRA_READ_ONLY, sp.mcpReadOnly) ?: sp.mcpReadOnly
				val token = intent?.getStringExtra(EXTRA_TOKEN) ?: sp.mcpToken

				ensureChannel()
				val promoted = promoteToForeground(buildNotification(contentText = getString(R.string.dev_mcp_notification_starting)))

				if (!sp.developerMode || !sp.mcpEnabled) {
					SysuerMcpServer.stop()
					stopForegroundAndSelf()
					return START_NOT_STICKY
				}

				SysuerMcpServer.start(applicationContext, port, readOnly, token)
				when (val serverState = SysuerMcpServer.state.value) {
					is SysuerMcpServer.ServerState.Running -> {
						if (promoted) {
							isRunning = true
							val runningText = getString(R.string.dev_mcp_notification_text, serverState.url)
							val notificationManager = NotificationManagerCompat.from(this)
							if (notificationManager.areNotificationsEnabled()) {
								try {
									notificationManager.notify(
										NOTIFICATION_ID,
										buildNotification(contentText = runningText),
									)
								} catch (_: SecurityException) {
								}
							}
						} else {
							isRunning = false
							stopSelf()
						}
					}

					is SysuerMcpServer.ServerState.Error,
					SysuerMcpServer.ServerState.Stopped -> {
						isRunning = false
						stopForegroundAndSelf()
					}
				}
				return START_NOT_STICKY
			}
		}
	}

	override fun onDestroy() {
		isRunning = false
		ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
		super.onDestroy()
	}

	private fun stopForegroundAndSelf() {
		isRunning = false
		ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
		stopSelf()
	}

	private fun ensureChannel() {
		val manager = NotificationManagerCompat.from(this)
		val channel = NotificationChannelCompat.Builder(
			CHANNEL_ID,
			NotificationManagerCompat.IMPORTANCE_LOW,
		)
			.setName(getString(R.string.dev_mcp_notification_channel))
			.setShowBadge(false)
			.build()
		manager.createNotificationChannel(channel)
	}

	private fun promoteToForeground(notification: Notification): Boolean {
		val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
			ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
		} else {
			0
		}
		return try {
			ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
			true
		} catch (e: IllegalStateException) {
			Log.w(TAG, "startForeground rejected due to background restriction", e)
			false
		} catch (e: SecurityException) {
			Log.w(TAG, "startForeground rejected with SecurityException", e)
			false
		}
	}

	private fun buildNotification(contentText: String): Notification {
		val openIntent = Intent(this, DeveloperActivity::class.java).apply {
			flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
		}
		val contentPendingIntent = PendingIntent.getActivity(
			this,
			0,
			openIntent,
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
		)
		val stopIntent = Intent(this, McpForegroundService::class.java).apply {
			action = ACTION_STOP
		}
		val stopPendingIntent = PendingIntent.getService(
			this,
			1,
			stopIntent,
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
		)
		return NotificationCompat.Builder(this, CHANNEL_ID)
			.setSmallIcon(R.drawable.ic_launcher_foreground)
			.setContentTitle(getString(R.string.dev_mcp_notification_title))
			.setContentText(contentText)
			.setContentIntent(contentPendingIntent)
			.setOngoing(true)
			.setOnlyAlertOnce(true)
			.setPriority(NotificationCompat.PRIORITY_LOW)
			.addAction(0, getString(R.string.dev_mcp_notification_stop), stopPendingIntent)
			.build()
	}

	companion object {
		private const val TAG = "McpForegroundService"
		private const val CHANNEL_ID = "mcp_server_channel"
		private const val NOTIFICATION_ID = 2001
		private const val ACTION_START = "com.miyuyan.sysuer.action.MCP_START"
		private const val ACTION_STOP = "com.miyuyan.sysuer.action.MCP_STOP"
		private const val EXTRA_PORT = "port"
		private const val EXTRA_READ_ONLY = "read_only"
		private const val EXTRA_TOKEN = "token"

		@Volatile
		var isRunning: Boolean = false
			private set

		/** 启动（或按新端口重启）MCP 前台服务；若当前处于后台受限场景则回退为进程内启动并等待回到前台时提升。 */
		fun start(context: Context, port: Int, readOnly: Boolean, token: String) {
			val appContext = context.applicationContext ?: context
			val intent = Intent(appContext, McpForegroundService::class.java).apply {
				action = ACTION_START
				putExtra(EXTRA_PORT, port)
				putExtra(EXTRA_READ_ONLY, readOnly)
				putExtra(EXTRA_TOKEN, token)
			}
			try {
				ContextCompat.startForegroundService(appContext, intent)
			} catch (e: IllegalStateException) {
				Log.w(TAG, "Cannot start MCP foreground service from background, falling back in-process", e)
				SysuerMcpServer.start(appContext, port, readOnly, token)
			} catch (e: SecurityException) {
				Log.w(TAG, "SecurityException starting MCP foreground service, falling back in-process", e)
				SysuerMcpServer.start(appContext, port, readOnly, token)
			}
		}

		/** 停止本地 MCP 服务并移除前台服务通知。 */
		fun stop(context: Context) {
			val appContext = context.applicationContext ?: context
			SysuerMcpServer.stop()
			isRunning = false
			runCatching {
				appContext.stopService(Intent(appContext, McpForegroundService::class.java))
			}
		}
	}
}
