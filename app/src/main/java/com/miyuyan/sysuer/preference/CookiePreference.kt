package com.miyuyan.sysuer.preference

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringSetPreferencesKey

/**
 * Cookie 偏好，迁移自 "cookie" SharedPreferences，按 host 存储 Cookie 集合
 */
class CookiePreference(context: Context) {

	private val store = PreferenceStore.getInstance(context, FILE_NAME) {
		listOf(sharedPreferencesMigration(context, FILE_NAME))
	}

	/** 获取 host 下的全部 Cookie */
	fun get(host: String?): MutableSet<String> = store.get(hostKey(host), emptySet()).toMutableSet()

	/** 覆盖 host 下的全部 Cookie */
	fun set(host: String?, cookieSet: Set<String>) {
		store.set(hostKey(host), cookieSet)
	}

	/** 移除 host 下的全部 Cookie */
	fun remove(host: String?) {
		store.remove(hostKey(host))
	}

	/** 获取所有已存储 host 及其 Cookie 集合 */
	@Suppress("UNCHECKED_CAST")
	fun getAll(): Map<String, Set<String>> {
		val result = linkedMapOf<String, Set<String>>()
		store.asMap().forEach { [key, value] ->
			val host = key.name
			if (host.isNotBlank() && value is Set<*>) {
				val cookies = value.filterIsInstance<String>().toSet()
				if (cookies.isNotEmpty()) result[host] = cookies
			}
		}
		return result
	}

	companion object {
		private const val FILE_NAME = "cookie"

		private fun hostKey(host: String?): Preferences.Key<Set<String>> =
			stringSetPreferencesKey(host ?: "")
	}
}
