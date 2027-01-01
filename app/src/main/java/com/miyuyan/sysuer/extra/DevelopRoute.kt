package com.miyuyan.sysuer.extra

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.EditPreference
import com.miyuyan.preference.ItemPreference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.preference.SwitchPreference
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.academic.ComposeCalendarDemoActivity
import com.miyuyan.sysuer.model.McpForegroundService
import com.miyuyan.sysuer.model.SysuerMcpServer
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.preference.SettingPreference
import com.miyuyan.sysuer.view.ActivityPager

/**
 * 开发者选项：开关读写经 [SettingPreference] 的 DataStore，界面收集 [SettingPreference.data]
 * 在偏好变化时重组。开启开发者模式后，设置页会出现开发者选项入口。
 */
@Composable
fun DevelopRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val context = LocalContext.current
	val activity = LocalActivity.current
	val sp = remember { SettingPreference(context) }

	// DataStore 变化流：写入即时更新快照并发出新值，驱动本页重组
	val prefs by sp.data.collectAsStateWithLifecycle()
	val mcpState by SysuerMcpServer.state.collectAsStateWithLifecycle()
	val developerEnabled = prefs[SettingPreference.DEVELOPER_MODE] == true
	val mcpEnabled = prefs[SettingPreference.MCP_ENABLED] == true
	val mcpPort = prefs[SettingPreference.MCP_PORT] ?: SettingPreference.DEFAULT_MCP_PORT
	val mcpReadOnly = prefs[SettingPreference.MCP_READ_ONLY] ?: true
	val mcpToken = prefs[SettingPreference.MCP_TOKEN].orEmpty()

	ActivityPager(
		title = stringResource(R.string.developer_mode),
		isNestedScrollEnabled = false,
		sharedKey = "Developer",
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		onNavigationClick = { backStack.navigateBack(activity) },
	) { _ ->
		PreferenceScreen {
			PreferenceCategory {
				item {
					SwitchPreference(
						title = stringResource(R.string.developer_mode),
						checked = developerEnabled,
						onCheckedChange = { enabled ->
							sp.developerMode = enabled
							if (!enabled) {
								McpForegroundService.stop(context)
							} else if (mcpEnabled) {
								McpForegroundService.start(context, mcpPort, mcpReadOnly, mcpToken)
							}
						},
						icon = { PreferenceIcon(R.drawable.developer) },
					)
				}
				item {
					SwitchPreference(
						title = stringResource(R.string.beta_check),
						checked = prefs[SettingPreference.BETA_CHECK] == true,
						onCheckedChange = { sp.betaCheck = it },
						icon = { PreferenceIcon(R.drawable.flask) },
					)
				}
			}
			PreferenceCategory(title = stringResource(R.string.dev_mcp_category)) {
				item {
					SwitchPreference(
						title = stringResource(R.string.dev_mcp_enable_title),
						summary = stringResource(R.string.dev_mcp_enable_summary),
						checked = mcpEnabled,
						enabled = developerEnabled,
						onCheckedChange = { enabled ->
							sp.mcpEnabled = enabled
							if (enabled && developerEnabled) {
								McpForegroundService.start(context, mcpPort, mcpReadOnly, mcpToken)
							} else {
								McpForegroundService.stop(context)
							}
						},
						icon = { PreferenceIcon(R.drawable.link) },
					)
				}
				item {
					val statusSummary = when (val s = mcpState) {
						is SysuerMcpServer.ServerState.Running ->
							stringResource(R.string.dev_mcp_status_running, s.url)
						is SysuerMcpServer.ServerState.Error ->
							stringResource(R.string.dev_mcp_status_error, s.message)
						SysuerMcpServer.ServerState.Stopped ->
							stringResource(R.string.dev_mcp_status_stopped)
					}
					ItemPreference(
						title = stringResource(R.string.dev_mcp_status_title),
						icon = R.drawable.info,
						summary = statusSummary,
						onClick = {
							val running = mcpState as? SysuerMcpServer.ServerState.Running ?: return@ItemPreference
							val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
							cm?.setPrimaryClip(ClipData.newPlainText("Sysuer MCP", running.url))
							Toast.makeText(context, R.string.dev_mcp_copied, Toast.LENGTH_SHORT).show()
						},
					)
				}
				item {
					EditPreference(
						title = stringResource(R.string.dev_mcp_port_title),
						value = mcpPort.toString(),
						placeholder = SettingPreference.DEFAULT_MCP_PORT.toString(),
						enabled = developerEnabled,
						keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
						onChange = { _, _, raw ->
							val parsed = raw?.trim()?.toIntOrNull()
							if (parsed == null || parsed !in 1024..65535) {
								Toast.makeText(context, R.string.dev_mcp_port_invalid, Toast.LENGTH_SHORT).show()
								return@EditPreference
							}
							sp.mcpPort = parsed
							if (mcpEnabled && developerEnabled) {
								McpForegroundService.start(context, parsed, mcpReadOnly, mcpToken)
							}
						},
					)
				}
				item {
					SwitchPreference(
						title = stringResource(R.string.dev_mcp_read_only_title),
						summary = stringResource(R.string.dev_mcp_read_only_summary),
						checked = mcpReadOnly,
						enabled = developerEnabled,
						onCheckedChange = { ro ->
							sp.mcpReadOnly = ro
							SysuerMcpServer.updatePolicy(ro, mcpToken)
						},
						icon = { PreferenceIcon(R.drawable.password) },
					)
				}
				item {
					EditPreference(
						title = stringResource(R.string.dev_mcp_token_title),
						value = mcpToken,
						placeholder = stringResource(
							if (mcpToken.isBlank()) R.string.dev_mcp_token_summary_empty
							else R.string.dev_mcp_token_summary_set,
						),
						enabled = developerEnabled,
						onChange = { _, _, raw ->
							val token = raw.orEmpty().trim()
							sp.mcpToken = token
							SysuerMcpServer.updatePolicy(mcpReadOnly, token)
						},
					)
				}
			}
			PreferenceCategory {
				item {
					// Compose 日历组件演示页（独立 Activity，直接启动）
					ItemPreference(
						title = stringResource(R.string.dev_compose_calendar_title),
						icon = R.drawable.developer,
						summary = stringResource(R.string.dev_compose_calendar_summary),
					) {
						context.startActivity(
							Intent(context, ComposeCalendarDemoActivity::class.java),
						)
					}
				}
			}
		}
	}
}
