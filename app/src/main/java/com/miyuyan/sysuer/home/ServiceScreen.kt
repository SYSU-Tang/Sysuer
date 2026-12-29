package com.miyuyan.sysuer.home

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Shortcut
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Output
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import com.miyuyan.sysuer.theme.design.DesignCard
import androidx.compose.material3.ChipColors
import androidx.compose.material3.ChipElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.navigation3.runtime.NavKey
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.miyuyan.preference.LocalSharedTransitionEnabled
import com.miyuyan.sysuer.MainActivity
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.CommonUtil
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.api.SysuerJson
import kotlinx.coroutines.launch
import kotlin.reflect.full.primaryConstructor
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.DesignSheetAction
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll

@Composable
internal fun ServiceScreen(
	homeViewModel: HomeViewModel,
	serviceViewModel: ServiceViewModel,
	backStack: MutableList<NavKey>,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val context = LocalContext.current
	val config = remember(context) { ContextUtil(context) }
	DisposableEffect(config) {
		onDispose { config.dispose() }
	}
	var showActionItem by remember { mutableStateOf<ServiceConfig?>(null) }
	var showOrderDialog by rememberSaveable { mutableStateOf(false) }
	val collection = serviceViewModel.collection
	val serviceData = serviceViewModel.serviceData

	// 使用 derivedStateOf 响应 SnapshotStateList 内容变化，并保证收藏区优先参与共享元素过渡、不与分组区重 key
	val uniqueCollectionKeys by remember {
		derivedStateOf {
			val counts = mutableMapOf<String, Int>()
			collection.forEach { item ->
				item.route?.takeIf { it.isNotBlank() }?.let { counts.merge(it, 1, Int::plus) }
			}
			counts.filterValues { it == 1 }.keys
		}
	}
	val uniqueGroupKeys by remember {
		derivedStateOf {
			val collectedSet = collection.mapNotNull { it.route?.takeIf(String::isNotBlank) }.toSet()
			val counts = mutableMapOf<String, Int>()
			serviceData.flatMap { it.second }.forEach { item ->
				item.route?.takeIf { it.isNotBlank() }?.let { counts.merge(it, 1, Int::plus) }
			}
			counts.filter { [key, count] -> count == 1 && key !in collectedSet }.keys
		}
	}

	LaunchedEffect(Unit) {
		serviceViewModel.loadServiceData()
		serviceViewModel.loadCollection()
	}
	LaunchedEffect(Unit) {
		homeViewModel.updateServiceCollection.collect {
			serviceViewModel.loadCollection(force = true)
		}
	}
	ServiceActionDialog(
			item = showActionItem,
			onDismiss = { showActionItem = null },
			onShowOrder = { _ -> showActionItem = null; showOrderDialog = true },
			serviceViewModel = serviceViewModel,
			homeViewModel = homeViewModel,
			config = config,
			backStack = backStack,
	)

	ServiceOrderDialog(
			show = showOrderDialog,
			onDismiss = { showOrderDialog = false },
			serviceViewModel = serviceViewModel,
	)
	val nestedScrollConnection = rememberNestedScrollInteropConnection()

	val bottomOverlay = LocalBottomOverlayPadding.current
	LazyColumn(
			modifier = Modifier
				.fillMaxSize()
				.nestedScroll(nestedScrollConnection),
			contentPadding = PaddingValues(bottom = bottomOverlay),
			verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin)),
	) {
		if (collection.isNotEmpty()) {
			item(key = "collection") {
				ServiceBox(
						title = stringResource(R.string.collect),
						items = serviceViewModel.collection,
						uniqueKeys = uniqueCollectionKeys,
						onItemClick = {
							navigateToServiceItem(
									context, backStack, it, homeViewModel.actionMap
							)
						},
						onItemLongClick = { showActionItem = it },
						onTitleClick = { showOrderDialog = true },
						sharedTransitionScope = sharedTransitionScope,
						animatedVisibilityScope = animatedVisibilityScope,
				)
			}
		}

		items(serviceData, key = { it.first }) { [name, items] ->
			var expanded by rememberSaveable { mutableStateOf(true) }
			ServiceBox(
					title = name,
					items = items,
					uniqueKeys = uniqueGroupKeys,
					onItemClick = {
						navigateToServiceItem(
								context, backStack, it, homeViewModel.actionMap
						)
					},
					expanded = expanded,
					onTitleClick = { expanded = !expanded },
					onItemLongClick = { showActionItem = it },
					sharedTransitionScope = sharedTransitionScope,
					animatedVisibilityScope = animatedVisibilityScope,
			)
		}

//		item(key = "bottomSpacer") {
//			Spacer(modifier = Modifier.height(dimensionResource(R.dimen.vertical_margin)))
//		}
	}
}

fun navigateToServiceItem(
	context: Context,
	backStack: MutableList<NavKey>,
	item: ServiceConfig,
	actionMap: MutableMap<in Int, (Context) -> Unit>
) {
	if (!item.route.isNullOrBlank()) {
		runCatching {
			val kClass = Class.forName("${context.packageName}.nav.${item.route}").kotlin
			kClass.objectInstance as? NavKey
				?: kClass.primaryConstructor?.callBy(emptyMap()) as? NavKey
		}.getOrNull()?.let {
			backStack.add(it)
			return
		}
	}
	getServiceItemIntent(context, item, null)?.let {
		(context as FragmentActivity).startActivity(
				it, ActivityOptionsCompat.makeSceneTransitionAnimation(context).toBundle()
		)
		return
	}
	if (!item.url.isNullOrBlank()) {
		backStack.add(Browser(item.url, item.name))
		return
	}
	if (actionMap.containsKey(item.id)) actionMap[item.id]?.invoke(context) ?: ContextUtil
		.getInstance(context).toast(R.string.activity_not_found)

}

private fun getServiceItemIntent(context: Context, item: ServiceConfig, intent: Intent?): Intent? {
	return when {
		!item.activity.isNullOrBlank() -> {
			try {
				Intent(context, Class.forName(context.packageName + item.activity)).takeIf {
					it.resolveActivity(context.packageManager) != null
				} ?: intent
			} catch (_: Exception) {
				intent
			}
		}

		else -> intent
	}
}

@Composable
private fun ServiceBox(
	title: String,
	items: List<ServiceConfig>,
	expanded: Boolean = true,
	uniqueKeys: Set<String>,
	onItemClick: (ServiceConfig) -> Unit,
	onItemLongClick: (ServiceConfig) -> Unit,
	onTitleClick: (() -> Unit) = {},
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	Text(
			text = title,
			modifier = Modifier
				.fillMaxWidth()
				.clickable(onClick = onTitleClick)
				.padding(
						horizontal = dimensionResource(R.dimen.horizontal_margin),
						vertical = dimensionResource(R.dimen.vertical_margin)
				),
			style = MaterialTheme.typography.titleMedium,
			color = MaterialTheme.colorScheme.primary,
	)
	AnimatedVisibility(
			visible = expanded,
			enter = expandVertically() + fadeIn(),
			exit = shrinkVertically() + fadeOut()
	) {
		DesignCard(
				modifier = Modifier.fillMaxWidth(),
				shape = MaterialTheme.shapes.small,
				colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
		) {
			FlowRow(
					modifier = Modifier
						.fillMaxWidth()
						.padding(
								horizontal = dimensionResource(R.dimen.horizontal_padding),
								dimensionResource(R.dimen.vertical_padding)
						),
					horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_gap)),
					verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_margin)),
			) {
				items.forEach { item ->
					val key = item.route?.takeIf { it.isNotBlank() }
					// key 全局唯一才参与共享过渡；同 key 的多个 chip 会使过渡错乱
					val sharedModifier =
						if (LocalSharedTransitionEnabled.current && sharedTransitionScope != null && animatedVisibilityScope != null && key != null && key in uniqueKeys) {
							with(sharedTransitionScope) {
								Modifier.sharedBounds(
										sharedContentState = rememberSharedContentState(
												key = key
										), animatedVisibilityScope = animatedVisibilityScope
								)
							}
						} else Modifier
					LongClickableElevatedAssistChip(
							modifier = sharedModifier,
							onClick = {
								onItemClick(item)
							},
							onLongClick = { onItemLongClick(item) },
							label = item.name,
							colors = if (item.route.isNullOrBlank() && item.activity.isNullOrBlank()) AssistChipDefaults.elevatedAssistChipColors(
									containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
							)
							else AssistChipDefaults.elevatedAssistChipColors(),
					)
				}
			}
		}
	}
	Spacer(modifier = Modifier.height(4.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceActionDialog(
	item: ServiceConfig?,
	onDismiss: () -> Unit,
	onShowOrder: (ServiceConfig?) -> Unit,
	serviceViewModel: ServiceViewModel,
	homeViewModel: HomeViewModel,
	config: ContextUtil,
	backStack: MutableList<NavKey>,
) {
	if (item == null) return
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val itemId = item.id
	var isServiceCollected by remember { mutableStateOf(false) }
	var isShortcutCollected by remember { mutableStateOf(false) }
	val name = item.name ?: ""
	val description = item.description
	val url = item.url
	val bodyMarkdown = buildString {
		if (!description.isNullOrBlank()) append(description)
		if (!url.isNullOrBlank()) {
			if (isNotEmpty()) append("\n")
			append("`$url`")
		}
	}
	LaunchedEffect(item) {
		isServiceCollected = serviceViewModel.isServiceCollected(itemId)
		isShortcutCollected = serviceViewModel.isDashboardShortcutCollected(itemId)
	}

	DesignBottomSheet(
		onDismissRequest = onDismiss,
		title = name.ifBlank { null },
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.bottomSheetVerticalScroll(),
		) {
			if (bodyMarkdown.isNotEmpty()) {
				DesignCard(
						modifier = Modifier
							.fillMaxWidth()
							.padding(
									horizontal = dimensionResource(R.dimen.horizontal_margin),
									vertical = dimensionResource(R.dimen.vertical_margin)
							),
				) {
					SelectionContainer {
						Markdown(
								rememberMarkdownState(bodyMarkdown),
								colors = markdownColor(),
								typography = markdownTypography(h3 = MaterialTheme.typography.titleMediumEmphasized),
								modifier = Modifier.padding(dimensionResource(R.dimen.content_padding)),
						)
					}
				}
			}

			FlowRow(
					modifier = Modifier
						.fillMaxWidth()
						.padding(
								horizontal = dimensionResource(R.dimen.horizontal_margin),
								vertical = dimensionResource(R.dimen.vertical_margin)
						),
					horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.horizontal_gap)),
					verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.vertical_gap)),
			) {
				GenericTonalButton(
						image = if (isServiceCollected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
						text = stringResource(if (isServiceCollected) R.string.cancel_collect else R.string.collect)
				) {
					isServiceCollected = !isServiceCollected
					coroutineScope.launch {
						if (isServiceCollected) {
							serviceViewModel.addService(itemId, SysuerJson.encodeToString(item))
							config.toast(R.string.collect_success)
						} else {
							serviceViewModel.deleteService(itemId)
							config.toast(R.string.cancel_collect_success)
						}
					}
				}

				GenericTonalButton(
						image = if (isShortcutCollected) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.Shortcut,
						text = stringResource(if (isShortcutCollected) R.string.cancel_add_shortcut else R.string.add_to_dashboard)
				) {
					isShortcutCollected = !isShortcutCollected
					coroutineScope.launch {
						if (isShortcutCollected) {
							serviceViewModel.addDashboardShortcut(itemId, SysuerJson.encodeToString(item), null)
								.join()
							config.toast(R.string.add_shortcut_success)
						} else {
							serviceViewModel.deleteDashboardShortcut(itemId).join()
							config.toast(R.string.cancel_add_shortcut_success)
						}
						homeViewModel.triggerUpdateDashboardShortcut()
					}
				}

				GenericTonalButton(
						image = Icons.Rounded.Output,
						text = stringResource(R.string.add_to_launcher)
				) {
					if (ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
						getServiceItemIntent(
								context, item, Intent(context, MainActivity::class.java)
						)?.let { intent ->
							ShortcutInfoCompat.Builder(context, "$itemId").setShortLabel(name)
								.setLongLabel(name)
								.setIcon(IconCompat.createWithResource(context, R.mipmap.icon))
								.setIntent(intent.setAction(Intent.ACTION_VIEW)).build()
						}?.let { info ->
							ShortcutManagerCompat.requestPinShortcut(
									context, info,
									PendingIntent.getBroadcast(
											context, 0,
											ShortcutManagerCompat.createShortcutResultIntent(
													context, info
											),
											PendingIntent.FLAG_IMMUTABLE,
									).intentSender,
							)
						}
					} else config.toast(R.string.fail_to_add_shortcut)
				}

				GenericTonalButton(
						image = Icons.Rounded.ClearAll,
						text = stringResource(R.string.service_order)
				) {
					onShowOrder(item)
				}

				GenericTonalButton(
						image = Icons.Rounded.KeyboardVoice,
						text = stringResource(R.string.feedback)
				) {
					context.startActivity(
							Intent(Intent.ACTION_VIEW)
								.setData("https://github.com/SYSU-Tang/Sysuer/issues/new?title=反馈：服务->$name&labels=bug,crash-report".toUri())
								.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
					)
				}

				GenericTonalButton(
						image = Icons.Rounded.Link, text = stringResource(R.string.open_as_url)
				) {
					val itemUrl = item.url
					if (!itemUrl.isNullOrBlank()) backStack.add(Browser(itemUrl, name))
				}

				GenericTonalButton(
						image = Icons.Rounded.Book, text = stringResource(R.string.guide)
				) {
					if (!item.doc.isNullOrBlank()) backStack.add(
							Browser(
									"https://sysu-tang.github.io/sysuer-website${
										CommonUtil.trim(
												item.doc
										)
									}", name
							)
					)
					else config.toast(R.string.undeveloped_warning)
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceOrderDialog(
	show: Boolean,
	onDismiss: () -> Unit,
	serviceViewModel: ServiceViewModel,
) {
	if (!show) return
	val orderCollection = serviceViewModel.orderCollection

	LaunchedEffect(Unit) {
		serviceViewModel.loadOrderCollection()
	}

	DesignBottomSheet(
		onDismissRequest = onDismiss,
		title = stringResource(R.string.service_order),
		trailingAction = DesignSheetAction(
			label = stringResource(R.string.confirm),
			onClick = {
				serviceViewModel.saveOrderCollection()
				onDismiss()
			},
			isPrimary = true,
		),
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.bottomSheetVerticalScroll(),
		) {
			orderCollection.forEachIndexed { index, item ->
				key(item.id) {
					ListItem(
							overlineContent = {
								item.name?.let {
									Text(
											it,
											maxLines = 1,
											overflow = TextOverflow.Ellipsis,
											style = MaterialTheme.typography.titleMedium,
									)
								}
							},
							leadingContent = {
								Row {
									IconButton(
											onClick = {
												if (index > 0) serviceViewModel.moveOrderCollection(
														index, index - 1
												)
											},
											enabled = index > 0,
									) {
										Icon(
												Icons.Rounded.KeyboardArrowUp,
												contentDescription = null
										)
									}
									IconButton(
											onClick = {
												if (index < orderCollection.lastIndex) serviceViewModel.moveOrderCollection(
														index, index + 1
												)
											},
											enabled = index < orderCollection.lastIndex,
									) {
										Icon(
												Icons.Rounded.KeyboardArrowDown,
												contentDescription = null
										)
									}
								}
							},
					) {}
				}
			}
		}
	}
}

@Composable
fun LongClickableElevatedAssistChip(
	modifier: Modifier = Modifier,
	label: String? = null,
	onClick: () -> Unit = {},
	onLongClick: () -> Unit = {},
	leadingIcon: (@Composable () -> Unit)? = null,
	colors: ChipColors = AssistChipDefaults.elevatedAssistChipColors(),
	elevation: ChipElevation = AssistChipDefaults.elevatedAssistChipElevation(),
	enabled: Boolean = true,
	content: @Composable RowScope.() -> Unit = {},
) {
	Surface(
			shape = AssistChipDefaults.shape,
			modifier = modifier.height(AssistChipDefaults.Height),
			color = if (enabled) colors.containerColor else colors.disabledContainerColor,
			contentColor = if (enabled) colors.labelColor else colors.disabledLabelColor,
			shadowElevation = if (enabled) elevation.elevation else elevation.disabledElevation,
			tonalElevation = if (enabled) elevation.elevation else elevation.disabledElevation,
	) {
		Row(
				modifier = Modifier
					.combinedClickable(
							interactionSource = remember { MutableInteractionSource() },
							role = Role.Button,
							enabled = enabled,
							onClick = onClick,
							onLongClick = onLongClick,
					)
					.padding(AssistChipDefaults.ContentPadding),
				verticalAlignment = Alignment.CenterVertically
		) {
			if (leadingIcon != null) {
				leadingIcon()
			}
			if (label != null && leadingIcon != null) {
				Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
			}
			label?.let {
				Text(text = it, style = MaterialTheme.typography.labelLarge)
			}
			content()
		}
	}
}

@Composable
fun GenericTonalButton(
	image: ImageVector,
	text: String = "",
	enable: Boolean = true,
	onClick: () -> Unit = {},
) {
	DesignFilledTonalButton(onClick = onClick, enabled = enable, shapes = ButtonDefaults.shapes()) {
		Icon(image, contentDescription = text, modifier = Modifier.size(ButtonDefaults.IconSize))
		Spacer(Modifier.size(ButtonDefaults.IconSpacing))
		Text(text)
	}
}