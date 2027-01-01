package com.miyuyan.sysuer.ketangpai

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.miyuyan.sysuer.browser.MarkdownImagePreview
import com.miyuyan.sysuer.browser.fetchImageBytes
import com.miyuyan.sysuer.browser.resolveImageMimeAndExt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.miyuyan.preference.LocalPreferenceStyleRenderer
import com.miyuyan.preference.Preference
import com.miyuyan.preference.PreferenceCategory
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.MAX_UPLOAD_BYTES
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.extractHandupHomeworkInfo
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.extractHandupSubmission
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.formatAttachmentMeta
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.formatTimestamp
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.getTimestampField
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.isHomeworkOverdue
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.isImageAttachment
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.normalizeUrl
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.resolveAttachmentThumbUrl
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.resolveAttachmentUrl
import com.miyuyan.sysuer.ketangpai.KetangpaiViewModel.Companion.resolveHomeworkStatusCode
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.KetangpaiHomework
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignAlertDialog
import com.miyuyan.sysuer.theme.design.DesignButton
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignHorizontalDivider
import com.miyuyan.sysuer.theme.design.DesignOutlinedButton
import com.miyuyan.sysuer.theme.design.DesignOutlinedTextField
import com.miyuyan.sysuer.theme.design.DesignTextButton
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.view.ActivityPager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 课堂派作业独立详情页：
 * - 完整展示作业状态、得分、教师评语、批注入口
 * - 复用 [com.miyuyan.sysuer.api.htmlToMarkdown] 与 [com.miyuyan.sysuer.view.ImageViewerDialog] 渲染作业要求与内嵌图片
 * - 正确解包双层嵌套的 `/HomeworkApi/getHandupHomework`（`data.data` 与 `data.homework`），
 *   加载已提交的图片/附件与真实提交状态
 * - 支持添加/删除附件、备注输入、二次确认提交/更新提交、留言讨论及浏览器兜底
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KetangpaiHomeworkRoute(
	backStack: MutableList<NavKey>,
	navKey: KetangpaiHomework = backStack.lastOrNull() as KetangpaiHomework,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: KetangpaiViewModel = viewModel()
	val activity = LocalActivity.current
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()

	val detail by viewModel.homeworkDetail.collectAsStateWithLifecycle()
	val simple by viewModel.homeworkSimple.collectAsStateWithLifecycle()
	val handupResp by viewModel.handupHomework.collectAsStateWithLifecycle()
	val draftAttachments by viewModel.homeworkAttachmentDraft.collectAsStateWithLifecycle()
	val comments by viewModel.homeworkComments.collectAsStateWithLifecycle()
	val isUploading by viewModel.isUploadingHomework.collectAsStateWithLifecycle()
	val isSubmitting by viewModel.isSubmittingHomework.collectAsStateWithLifecycle()
	val isLoading by viewModel.homeworkDetailLoading.collectAsStateWithLifecycle()

	val submission = remember(handupResp) { extractHandupSubmission(handupResp) }
	val handupHw = remember(handupResp) { extractHandupHomeworkInfo(handupResp) }

	LaunchedEffect(navKey.courseId, navKey.homeworkId) {
		viewModel.loadHomeworkDetailAll(navKey.courseId, navKey.homeworkId)
	}

	LaunchedEffect(viewModel) {
		viewModel.toastEvent.collect { msg ->
			ContextUtil.getInstance(context).toast(msg)
		}
	}

	val title = detail?.getString("title")?.takeIf { it.isNotBlank() }
		?: simple?.getString("title")?.takeIf { it.isNotBlank() }
		?: handupHw?.getString("title")?.takeIf { it.isNotBlank() }
		?: navKey.title.ifBlank { stringResource(R.string.ktp_tab_homework) }

	val bodyHtml = detail?.getString("description")?.takeIf { it.isNotBlank() }
		?: detail?.getString("title_desc")?.takeIf { it.isNotBlank() }
		?: handupHw?.getString("description")?.takeIf { it.isNotBlank() }
		?: simple?.getString("description").orEmpty()

	val teacherAttachments = remember(detail, simple) {
		detail?.getJsonArray("attachment")?.jsonObjects()
			?: simple?.getJsonArray("attachment")?.jsonObjects()
			?: emptyList()
	}

	val deadlineTs = (handupHw ?: simple ?: detail)?.let { getTimestampField(it, "endtime", "deadline") }
		?: navKey.deadline.takeIf { it > 0L }
	val deadline = formatTimestamp(deadlineTs)
	val overdue = isHomeworkOverdue(deadlineTs)

	// 优先使用服务端真实提交对象 `data.data.mstatus`，尚未返回时回退列表页传入的 `navKey.mstatus`
	val mstatus = submission?.let { resolveHomeworkStatusCode(it) }?.takeIf { it.isNotBlank() }
		?: navKey.mstatus.ifBlank { "0" }
	val grade = submission?.getString("grade")?.takeIf { it.isNotBlank() }
		?: navKey.grade.takeIf { it.isNotBlank() }
	val fullScore = handupHw?.getString("fullscore")?.takeIf { it.isNotBlank() }
		?: simple?.getString("fullscore")?.takeIf { it.isNotBlank() }
		?: detail?.getString("fullscore")?.takeIf { it.isNotBlank() }
		?: navKey.fullscore.takeIf { it.isNotBlank() }
	val teacherComment = submission?.getString("tcomment")?.takeIf { it.isNotBlank() }.orEmpty()
	val annotatorUrl = normalizeUrl(submission?.getString("anotatorURL")).orEmpty()
	val isGroup = ((handupHw?.getString("type") ?: handupHw?.getInteger("type")?.toString())
		?: navKey.type) == "1"
	val hasSubmittedBefore = mstatus == "1" || mstatus == "2" || mstatus == "3" || mstatus == "4"
	val submitTime = formatTimestamp(submission?.let { getTimestampField(it, "updatetime", "createtime") })
	val answerHtml = handupHw?.getString("answer").orEmpty()

	var remark by remember(navKey.homeworkId) { mutableStateOf("") }
	var remarkInitialized by remember(navKey.homeworkId) { mutableStateOf(false) }
	LaunchedEffect(submission) {
		val sub = submission
		if (!remarkInitialized && sub != null) {
			val savedRemark = sub.getString("comment").orEmpty()
			if (savedRemark.isNotBlank()) remark = savedRemark
			remarkInitialized = true
		}
	}

	var commentInput by remember(navKey.homeworkId) { mutableStateOf("") }
	var showSubmitConfirm by remember { mutableStateOf(false) }
	var previewImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	var pendingSaveImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }

	val saveImageLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.CreateDocument("image/*"),
	) { uri ->
		val target = pendingSaveImage
		pendingSaveImage = null
		if (uri == null || target == null) return@rememberLauncherForActivityResult
		coroutineScope.launch {
			val saved = withContext(Dispatchers.IO) {
				val bytes = fetchImageBytes(target, referer = "https://www.ketangpai.com/")
					?: return@withContext false
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(bytes)
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	val filePickerLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.OpenDocument(),
	) { uri: Uri? ->
		if (uri == null) return@rememberLauncherForActivityResult
		coroutineScope.launch {
			val picked = withContext(Dispatchers.IO) {
				val resolver = context.contentResolver
				var name = "attachment"
				var size = -1L
				resolver.query(uri, null, null, null, null)?.use { cursor ->
					if (cursor.moveToFirst()) {
						val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
						if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
						val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
						if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
					}
				}
				if (size > MAX_UPLOAD_BYTES) return@withContext Triple(name, ByteArray(0), "TOO_LARGE")
				val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
				if (bytes.size.toLong() > MAX_UPLOAD_BYTES) return@withContext Triple(name, ByteArray(0), "TOO_LARGE")
				val mime = resolver.getType(uri) ?: "application/octet-stream"
				Triple(name, bytes, mime)
			}
			when {
				picked == null -> ContextUtil.getInstance(context).toast(R.string.ktp_homework_upload_failed)
				picked.third == "TOO_LARGE" -> ContextUtil.getInstance(context).toast(R.string.ktp_homework_file_too_large)
				else -> viewModel.uploadHomeworkAttachment(picked.first, picked.second, picked.third)
			}
		}
	}

	val [statusLabel, statusColor] = when (mstatus) {
		"2" -> {
			val label = when {
				grade != null && fullScore != null -> "$grade / $fullScore"
				grade != null -> grade
				else -> stringResource(R.string.ktp_status_graded)
			}
			label to MaterialTheme.colorScheme.tertiary
		}
		"1" -> stringResource(R.string.ktp_status_submitted) to MaterialTheme.colorScheme.primary
		"3" -> stringResource(R.string.ktp_status_returned) to MaterialTheme.colorScheme.error
		"4" -> stringResource(R.string.ktp_status_score_hidden) to MaterialTheme.colorScheme.secondary
		else -> {
			if (overdue) stringResource(R.string.ktp_homework_overdue) to MaterialTheme.colorScheme.error
			else stringResource(R.string.ktp_status_unsubmitted) to MaterialTheme.colorScheme.primary
		}
	}

	ActivityPager(
		title = title,
		isNestedScrollEnabled = false,
		sharedKey = "KetangpaiHomework_${navKey.homeworkId}",
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		onNavigationClick = { backStack.navigateBack(activity) },
		actions = {
			IconButton(
				onClick = {
					backStack.add(
						Browser("https://www.ketangpai.com/#/homework?courseid=${navKey.courseId}&courserole=0&homeworkId=${navKey.homeworkId}"),
					)
				},
			) {
				Icon(
					imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
					contentDescription = stringResource(R.string.open_in_browser),
				)
			}
		},
		pageContent = {
			val listState = rememberLazyListState()
			val bottomOverlay = LocalBottomOverlayPadding.current
			val prefHPadding = LocalPreferenceStyleRenderer.current.screenHorizontalPadding()

			DesignFastScrollBarBox(
				state = listState,
				trackPadding = PaddingValues(bottom = bottomOverlay),
				modifier = Modifier.fillMaxSize(),
			) { scrollBarModifier ->
				LazyColumn(
					state = listState,
					modifier = Modifier
						.fillMaxSize()
						.then(scrollBarModifier),
					contentPadding = PaddingValues(
						top = 12.dp,
						bottom = 32.dp + bottomOverlay,
					),
					verticalArrangement = Arrangement.spacedBy(12.dp),
				) {
					if (isLoading && detail == null && handupResp == null) {
						item {
							Box(
								modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
								contentAlignment = Alignment.Center,
							) {
								DesignCircularProgressIndicator(modifier = Modifier.size(24.dp))
							}
						}
					}

					// 状态摘要
					item {
						DesignElevatedCard(
							modifier = Modifier
								.fillMaxWidth()
								.padding(horizontal = 16.dp),
						) {
							Column(
								modifier = Modifier.fillMaxWidth().padding(16.dp),
								verticalArrangement = Arrangement.spacedBy(6.dp),
							) {
								Row(
									modifier = Modifier.fillMaxWidth(),
									horizontalArrangement = Arrangement.SpaceBetween,
									verticalAlignment = Alignment.CenterVertically,
								) {
									Text(
										text = statusLabel,
										style = MaterialTheme.typography.titleMedium,
										fontWeight = FontWeight.SemiBold,
										color = statusColor,
									)
									Text(
										text = stringResource(
											if (isGroup) R.string.ktp_homework_type_group
											else R.string.ktp_homework_type_personal,
										),
										style = MaterialTheme.typography.labelMedium,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
								if (deadline.isNotBlank()) {
									Text(
										text = "${stringResource(R.string.ddl)}: $deadline" +
											if (overdue) " (${stringResource(R.string.ktp_homework_overdue)})" else "",
										style = MaterialTheme.typography.bodySmall,
										color = if (overdue && !hasSubmittedBefore) MaterialTheme.colorScheme.error
										else MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
								if (submitTime.isNotBlank() && hasSubmittedBefore) {
									Text(
										text = "${stringResource(R.string.ktp_status_submitted)}: $submitTime",
										style = MaterialTheme.typography.labelSmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
								if (teacherComment.isNotBlank()) {
									Text(
										text = teacherComment,
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.tertiary,
									)
								}
								if (annotatorUrl.startsWith("http")) {
									DesignTextButton(onClick = { backStack.add(Browser(annotatorUrl)) }) {
										Icon(
											imageVector = Icons.Rounded.RateReview,
											contentDescription = null,
											modifier = Modifier.size(16.dp),
										)
										Spacer(modifier = Modifier.width(6.dp))
										Text(stringResource(R.string.ktp_homework_view_annotation))
									}
								}
							}
						}
					}

					// 作业要求（复用 htmlToMarkdown + ImageViewerDialog）
					item {
						Column(
							modifier = Modifier
								.fillMaxWidth()
								.padding(horizontal = 16.dp),
							verticalArrangement = Arrangement.spacedBy(8.dp),
						) {
							Text(
								text = stringResource(R.string.ktp_homework_requirement),
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.SemiBold,
							)
							KetangpaiRichHtmlContent(
								html = bodyHtml,
								modifier = Modifier.fillMaxWidth(),
							)
						}
					}

					// 教师附件（图片缩略图置于 Preference 左侧，点击放大查看）
					if (teacherAttachments.isNotEmpty()) {
						item {
							PreferenceCategory(
								title = stringResource(R.string.ktp_homework_attachments),
								modifier = Modifier.padding(horizontal = prefHPadding),
							) {
								items(teacherAttachments) { att ->
									val attName = att.getString("name") ?: stringResource(R.string.unknown)
									val attDownload = resolveAttachmentUrl(att).orEmpty()
									val attThumb = resolveAttachmentThumbUrl(att) ?: attDownload
									val attPreview = normalizeUrl(att.getString("playurl")).orEmpty()
									val isImg = isImageAttachment(att) && attDownload.startsWith("http")
									val canPreview = isImg || attPreview.startsWith("http")
									val canDownload = attDownload.startsWith("http")
									val openImagePreview: () -> Unit = {
										previewImage = MarkdownImagePreview(
											src = attDownload,
											alt = attName,
											decoded = null,
											model = ImageRequest.Builder(context)
												.data(attDownload)
												.addHeader("Referer", "https://www.ketangpai.com/")
												.crossfade(true)
												.build(),
										)
									}
									Preference(
										title = attName,
										summary = formatAttachmentMeta(att).ifBlank { null },
										icon = {
											if (isImg) {
												KetangpaiAttachmentThumbnail(
													url = attThumb,
													contentDescription = attName,
													onClick = openImagePreview,
												)
											} else {
												Icon(
													imageVector = Icons.Rounded.Description,
													contentDescription = null,
													tint = MaterialTheme.colorScheme.primary,
												)
											}
										},
										onClick = when {
											isImg -> openImagePreview
											canPreview || canDownload -> {
												{
													backStack.add(Browser(if (canPreview) attPreview else attDownload))
													Unit
												}
											}
											else -> null
										},
										trailing = if (canPreview || canDownload) {
											{
												Row(verticalAlignment = Alignment.CenterVertically) {
													if (canPreview) {
														IconButton(
															onClick = {
																if (isImg) openImagePreview()
																else backStack.add(Browser(attPreview))
															},
														) {
															Icon(
																imageVector = Icons.Rounded.Visibility,
																contentDescription = stringResource(R.string.ktp_preview),
															)
														}
													}
													if (canDownload) {
														IconButton(onClick = { downloadAttachment(context, attName, attDownload) }) {
															Icon(
																imageVector = Icons.Rounded.Download,
																contentDescription = stringResource(R.string.download),
															)
														}
													}
												}
											}
										} else null,
									)
								}
							}
						}
					}

					item { DesignHorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

					// 我的提交：缩略图置于 Preference 左侧，点击放大查看
					item {
						PreferenceCategory(
							title = stringResource(R.string.ktp_homework_my_submission),
							modifier = Modifier.padding(horizontal = prefHPadding),
						) {
							if (draftAttachments.isNotEmpty()) {
								items(draftAttachments) { att ->
									val idx = draftAttachments.indexOf(att)
									val attName = att.getString("name") ?: stringResource(R.string.unknown)
									val attDownload = resolveAttachmentUrl(att).orEmpty()
									val attThumb = resolveAttachmentThumbUrl(att) ?: attDownload
									val attPreview = normalizeUrl(att.getString("playurl")).orEmpty()
									val isImg = isImageAttachment(att) && attDownload.startsWith("http")
									val openImagePreview: () -> Unit = {
										previewImage = MarkdownImagePreview(
											src = attDownload,
											alt = attName,
											decoded = null,
											model = ImageRequest.Builder(context)
												.data(attDownload)
												.addHeader("Referer", "https://www.ketangpai.com/")
												.crossfade(true)
												.build(),
										)
									}
									Preference(
										title = attName,
										summary = formatAttachmentMeta(att).ifBlank { null },
										icon = {
											if (isImg) {
												KetangpaiAttachmentThumbnail(
													url = attThumb,
													contentDescription = attName,
													onClick = openImagePreview,
												)
											} else {
												Icon(
													imageVector = Icons.Rounded.AttachFile,
													contentDescription = null,
													tint = MaterialTheme.colorScheme.primary,
												)
											}
										},
										onClick = when {
											isImg -> openImagePreview
											attPreview.startsWith("http") || attDownload.startsWith("http") -> {
												{
													backStack.add(
														Browser(if (attPreview.startsWith("http")) attPreview else attDownload),
													)
													Unit
												}
											}
											else -> null
										},
										trailing = {
											Row(verticalAlignment = Alignment.CenterVertically) {
												if (isImg || attPreview.startsWith("http")) {
													IconButton(
														onClick = {
															if (isImg) openImagePreview()
															else backStack.add(Browser(attPreview))
														},
													) {
														Icon(
															imageVector = Icons.Rounded.Visibility,
															contentDescription = stringResource(R.string.ktp_preview),
														)
													}
												}
												if (attDownload.startsWith("http")) {
													IconButton(onClick = { downloadAttachment(context, attName, attDownload) }) {
														Icon(
															imageVector = Icons.Rounded.Download,
															contentDescription = stringResource(R.string.download),
														)
													}
												}
												IconButton(onClick = { viewModel.removePendingAttachment(idx) }) {
													Icon(
														imageVector = Icons.Rounded.DeleteOutline,
														contentDescription = stringResource(R.string.delete),
														tint = MaterialTheme.colorScheme.error,
													)
												}
											}
										},
									)
								}
							}
						}
					}

					// 上传与提交按钮区
					item {
						Column(
							modifier = Modifier
								.fillMaxWidth()
								.padding(horizontal = 16.dp),
							verticalArrangement = Arrangement.spacedBy(10.dp),
						) {
							DesignOutlinedButton(
								onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
								enabled = !isUploading,
								modifier = Modifier.fillMaxWidth(),
							) {
								if (isUploading) {
									DesignCircularProgressIndicator(modifier = Modifier.size(16.dp))
									Spacer(modifier = Modifier.width(8.dp))
									Text(stringResource(R.string.ktp_homework_uploading))
								} else {
									Icon(
										imageVector = Icons.Rounded.AttachFile,
										contentDescription = null,
										modifier = Modifier.size(18.dp),
									)
									Spacer(modifier = Modifier.width(6.dp))
									Text(stringResource(R.string.ktp_homework_add_attachment))
								}
							}

							DesignOutlinedTextField(
								value = remark,
								onValueChange = { remark = it },
								labelText = stringResource(R.string.ktp_homework_comment_hint),
								modifier = Modifier.fillMaxWidth(),
								maxLines = 3,
							)

							DesignButton(
								onClick = {
									if (draftAttachments.isEmpty()) {
										ContextUtil.getInstance(context).toast(R.string.ktp_homework_no_attachment_warning)
									} else {
										showSubmitConfirm = true
									}
								},
								enabled = !isSubmitting && !isUploading && navKey.homeworkId.isNotBlank(),
								modifier = Modifier.fillMaxWidth(),
							) {
								if (isSubmitting) {
									DesignCircularProgressIndicator(modifier = Modifier.size(18.dp))
								} else {
									Text(
										stringResource(
											if (hasSubmittedBefore) R.string.ktp_homework_resubmit
											else R.string.ktp_homework_submit,
										),
									)
								}
							}
						}
					}

					// 参考答案（若教师已公布）
					if (answerHtml.isNotBlank()) {
						item { DesignHorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }
						item {
							Column(
								modifier = Modifier
									.fillMaxWidth()
									.padding(horizontal = 16.dp),
								verticalArrangement = Arrangement.spacedBy(8.dp),
							) {
								Text(
									text = stringResource(R.string.ktp_homework_answer),
									style = MaterialTheme.typography.titleSmall,
									fontWeight = FontWeight.SemiBold,
								)
								KetangpaiRichHtmlContent(
									html = answerHtml,
									modifier = Modifier.fillMaxWidth(),
								)
							}
						}
					}

					// 留言讨论
					item { DesignHorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }
					item {
						Column(
							modifier = Modifier
								.fillMaxWidth()
								.padding(horizontal = 16.dp),
							verticalArrangement = Arrangement.spacedBy(8.dp),
						) {
							Text(
								text = stringResource(R.string.ktp_homework_comments),
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.SemiBold,
							)
							Row(
								modifier = Modifier.fillMaxWidth(),
								verticalAlignment = Alignment.CenterVertically,
								horizontalArrangement = Arrangement.spacedBy(8.dp),
							) {
								DesignOutlinedTextField(
									value = commentInput,
									onValueChange = { commentInput = it },
									labelText = stringResource(R.string.ktp_homework_write_comment),
									singleLine = true,
									modifier = Modifier.weight(1f),
								)
								IconButton(
									onClick = {
										if (commentInput.isNotBlank() && navKey.homeworkId.isNotBlank()) {
											viewModel.addHomeworkComment(navKey.courseId, navKey.homeworkId, commentInput)
											commentInput = ""
										}
									},
								) {
									Icon(
										imageVector = Icons.AutoMirrored.Rounded.Send,
										contentDescription = stringResource(R.string.confirm),
										tint = MaterialTheme.colorScheme.primary,
									)
								}
							}
							comments.forEach { comment ->
								val cId = comment.getString("id").orEmpty()
								val author = comment.getString("username") ?: stringResource(R.string.unknown)
								val content = comment.getString("content").orEmpty()
								val cTime = formatTimestamp(getTimestampField(comment, "createtime", "create_time"))
								val likes = comment.getString("likes") ?: comment.getInteger("likes")?.toString() ?: "0"
								DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
									Row(
										modifier = Modifier.fillMaxWidth().padding(12.dp),
										verticalAlignment = Alignment.Top,
									) {
										Column(
											modifier = Modifier.weight(1f),
											verticalArrangement = Arrangement.spacedBy(2.dp),
										) {
											Text(
												text = listOf(author, cTime).filter { it.isNotBlank() }.joinToString(" · "),
												style = MaterialTheme.typography.labelSmall,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
											Text(
												text = content,
												style = MaterialTheme.typography.bodySmall,
											)
										}
										if (cId.isNotBlank()) {
											DesignTextButton(
												onClick = { viewModel.likeHomeworkComment(cId, navKey.homeworkId) },
											) {
												Icon(
													imageVector = Icons.Rounded.ThumbUp,
													contentDescription = null,
													modifier = Modifier.size(14.dp),
												)
												Spacer(modifier = Modifier.width(4.dp))
												Text(likes)
											}
										}
									}
								}
							}
						}
					}

					item { Spacer(modifier = Modifier.height(16.dp)) }
				}
			}
		},
	)

	previewImage?.let { preview ->
		KetangpaiImageViewer(
			preview = preview,
			onDismiss = { previewImage = null },
			onRequestSave = { target ->
				val [_, ext] = resolveImageMimeAndExt(target)
				val baseName = (target.alt?.takeIf { it.isNotBlank() }
					?: target.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }
					?: "image")
					.replace(Regex("""[\\/:*?"<>|]"""), "_")
				val saveName = if (baseName.endsWith(".$ext", ignoreCase = true)) baseName else "$baseName.$ext"
				pendingSaveImage = target
				saveImageLauncher.launch(saveName)
			},
		)
	}

	if (showSubmitConfirm) {
		DesignAlertDialog(
			title = stringResource(
				if (hasSubmittedBefore) R.string.ktp_homework_resubmit
				else R.string.ktp_homework_submit,
			),
			onDismissRequest = { showSubmitConfirm = false },
			confirmText = stringResource(R.string.confirm),
			onConfirm = {
				showSubmitConfirm = false
				viewModel.submitHomework(navKey.courseId, navKey.homeworkId, remark)
			},
			dismissText = stringResource(R.string.cancel),
			onDismiss = { showSubmitConfirm = false },
		) {
			Text(stringResource(R.string.ktp_homework_submit_confirm))
		}
	}
}

@Composable
private fun KetangpaiAttachmentThumbnail(
	url: String,
	contentDescription: String?,
	onClick: () -> Unit,
) {
	val context = LocalContext.current
	val request = remember(url, context) {
		ImageRequest.Builder(context)
			.data(url)
			.addHeader("Referer", "https://www.ketangpai.com/")
			.crossfade(true)
			.build()
	}
	AsyncImage(
		model = request,
		contentDescription = contentDescription,
		contentScale = ContentScale.Crop,
		modifier = Modifier
			.size(44.dp)
			.clip(RoundedCornerShape(8.dp))
			.background(MaterialTheme.colorScheme.surfaceContainerLow)
			.clickable(onClick = onClick),
	)
}
