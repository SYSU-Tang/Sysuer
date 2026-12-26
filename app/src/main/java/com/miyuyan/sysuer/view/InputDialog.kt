package com.miyuyan.sysuer.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField

@Composable fun EditDialog(
	title: String,
	value: String,
	inputType: KeyboardType = KeyboardType.Unspecified,
	onCancel: () -> Unit,
	onConfirm: (String) -> Unit,
	showClear: Boolean = false,
	onClear: (() -> Unit)? = null,
                                                                  ) {
	var tempValue by remember { mutableStateOf(value) }
	DesignAlertDialog(
		title = title,
		onDismissRequest = onCancel,
		confirmText = stringResource(R.string.confirm),
		onConfirm = { onConfirm(tempValue) },
		dismissText = stringResource(R.string.cancel),
		onDismiss = onCancel,
		neutralText = if (showClear && onClear != null) stringResource(R.string.clear) else null,
		onNeutral = if (showClear && onClear != null) { { onClear() } } else null,
	) {
		DesignOutlinedTextField(
			value = tempValue,
			onValueChange = { tempValue = it },
			label = { Text(title) },
			labelText = title,
			singleLine = true,
			keyboardOptions = KeyboardOptions(keyboardType = inputType),
		)
	}
}