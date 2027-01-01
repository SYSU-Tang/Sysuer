package com.miyuyan.sysuer.extra

import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.EditPreference
import com.miyuyan.preference.FilterPreference
import com.miyuyan.preference.ItemPreference
import com.miyuyan.preference.JumpPreference
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.preference.MenuPreference
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.preference.SwitchPreference
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.api.TelemetryManager
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.Developer
import com.miyuyan.sysuer.nav.JsList
import com.miyuyan.sysuer.nav.Setting
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.preference.BrowserPreference
import com.miyuyan.sysuer.preference.NoticePreference
import com.miyuyan.sysuer.preference.SettingPreference
import com.miyuyan.sysuer.theme.AppThemeColor
import com.miyuyan.sysuer.theme.NavBarStyle
import com.miyuyan.sysuer.theme.UiStyle
import com.miyuyan.sysuer.theme.isDualPaneLayout
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import com.miyuyan.sysuer.view.ActivityPager

@Composable
internal fun PreferenceIcon(drawableId: Int) {
	Icon(
			painter = painterResource(drawableId),
			contentDescription = null,
			tint = MaterialTheme.colorScheme.primary
	)
}

/**
 * 应用设置：读写全部经 [SettingPreference] 的 DataStore（含旧 SharedPreferences 迁移），
 * 界面收集 [SettingPreference.data] 在偏好变化时重组。主题/语言/字体等需要重载
 * Activity 的项在回调里直接 recreate；图标主题切换启用对应的启动器图标别名。
 */
@Composable
fun SettingRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val context = LocalContext.current
	val activity = LocalActivity.current
	val sp = remember { SettingPreference(context) }
	val browserPreference = remember { BrowserPreference(context) }
	val noticePreference = remember { NoticePreference(context) }

	// DataStore 变化流：写入即时更新快照并发出新值，驱动本页重组
	val prefs by sp.data.collectAsStateWithLifecycle()
	val noticePrefs by noticePreference.data.collectAsStateWithLifecycle()

	ActivityPager(
			title = stringResource(R.string.setting),
			isNestedScrollEnabled = false,
			expandable = true,
			sharedKey = Setting.toString(),
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			onNavigationClick = { backStack.navigateBack(activity) },
	) { _ ->
		PreferenceScreen {
			PreferenceCategory(title = stringResource(R.string.appearance)) {
				item {
					val rawStyle = prefs[SettingPreference.UI_STYLE] ?: UiStyle.AUTO.value
					val allEntries = stringArrayResource(R.array.ui_style).toList()
					val allValues = stringArrayResource(R.array.values_5).toList()
					val entryEnabled = allValues.map { UiStyle.fromValue(it).isSupported() }
					val currentStyle = UiStyle.fromValue(rawStyle)
					val effectiveStyle = UiStyle.resolveEffectiveStyle(currentStyle)
					val styleBaseSummary = when (currentStyle) {
						UiStyle.AUTO -> {
							val label = when (effectiveStyle) {
								UiStyle.MIUIX -> stringResource(R.string.ui_style_miuix)
								UiStyle.MIUIX_GLASS -> stringResource(R.string.ui_style_miuix_glass)
								UiStyle.COUI -> stringResource(R.string.ui_style_coui)
								else -> stringResource(R.string.ui_style_material3)
							}
							"${stringResource(R.string.ui_style_auto)} ($label)"
						}

						else -> allEntries.getOrElse(allValues.indexOf(rawStyle)) { "" }
					}
					val styleReqNote = "${stringResource(R.string.ui_style_coui_requires_s)}；${stringResource(R.string.ui_style_miuix_glass_requires_t)}"
					val styleSummary =
						if (styleBaseSummary.isNotEmpty()) "$styleBaseSummary\n$styleReqNote" else styleReqNote
					MenuPreference(
							title = stringResource(R.string.ui_style),
							required = true,
							icon = { PreferenceIcon(R.drawable.color) },
							summary = styleSummary,
							entries = allEntries,
							entryValues = allValues,
							entryEnabled = entryEnabled,
							selectedIndex = allValues.indexOf(rawStyle).takeIf { it >= 0 },
							onChange = { _, _, value ->
								value?.let { sp.uiStyle = it }
							},
					)
				}
				item {
					val theme = prefs[SettingPreference.THEME] ?: "2"
					val themeEntries = stringArrayResource(R.array.theme).toList()
					val themeValues = stringArrayResource(R.array.values_3).toList()
					MenuPreference(
							title = stringResource(R.string.theme),
							required = true,
							icon = { PreferenceIcon(R.drawable.light) },
							summary = themeEntries.getOrElse(themeValues.indexOf(theme)) { null },
							entries = themeEntries,
							entryValues = themeValues,
							selectedIndex = themeValues.indexOf(theme).takeIf { it >= 0 },
							onChange = { _, _, value ->
								value?.let {
									sp.theme = it
									SettingManager.getInstance(context)
										.setTheme(it.toIntOrNull() ?: 2)
								}
							},
					)
				}
				item {
					SwitchPreference(
							title = stringResource(R.string.dynamic_color),
							summary = stringResource(R.string.dynamic_color_summary),
							checked = prefs[SettingPreference.DYNAMIC_COLOR] ?: true,
							onCheckedChange = { sp.dynamicColor = it },
							icon = { PreferenceIcon(R.drawable.palette) },
					)
				}
				if (!(prefs[SettingPreference.DYNAMIC_COLOR] ?: true)) {
					item {
						val selectedColor =
							AppThemeColor.fromValue(prefs[SettingPreference.THEME_COLOR])
						val themePref = prefs[SettingPreference.THEME]?.toIntOrNull() ?: 2
						val systemDark = isSystemInDarkTheme()
						val isDark = when (themePref) {
							0 -> false
							1 -> true
							else -> systemDark
						}
						var showColorDialog by remember { mutableStateOf(false) }
						Preference(
								title = stringResource(R.string.theme_color),
								summary = stringResource(selectedColor.labelRes),
								icon = { PreferenceIcon(R.drawable.color) },
								trailing = {
									Box(
											modifier = Modifier
												.size(20.dp)
												.clip(CircleShape)
												.background(selectedColor.seedColor(isDark))
												.border(
														width = 1.dp,
														color = MaterialTheme.colorScheme.outlineVariant,
														shape = CircleShape,
												)
									)
								},
								onClick = { showColorDialog = true },
						)
						if (showColorDialog) {
							DesignAlertDialog(
									title = stringResource(R.string.theme_color),
									onDismissRequest = { showColorDialog = false },
									confirmText = stringResource(R.string.close),
									onConfirm = { showColorDialog = false },
							) {
//								Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
//									Text(
//										text = stringResource(R.string.theme_color_summary),
//										style = MaterialTheme.typography.bodySmall,
//										color = MaterialTheme.colorScheme.onSurfaceVariant,
//									)
								FlowRow(
											modifier = Modifier
												.fillMaxWidth()
												.bottomSheetVerticalScroll(),
											horizontalArrangement = Arrangement.spacedBy(
													8.dp,
													Alignment.CenterHorizontally,
											),
											verticalArrangement = Arrangement.spacedBy(12.dp),
									) {
									AppThemeColor.entries.forEach { colorOption ->
										val isSelected = colorOption == selectedColor
										val swatch = colorOption.seedColor(isDark)
										val onSwatch = colorOption.onSeedColor(isDark)
										Column(
												modifier = Modifier
													.clip(RoundedCornerShape(12.dp))
													.clickable {
														sp.themeColor = colorOption.value
														showColorDialog = false
													}
													.padding(horizontal = 6.dp, vertical = 6.dp),
												horizontalAlignment = Alignment.CenterHorizontally,
												verticalArrangement = Arrangement.spacedBy(6.dp),
										) {
											Box(
													modifier = Modifier
														.size(40.dp)
														.clip(CircleShape)
														.background(swatch)
														.border(
																width = if (isSelected) 2.dp else 1.dp,
																color = if (isSelected) MaterialTheme.colorScheme.onSurface
																else MaterialTheme.colorScheme.outlineVariant,
																shape = CircleShape,
														),
													contentAlignment = Alignment.Center,
											) {
												if (isSelected) {
													Icon(
															imageVector = Icons.Rounded.Check,
															contentDescription = null,
															tint = onSwatch,
															modifier = Modifier.size(20.dp),
													)
												}
											}
											Text(
													text = stringResource(colorOption.labelRes),
													style = MaterialTheme.typography.labelSmall,
													color = if (isSelected) MaterialTheme.colorScheme.primary
													else MaterialTheme.colorScheme.onSurface,
													maxLines = 1,
													overflow = TextOverflow.Ellipsis,
											)
										}
									}
//									}
								}
							}
						}
					}
				}
				item {
					val rawNavStyle =
						prefs[SettingPreference.NAV_BAR_STYLE] ?: NavBarStyle.FOLLOW_THEME.value
					val allNavEntries = stringArrayResource(R.array.nav_bar_style).toList()
					val allNavValues = stringArrayResource(R.array.values_6).toList()
					val navEntryEnabled =
						allNavValues.map { NavBarStyle.fromValue(it).isSupported() }
					val currentNavStyle = NavBarStyle.fromValue(rawNavStyle)
					val currentUiStyle = UiStyle.resolveEffectiveStyle(
							UiStyle.fromValue(prefs[SettingPreference.UI_STYLE])
					)
					val effectiveNavStyle =
						NavBarStyle.resolveEffectiveStyle(currentNavStyle, currentUiStyle)
					val navBaseSummary = when (currentNavStyle) {
						NavBarStyle.FOLLOW_THEME -> {
							val label = when (effectiveNavStyle) {
								NavBarStyle.MIUIX -> stringResource(R.string.nav_bar_style_miuix)
								NavBarStyle.MIUIX_GLASS -> stringResource(R.string.nav_bar_style_miuix_glass)
								NavBarStyle.COUI -> stringResource(R.string.nav_bar_style_coui)
								NavBarStyle.LIQUID_GLASS -> stringResource(R.string.nav_bar_style_liquid_glass)
								else -> stringResource(R.string.nav_bar_style_material3)
							}
							"${stringResource(R.string.nav_bar_style_follow_theme)} ($label)"
						}

						else -> allNavEntries.getOrElse(allNavValues.indexOf(rawNavStyle)) { "" }
					}
					val navReqNote = stringResource(R.string.nav_bar_style_requirements)
					val navSummary =
						if (navBaseSummary.isNotEmpty()) "$navBaseSummary\n$navReqNote" else navReqNote
					MenuPreference(
							title = stringResource(R.string.nav_bar_style),
							required = true,
							icon = { PreferenceIcon(R.drawable.navigation_bar) },
							summary = navSummary,
							entries = allNavEntries,
							entryValues = allNavValues,
							entryEnabled = navEntryEnabled,
							selectedIndex = allNavValues.indexOf(rawNavStyle).takeIf { it >= 0 },
							onChange = { _, _, value ->
								value?.let { sp.navBarStyle = it }
							},
					)
				}
				item {
					val isDualPane = isDualPaneLayout()
					val summary = if (isDualPane) {
						"${stringResource(R.string.shared_animation_summary)}\n${stringResource(R.string.shared_animation_disabled_in_dual_pane)}"
					} else {
						stringResource(R.string.shared_animation_summary)
					}
					SwitchPreference(
							title = stringResource(R.string.shared_animation),
							summary = summary,
							checked = prefs[SettingPreference.SHARED_ANIMATION] ?: true,
							onCheckedChange = { sp.sharedAnimation = it },
							icon = { PreferenceIcon(R.drawable.window) },
					)
				}
				item {
					val iconTheme = prefs[SettingPreference.ICON_THEME] ?: "0"
					val themeEntries = stringArrayResource(R.array.theme).toList()
					val themeValues = stringArrayResource(R.array.values_3).toList()
					MenuPreference(
							title = stringResource(R.string.icon_theme),
							icon = { PreferenceIcon(R.drawable.color) },
							summary = themeEntries.getOrElse(themeValues.indexOf(iconTheme)) { null },
							entries = themeEntries,
							entryValues = themeValues,
							required = true,
							selectedIndex = themeValues.indexOf(iconTheme).takeIf { it >= 0 },
							onChange = { _, _, value ->
								value?.let { newValue ->
									sp.iconTheme = newValue
									// 通过启用/停用启动器别名切换桌面图标
									val pm = context.packageManager
									val flags = PackageManager.DONT_KILL_APP
									pm.setComponentEnabledSetting(
											ComponentName(
													context, "${context.packageName}.MainActivity"
											),
											PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
											flags
									)
									pm.setComponentEnabledSetting(
											ComponentName(
													context,
													"${context.packageName}.MainActivityLight"
											), intArrayOf(1, 2, 2)[newValue.toInt()], flags
									)
									pm.setComponentEnabledSetting(
											ComponentName(
													context,
													"${context.packageName}.MainActivityDark"
											), intArrayOf(2, 1, 2)[newValue.toInt()], flags
									)
									pm.setComponentEnabledSetting(
											ComponentName(
													context,
													"${context.packageName}.MainActivityDefault"
											), intArrayOf(2, 2, 1)[newValue.toInt()], flags
									)
								}
							},
					)
				}
				item {
					val language = prefs[SettingPreference.LANGUAGE] ?: "2"
					val languageEntries = stringArrayResource(R.array.language).toList()
					MenuPreference(
							title = stringResource(R.string.language),
							icon = { PreferenceIcon(R.drawable.language) },
							summary = languageEntries.getOrElse(language.toInt()) { null },
							entries = languageEntries,
							entryValues = languageEntries.indices.map { it.toString() }.toList(),
							required = true,
							selectedIndex = language.toInt().takeIf { it >= 0 },
							onChange = { _, _, value ->
								value?.let {
									sp.language = it
									// 必须在 Activity 存活时应用语言：attachBaseContext 里调用
									// setApplicationLocales 会因没有已注册的 delegate 而被忽略；
									// Manifest 已声明 locale|layoutDirection，切换时不重建 Activity，
									// 由 onConfigurationChanged 驱动 Compose 就地更新资源。
									SettingManager.getInstance(context).setLanguage()
								}
							},
					)
				}
				item {
					val fontSize = prefs[SettingPreference.FONT_SIZE] ?: "0"
					val fontSizeEntries = stringArrayResource(R.array.font_size).toList()
					val fontSizeValues = stringArrayResource(R.array.values_6).toList()
					MenuPreference(
							title = stringResource(R.string.font_size),
							icon = { PreferenceIcon(R.drawable.font) },
							summary = fontSizeEntries.getOrElse(fontSizeValues.indexOf(fontSize)) { null },
							entries = fontSizeEntries,
							entryValues = fontSizeValues,
							required = true,
							selectedIndex = fontSizeValues.indexOf(fontSize).takeIf { it >= 0 },
							onChange = { _, _, value ->
								value?.let {
									sp.fontSize = it
									activity?.recreate()
								}
							},
					)
				}
				item {
					val home = prefs[SettingPreference.HOME] ?: "2"
					val homeEntries = stringArrayResource(R.array.home).toList()
					val homeValues = stringArrayResource(R.array.values_3).toList()
					MenuPreference(
							title = stringResource(R.string.home),
							icon = { PreferenceIcon(R.drawable.home) },
							summary = homeEntries.getOrElse(homeValues.indexOf(home)) { null },
							entries = homeEntries,
							entryValues = homeValues,
							required = true,
							selectedIndex = homeValues.indexOf(home).takeIf { it >= 0 },
							onChange = { _, _, value -> value?.let { sp.home = it } },
					)
				}
			}
			PreferenceCategory(title = stringResource(R.string.dashboard)) {
				item {
					EditPreference(
							title = stringResource(R.string.qrcode),
							value = prefs[SettingPreference.QRCODE] ?: "",
							onChange = { _, _, value -> sp.qrCode = value.orEmpty() },
							icon = { PreferenceIcon(R.drawable.qrcode) },
					)
				}
				item {
					val dashboardSelection =
						prefs[SettingPreference.DASHBOARD]?.mapNotNull { it.toIntOrNull() }?.toSet()
							?: (0..5).toSet()
					FilterPreference(
							title = stringResource(R.string.dashboard),
							entries = stringArrayResource(R.array.dashboard).toList(),
							entryValues = stringArrayResource(R.array.values_6).toList(),
							selections = dashboardSelection,
							onChange = { index, _, _ ->
								index?.let {
									// values_6 的业务值即索引本身，切换对应分区的显隐
									val current = sp.dashboard.toMutableSet()
									if (!current.add("$it")) current.remove("$it")
									sp.dashboard = current
								}
							},
							icon = { PreferenceIcon(R.drawable.window) },
					)
				}
				item {
					val courseDate = prefs[SettingPreference.COURSE_DATE]?.toIntOrNull() ?: 0
					MenuPreference(
							title = stringResource(R.string.course_date),
							icon = { PreferenceIcon(R.drawable.calendar) },
							summary = stringArrayResource(R.array.course_date).getOrElse(courseDate) { null },
							entries = stringArrayResource(R.array.course_date).toList(),
							entryValues = stringArrayResource(R.array.values_2).toList(),
							selectedIndex = courseDate.takeIf { it in 0..1 },
							onChange = { _, _, value ->
								value?.let { sp.courseDate = it.toIntOrNull() ?: 0 }
							},
					)
				}
				item {
					SwitchPreference(
							title = stringResource(R.string.remote_notice),
							summary = stringResource(R.string.remote_notice_summary),
							checked = noticePrefs[NoticePreference.ENABLED] ?: true,
							onCheckedChange = { noticePreference.enabled = it },
							icon = { PreferenceIcon(R.drawable.notice) },
					)
				}
			}
			PreferenceCategory(title = stringResource(R.string.browser)) {
				item {
					JumpPreference(
							title = R.string.javascript,
							icon = R.drawable.js,
							route = JsList(),
							backStack = backStack,
							activity = com.miyuyan.sysuer.browser.JsActivity::class.java,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope,
					)
				}
				item {
					var imageBlocked by remember { mutableStateOf(browserPreference.isImageBlocked) }
					SwitchPreference(
							title = stringResource(R.string.image_blocked),
							checked = imageBlocked,
							onCheckedChange = {
								imageBlocked = it
								browserPreference.isImageBlocked = it
							},
							icon = { PreferenceIcon(R.drawable.image_block) },
					)
				}
				item {
					var jsEnabled by remember { mutableStateOf(browserPreference.isJSEnabled) }
					SwitchPreference(
							title = stringResource(R.string.js),
							checked = jsEnabled,
							onCheckedChange = {
								jsEnabled = it
								browserPreference.isJSEnabled = it
							},
							icon = { PreferenceIcon(R.drawable.refresh) },
					)
				}
				item {
					var saveMobileData by remember { mutableStateOf(browserPreference.isSaveMobileDataMode) }
					SwitchPreference(
							title = stringResource(R.string.save_mobile_data_mode),
							checked = saveMobileData,
							onCheckedChange = {
								saveMobileData = it
								browserPreference.isSaveMobileDataMode = it
							},
							icon = { PreferenceIcon(R.drawable.wifi) },
					)
				}
				item {
					var privacyMode by remember { mutableStateOf(browserPreference.isPrivacyMode) }
					SwitchPreference(
							title = stringResource(R.string.privacy_mode),
							checked = privacyMode,
							onCheckedChange = {
								privacyMode = it
								browserPreference.isPrivacyMode = it
							},
							icon = { PreferenceIcon(R.drawable.privacy) },
					)
				}
				item {
					var mobileMode by remember { mutableStateOf(browserPreference.isSaveMobileDataMode) }
					SwitchPreference(
							title = stringResource(R.string.mobile_mode),
							checked = mobileMode,
							onCheckedChange = {
								mobileMode = it
								// 注意：旧界面同样绑定 save_mobile_data_mode，此处保持一致
								browserPreference.isSaveMobileDataMode = it
							},
							icon = { PreferenceIcon(R.drawable.phone) },
					)
				}
			}
			PreferenceCategory(title = stringResource(R.string.app)) {
				item {
					SwitchPreference(
							title = stringResource(R.string.check_update),
							summary = stringResource(R.string.auto_update_when_launched),
							checked = prefs[SettingPreference.UPDATE] ?: true,
							onCheckedChange = { sp.update = it },
							icon = { PreferenceIcon(R.drawable.refresh) },
					)
				}
				item {
					SwitchPreference(
							title = stringResource(R.string.telemetry),
							summary = stringResource(R.string.telemetry_summary),
							checked = prefs[SettingPreference.TELEMETRY] ?: true,
							onCheckedChange = { enabled ->
								sp.telemetry = enabled
								TelemetryManager.apply(context, enabled)
							},
							icon = { PreferenceIcon(R.drawable.privacy) },
					)
				}
				if (prefs[SettingPreference.DEVELOPER_MODE] == true) {
					item {
						JumpPreference(
								title = R.string.developer_mode,
								icon = R.drawable.developer,
								route = Developer,
								backStack = backStack,
								activity = DeveloperActivity::class.java,
								sharedTransitionScope = sharedTransitionScope,
								animatedVisibilityScope = animatedVisibilityScope,
						)
					}
				}
				item {
					JumpPreference(
							title = R.string.about,
							icon = R.drawable.info,
							route = com.miyuyan.sysuer.nav.About,
							backStack = backStack,
							activity = AboutActivity::class.java,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope,
					)
				}
				item {
					JumpPreference(
							title = R.string.update,
							icon = R.drawable.refresh,
							route = com.miyuyan.sysuer.nav.Update,
							backStack = backStack,
							activity = UpdateActivity::class.java,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope,
					)
				}
				item {
					ItemPreference(
							title = stringResource(R.string.help),
							icon = R.drawable.help,
							modifier = if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null) {
								with(sharedTransitionScope) {
									Modifier.sharedBounds(
											sharedContentState = rememberSharedContentState(
													key = "https://sysu-tang.github.io/sysuer-website/docs/user/introduction"
											),
											animatedVisibilityScope = animatedVisibilityScope,
									)
								}
							} else Modifier,
							summary = "https://sysu-tang.github.io/sysuer-website/docs/user/introduction") {
						backStack.add(
								Browser("https://sysu-tang.github.io/sysuer-website/docs/user/introduction")
						)
					}
				}
			}
		}
	}
}