package com.miyuyan.sysuer.academic

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.School
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.R.dimen.horizontal_padding
import com.miyuyan.sysuer.R.dimen.vertical_padding
import com.miyuyan.sysuer.api.DataStoreManager
import com.miyuyan.sysuer.api.htmlToMarkdown
import com.miyuyan.sysuer.nav.RichText
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.StatePage
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString

@Composable
fun AcademyNotificationRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope,
	animatedVisibilityScope: AnimatedVisibilityScope,
) {
	val viewModel: AcademyNotificationViewModel = viewModel()
	val academicNotices by viewModel.academicNotices.collectAsStateWithLifecycle()
	val schoolNotices by viewModel.schoolNotices.collectAsStateWithLifecycle()
	val academicQuery by viewModel.academicQuery.collectAsStateWithLifecycle()
	val schoolQuery by viewModel.schoolQuery.collectAsStateWithLifecycle()
	val activity = LocalActivity.current

	val academicNoticesUiState by viewModel.academicNoticesUiState.collectAsStateWithLifecycle()
	val schoolNoticesUiState by viewModel.schoolNoticesUiState.collectAsStateWithLifecycle()

	val fallbackTitle = stringResource(id = R.string.academic_affair_notice)
	var selectedTitle by remember { mutableStateOf(fallbackTitle) }

	LaunchedEffect(Unit) {
		viewModel.noticeContent.collect { noticeContent ->
			noticeContent?.let { content ->
				val markdown = htmlToMarkdown(
						html = content,
						baseUri = "https://jwxt.sysu.edu.cn/",
				)
				backStack.add(
						RichText(
								title = selectedTitle.ifBlank { fallbackTitle },
								content = markdown,
								contentType = DataStoreManager.ContentType.MARKDOWN.name,
						)
				)
			}
		}
	}

	ActivityPager(
			title = stringResource(id = R.string.academic_affair_notice),
			navs = mutableListOf(
					MenuItem(stringResource(id = R.string.academic_affair_notice), iconVector = Icons.Rounded.Book),
					MenuItem(stringResource(id = R.string.school_affair_notice), iconVector = Icons.Rounded.School)
			),
			isTopBarContentFixed = true,
			sharedKey = "AcademyNotification",
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			onNavigationClick = { backStack.navigateBack(activity) },
			topBarContent = {
				DesignSearchBar(
					query = if (it == 0) academicQuery else schoolQuery,
					onQueryChange = { text ->
						if (it == 0) viewModel.updateAcademicQuery(text)
						else viewModel.updateSchoolQuery(text)
					},
					placeholder = stringResource(R.string.search),
					modifier = Modifier.padding(bottom = 8.dp),
				)
//			AppBarWithSearch(
//				scrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior(),
//				windowInsets = SearchBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal),
//				state = searchBarState,
//				colors = appBarWithSearchColors(
//					appBarContainerColor = Color.Transparent,
//				),
//				inputField = @Composable {
//					SearchBarDefaults.InputField(
//						textFieldState = getQuery(),
//						searchBarState = searchBarState,
//						onSearch = {},
//						placeholder = {
//							Text(
//								modifier = Modifier.clearAndSetSemantics {},
//								text = stringResource(R.string.search)
//							)
//						},
//						leadingIcon = {
//							IconButton(onClick = {
//
//							}) {
//								Icon(
//									Icons.Rounded.Search,
//									contentDescription = stringResource(R.string.search)
//								)
//							}
//						},
//						trailingIcon = {
//							if (getQuery().text.isNotEmpty()) IconButton(onClick = {
//								setQuery("")
//							}) {
//								Icon(
//									Icons.Rounded.Close,
//									contentDescription = stringResource(R.string.clear)
//								)
//							}
//						},
//					)
//				},
//			)
			},
			pageContent = {
				if (it == 0) StatePage(
						state = academicNoticesUiState,
						onRetry = { viewModel.fetchAcademicNotice(academicQuery, force = true) },
				) {
					NewsList(
							newsList = academicNotices,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope
					) { notice ->
						selectedTitle = notice.getString("title", fallbackTitle)
						notice.getString("id")?.let { viewModel.fetchContent(it) }
					}
				} else if (it == 1) StatePage(
						state = schoolNoticesUiState,
						onRetry = { viewModel.fetchSchoolNotice(schoolQuery, force = true) },
				) {
					NewsList(
							newsList = schoolNotices,
							sharedTransitionScope = sharedTransitionScope,
							animatedVisibilityScope = animatedVisibilityScope
					) { notice ->
						selectedTitle = notice.getString("title", fallbackTitle)
						notice.getString("id")?.let { viewModel.fetchContent(it) }
					}
				}
			})
}

@Composable
fun NewsList(
	newsList: List<JsonObject>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
	onItemClick: (JsonObject) -> Unit,
) {
	val gridState = rememberLazyStaggeredGridState()
	val pad = dimensionResource(R.dimen.content_padding)
	val bottomOverlay = LocalBottomOverlayPadding.current
	DesignFastScrollBarBox(
		state = gridState,
					trackPadding = PaddingValues(bottom = bottomOverlay),
		modifier = Modifier.fillMaxSize(),
	) { scrollBarModifier ->
		LazyVerticalStaggeredGrid(
				state = gridState,
				columns = StaggeredGridCells.Adaptive(240.dp),
				modifier = Modifier
					.fillMaxSize()
					.then(scrollBarModifier),
				contentPadding = PaddingValues(
					start = pad,
					top = pad,
					end = pad,
					bottom = pad + bottomOverlay,
				),
				horizontalArrangement = Arrangement.spacedBy(dimensionResource(horizontal_padding)),
				verticalItemSpacing = dimensionResource(vertical_padding)
		) {
			items(newsList) { item ->
				DesignCard(
						onClick = { onItemClick(item) },
						modifier = (if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null) {
							with(sharedTransitionScope) {
								Modifier.sharedBounds(
										sharedContentState = rememberSharedContentState(
												key = "https://jwxt.sysu.edu.cn/jwxt/#/notice/${
													item.getString(
															"id"
													)
												}"
										),
										animatedVisibilityScope = animatedVisibilityScope,
								)
							}
						} else Modifier).fillMaxWidth()) {
					Column(
							modifier = Modifier
								.padding(
										dimensionResource(horizontal_padding),
										dimensionResource(vertical_padding)
								)
								.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(
							dimensionResource(vertical_padding)
					)
					) {
						Text(
								text = item.getString("title", ""),
								style = MaterialTheme.typography.titleMedium
						)
						Text(
								text = item.getString("deliveryDate", ""),
								style = MaterialTheme.typography.bodySmall,
						)
					}
				}
			}
		}
	}
}

