package com.miyuyan.sysuer.ketangpai

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignExtendedFloatingActionButton
import com.miyuyan.sysuer.theme.design.DesignSearchBar
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.MenuItem
import com.miyuyan.sysuer.view.UiState
import com.miyuyan.sysuer.view.WarningCard

/**
 * 课堂派主界面（界面结构对标 [com.miyuyan.sysuer.rainClass.RainClassRoute]）：
 * - 课程：卡片网格 + 搜索 + 加课码加入课程
 * - 待办：待办任务 / 消息通知 子页签
 * - 我的：账号密码登录（自动带出个人信息页已存课堂派账户） / 网页登录 / 个人信息与退出
 */
@Composable
fun KetangpaiRoute(
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val activity = LocalActivity.current
	val context = LocalContext.current
	val isLoginRequired by viewModel.isLoginRequired.collectAsStateWithLifecycle()
	var searchQuery by remember { mutableStateOf("") }
	var showJoinDialog by remember { mutableStateOf(false) }
	var todoSubTab by remember { mutableIntStateOf(0) }
	val pagerState = rememberPagerState(0, pageCount = { 3 })
	val lifecycleOwner = LocalLifecycleOwner.current

	DisposableEffect(lifecycleOwner, viewModel) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) {
				viewModel.syncTokenFromWebView()
			}
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
	}

	LaunchedEffect(Unit) {
		if (viewModel.courseUiState.value == UiState.Unstarted || viewModel.courseUiState.value == UiState.Error) {
			viewModel.getCourseList()
		}
		if (viewModel.todoUiState.value == UiState.Unstarted || viewModel.todoUiState.value == UiState.Error) {
			viewModel.getTodoList()
		}
		if (viewModel.messageUiState.value == UiState.Unstarted || viewModel.messageUiState.value == UiState.Error) {
			viewModel.getMessageList()
		}
		if (viewModel.userUiState.value == UiState.Unstarted || viewModel.userUiState.value == UiState.Error) {
			viewModel.getUserInfo()
		}
		viewModel.getUnreadCount()
	}

	LaunchedEffect(viewModel) {
		viewModel.toastEvent.collect { msg ->
			ContextUtil.getInstance(context).toast(msg)
		}
	}

	LaunchedEffect(viewModel) {
		viewModel.loginRequired.collect {
			pagerState.animateScrollToPage(2)
		}
	}

	LaunchedEffect(viewModel) {
		var previouslyRequired = viewModel.isLoginRequired.value
		viewModel.isLoginRequired.collect { required ->
			if (previouslyRequired && !required) {
				viewModel.getCourseList(force = true)
				viewModel.getTodoList()
				viewModel.getMessageList()
				viewModel.getUnreadCount()
			}
			previouslyRequired = required
		}
	}

	ActivityPager(
		pagerState = pagerState,
		title = stringResource(R.string.account_host_ketangpai),
		navs = listOf(
			MenuItem(
				stringResource(R.string.course),
				iconVector = Icons.AutoMirrored.Rounded.MenuBook,
			),
			MenuItem(
				stringResource(R.string.todo),
				iconVector = Icons.AutoMirrored.Rounded.Assignment,
			),
			MenuItem(
				stringResource(R.string.account),
				iconVector = Icons.Rounded.AccountCircle,
			),
		),
		isTopBarContentFixed = true,
		sharedKey = "Ketangpai",
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		onNavigationClick = { backStack.navigateBack(activity) },
		floatingActionButton = { page ->
			if (page == 0 && !isLoginRequired) {
				DesignExtendedFloatingActionButton(
					onClick = { showJoinDialog = true },
					icon = {
						Icon(
							painter = painterResource(R.drawable.add),
							contentDescription = stringResource(R.string.ktp_join_course),
						)
					},
					text = { Text(stringResource(R.string.ktp_join_course)) },
				)
			}
		},
		topBarContent = { page ->
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(
						dimensionResource(R.dimen.horizontal_padding),
						dimensionResource(R.dimen.vertical_padding),
					),
				verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin)),
			) {
				WarningCard()
				when (page) {
					0 -> DesignSearchBar(
						query = searchQuery,
						onQueryChange = { searchQuery = it },
						placeholder = stringResource(R.string.search_course),
					)
					1 -> KetangpaiTodoSubTabs(
						selectedTab = todoSubTab,
						onTabSelected = { todoSubTab = it },
					)
				}
			}
		},
		pageContent = { page ->
			when (page) {
				0 -> KetangpaiCourseScreen(
					backStack = backStack,
					searchQuery = searchQuery,
					sharedTransitionScope = sharedTransitionScope,
					animatedVisibilityScope = animatedVisibilityScope,
				)
				1 -> KetangpaiTodoScreen(backStack = backStack, subTab = todoSubTab)
				2 -> KetangpaiAccountScreen(backStack = backStack)
			}
		},
	)

	if (showJoinDialog) {
		KetangpaiJoinCourseDialog(
			onDismiss = { showJoinDialog = false },
			onConfirm = { code ->
				viewModel.joinCourseByCode(code)
				showJoinDialog = false
			},
		)
	}
}
