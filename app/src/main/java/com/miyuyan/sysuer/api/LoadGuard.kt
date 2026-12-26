package com.miyuyan.sysuer.api

/**
 * ViewModel 级请求去重守卫：按参数 Key 记录已加载与请求中状态，
 * 避免 Tab 切换 / NavDisplay 返回时重复发起相同请求。
 */
class LoadGuard<K> {
	private val lock = Any()
	private var loadedKey: K? = null
	private var hasLoaded = false
	private var inFlightKey: K? = null
	private var hasInFlight = false

	/**
	 * 尝试开始一次请求；若同 Key 已加载或正在请求中（且非强制刷新）则返回 false。
	 */
	fun tryStart(key: K, force: Boolean = false): Boolean = synchronized(lock) {
		if (!force) {
			if (hasLoaded && loadedKey == key) return false
			if (hasInFlight && inFlightKey == key) return false
		}
		inFlightKey = key
		hasInFlight = true
		true
	}

	/** 标记某 Key 已成功加载完成。 */
	fun markLoaded(key: K) = synchronized(lock) {
		loadedKey = key
		hasLoaded = true
		if (hasInFlight && inFlightKey == key) {
			hasInFlight = false
			inFlightKey = null
		}
	}

	/** 标记某 Key 本次请求失败，允许后续重试。 */
	fun markFailed(key: K) = synchronized(lock) {
		if (hasInFlight && inFlightKey == key) {
			hasInFlight = false
			inFlightKey = null
		}
	}

	/** 使缓存失效（传入 null 表示全部失效）。 */
	fun invalidate(key: K? = null) = synchronized(lock) {
		if (key == null || (hasLoaded && loadedKey == key)) {
			hasLoaded = false
			loadedKey = null
		}
		if (key == null || (hasInFlight && inFlightKey == key)) {
			hasInFlight = false
			inFlightKey = null
		}
	}

	fun isLoaded(key: K): Boolean = synchronized(lock) { hasLoaded && loadedKey == key }
}
