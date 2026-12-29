package com.miyuyan.sysuer.academic

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.view.SectionData
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray

class SchoolWorkWarningViewModel(application: Application) : AndroidViewModel(application) {
	private val model = JwxtModel(application)
	val sections: SnapshotStateList<SectionData> = mutableStateListOf()
	var alarmOperationTerm: String? = null
	var alarmTerm: String? = null
	private var page by mutableIntStateOf(0)
	private var total by mutableIntStateOf(-1)
	val hasMore: Boolean get() = total > page * 10
	
	init {
		viewModelScope.launch {
			model.message.collect { [_, response] ->
				if (response.getInteger("code") == 200) response.getJsonObject("data")?.let {
					if (total == -1) total = it.getInteger("total") ?: -1
					var order = sections.size
					it.getJsonArray("rows")?.forEach { a ->
						val item = a as? JsonObject ?: return@forEach
						sections.add(SectionData("${++order}",
						                         R.drawable.warning,
						                         extractValue(item,
						                                      arrayOf("预警结果", "预警操作学期", "预警学期", "生成预警档案时间", "档案ID", "警告程度"),
						                                      arrayOf("alarmResultName", "alarmOperationTerm", "alarmTerm", "createTime", "archivceID", "alarmResult"))))
					}
				}
			}
		}
	}
	
	fun fetchWarning() {
		val param = buildString {
			append("{\"pageNo\":${++page},\"pageSize\":10,\"total\":true,\"param\":{\"publicationStatus\":\"1\"")
			alarmOperationTerm?.let { append(",\"alarmOperationTerm\":\"$it\"") }
			alarmTerm?.let { append(",\"alarmTerm\":\"$it\"") }
			append("}}")
		}
		model.enqueue("jwxt/alarm/alarm-archives/student/archives", param, 0)
	}
	
	fun refresh() {
		page = 0
		total = -1
		sections.clear()
		fetchWarning()
	}
	
	override fun onCleared() {
		model.dispose()
	}
}