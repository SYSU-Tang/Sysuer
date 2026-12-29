package com.miyuyan.sysuer.view.preference

import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.miyuyan.sysuer.api.toJsonElement
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import rikka.material.preference.MaterialSwitchPreference
import rikka.preference.SimpleMenuPreference

class PreferenceParamsBuilder(private val fragment: PreferenceFragmentCompat) {
	private val params = linkedMapOf<String, JsonElement>()

	private fun putIfKeyNotNull(key: String?, value: Any?) {
		if (key != null) {
			params[key] = value.toJsonElement()
		}
	}

	fun insertMenuValue(preferenceKey: String, paramsKey: String?): PreferenceParamsBuilder {
		fragment.findPreference<SimpleMenuPreference?>(preferenceKey)?.let {
			putIfKeyNotNull(paramsKey, it.value)
		}
		return this
	}

	fun insertEditValue(preferenceKey: String, paramsKey: String?): PreferenceParamsBuilder {
		fragment.findPreference<EditPreference?>(preferenceKey)?.let {
			putIfKeyNotNull(paramsKey, it.value)
		}
		return this
	}

	fun insertSliderValue(preferenceKey: String, paramsKey: String?): PreferenceParamsBuilder {
		fragment.findPreference<SliderPreference?>(preferenceKey)?.takeIf { it.value != 0 }?.let {
			putIfKeyNotNull(paramsKey, it.value)
		}
		return this
	}

	fun insertFilterValue(preferenceKey: String, paramsKey: String?): PreferenceParamsBuilder {
		fragment.findPreference<FilterPreference?>(preferenceKey)?.let {
			putIfKeyNotNull(paramsKey, it.value)
		}
		return this
	}

	fun <T> insertSwitchValue(
		preferenceKey: String, paramsKey: String?, ifChecked: T?, ifNotChecked: T?
	): PreferenceParamsBuilder {
		fragment.findPreference<MaterialSwitchPreference?>(preferenceKey)?.let {
			putIfKeyNotNull(paramsKey, if (it.isChecked) ifChecked else ifNotChecked)
		}
		return this
	}

	fun insertSwitchValue(preferenceKey: String, paramsKey: String?): PreferenceParamsBuilder {
		fragment.findPreference<MaterialSwitchPreference?>(preferenceKey)?.let {
			putIfKeyNotNull(paramsKey, it.isChecked)
		}
		return this
	}

	fun insertValue(
		preferenceKey: String, paramsKey: String?, defaultValue: Any? = null
	): PreferenceParamsBuilder {
		fragment.findPreference<Preference?>(preferenceKey)?.let {
			val value: Any? = when (it) {
				is EditPreference -> it.value
				is SliderPreference -> it.value
				is FilterPreference -> it.value
				is MaterialSwitchPreference -> it.isChecked
				is SimpleMenuPreference -> it.value
				else -> defaultValue
			}
			putIfKeyNotNull(paramsKey, value)
		}
		return this
	}

	fun insert(key: String?, value: Any?): PreferenceParamsBuilder {
		putIfKeyNotNull(key, value)
		return this
	}

	fun build(): JsonObject = JsonObject(params.toMap())
}
