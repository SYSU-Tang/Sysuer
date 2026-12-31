package com.miyuyan.sysuer.life

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.model.NetPayModel
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Response
import com.fleeksoft.ksoup.Ksoup.parse
import java.io.IOException
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import com.miyuyan.sysuer.api.asStringOrNull
import com.miyuyan.sysuer.api.parseJsonObject
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.getBoolean

class NetPayViewModel(application: Application) : AndroidViewModel(application) {
	private val model = NetPayModel(application)
	private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-M-d")
	val orderSections: SnapshotStateList<SectionData> = mutableStateListOf()
	val statusSections: SnapshotStateList<SectionData> = mutableStateListOf()

	private val _uiState = MutableStateFlow(UiState.Unstarted)
	val uiState: StateFlow<UiState> = _uiState.asStateFlow()

	private val _fee = MutableStateFlow(0)
	val fee: StateFlow<Int> = _fee.asStateFlow()

	private val _timeIndex = MutableStateFlow(-1)
	val timeIndex: StateFlow<Int> = _timeIndex.asStateFlow()

	private val _oldDateStr = MutableStateFlow("")
	val oldDateStr: StateFlow<String> = _oldDateStr.asStateFlow()

	private val _serviceName = MutableStateFlow("")
	val serviceName: StateFlow<String> = _serviceName.asStateFlow()

	private val _newOutDateStr = MutableStateFlow("")
	val newOutDateStr: StateFlow<String> = _newOutDateStr.asStateFlow()

	private val _showPayDialog = MutableStateFlow(false)
	val showPayDialog: StateFlow<Boolean> = _showPayDialog.asStateFlow()

	private val _snackbarMessage = MutableStateFlow<String?>(null)
	val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

	private val _snackbarActionLabel = MutableStateFlow<String?>(null)
	val snackbarActionLabel: StateFlow<String?> = _snackbarActionLabel.asStateFlow()

	private val _snackbarAction = MutableStateFlow<(() -> Unit)?>(null)
	val snackbarAction: StateFlow<(() -> Unit)?> = _snackbarAction.asStateFlow()

	private val _isRefreshing = MutableStateFlow(false)
	val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

	@Volatile
	private var pendingExternalPayRefresh = false
	@Volatile
	private var replaceOrdersOnResponse = false
	@Volatile
	private var replaceStatusOnResponse = false

	val timeOptions: List<String> = listOf(
			"15天", "1个月", "2个月", "3个月", "4个月", "5个月", "6个月",
			"7个月", "8个月", "9个月", "10个月", "11个月", "1年", "2年",
	)
	private val months = longArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 24, 48)
	private val fees = intArrayOf(15, 30, 60, 90, 120, 150, 180, 210, 240, 270, 300, 330, 300, 600)
	private var oldDate: LocalDate? = null
	private var selectedServiceId: String? = null

	/**
	 * 站点锚的通用参数解析，形如 stop("1268515",10) / cancelOrder("id","web") /
	 * resume("id",3,"NetService")：g1=函数名，g2=第一参，g3=第二参（去引号）
	 */
	private val rx = """(.+?)\("(.*?)","?(.*?)"?.*\)""".toRegex()
	private val statusKeys = mutableListOf(
			"序号", "服务", "地址", "MAC地址", "部门", "使用者", "状态", "过期日期", "暂停日期",
	)
	private val orderKeys = mutableListOf(
			"订单号", "所有者", "金额", "支付方式", "订单时间", "订单状态", "服务", "代支付者",
	)
	private val status2Keys = mutableListOf(
			"序号",
			"服务",
			"校区（园）",
			"地址",
			"MAC地址",
			"部门",
			"使用者",
			"状态",
			"过期日期",
			"续费时长",
			"金额"
	)

	init {
		viewModelScope.launch {
			model.message.collect { [code, data] ->
				when (code) {
					0, 1, 6 -> {
						// 站点无数据时返回单个 <tr class='empty'>（“没有查询到您需要的记录。”），
						// 必须过滤掉，否则 row[N] 直接越界崩溃
						val rows = parse(data.getString("data").orEmpty())
							.selectFirst("tbody")?.select("tr")
							?.filter { !it.hasClass("empty") }
						if (code == 0) {
							if (replaceOrdersOnResponse) {
								orderSections.clear()
								replaceOrdersOnResponse = false
							}
							_isRefreshing.value = false
						}
						if (code == 1 || code == 6) {
							if (replaceStatusOnResponse && code == 1) {
								statusSections.clear()
								replaceStatusOnResponse = false
							} else if (replaceStatusOnResponse && code == 6) {
								statusSections.clear()
								replaceStatusOnResponse = false
							}
							if (code == 6 || !rows.isNullOrEmpty()) _isRefreshing.value = false
						}
						if (rows.isNullOrEmpty()) {
							if (code == 1) loadBills() else _uiState.value = UiState.Empty
						} else {
							rows.forEach { tr ->
								// getOrNull 防御：站点改列数时不至于 IndexOutOfBounds
								val row = mutableListOf<String?>()
								tr.select("td").forEach { td -> row.add(td.text()) }
								fun cell(i: Int) = row.getOrNull(i)
								val section = when (code) {
									0 -> {
										getSection(cell(4), orderKeys, row)
									}

									1 -> getSection(cell(0), statusKeys, row)
									else -> getSection(cell(0), status2Keys, row)
								}
								when (code) {
									0 -> {
										// 只有未付款行才带 支付/取消/转交代付 三个锚；
										// 网银行的支付锚是 pay(...)，校内转账行是 pay2(...)
										val payLink = tr.select("a").firstOrNull {
											it.attr("onclick").startsWith("pay(")
											|| it.attr("onclick").startsWith("pay2(")
										}
										if (payLink != null) {
											val orderId = cell(0) ?: ""
											// 站点取消锚形如 cancelOrder("id","web") / cancelOrder("id","financial")，
											// type 必须与订单支付方式匹配，硬编码 web 对转账单取消无效
											val cancelLink = tr.select("a").firstOrNull {
												it.attr("onclick").startsWith("cancelOrder(")
											}
											val cancelType = cancelLink?.attr("onclick")
												?.let { rx.find(it) }?.groups?.get(3)?.value
												?: "web"
											// 取消锚的类型与支付方式一致：financial=校内转账（continueToPay2）
											val isFinancial = cancelType == "financial"
											section.footerMenus.add(
													MenuItem(
															getString(R.string.pay_fee), null
													) {
														if (isFinancial) continuePay2(orderId) else continuePay(orderId)
													})
											section.footerMenus.add(
													MenuItem(
															getString(R.string.cancel_pay), null
													) {
														cancelPay(orderId, cancelType)
													})
										}
										orderSections.add(section)
									}

									1 -> {
										val actionLink = tr.select("a").firstOrNull {
											val txt = it.text()
											txt == "暂停" || txt == "恢复"
										}
										if (actionLink != null) {
											// 锚形如 stop("id",剩余天数) / resume("id",已停天数[,type])
											val match = rx.find(actionLink.attr("onclick"))
											if (match != null) {
												val serviceId = match.groups[2]?.value ?: ""
												val leftDay = match.groups[3]?.value ?: ""
												val isStop = match.groups[1]?.value == "stop"
												// 允许点击暂停（不足 30 天时在确认 Snackbar 中提示并支持强制暂停）
												section.footerMenus.add(
														MenuItem(
																actionLink.text(), null,
														) {
														showStopOrResumeConfirmation(
																serviceId, isStop, leftDay
														)
													})
												section.footerMenus.add(
														MenuItem(
																getString(R.string.pay_fee),
																null,
																enabled = isStop
														) {
															openPayDialog(
																serviceId,
																cell(1) ?: "",
																cell(7) ?: ""
															)

														})
												statusSections.add(section)
											}
										} else loadBills()
									}

									6 -> {
										val select = tr.select("select")
										val serviceId = select.attr("s")
										section.footerMenus.add(
												MenuItem(
														getString(R.string.pay_fee),
														null,
														enabled = serviceId.isNotEmpty()
												) {
													openPayDialog(
														serviceId, cell(1) ?: "",
														// 续费下拉的过期日期在 feeSel 的 e 属性上，
														// 该列 td.text() 是所有选项拼接，不可直接用
														select.attr("e")
													)
												})
										statusSections.add(section)
									}
								}
							}
							_uiState.value = UiState.Content
						}
					}

					2, 3, 7 -> {
						// stop/resume/cancel 成功（响应 200 空 body）后刷新列表；
						// cancelPay 失败也是空 body，这里无法区分，靠列表回显结果
						reloadStatus()
						reloadOrders()
					}
				}
			}
		}
		loadOrders()
		loadStatus()
	}

	fun loadOrders() {
		// 同时也会写 _uiState，避免与并发返回的 loadStatus/loadBills 互相覆盖成 Loading
		if (_uiState.value != UiState.Content) _uiState.value = UiState.Loading
		model.enqueue("netpay/c/site/orders", "", 0)
	}

	fun loadStatus() {
		model.enqueue(
				"netpay/c/site/stopAndResumeList",
				"personal=1",
				"application/x-www-form-urlencoded",
				1,
		)
	}

	fun loadBills() {
		model.enqueue(
				"netpay/c/site/bills", "personal=1", "application/x-www-form-urlencoded", 6
		)
	}

	fun refresh(page: Int = 0) {
		_isRefreshing.value = true
		if (page == 0) reloadOrders() else reloadStatus()
	}

	fun refreshAfterExternalPay() {
		if (!pendingExternalPayRefresh) return
		pendingExternalPayRefresh = false
		reloadOrders()
		reloadStatus()
	}

	fun reloadOrders() {
		replaceOrdersOnResponse = true
		loadOrders()
	}

	fun reloadStatus() {
		replaceStatusOnResponse = true
		loadStatus()
		loadBills()
	}

	fun stop(serviceId: String?) {
		model.enqueue(
				"netpay/c/site/stop",
				"serviceId=$serviceId",
				"application/x-www-form-urlencoded",
				2,
		)
	}

	fun resume(serviceId: String?) {
		model.enqueue(
				"netpay/c/site/resume",
				"serviceId=$serviceId",
				"application/x-www-form-urlencoded",
				3,
		)
	}

	fun cancelPay(orderId: String, type: String = "web") {
		model.enqueue(
				"netpay/c/site/cancelOrder",
				"orderId=$orderId&type=$type",
				"application/x-www-form-urlencoded",
				7,
		)
	}

	fun openPayDialog(serviceId: String, service: String, oldOutDate: String) {
		selectedServiceId = serviceId
		_serviceName.value = service
		_oldDateStr.value = oldOutDate
		// bills 表是 yyyy-M-d，stopAndResumeList 表是英文格式（Dec 8, 2026），两种都要兼容
		oldDate = parseOutDate(oldOutDate)
		_timeIndex.value = -1
		_fee.value = 0
		_newOutDateStr.value = ""
		_showPayDialog.value = true
	}

	fun closePayDialog() {
		_showPayDialog.value = false
	}

	/**
	 * 兼容站点两种过期日期格式：bills 表 yyyy-M-d（2026-12-08）、
	 * stopAndResumeList 表英文格式（Dec 8, 2026）。
	 * 解析失败返回 null，弹窗内不显示预估到期日。
	 */
	private fun parseOutDate(text: String): LocalDate? = try {
		LocalDate.parse(text.trim(), formatter)
	} catch (_: DateTimeParseException) {
		try {
			// MMM d, yyyy 英文 locale，站点对未暂停服务渲染的就是这个
			DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
				.parse(text.trim(), LocalDate::from)
		} catch (_: DateTimeParseException) {
			null
		}
	}

	fun selectTime(index: Int) {
		_timeIndex.value = index
		val date = oldDate ?: return
		_newOutDateStr.value = if (index == 0) {
			date.plusDays(15).format(formatter)
		} else {
			date.plusMonths(months[index]).format(formatter)
		}
		_fee.value = fees[index]
	}

	fun submitOrder() {
		val serviceId = selectedServiceId ?: return
		val time = if (timeIndex.value == 0) 0.5 else months[timeIndex.value].toDouble()
		orderNetPay(time, fee.value, serviceId)
		_showPayDialog.value = false
	}

	private fun orderNetPay(time: Double, fee: Int, serviceId: String) {
		val timeStr = if (time < 1) time.toFloat() else time.toInt().toFloat()
		model.call(
				"netpay/c/site/prepareOrder",
				"type=web&months=$timeStr&moneys=$fee&serviceIds=$serviceId",
				"application/x-www-form-urlencoded",
				object : Callback {
					override fun onFailure(call: Call, e: IOException) {
						model.toast(R.string.no_net_connected)
					}

					override fun onResponse(call: Call, response: Response) {
						handleOrderResponse(response.body.string()) { action, data ->
							// 下单成功：新订单已是未付款状态，刷新列表并跳支付网关
							reloadOrders()
							gotoPay(action, data)
						}
					}
				},
		)
	}

	/**
	 * 提交支付网关表单：按表单 action 跳转（网银单 → fee.sysu.edu.cn，
	 * 校内转账单 → cwxt.sysu.edu.cn），字段值 URL 编码后拼成表单 body。
	 */
	private fun gotoPay(action: String, data: JsonObject) {
		val body = data.entries.joinToString("&") { (key, value) ->
			"${URLEncoder.encode(key, "UTF-8")}=${URLEncoder.encode(value.asStringOrNull() ?: "", "UTF-8")}"
		}
		OkHttpClient.Builder().followRedirects(false).build().newCall(
				model.http.generateRequest(
						action,
						body,
						"application/x-www-form-urlencoded",
				).build(),
		).enqueue(object : Callback {
			override fun onFailure(call: Call, e: IOException) {
				model.toast(R.string.no_net_connected)
			}

			override fun onResponse(call: Call, response: Response) {
				val location = response.header("Location")
				if (!location.isNullOrEmpty()) {
					// Location 可能是相对路径（如 /cashier/...），需要基于 action 解析成绝对 URL
					val target = try {
						URL(URL(action), location).toString()
					} catch (_: IOException) {
						location
					}
					viewModelScope.launch {
						model.contextUtil.copy("", target)
						val intent = Intent.createChooser(
								Intent(Intent.ACTION_SEND).setType("text/plain")
									.putExtra(Intent.EXTRA_TEXT, target)
									.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.recharge))
									.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
								getString(R.string.share),
						)
						if (intent.resolveActivity(application.packageManager) != null) {
							pendingExternalPayRefresh = true
							intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
							application.startActivity(intent)
						}
					}
				}
			}
		})
	}

	/**
	 * 订单/续费接口响应的统一处理：netpay 返回两段拼接（用户JSON + ====分隔线 + 表单HTML）。
	 * 未付款成功时第二段是跳支付网关的 <form>，取表单 action 与 hidden 字段后交给 onForm；
	 * 失败时没有分隔线，整段是 {"success":false,...} 错误 JSON。
	 */
	private fun handleOrderResponse(text: String, onForm: (String, JsonObject) -> Unit) {
		val sep = text.indexOf("==============================")
		if (sep < 0) {
			// 无分隔线：整段是错误 JSON（如参数不合法/会话过期）
			val parsed = parseJsonObject(text)
			val failed = parsed == null || parsed.getBoolean("success") == false
			viewModelScope.launch { if (failed) toast(R.string.order_fail) }
			return
		}
		val form = parse(text.substring(sep + 30))
		val formEl = form.selectFirst("form")
		if (formEl == null) {
			viewModelScope.launch { toast(R.string.order_fail) }
			return
		}
		val data = buildJsonObject {
			form.select("input").forEach { put(it.attr("name"), it.attr("value")) }
		}
		onForm(formEl.attr("action"), data)
	}

	fun continuePay(orderId: String) {
		model.call(
				"netpay/c/site/continueToPay",
				"out_trade_no=$orderId",
				"application/x-www-form-urlencoded",
				object : Callback {
					override fun onFailure(call: Call, e: IOException) {
						model.toast(R.string.no_net_connected)
					}

					override fun onResponse(call: Call, response: Response) {
						handleOrderResponse(response.body.string()) { action, data ->
							gotoPay(action, data)
						}
					}
				},
		)
	}

	/** 校内转账（financial）未付款订单的继续支付 */
	fun continuePay2(orderId: String) {
		model.call(
				"netpay/c/site/continueToPay2",
				"out_trade_no=$orderId",
				"application/x-www-form-urlencoded",
				object : Callback {
					override fun onFailure(call: Call, e: IOException) {
						model.toast(R.string.no_net_connected)
					}

					override fun onResponse(call: Call, response: Response) {
						handleOrderResponse(response.body.string()) { action, data ->
							gotoPay(action, data)
						}
					}
				},
		)
	}

	fun showStopOrResumeConfirmation(serviceId: String, isStop: Boolean, leftDay: String) {
		val leftDays = leftDay.toIntOrNull()
		val message = if (isStop) {
			if (leftDays != null && leftDays < 30) {
				"剩余有效期仅${leftDays}天（不足30天）。暂停网络将即时生效，暂停最小时长：7天。是否确定要强制暂停？"
			} else {
				"暂停网络将即时生效，暂停最小时长：7天。是否确定要暂停？"
			}
		} else if ((leftDays ?: 0) < 7) {
			"网络服务已暂停${leftDay}天，不足暂停最小时长（7天），提前恢复本次暂停作废，过期日期不顺延！是否仍要提前恢复网络？"
		} else {
			"网络服务已暂停${leftDay}天，执行恢复将即时生效，是否确定要恢复？"
		}
		_snackbarMessage.value = message
		_snackbarActionLabel.value = "确定"
		_snackbarAction.value = if (isStop) {
			{ stop(serviceId) }
		} else {
			{ resume(serviceId) }
		}
	}

	fun clearSnackbar() {
		_snackbarMessage.value = null
		_snackbarActionLabel.value = null
		_snackbarAction.value = null
	}

	private fun getSection(
		title: String?, keys: List<String?>, values: List<String?>
	): SectionData {
		val rows = mutableStateListOf<RowData>()
		keys.zip(values).forEach { [k, v] -> rows.add(RowData(k, v)) }
		return SectionData(title = title, rows = rows)
	}

	private fun toast(resId: Int) {
		model.contextUtil.toast(resId)
	}

	private fun getString(resId: Int): String = application.getString(resId)

	override fun onCleared() {
		model.dispose()
	}
}