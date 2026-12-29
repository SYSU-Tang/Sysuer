package com.miyuyan.sysuer.academic

import android.app.Application
import android.os.Environment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.api.DownloadManager
import com.miyuyan.sysuer.api.FileManager.FileRequestBody
import com.miyuyan.sysuer.model.JwxtModel
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.jsonObjects

class LeaveSlipViewModel(application: Application) : AndroidViewModel(application) {

	private val _openBrowser = Channel<Browser>()
	val openBrowser = _openBrowser.receiveAsFlow()

	fun openBrowser(url: String) {
		_openBrowser.trySend(Browser(url))
	}

	private val model = JwxtModel(application)
	val sections: SnapshotStateList<SectionData> = mutableStateListOf()
	val leaveReasons: SnapshotStateList<JsonObject> = mutableStateListOf()
	val attachment: MutableLiveData<JsonObject?> = MutableLiveData()
	val attachmentRows: SnapshotStateList<RowData> = mutableStateListOf()
	private var page by mutableIntStateOf(0)
	private var total by mutableIntStateOf(-1)
	val hasMore: Boolean get() = total > page * 10
	private var resetVersion by mutableIntStateOf(0)
	val resetTrigger: Int get() = resetVersion
	private val _submitSuccess = MutableLiveData<Boolean>()
	val submitSuccess: LiveData<Boolean> = _submitSuccess
	var leaveData: JsonObject = jsonObjectOf("whetherStuApply" to "1")
	var leaveDays: String by mutableStateOf("")
	var leaveType: String by mutableStateOf("")
	var leaveTypeName: String by mutableStateOf("")
	var leaveReasonDescription: String by mutableStateOf("")
	var leaveReason: String? by mutableStateOf(null)
	var leaveReasonName: String? by mutableStateOf(null)
	var startPeriod: Int by mutableIntStateOf(0)
	var endPeriod: Int by mutableIntStateOf(0)
	var startMillis: Long by mutableLongStateOf(System.currentTimeMillis())
	var endMillis: Long by mutableLongStateOf(System.currentTimeMillis())
	private val _uiState = model.getUiState(0)

	val uiState = _uiState.asStateFlow()

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
				if (response.getInteger("code") == 200) when (code) {
					0 -> {
						response.getJsonObject("data")?.let {
							if (total == -1) total = it.getInteger("total") ?: -1
							_uiState.value = if (total == 0) UiState.Empty else UiState.Content
							it.getJsonArray("rows")?.forEach { rawItem ->
								val item = rawItem as? JsonObject ?: return@forEach
								val title =
									"${item.getString("askLeaveReasonName")} · ${
										item.getString("askLeaveTypeName")
									}"
								sections.add(
										SectionData(
												title, footerMenus = mutableStateListOf(
												MenuItem(
														application.getString(R.string.print_leave_slip),
														iconVector = Icons.Rounded.Print
												) {
													item.getString("askLeaveId")?.let { printLeaveSlip(it) }
												}), rows = extractValue(
												application, item, intArrayOf(
												R.string.leave_reason,
												R.string.leave_type,
												R.string.leave_start_time,
												R.string.leave_end_time,
												R.string.leave_start_date,
												R.string.leave_end_date,
												R.string.leave_day,
												R.string.actual_leave_days,
												R.string.semester_cumulative_leave,
												R.string.approval_status,
												R.string.approval_stage,
												R.string.cancel_leave,
												R.string.is_canceled,
												R.string.reason_explanation,
												R.string.application_date,
												R.string.approval_date,
												R.string.term,
												R.string.campus,
												R.string.grade_major,
												R.string.attachment
										), arrayOf(
												"askLeaveReasonName",
												"askLeaveTypeName",
												"askLeaveBeginTime",
												"askLeaveEndTime",
												"askLeaveBeginDate",
												"askLeaveEndDate",
												"askLeaveDaysCount",
												"trueLeaveDaysCount",
												"semesterAskLeaveDays",
												"approveStatusName",
												"approveStageName",
												"reportLeaveName",
												"canceledName",
												"askLeaveReasonExplanation",
												"askLeaveApplyDate",
												"approveDate",
												"semester",
												"campusName",
												"gradeMajorName",
												"fileName"
										)
										).apply {
											last().onClick = {
												openBrowser(
														"https://jwxt.sysu.edu.cn/jwxt/reports-register/askLeaveAgg/downloadFile?filePath=${
															item.getString(
																	"filePath"
															)
														}&fileName=${
															item.getString("fileName")
														}"
												)
											}
										})
								)
							}
						}
					}

					1 -> {
						leaveReasons.addAll(
								response.getJsonArray("data")?.jsonObjects().orEmpty()
						)
					}

					2 -> {
						val data = response.getJsonObject("data")
						attachment.value = data
						attachmentRows.clear()
						attachmentRows.add(
								RowData(
										data?.getString("filePath"), data?.getString("fileName")
								) {
									openBrowser(
											"https://jwxt.sysu.edu.cn/jwxt/reports-register/askLeaveAgg/downloadFile?filePath=${
												data?.getString(
														"filePath"
												)
											}&fileName=${
												data?.getString("fileName")
											}"
									)
								})
					}

					3 -> {
						model.contextUtil.toast(response.getString("message", ""))
						reset()
						_submitSuccess.postValue(true)
						refreshLeaveSlips()
					}

					4 -> {
						leaveData = leaveData.withPut(
							"semester",
							response.getJsonObject("data")?.getString("acadYearSemester")
						)
					}
				}
			}
		}
	}

	fun reset() {
		leaveDays = ""
		leaveType = ""
		leaveTypeName = ""
		leaveReasonDescription = ""
		leaveReason = null
		leaveReasonName = null
		startPeriod = 0
		endPeriod = 0
		startMillis = System.currentTimeMillis()
		endMillis = System.currentTimeMillis()
		attachment.value = null
		attachmentRows.clear()
		resetVersion++
	}

	fun fetchLeaveSlips() {
		_uiState.value = if (page == 0) UiState.Loading else UiState.LoadMore
		model.enqueue(
				"jwxt/reports-register/askLeaveAgg/selfAskLeaveInfoList",
				"{\"param\":{},\"pageNo\":${++page},\"pageSize\":10,\"total\":true}",
				0
		)
	}

	fun refreshLeaveSlips() {
		page = 0
		total = -1
		sections.clear()
		fetchLeaveSlips()
	}

	fun fetchLeaveTypes() {
		model.enqueue("jwxt/base-info/codedata/findcodedataNames?datableNumber=436", 1)
	}

	/*{"semester":"2025-2","askLeaveDaysCount":0.5,"askLeaveTypeCode":"1","askLeaveTypeName":"短假","askLeaveBeginDate":"2026-08-16 08:00:00","askLeaveEndDate":"2026-08-16 12:00:00","askLeaveReasonCode":"1","askLeaveReasonExplanation":".","fileName":"中山大学logo.png","filePath":"reports-register/2026-08/16/2088838751325556736.png","whetherStuApply":"1"}*/
	fun resetSubmitSuccess() {
		_submitSuccess.postValue(false)
	}

	fun submitLeaveSlip() {
		val days = leaveDays.toDoubleOrNull()
		if (days == null || days <= 0) {
			model.contextUtil.toast(R.string.enter_valid_leave_days)
			return
		}
		if (leaveReason.isNullOrEmpty()) {
			model.contextUtil.toast(R.string.select_leave_reason)
			return
		}
		if (leaveReasonName.isNullOrEmpty()) {
			model.contextUtil.toast(R.string.select_leave_reason)
			return
		}
		val startDateFormat = DateTimeManager.toDateString(startMillis)
		val endDateFormat = DateTimeManager.toDateString(endMillis)
		val startTime = if (startPeriod == 0) "08:00:00" else "14:00:00"
		val endTime = if (endPeriod == 0) "12:00:00" else "18:00:00"
		val payload = buildJsonObject {
			leaveData.forEach { (k, v) -> put(k, v) }
			put("askLeaveTypeCode", leaveType)
			put("askLeaveTypeName", leaveTypeName)
			put("askLeaveDaysCount", days)
			put("askLeaveBeginDate", "$startDateFormat $startTime")
			put("askLeaveEndDate", "$endDateFormat $endTime")
			put("askLeaveReasonCode", leaveReason)
			put("askLeaveReasonExplanation", leaveReasonDescription)
			attachment.value?.let {
				put("fileName", it.getString("fileName"))
				put("filePath", it.getString("filePath"))
			}
		}
		leaveData = payload
		model.enqueue(
				"jwxt/reports-register/askLeaveAgg/applyLeave", payload.toString(), 3
		)
	}

	fun fetchTerms() {
		model.enqueue("jwxt/base-info/acadyearterm/showNewAcadlist", 4)
	}

	fun uploadAttachment(fileRequestBody: FileRequestBody) {
		model.enqueue(
				model.http.generateRequest(
						"https://${model.host}/jwxt//reports-register/askLeaveAgg/importFile?",
						null,
						null
				).post(
						MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart(
								"file", fileRequestBody.fileName, fileRequestBody.file
						).build()
				).build(), 2
		)
	}

	fun deleteAttachment() {
		attachment.value = null
		attachmentRows.clear()
	}

	fun printLeaveSlip(askLeaveId: String) {
		val path = "${
			Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
		}/${getApplication<Application>().getString(R.string.leave_slip_filename, askLeaveId)}"
		DownloadManager.downloadFile(
				application,
				"https://${model.host}/jwxt/reports-register/askLeaveAgg/selfAskLeavePaper?askLeaveId=$askLeaveId",
				path,
				true,
				object : DownloadManager.DownloadListener {
					override fun onDownloadProgress(progress: Long, total: Long) {
					}

					override fun onDownloadComplete(path: String?) {
						viewModelScope.launch {
							model.contextUtil.toast("${model.contextUtil.context.getString(R.string.download_complete)}：$path")
						}
					}

					override fun onDownloadError(code: Int, message: String?) {
						viewModelScope.launch {
							model.contextUtil.toast("${model.contextUtil.context.getString(R.string.download_error)}：$message")
						}
					}
				})
	}

	override fun onCleared() {
		model.dispose()
	}
}