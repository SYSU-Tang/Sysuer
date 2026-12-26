package com.miyuyan.sysuer

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AppBarWithSearch
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.miyuyan.sysuer.theme.design.DesignLinearProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.PreferenceViewModel
import com.miyuyan.sysuer.api.SettingManager
import com.miyuyan.sysuer.api.TodoManager
import com.miyuyan.sysuer.home.AccountScreen
import com.miyuyan.sysuer.home.DashboardScreen
import com.miyuyan.sysuer.home.DashboardViewModel
import com.miyuyan.sysuer.home.HomeViewModel
import com.miyuyan.sysuer.home.ServiceConfig
import com.miyuyan.sysuer.home.ServiceScreen
import com.miyuyan.sysuer.home.ServiceViewModel
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.todo.TodoModel
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
	val activity = LocalActivity.current
	val context = LocalContext.current
	val dashboardViewModel: DashboardViewModel = viewModel()
	val homeViewModel: HomeViewModel = viewModel()
	val serviceViewModel: ServiceViewModel = viewModel()
	val spm: PreferenceViewModel = viewModel()
	val settingManager = SettingManager.getInstance(context)
	val todoModel: TodoModel = viewModel()
	val todoManager = TodoManager(context, LocalLifecycleOwner.current.lifecycleScope, todoModel)
	val progressMax by dashboardViewModel.progressMax.collectAsStateWithLifecycle()
	val progressCurrent by dashboardViewModel.progressCurrent.collectAsStateWithLifecycle()
	var searchQuery by rememberSaveable { mutableStateOf("") }
	LaunchedEffect(Unit) {
		serviceViewModel.loadServiceData(context.resources.configuration.locales.toLanguageTags())
	}
	val allItems = serviceViewModel.allItems
	val searchResults = remember(searchQuery, allItems) {
		if (searchQuery.isBlank()) allItems
		else allItems.filter { item ->
			item.name?.contains(
					searchQuery, true
			) == true || item.description?.contains(searchQuery, ignoreCase = true) == true
		}.sortedWith(compareByDescending<ServiceConfig> { item ->
			when {
				item.name?.startsWith(searchQuery, true) == true -> 2
				item.name?.contains(searchQuery, true) == true -> 1
				else -> 0
			}
		}.thenBy { it.name })
	}
	val scope = rememberCoroutineScope()
	fun navigateToServiceItem(item: ServiceConfig) {
		val intent = if (!item.activity.isNullOrBlank()) {
			try {
				Intent(context, Class.forName(context.packageName + item.activity)).takeIf {
					it.resolveActivity(context.packageManager) != null
				}
			} catch (_: Exception) {
				null
			}
		} else null
		if (intent != null) {
			context.startActivity(
					intent,
					activity?.let { it1 -> ActivityOptionsCompat.makeSceneTransitionAnimation(it1) }
						?.toBundle())
		} else if (!item.url.isNullOrBlank()) {
			backStack.add(Browser(item.url, item.name ?: ""))
		} else ContextUtil.getInstance(context).toast(R.string.activity_not_found)
	}
	ActivityPager(
			title = stringResource(R.string.app_name),
			navs = listOf(
					MenuItem(
							stringResource(R.string.dashboard),
							iconVector = Icons.Rounded.Dashboard
					),
					MenuItem(stringResource(R.string.service), iconVector = Icons.Rounded.GridView),
					MenuItem(stringResource(R.string.account), iconVector = Icons.Rounded.Person),
			),
			topBarContent = { page ->
				when (page) {
					0 -> {
						DesignLinearProgressIndicator(
							progress = if (progressMax > 0) progressCurrent.toFloat() / progressMax else 1f,
							modifier = Modifier.fillMaxWidth(),
						)
					}

					1 -> {
						DesignSearchBar(
							query = searchQuery,
							onQueryChange = { searchQuery = it },
							placeholder = stringResource(R.string.search),
							expandedContent = { onCollapse ->
								ServiceSearchResults(
									results = searchResults,
									onResultClick = { item ->
										onCollapse()
										navigateToServiceItem(item)
									},
								)
							},
						)
					}
				}
			},
			pageContent = { page ->
				when (page) {
					0 -> DashboardScreen(
							dashboardViewModel,
							homeViewModel,
							spm,
							todoManager,
							settingManager,
							sharedTransitionScope,
							animatedVisibilityScope,
							backStack
					)

					1 -> ServiceScreen(
							homeViewModel,
							serviceViewModel,
							backStack,
							sharedTransitionScope,
							animatedVisibilityScope
					)

					2 -> AccountScreen(
							backStack, sharedTransitionScope, animatedVisibilityScope
					)
				}
			},
	)
}