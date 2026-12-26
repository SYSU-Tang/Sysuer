package com.miyuyan.sysuer.life

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import com.miyuyan.sysuer.theme.design.DesignMenuItem
import androidx.compose.ui.unit.IntRect
import com.miyuyan.sysuer.theme.design.DesignPopupMenu
import com.miyuyan.sysuer.theme.design.onAnchorBoundsChanged
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.SnackbarResult.Dismissed
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.SysuerTheme
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.KeyValueRow
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.StaggerScreen
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton

@Composable
fun NetPayRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: NetPayViewModel = viewModel()
	val activity = LocalActivity.current
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
	val snackbarActionLabel by viewModel.snackbarActionLabel.collectAsStateWithLifecycle()
	val snackbarAction by viewModel.snackbarAction.collectAsStateWithLifecycle()
	val snackbar = remember { SnackbarHostState() }
	LaunchedEffect(
			snackbarMessage
	) {
		if (!snackbarMessage.isNullOrEmpty()) {
			when (snackbar.showSnackbar(
					snackbarMessage ?: "", snackbarActionLabel, true
			)) {
				ActionPerformed -> snackbarAction?.let { it() }
				Dismissed -> {
					viewModel.clearSnackbar()
				}
			}
		}
	}
	SysuerTheme {
		ActivityPager(
				snackbar = snackbar,
				onNavigationClick = { backStack.navigateBack(activity) },
				title = stringResource(R.string.net_manager),
				navs = listOf(
						MenuItem(
								stringResource(R.string.order),
								iconVector = Icons.Rounded.AttachMoney
						),
						MenuItem(stringResource(R.string.status), iconVector = Icons.Rounded.Web),
				),
				isNestedScrollEnabled = false,
				sharedTransitionScope = sharedTransitionScope,
				animatedVisibilityScope = animatedVisibilityScope,
				sharedKey = "NetPay"
		) {
			StatePage(state = if (it == 0) uiState else null) {
				StaggerScreen(
						sections = when (it) {
							0 -> viewModel.orderSections
							1 -> viewModel.statusSections
							else -> viewModel.orderSections
						}
				)
			}
		}
		NetPayDialog(viewModel)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetPayDialog(viewModel: NetPayViewModel) {
	val sheetState = rememberBottomSheetState(SheetValue.Expanded)

	val showPayDialog by viewModel.showPayDialog.collectAsStateWithLifecycle()
	val serviceName by viewModel.serviceName.collectAsStateWithLifecycle()
	val oldDateStr by viewModel.oldDateStr.collectAsStateWithLifecycle()
	val timeIndex by viewModel.timeIndex.collectAsStateWithLifecycle()
	val newOutDateStr by viewModel.newOutDateStr.collectAsStateWithLifecycle()
	val fee by viewModel.fee.collectAsStateWithLifecycle()

	if (showPayDialog) {
		DesignBottomSheet(
				onDismissRequest = { viewModel.closePayDialog() },
				sheetState = sheetState,
				dragHandle = { BottomSheetDefaults.DragHandle() },
		) {
			Column(
					modifier = Modifier.fillMaxWidth()
			) {
				KeyValueRow(RowData(stringResource(R.string.service), serviceName))
				KeyValueRow(
						RowData(
								stringResource(R.string.old_out_date), oldDateStr
						)
				)
				if (timeIndex >= 0) {
					KeyValueRow(
							RowData(
									stringResource(R.string.new_out_date), newOutDateStr
							)
					)
					KeyValueRow(RowData(stringResource(R.string.fee), "¥$fee"))
				}
				TimeDropdown(
						selectedIndex = timeIndex,
						options = viewModel.timeOptions,
						onSelect = { viewModel.selectTime(it) },
				)
				DesignFilledTonalButton(
						onClick = { viewModel.submitOrder() },
						enabled = timeIndex >= 0,
						shapes = ButtonDefaults.shapes(),
						modifier = Modifier
							.fillMaxWidth()
							.padding(
									dimensionResource(R.dimen.horizontal_padding),
									dimensionResource(R.dimen.vertical_padding)
							),
				) {
					Text(stringResource(R.string.submit))
				}
			}
		}
	}
}

@Composable
private fun TimeDropdown(
	selectedIndex: Int,
	options: List<String>,
	onSelect: (Int) -> Unit,
) {
	var expanded by remember { mutableStateOf(false) }
	var anchorBounds by remember { mutableStateOf(IntRect.Zero) }
	val selectedText =
		if (selectedIndex >= 0 && selectedIndex < options.size) options[selectedIndex]
		else stringResource(R.string.click_to_select)

	Column {
		Row(
				modifier = Modifier
					.fillMaxWidth()
					.onAnchorBoundsChanged { anchorBounds = it }
					.clickable { expanded = true }
					.padding(
							dimensionResource(R.dimen.horizontal_padding),
							dimensionResource(R.dimen.vertical_padding)
					),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically,
		) {
			Text(
					text = stringResource(R.string.time),
					style = MaterialTheme.typography.titleMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
			Row(verticalAlignment = Alignment.CenterVertically) {
				Text(
						text = selectedText,
						style = MaterialTheme.typography.bodyLarge,
						fontWeight = FontWeight.Medium,
						color = if (selectedIndex >= 0) MaterialTheme.colorScheme.primary
						else MaterialTheme.colorScheme.onSurfaceVariant,
				)
				Spacer(Modifier.width(dimensionResource(R.dimen.icon_text_gap)))
				Icon(
						imageVector = if (expanded) Icons.Default.KeyboardArrowUp
						else Icons.Default.KeyboardArrowDown,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onSurfaceVariant,
				)
			}
		}
		Box(modifier = Modifier.align(Alignment.End)) {
			DesignPopupMenu(
				expanded = expanded,
				onDismissRequest = { expanded = false },
				anchorBounds = anchorBounds,
				items = options.mapIndexed { index, option ->
					DesignMenuItem(
						text = option,
						selected = index == selectedIndex,
						onClick = { onSelect(index) },
					)
				},
			)
		}
	}
}