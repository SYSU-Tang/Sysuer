package com.miyuyan.sysuer.life

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignPullToRefresh
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.trim
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.shouldLoadMore
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray

/**
 * 资讯门户：单个 ActivityPager 承载资讯、公众号、通知、今日中大四个栏目。顶栏为搜索框，
 * 输入时展示搜索联想词，点击联想词或回车跳转门户搜索；栏目内容为图文卡片流，滚动到底部
 * 自动分页（资讯为推荐流无分页）
 */
@OptIn(FlowPreview::class)
@Composable
fun NewsRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: NewsViewModel = viewModel()
	val activity = LocalActivity.current
	val news by viewModel.news.collectAsStateWithLifecycle()
	val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
	val notices by viewModel.notices.collectAsStateWithLifecycle()
	val dailyNews by viewModel.dailyNews.collectAsStateWithLifecycle()
	val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
	val newsUiState by viewModel.newsUiState.collectAsStateWithLifecycle()
	val subscriptionUiState by viewModel.subscriptionUiState.collectAsStateWithLifecycle()
	val noticeUiState by viewModel.noticeUiState.collectAsStateWithLifecycle()
	val dailyNewsUiState by viewModel.dailyNewsUiState.collectAsStateWithLifecycle()
	val refreshingTabs by viewModel.refreshingTabs.collectAsStateWithLifecycle()
	var searchQuery by remember { mutableStateOf("") }

	LaunchedEffect(Unit) {
		snapshotFlow { searchQuery }.debounce(300.milliseconds)
			.collect { keyword ->
				if (keyword.isBlank()) viewModel.clearSuggestions() else viewModel.fetchSuggestions(
						keyword
				)
			}
	}

	LaunchedEffect(Unit) {
		(0..3).forEach { viewModel.fetch(it) }
	}

	ActivityPager(
			title = stringResource(R.string.news),
			beyondViewportPageCount = 3,
			navs = listOf(
					MenuItem(stringResource(R.string.news), iconResource = R.drawable.text),
					MenuItem(stringResource(R.string.official_account), iconResource = R.drawable.web),
					MenuItem(stringResource(R.string.notification), iconResource = R.drawable.notice),
					MenuItem(stringResource(R.string.daily_news), iconResource = R.drawable.text),
			),
			isTopBarContentFixed = true,
			onNavigationClick = { backStack.navigateBack(activity) },
			isNestedScrollEnabled = false,
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			sharedKey = "News",
			topBarContent = {
				DesignSearchBar(
					query = searchQuery,
					onQueryChange = { searchQuery = it },
					placeholder = stringResource(R.string.query),
					modifier = Modifier.padding(bottom = 8.dp),
					onSearch = { keyword ->
						if (keyword.isNotBlank()) {
							backStack.add(Browser(viewModel.searchUrl(keyword)))
						}
					},
					expandedContent = { onCollapse ->
						SuggestionList(suggestions) { suggestion ->
							onCollapse()
							backStack.add(Browser(viewModel.searchUrl(suggestion)))
						}
					},
				)
			},
	) { page ->
		val [list, uiState] = when (page) {
			0 -> news to newsUiState
			1 -> subscriptions to subscriptionUiState
			2 -> notices to noticeUiState
			else -> dailyNews to dailyNewsUiState
		}
		StatePage(state = uiState) {
			DesignPullToRefresh(
				isRefreshing = page in refreshingTabs,
				onRefresh = { viewModel.refresh(page) },
				modifier = Modifier.fillMaxSize(),
			) {
				NewsGrid(
						list = list,
						cookie = viewModel.cookie,
						authorization = viewModel.authorization,
						onLoadMore = { viewModel.loadMore(page) },
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				) { item ->
					backStack.add(Browser(item.getString("url").orEmpty()))
				}
			}
		}
	}
}

@Composable
private fun SuggestionList(suggestions: List<String>, onSuggestionClick: (String) -> Unit) {
	val listState = rememberLazyListState()
	DesignFastScrollBarBox(
		state = listState,
		modifier = Modifier.fillMaxSize(),
	) { scrollBarModifier ->
		LazyColumn(
			state = listState,
			modifier = Modifier
				.fillMaxSize()
				.then(scrollBarModifier),
		) {
			items(suggestions) { suggestion ->
				ListItem(
						onClick = { onSuggestionClick(suggestion) },
						supportingContent = {
							Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis)
						},
						modifier = Modifier.fillMaxWidth(),
				) {
					Text(trim(suggestion), maxLines = 1, overflow = TextOverflow.Ellipsis)
				}
			}
		}
	}
}

@Composable
private fun NewsGrid(
	list: List<JsonObject>,
	cookie: String,
	authorization: String,
	onLoadMore: () -> Unit,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
	onItemClick: (JsonObject) -> Unit,
) {
	val state = rememberLazyStaggeredGridState()
	val reachBottom by remember {
		derivedStateOf {
			val info = state.layoutInfo
			shouldLoadMore(info.totalItemsCount, info.visibleItemsInfo.lastOrNull()?.index)
		}
	}
	LaunchedEffect(reachBottom, list.size) {
		if (reachBottom) onLoadMore()
	}
	DesignFastScrollBarBox(
		state = state,
		modifier = Modifier.fillMaxSize(),
	) { scrollBarModifier ->
		LazyVerticalStaggeredGrid(
				columns = StaggeredGridCells.Adaptive(320.dp),
				state = state,
				modifier = Modifier
					.fillMaxSize()
					.then(scrollBarModifier),
				contentPadding = PaddingValues(dimensionResource(R.dimen.content_padding)),
				horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_padding)),
				verticalItemSpacing = dimensionResource(R.dimen.vertical_padding)
		) {
			items(list) { item ->
				NewsItem(
	//					modifier = if (sharedTransitionScope != null && animatedVisibilityScope != null && item.getString("url").isNotEmpty()) {
	//				with(sharedTransitionScope) {
	//					Modifier.sharedBounds(
	//							sharedContentState = rememberSharedContentState(
	//									key = item.getString("url")
	//							),
	//							animatedVisibilityScope = animatedVisibilityScope,
	//					)
	//				}
	//			} else Modifier,
						item = item,
						cookie = cookie,
						authorization = authorization,
						onClick = { onItemClick(item) })
			}
		}
	}
}

@Composable
private fun NewsItem(
	modifier: Modifier = Modifier,
	item: JsonObject,
	cookie: String,
	authorization: String,
	onClick: () -> Unit
) {
	val image = item.getJsonArray("coversPicList")?.let {
		if (it.isNotEmpty() && !it.getJsonObject(0).isNullOrEmpty()) {
			it.getJsonObject(0)?.getString("outLink")
		} else ""
	} ?: ""
	val context = LocalContext.current
	DesignCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
		Row(
				modifier = modifier
					.fillMaxWidth()
					.padding(dimensionResource(R.dimen.horizontal_padding)),
				horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_padding)),
				verticalAlignment = Alignment.CenterVertically
		) {
			if (image.isNotEmpty()) {
				AsyncImage(
						model = ImageRequest.Builder(context).data(image)
							.addHeader("Cookie", cookie).addHeader("Authorization", authorization)
							.crossfade(true).build(),
						contentDescription = null,
						contentScale = ContentScale.Crop,
						modifier = Modifier
							.height(90.dp)
							.fillMaxWidth(0.3f)
							.clip(RoundedCornerShape(16.dp)),
				)
			}
			Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
				Text(
						text = item.getString("title", ""),
						style = MaterialTheme.typography.titleMedium,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis
				)
				Text(
						text = "#${
							item.getJsonObject("source")?.getString("seedName").orEmpty()
						} #${item.getString("createTime", "")}",
						style = MaterialTheme.typography.bodySmall,
				)
			}
		}
	}
}
