package com.miyuyan.sysuer.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.LocalUiStyle
import com.miyuyan.sysuer.theme.UiStyle
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignTextButton
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll

/**
 * 网格菜单弹窗：底部弹层内以 [columns] 列网格排布 [MenuItem]，按钮铺满所在网格。
 * [orientation] 控制图标与文字的方向：[RowOrientation.Vertical] 时图标在上、文字在下，
 * [RowOrientation.Horizontal] 时图标在左、文字在右。
 * 采用非懒加载的 Column + Row 排布，避免在自带滚动的底部弹层（如 COUI BottomSheet）中触发嵌套滚动崩溃。
 * 是 View 版 [GridMenuDialog] 的 Compose 替代品。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridDialog(
	onDismissRequest: () -> Unit,
	items: List<MenuItem>,
	modifier: Modifier = Modifier,
	columns: Int = 4,
	orientation: RowOrientation = RowOrientation.Vertical,
) {
	val safeColumns = columns.coerceAtLeast(1)
	val uiStyle = LocalUiStyle.current
	// Miuix 的 WindowBottomSheet 自带 insideMargin，避免叠加双层水平边距导致文字过挤
	val horizontalPadding = if (uiStyle == UiStyle.MIUIX) 4.dp else dimensionResource(R.dimen.horizontal_margin)
	val hGap = 4.dp
	val vGap = dimensionResource(R.dimen.vertical_padding)
	val itemContentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
	DesignBottomSheet(onDismissRequest = onDismissRequest) {
		Column(
			modifier = modifier
				.fillMaxWidth()
				.bottomSheetVerticalScroll()
				.padding(
					horizontal = horizontalPadding,
					vertical = dimensionResource(R.dimen.vertical_margin),
				),
			verticalArrangement = Arrangement.spacedBy(vGap),
		) {
			items.chunked(safeColumns).forEach { rowItems ->
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.height(IntrinsicSize.Max),
					horizontalArrangement = Arrangement.spacedBy(hGap),
				) {
					rowItems.forEach { item ->
						when (orientation) {
							RowOrientation.Vertical -> DesignTextButton(
								onClick = item.onClick,
								enabled = item.enabled,
								shapes = ButtonDefaults.shapes(),
								contentPadding = itemContentPadding,
								modifier = Modifier
									.weight(1f)
									.fillMaxHeight(),
							) {
								Column(
									modifier = Modifier.fillMaxWidth(),
									horizontalAlignment = Alignment.CenterHorizontally,
									verticalArrangement = Arrangement.Center,
								) {
									item.icon?.invoke()
									Spacer(modifier = Modifier.height(ButtonDefaults.IconSpacing))
									Text(
										text = item.title ?: "",
										style = MaterialTheme.typography.labelMedium,
										textAlign = TextAlign.Center,
										maxLines = 2,
										overflow = TextOverflow.Ellipsis,
									)
								}
							}

							else -> DesignTextButton(
								onClick = item.onClick,
								enabled = item.enabled,
								shapes = ButtonDefaults.shapes(),
								contentPadding = itemContentPadding,
								modifier = Modifier
									.weight(1f)
									.fillMaxHeight(),
							) {
								item.icon?.invoke()
								Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
								Text(
									text = item.title ?: "",
									style = MaterialTheme.typography.labelMedium,
									textAlign = TextAlign.Start,
									maxLines = 2,
									overflow = TextOverflow.Ellipsis,
								)
							}
						}
					}
					repeat(safeColumns - rowItems.size) {
						Spacer(modifier = Modifier.weight(1f))
					}
				}
			}
		}
	}
}
