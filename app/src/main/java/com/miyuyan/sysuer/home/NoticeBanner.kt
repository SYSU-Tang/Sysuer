package com.miyuyan.sysuer.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.annotator.DefaultAnnotatorSettings
import com.mikepenz.markdown.annotator.buildMarkdownAnnotatedString
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownAnnotator
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.home.data.NoticeAction
import com.miyuyan.sysuer.home.data.NoticeActionType
import com.miyuyan.sysuer.home.data.NoticeLevel
import com.miyuyan.sysuer.home.data.RemoteNotice
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignCard
import com.miyuyan.sysuer.theme.design.DialogAction
import com.miyuyan.sysuer.theme.design.DialogActionRole
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll

@Composable
private fun NoticeAction.resolveDisplayLabel(isEnglish: Boolean): String {
	val custom = localizedLabel(isEnglish)
	if (custom.isNotBlank()) return custom
	return when (type) {
		NoticeActionType.DOWNLOAD -> stringResource(R.string.notice_action_download)
		NoticeActionType.UPDATE -> stringResource(R.string.notice_action_update)
		NoticeActionType.EXTERNAL -> stringResource(R.string.notice_action_external)
		NoticeActionType.ROUTE -> stringResource(R.string.notice_action_open)
		NoticeActionType.COPY -> stringResource(R.string.notice_action_copy)
		NoticeActionType.SHARE -> stringResource(R.string.notice_action_share)
		NoticeActionType.VIEW -> stringResource(R.string.notice_view_details)
		NoticeActionType.NONE -> stringResource(R.string.close)
	}
}

private fun NoticeActionType.iconVector(): ImageVector? = when (this) {
	NoticeActionType.DOWNLOAD -> Icons.Rounded.Download
	NoticeActionType.UPDATE -> Icons.Rounded.SystemUpdate
	NoticeActionType.EXTERNAL -> Icons.AutoMirrored.Rounded.OpenInNew
	NoticeActionType.COPY -> Icons.Rounded.ContentCopy
	NoticeActionType.SHARE -> Icons.Rounded.Share
	NoticeActionType.VIEW, NoticeActionType.ROUTE -> Icons.Rounded.ChevronRight
	NoticeActionType.NONE -> null
}

@Composable
internal fun NoticeBanner(
	notices: List<RemoteNotice>,
	onDismiss: (String) -> Unit,
	onAction: (RemoteNotice, NoticeAction, Boolean) -> Unit,
	modifier: Modifier = Modifier,
) {
	val configuration = LocalConfiguration.current
	val isEnglish = remember(configuration) {
		val locale = if (configuration.locales.isEmpty) null else configuration.locales[0]
		locale?.language?.startsWith("en", ignoreCase = true) == true
	}
	var currentIndex by remember { mutableIntStateOf(0) }
	var detailNotice by remember { mutableStateOf<RemoteNotice?>(null) }

	val safeIndex = if (notices.isEmpty()) 0 else currentIndex.coerceIn(0, notices.lastIndex)
	val currentNotice = notices.getOrNull(safeIndex)

	AnimatedVisibility(
		visible = currentNotice != null,
		enter = expandVertically() + fadeIn(),
		exit = shrinkVertically() + fadeOut(),
		modifier = modifier,
	) {
		if (currentNotice != null) {
			AnimatedContent(
				targetState = currentNotice,
				transitionSpec = { fadeIn() togetherWith fadeOut() },
				label = "notice_banner_content",
			) { notice ->
				val colorScheme = MaterialTheme.colorScheme
				val [containerColor, contentColor, icon] = when (notice.level) {
					NoticeLevel.INFO -> Triple(
						colorScheme.primaryContainer,
						colorScheme.onPrimaryContainer,
						Icons.Rounded.Campaign,
					)
					NoticeLevel.WARNING -> Triple(
						colorScheme.secondaryContainer,
						colorScheme.onSecondaryContainer,
						Icons.Rounded.WarningAmber,
					)
					NoticeLevel.ERROR -> Triple(
						colorScheme.errorContainer,
						colorScheme.onErrorContainer,
						Icons.Rounded.ErrorOutline,
					)
				}
				val title = notice.localizedTitle(isEnglish)
				val content = notice.localizedContent(isEnglish)
				val actions = notice.actions
				val singleAction = actions.singleOrNull()
				val primaryIcon = notice.primaryAction()?.type?.iconVector()
				val isClickable = content.isNotBlank() || actions.isNotEmpty()

				DesignCard(
					modifier = Modifier.fillMaxWidth(),
					colors = CardDefaults.cardColors(
						containerColor = containerColor,
						contentColor = contentColor,
					),
					onClick = {
						when {
							content.isNotBlank() || actions.size > 1 -> detailNotice = notice
							singleAction != null -> onAction(notice, singleAction, isEnglish)
						}
					},
					enabled = isClickable,
				) {
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.padding(
								start = 14.dp,
								top = 10.dp,
								end = if (notice.dismissible) 4.dp else 14.dp,
								bottom = 10.dp,
							),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.spacedBy(10.dp),
					) {
						Icon(
							imageVector = icon,
							contentDescription = null,
							tint = contentColor,
							modifier = Modifier.size(20.dp),
						)
						Column(
							modifier = Modifier.weight(1f),
							verticalArrangement = Arrangement.spacedBy(2.dp),
						) {
							Text(
								text = title,
								style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
								color = contentColor,
							)
							if (content.isNotBlank()) {
								val previewStyle = MaterialTheme.typography.bodySmall.copy(
									color = contentColor.copy(alpha = 0.85f),
								)
								val inlineMarkdown = remember(content) {
									toSingleLineMarkdownPreview(content)
								}
								val annotatedPreview = remember(inlineMarkdown, previewStyle, contentColor) {
									val settings = DefaultAnnotatorSettings(
										linkTextSpanStyle = TextLinkStyles(
											style = SpanStyle(
												color = contentColor,
												textDecoration = TextDecoration.Underline,
											)
										),
										codeSpanStyle = SpanStyle(
											fontFamily = FontFamily.Monospace,
											background = contentColor.copy(alpha = 0.12f),
										),
										annotator = markdownAnnotator(),
										highlightSpanStyle = SpanStyle(
											background = contentColor.copy(alpha = 0.18f),
										),
									)
									inlineMarkdown.buildMarkdownAnnotatedString(
										style = previewStyle,
										annotatorSettings = settings,
									)
								}
								Text(
									text = annotatedPreview,
									style = previewStyle,
									maxLines = 1,
									overflow = TextOverflow.Ellipsis,
								)
							}
						}
						if (notices.size > 1) {
							val nextLabel = stringResource(R.string.notice_next)
							Surface(
								color = contentColor.copy(alpha = 0.12f),
								shape = RoundedCornerShape(999.dp),
								modifier = Modifier
									.clip(RoundedCornerShape(999.dp))
									.semantics { contentDescription = nextLabel }
									.clickable {
										currentIndex = (safeIndex + 1) % notices.size
									},
							) {
								Text(
									text = "${safeIndex + 1}/${notices.size}",
									style = MaterialTheme.typography.labelSmall,
									color = contentColor,
									modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
								)
							}
						} else if (primaryIcon != null && content.isBlank() && singleAction != null) {
							Icon(
								imageVector = primaryIcon,
								contentDescription = null,
								tint = contentColor.copy(alpha = 0.8f),
								modifier = Modifier.size(18.dp),
							)
						}
						if (notice.dismissible) {
							IconButton(
								onClick = { onDismiss(notice.id) },
								modifier = Modifier.size(32.dp),
							) {
								Icon(
									imageVector = Icons.Rounded.Close,
									contentDescription = stringResource(R.string.notice_dismiss),
									tint = contentColor.copy(alpha = 0.8f),
									modifier = Modifier.size(18.dp),
								)
							}
						}
					}
				}
			}
		}
	}

	detailNotice?.let { notice ->
		val title = notice.localizedTitle(isEnglish)
		val content = notice.localizedContent(isEnglish)
		val closeLabel = stringResource(R.string.close)
		val noticeActions = notice.actions.mapIndexed { index, action ->
			DialogAction(
				text = action.resolveDisplayLabel(isEnglish),
				role = if (index == 0) DialogActionRole.Primary else DialogActionRole.Normal,
				onClick = {
					detailNotice = null
					onAction(notice, action, isEnglish)
				},
			)
		}
		val dialogActions = if (noticeActions.isEmpty()) {
			listOf(
				DialogAction(
					text = closeLabel,
					role = DialogActionRole.Primary,
					onClick = { detailNotice = null },
				)
			)
		} else if (noticeActions.size == 1) {
			listOf(
				DialogAction(
					text = closeLabel,
					role = DialogActionRole.Normal,
					onClick = { detailNotice = null },
				),
				noticeActions.first(),
			)
		} else {
			noticeActions + DialogAction(
				text = closeLabel,
				role = DialogActionRole.Normal,
				onClick = { detailNotice = null },
			)
		}
		DesignAlertDialog(
			title = title,
			onDismissRequest = { detailNotice = null },
			actions = dialogActions,
		) {
			if (content.isNotBlank()) {
				Markdown(
					content = content,
					typography = markdownTypography(
						h1 = MaterialTheme.typography.titleLarge,
						h2 = MaterialTheme.typography.titleMedium,
						h3 = MaterialTheme.typography.titleSmall,
					),
					modifier = Modifier
						.fillMaxWidth()
						.bottomSheetVerticalScroll(),
				)
			}
		}
	}
}

private val BLOCK_PREFIX_REGEX = Regex("""^\s*(?:#{1,6}\s+|>\s+|[-*+]\s+|\d+\.\s+)""")

/**
 * 将多行 Markdown 文本规整为单行内联预览（移除块级前缀、合并换行），
 * 保留加粗、斜体、行内代码、删除线和链接等行内语法，交由 [buildMarkdownAnnotatedString] 渲染。
 */
private fun toSingleLineMarkdownPreview(raw: String): String =
	raw.lineSequence()
		.map { line -> line.replace(BLOCK_PREFIX_REGEX, "").trim() }
		.filter { it.isNotEmpty() }
		.joinToString(separator = " ")

