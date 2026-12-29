package com.miyuyan.sysuer.life

import android.os.Environment
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachMoney
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import com.miyuyan.sysuer.theme.design.DesignMenuItem
import androidx.compose.ui.unit.IntRect
import com.miyuyan.sysuer.theme.design.DesignPopupMenu
import com.miyuyan.sysuer.theme.design.onAnchorBoundsChanged
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil.extractValue
import com.miyuyan.sysuer.api.DateTimeManager
import com.miyuyan.sysuer.api.DownloadManager
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.StaggerScreen
import com.miyuyan.sysuer.view.exportMarkdownMenuItem
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField
import com.miyuyan.sysuer.theme.design.DesignCheckbox
import com.miyuyan.sysuer.theme.design.DesignOutlinedButton
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonArray
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.withPut
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getFloatValue

@Composable
fun PayRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: PayViewModel = viewModel()
	val context = LocalContext.current
	val dateTimeFormatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss") }

	val toPayList by viewModel.toPayList.observeAsState(JsonArray(emptyList()))
	val selectivePayList by viewModel.selectivePayList.observeAsState(JsonArray(emptyList()))
	val feeList by viewModel.feeList.observeAsState(JsonArray(emptyList()))
	val paymentList by viewModel.paymentList.observeAsState(JsonArray(emptyList()))
	val refundList by viewModel.refundList.observeAsState(JsonArray(emptyList()))
	val pendingPay = viewModel.pendingPay

	LaunchedEffect(Unit) {
		viewModel.fetchToPayList()
		viewModel.fetchSelectivePayList()
		viewModel.fetchFeeList(DateTimeManager.year.toString())
		viewModel.fetchPaymentList(
				DateTimeManager.toDateTimeString(DateTimeManager.firstOfMonth?.atStartOfDay()),
				DateTimeManager.toDateTimeString(DateTimeManager.endOfMonth?.atStartOfDay())
		)
		viewModel.fetchRefundList()
	}

	val toPaySections = remember(toPayList) {
		mutableStateListOf<SectionData>().also { sections ->
			toPayList.forEach { rawItem ->
				val item = rawItem as? JsonObject ?: return@forEach
				sections.add(
						SectionData(
								title = item.getString("itemName"),
								rows = extractValue(
										context, item, intArrayOf(
										R.string.student_id,
										R.string.fee_interval,
										R.string.current_due,
										R.string.this_payment
								), arrayOf("personCode", "intervalName", "nowMoney", "needMoney")
								)
						)
				)
			}
		}
	}
	val selectivePaySections = remember(selectivePayList) {
		mutableStateListOf<SectionData>().also { sections ->
			selectivePayList.forEach { rawItem ->
				val item = rawItem as? JsonObject ?: return@forEach
				sections.add(
						SectionData(
								title = item.getString("itemName"),
								rows = extractValue(
										context, item, intArrayOf(
										R.string.student_id,
										R.string.fee_interval,
										R.string.current_due,
										R.string.this_payment
								), arrayOf("personCode", "intervalName", "nowMoney", "needMoney")
								)
						)
				)
			}
		}
	}
	val feeSections = remember(feeList) {
		mutableStateListOf<SectionData>().also { sections ->
			feeList.forEach { rawItem ->
				val item = rawItem as? JsonObject ?: return@forEach
				sections.add(
						SectionData(
								title = item.getString("itemName"),
								rows = extractValue(
										context, item, intArrayOf(
										R.string.student_id,
										R.string.fee_item,
										R.string.fee_interval,
										R.string.should_pay,
										R.string.deferred_pay,
										R.string.actual_pay
								), arrayOf(
										"personCode",
										"itemName",
										"intervalName",
										"needPay",
										"laterPay",
										"realPay"
								)
								)
						)
				)
			}
		}
	}
	val viewDetail = stringResource(R.string.view_detail)
	val export = stringResource(R.string.export)
	val paymentDetail by viewModel.paymentDetail.observeAsState(null)
	var paymentDetailIndex by remember { mutableIntStateOf(-1) }
	val paymentSections = remember(paymentList) {
		mutableStateListOf<SectionData>().also { sections ->
			paymentList.forEachIndexed { index, rawItem ->
				val item = rawItem as? JsonObject ?: return@forEachIndexed
				sections.add(
						SectionData(
								title = "${index + 1}", rows = extractValue(
								context, item, intArrayOf(
								R.string.order_number,
								R.string.amount_yuan,
								R.string.pay_method,
								R.string.pay_time,
								R.string.pay_number
						), arrayOf("orderNo", "money", "payTypeName", "payTime", "outPayNo")
						), footerMenus = mutableStateListOf(MenuItem(viewDetail) {
							viewModel.viewDetail(
									item.getString("orderNo").orEmpty(), item.getString("outPayNo").orEmpty()
							)
							paymentDetailIndex = index

						})
						)
				)
			}
		}
	}

	LaunchedEffect(paymentDetail) {
		paymentDetail?.let { detail ->
			val orderNo = detail.getString("orderNo")
			val targetIndex = paymentDetailIndex.takeIf { it in paymentSections.indices }
				?: paymentList.indexOfFirst { (it as? JsonObject)?.getString("orderNo") == orderNo }
			if (targetIndex in paymentSections.indices) {
				val section = paymentSections[targetIndex]
				section.rows.clear()
				section.rows.addAll(
						extractValue(
								context, detail, intArrayOf(
								R.string.order_number,
								R.string.amount_yuan,
								R.string.pay_method,
								R.string.pay_time,
								R.string.create_time,
								R.string.pay_status,
								R.string.invoice_title,
						), arrayOf(
								"orderNo",
								"money",
								"payType",
								"payTime",
								"createTime",
								"stateStr",
								"ticketTitle"
						)
						)
				)
				detail.getJsonArray("details")?.forEach { rawDetail ->
					val detailObj = rawDetail as? JsonObject ?: return@forEach
					section.rows.add(
							RowData(
									detailObj.getString("itemName"),
									"¥${detailObj.getString("payMoney")}"
							)
					)
				}
				section.footerMenus.clear()
				section.footerMenus.add(MenuItem(export) {
					DownloadManager.downloadFile(
							context, viewModel.model.http.generateRequest(
							"https://${viewModel.model.host}/client/api/client/record/exportPdf",
							"{\"downloadToken\":\"${detail.getString("downloadToken")}\"}",
							null
					).build(), "${
						Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
					}/支付凭据.pdf"
					)

				})
			}
		}
	}
	val refundSections = remember(refundList) {
		mutableStateListOf<SectionData>().also { sections ->
			refundList.forEachIndexed { index, rawItem ->
				val item = rawItem as? JsonObject ?: return@forEachIndexed
				sections.add(
						SectionData(
								title = "${index + 1}", rows = extractValue(
								context, item, intArrayOf(
								R.string.fee_item,
								R.string.charge_interval,
								R.string.refund_amount,
								R.string.refund_date,
								R.string.refund_status
						), arrayOf(
								"itemName",
								"intervalName",
								"refundMoney",
								"refundDate",
								"refundStateStr"
						)
						)
						)
				)
			}
		}
	}

	var currentPage by remember { mutableIntStateOf(0) }
	var yearExpanded by remember { mutableStateOf(false) }
	val maxMenuHeight = LocalWindowInfo.current.containerDpSize.height * 0.5f
	var selectedYear by remember { mutableStateOf(DateTimeManager.year.toString()) }
	var ticketRemark by remember { mutableStateOf("") }
	var ticketTitle by remember { mutableStateOf("") }
	val all = stringResource(R.string.all)
	val noIntervalYear = stringResource(R.string.no_interval_year)
	val yearItems = remember {
		listOf(
				all, noIntervalYear
		) + (0..5).map { (DateTimeManager.year + 1 - it).toString() }
	}
	val yearCodes = remember {
		listOf("null", "-1") + (0..5).map { (DateTimeManager.year + 1 - it).toString() }
	}
	var showFromPicker by remember { mutableStateOf(false) }
	var showToPicker by remember { mutableStateOf(false) }
	var showPayDialog by remember { mutableStateOf(false) }
	val selectedPayItems = remember { mutableStateListOf<Int>() }
	var fromDate by remember { mutableStateOf(DateTimeManager.firstOfMonth) }
	var toDate by remember { mutableStateOf(DateTimeManager.endOfMonth) }
	val allSections =
		listOf(toPaySections, selectivePaySections, feeSections, paymentSections, refundSections)
	val tabs = listOf(
			MenuItem(stringResource(R.string.pay_to_pay)),
			MenuItem(stringResource(R.string.pay_selective)),
			MenuItem(stringResource(R.string.pay_fee_situation)),
			MenuItem(stringResource(R.string.pay_record)),
			MenuItem(stringResource(R.string.pay_refund)),
	)

	ActivityPager(
			title = stringResource(R.string.pay_fee),
			tabs = tabs,
			topBarMenus = { page ->
				mutableListOf(
						exportMarkdownMenuItem(
								backStack, allSections, tabs, stringResource(R.string.pay_fee)
						)
				).also {
					if (page == 0) {
						it.add(
								MenuItem(
								stringResource(R.string.pay_record),
								iconVector = Icons.Rounded.AttachMoney
						) {
							selectedPayItems.clear()
							showPayDialog = true

						})
					}
				}
			},
			onNavigationClick = { backStack.navigateBack() },
			topBarContent = {
				when (it) {
					2 -> {
						ExposedDropdownMenuBox(
								expanded = yearExpanded,
								onExpandedChange = { it1 -> yearExpanded = it1 }) {
							var yearAnchor by remember { mutableStateOf(IntRect.Zero) }
							DesignOutlinedTextField(
									modifier = Modifier
										.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
										.padding(
												dimensionResource(R.dimen.horizontal_margin),
												dimensionResource(R.dimen.vertical_margin)
										)
										.onAnchorBoundsChanged { yearAnchor = it }
										.fillMaxWidth(),
									value = selectedYear,
									onValueChange = {},
									readOnly = true,
									singleLine = true,
									label = { Text(stringResource(R.string.year)) },
									trailingIcon = {
										ExposedDropdownMenuDefaults.TrailingIcon(
												expanded = yearExpanded
										)
									},
									colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
							)
							DesignPopupMenu(
								expanded = yearExpanded,
								onDismissRequest = { yearExpanded = false },
								anchorBounds = yearAnchor,
								items = yearItems.mapIndexed { index, option ->
									DesignMenuItem(
										text = option,
										selected = option == selectedYear,
										onClick = {
											selectedYear = option
											viewModel.fetchFeeList(yearCodes[index])
										},
									)
								},
							)
						}
					}

					3 -> {
						Row(
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.Center,
								modifier = Modifier
									.fillMaxWidth()
									.padding(
											dimensionResource(R.dimen.horizontal_margin),
											dimensionResource(R.dimen.vertical_margin)
									)
						) {
							DesignOutlinedButton(
									onClick = { showFromPicker = true },
									shape = ButtonDefaults.shape
							) {
								Text(fromDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "")
							}
							Text(" ~ ")
							DesignOutlinedButton(
									onClick = { showToPicker = true }, shape = ButtonDefaults.shape
							) {
								Text(toDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "")
							}
						}
					}
				}
			},
			onPageChange = { currentPage = it },
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			sharedKey = "Pay",
			isNestedScrollEnabled = false
	) { page ->
		val uiState by viewModel.getUiState(page).collectAsStateWithLifecycle()
		StatePage(state = uiState, onRetry = { viewModel.retryPage(page) }) {
			allSections.getOrNull(page)?.let { sections ->
				StaggerScreen(sections = sections)
			}
		}
	}

	if (showFromPicker) {
		val fromState = rememberDatePickerState(
				initialSelectedDateMillis = fromDate?.atTime(LocalTime.NOON)
					?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
		)
		DatePickerDialog(onDismissRequest = { showFromPicker = false }, confirmButton = {
			TextButton(onClick = {
				fromDate = fromState.selectedDateMillis?.let {
					Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
				}
				showFromPicker = false
				fromDate?.let { from ->
					toDate?.let { to ->
						viewModel.fetchPaymentList(
								dateTimeFormatter.format(from.atStartOfDay()),
								dateTimeFormatter.format(to.atStartOfDay())
						)
					}
				}
			}, shape = ButtonDefaults.shape) { Text(stringResource(R.string.confirm)) }
		}, dismissButton = {
			TextButton(onClick = { showFromPicker = false }, shape = ButtonDefaults.shape) {
				Text(
						stringResource(R.string.cancel)
				)
			}
		}) { DatePicker(state = fromState) }
	}

	if (showToPicker) {
		val toState = rememberDatePickerState(
				initialSelectedDateMillis = toDate?.atTime(LocalTime.NOON)
					?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
		)
		DatePickerDialog(onDismissRequest = { showToPicker = false }, confirmButton = {
			TextButton(onClick = {
				toDate = toState.selectedDateMillis?.let {
					Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
				}
				showToPicker = false
				fromDate?.let { from ->
					toDate?.let { to ->
						viewModel.fetchPaymentList(
								dateTimeFormatter.format(from.atStartOfDay()),
								dateTimeFormatter.format(to.atStartOfDay())
						)
					}
				}
			}, shape = ButtonDefaults.shape) { Text(stringResource(R.string.confirm)) }
		}, dismissButton = {
			TextButton(onClick = { showToPicker = false }, shape = ButtonDefaults.shape) {
				Text(
						stringResource(R.string.cancel)
				)
			}
		}) { DatePicker(state = toState) }
	}

	if (showPayDialog) {
		val total = selectedPayItems.sumOf {
			toPayList.getJsonObject(it)?.getFloatValue("needMoney")?.toInt() ?: 0
		}
		DesignAlertDialog(
			title = stringResource(R.string.select_pay_items),
			onDismissRequest = { showPayDialog = false },
			confirmText = stringResource(R.string.confirm),
			onConfirm = {
				showPayDialog = false
				if (selectedPayItems.isNotEmpty()) {
					val pendFees = JsonArray(
						selectedPayItems.mapNotNull { idx ->
							val item = toPayList.getJsonObject(idx) ?: return@mapNotNull null
							jsonObjectOf(
								"arrearId" to item.getString("arrearId"),
								"nowMoney" to item.getString("nowMoney"),
								"itemId" to item.getString("itemId"),
								"itemName" to item.getString("itemName"),
								"intervalId" to item.getString("intervalId"),
								"intervalName" to item.getString("intervalName"),
							)
						}
					)
					val data = jsonObjectOf(
						"allMoney" to total,
						"pendFees" to pendFees,
						"enableUseCompanyTitle" to false,
					)
					var updated = viewModel.toPayItems
					if (ticketTitle.isNotEmpty()) updated = updated.withPut("ticketTitle", ticketTitle)
					viewModel.toPayItems = updated.withPut("remark", ticketRemark)
					viewModel.check(data)
				}
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = { showPayDialog = false },
		) {
			Column(modifier = Modifier.bottomSheetVerticalScroll()) {
				toPayList.forEachIndexed { index, rawItem ->
					val item = rawItem as? JsonObject ?: return@forEachIndexed
					val itemName = item.getString("itemName")
					val needMoney = item.getString("needMoney")
					Row(
						verticalAlignment = Alignment.CenterVertically,
						modifier = Modifier
							.fillMaxWidth()
							.clip(RoundedCornerShape(dimensionResource(R.dimen.content_padding)))
							.clickable(
								interactionSource = remember { MutableInteractionSource() },
								indication = ripple(bounded = true),
							) {
								if (selectedPayItems.contains(index)) selectedPayItems.remove(index)
								else selectedPayItems.add(index)
							}
							.padding(vertical = dimensionResource(R.dimen.vertical_margin)),
					) {
						DesignCheckbox(
							checked = selectedPayItems.contains(index),
							onCheckedChange = {
								if (it) selectedPayItems.add(index)
								else selectedPayItems.remove(index)
							},
						)
						Column(modifier = Modifier.weight(1f)) {
							Text(
								itemName ?: "",
								style = MaterialTheme.typography.titleMedium,
							)
							if (!needMoney.isNullOrEmpty()) {
								Text(
									"¥$needMoney",
									style = MaterialTheme.typography.bodyMedium,
									color = MaterialTheme.colorScheme.onSurfaceVariant,
								)
							}
						}
					}
				}
				if (selectedPayItems.isNotEmpty()) {
					DesignOutlinedTextField(
						value = ticketRemark,
						onValueChange = { ticketRemark = it },
						label = { Text(stringResource(R.string.ticket_remark)) },
					labelText = stringResource(R.string.ticket_remark),
					)
					DesignOutlinedTextField(
						value = ticketTitle,
						onValueChange = { ticketTitle = it },
						label = { Text(stringResource(R.string.ticket_title)) },
					labelText = stringResource(R.string.ticket_title),
						supportingText = { Text(stringResource(R.string.ticket_title_tip)) },
					)
					Text(
						"${stringResource(R.string.total)}: ¥${"%d".format(total)}",
						color = MaterialTheme.colorScheme.primary,
						modifier = Modifier.padding(top = dimensionResource(R.dimen.vertical_margin)),
					)
				}
			}
		}
	}

	if (pendingPay.isNotEmpty()) {
		DesignAlertDialog(
			title = stringResource(R.string.pending_pay_order),
			onDismissRequest = { viewModel.clearPendingPay() },
			confirmText = stringResource(R.string.close),
			onConfirm = { viewModel.clearPendingPay() },
		) {
			Column(modifier = Modifier.bottomSheetVerticalScroll()) {
				pendingPay.forEachIndexed { index, orderNo ->
					Row(
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween,
						modifier = Modifier
							.fillMaxWidth()
							.padding(vertical = dimensionResource(R.dimen.vertical_margin)),
					) {
						Text(
							"${index + 1}. $orderNo",
							modifier = Modifier.weight(1f),
							style = MaterialTheme.typography.bodyMedium,
						)
						TextButton(onClick = {
							viewModel.openWechat("https://fee.sysu.edu.cn/gateway/cashier/order?orderno=$orderNo&scene=web")
						}, shape = ButtonDefaults.shape) {
							Text(stringResource(R.string.pay))
						}
						TextButton(onClick = {
							viewModel.cancel(orderNo)
							viewModel.clearPendingPay()
						}, shape = ButtonDefaults.shape) {
							Text(stringResource(R.string.cancel_pay))
						}
					}
				}
			}
		}
	}
}