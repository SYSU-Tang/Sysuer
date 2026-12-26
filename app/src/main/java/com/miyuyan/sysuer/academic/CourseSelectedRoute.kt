package com.miyuyan.sysuer.academic

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.StaggerScreen
import com.miyuyan.sysuer.view.exportMarkdownMenuItem
import com.miyuyan.sysuer.theme.design.DesignSearchBar

@Composable fun CourseSelectedRoute(
	backStack: MutableList<NavKey>, sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
                                   ) {
	val viewModel: CourseSelectedViewModel = viewModel()
	LaunchedEffect(Unit) {
		viewModel.navigationEvents.collect { nav ->
			backStack.add(nav)
		}
	}
	var searchQuery by remember { mutableStateOf("") }
	// 仅由 searchQuery 驱动加载，避免与 LaunchedEffect(Unit) 首屏双发
	LaunchedEffect(searchQuery) {
		viewModel.reFetchCourseList(searchQuery)
	}
	val activity = LocalActivity.current
	ActivityPager(title = stringResource(R.string.course_selected), onNavigationClick = { backStack.navigateBack(activity) }, isNestedScrollEnabled = false, topBarMenus = {
		listOf(exportMarkdownMenuItem(backStack, viewModel.sections, stringResource(R.string.course_selected), stringResource(R.string.course_selected)))
	}, topBarContent = {
		DesignSearchBar(
			query = searchQuery,
			onQueryChange = { searchQuery = it },
			placeholder = stringResource(R.string.search_course),
			modifier = Modifier.padding(bottom = 8.dp),
		)
	}, sharedTransitionScope = sharedTransitionScope, animatedVisibilityScope = animatedVisibilityScope,sharedKey = "CourseSelected") {
		StaggerScreen(sections = viewModel.sections, onScrollBottom = {
			if (viewModel.hasMore()) viewModel.fetchCourseList()
		}, sharedTransitionScope = sharedTransitionScope, animatedVisibilityScope = animatedVisibilityScope)
	}
}