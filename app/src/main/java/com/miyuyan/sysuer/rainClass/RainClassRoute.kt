package com.miyuyan.sysuer.rainClass

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.UiState
import com.miyuyan.sysuer.view.WarningCard

@Composable
fun RainClassRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: RainClassViewModel = viewModel()
	val activity = LocalActivity.current
	var searchQuery by remember { mutableStateOf("") }
	val pagerState = rememberPagerState(0, pageCount = { 3 })
	val lifecycleOwner = LocalLifecycleOwner.current

	DisposableEffect(lifecycleOwner, viewModel) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) {
				viewModel.syncCookiesFromWebView()
			}
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
	}

	LaunchedEffect(Unit) {
		if (viewModel.courseUiState.value == UiState.Unstarted || viewModel.courseUiState.value == UiState.Error) {
			viewModel.getCourseList()
		}
		if (viewModel.examsUiState.value == UiState.Unstarted || viewModel.examsUiState.value == UiState.Error) {
			viewModel.getExams()
		}
		if (viewModel.userUiState.value == UiState.Unstarted || viewModel.userUiState.value == UiState.Error) {
			viewModel.getUserInfo()
		}
	}

	LaunchedEffect(viewModel) {
		viewModel.loginRequired.collect {
			pagerState.animateScrollToPage(2)
		}
	}
	LaunchedEffect(viewModel) {
		var previouslyRequired = viewModel.isLoginRequired.value
		viewModel.isLoginRequired.collect { required ->
			if (previouslyRequired && !required) {
				viewModel.getCourseList()
				viewModel.getExams()
			}
			previouslyRequired = required
		}
	}

	ActivityPager(
			pagerState = pagerState,
			title = stringResource(R.string.rain_class),
			navs = listOf(
					MenuItem(
							stringResource(R.string.course),
							iconVector = Icons.AutoMirrored.Rounded.MenuBook
					),
					MenuItem(
							stringResource(R.string.exam),
							iconVector = Icons.AutoMirrored.Rounded.Assignment
					),
					MenuItem(
							stringResource(R.string.account),
							iconVector = Icons.Rounded.AccountCircle
					),
			),
			isTopBarContentFixed = true,
			sharedKey = "RainClass",
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			onNavigationClick = { backStack.navigateBack(activity) },
			topBarContent = { page ->
				Column(
						modifier = Modifier
							.fillMaxWidth()
							.padding(
									dimensionResource(R.dimen.horizontal_padding),
									dimensionResource(R.dimen.vertical_padding)
							),
						verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin))
				) {
					WarningCard()
					if (page == 0) {
						DesignSearchBar(
							query = searchQuery,
							onQueryChange = { searchQuery = it },
							placeholder = stringResource(R.string.search_course),
						)
					}
				}
			},
			pageContent = { page ->
				when (page) {
					0 -> CourseScreen(
							backStack = backStack,
							searchQuery = searchQuery,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope
					)

					1 -> ExamScreen(backStack)
					2 -> AccountScreen(backStack)
				}
			},
	)
}