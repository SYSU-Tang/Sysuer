package com.miyuyan.sysuer.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.JumpPreference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.extra.AboutActivity
import com.miyuyan.sysuer.extra.PrivacyActivity
import com.miyuyan.sysuer.extra.SettingActivity
import com.miyuyan.sysuer.extra.UpdateActivity
import com.miyuyan.sysuer.nav.About
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.nav.Privacy
import com.miyuyan.sysuer.nav.Setting
import com.miyuyan.sysuer.nav.Update

@Composable
fun AccountScreen(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
	PreferenceScreen(
			modifier = Modifier.fillMaxSize()
	) {
		PreferenceCategory(title = stringResource(R.string.account)) {
			item {
				JumpPreference(
						title = R.string.privacy,
						icon = R.drawable.account,
						route = Privacy,
						backStack = backStack,
						activity = PrivacyActivity::class.java,
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				)
			}
		}

		PreferenceCategory(title = stringResource(R.string.app)) {
			item {
				JumpPreference(
						title = R.string.setting,
						icon = R.drawable.setting,
						route = Setting,
						backStack = backStack,
						activity = SettingActivity::class.java,
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				)
			}
			item {
				JumpPreference(
						title = R.string.about,
						icon = R.drawable.info,
						route = About,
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
						route = Update,
						backStack = backStack,
						activity = UpdateActivity::class.java,
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				)
			}
			item {
				JumpPreference(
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
						title = R.string.help,
						icon = R.drawable.help,
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				) {
					backStack.add(Browser("https://sysu-tang.github.io/sysuer-website/docs/user/introduction"))
				}
			}            /*item {
				MenuPreference(
						icon = {
							Icon(
									Icons.Rounded.ColorLens,
									stringResource(R.string.theme),
							)
						}, title = stringResource(R.string.theme), entries = listOf(
						stringResource(R.string.light),
						stringResource(R.string.dark),
						stringResource(R.string.follow_system)
				), entryValues = listOf(1, 2, 3)
				)
			}
			item {
				EditPreference(
						title = stringResource(R.string.nickname),
						onChange = { _, _, _ -> },
				)
			}
			item {
				SliderPreference(
						title = stringResource(R.string.week_limit),
						valueRange = 1f..25f,
						steps = 23,
						initialValue = 17f,
						valueText = { stringResource(R.string.week_number_format, it.roundToInt()) },
						onValueChangeFinished = {},
				)
			}
			item {
				ChoicePreference(
						title = stringResource(R.string.theme_mode),
						entries = listOf(
								stringResource(R.string.theme_light),
								stringResource(R.string.theme_dark),
								stringResource(R.string.follow_system),
						),
						entryValues = listOf("light", "dark", "auto"),
						icon = { Icon(painterResource(R.drawable.info), null) },
				)
			}
			item {
				FilteredEditMenuPreference(
						title = stringResource(R.string.department),
						entries = listOf(
								stringResource(R.string.all),
								"1",
								"2",
								"3",
								"4",
						),
						entryValues = listOf("all", "1", "2", "3", "4"),
						name = stringResource(R.string.all),
						onChange = { _, _, _ -> },
						requireSelection = false,
						placeholder = stringResource(R.string.tap_to_filter),
						icon = { Icon(painterResource(R.drawable.home), null) },
				)
			}
			item {
				WheelPreference(
						title = stringResource(R.string.enrollment_grade),
						entries = listOf("2023", "2024", "2025", "2026"),
						entryValues = listOf("2023", "2024", "2025", "2026"),
						selectedIndex = 0,          // Int?，越界/null 落到首个有效项
						onChange = { index, name, value -> },
						pickerWidth = 160.dp,                   // 滚轮宽度
						itemHeight = 44.dp, visibleCount = 3,   // 滚轮高度 = itemHeight × visibleCount
						icon = { Icon(painterResource(R.drawable.calendar), null) },
				)
			}*/
		}
	}
}