package com.miyuyan.sysuer.academic

import android.content.ClipData
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.miyuyan.sysuer.theme.design.DesignMenuItem
import androidx.compose.ui.unit.IntRect
import com.miyuyan.sysuer.theme.design.DesignPopupMenu
import com.miyuyan.sysuer.theme.design.onAnchorBoundsChanged
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.ImageViewerDialog
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.StatePage
import kotlinx.coroutines.launch

/**
 * 校历：从教务部官网抓取校历图片并按学年学期分页展示，点击图片在浏览器打开，
 * 长按弹出保存到相册、复制链接与分享菜单。
 */
@Composable
fun SchoolCalendarRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: SchoolCalendarViewModel = viewModel()
	val activity = LocalActivity.current
	val sections by viewModel.sections.collectAsStateWithLifecycle()
	val uiState by viewModel.uiState.collectAsStateWithLifecycle()
	val snackbarHostState = remember { SnackbarHostState() }
	val clipboard = LocalClipboard.current
	val scope = rememberCoroutineScope()

	LaunchedEffect(Unit) {
		viewModel.snackbarMessage.collect {
			snackbarHostState.showSnackbar(it)
		}
	}

	val copySuccessfully = stringResource(R.string.copy_successfully)
	// 点击图片打开全屏查看器;长按仍保留保存/复制链接/分享菜单
	var previewUrl by remember { mutableStateOf<String?>(null) }
	ActivityPager(
			title = stringResource(R.string.calendar),
			snackbar = snackbarHostState,
			tabs = sections.map { MenuItem(it.title) },
			isNestedScrollEnabled = false,
			onNavigationClick = { backStack.navigateBack(activity) },
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			sharedKey = "SchoolCalendar",
	) { page ->
		StatePage(state = uiState) {
			val section = sections.getOrNull(page) ?: return@StatePage
			val listState = rememberLazyListState()
			DesignFastScrollBarBox(
				state = listState,
				modifier = Modifier.fillMaxSize(),
			) { scrollBarModifier ->
				LazyColumn(
						state = listState,
						modifier = Modifier
							.fillMaxSize()
							.then(scrollBarModifier),
						contentPadding = PaddingValues(dimensionResource(R.dimen.content_padding)),
						verticalArrangement = Arrangement.spacedBy(
								dimensionResource(R.dimen.vertical_padding)
						),
				) {
					items(section.images) { url ->
						CalendarImage(
								url = url,
								onClick = { previewUrl = url },
								onSave = { viewModel.saveImage(url) },
								onShare = { viewModel.shareImage(url) },
								onCopy = {
									scope.launch {
										clipboard.setClipEntry(
												ClipData.newPlainText("link", url).toClipEntry()
										)
										snackbarHostState.showSnackbar(
												copySuccessfully
										)
									}
								},
						)
					}
				}
			}
		}
	}
	
	previewUrl?.let { url ->
		ImageViewerDialog(
				model = url,
				fileName = url.substringAfterLast('/').takeIf { it.isNotEmpty() },
				contentDescription = stringResource(R.string.calendar),
				onDismiss = { previewUrl = null },
				onOpenAs = { viewModel.openAsImage(url) },
				onShare = { viewModel.shareImage(url) },
				onSave = { viewModel.saveImage(url) },
		)
	}
}

@Composable
private fun CalendarImage(
	url: String,
	onClick: () -> Unit,
	onSave: () -> Unit,
	onCopy: () -> Unit,
	onShare: () -> Unit,
) {
	var menuExpanded by remember { mutableStateOf(false) }
	var menuAnchor by remember { mutableStateOf(IntRect.Zero) }
	Box(modifier = Modifier.onAnchorBoundsChanged { menuAnchor = it }) {
		AsyncImage(
				model = url,
				contentDescription = null,
				contentScale = ContentScale.FillWidth,
				modifier = Modifier
					.fillMaxWidth()
					.combinedClickable(
							onClick = onClick,
							onLongClick = { menuExpanded = true },
					),
		)
		DesignPopupMenu(
			expanded = menuExpanded,
			onDismissRequest = { menuExpanded = false },
			anchorBounds = menuAnchor,
			items = listOf(
				DesignMenuItem(text = stringResource(R.string.save), onClick = onSave),
				DesignMenuItem(text = stringResource(R.string.copy_link), onClick = onCopy),
				DesignMenuItem(text = stringResource(R.string.share), onClick = onShare),
			),
		)
	}
}
