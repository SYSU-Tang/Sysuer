package com.miyuyan.sysuer.rainClass

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.miyuyan.sysuer.BaseActivity
import com.miyuyan.sysuer.nav.DetailPanePlaceholder
import com.miyuyan.sysuer.nav.RainClass
import com.miyuyan.sysuer.nav.RainClassDetail
import com.miyuyan.sysuer.nav.RainClassHomework
import com.miyuyan.sysuer.nav.SysuerNavDisplay
import com.miyuyan.sysuer.theme.SysuerTheme

class RainClassActivity : BaseActivity() {
	@OptIn(ExperimentalMaterial3AdaptiveApi::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			SysuerTheme {
				val backStack = rememberNavBackStack(RainClass)
				SharedTransitionLayout {
					SysuerNavDisplay(
							backStack = backStack, entryProvider = entryProvider {
						entry<RainClass>(
							metadata = ListDetailSceneStrategy.listPane(
								detailPlaceholder = { DetailPanePlaceholder() },
							),
						) {
							RainClassRoute(
									backStack = backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<RainClassDetail>(
							metadata = ListDetailSceneStrategy.detailPane(),
						) {
							RainClassDetailRoute(
									backStack = backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<RainClassHomework>(
							metadata = ListDetailSceneStrategy.extraPane(),
						) {
							RainClassHomeworkRoute(
									backStack = backStack,
									navKey = it,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
							)
						}
					})
				}
			}
		}
	}
}
