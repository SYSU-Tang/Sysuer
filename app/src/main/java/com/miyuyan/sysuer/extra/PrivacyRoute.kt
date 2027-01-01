package com.miyuyan.sysuer.extra

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.ItemPreference
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.preference.PreferenceScreen
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.AccountDialog
import com.miyuyan.sysuer.api.AccountDialogState
import com.miyuyan.sysuer.api.StoredAccount
import com.miyuyan.sysuer.api.TargetHost
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignSegmentAction
import com.miyuyan.sysuer.theme.design.DesignSegmentedActionRow
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.UiState

private sealed interface AccountEditorTarget {
	data object Add : AccountEditorTarget
	data class Edit(val account: StoredAccount) : AccountEditorTarget
}

@Composable
fun PrivacyRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
	val viewModel: PrivacyViewModel = viewModel()
	val accounts by viewModel.accounts.collectAsStateWithLifecycle()
	val personData by viewModel.personData.collectAsStateWithLifecycle()
	val rainClassUserInfo by viewModel.rainClassUserInfo.collectAsStateWithLifecycle()

	var editorTarget by remember { mutableStateOf<AccountEditorTarget?>(null) }
	var dialogVersion by remember { mutableIntStateOf(0) }
	var pendingDeleteAccount by remember { mutableStateOf<StoredAccount?>(null) }
	var showRainClassQrDialog by remember { mutableStateOf(false) }

	val sysuLabel = stringResource(R.string.account_host_sysu)
	val ktpLabel = stringResource(R.string.account_host_ketangpai)
	val yktLabel = stringResource(R.string.rain_class)
	val hostLabels = remember(sysuLabel, ktpLabel, yktLabel) {
		linkedMapOf(
			TargetHost.SYSU to sysuLabel,
			TargetHost.KE_TANG_PIE to ktpLabel,
			TargetHost.YU_KE_TANG to yktLabel,
		)
	}
	val activeText = stringResource(R.string.account_status_active)
	val disabledText = stringResource(R.string.account_status_disabled)
	val inactiveText = stringResource(R.string.account_status_inactive)
	val editText = stringResource(R.string.edit)
	val activateText = stringResource(R.string.account_activate)
	val disableText = stringResource(R.string.disable)
	val enableText = stringResource(R.string.enable)
	val deleteText = stringResource(R.string.delete)

	ActivityPager(
			title = stringResource(R.string.privacy),
			expandable = true,
			onNavigationClick = { backStack.navigateBack() },
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			isNestedScrollEnabled = false,
			sharedKey = "Privacy",
			floatingActionButton = {
				ExtendedFloatingActionButton(
					onClick = {
						dialogVersion += 1
						editorTarget = AccountEditorTarget.Add
					},
					icon = {
						Icon(
							painter = painterResource(R.drawable.add),
							contentDescription = stringResource(R.string.add),
						)
					},
					text = { Text(stringResource(R.string.add)) },
				)
			},
			pageContent = {
				val visibleAccounts = remember(accounts) {
					accounts.filter { it.domain != TargetHost.YU_KE_TANG }
				}
				if (visibleAccounts.isEmpty() && personData == null && rainClassUserInfo == null) {
					StatePage(state = UiState.Empty) {}
				} else {
					PreferenceScreen(
						modifier = Modifier.fillMaxSize(),
						bottomPadding = 88.dp,
					) {
						visibleAccounts.forEach { account ->
							val hostTitle = hostLabels[account.domain] ?: account.domain
							val statusText = when {
								account.isDisabled -> disabledText
								account.isActive -> activeText
								else -> inactiveText
							}
							val usernameTitle = stringResource(
								if (account.domain == TargetHost.SYSU) R.string.net_id
								else R.string.username
							)
							PreferenceCategory(title = "$hostTitle · ${account.domain}") {
								item {
									ItemPreference(
										title = usernameTitle,
										icon = R.drawable.web,
										summary = "${account.username} · $statusText",
									) {
										viewModel.model.contextUtil.copy(usernameTitle, account.username)
										viewModel.model.toast(R.string.copy_successfully)
									}
								}
								item {
									ItemPreference(
										title = stringResource(R.string.password),
										icon = R.drawable.password,
										summary = stringResource(R.string.click_to_copy),
									) {
										viewModel.model.contextUtil.copy("password", account.password)
										viewModel.model.toast(R.string.copy_successfully)
									}
								}
								item {
									Preference(
										title = stringResource(R.string.action),
										content = {
											DesignSegmentedActionRow(
												fillMaxWidth = true,
												items = listOf(
													DesignSegmentAction(
														onClick = {
															dialogVersion += 1
															editorTarget = AccountEditorTarget.Edit(account)
														},
													) {
														Text(
															text = editText,
															style = MaterialTheme.typography.labelMedium,
															maxLines = 1,
															softWrap = false,
														)
													},
													DesignSegmentAction(
														enabled = !account.isActive,
														onClick = { viewModel.activateAccount(account) },
													) {
														Text(
															text = activateText,
															style = MaterialTheme.typography.labelMedium,
															maxLines = 1,
															softWrap = false,
														)
													},
													DesignSegmentAction(
														onClick = {
															viewModel.setAccountDisabled(
																account,
																!account.isDisabled,
															)
														},
													) {
														Text(
															text = if (account.isDisabled) enableText else disableText,
															style = MaterialTheme.typography.labelMedium,
															maxLines = 1,
															softWrap = false,
														)
													},
													DesignSegmentAction(
														onClick = { pendingDeleteAccount = account },
													) {
														Text(
															text = deleteText,
															style = MaterialTheme.typography.labelMedium,
															color = MaterialTheme.colorScheme.error,
															maxLines = 1,
															softWrap = false,
														)
													},
												),
											)
										},
									)
								}
							}
						}
						rainClassUserInfo?.let { info ->
							val noneString = stringResource(R.string.none)
							PreferenceCategory(title = "$yktLabel · ${TargetHost.YU_KE_TANG}") {
								remember(info, noneString) {
									listOf(
										Triple(R.string.name, info.getString("name", noneString), R.drawable.name),
										Triple(R.string.student_id, info.getString("school_number", noneString), R.drawable.id),
										Triple(R.string.university, info.getString("school", noneString), R.drawable.card),
										Triple(R.string.phone, info.getString("phone_number", noneString), R.drawable.phone),
										Triple(R.string.email, info.getString("email", noneString), R.drawable.email),
									)
								}.forEach { [titleRes, valueStr, iconRes] ->
									val titleStr = stringResource(titleRes)
									item {
										ItemPreference(
											title = titleStr,
											icon = iconRes,
											summary = if (titleRes == R.string.name) "$valueStr · $activeText" else valueStr,
										) {
											viewModel.model.contextUtil.copy(titleStr, valueStr)
											viewModel.model.toast(R.string.copy_successfully)
										}
									}
								}
								item {
									Preference(
										title = stringResource(R.string.action),
										content = {
											DesignSegmentedActionRow(
												fillMaxWidth = true,
												items = listOf(
													DesignSegmentAction(
														onClick = {
															dialogVersion += 1
															showRainClassQrDialog = true
														},
													) {
														Text(
															text = stringResource(R.string.rain_class_rescan_qr),
															style = MaterialTheme.typography.labelMedium,
															maxLines = 1,
															softWrap = false,
														)
													},
													DesignSegmentAction(
														onClick = { viewModel.logoutRainClass() },
													) {
														Text(
															text = stringResource(R.string.ktp_logout),
															style = MaterialTheme.typography.labelMedium,
															color = MaterialTheme.colorScheme.error,
															maxLines = 1,
															softWrap = false,
														)
													},
												),
											)
										},
									)
								}
							}
						}
						personData?.let { data ->
							PreferenceCategory(title = stringResource(R.string.account_info)) {
								remember {
									listOf(
										Triple(R.string.name, "userName", R.drawable.name),
										Triple(R.string.student_id, "userCode", R.drawable.id),
										Triple(R.string.id_type, "idTypeStr", R.drawable.card),
										Triple(R.string.id_num, "idNum", R.drawable.account),
										Triple(R.string.phone, "tele", R.drawable.phone),
										Triple(R.string.email, "email", R.drawable.email),
									)
								}.forEach { [titleRes, apiKey, iconRes] ->
									val titleStr = stringResource(titleRes)
									val valueStr = data.getString(apiKey, "")
									item {
										ItemPreference(
											title = titleStr,
											icon = iconRes,
											summary = valueStr,
										) {
											viewModel.model.contextUtil.copy(titleStr, valueStr)
											viewModel.model.toast(R.string.copy_successfully)
										}
									}
								}
							}
						}
					}
				}
			},
	)

	if (showRainClassQrDialog) {
		AccountDialog(
			state = AccountDialogState(version = dialogVersion),
			title = yktLabel,
			initialHost = TargetHost.YU_KE_TANG,
			hostOptions = emptyList(),
			onDismiss = { showRainClassQrDialog = false },
			onRefreshCaptcha = {},
			onConfirm = { _, _, _ -> false },
			onQrLoginSuccess = {
				viewModel.fetchRainClassUserInfo()
				showRainClassQrDialog = false
			},
		)
	}

	editorTarget?.let { target ->
		val editing = (target as? AccountEditorTarget.Edit)?.account
		val options = remember(hostLabels, editing) {
			buildList {
				hostLabels.forEach { (host, label) ->
					if (editing == null || host != TargetHost.YU_KE_TANG) add(host to label)
				}
				if (editing != null && editing.domain !in hostLabels) {
					add(editing.domain to editing.domain)
				}
			}
		}
		AccountDialog(
			state = AccountDialogState(
				initialUsername = editing?.username.orEmpty(),
				initialPassword = editing?.password.orEmpty(),
				version = dialogVersion,
			),
			title = stringResource(
				if (editing == null) R.string.account_add else R.string.account_edit
			),
			initialHost = editing?.domain ?: TargetHost.SYSU,
			hostOptions = options,
			onDismiss = { editorTarget = null },
			onRefreshCaptcha = {},
			onConfirm = { _, _, _ -> false },
			onConfirmWithHost = { host, username, password, _ ->
				if (username.isEmpty() || password.isEmpty()) {
					viewModel.model.toast(R.string.username_password_warning)
					false
				} else {
					viewModel.saveAccount(editing, host, username, password)
					true
				}
			},
			onQrLoginSuccess = {
				viewModel.fetchRainClassUserInfo()
				editorTarget = null
			},
		)
	}

	pendingDeleteAccount?.let { target ->
		DesignAlertDialog(
			title = stringResource(R.string.delete),
			onDismissRequest = { pendingDeleteAccount = null },
			confirmText = stringResource(R.string.delete),
			onConfirm = {
				viewModel.deleteAccount(target)
				pendingDeleteAccount = null
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = { pendingDeleteAccount = null },
		) {
			Text(
				text = stringResource(R.string.account_delete_confirm) +
					"\n${hostLabels[target.domain] ?: target.domain} · ${target.username}",
			)
		}
	}
}