package com.miyuyan.sysuer.api

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField

internal data class AccountDialogState(
	val initialUsername: String = "",
	val initialPassword: String = "",
	val showCaptcha: Boolean = false,
	val initialCaptcha: String = "",
	val captchaBytes: ByteArray? = null,
	val version: Int = 0,
) {
	override fun equals(other: Any?): Boolean {
		if (this === other) return true
		if (other !is AccountDialogState) return false
		return initialUsername == other.initialUsername &&
			initialPassword == other.initialPassword &&
			showCaptcha == other.showCaptcha &&
			initialCaptcha == other.initialCaptcha &&
			captchaBytes.contentEquals(other.captchaBytes) &&
			version == other.version
	}

	override fun hashCode(): Int {
		var result = initialUsername.hashCode()
		result = 31 * result + initialPassword.hashCode()
		result = 31 * result + showCaptcha.hashCode()
		result = 31 * result + initialCaptcha.hashCode()
		result = 31 * result + (captchaBytes?.contentHashCode() ?: 0)
		result = 31 * result + version
		return result
	}
}

@Composable
internal fun AccountDialog(
	state: AccountDialogState,
	onDismiss: () -> Unit,
	onRefreshCaptcha: () -> Unit,
	onConfirm: (username: String, password: String, captcha: String) -> Boolean,
) {
	var username by remember(state.version) { mutableStateOf(state.initialUsername) }
	var password by remember(state.version) { mutableStateOf(state.initialPassword) }
	var captcha by remember(state.version) { mutableStateOf(state.initialCaptcha) }
	var passwordVisible by remember(state.version) { mutableStateOf(false) }

	val captchaBitmap = remember(state.captchaBytes) {
		state.captchaBytes?.let { bytes ->
			runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
				.getOrNull()
		}
	}

	DesignAlertDialog(
			title = stringResource(R.string.privacy),
			onDismissRequest = onDismiss,
			confirmText = stringResource(android.R.string.ok),
			onConfirm = {
				if (onConfirm(username, password, captcha)) {
					onDismiss()
				}
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = onDismiss,
	) {
		Column(
				modifier = Modifier.fillMaxWidth(),
				verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			DesignOutlinedTextField(
					value = username,
					onValueChange = { username = it },
					labelText = stringResource(R.string.net_id),
					singleLine = true,
					leadingIcon = {
						Icon(
								painter = painterResource(R.drawable.account),
								contentDescription = stringResource(R.string.net_id),
						)
					},
					keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
					modifier = Modifier.fillMaxWidth(),
			)

			DesignOutlinedTextField(
					value = password,
					onValueChange = { password = it },
					labelText = stringResource(R.string.password),
					singleLine = true,
					leadingIcon = {
						Icon(
								painter = painterResource(R.drawable.password),
								contentDescription = stringResource(R.string.password),
						)
					},
					trailingIcon = {
						IconButton(onClick = { passwordVisible = !passwordVisible }) {
							Icon(
									imageVector = if (passwordVisible) {
										Icons.Rounded.VisibilityOff
									} else {
										Icons.Rounded.Visibility
									},
									contentDescription = stringResource(R.string.password),
							)
						}
					},
					isPassword = true,
					passwordVisible = passwordVisible,
					keyboardOptions = KeyboardOptions(
							keyboardType = KeyboardType.Password,
							imeAction = if (state.showCaptcha) ImeAction.Next else ImeAction.Done,
					),
					modifier = Modifier.fillMaxWidth(),
			)

			if (state.showCaptcha) {
				Row(
						modifier = Modifier.fillMaxWidth(),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.spacedBy(8.dp),
				) {
					DesignOutlinedTextField(
							value = captcha,
							onValueChange = { captcha = it },
							labelText = stringResource(R.string.captcha),
							singleLine = true,
							leadingIcon = {
								Icon(
										painter = painterResource(R.drawable.account),
										contentDescription = stringResource(R.string.captcha),
								)
							},
							keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
							modifier = Modifier.weight(1f),
					)
					Box(
							modifier = Modifier
								.width(112.dp)
								.height(40.dp)
								.clip(MaterialTheme.shapes.small)
								.background(MaterialTheme.colorScheme.surfaceContainerHigh)
								.clickable(onClick = onRefreshCaptcha),
							contentAlignment = Alignment.Center,
					) {
						if (captchaBitmap != null) {
							Image(
									bitmap = captchaBitmap,
									contentDescription = stringResource(R.string.captcha),
									contentScale = ContentScale.Fit,
									modifier = Modifier.matchParentSize(),
							)
						} else {
							Icon(
									painter = painterResource(R.drawable.down),
									contentDescription = stringResource(R.string.captcha),
							)
						}
					}
				}
			}
		}
	}
}
