package com.miyuyan.sysuer.academic

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.miyuyan.sysuer.BaseActivity
import com.miyuyan.sysuer.browser.RichTextRoute
import com.miyuyan.sysuer.nav.DetailPanePlaceholder
import com.miyuyan.sysuer.nav.LeaveReturnRegistrationDetail
import com.miyuyan.sysuer.nav.RichText
import com.miyuyan.sysuer.nav.SysuerNavDisplay
import com.miyuyan.sysuer.theme.SysuerTheme
import com.miyuyan.sysuer.nav.LeaveReturnRegistration as LeaveReturnRegistrationKey

class LeaveReturnRegistrationActivity : BaseActivity() {
	@OptIn(ExperimentalMaterial3AdaptiveApi::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			val backStack = rememberNavBackStack(LeaveReturnRegistrationKey)
			SysuerTheme(settingManager) {
				SharedTransitionLayout {
					SysuerNavDisplay(backStack = backStack, entryProvider = entryProvider {
						entry<LeaveReturnRegistrationKey>(
							metadata = ListDetailSceneStrategy.listPane(
								detailPlaceholder = { DetailPanePlaceholder() },
							),
						) {
							LeaveReturnRegistrationRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<LeaveReturnRegistrationDetail>(
							metadata = ListDetailSceneStrategy.detailPane(),
						) { key ->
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
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
					})
				}
			}
		}
	}
}
