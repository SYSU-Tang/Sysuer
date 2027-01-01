package com.miyuyan.sysuer.browser

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.halilibo.richtext.ui.material3.RichText
import com.mikepenz.markdown.compose.LocalReferenceLinkHandler
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.compose.components.MarkdownComponent
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownTable
import com.mikepenz.markdown.compose.elements.MarkdownTableHeader
import com.mikepenz.markdown.compose.elements.MarkdownTableRow
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.mikepenz.markdown.utils.resolveImageAlt
import com.mikepenz.markdown.utils.resolveImageLink
import com.miyuyan.sysuer.MainActivity
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.academic.AcademyNotificationActivity
import com.miyuyan.sysuer.academic.HomeworkActivity
import com.miyuyan.sysuer.academic.SchoolCalendarActivity
import com.miyuyan.sysuer.api.AttachmentManager
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.DataStoreManager
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.RichText
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignBottomSheet
import com.miyuyan.sysuer.theme.design.DesignFloatingToolbarHost
import com.miyuyan.sysuer.theme.design.DesignSheetAction
import com.miyuyan.sysuer.theme.design.DesignSlider
import com.miyuyan.sysuer.theme.design.bottomSheetVerticalScroll
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.ImageViewerDialog
import com.miyuyan.sysuer.view.MenuItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import java.util.Base64
import kotlin.math.roundToInt

internal class DecodedDataImage(
	val mimeType: String,
	val bytes: ByteArray,
)

internal class MarkdownImagePreview(
	val src: String,
	val alt: String?,
	val decoded: DecodedDataImage?,
	val model: Any,
)

/**
 * 解析 `data:image/...;base64,...`，使用字符串索引定位避免超长 base64 触发正则性能/栈问题。
 */
internal fun decodeDataImage(src: String): DecodedDataImage? {
	val trimmed = src.trim()
	if (!trimmed.startsWith("data:", ignoreCase = true)) return null
	val commaIndex = trimmed.indexOf(',')
	if (commaIndex <= 5) return null
	val header = trimmed.substring(5, commaIndex)
	val parts = header.split(';')
	if (parts.none { it.equals("base64", ignoreCase = true) }) return null
	val mimeType = parts.first().trim().lowercase()
	if (!mimeType.startsWith("image/")) return null
	val payload = trimmed.substring(commaIndex + 1).replace(Regex("\\s+"), "")
	return runCatching {
		DecodedDataImage(
				mimeType = mimeType,
				bytes = Base64.getDecoder().decode(payload),
		)
	}.getOrNull()
}

internal fun resolveImageMimeAndExt(preview: MarkdownImagePreview): Pair<String, String> {
	val mime = preview.decoded?.mimeType
	if (mime != null) {
		val ext = when {
			mime.contains("png") -> "png"
			mime.contains("webp") -> "webp"
			mime.contains("gif") -> "gif"
			mime.contains("svg") -> "svg"
			else -> "jpg"
		}
		return mime to ext
	}
	val rawExt = preview.src.substringBefore('?').substringAfterLast('.', "").lowercase()
	return when (rawExt) {
		"png" -> "image/png" to "png"
		"webp" -> "image/webp" to "webp"
		"gif" -> "image/gif" to "gif"
		"svg" -> "image/svg+xml" to "svg"
		else -> "image/jpeg" to "jpg"
	}
}

internal fun fetchImageBytes(preview: MarkdownImagePreview, referer: String? = null): ByteArray? {
	if (preview.decoded != null) return preview.decoded.bytes
	return runCatching {
		val connection = URL(preview.src).openConnection()
		connection.connectTimeout = 10_000
		connection.readTimeout = 15_000
		if (!referer.isNullOrBlank()) {
			connection.setRequestProperty("Referer", referer)
		}
		connection.getInputStream().use { it.readBytes() }
	}.getOrNull()
}

internal fun cacheImageForAction(
	context: Context,
	preview: MarkdownImagePreview,
	referer: String? = null,
): Pair<File, String>? {
	val bytes = fetchImageBytes(preview, referer = referer) ?: return null
	val [mime, ext] = resolveImageMimeAndExt(preview)
	val dir = context.externalCacheDir ?: context.cacheDir
	return runCatching {
		val file = File(dir, "markdown_img_${System.currentTimeMillis()}.$ext")
		file.writeBytes(bytes)
		file to mime
	}.getOrNull()
}

private fun TextStyle.scaled(factor: Float): TextStyle = copy(
		fontSize = if (fontSize.isSp) fontSize * factor else fontSize,
		lineHeight = if (lineHeight.isSp) lineHeight * factor else lineHeight,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RichTextRoute(
	backStack: MutableList<NavKey>,
	navKey: RichText? = backStack.lastOrNull() as? RichText,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	var content by remember { mutableStateOf(navKey?.content ?: "") }
	var showRawSource by rememberSaveable { mutableStateOf(false) }
	var showFontSheet by rememberSaveable { mutableStateOf(false) }
	var fontScale by rememberSaveable { mutableFloatStateOf(1f) }
	var previewImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	var pendingSaveImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }

	val activity = LocalActivity.current
	val clipboard = LocalClipboard.current
	val coroutine = rememberCoroutineScope()
	val context = LocalContext.current
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	val scrollState = rememberScrollState()
	val canScrollToTop by remember { derivedStateOf { scrollState.value > 0 } }

	val title = navKey?.title ?: ""
	val contentType = navKey?.contentType ?: DataStoreManager.ContentType.MARKDOWN.name
	val isMarkdown = contentType == DataStoreManager.ContentType.MARKDOWN.name

	LaunchedEffect(content, title) {
		if (content.isEmpty() && title.isNotEmpty()) content =
			DataStoreManager.loadContent(context, title)
	}

	val internalUriHandler = remember(backStack, context, activity) {
		object : UriHandler {
			override fun openUri(uri: String) {
				if (uri.isBlank()) return
				if (activity is MainActivity ||
					activity is AcademyNotificationActivity ||
					activity is HomeworkActivity ||
					activity is SchoolCalendarActivity
				) {
					backStack.add(Browser(url = uri))
				} else {
					context.startActivity(
							Intent(context, BrowserActivity::class.java).setData(uri.toUri())
					)
				}
			}
		}
	}

	val saveLauncher = rememberLauncherForActivityResult(
			contract = ActivityResultContracts.CreateDocument(
					if (isMarkdown) "text/markdown" else "text/plain"
			),
	) { uri ->
		if (uri == null) return@rememberLauncherForActivityResult
		coroutine.launch {
			val saved = withContext(Dispatchers.IO) {
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(content.toByteArray(Charsets.UTF_8))
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	val saveImageLauncher = rememberLauncherForActivityResult(
			contract = ActivityResultContracts.CreateDocument("image/*"),
	) { uri ->
		val target = pendingSaveImage
		pendingSaveImage = null
		if (uri == null || target == null) return@rememberLauncherForActivityResult
		coroutine.launch {
			val saved = withContext(Dispatchers.IO) {
				val bytes = fetchImageBytes(target) ?: return@withContext false
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(bytes)
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	@Composable
	fun renderMarkdownImage(
		link: String,
		alt: String?,
		modifier: Modifier,
		contentScale: ContentScale,
	) {
		val decoded = remember(link) {
			if (link.startsWith("data:", ignoreCase = true)) decodeDataImage(link) else null
		}
		val imageModel: Any = decoded?.bytes ?: link
		AsyncImage(
				model = imageModel,
				contentDescription = alt,
				contentScale = contentScale,
				modifier = modifier
					.clip(MaterialTheme.shapes.small)
					.clickable {
						previewImage = MarkdownImagePreview(
								src = link,
								alt = alt,
								decoded = decoded,
								model = imageModel,
						)
					},
		)
	}

	val blockImageComponent: MarkdownComponent = { model ->
		val link = model.node.resolveImageLink(model.content, LocalReferenceLinkHandler.current)
		val alt = model.node.resolveImageAlt(model.content)
		if (!link.isNullOrBlank()) {
			renderMarkdownImage(
					link = link,
					alt = alt,
					modifier = Modifier.fillMaxWidth(),
					contentScale = ContentScale.FillWidth,
			)
		}
	}

	// 注意：multiplatform-markdown-renderer 的 inlineImage 传入的 model.content 已经是解析后的 link，
	// 不能再调用 resolveImageLink（否则用全文偏移量截取 link 会触发 StringIndexOutOfBoundsException）
	val inlineImageComponent: MarkdownComponent = { model ->
		val link = model.content
		if (link.isNotBlank()) {
			renderMarkdownImage(
					link = link,
					alt = null,
					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.Fit,
			)
		}
	}

	val copyLabel = stringResource(R.string.copy)
	val sourceLabel = stringResource(if (showRawSource) R.string.preview else R.string.raw_source)
	val shareLabel = stringResource(R.string.share)
	val saveLabel = stringResource(R.string.save_to)
	val fontSizeLabel = stringResource(R.string.font_size)
	val scrollTopLabel = stringResource(R.string.scroll_to_top)

	val toolbarActions = buildList {
		add(
				MenuItem(
						title = copyLabel,
						iconVector = Icons.Rounded.ContentCopy,
						onClick = {
							coroutine.launch {
								clipboard.setClipEntry(
										ClipData.newPlainText(title, content).toClipEntry()
								)
								contextUtil.toast(R.string.copy_successfully)
							}
						},
				)
		)
		if (isMarkdown) {
			add(
					MenuItem(
							title = sourceLabel,
							iconVector = if (showRawSource) Icons.Rounded.Visibility else Icons.Rounded.Code,
							onClick = { showRawSource = !showRawSource },
					)
			)
		}
		add(
				MenuItem(
						title = shareLabel,
						iconVector = Icons.Rounded.Share,
						onClick = {
							val sendIntent = Intent(Intent.ACTION_SEND)
								.setType("text/plain")
								.putExtra(Intent.EXTRA_SUBJECT, title)
								.putExtra(Intent.EXTRA_TEXT, content)
							context.startActivity(Intent.createChooser(sendIntent, shareLabel))
						},
				)
		)
		add(
				MenuItem(
						title = saveLabel,
						iconVector = Icons.Rounded.Download,
						onClick = {
							val sanitized = title.ifBlank { "document" }
								.replace(Regex("[\\\\/:*?\"<>|]"), "_")
							val ext = if (isMarkdown) ".md" else ".txt"
							val fileName = if (sanitized.endsWith(ext, ignoreCase = true)) {
								sanitized
							} else {
								"$sanitized$ext"
							}
							saveLauncher.launch(fileName)
						},
				)
		)
		add(
				MenuItem(
						title = fontSizeLabel,
						iconVector = Icons.Rounded.FormatSize,
						onClick = { showFontSheet = true },
				)
		)
		add(
				MenuItem(
						title = scrollTopLabel,
						iconVector = Icons.Rounded.VerticalAlignTop,
						enabled = canScrollToTop,
						onClick = {
							coroutine.launch { scrollState.animateScrollTo(0) }
						},
				)
		)
	}

	if (showFontSheet) {
		DesignBottomSheet(
				title = fontSizeLabel,
				onDismissRequest = { showFontSheet = false },
				trailingAction = DesignSheetAction(
						label = stringResource(R.string.reset),
						onClick = { fontScale = 1f },
						enabled = fontScale != 1f,
				),
		) {
			Column(
					modifier = Modifier
						.fillMaxWidth()
						.bottomSheetVerticalScroll()
						.padding(horizontal = dimensionResource(R.dimen.horizontal_margin))
						.padding(bottom = dimensionResource(R.dimen.vertical_margin)),
					verticalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Text(
						text = "${(fontScale * 100).roundToInt()}%",
						style = MaterialTheme.typography.titleMedium,
				)
				DesignSlider(
						value = fontScale,
						onValueChange = { fontScale = it },
						valueRange = 0.8f..1.6f,
						steps = 7,
						modifier = Modifier.fillMaxWidth(),
				)
			}
		}
	}

	previewImage?.let { preview ->
		val [_, ext] = resolveImageMimeAndExt(preview)
		val displayFileName = preview.alt?.takeIf { it.isNotBlank() }
			?: if (preview.decoded != null) "image.$ext"
			else preview.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }
		ImageViewerDialog(
				model = preview.model,
				fileName = displayFileName,
				contentDescription = preview.alt,
				onDismiss = { previewImage = null },
				onOpenAs = {
					coroutine.launch {
						val cached = withContext(Dispatchers.IO) {
							cacheImageForAction(context, preview)
						}
						if (cached == null) {
							contextUtil.toast(R.string.save_failed)
							return@launch
						}
						AttachmentManager.openFileAs(context, cached.first, cached.second)
					}
				},
				onShare = {
					coroutine.launch {
						val cached = withContext(Dispatchers.IO) {
							cacheImageForAction(context, preview)
						}
						if (cached == null) {
							contextUtil.toast(R.string.save_failed)
							return@launch
						}
						AttachmentManager.shareFile(context, cached.first, cached.second)
					}
				},
				onSave = {
					val baseName = (displayFileName ?: "image")
						.replace(Regex("[\\\\/:*?\"<>|]"), "_")
					val saveName = if (baseName.endsWith(".$ext", ignoreCase = true)) {
						baseName
					} else {
						"$baseName.$ext"
					}
					pendingSaveImage = preview
					saveImageLauncher.launch(saveName)
				},
		)
	}

	ActivityPager(
			title = title,
			isNestedScrollEnabled = false,
			onNavigationClick = { backStack.navigateBack(activity) },
			sharedTransitionScope = sharedTransitionScope,
			animatedVisibilityScope = animatedVisibilityScope,
			pageContent = {
				val hPad = dimensionResource(R.dimen.horizontal_padding)
				val vPad = dimensionResource(R.dimen.vertical_padding)
				val baseTypo = MaterialTheme.typography
				val scaledMarkdownTypography = markdownTypography(
						h1 = baseTypo.displaySmall.scaled(fontScale),
						h2 = baseTypo.headlineMedium.scaled(fontScale),
						h3 = baseTypo.headlineSmall.scaled(fontScale),
						h4 = baseTypo.titleLarge.scaled(fontScale),
						h5 = baseTypo.titleMedium.scaled(fontScale),
						h6 = baseTypo.titleSmall.scaled(fontScale),
						text = baseTypo.bodyLarge.scaled(fontScale),
						paragraph = baseTypo.bodyLarge.scaled(fontScale),
						ordered = baseTypo.bodyLarge.scaled(fontScale),
						bullet = baseTypo.bodyLarge.scaled(fontScale),
						list = baseTypo.bodyLarge.scaled(fontScale),
						code = baseTypo.bodyMedium.scaled(fontScale)
							.copy(fontFamily = FontFamily.Monospace),
						inlineCode = baseTypo.bodyMedium.scaled(fontScale)
							.copy(fontFamily = FontFamily.Monospace),
						quote = baseTypo.bodyLarge.scaled(fontScale),
						table = baseTypo.bodyMedium.scaled(fontScale),
				)

				DesignFloatingToolbarHost(
						actions = toolbarActions,
						modifier = Modifier
							.navigationBarsPadding()
							.padding(horizontal = 16.dp, vertical = 16.dp),
				) {
					Column(
							modifier = Modifier
								.fillMaxSize()
								.verticalScroll(scrollState)
								.padding(
										start = hPad,
										top = vPad,
										end = hPad,
										bottom = vPad + 96.dp,
								),
					) {
						CompositionLocalProvider(LocalUriHandler provides internalUriHandler) {
							SelectionContainer {
								if (isMarkdown && !showRawSource) {
									Markdown(
											markdownState = rememberMarkdownState(content),
											colors = markdownColor(),
											typography = scaledMarkdownTypography,
											modifier = Modifier.fillMaxWidth(),
											components = markdownComponents(
													image = blockImageComponent,
													inlineImage = inlineImageComponent,
													table = { model ->
														MarkdownTable(
																content = model.content,
																node = model.node,
																style = model.typography.table,
																headerBlock = { content, header, tableWidth, style ->
																	MarkdownTableHeader(
																			content = content,
																			header = header,
																			tableWidth = tableWidth,
																			style = style,
																			maxLines = Int.MAX_VALUE,
																			overflow = TextOverflow.Clip,
																	)
																},
																rowBlock = { content, row, tableWidth, style ->
																	MarkdownTableRow(
																			content = content,
																			header = row,
																			tableWidth = tableWidth,
																			style = style,
																			maxLines = Int.MAX_VALUE,
																			overflow = TextOverflow.Clip,
																	)
																},
														)
													},
											),
									)
								} else if (isMarkdown) {
									Text(
											text = content,
											style = baseTypo.bodyMedium.scaled(fontScale)
												.copy(fontFamily = FontFamily.Monospace),
											modifier = Modifier.fillMaxWidth(),
									)
								} else {
									RichText {
										Text(
												text = AnnotatedString(content),
												style = baseTypo.bodyLarge.scaled(fontScale),
										)
									}
								}
							}
						}
					}
				}
			},
	)
}
