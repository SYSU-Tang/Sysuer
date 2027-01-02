package com.miyuyan.sysuer.preference

import android.content.Context
import androidx.datastore.preferences.core.stringSetPreferencesKey

/**
 * 作业聚合页偏好：保存用户选择的课堂派与雨课堂课程 ID。
 */
class HomeworkPreference(context: Context) {

	private val store = PreferenceStore.getInstance(context, FILE_NAME)

	var ktpSelectedCourseIds: Set<String>
		get() = store.get(KTP_SELECTED_COURSES, emptySet())
		set(value) = store.set(KTP_SELECTED_COURSES, value)

	var yktSelectedCourseIds: Set<String>
		get() = store.get(YKT_SELECTED_COURSES, emptySet())
		set(value) = store.set(YKT_SELECTED_COURSES, value)

	companion object {
		private const val FILE_NAME = "homework"
		private val KTP_SELECTED_COURSES = stringSetPreferencesKey("ktp_selected_course_ids")
		private val YKT_SELECTED_COURSES = stringSetPreferencesKey("ykt_selected_course_ids")
	}
}
