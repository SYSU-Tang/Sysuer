package com.miyuyan.sysuer.view

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import kotlin.math.abs
import coil.compose.AsyncImage
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.theme.design.DesignFloatingToolbar

/**
 * 全屏图片查看弹窗。
 *
 * 手势:
 * - 双指缩放(0.25x–8x) + 双指自由旋转 + 任意缩放比例下自由拖拽平移
 * - 双击在默认姿态(1x、未旋转、未位移)下放大至 2.5x，其他姿态下复位
 * - 默认姿态下单点图片/背景关闭弹窗(移动/缩放/旋转后单点不关闭，避免误触)
 *
 * 底部提供「打开为 / 分享 / 保存到」三个操作,统一使用 [DesignFloatingToolbar] 随主题切换。
 *
 * @param model       Coil 可加载的模型(本地 [java.io.File]、Uri、路径等)
 * @param fileName    顶部展示的文件名,可为 null
 * @param onDismiss   关闭回调
 * @param onOpenAs    「打开为」回调
 * @param onShare     「分享」回调
 * @param onSave      「保存到」回调
 */
@Composable
fun ImageViewerDialog(
	model: Any?,
	fileName: String? = null,
	contentDescription: String? = null,
	onDismiss: () -> Unit,
	onOpenAs: () -> Unit,
	onShare: () -> Unit,
	onSave: () -> Unit,
) {
	val openAsLabel = stringResource(R.string.open_as)
	val shareLabel = stringResource(R.string.share)
	val saveToLabel = stringResource(R.string.save_to)
	val toolbarActions = listOf(
		MenuItem(
			title = openAsLabel,
			iconVector = Icons.AutoMirrored.Rounded.OpenInNew,
			onClick = onOpenAs,
		),
		MenuItem(
			title = shareLabel,
			iconVector = Icons.Rounded.Share,
			onClick = onShare,
		),
		MenuItem(
			title = saveToLabel,
			iconVector = Icons.Rounded.Download,
			onClick = onSave,
		),
	)

	Dialog(
			onDismissRequest = onDismiss,
			properties = DialogProperties(usePlatformDefaultWidth = false),
	) {
		// 切换图片时重置姿态
		key(model) {
			var scale by remember { mutableFloatStateOf(1f) }
			var rotation by remember { mutableFloatStateOf(0f) }
			var offset by remember { mutableStateOf(Offset.Zero) }

			fun isDefaultPose(): Boolean =
				abs(scale - 1f) < 0.01f && abs(rotation) < 0.5f && offset.getDistance() < 1f

			fun reset() {
				scale = 1f
				rotation = 0f
				offset = Offset.Zero
			}

			Box(
					modifier = Modifier
						.fillMaxSize()
						.background(MaterialTheme.colorScheme.surface)
						.pointerInput(Unit) {
							detectTransformGestures(panZoomLock = false) { _, pan, zoom, rotationDelta ->
								scale = (scale * zoom).coerceIn(0.25f, 8f)
								rotation += rotationDelta
								offset += pan
							}
						}
						.pointerInput(Unit) {
							detectTapGestures(
									onTap = {
										// 仅默认姿态下允许单点关闭，移动/缩放/旋转后避免误触
										if (isDefaultPose()) onDismiss()
									},
									onDoubleTap = {
										if (!isDefaultPose()) reset() else scale = 2.5f
									},
							)
						},
			) {
				AsyncImage(
						model = model,
						contentDescription = contentDescription ?: fileName,
						modifier = Modifier
							.fillMaxSize()
							.graphicsLayer {
								scaleX = scale
								scaleY = scale
								rotationZ = rotation
								translationX = offset.x
								translationY = offset.y
							},
						contentScale = ContentScale.Fit,
				)

				Row(
						modifier = Modifier
							.align(Alignment.TopCenter)
							.fillMaxWidth()
							.statusBarsPadding()
							.padding(horizontal = 12.dp, vertical = 8.dp),
						verticalAlignment = Alignment.CenterVertically,
				) {
					Text(
							text = fileName.orEmpty(),
							color = MaterialTheme.colorScheme.onSurface,
							style = MaterialTheme.typography.titleSmall,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis,
							modifier = Modifier.weight(1f),
					)
					IconButton(onClick = onDismiss) {
						Icon(
								Icons.Rounded.Close,
								contentDescription = stringResource(R.string.close),
								tint = MaterialTheme.colorScheme.onSurface,
						)
					}
				}

				DesignFloatingToolbar(
					actions = toolbarActions,
					modifier = Modifier
						.align(Alignment.BottomCenter)
						.navigationBarsPadding()
						.padding(horizontal = 16.dp, vertical = 16.dp)
						.zIndex(1f),
				)
			}
		}
	}
}