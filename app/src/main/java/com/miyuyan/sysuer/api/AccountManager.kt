package com.miyuyan.sysuer.api

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toPath
import java.io.File
import kotlin.concurrent.Volatile

data class StoredAccount(
	val domain: String,
	val username: String,
	val password: String,
	val isActive: Boolean,
	val isDisabled: Boolean,
)

class AccountManager private constructor(context: Context) {
	private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
		produceFile = { File(context.filesDir, "datastore/accounts.preferences_pb").absolutePath.toPath() }
	)
	private val aead: Aead

	init {
		try {
			AeadConfig.register()
			aead = AndroidKeysetManager.Builder()
				.withSharedPref(context, "master_keyset", "secure_keys")
				.withKeyTemplate(KeyTemplates.get("AES256_GCM"))
				.withMasterKeyUri("android-keystore://master_key")
				.build().keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
		} catch (e: Exception) {
			throw RuntimeException("Tink 初始化失败", e)
		}
	}

	private fun activeKey(domain: String?) = stringPreferencesKey("active:$domain")
	private fun accountKey(domain: String?, username: String?) =
		stringPreferencesKey("$domain:$username")
	private fun disabledKey(domain: String?, username: String?) =
		booleanPreferencesKey("disabled:$domain:$username")

	private fun decryptOrEmpty(encoded: String): String = try {
		String(aead.decrypt(Base64.decode(encoded, Base64.DEFAULT), null))
	} catch (_: Exception) {
		""
	}

	/** 监听全部已保存账户（按主机、激活状态、禁用状态与用户名排序）。 */
	fun observeAccounts(): Flow<List<StoredAccount>> = dataStore.data.map { prefs ->
		prefs.asMap().entries.mapNotNull { (key, value) ->
			val name = key.name
			if (name.startsWith("active:") || name.startsWith("disabled:")) return@mapNotNull null
			val encoded = value as? String ?: return@mapNotNull null
			val sep = name.indexOf(':')
			if (sep <= 0 || sep >= name.lastIndex) return@mapNotNull null
			val domain = name.substring(0, sep)
			val username = name.substring(sep + 1)
			val isDisabled = prefs[disabledKey(domain, username)] == true
			val isActive = !isDisabled && prefs[activeKey(domain)] == username
			StoredAccount(
				domain = domain,
				username = username,
				password = decryptOrEmpty(encoded),
				isActive = isActive,
				isDisabled = isDisabled,
			)
		}.sortedWith(compareBy<StoredAccount> { it.domain }.thenBy { !it.isActive }.thenBy { it.isDisabled }.thenBy { it.username })
	}

	/**
	 * 同步获取 domain 域名下的活跃账号（阻塞当前线程，勿在主线程调用）
	 * @param domain 域名
	 * @return 活跃账号，<用户名, 密码>
	 * */
	fun getActiveAccountSync(domain: String?): Pair<String?, String?>? = runBlocking {
		val prefs = dataStore.data.first()
		val username = prefs[activeKey(domain)] ?: return@runBlocking null
		if (prefs[disabledKey(domain, username)] == true) return@runBlocking null
		val password = getPasswordSync(domain, username)
		Pair(username, password)
	}

	/**
	 * 同步获取 domain 域名下的账号 username 的密码（阻塞当前线程，勿在主线程调用）
	 * @param domain 域名
	 * @param username 用户名
	 * @return 密码
	 * */
	fun getPasswordSync(domain: String?, username: String?): String? = runBlocking {
		val encoded = dataStore.data.firstOrNull()?.get(accountKey(domain, username))
			?: return@runBlocking null
		try {
			String(aead.decrypt(Base64.decode(encoded, Base64.DEFAULT), null))
		} catch (_: Exception) {
			null
		}
	}

	/**
	 * 异步获取 domain 域名下的活跃账号
	 * @param domain 域名
	 * @return 活跃账号，<用户名, 密码>，未设置或已禁用时为 <"", "">
	 * */
	suspend fun getActiveAccount(domain: String): Pair<String, String> {
		val prefs = dataStore.data.first()
		val username = prefs[activeKey(domain)] ?: return Pair("", "")
		if (prefs[disabledKey(domain, username)] == true) return Pair("", "")
		val encoded = prefs[accountKey(domain, username)] ?: return Pair("", "")
		return Pair(username, decryptOrEmpty(encoded))
	}

	/**
	 * 异步设置账号，不设置为活跃账号
	 * @param domain 域名
	 * @param username 用户名
	 * @param password 密码
	 * */
	suspend fun setAccount(domain: String, username: String, password: String) {
		setAccount(domain, username, password, false)
	}

	/**
	 * 异步设置账号
	 * @param domain 域名
	 * @param username 用户名
	 * @param password 密码
	 * @param active 是否设置为活跃账号
	 * */
	suspend fun setAccount(
		domain: String, username: String, password: String, active: Boolean
	) {
		dataStore.edit { prefs ->
			prefs[accountKey(domain, username)] = Base64.encodeToString(
				aead.encrypt(password.toByteArray(), null), Base64.DEFAULT
			)
			if (active) {
				prefs.remove(disabledKey(domain, username))
				prefs[activeKey(domain)] = username
			} else if (!prefs.contains(activeKey(domain)) && prefs[disabledKey(domain, username)] != true) {
				prefs[activeKey(domain)] = username
			}
		}
	}

	/**
	 * 异步设置活跃账号（同时解除禁用标记）
	 * @param domain 域名
	 * @param username 用户名
	 * */
	suspend fun setActiveAccount(domain: String, username: String) {
		dataStore.edit { prefs ->
			prefs.remove(disabledKey(domain, username))
			prefs[activeKey(domain)] = username
		}
	}

	/**
	 * 异步设置账号禁用状态；禁用当前活跃账号时会同步清除活跃标记。
	 */
	suspend fun setAccountDisabled(domain: String, username: String, disabled: Boolean) {
		dataStore.edit { prefs ->
			if (disabled) {
				prefs[disabledKey(domain, username)] = true
				if (prefs[activeKey(domain)] == username) {
					prefs.remove(activeKey(domain))
				}
			} else {
				prefs.remove(disabledKey(domain, username))
			}
		}
	}

	/**
	 * 异步删除账号（同步清除禁用标记与对应活跃标记）
	 * @param domain 域名
	 * @param username 用户名
	 * */
	suspend fun removeAccount(domain: String, username: String) {
		dataStore.edit { prefs ->
			prefs.remove(accountKey(domain, username))
			prefs.remove(disabledKey(domain, username))
			if (prefs[activeKey(domain)] == username) {
				prefs.remove(activeKey(domain))
			}
		}
	}

	/**
	 * 异步删除活跃账号
	 * @param domain 域名
	 * */
	suspend fun removeActiveAccount(domain: String) {
		dataStore.edit { it.remove(activeKey(domain)) }
	}

	companion object {
		@Volatile
		private var INSTANCE: AccountManager? = null

		/**
		 * 获取 AccountManager 实例
		 * @param context 上下文对象
		 * */
		fun getInstance(context: Context): AccountManager =
			INSTANCE ?: synchronized(AccountManager::class.java) {
				INSTANCE ?: AccountManager(context.applicationContext).also { INSTANCE = it }
			}
	}
}
