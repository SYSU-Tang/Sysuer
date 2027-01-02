package com.miyuyan.sysuer.academic

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.miyuyan.sysuer.BaseActivity
import com.miyuyan.sysuer.browser.BrowserRoute
import com.miyuyan.sysuer.browser.RichTextRoute
import com.miyuyan.sysuer.ketangpai.KetangpaiDetailRoute
import com.miyuyan.sysuer.ketangpai.KetangpaiHomeworkRoute
import com.miyuyan.sysuer.ketangpai.KetangpaiRoute
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.Homework as HomeworkKey
import com.miyuyan.sysuer.nav.Ketangpai
import com.miyuyan.sysuer.nav.KetangpaiDetail
import com.miyuyan.sysuer.nav.KetangpaiHomework
import com.miyuyan.sysuer.nav.RainClass
import com.miyuyan.sysuer.nav.RainClassDetail
import com.miyuyan.sysuer.nav.RainClassHomework
import com.miyuyan.sysuer.nav.RichText
import com.miyuyan.sysuer.nav.SysuerNavDisplay
import com.miyuyan.sysuer.rainClass.RainClassDetailRoute
import com.miyuyan.sysuer.rainClass.RainClassHomeworkRoute
import com.miyuyan.sysuer.rainClass.RainClassRoute
import com.miyuyan.sysuer.theme.SysuerTheme

class HomeworkActivity : BaseActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			val backStack = rememberNavBackStack(HomeworkKey)
			SysuerTheme(settingManager) {
				SharedTransitionLayout {
					SysuerNavDisplay(
						backStack = backStack,
						entryProvider = entryProvider {
							entry<HomeworkKey> {
								HomeworkRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<Browser> { key ->
								BrowserRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<RichText> {
								RichTextRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<Ketangpai> {
								KetangpaiRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<KetangpaiDetail> { key ->
								KetangpaiDetailRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<KetangpaiHomework> { key ->
								KetangpaiHomeworkRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<RainClass> {
								RainClassRoute(
									backStack,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<RainClassDetail> { key ->
								RainClassDetailRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
							entry<RainClassHomework> { key ->
								RainClassHomeworkRoute(
									backStack,
									key,
									sharedTransitionScope = this@SharedTransitionLayout,
									animatedVisibilityScope = LocalNavAnimatedContentScope.current,
								)
							}
						},
					)
				}
			}
		}
	}
}
