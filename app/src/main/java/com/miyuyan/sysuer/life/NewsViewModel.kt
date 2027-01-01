package com.miyuyan.sysuer.life

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.model.IportalModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.strings

class NewsViewModel(application: Application) : AndroidViewModel(application) {
	private val model: IportalModel = IportalModel(application)

	/** 各栏目新闻列表 */
	private val _news = MutableStateFlow<List<JsonObject>>(emptyList())
	val news = _news.asStateFlow()
	private val _subscriptions = MutableStateFlow<List<JsonObject>>(emptyList())
	val subscriptions = _subscriptions.asStateFlow()
	private val _notices = MutableStateFlow<List<JsonObject>>(emptyList())
	val notices = _notices.asStateFlow()
	private val _dailyNews = MutableStateFlow<List<JsonObject>>(emptyList())
	val dailyNews = _dailyNews.asStateFlow()

	/** 搜索联想词 */
	private val _suggestions = MutableStateFlow<List<String>>(emptyList())
	val suggestions = _suggestions.asStateFlow()

	/** 图片请求所需凭证 */
	val cookie: String get() = model.cookie
	val authorization: String get() = model.authorization

	/** 门户搜索页地址 */
	fun searchUrl(keyword: String): String =
		"https://${model.host}/searchWeb/#/index?searchWord=$keyword&module=default&size=10&current=1&sortType=score&searchType=3"

	val newsUiState = model.getUiState(TAB_NEWS)
	val subscriptionUiState = model.getUiState(TAB_SUBSCRIPTION)
	val noticeUiState = model.getUiState(TAB_NOTICE)
	val dailyNewsUiState = model.getUiState(TAB_DAILY)

	/** 各栏目当前已加载到的页码；资讯为推荐流，无分页 */
	private val pages = intArrayOf(1, 1, 1, 1)
	private val loading = booleanArrayOf(false, false, false, false)
	private val tabGuards = Array(4) { LoadGuard<Unit>() }
	private val _refreshingTabs = MutableStateFlow<Set<Int>>(emptySet())
	val refreshingTabs = _refreshingTabs.asStateFlow()

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				when (code) {
					SUGGEST_REQUEST -> {
						val suggests = response.getJsonObject("data")?.getJsonArray("suggests")
						_suggestions.value = suggests?.strings() ?: emptyList()
					}

					TAB_NEWS -> {
						loading[TAB_NEWS] = false
						_refreshingTabs.value -= TAB_NEWS
						val list = response.getJsonArray("data")
						if (list == null) {
							tabGuards[TAB_NEWS].markFailed(Unit)
							return@collect
						}
						tabGuards[TAB_NEWS].markLoaded(Unit)
						_news.value = list.jsonObjects()
						newsUiState.value = if (list.isEmpty()) UiState.Empty else UiState.Content
					}

					TAB_SUBSCRIPTION, TAB_NOTICE, TAB_DAILY -> {
						loading[code] = false
						_refreshingTabs.value -= code
						val list = response.getJsonObject("data")?.getJsonArray("records")
						if (list == null) {
							tabGuards[code].markFailed(Unit)
							return@collect
						}
						tabGuards[code].markLoaded(Unit)
						append(code, list)
					}
				}
			}
		}
	}

	private fun append(tab: Int, list: JsonArray) {
		val items = list.jsonObjects()
		val flow = when (tab) {
			TAB_SUBSCRIPTION -> _subscriptions
			TAB_NOTICE -> _notices
			else -> _dailyNews
		}
		flow.value = if (pages[tab] > 2) flow.value + items else items
		val uiState = when (tab) {
			TAB_SUBSCRIPTION -> subscriptionUiState
			TAB_NOTICE -> noticeUiState
			else -> dailyNewsUiState
		}
		uiState.value = if (flow.value.isEmpty()) UiState.Empty else UiState.Content
	}

	/** 下拉刷新指定栏目 */
	fun refresh(tab: Int) {
		if (tab !in tabGuards.indices) return
		_refreshingTabs.value += tab
		fetch(tab, force = true)
	}

	/** 拉取栏目内容，[tab] 为栏目索引 */
	fun fetch(tab: Int, force: Boolean = false) {
		if (tab !in tabGuards.indices) return
		if (!tabGuards[tab].tryStart(Unit, force)) {
			_refreshingTabs.value -= tab
			return
		}
		pages[tab] = 1
		loading[tab] = true
		when (tab) {
			TAB_NEWS -> model.enqueue(
					"ai_service/content-portal/recommend/query-recommend", "", TAB_NEWS
			)

			else -> model.enqueue(
					"ai_service/content-portal/user/content/page",
					"{\"pageSize\":20,\"currentPage\":${pages[tab]++},\"apiCode\":\"${API_CODES[tab]}\",\"notice\":false}",
					tab
			)
		}
	}

	/** 滚动到底部时加载下一页，资讯为推荐流无分页 */
	fun loadMore(tab: Int) {
		if (tab == TAB_NEWS || loading[tab]) return
		loading[tab] = true
		val uiState = when (tab) {
			TAB_SUBSCRIPTION -> subscriptionUiState
			TAB_NOTICE -> noticeUiState
			else -> dailyNewsUiState
		}
		uiState.value = if (pages[tab] < 2) UiState.Loading else UiState.LoadMore
		model.enqueue(
				"ai_service/content-portal/user/content/page",
				"{\"pageSize\":20,\"currentPage\":${pages[tab]++},\"apiCode\":\"${API_CODES[tab]}\",\"notice\":false}",
				tab
		)
	}

	/** 搜索联想词 */
	fun fetchSuggestions(keyword: String) {
		model.enqueue(
				"ai_service/search-server/needle/suggest",
				jsonObjectOf("aliasName" to "collection_data",  "keyWord" to keyword).toString(),
				SUGGEST_REQUEST
		)
	}

	fun clearSuggestions() {
		_suggestions.value = emptyList()
	}

	override fun onCleared() {
		model.dispose()
	}

	companion object {
		private const val TAB_NEWS = 0
		private const val TAB_SUBSCRIPTION = 1
		private const val TAB_NOTICE = 2
		private const val TAB_DAILY = 3
		private const val SUGGEST_REQUEST = 4

		private val API_CODES = arrayOf("", "3ytr4e6c", "3ytunvv6", "4cef8rqw")
	}
}
