package com.miyuyan.sysuer.ketangpai

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.formatTimestamp
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getCourseSubtitle
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getTermColor
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getTimestampField
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.normalizeUrl
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.KetangpaiDetail
import com.miyuyan.sysuer.nav.KetangpaiHomework
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignButton
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DesignChipGroup
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignFilterChip
import com.miyuyan.sysuer.theme.design.DesignOutlinedButton
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField
import com.miyuyan.sysuer.theme.design.DesignPullToRefresh
import com.miyuyan.sysuer.theme.design.DesignTextButton
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.view.RowData
import com.miyuyan.sysuer.view.SectionCard
import com.miyuyan.sysuer.view.SectionData
import com.miyuyan.sysuer.view.StatePage
import com.miyuyan.sysuer.view.UiState

@Composable
fun KetangpaiCourseScreen(
	backStack: MutableList<NavKey>,
	searchQuery: String = "",
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val courseList by viewModel.courseList.collectAsStateWithLifecycle()
	val courseUiState by viewModel.courseUiState.collectAsStateWithLifecycle()
	val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()

	val filteredList = remember(searchQuery, courseList) {
		if (searchQuery.isBlank()) courseList
		else courseList.filter { item ->
			val name = item.getString("coursename").orEmpty()
			val teacher = item.getString("username").orEmpty()
			val className = item.getString("classname").orEmpty()
			name.contains(searchQuery, ignoreCase = true) ||
				teacher.contains(searchQuery, ignoreCase = true) ||
				className.contains(searchQuery, ignoreCase = true)
		}
	}

	DesignPullToRefresh(
		isRefreshing = isRefreshing,
		onRefresh = { viewModel.getCourseList(force = true) },
		modifier = Modifier.fillMaxSize(),
	) {
		StatePage(
			state = courseUiState,
			onRetry = { viewModel.getCourseList(force = true) },
		) {
			val gridState = rememberLazyGridState()
			val bottomOverlay = LocalBottomOverlayPadding.current
			DesignFastScrollBarBox(
				state = gridState,
				trackPadding = PaddingValues(bottom = bottomOverlay),
				modifier = Modifier.fillMaxSize(),
			) { scrollBarModifier ->
				LazyVerticalGrid(
					state = gridState,
					columns = GridCells.Adaptive(minSize = 340.dp),
					modifier = Modifier
						.fillMaxSize()
						.then(scrollBarModifier),
					contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomOverlay),
					horizontalArrangement = Arrangement.spacedBy(16.dp),
					verticalArrangement = Arrangement.spacedBy(16.dp),
				) {
					items(filteredList.size) { index ->
						val item = filteredList[index]
						val courseId = item.getString("id") ?: item.getString("courseid").orEmpty()
						val courseName = item.getString("coursename") ?: stringResource(R.string.rain_class_unknown_course)
						val className = item.getString("classname").orEmpty()
						val teacher = item.getString("username") ?: stringResource(R.string.rain_class_unknown_teacher)
						val subtitle = getCourseSubtitle(item)
						val termColor = getTermColor(subtitle)
						val code = item.getString("code").orEmpty()
						val avatar = normalizeUrl(item.getString("avatar"))
						val studentCount = item.getInteger("total") ?: item.getInteger("studentcount")

						DesignCard(
							modifier = Modifier
								.fillMaxWidth()
								.then(
									if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null) {
										with(sharedTransitionScope) {
											Modifier.sharedBounds(
												sharedContentState = rememberSharedContentState(
													key = "KetangpaiDetail_$courseId",
												),
												animatedVisibilityScope = animatedVisibilityScope,
											)
										}
									} else Modifier,
								)
								.clickable(enabled = courseId.isNotBlank()) {
									backStack.add(KetangpaiDetail(courseId))
								},
							colors = CardDefaults.cardColors(
								containerColor = termColor,
								contentColor = Color.White,
							),
						) {
							ListItem(
								leadingContent = {
									AsyncImage(
										model = avatar,
										contentDescription = stringResource(R.string.rain_class_teacher_avatar),
										modifier = Modifier
											.size(40.dp)
											.clip(CircleShape),
										contentScale = ContentScale.Crop,
									)
								},
								overlineContent = if (subtitle.isNotBlank() || className.isNotBlank()) {
									{
										Text(
											text = listOf(subtitle, className)
												.filter { it.isNotBlank() }
												.joinToString(" · "),
											style = MaterialTheme.typography.labelSmall,
											maxLines = 1,
											overflow = TextOverflow.Ellipsis,
										)
									}
								} else null,
								supportingContent = {
									SelectionContainer {
										val meta = buildList {
											add(teacher)
											if (code.isNotBlank()) add("${stringResource(R.string.ktp_course_code)}: $code")
											if (studentCount != null && studentCount > 0) {
												add(stringResource(R.string.ktp_student_count, studentCount))
											}
										}.joinToString(" | ")
										Text(text = meta)
									}
								},
								colors = ListItemDefaults.colors(
									containerColor = Color.Transparent,
									headlineColor = Color.White,
									supportingColor = Color.White.copy(alpha = 0.78f),
									overlineColor = Color.White.copy(alpha = 0.9f),
								),
								content = {
									Text(
										text = courseName,
										maxLines = 2,
										overflow = TextOverflow.Ellipsis,
									)
								},
							)
						}
					}
				}
			}
		}
	}
}

@Composable
fun KetangpaiTodoSubTabs(
	selectedTab: Int,
	onTabSelected: (Int) -> Unit,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val unread by viewModel.unreadCount.collectAsStateWithLifecycle()
	val todoLabel = stringResource(R.string.todo)
	val msgLabel = if (unread > 0) {
		"${stringResource(R.string.ktp_messages)} ($unread)"
	} else {
		stringResource(R.string.ktp_messages)
	}
	DesignChipGroup(horizontalSpacing = 8.dp, verticalSpacing = 4.dp) {
		DesignFilterChip(
			selected = selectedTab == 0,
			onClick = { onTabSelected(0) },
			label = { Text(todoLabel) },
		)
		DesignFilterChip(
			selected = selectedTab == 1,
			onClick = { onTabSelected(1) },
			label = { Text(msgLabel) },
		)
	}
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun KetangpaiTodoScreen(
	backStack: MutableList<NavKey>,
	subTab: Int,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
	var selectedMessage by remember { mutableStateOf<kotlinx.serialization.json.JsonObject?>(null) }

	if (subTab == 0) {
		val todoList by viewModel.todoList.collectAsStateWithLifecycle()
		val todoUiState by viewModel.todoUiState.collectAsStateWithLifecycle()
		DesignPullToRefresh(
			isRefreshing = isRefreshing,
			onRefresh = { viewModel.getTodoList(refresh = true) },
			modifier = Modifier.fillMaxSize(),
		) {
			StatePage(
				state = todoUiState,
				onRetry = { viewModel.getTodoList(refresh = true) },
			) {
				val listState = rememberLazyListState()
				val bottomOverlay = LocalBottomOverlayPadding.current
				DesignFastScrollBarBox(
					state = listState,
					trackPadding = PaddingValues(bottom = bottomOverlay),
					modifier = Modifier.fillMaxSize(),
				) { mod ->
					LazyColumn(
						state = listState,
						modifier = Modifier.fillMaxSize().then(mod),
						contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomOverlay),
						verticalArrangement = Arrangement.spacedBy(12.dp),
					) {
						items(todoList) { item ->
							val id = item.getString("id") ?: item.getString("todoid").orEmpty()
							val courseId = item.getString("courseid") ?: item.getString("classid").orEmpty()
							val contentId = item.getString("contentid") ?: item.getString("homeworkid").orEmpty()
							val contentType = item.getString("contenttype").orEmpty()
							val link = normalizeUrl(item.getString("link") ?: item.getString("url")).orEmpty()
							val title = item.getString("contenttitle")
								?: item.getString("title")
								?: item.getString("name").orEmpty()
							val courseName = item.getString("coursename").orEmpty()
							val typeLabel = item.getString("contenttypename")
								?: item.getString("activitylabel").orEmpty()
							val overline = listOf(typeLabel, courseName)
								.filter { it.isNotBlank() }
								.joinToString(" · ")
							val deadlineTs = getTimestampField(item, "endtime", "deadline", "starttime", "create_time", "createtime")
							val deadline = formatTimestamp(deadlineTs)
							val isHomework = typeLabel.contains("作业") || contentType == "1" || contentType == "4"
							DesignElevatedCard(
								modifier = Modifier
									.fillMaxWidth()
									.clickable {
										when {
											isHomework && courseId.isNotBlank() && contentId.isNotBlank() -> {
												backStack.add(
													KetangpaiHomework(
														courseId = courseId,
														homeworkId = contentId,
														title = title,
														deadline = deadlineTs ?: 0L,
													),
												)
											}
											courseId.isNotBlank() -> backStack.add(KetangpaiDetail(courseId))
											link.startsWith("http") -> backStack.add(Browser(link))
										}
									},
							) {
								ListItem(
									overlineContent = if (overline.isNotBlank()) {
										{ Text(overline) }
									} else null,
									supportingContent = if (deadline.isNotBlank()) {
										{ Text(deadline) }
									} else null,
									trailingContent = if (id.isNotBlank()) {
										{
											Row {
												IconButton(onClick = { viewModel.markTodoFinished(id) }) {
													Icon(
														Icons.Rounded.Check,
														contentDescription = stringResource(R.string.done),
													)
												}
												IconButton(onClick = { viewModel.ignoreTodo(id) }) {
													Icon(
														Icons.Rounded.Close,
														contentDescription = stringResource(R.string.cancel),
													)
												}
											}
										}
									} else null,
									colors = ListItemDefaults.colors(containerColor = Color.Transparent),
									content = { Text(title.ifBlank { stringResource(R.string.unknown) }) },
								)
							}
						}
					}
				}
			}
		}
	} else {
		val messageList by viewModel.messageList.collectAsStateWithLifecycle()
		val messageUiState by viewModel.messageUiState.collectAsStateWithLifecycle()
		DesignPullToRefresh(
			isRefreshing = isRefreshing,
			onRefresh = { viewModel.getMessageList(refresh = true) },
			modifier = Modifier.fillMaxSize(),
		) {
			StatePage(
				state = messageUiState,
				onRetry = { viewModel.getMessageList(refresh = true) },
			) {
				val listState = rememberLazyListState()
				val bottomOverlay = LocalBottomOverlayPadding.current
				DesignFastScrollBarBox(
					state = listState,
					trackPadding = PaddingValues(bottom = bottomOverlay),
					modifier = Modifier.fillMaxSize(),
				) { mod ->
					LazyColumn(
						state = listState,
						modifier = Modifier.fillMaxSize().then(mod),
						contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomOverlay),
						verticalArrangement = Arrangement.spacedBy(12.dp),
					) {
						items(messageList) { msg ->
							val title = msg.getString("title") ?: msg.getString("coursename").orEmpty()
							val content = msg.getString("content") ?: msg.getString("msg").orEmpty()
							val courseId = msg.getString("courseid") ?: msg.getString("classid").orEmpty()
							val contentId = msg.getString("contentid") ?: msg.getString("homeworkid").orEmpty()
							val courseContentType = msg.getString("courseContentType") ?: msg.getString("contenttype").orEmpty()
							val activityLabel = msg.getString("activitylabel").orEmpty()
							val url = normalizeUrl(msg.getString("url") ?: msg.getString("link")).orEmpty()
							val time = formatTimestamp(
								getTimestampField(msg, "createtime", "create_time", "time"),
							)
							val isHomework = activityLabel.contains("作业") ||
								title.contains("作业") ||
								courseContentType == "4"
							DesignElevatedCard(
								modifier = Modifier
									.fillMaxWidth()
									.clickable {
										when {
											isHomework && courseId.isNotBlank() && contentId.isNotBlank() -> {
												backStack.add(
													KetangpaiHomework(
														courseId = courseId,
														homeworkId = contentId,
														title = title,
													),
												)
											}
											courseId.isNotBlank() -> backStack.add(KetangpaiDetail(courseId))
											url.startsWith("http") -> backStack.add(Browser(url))
											else -> selectedMessage = msg
										}
									},
							) {
								Column(
									modifier = Modifier.fillMaxWidth().padding(16.dp),
									verticalArrangement = Arrangement.spacedBy(4.dp),
								) {
									if (title.isNotBlank()) {
										Text(
											text = title,
											style = MaterialTheme.typography.titleSmall,
											fontWeight = FontWeight.Medium,
										)
									}
									if (content.isNotBlank()) {
										Text(
											text = content,
											style = MaterialTheme.typography.bodyMedium,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
									if (time.isNotBlank()) {
										Text(
											text = time,
											style = MaterialTheme.typography.labelSmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
								}
							}
						}
					}
				}
			}
		}
	}

	selectedMessage?.let { msg ->
		val title = msg.getString("title") ?: msg.getString("coursename") ?: stringResource(R.string.ktp_messages)
		val content = msg.getString("content") ?: msg.getString("msg").orEmpty()
		val url = normalizeUrl(msg.getString("url") ?: msg.getString("link")).orEmpty()
		DesignBottomSheet(
			onDismissRequest = { selectedMessage = null },
			title = title,
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				KetangpaiRichHtmlContent(
					html = content,
					modifier = Modifier.fillMaxWidth(),
				)
				if (url.startsWith("http")) {
					DesignTextButton(
						onClick = {
							selectedMessage = null
							backStack.add(Browser(url))
						},
						modifier = Modifier.align(Alignment.End),
					) {
						Text(stringResource(R.string.rain_class_open_in_browser))
					}
				}
			}
		}
	}
}

@Composable
fun KetangpaiAccountScreen(backStack: MutableList<NavKey>) {
	val viewModel: KetangpaiViewModel = viewModel()
	val userInfo by viewModel.userInfo.collectAsStateWithLifecycle()
	val isLoginRequired by viewModel.isLoginRequired.collectAsStateWithLifecycle()
	val isLoggingIn by viewModel.isLoggingIn.collectAsStateWithLifecycle()
	val userUiState by viewModel.userUiState.collectAsStateWithLifecycle()
	val savedAccounts by viewModel.savedAccounts.collectAsStateWithLifecycle()

	val bottomOverlay = LocalBottomOverlayPadding.current
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
			.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + bottomOverlay),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		if (userUiState == UiState.Loading && !isLoginRequired) {
			Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
				DesignCircularProgressIndicator()
			}
		} else if (isLoginRequired || userInfo == null) {
			var email by remember { mutableStateOf("") }
			var password by remember { mutableStateOf("") }
			var passwordVisible by remember { mutableStateOf(false) }

			LaunchedEffect(savedAccounts) {
				if (email.isBlank() && password.isBlank()) {
					savedAccounts.firstOrNull { it.isActive }?.let { active ->
						email = active.username
						password = active.password
					} ?: savedAccounts.firstOrNull()?.let { first ->
						email = first.username
						password = first.password
					}
				}
			}

			Text(
				text = stringResource(R.string.ktp_login_title),
				style = MaterialTheme.typography.titleMedium,
			)
			DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
				Column(
					modifier = Modifier.fillMaxWidth().padding(16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp),
				) {
					if (savedAccounts.isNotEmpty()) {
						DesignChipGroup(horizontalSpacing = 8.dp, verticalSpacing = 4.dp) {
							savedAccounts.forEach { acc ->
								DesignFilterChip(
									selected = email == acc.username,
									onClick = {
										email = acc.username
										password = acc.password
									},
									label = { Text(acc.username) },
								)
							}
						}
					}
					DesignOutlinedTextField(
						value = email,
						onValueChange = { email = it },
						labelText = stringResource(R.string.username),
						singleLine = true,
						leadingIcon = {
							Icon(painterResource(R.drawable.account), contentDescription = null)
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
							Icon(painterResource(R.drawable.password), contentDescription = null)
						},
						trailingIcon = {
							IconButton(onClick = { passwordVisible = !passwordVisible }) {
								Icon(
									imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff
									else Icons.Rounded.Visibility,
									contentDescription = stringResource(R.string.password),
								)
							}
						},
						isPassword = true,
						passwordVisible = passwordVisible,
						keyboardOptions = KeyboardOptions(
							keyboardType = KeyboardType.Password,
							imeAction = ImeAction.Done,
						),
						modifier = Modifier.fillMaxWidth(),
					)
					DesignButton(
						onClick = { viewModel.loginWithPassword(email, password) },
						enabled = !isLoggingIn,
						modifier = Modifier.fillMaxWidth(),
					) {
						if (isLoggingIn) {
							DesignCircularProgressIndicator(modifier = Modifier.size(18.dp))
						} else {
							Text(stringResource(R.string.password_login))
						}
					}
					DesignOutlinedButton(
						onClick = { backStack.add(Browser("https://www.ketangpai.com/#/login")) },
						modifier = Modifier.fillMaxWidth(),
					) {
						Text(stringResource(R.string.web_login))
					}
				}
			}
		} else {
			val info = userInfo!!
			val noneString = stringResource(R.string.none)
			val nameLabel = stringResource(R.string.name)
			val idLabel = stringResource(R.string.student_id)
			val schoolLabel = stringResource(R.string.university)
			val accountLabel = stringResource(R.string.account)
			val rows = remember(info, noneString, nameLabel, idLabel, schoolLabel, accountLabel) {
				mutableStateListOf(
					RowData(nameLabel, info.getString("username", noneString)),
					RowData(idLabel, info.getString("stno", noneString)),
					RowData(schoolLabel, info.getString("school", noneString)),
					RowData(accountLabel, info.getString("account", noneString)),
				)
			}
			AsyncImage(
				model = info.getString("avatar"),
				contentDescription = stringResource(R.string.user_avatar),
				modifier = Modifier.size(80.dp).clip(CircleShape),
				contentScale = ContentScale.Crop,
			)
			SectionCard(
				section = SectionData(
					title = stringResource(R.string.account_info),
					rows = rows,
				),
				isExpandable = false,
				defaultExpanded = true,
			)
			DesignTextButton(onClick = { viewModel.logout() }) {
				Text(
					text = stringResource(R.string.ktp_logout),
					color = MaterialTheme.colorScheme.error,
				)
			}
		}
	}
}

@Composable
fun KetangpaiJoinCourseDialog(
	onDismiss: () -> Unit,
	onConfirm: (String) -> Unit,
) {
	var code by remember { mutableStateOf("") }
	DesignAlertDialog(
		title = stringResource(R.string.ktp_join_course),
		onDismissRequest = onDismiss,
		confirmText = stringResource(R.string.confirm),
		onConfirm = { if (code.isNotBlank()) onConfirm(code) },
		dismissText = stringResource(R.string.cancel),
		onDismiss = onDismiss,
	) {
		DesignOutlinedTextField(
			value = code,
			onValueChange = { code = it },
			labelText = stringResource(R.string.ktp_course_code),
			singleLine = true,
			modifier = Modifier.fillMaxWidth(),
		)
	}
}
