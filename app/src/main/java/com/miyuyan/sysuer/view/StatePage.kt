package com.miyuyan.sysuer.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.view.UiState.Empty
import com.miyuyan.sysuer.view.UiState.Error
import com.miyuyan.sysuer.view.UiState.LoadMore
import com.miyuyan.sysuer.view.UiState.Loading
import com.miyuyan.sysuer.theme.design.DesignOutlinedButton

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatePage(
	modifier: Modifier = Modifier,
	state: UiState? = null,
	emptyWarning: String = stringResource(R.string.no_data_available),
	onRetry: (() -> Unit)? = null,
	// 覆盖模式：content 始终参与布局，状态视图叠加在其上，
	// 适用于课表这类需要保持自身网格布局、加载时不塌陷的页面
	overlay: Boolean = false,
	content: @Composable () -> Unit = {}
) {
	Box(modifier = modifier.fillMaxSize()) {
		val modifier = Modifier
			.align(Alignment.Center)
			.verticalScroll(rememberScrollState())
			.nestedScroll(rememberNestedScrollInteropConnection())
		if (overlay) {
			content()
			when (state) {
				Loading -> LoadingView()
				Empty -> EmptyView(text = emptyWarning)
				Error -> ErrorView(onRetry = onRetry)
				else -> {}
			}
		} else when (state) {
			Loading -> LoadingView(modifier = modifier)
			Empty -> EmptyView(modifier = modifier, text = emptyWarning)
			Error -> ErrorView(
					modifier = modifier, onRetry = onRetry
			)
			// Content 与 LoadMore 共用同一组合槽位：content 位置不变，
			// 其内部 remember 的滚动状态在加载更多时得以保留（换槽位会整树重建、滚回顶部）
			else -> {
				Box(modifier = Modifier.fillMaxSize()) {
					content()
					if (state == LoadMore) {
						LoadingIndicator(modifier = Modifier.align(Alignment.BottomCenter))
					}
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingView(modifier: Modifier = Modifier) {
	Column(
			modifier = modifier.fillMaxSize(),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center
	) {
		LoadingIndicator()
		Text(
				text = stringResource(R.string.loading),
				modifier = Modifier.padding(vertical = dimensionResource(R.dimen.vertical_margin)),
				style = MaterialTheme.typography.displaySmall
		)
	}
}

@Composable
private fun EmptyView(
	modifier: Modifier = Modifier, text: String = stringResource(R.string.no_data_available)
) {
	Column(
			modifier = modifier.fillMaxSize(),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center
	) {
		Image(
				painter = painterResource(R.drawable.duck),
				contentDescription = null,
				modifier = Modifier.size(100.dp)
		)
		Text(
				text = text, style = MaterialTheme.typography.displaySmall
		)
	}
}

@Composable
private fun ErrorView(
	modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null
) {
	Column(
			modifier = modifier.fillMaxSize(),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.Center
	) {
		Image(
				painter = painterResource(R.drawable.info),
				contentDescription = null,
				modifier = Modifier
					.size(80.dp)
					.padding(10.dp),
				colorFilter = ColorFilter.tint(
						MaterialTheme.colorScheme.error
				)
		)
		Text(
				text = stringResource(R.string.load_failed),
				style = MaterialTheme.typography.displaySmall
		)
		onRetry?.let {
			DesignOutlinedButton(
					onClick = it, shapes = ButtonDefaults.shapes()
			) {
				Text(stringResource(R.string.retry))
			}
		}
	}
}