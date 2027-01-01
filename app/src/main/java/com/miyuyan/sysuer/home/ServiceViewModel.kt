package com.miyuyan.sysuer.home

import android.app.Application
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.LoadGuard
import com.miyuyan.sysuer.api.SysuerJson
import com.miyuyan.sysuer.home.data.CollectionDatabase
import com.miyuyan.sysuer.home.data.DashboardShortcutEntity
import com.miyuyan.sysuer.home.data.ServiceCollectionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


/**
 * 获取当前生效的应用语言：优先取 AppCompat 应用内语言（兼容 API ≤ 32），
 * 未指定（跟随系统）时回落到调用方传入的配置语言或 Application 资源配置语言。
 */
internal fun resolveCurrentLocales(
	application: Application,
	fallbackLocales: LocaleListCompat? = null,
): LocaleListCompat {
	val appLocales = AppCompatDelegate.getApplicationLocales()
	return when {
		!appLocales.isEmpty -> appLocales
		fallbackLocales != null && !fallbackLocales.isEmpty -> fallbackLocales
		else -> LocaleListCompat.wrap(application.resources.configuration.locales)
	}
}

/**
 * 返回匹配 [targetLocales] 的 [android.content.res.Resources]（API ≤ 32 下
 * `application.resources` 不会自动跟随 AppCompat 应用内语言）。
 */
internal fun localizedResources(
	application: Application,
	targetLocales: LocaleListCompat = resolveCurrentLocales(application),
): android.content.res.Resources {
	val baseConfig = Configuration(application.resources.configuration)
	(targetLocales.unwrap() as? android.os.LocaleList)
		?.takeIf { !it.isEmpty }?.let(baseConfig::setLocales)
	return application.createConfigurationContext(baseConfig).resources
}

/**
 * 按 [targetLocales] 读取并解析 `R.raw.service` 服务分组配置。
 */
internal fun loadServiceGroupsForLocales(
	application: Application,
	targetLocales: LocaleListCompat = resolveCurrentLocales(application),
): List<ServiceGroup> {
	val text = localizedResources(application, targetLocales)
		.openRawResource(R.raw.service).bufferedReader().use { it.readText() }
	return runCatching {
		SysuerJson.decodeFromString<List<ServiceGroup>>(text)
	}.getOrDefault(emptyList())
}

class ServiceViewModel(application: Application) : AndroidViewModel(application) {
	private val db by lazy { CollectionDatabase.getDatabase(application) }
	private val _collection = mutableStateListOf<ServiceConfig>()
	val collection: SnapshotStateList<ServiceConfig> = _collection
	val allItems: SnapshotStateList<ServiceConfig> = mutableStateListOf()
	val serviceData: SnapshotStateList<Pair<String, List<ServiceConfig>>> = mutableStateListOf()
	val alphabetData: SnapshotStateList<Pair<String, List<ServiceConfig>>> = mutableStateListOf()
	var sortMode by mutableStateOf(ServiceSortMode.CATEGORY)
		private set
	var layoutMode by mutableStateOf(ServiceLayoutMode.AUTO)
		private set

	fun updateSortMode(mode: ServiceSortMode) {
		sortMode = mode
	}

	fun updateLayoutMode(mode: ServiceLayoutMode) {
		layoutMode = mode
	}

	private var loadedLocales: String? = null
	private var loadingLocales: String? = null
	private var loadServiceDataJob: Job? = null
	private val collectionGuard = LoadGuard<Unit>()

	/**
	 * 异步加载服务数据。数据源为带语言限定符的 raw 资源（raw / raw-en），
	 * 仅在当前生效的语言变化时清空并按新语言重新加载，同时同步刷新收藏列表文案。
	 */
	fun loadServiceData(fallbackLocales: LocaleListCompat? = null) {
		val targetLocales = resolveCurrentLocales(application, fallbackLocales)
		val normalized = targetLocales.toLanguageTags()
		if (allItems.isNotEmpty() && normalized == loadedLocales) return
		if (normalized == loadingLocales && loadServiceDataJob?.isActive == true) return
		loadServiceDataJob?.cancel()
		loadingLocales = normalized
		loadServiceDataJob = viewModelScope.launch(Dispatchers.IO) {
			val groups = loadServiceGroupsForLocales(application, targetLocales)
			val newServiceData = groups.map { Pair(it.name, it.items) }
			val newAllItems = groups.flatMap { it.items }
			val newAlphabetData = ServiceIndexHelper.groupAlphabetically(newAllItems)
			withContext(Dispatchers.Main) {
				val prevLoadedLocales = loadedLocales
				serviceData.clear()
				serviceData.addAll(newServiceData)
				alphabetData.clear()
				alphabetData.addAll(newAlphabetData)
				allItems.clear()
				allItems.addAll(newAllItems)
				loadedLocales = normalized
				loadingLocales = null
				if (prevLoadedLocales != null && prevLoadedLocales != normalized) {
					val itemById = newAllItems.associateBy { it.id }
					if (_collection.isNotEmpty()) {
						val localized = _collection.map { itemById[it.id] ?: it }
						_collection.clear()
						_collection.addAll(localized)
					}
					if (_orderCollection.isNotEmpty()) {
						val localized = _orderCollection.map { itemById[it.id] ?: it }
						_orderCollection.clear()
						_orderCollection.addAll(localized)
					}
				}
			}
		}
	}

	private val _orderCollection = mutableStateListOf<ServiceConfig>()
	val orderCollection: SnapshotStateList<ServiceConfig> = _orderCollection

	/**
	 * 收藏项展示名跟随当前语言：优先用 [items] 中当前语言的配置，
	 * 找不到（如数据尚未加载或服务已下架）时回落到收藏时存储的 JSON 快照
	 */
	private fun List<ServiceCollectionEntity>.resolveConfigs(
		items: List<ServiceConfig> = allItems
	): List<ServiceConfig> =
		mapNotNull { entity ->
			items.firstOrNull { it.id == entity.serviceId } ?: entity.serviceJson?.let {
				runCatching { SysuerJson.decodeFromString<ServiceConfig>(it) }.getOrNull()
			}
		}

	fun loadCollection(force: Boolean = false) {
		if (!collectionGuard.tryStart(Unit, force)) return
		viewModelScope.launch(Dispatchers.IO) {
			try {
				loadServiceDataJob?.join()
				val itemsSnapshot = withContext(Dispatchers.Main) { allItems.toList() }
				val refreshed = db.collectionDao().getCollectedServices().resolveConfigs(itemsSnapshot)
				withContext(Dispatchers.Main) {
					_collection.clear()
					_collection.addAll(refreshed)
				}
				collectionGuard.markLoaded(Unit)
			} catch (_: Exception) {
				collectionGuard.markFailed(Unit)
			}
		}
	}

	fun loadOrderCollection() {
		viewModelScope.launch(Dispatchers.IO) {
			loadServiceDataJob?.join()
			val itemsSnapshot = withContext(Dispatchers.Main) { allItems.toList() }
			val refreshed = db.collectionDao().getCollectedServices().resolveConfigs(itemsSnapshot)
			withContext(Dispatchers.Main) {
				_orderCollection.clear()
				_orderCollection.addAll(refreshed)
			}
		}
	}

	fun moveOrderCollection(from: Int, to: Int) {
		if (from == to) return
		val item = _orderCollection.removeAt(from)
		_orderCollection.add(to, item)
	}

	fun saveOrderCollection() {
		viewModelScope.launch(Dispatchers.IO) {
			_orderCollection.forEachIndexed { index, item ->
				db.collectionDao().updateServicePosition(item.id, index)
			}
			loadCollection(force = true)
		}
	}

	suspend fun isServiceCollected(id: Int): Boolean = db.collectionDao().isServiceCollected(id)
	suspend fun isDashboardShortcutCollected(id: Int): Boolean =
		db.collectionDao().isDashboardShortcutCollected(id)

	fun addService(serviceId: Int, serviceJson: String, position: Int? = collection.size): Job {
		collectionGuard.invalidate()
		return viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().addService(
					ServiceCollectionEntity(
							serviceId = serviceId,
							serviceJson = serviceJson,
							position = position
					)
			)
			loadCollection(force = true)
		}
	}

	fun deleteService(serviceId: Int): Job {
		collectionGuard.invalidate()
		return viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().deleteService(serviceId)
			loadCollection(force = true)
		}
	}

	fun addDashboardShortcut(shortcutId: Int, shortcutJson: String, position: Int?): Job =
		viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().addDashboardShortcut(
					DashboardShortcutEntity(
							shortcutId = shortcutId,
							shortcutJson = shortcutJson,
							position = position
					)
			)
		}

	fun deleteDashboardShortcut(shortcutId: Int): Job =
		viewModelScope.launch(Dispatchers.IO) {
			db.collectionDao().deleteDashboardShortcut(shortcutId)
		}
}
