package com.miyuyan.sysuer

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.ViewModelStoreOwner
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
import com.miyuyan.sysuer.home.ServiceLayoutMode
import com.miyuyan.sysuer.home.ServiceScreen
import com.miyuyan.sysuer.home.ServiceSortMode
import com.miyuyan.sysuer.home.ServiceViewModel
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.theme.design.DesignLinearProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignMenuItem
import com.miyuyan.sysuer.theme.design.DesignPopupMenu
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.theme.design.onAnchorBoundsChanged
import com.miyuyan.sysuer.todo.TodoModel
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem

@Composable
fun HomeRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
	val activity = LocalActivity.current
	val context = LocalContext.current
	// 与 MainActivity 共享同一 DashboardViewModel（用于接收 sysuCardShortcutInfo）
	val activityOwner = activity as? ViewModelStoreOwner
	val dashboardViewModel: DashboardViewModel = if (activityOwner != null) {
		viewModel(viewModelStoreOwner = activityOwner)
	} else {
		viewModel()
	}
	val homeViewModel: HomeViewModel = viewModel()
	val serviceViewModel: ServiceViewModel = viewModel()
	val spm: PreferenceViewModel = if (activityOwner != null) {
		viewModel(viewModelStoreOwner = activityOwner)
	} else {
		viewModel()
	}
	val settingManager = SettingManager.getInstance(context)
	val todoModel: TodoModel = viewModel()
	val lifecycleScope = LocalLifecycleOwner.current.lifecycleScope
	val todoManager = remember(context, lifecycleScope, todoModel) {
		TodoManager(context, lifecycleScope, todoModel)
	}
	val progressMax by dashboardViewModel.progressMax.collectAsStateWithLifecycle()
	val progressCurrent by dashboardViewModel.progressCurrent.collectAsStateWithLifecycle()
	var searchQuery by rememberSaveable { mutableStateOf("") }
	LaunchedEffect(Unit) {
		serviceViewModel.loadServiceData()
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

	val pagerState = rememberPagerState(pageCount = { 3 })
	val snackbarHostState = remember { SnackbarHostState() }
	ActivityPager(
			title = stringResource(R.string.app_name),
			pagerState = pagerState,
			snackbar = snackbarHostState,
			beyondViewportPageCount = 0,
			navs = listOf(
					MenuItem(
							stringResource(R.string.dashboard), iconVector = Icons.Rounded.Dashboard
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
						val sortMode = serviceViewModel.sortMode
						val layoutMode = serviceViewModel.layoutMode
						var sortMenuExpanded by remember { mutableStateOf(false) }
						var layoutMenuExpanded by remember { mutableStateOf(false) }
						var sortAnchor by remember { mutableStateOf(IntRect.Zero) }
						var layoutAnchor by remember { mutableStateOf(IntRect.Zero) }
						val sortCategoryText = stringResource(R.string.service_sort_category)
						val sortAlphabetText = stringResource(R.string.service_sort_alphabet)
						val layoutAutoText = stringResource(R.string.service_layout_auto)
						val layoutFlowText = stringResource(R.string.service_layout_flow)
						val layoutMultiColText = stringResource(R.string.service_layout_multi_column)
						val layoutGridText = stringResource(R.string.service_layout_grid)
						val layoutListText = stringResource(R.string.service_layout_list)

						DesignSearchBar(
								query = searchQuery,
								onQueryChange = { searchQuery = it },
								placeholder = stringResource(R.string.search),
								modifier = Modifier.padding(bottom = 8.dp),
								trailingActions = {
									Row(verticalAlignment = Alignment.CenterVertically) {
										Box(modifier = Modifier.onAnchorBoundsChanged { sortAnchor = it }) {
											IconButton(
												onClick = { sortMenuExpanded = true },
												modifier = Modifier.size(36.dp),
											) {
												Icon(
													imageVector = if (sortMode == ServiceSortMode.ALPHABET) {
														Icons.Rounded.SortByAlpha
													} else {
														Icons.Rounded.Category
													},
													contentDescription = stringResource(R.string.service_sort_mode),
													tint = MaterialTheme.colorScheme.onSurfaceVariant,
													modifier = Modifier.size(20.dp),
												)
											}
											DesignPopupMenu(
												expanded = sortMenuExpanded,
												onDismissRequest = { sortMenuExpanded = false },
												anchorBounds = sortAnchor,
												items = listOf(
													DesignMenuItem(
														text = sortCategoryText,
														selected = sortMode == ServiceSortMode.CATEGORY,
														onClick = { serviceViewModel.updateSortMode(ServiceSortMode.CATEGORY) },
													),
													DesignMenuItem(
														text = sortAlphabetText,
														selected = sortMode == ServiceSortMode.ALPHABET,
														onClick = { serviceViewModel.updateSortMode(ServiceSortMode.ALPHABET) },
													),
												),
											)
										}
										Box(modifier = Modifier.onAnchorBoundsChanged { layoutAnchor = it }) {
											IconButton(
												onClick = { layoutMenuExpanded = true },
												modifier = Modifier.size(36.dp),
											) {
												Icon(
													imageVector = when (layoutMode) {
														ServiceLayoutMode.LIST -> Icons.Rounded.ViewAgenda
														ServiceLayoutMode.MULTI_COLUMN -> Icons.Rounded.ViewColumn
														ServiceLayoutMode.GRID -> Icons.Rounded.GridView
														else -> Icons.Rounded.Tune
													},
													contentDescription = stringResource(R.string.service_layout_mode),
													tint = MaterialTheme.colorScheme.onSurfaceVariant,
													modifier = Modifier.size(20.dp),
												)
											}
											DesignPopupMenu(
												expanded = layoutMenuExpanded,
												onDismissRequest = { layoutMenuExpanded = false },
												anchorBounds = layoutAnchor,
												items = listOf(
													DesignMenuItem(
														text = layoutAutoText,
														selected = layoutMode == ServiceLayoutMode.AUTO,
														onClick = { serviceViewModel.updateLayoutMode(ServiceLayoutMode.AUTO) },
													),
													DesignMenuItem(
														text = layoutFlowText,
														selected = layoutMode == ServiceLayoutMode.FLOW,
														onClick = { serviceViewModel.updateLayoutMode(ServiceLayoutMode.FLOW) },
													),
													DesignMenuItem(
														text = layoutMultiColText,
														selected = layoutMode == ServiceLayoutMode.MULTI_COLUMN,
														onClick = { serviceViewModel.updateLayoutMode(ServiceLayoutMode.MULTI_COLUMN) },
													),
													DesignMenuItem(
														text = layoutGridText,
														selected = layoutMode == ServiceLayoutMode.GRID,
														onClick = { serviceViewModel.updateLayoutMode(ServiceLayoutMode.GRID) },
													),
													DesignMenuItem(
														text = layoutListText,
														selected = layoutMode == ServiceLayoutMode.LIST,
														onClick = { serviceViewModel.updateLayoutMode(ServiceLayoutMode.LIST) },
													),
												),
											)
										}
									}
								},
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
				// 仅当前可见 Tab 参与共享元素过渡，避免保活的 sibling Tab 产生同 key 冲突
				val activeVisibilityScope =
					if (pagerState.currentPage == page) animatedVisibilityScope else null
				when (page) {
					0 -> DashboardScreen(
							dashboardViewModel,
							homeViewModel,
							spm,
							todoManager,
							settingManager,
							sharedTransitionScope,
							activeVisibilityScope,
							backStack,
							snackbarHostState,
					)

					1 -> ServiceScreen(
							homeViewModel,
							serviceViewModel,
							backStack,
							sharedTransitionScope,
							activeVisibilityScope
					)

					2 -> AccountScreen(
							backStack, sharedTransitionScope, activeVisibilityScope
					)
				}
			},
	)
}