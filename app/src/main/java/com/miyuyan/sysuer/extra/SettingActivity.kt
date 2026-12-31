package com.miyuyan.sysuer.extra

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.miyuyan.sysuer.BaseActivity
import com.miyuyan.sysuer.browser.BrowserRoute
import com.miyuyan.sysuer.browser.JsDetailRoute
import com.miyuyan.sysuer.browser.JsListRoute
import com.miyuyan.sysuer.nav.About
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.DetailPanePlaceholder
import com.miyuyan.sysuer.nav.Developer
import com.miyuyan.sysuer.nav.JsDetail
import com.miyuyan.sysuer.nav.JsList
import com.miyuyan.sysuer.nav.Setting
import com.miyuyan.sysuer.nav.SysuerNavDisplay
import com.miyuyan.sysuer.nav.Update
import com.miyuyan.sysuer.theme.SysuerTheme

class SettingActivity : BaseActivity() {
	@OptIn(ExperimentalMaterial3AdaptiveApi::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			SysuerTheme(settingManager) {
				val backStack = rememberNavBackStack(Setting)
				SharedTransitionLayout {
					SysuerNavDisplay(backStack = backStack, entryProvider = entryProvider {
						entry<Setting>(
							metadata = ListDetailSceneStrategy.listPane(
								detailPlaceholder = { DetailPanePlaceholder() },
							),
						) {
							SettingRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<Developer>(
							metadata = ListDetailSceneStrategy.detailPane(),
						) {
							DevelopRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<JsList>(
							metadata = ListDetailSceneStrategy.detailPane(),
						) { key ->
							JsListRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<JsDetail>(
							metadata = ListDetailSceneStrategy.extraPane(),
						) { key ->
							JsDetailRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<Browser> {
							BrowserRoute(
									backStack,
									it,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<About>{
							AboutRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<Update>{
							UpdateRoute(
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
