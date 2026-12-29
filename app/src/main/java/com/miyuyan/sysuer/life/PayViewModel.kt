package com.miyuyan.sysuer.life

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.model.PayModel
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Response
import com.fleeksoft.ksoup.Ksoup.parse
import java.io.IOException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.strings

class PayViewModel(application: Application) : AndroidViewModel(application) {
	val model: PayModel = PayModel(application)
	private val _toPayList = MutableLiveData(JsonArray(emptyList()))
	val toPayList: LiveData<JsonArray> = _toPayList
	private val _selectivePayList = MutableLiveData(JsonArray(emptyList()))
	val selectivePayList: LiveData<JsonArray> = _selectivePayList
	private val _feeList = MutableLiveData(JsonArray(emptyList()))
	val feeList: LiveData<JsonArray> = _feeList
	private val _paymentList = MutableLiveData(JsonArray(emptyList()))
	val paymentList: LiveData<JsonArray> = _paymentList
	private val _refundList = MutableLiveData(JsonArray(emptyList()))
	val refundList: LiveData<JsonArray> = _refundList
	private val _paymentDetail = MutableLiveData<JsonObject?>(null)
	val paymentDetail: LiveData<JsonObject?> = _paymentDetail
	var toPayItems: JsonObject = JsonObject(emptyMap())
	val pendingPay: SnapshotStateSet<String> = mutableStateSetOf()

	/** 各页签的 UI 状态，索引与页签及请求码一一对应 */
	private val uiStates = List(5) { model.getUiState(it) }
	private var lastFeeYear = DateTimeManager.year.toString()
	private var lastPaymentFrom = ""
	private var lastPaymentTo: String? = null

	init {
		viewModelScope.launch {
			model.message.collect { [code, response] ->
			if (response.getInteger("code") == 200) {
				when (code) {
					0 -> {
						val array = response.getJsonArray("data")
						_toPayList.value = array
						updatePageState(0, array)
					}

					1 -> {
						val array = response.getJsonArray("data")
						_selectivePayList.value = array
						updatePageState(1, array)
					}

					2 -> {
						val array = response.getJsonArray("data")
						_feeList.value = array
						updatePageState(2, array)
					}

					3 -> {
						val array = response.getJsonArray("data")
						_paymentList.value = array
						updatePageState(3, array)
					}

					4 -> {
						val array = response.getJsonArray("data")
						_refundList.value = array
						updatePageState(4, array)
					}

					5 -> {
						val data = response.getJsonObject("data") ?: return@collect
						toPayItems = toPayItems
							.withPut("ticketTitle", data.getString("ticketTitle"))
							.withPut("sucUrl", "https://pay.sysu.edu.cn/#/result/pay_suc")
							.withPut("pendFees", data.getJsonArray("pendFees"))
							.withPut("allMoney", data.getInteger("allMoney"))
							.withPut("enableUseCompanyTitle", data.getBoolean("enableUseCompanyTitle"))
						submit()
					}

					6 -> {
						val builder = FormBody.Builder()
						val doc = parse(response.getString("data").orEmpty())
						doc.selectFirst("input[name='out_trade_no']")?.attr("value")?.also {
							pendingPay.add(it)
						}
						doc.select("input[type=hidden]").forEach {
							val name = it.attr("name")
							val value = it.attr("value")
							if (name.isNotBlank()) {
								builder.add(name, value)
							}
						}
						viewModelScope.launch {
							model.contextUtil.toast(R.string.order_success)
							gotoWechat(builder.build())
						}
					}

					7 -> {
						model.contextUtil.toast(response.getString("message"))
					}

					8 -> {
						_paymentDetail.value = response.getJsonObject("data")
						/*{
    "code": 200,
    "data": {
        "orderNo": "1545478524259930112",
        "money": 15,
        "stateStr": "支付成功",
        "createTime": "2026-09-04 16:59:53",
        "payType": "微信支付",
        "payTime": "2026-09-04 17:01:12",
        "ticketTitle": "个人",
        "downloadToken": "hdxFoVNnH0H8eLeijWpYTOK8%2FF4GgAZgt%2BIthEocEdY%3D%7CR8tihYklArCzAKB4",
        "details": [
            {
                "itemName": "水电费",
                "payMoney": 15
            }
        ]
    },
    "message": "处理成功"
}*/
					}
				}
			} else if (response.getInteger("code") == 5001) {
				when (code) {
					5 -> {
						pendingPay.addAll(response.getJsonArray("data")?.strings().orEmpty())
					}
				}
			} else if (code in 0..4) {
				uiStates[code].value = UiState.Error
			}
		}
		}
	}

	fun fetchToPayList() {
		uiStates[0].value = UiState.Loading
		model.enqueue("client/api/client/necessary/list", "{}", 0)
	}

	fun fetchSelectivePayList() {
		uiStates[1].value = UiState.Loading
		model.enqueue("client/api/client/chooce/list", "{}", 1)
	}

	fun fetchFeeList(year: String) {
		lastFeeYear = year
		uiStates[2].value = UiState.Loading
		model.enqueue("client/api/client/record/feelist", "{\"year\":$year}", 2)
	}

	fun fetchPaymentList(from: String, to: String?) {
		lastPaymentFrom = from
		lastPaymentTo = to
		uiStates[3].value = UiState.Loading
		model.enqueue(
			"client/api/client/record/paymentlist",
			"{\"startTime\":\"$from\",\"overTime\":\"$to\"}",
			3
		)
	}

	fun fetchRefundList() {
		uiStates[4].value = UiState.Loading
		model.enqueue("client/api/client/refund/list", "{}", 4)
	}

	/** 获取指定页签的 UI 状态流，页签序号与请求码一一对应 */
	fun getUiState(page: Int): StateFlow<UiState> = uiStates[page]

	/** 重新加载指定页签的数据，用于加载失败后的重试 */
	fun retryPage(page: Int) {
		when (page) {
			0 -> fetchToPayList()
			1 -> fetchSelectivePayList()
			2 -> fetchFeeList(lastFeeYear)
			3 -> fetchPaymentList(lastPaymentFrom, lastPaymentTo)
			else -> fetchRefundList()
		}
	}

	private fun updatePageState(page: Int, array: JsonArray?) {
		uiStates[page].value = if (array.isNullOrEmpty()) UiState.Empty else UiState.Content
	}

	fun check(data: JsonObject) {
		model.enqueue("client/api/client/necessary/pay/check", data.toString(), 5)
	}

	fun submit() {
		model.enqueue("client/api/client/necessary/submitOrder", toPayItems.toString(), 6)
	}

	fun cancel(payOrder: String) {
		model.enqueue(
			"client/api/client/necessary/operate",
			"{\"operateCode\":\"CANCEL_PAY\",\"orderNo\":\"$payOrder\"}",
			7
		)
	}

	fun viewDetail(payOrder: String, payNo: String) {
		model.enqueue(
			"client/api/client/record/paymentlist/detail",
			"{\"orderNo\":\"$payOrder\",\"outPayNo\":\"${payNo}\"}",
			8
		)
	}

	private fun gotoWechat(data: FormBody) {
		OkHttpClient.Builder().followRedirects(false).build().newCall(
			model.http.generateRequest(
				"https://fee.sysu.edu.cn/gateway/unifiedorder/pagepay", null, null
			).post(data).addHeader("Content-Type", "application/x-www-form-urlencoded").build()
		).enqueue(object : Callback {
			override fun onFailure(call: Call, e: IOException) {
				model.contextUtil.toast(R.string.no_net_connected)
			}

			override fun onResponse(call: Call, response: Response) {
				val location = response.header("Location")
				if (!location.isNullOrEmpty()) {
					model.contextUtil.copy("payOrder", location)
					openWechat(location)
				}
			}
		})
	}

	fun clearPendingPay() {
		pendingPay.clear()
	}

	fun openWechat(location: String) {
		viewModelScope.launch {
			val app = getApplication<Application>()
			model.contextUtil.copy("recharge", location)
			val intent = Intent.createChooser(
				Intent(Intent.ACTION_SEND).setType("text/plain")
					.putExtra(Intent.EXTRA_TEXT, location).putExtra(
						Intent.EXTRA_SUBJECT, model.contextUtil.context.getString(R.string.recharge)
					).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
				model.contextUtil.context.getString(R.string.share),
			)
			if (intent.resolveActivity(app.packageManager) != null) {
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				app.startActivity(intent)
			}
		}
	}

	override fun onCleared() {
		model.dispose()
	}
}