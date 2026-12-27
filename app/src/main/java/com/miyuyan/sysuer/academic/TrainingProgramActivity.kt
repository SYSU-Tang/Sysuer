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
import com.miyuyan.sysuer.nav.PersonalTrainingProgram
import com.miyuyan.sysuer.nav.RichText
import com.miyuyan.sysuer.nav.SysuerNavDisplay
import com.miyuyan.sysuer.nav.TrainingProgram
import com.miyuyan.sysuer.theme.SysuerTheme

class TrainingProgramActivity : BaseActivity() {
	@OptIn(ExperimentalMaterial3AdaptiveApi::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			val backStack = rememberNavBackStack(TrainingProgram)
			SysuerTheme(settingManager) {
				SharedTransitionLayout {
					SysuerNavDisplay(backStack = backStack, entryProvider = entryProvider {
						entry<TrainingProgram>(
							metadata = ListDetailSceneStrategy.listPane(
								detailPlaceholder = { DetailPanePlaceholder() },
							),
						) {
							TrainingProgramRoute(
								backStack,
								sharedTransitionScope = this@SharedTransitionLayout,
								animatedVisibilityScope = LocalNavAnimatedContentScope.current
							)
						}
						entry<PersonalTrainingProgram>(
							metadata = ListDetailSceneStrategy.detailPane(),
						) {
							PersonalTrainingProgramRoute(
								backStack,
								it,
								this@SharedTransitionLayout,
								LocalNavAnimatedContentScope.current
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
