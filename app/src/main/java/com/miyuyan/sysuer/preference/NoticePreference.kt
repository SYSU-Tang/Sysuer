package com.miyuyan.sysuer.preference

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.StateFlow

/**
 * 远程通知条独立偏好存储，与用户设置分离。
 */
class NoticePreference(context: Context) {

	private val store = PreferenceStore.getInstance(context, FILE_NAME)

	/** 是否接收远程通知 @default true */
	var enabled: Boolean
		get() = store.get(ENABLED, true)
		set(value) {
			store.set(ENABLED, value)
		}

	/** 用户已手动关闭的通知 ID 集合 */
	var dismissedIds: Set<String>
		get() = store.get(DISMISSED_IDS, emptySet())
		set(value) {
			store.set(DISMISSED_IDS, value)
		}

	/** 上次成功拉取的 notice.json 原文缓存 */
	var cachedJson: String
		get() = store.get(CACHED_JSON, "")
		set(value) {
			store.set(CACHED_JSON, value)
		}

	/** 上次成功拉取的时间戳（毫秒） */
	var lastFetchMillis: Long
		get() = store.get(LAST_FETCH_MILLIS, 0L)
		set(value) {
			store.set(LAST_FETCH_MILLIS, value)
		}

	val data: StateFlow<Preferences> get() = store.data

	companion object {
		private const val FILE_NAME = "notices"

		val ENABLED = booleanPreferencesKey("enabled")
		val DISMISSED_IDS = stringSetPreferencesKey("dismissed_ids")
		val CACHED_JSON = stringPreferencesKey("cached_json")
		val LAST_FETCH_MILLIS = longPreferencesKey("last_fetch_millis")
	}
}
