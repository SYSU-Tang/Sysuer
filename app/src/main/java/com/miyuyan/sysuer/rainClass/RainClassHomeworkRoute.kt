package com.miyuyan.sysuer.rainClass

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.miyuyan.preference.Preference
import com.miyuyan.sysuer.R
import com.miyuyan.sysuer.api.AttachmentManager
import com.miyuyan.sysuer.api.ContextUtil
import com.miyuyan.sysuer.api.MarkdownBlock
import com.miyuyan.sysuer.api.getBoolean
import com.miyuyan.sysuer.api.getDouble
import com.miyuyan.sysuer.api.getInteger
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.getJsonObject
import com.miyuyan.sysuer.api.getLong
import com.miyuyan.sysuer.api.getString
import com.miyuyan.sysuer.api.htmlToMarkdown
import com.miyuyan.sysuer.api.jsonObjects
import com.miyuyan.sysuer.api.parseJsonObject
import com.miyuyan.sysuer.api.splitMarkdownImageBlocks
import com.miyuyan.sysuer.browser.MarkdownImagePreview
import com.miyuyan.sysuer.browser.cacheImageForAction
import com.miyuyan.sysuer.browser.decodeDataImage
import com.miyuyan.sysuer.browser.fetchImageBytes
import com.miyuyan.sysuer.browser.resolveImageMimeAndExt
import com.miyuyan.sysuer.nav.Browser
import com.miyuyan.sysuer.nav.RainClassHomework
import com.miyuyan.sysuer.nav.navigateBack
import com.miyuyan.sysuer.theme.design.DesignCircularProgressIndicator
import com.miyuyan.sysuer.theme.design.DesignElevatedCard
import com.miyuyan.sysuer.theme.design.DesignFastScrollBarBox
import com.miyuyan.sysuer.theme.design.DesignFilledTonalButton
import com.miyuyan.sysuer.theme.design.LocalBottomOverlayPadding
import com.miyuyan.sysuer.view.ActivityPager
import com.miyuyan.sysuer.view.ImageViewerDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

private const val YKT_BASE_URL = "https://www.yuketang.cn/"
private const val YKT_ENCRYPTED_FONT_CLASS = "xuetangx-com-encrypted-font"
private const val YKT_DECRYPT_FONT_FAMILY = "exam-data-decrypt-font"

private val CHOICE_PROBLEM_TYPES = setOf(1, 2, 3, 6)
private val IMAGE_EXT_REGEX = Regex("""\.(png|jpe?g|gif|webp|bmp|svg)(\?.*|#.*)?$""", RegexOption.IGNORE_CASE)
private val ANSWER_META_KEYS = setOf(
	"content", "pics", "pictures", "attachments", "oSubject",
	"answer", "answers", "my_answer", "my_answers",
	"is_right", "is_correct", "score", "my_score", "time", "code", "language",
)

internal data class RainClassMyAnswer(
	val textLines: List<String> = emptyList(),
	val imageUrls: List<String> = emptyList(),
	val attachmentLinks: List<Pair<String, String>> = emptyList(),
	val optionResults: Map<String, Boolean> = emptyMap(),
	val isRight: Boolean? = null,
	val teacherRemark: String? = null,
) {
	val isEmpty: Boolean
		get() = textLines.isEmpty() &&
			imageUrls.isEmpty() &&
			attachmentLinks.isEmpty() &&
			optionResults.isEmpty() &&
			isRight == null &&
			teacherRemark.isNullOrBlank()
}

internal fun resolveYktUrl(raw: String?): String? {
	val s = raw?.trim().orEmpty()
	if (s.isEmpty()) return null
	return when {
		s.startsWith("http://", ignoreCase = true) || s.startsWith("https://", ignoreCase = true) -> s
		s.startsWith("data:", ignoreCase = true) -> s
		s.startsWith("//") -> "https:$s"
		s.startsWith("/") -> "${YKT_BASE_URL.trimEnd('/')}$s"
		else -> "$YKT_BASE_URL$s"
	}
}

private fun formatCompactNumber(value: Double): String {
	return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}

private fun parseBooleanLike(element: JsonElement?): Boolean? {
	val prim = element as? JsonPrimitive ?: return null
	prim.booleanOrNull?.let { return it }
	return when (prim.contentOrNull?.trim()?.lowercase()) {
		"true" -> true
		"false" -> false
		else -> null
	}
}

private val INLINE_BG_COLOR_REGEX = Regex(
	"""\b(background-color|background|color)\s*:\s*[^;"']+;?""",
	RegexOption.IGNORE_CASE,
)
private val HTML_BG_ATTR_REGEX = Regex(
	"""\s(bgcolor)\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)""",
	RegexOption.IGNORE_CASE,
)

/** 移除雨课堂题目 HTML 内联的白色背景与硬编码文字色，避免暗色/卡片主题下出现白底或不可读文字 */
internal fun stripInlineBgAndColor(html: String): String {
	if (html.isBlank()) return html
	var cleaned = HTML_BG_ATTR_REGEX.replace(html, "")
	cleaned = Regex("""style\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE).replace(cleaned) { m ->
		val style = INLINE_BG_COLOR_REGEX.replace(m.groupValues[1], "").trim()
		if (style.isEmpty()) "" else """style="$style""""
	}
	cleaned = Regex("""style\s*=\s*'([^']*)'""", RegexOption.IGNORE_CASE).replace(cleaned) { m ->
		val style = INLINE_BG_COLOR_REGEX.replace(m.groupValues[1], "").trim()
		if (style.isEmpty()) "" else "style='$style'"
	}
	return cleaned
}

private fun extractFileUrlFromObject(obj: JsonObject): String? = resolveYktUrl(
	obj.getString("fileUrl")
		?: obj.getString("file_url")
		?: obj.getString("address")
		?: obj.getString("url")
		?: obj.getString("downloadUrl")
		?: obj.getString("download_url")
		?: obj.getString("pic")
		?: obj.getString("src")
		?: obj.getString("link")
		?: obj.getString("thumb"),
)

private fun extractFileNameFromObject(obj: JsonObject, fallbackUrl: String): String =
	obj.getString("fileName")
		?: obj.getString("file_name")
		?: obj.getString("name")
		?: obj.getString("title")
		?: obj.getString("realName")
		?: obj.getString("originalName")
		?: fallbackUrl.substringBefore('?').substringAfterLast('/').ifBlank { "attachment" }

private fun isImageEntry(obj: JsonObject?, url: String, name: String): Boolean {
	val mime = obj?.getString("fileType") ?: obj?.getString("file_type") ?: obj?.getString("type")
	return obj?.getBoolean("is_image") == true ||
		mime?.startsWith("image", ignoreCase = true) == true ||
		mime?.lowercase() in setOf("png", "jpg", "jpeg", "gif", "webp", "bmp", "svg") ||
		IMAGE_EXT_REGEX.containsMatchIn(url) ||
		IMAGE_EXT_REGEX.containsMatchIn(name)
}

private fun extractImageUrlsFromElement(element: JsonElement?, out: MutableList<String>) {
	when (element) {
		is JsonPrimitive -> {
			resolveYktUrl(element.contentOrNull)?.let { if (it !in out) out.add(it) }
		}
		is JsonArray -> {
			element.forEach { extractImageUrlsFromElement(it, out) }
		}
		is JsonObject -> {
			val candidate = extractFileUrlFromObject(element)
			if (candidate != null && candidate !in out) out.add(candidate)
		}
		null -> Unit
	}
}

private fun extractFileList(
	fileList: JsonArray?,
	outImages: MutableList<String>,
	outLinks: MutableList<Pair<String, String>>,
) {
	fileList?.forEach { elem ->
		when (elem) {
			is JsonPrimitive -> {
				val url = resolveYktUrl(elem.contentOrNull) ?: return@forEach
				val name = url.substringBefore('?').substringAfterLast('/').ifBlank { "attachment" }
				if (isImageEntry(null, url, name)) {
					if (url !in outImages) outImages.add(url)
				} else {
					val pair = name to url
					if (pair !in outLinks) outLinks.add(pair)
				}
			}
			is JsonObject -> {
				val url = extractFileUrlFromObject(elem) ?: return@forEach
				val name = extractFileNameFromObject(elem, url)
				if (isImageEntry(elem, url, name)) {
					if (url !in outImages) outImages.add(url)
				} else {
					val pair = name to url
					if (pair !in outLinks) outLinks.add(pair)
				}
			}
			else -> Unit
		}
	}
}

/** 兼容雨课堂 `attachments` 为数组、`{filelist: [...]}` 对象或单个文件对象，避免把 PDF 等附件误当图片 */
private fun extractAttachmentsElement(
	element: JsonElement?,
	outImages: MutableList<String>,
	outLinks: MutableList<Pair<String, String>>,
) {
	val obj = when (element) {
		is JsonPrimitive -> if (element.isString) parseJsonObject(element.content) else null
		is JsonObject -> element
		is JsonArray -> {
			extractFileList(element, outImages, outLinks)
			return
		}
		null -> return
	} ?: return

	val fileList = obj.getJsonArray("filelist")
		?: obj.getJsonArray("fileList")
		?: obj.getJsonArray("file_list")
	if (fileList != null) {
		extractFileList(fileList, outImages, outLinks)
		return
	}
	extractFileList(JsonArray(listOf(obj)), outImages, outLinks)
}

private fun extractOSubjectAttachments(
	oSubjectElem: JsonElement?,
	outImages: MutableList<String>,
	outLinks: MutableList<Pair<String, String>>,
) {
	val oSubject = when (oSubjectElem) {
		is JsonPrimitive -> if (oSubjectElem.isString) parseJsonObject(oSubjectElem.content) else null
		is JsonObject -> oSubjectElem
		else -> null
	} ?: return
	extractAttachmentsElement(oSubject["attachments"], outImages, outLinks)
	extractFileList(oSubject.getJsonArray("filelist"), outImages, outLinks)
}

private fun formatAnswerValue(
	element: JsonElement?,
	problemType: Int?,
	outTexts: MutableList<String>,
	outImages: MutableList<String>,
	outLinks: MutableList<Pair<String, String>>,
	outOptionResults: MutableMap<String, Boolean>,
	inferredRightFlags: MutableList<Boolean>,
) {
	when (element) {
		is JsonPrimitive -> {
			val text = element.contentOrNull?.trim().orEmpty()
			if (text.isNotEmpty() && text != "null") outTexts.add(text)
		}
		is JsonArray -> {
			val primitives = mutableListOf<String>()
			element.forEach { item ->
				when (item) {
					is JsonPrimitive -> {
						val s = item.contentOrNull?.trim().orEmpty()
						if (s.isNotEmpty() && s != "null") primitives.add(s)
					}
					is JsonObject -> {
						// 填空数组项可能是 {"num": 1, "answer": "foo", "is_right": true}
						val num = item.getInteger("num") ?: item.getString("num")?.toIntOrNull()
						val ans = item.getString("answer")?.trim()
						if (num != null && ans != null) {
							if (ans.isNotEmpty()) {
								val flag = item.getBoolean("is_right") ?: item.getBoolean("is_correct")
								if (flag != null) inferredRightFlags.add(flag)
								val suffix = when (flag) {
									true -> " ✓"
									false -> " ✗"
									null -> ""
								}
								outTexts.add("$num. $ans$suffix")
							}
						} else {
							formatAnswerValue(item, problemType, outTexts, outImages, outLinks, outOptionResults, inferredRightFlags)
						}
					}
					else -> formatAnswerValue(item, problemType, outTexts, outImages, outLinks, outOptionResults, inferredRightFlags)
				}
			}
			if (primitives.isNotEmpty()) {
				outTexts.add(primitives.joinToString(", "))
			}
		}
		is JsonObject -> {
			if (element.isEmpty()) return

			// 1. 编程题 / OJ 作答 {"code": "...", "language": "python"}
			val code = element.getString("code")?.takeIf { it.isNotBlank() }
			if (code != null) {
				val lang = element.getString("language").orEmpty().trim()
				val block = if (lang.isNotEmpty()) "```$lang\n$code\n```" else "```\n$code\n```"
				outTexts.add(block)
				return
			}

			// 2. 主观题结构 {"content": "...", "pics": [...], "oSubject": {"attachments": {"filelist": [...]}}}
			val hasSubjectiveShape = problemType == 5 ||
				element.containsKey("content") ||
				element.containsKey("pics") ||
				element.containsKey("pictures") ||
				element.containsKey("attachments") ||
				element.containsKey("oSubject")

			if (hasSubjectiveShape) {
				val content = element.getString("content")?.trim().orEmpty()
				if (content.isNotEmpty()) outTexts.add(content)
				extractFileList(element["pics"] as? JsonArray, outImages, outLinks)
				if (element["pics"] !is JsonArray) {
					extractImageUrlsFromElement(element["pics"], outImages)
				}
				extractImageUrlsFromElement(element["pictures"], outImages)
				extractAttachmentsElement(element["attachments"], outImages, outLinks)
				extractOSubjectAttachments(element["oSubject"], outImages, outLinks)
				val nestedAnswer = element["answer"]
				if (nestedAnswer != null) {
					formatAnswerValue(nestedAnswer, problemType, outTexts, outImages, outLinks, outOptionResults, inferredRightFlags)
				}
				return
			}

			// 3. 选择/判断题的 my_answers 字典: {"A": true, "C": false}（键为学生所选选项，值为该选项对错）
			val isChoiceBoolMap = problemType in CHOICE_PROBLEM_TYPES || (
				element.entries.all { (k, v) ->
					parseBooleanLike(v) != null && k.toIntOrNull() == null
				}
			)
			if (isChoiceBoolMap && element.entries.all { parseBooleanLike(it.value) != null }) {
				val sortedKeys = element.keys.sorted()
				val rendered = sortedKeys.map { key ->
					val flag = parseBooleanLike(element[key])
					if (flag != null) {
						outOptionResults[key] = flag
						inferredRightFlags.add(flag)
					}
					key
				}
				if (rendered.isNotEmpty()) {
					outTexts.add(rendered.joinToString(", "))
				}
				return
			}

			// 4. 填空题字典: {"1": {"answer": "foo", "is_right": true}, "2": "bar"}
			val blankEntries = element.entries
				.filter { it.key !in ANSWER_META_KEYS }
				.sortedBy { it.key.toIntOrNull() ?: Int.MAX_VALUE }
			blankEntries.forEach { (key, value) ->
				when (value) {
					is JsonObject -> {
						val flag = value.getBoolean("is_right") ?: value.getBoolean("is_correct")
						if (flag != null) inferredRightFlags.add(flag)
						val ansText = value.getString("answer")?.trim()
							?: value.getString("content")?.trim()
							?: value.getString("value")?.trim().orEmpty()
						if (ansText.isNotEmpty()) {
							val suffix = when (flag) {
								true -> " ✓"
								false -> " ✗"
								null -> ""
							}
							outTexts.add("$key. $ansText$suffix")
						}
						extractImageUrlsFromElement(value["pics"], outImages)
					}
					else -> {
						val subTexts = mutableListOf<String>()
						formatAnswerValue(value, null, subTexts, outImages, outLinks, outOptionResults, inferredRightFlags)
						val joined = subTexts.joinToString(", ").trim()
						if (joined.isNotEmpty()) {
							outTexts.add("$key. $joined")
						}
					}
				}
			}
		}
		null -> Unit
	}
}

private fun extractRemarkText(element: JsonElement?): String? = when (element) {
	is JsonObject -> element.getString("remark")?.takeIf { it.isNotBlank() }
		?: element.getString("content")?.takeIf { it.isNotBlank() }
	is JsonPrimitive -> if (element.isString) {
		element.content.trim().takeIf { it.isNotEmpty() && it != "null" && it != "{}" }
	} else null
	else -> null
}

/**
 * 解析雨课堂 `problem.user` 中的学生作答信息。
 * 注意：雨课堂协议中 `user.answer` / `user.answers` 是标准答案而非学生作答，
 * 因此这里只读取 `my_answer`（若为空对象/空数组/空串则回退 `my_answers`）以及附件与评语字段。
 */
internal fun parseRainClassMyAnswer(
	userObj: JsonObject?,
	problemType: Int? = null,
): RainClassMyAnswer {
	if (userObj == null) return RainClassMyAnswer()
	val textLines = mutableListOf<String>()
	val imageUrls = mutableListOf<String>()
	val attachmentLinks = mutableListOf<Pair<String, String>>()
	val optionResults = linkedMapOf<String, Boolean>()
	val inferredRightFlags = mutableListOf<Boolean>()

	// 依次尝试 my_answer 与 my_answers：若前者仅含文本而后者含图片/附件，也一并补齐
	formatAnswerValue(userObj["my_answer"], problemType, textLines, imageUrls, attachmentLinks, optionResults, inferredRightFlags)
	if (textLines.isEmpty() && optionResults.isEmpty()) {
		formatAnswerValue(userObj["my_answers"], problemType, textLines, imageUrls, attachmentLinks, optionResults, inferredRightFlags)
	} else if (imageUrls.isEmpty() && attachmentLinks.isEmpty()) {
		val extraTexts = mutableListOf<String>()
		val extraOpts = linkedMapOf<String, Boolean>()
		val extraFlags = mutableListOf<Boolean>()
		formatAnswerValue(userObj["my_answers"], problemType, extraTexts, imageUrls, attachmentLinks, extraOpts, extraFlags)
	}

	extractFileList(userObj["pics"] as? JsonArray, imageUrls, attachmentLinks)
	if (userObj["pics"] !is JsonArray) {
		extractImageUrlsFromElement(userObj["pics"], imageUrls)
	}
	extractImageUrlsFromElement(userObj["pictures"], imageUrls)
	extractAttachmentsElement(userObj["attachments"], imageUrls, attachmentLinks)
	extractOSubjectAttachments(userObj["oSubject"], imageUrls, attachmentLinks)

	val isRight = userObj.getBoolean("is_right")
		?: userObj.getBoolean("is_correct")
		?: userObj.getInteger("is_right")?.let { it == 1 }
		?: inferredRightFlags.takeIf { it.isNotEmpty() }?.all { it }

	val explainText = extractRemarkText(userObj["explain"])
	val annotationText = extractRemarkText(userObj["annotation"])

	val remark = listOfNotNull(explainText, annotationText)
		.distinct()
		.joinToString("\n\n")
		.takeIf { it.isNotBlank() }

	return RainClassMyAnswer(
		textLines = textLines,
		imageUrls = imageUrls,
		attachmentLinks = attachmentLinks,
		optionResults = optionResults,
		isRight = isRight,
		teacherRemark = remark,
	)
}

private fun formatStandardAnswer(pContent: JsonObject, pUser: JsonObject?, problem: JsonObject): String {
	val el = pContent["Answer"]
		?: pContent["answer"]
		?: problem["Answer"]
		?: problem["answer"]
		?: pUser?.get("answer")
		?: pUser?.get("answers")
	val texts = mutableListOf<String>()
	val images = mutableListOf<String>()
	val links = mutableListOf<Pair<String, String>>()
	val opts = linkedMapOf<String, Boolean>()
	val flags = mutableListOf<Boolean>()
	formatAnswerValue(el, null, texts, images, links, opts, flags)
	return texts.joinToString("\n")
}

/**
 * 雨课堂作业 / 练习 / 试卷查看与渲染页：
 * - `leaf_type == 6`（作业）：拉取 `leaf_info` 后联动 `get_exercise_list/{exercise_id}/{sku_id}/`
 * - `leaf_type == 5`（试卷）：拉取 `leaf_info` 后联动 `v/exam/cover` 与 `examination.xuetangx.com/exam_room/show_paper`（空则回退 `get_exercise_list`）
 * - 全程纯 Jetpack Compose 原生渲染（零 `WebView`），彻底解决嵌套滚动卡死、闪退与白底问题
 * - 检测到官方 `exerciseData.font` 动态混淆字体时，通过 [loadYktDecryptFontFamily] 转为原生 [FontFamily] 仅挂载到 `.xuetangx-com-encrypted-font` 片段
 */
@Composable
fun RainClassHomeworkRoute(
	backStack: MutableList<NavKey>,
	navKey: RainClassHomework = backStack.lastOrNull() as RainClassHomework,
	sharedTransitionScope: SharedTransitionScope? = null,
	animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
	val viewModel: RainClassViewModel = viewModel()
	val activity = LocalActivity.current
	val context = LocalContext.current
	val clipboardManager = LocalClipboardManager.current
	val bottomOverlay = LocalBottomOverlayPadding.current

	var isLoading by remember { mutableStateOf(true) }
	var leafData by remember { mutableStateOf<JsonObject?>(null) }
	var exerciseData by remember { mutableStateOf<JsonObject?>(null) }
	var examCoverData by remember { mutableStateOf<JsonObject?>(null) }
	var examPaperData by remember { mutableStateOf<JsonObject?>(null) }
	var errorMsg by remember { mutableStateOf<String?>(null) }

	LaunchedEffect(navKey.classId, navKey.leafId, navKey.leafType) {
		isLoading = true
		errorMsg = null
		leafData = null
		exerciseData = null
		examCoverData = null
		examPaperData = null
		try {
			val response = viewModel.fetchLeafInfo(navKey.classId, navKey.leafId)
			val data = response.getJsonObject("data")
			leafData = data
			val cInfo = data?.getJsonObject("content_info")
			val leafTypeId = cInfo?.getLong("leaf_type_id")
				?: cInfo?.getLong("exam_id")
				?: data?.getLong("exam_id")
				?: 0L
			val skuId = data?.getLong("sku_id") ?: cInfo?.getLong("sku_id") ?: 0L
			val universityId = data?.getString("university_id")
				?: data?.getLong("university_id")?.toString()

			if (navKey.leafType == 5 && leafTypeId > 0L) {
				// 试卷先查封面元信息，再拉取 show_paper 题目；若无题目则回退 LMS exercise 接口
				examCoverData = runCatching {
					viewModel.fetchExamCover(navKey.classId, leafTypeId).getJsonObject("data")
				}.getOrNull()
				val paperResp = runCatching {
					viewModel.fetchExamPaper(leafTypeId)
				}.getOrNull()
				val paperObj = paperResp?.getJsonObject("data")
				examPaperData = paperObj
				val hasPaperProblems = paperObj?.getJsonArray("problems")?.isNotEmpty() == true
				if (!hasPaperProblems && skuId > 0L) {
					exerciseData = runCatching {
						viewModel.fetchExerciseList(
							classId = navKey.classId,
							exerciseId = leafTypeId,
							skuId = skuId,
							universityId = universityId,
						).getJsonObject("data")
					}.getOrNull()
				}
			} else if (leafTypeId > 0L && skuId > 0L) {
				val exResp = viewModel.fetchExerciseList(
					classId = navKey.classId,
					exerciseId = leafTypeId,
					skuId = skuId,
					universityId = universityId,
				)
				exerciseData = exResp.getJsonObject("data")
			}
		} catch (e: Exception) {
			errorMsg = e.message
		} finally {
			isLoading = false
		}
	}

	val contentInfo = leafData?.getJsonObject("content_info")
	val skuId = leafData?.getLong("sku_id") ?: contentInfo?.getLong("sku_id") ?: 0L
	val leafTitle = leafData?.getString("name")?.takeIf { it.isNotBlank() }
		?: examCoverData?.getString("title")?.takeIf { it.isNotBlank() }
		?: examPaperData?.getString("title")?.takeIf { it.isNotBlank() }
		?: exerciseData?.getString("name")?.takeIf { it.isNotBlank() }
		?: navKey.title.ifBlank { stringResource(R.string.rain_class_homework_detail) }
	val typeText = RainClassViewModel.getLeafTypeText(navKey.leafType)
	val deadline = (exerciseData ?: examCoverData ?: contentInfo)?.let {
		it.getLong("deadline")?.takeIf { d -> d > 0 }
			?: it.getLong("score_deadline")?.takeIf { d -> d > 0 }
			?: it.getLong("end_time")?.takeIf { d -> d > 0 }
	}?.let { RainClassViewModel.formatTimestampMillie(it) }.orEmpty()

	val fontUrl = remember(exerciseData, examPaperData, leafData) {
		resolveYktUrl(
			exerciseData?.getString("font")?.takeIf { it.isNotBlank() }
				?: examPaperData?.getString("font")?.takeIf { it.isNotBlank() }
				?: leafData?.getString("font")?.takeIf { it.isNotBlank() },
		)
	}

	var decryptFontFamily by remember(fontUrl) { mutableStateOf<FontFamily?>(null) }
	var decryptFontFailed by remember(fontUrl) { mutableStateOf(false) }
	LaunchedEffect(fontUrl) {
		decryptFontFamily = null
		decryptFontFailed = false
		if (!fontUrl.isNullOrBlank()) {
			val loaded = loadYktDecryptFontFamily(context, fontUrl)
			decryptFontFamily = loaded
			decryptFontFailed = loaded == null
		}
	}

	val descriptionHtml = contentInfo?.getString("description")?.takeIf { it.isNotBlank() }
		?: exerciseData?.getString("description")?.takeIf { it.isNotBlank() }
		?: examCoverData?.getString("description")?.takeIf { it.isNotBlank() }
		?: contentInfo?.getString("body")?.takeIf { it.isNotBlank() }
		?: contentInfo?.getString("content")?.takeIf { it.isNotBlank() }
		?: contentInfo?.getJsonObject("leaf_detail")?.getString("description").orEmpty()

	val problems = remember(exerciseData, examPaperData, contentInfo, leafData) {
		exerciseData?.getJsonArray("problems")?.jsonObjects()?.takeIf { it.isNotEmpty() }
			?: examPaperData?.getJsonArray("problems")?.jsonObjects()?.takeIf { it.isNotEmpty() }
			?: contentInfo?.getJsonArray("problems")?.jsonObjects()?.takeIf { it.isNotEmpty() }
			?: contentInfo?.getJsonArray("problem_list")?.jsonObjects()?.takeIf { it.isNotEmpty() }
			?: leafData?.getJsonArray("problems")?.jsonObjects()?.takeIf { it.isNotEmpty() }
			?: leafData?.getJsonObject("exercise")?.getJsonArray("problems")?.jsonObjects()
			?: emptyList()
	}

	val webUrl = remember(navKey.classId, navKey.leafId, navKey.leafType, skuId, contentInfo) {
		val explicit = contentInfo?.getString("url") ?: contentInfo?.getString("page_url")
		when {
			!explicit.isNullOrBlank() && explicit.startsWith("http") -> explicit
			navKey.leafType == 6 && skuId > 0L -> "https://www.yuketang.cn/v2/web/exercise/${navKey.classId}/${navKey.leafId}/$skuId"
			navKey.leafType == 6 -> "https://www.yuketang.cn/v2/web/lms/${navKey.classId}/homework/${navKey.leafId}"
			navKey.leafType == 5 -> "https://www.yuketang.cn/v2/web/lms/${navKey.classId}/assessment/${navKey.leafId}"
			else -> "https://www.yuketang.cn/v2/web/lms/${navKey.classId}/graph/${navKey.leafId}"
		}
	}

	val myAnswerTitle = stringResource(R.string.rain_class_my_answer)
	val correctLabel = stringResource(R.string.rain_class_correct)
	val wrongLabel = stringResource(R.string.rain_class_wrong)
	val teacherRemarkTitle = stringResource(R.string.rain_class_teacher_remark)
	val standardAnswerLabel = stringResource(R.string.ktp_homework_answer)

	val hasAnyEncryptedContent = remember(descriptionHtml, problems) {
		descriptionHtml.contains(YKT_ENCRYPTED_FONT_CLASS) ||
			descriptionHtml.contains(YKT_DECRYPT_FONT_FAMILY, ignoreCase = true) ||
			problems.any { p ->
				val raw = p.toString()
				raw.contains(YKT_ENCRYPTED_FONT_CLASS) || raw.contains(YKT_DECRYPT_FONT_FAMILY, ignoreCase = true)
			}
	}

	ActivityPager(
		title = leafTitle,
		isNestedScrollEnabled = false,
		sharedKey = "RainClassHomework_${navKey.classId}_${navKey.leafId}",
		sharedTransitionScope = sharedTransitionScope,
		animatedVisibilityScope = animatedVisibilityScope,
		onNavigationClick = { backStack.navigateBack(activity) },
		actions = {
			IconButton(
				onClick = {
					syncCookiesToWeb(context)
					backStack.add(Browser(webUrl))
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
						start = 16.dp,
						top = 12.dp,
						end = 16.dp,
						bottom = 32.dp + bottomOverlay,
					),
					verticalArrangement = Arrangement.spacedBy(12.dp),
				) {
					item {
						DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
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
										text = typeText,
										style = MaterialTheme.typography.labelLarge,
										color = MaterialTheme.colorScheme.primary,
										fontWeight = FontWeight.SemiBold,
									)
									val displayCount = problems.size.takeIf { it > 0 }
										?: examCoverData?.getInteger("problem_count")
										?: 0
									if (displayCount > 0) {
										Text(
											text = stringResource(
												R.string.rain_class_problem_count_value,
												displayCount.toString(),
											),
											style = MaterialTheme.typography.labelMedium,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
								}
								examCoverData?.let { cover ->
									val statusText = when (cover.getJsonObject("result")?.getInteger("status")) {
										0 -> stringResource(R.string.not_started)
										1 -> stringResource(R.string.rain_class_status_in_progress)
										2 -> stringResource(R.string.submitted)
										else -> null
									}
									val totalScore = cover.getString("total_score")?.takeIf { it.isNotBlank() }
									val limit = cover.getInteger("limit")?.takeIf { it > 0 }
									val meta = buildList {
										statusText?.let { add(it) }
										totalScore?.let { add("${stringResource(R.string.total_score)}: ${stringResource(R.string.rain_class_score_points, it)}") }
										limit?.let { add("${stringResource(R.string.time_limit)}: ${stringResource(R.string.rain_class_duration_minutes, it)}") }
									}.joinToString(" · ")
									if (meta.isNotBlank()) {
										Text(
											text = meta,
											style = MaterialTheme.typography.bodySmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant,
										)
									}
								}
								if (deadline.isNotBlank()) {
									Text(
										text = "${stringResource(R.string.ddl)}: $deadline",
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
								}
								errorMsg?.takeIf { it.isNotBlank() }?.let { msg ->
									Text(
										text = msg,
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.error,
									)
								}
							}
						}
					}

					if (isLoading) {
						item {
							Box(
								modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
								contentAlignment = Alignment.Center,
							) {
								DesignCircularProgressIndicator(modifier = Modifier.size(28.dp))
							}
						}
					}

					if (decryptFontFailed && hasAnyEncryptedContent) {
						item {
							DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
								Column(
									modifier = Modifier.fillMaxWidth().padding(16.dp),
									verticalArrangement = Arrangement.spacedBy(8.dp),
								) {
									Text(
										text = stringResource(R.string.rain_class_decrypt_font_unsupported_hint),
										style = MaterialTheme.typography.bodySmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant,
									)
									DesignFilledTonalButton(
										onClick = {
											syncCookiesToWeb(context)
											backStack.add(Browser(webUrl))
										},
									) {
										Text(text = stringResource(R.string.rain_class_open_in_browser))
									}
								}
							}
						}
					}

					if (descriptionHtml.isNotBlank()) {
						item {
							DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
								YktRichHtmlContent(
									html = descriptionHtml,
									modifier = Modifier.fillMaxWidth().padding(16.dp),
									decryptFontFamily = decryptFontFamily,
								)
							}
						}
					}

					if (problems.isNotEmpty()) {
						itemsIndexed(problems) { index, problem ->
							val pContent = problem.getJsonObject("content") ?: problem
							val pUser = problem.getJsonObject("user")
							val problemType = pContent.getInteger("ProblemType")
								?: pContent.getInteger("problem_type")
								?: problem.getInteger("problem_type")
							val bodyHtml = pContent.getString("Body")
								?: pContent.getString("body")
								?: pContent.getString("content")
								?: pContent.getString("stem")
								?: problem.getString("Body").orEmpty()
							val typeLabel = pContent.getString("TypeText")
								?: pContent.getString("type_text")
								?: pContent.getString("Type").orEmpty()
							val score = pContent.getString("Score")
								?: pContent.getString("score")
								?: problem.getString("score")
								?: pContent.getInteger("score")?.toString().orEmpty()
							val userScore = pUser?.getString("my_score")
								?: pUser?.getDouble("my_score")?.let { formatCompactNumber(it) }
								?: pUser?.getString("score")
								?: pUser?.getDouble("score")?.let { formatCompactNumber(it) }.orEmpty()
							val options = pContent.getJsonArray("Options")?.jsonObjects()
								?: pContent.getJsonArray("options")?.jsonObjects()
								?: emptyList()
							val answer = remember(pContent, pUser, problem) { formatStandardAnswer(pContent, pUser, problem) }
							val myAnswer = remember(pUser, problemType) { parseRainClassMyAnswer(pUser, problemType) }
							val idx = (problem.getInteger("index") ?: index) + 1

							DesignElevatedCard(modifier = Modifier.fillMaxWidth()) {
								Column(
									modifier = Modifier.fillMaxWidth().padding(16.dp),
									verticalArrangement = Arrangement.spacedBy(8.dp),
								) {
									Row(
										modifier = Modifier.fillMaxWidth(),
										verticalAlignment = Alignment.CenterVertically,
									) {
										Text(
											text = stringResource(R.string.rain_class_problem_index, idx),
											style = MaterialTheme.typography.titleSmall,
											fontWeight = FontWeight.SemiBold,
										)
										if (typeLabel.isNotBlank()) {
											Spacer(modifier = Modifier.width(6.dp))
											Text(
												text = "($typeLabel)",
												style = MaterialTheme.typography.labelMedium,
												color = MaterialTheme.colorScheme.onSurfaceVariant,
											)
										}
										Spacer(modifier = Modifier.weight(1f))
										if (score.isNotBlank()) {
											val scoreLabel = if (userScore.isNotBlank()) "$userScore / $score" else score
											Text(
												text = stringResource(R.string.rain_class_score_points, scoreLabel),
												style = MaterialTheme.typography.labelMedium,
												color = MaterialTheme.colorScheme.primary,
											)
										}
										IconButton(
											onClick = {
												val rawText = buildString {
													append(htmlToMarkdown(bodyHtml, baseUri = YKT_BASE_URL))
													options.forEach { opt ->
														val key = opt.getString("key") ?: opt.getString("label").orEmpty()
														val valMd = htmlToMarkdown(opt.getString("value") ?: opt.getString("text").orEmpty(), baseUri = YKT_BASE_URL)
														if (key.isNotBlank() || valMd.isNotBlank()) {
															append("\n")
															if (key.isNotBlank()) append("$key. ")
															append(valMd)
														}
													}
												}.trim()
												if (rawText.isNotEmpty()) {
													clipboardManager.setText(AnnotatedString(rawText))
													ContextUtil.getInstance(context).toast(R.string.copy_successfully)
												}
											},
											modifier = Modifier.size(32.dp),
										) {
											Icon(
												imageVector = Icons.Rounded.ContentCopy,
												contentDescription = stringResource(R.string.copy),
												modifier = Modifier.size(16.dp),
												tint = MaterialTheme.colorScheme.onSurfaceVariant,
											)
										}
									}

									if (bodyHtml.isNotBlank()) {
										YktRichHtmlContent(
											html = bodyHtml,
											modifier = Modifier.fillMaxWidth(),
											decryptFontFamily = decryptFontFamily,
										)
									}
									options.forEach { opt ->
										val key = opt.getString("key") ?: opt.getString("label").orEmpty()
										val textHtml = opt.getString("value") ?: opt.getString("text").orEmpty()
										val optResult = myAnswer.optionResults[key]
										val keyColor = when (optResult) {
											true -> MaterialTheme.colorScheme.primary
											false -> MaterialTheme.colorScheme.error
											null -> MaterialTheme.colorScheme.primary
										}
										Row(
											modifier = Modifier.fillMaxWidth(),
											verticalAlignment = Alignment.Top,
											horizontalArrangement = Arrangement.spacedBy(6.dp),
										) {
											if (key.isNotBlank()) {
												Text(
													text = "$key.",
													style = MaterialTheme.typography.bodyMedium,
													fontWeight = FontWeight.Medium,
													color = keyColor,
												)
											}
											YktRichHtmlContent(
												html = textHtml,
												modifier = Modifier.weight(1f),
												decryptFontFamily = decryptFontFamily,
											)
										}
									}
									if (!myAnswer.isEmpty) {
										HorizontalDivider(
											modifier = Modifier.padding(vertical = 2.dp),
											color = MaterialTheme.colorScheme.outlineVariant,
										)
										Column(
											modifier = Modifier
												.fillMaxWidth()
												.clip(RoundedCornerShape(10.dp))
												.background(MaterialTheme.colorScheme.surfaceContainerLow)
												.padding(12.dp),
											verticalArrangement = Arrangement.spacedBy(6.dp),
										) {
											Row(
												modifier = Modifier.fillMaxWidth(),
												horizontalArrangement = Arrangement.SpaceBetween,
												verticalAlignment = Alignment.CenterVertically,
											) {
												Text(
													text = myAnswerTitle,
													style = MaterialTheme.typography.labelLarge,
													color = MaterialTheme.colorScheme.primary,
													fontWeight = FontWeight.SemiBold,
												)
												myAnswer.isRight?.let { right ->
													Row(
														horizontalArrangement = Arrangement.spacedBy(4.dp),
														verticalAlignment = Alignment.CenterVertically,
													) {
														Icon(
															imageVector = if (right) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
															contentDescription = null,
															tint = if (right) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
															modifier = Modifier.size(16.dp),
														)
														Text(
															text = if (right) correctLabel else wrongLabel,
															style = MaterialTheme.typography.labelMedium,
															color = if (right) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
															fontWeight = FontWeight.Medium,
														)
													}
												}
											}
											myAnswer.textLines.forEach { line ->
												YktRichHtmlContent(
													html = line,
													modifier = Modifier.fillMaxWidth(),
													decryptFontFamily = decryptFontFamily,
												)
											}
											myAnswer.imageUrls.forEach { imgUrl ->
												YktRemoteImage(
													url = imgUrl,
													modifier = Modifier.fillMaxWidth(),
												)
											}
											myAnswer.attachmentLinks.forEach { [name, url] ->
												YktAttachmentRow(
													name = name,
													onPreview = {
														syncCookiesToWeb(context)
														backStack.add(Browser(url))
													},
													onDownload = { viewModel.downloadDirectFile(name, url) },
												)
											}
											myAnswer.teacherRemark?.takeIf { it.isNotBlank() }?.let { remark ->
												Spacer(modifier = Modifier.height(2.dp))
												Text(
													text = teacherRemarkTitle,
													style = MaterialTheme.typography.labelMedium,
													color = MaterialTheme.colorScheme.tertiary,
													fontWeight = FontWeight.SemiBold,
												)
												YktRichHtmlContent(
													html = remark,
													modifier = Modifier.fillMaxWidth(),
													decryptFontFamily = decryptFontFamily,
												)
											}
										}
									}
									if (answer.isNotBlank()) {
										Row(
											modifier = Modifier.fillMaxWidth(),
											verticalAlignment = Alignment.Top,
											horizontalArrangement = Arrangement.spacedBy(4.dp),
										) {
											Text(
												text = "$standardAnswerLabel:",
												style = MaterialTheme.typography.bodySmall,
												color = MaterialTheme.colorScheme.tertiary,
												fontWeight = FontWeight.Medium,
											)
											YktRichHtmlContent(
												html = answer,
												modifier = Modifier.weight(1f),
												decryptFontFamily = decryptFontFamily,
											)
										}
									}
								}
							}
						}
					} else if (!isLoading && descriptionHtml.isBlank()) {
						item {
							Text(
								text = stringResource(
									if (navKey.leafType == 5) R.string.rain_class_wrong_questions_hint
									else R.string.no_data_available,
								),
								style = MaterialTheme.typography.bodyMedium,
								color = MaterialTheme.colorScheme.onSurfaceVariant,
								modifier = Modifier.padding(vertical = 16.dp),
							)
						}
					}

					item { Spacer(modifier = Modifier.height(16.dp)) }
				}
			}
		},
	)
}

@Composable
private fun YktRichHtmlContent(
	html: String,
	modifier: Modifier = Modifier,
	decryptFontFamily: FontFamily? = null,
) {
	if (html.contains(YKT_ENCRYPTED_FONT_CLASS) || html.contains(YKT_DECRYPT_FONT_FAMILY, ignoreCase = true)) {
		val blocks = remember(html, decryptFontFamily) {
			parseYktHtmlBlocks(html, YKT_BASE_URL, decryptFontFamily)
		}
		if (blocks.isEmpty()) return
		Column(
			modifier = modifier,
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			blocks.forEach { block ->
				when (block) {
					is YktContentBlock.Text -> {
						SelectionContainer {
							Text(
								text = block.annotated,
								style = MaterialTheme.typography.bodyMedium,
								color = MaterialTheme.colorScheme.onSurface,
								modifier = Modifier.fillMaxWidth(),
							)
						}
					}
					is YktContentBlock.Image -> {
						YktRemoteImage(
							url = block.url,
							modifier = Modifier.fillMaxWidth(),
						)
					}
				}
			}
		}
		return
	}

	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	val markdown = remember(html) {
		htmlToMarkdown(html = html, baseUri = YKT_BASE_URL)
	}
	var previewImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	var pendingSaveImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }

	val saveImageLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.CreateDocument("image/*"),
	) { uri ->
		val target = pendingSaveImage
		pendingSaveImage = null
		if (uri == null || target == null) return@rememberLauncherForActivityResult
		coroutineScope.launch {
			val saved = withContext(Dispatchers.IO) {
				val bytes = fetchImageBytes(target, referer = YKT_BASE_URL) ?: return@withContext false
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(bytes)
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	if (markdown.isBlank()) return

	val blocks = remember(markdown) { splitMarkdownImageBlocks(markdown) }

	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		blocks.forEach { block ->
			when (block) {
				is MarkdownBlock.Text -> {
					SelectionContainer {
						Markdown(
							markdownState = rememberMarkdownState(block.markdown),
							colors = markdownColor(),
							typography = markdownTypography(),
							modifier = Modifier.fillMaxWidth(),
						)
					}
				}
				is MarkdownBlock.Image -> {
					val link = block.url
					val alt = block.alt.ifBlank { null }
					val decoded = remember(link) {
						if (link.startsWith("data:", ignoreCase = true)) decodeDataImage(link) else null
					}
					val requestModel: Any = remember(link, decoded, context) {
						decoded?.bytes ?: ImageRequest.Builder(context)
							.data(link)
							.addHeader("Referer", YKT_BASE_URL)
							.crossfade(true)
							.build()
					}
					AsyncImage(
						model = requestModel,
						contentDescription = alt,
						contentScale = ContentScale.Fit,
						modifier = Modifier
							.fillMaxWidth()
							.wrapContentHeight()
							.heightIn(max = 420.dp)
							.clip(RoundedCornerShape(10.dp))
							.background(MaterialTheme.colorScheme.surfaceContainerLow)
							.clickable {
								previewImage = MarkdownImagePreview(
									src = link,
									alt = alt,
									decoded = decoded,
									model = requestModel,
								)
							},
					)
				}
			}
		}
	}

	previewImage?.let { preview ->
		YktImageViewer(
			preview = preview,
			onDismiss = { previewImage = null },
			onRequestSave = { target ->
				val [_, ext] = resolveImageMimeAndExt(target)
				val baseName = (target.alt?.takeIf { it.isNotBlank() }
					?: if (target.decoded != null) "image"
					else target.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }
					?: "image")
					.replace(Regex("""[\\/:*?"<>|]"""), "_")
				val saveName = if (baseName.endsWith(".$ext", ignoreCase = true)) baseName else "$baseName.$ext"
				pendingSaveImage = target
				saveImageLauncher.launch(saveName)
			},
		)
	}
}

@Composable
private fun YktAttachmentRow(
	name: String,
	onPreview: () -> Unit,
	onDownload: () -> Unit,
) {
	Preference(
		title = name,
		icon = {
			Icon(
				imageVector = Icons.Rounded.Description,
				contentDescription = null,
				tint = MaterialTheme.colorScheme.primary,
			)
		},
		onClick = onPreview,
		trailing = {
			Row(verticalAlignment = Alignment.CenterVertically) {
				IconButton(onClick = onPreview) {
					Icon(
						imageVector = Icons.Rounded.Visibility,
						contentDescription = stringResource(R.string.ktp_preview),
					)
				}
				IconButton(onClick = onDownload) {
					Icon(
						imageVector = Icons.Rounded.Download,
						contentDescription = stringResource(R.string.download),
					)
				}
			}
		},
	)
}

@Composable
private fun YktRemoteImage(
	url: String,
	modifier: Modifier = Modifier,
) {
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	var previewImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }
	var pendingSaveImage by remember { mutableStateOf<MarkdownImagePreview?>(null) }

	val decoded = remember(url) {
		if (url.startsWith("data:", ignoreCase = true)) decodeDataImage(url) else null
	}
	val requestModel: Any = remember(url, decoded, context) {
		decoded?.bytes ?: ImageRequest.Builder(context)
			.data(url)
			.addHeader("Referer", YKT_BASE_URL)
			.crossfade(true)
			.build()
	}

	val saveImageLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.CreateDocument("image/*"),
	) { uri ->
		val target = pendingSaveImage
		pendingSaveImage = null
		if (uri == null || target == null) return@rememberLauncherForActivityResult
		coroutineScope.launch {
			val saved = withContext(Dispatchers.IO) {
				val bytes = fetchImageBytes(target, referer = YKT_BASE_URL) ?: return@withContext false
				runCatching {
					context.contentResolver.openOutputStream(uri)?.use { stream ->
						stream.write(bytes)
					} ?: error("Cannot open output stream")
				}.isSuccess
			}
			contextUtil.toast(if (saved) R.string.save_success else R.string.save_failed)
		}
	}

	AsyncImage(
		model = requestModel,
		contentDescription = null,
		contentScale = ContentScale.Fit,
		modifier = modifier
			.wrapContentHeight()
			.heightIn(max = 420.dp)
			.clip(RoundedCornerShape(10.dp))
			.background(MaterialTheme.colorScheme.surfaceContainerLow)
			.clickable {
				previewImage = MarkdownImagePreview(
					src = url,
					alt = null,
					decoded = decoded,
					model = requestModel,
				)
			},
	)

	previewImage?.let { preview ->
		YktImageViewer(
			preview = preview,
			onDismiss = { previewImage = null },
			onRequestSave = { target ->
				val [_, ext] = resolveImageMimeAndExt(target)
				val baseName = (target.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }
					?: "image")
					.replace(Regex("""[\\/:*?"<>|]"""), "_")
				val saveName = if (baseName.endsWith(".$ext", ignoreCase = true)) baseName else "$baseName.$ext"
				pendingSaveImage = target
				saveImageLauncher.launch(saveName)
			},
		)
	}
}

@Composable
private fun YktImageViewer(
	preview: MarkdownImagePreview,
	onDismiss: () -> Unit,
	onRequestSave: (MarkdownImagePreview) -> Unit,
) {
	val context = LocalContext.current
	val coroutineScope = rememberCoroutineScope()
	val contextUtil = remember(context) { ContextUtil.getInstance(context) }
	val [_, ext] = resolveImageMimeAndExt(preview)
	val displayFileName = preview.alt?.takeIf { it.isNotBlank() }
		?: if (preview.decoded != null) "image.$ext"
		else preview.src.substringBefore('?').substringAfterLast('/').takeIf { it.isNotBlank() }

	ImageViewerDialog(
		model = preview.model,
		fileName = displayFileName,
		contentDescription = preview.alt,
		onDismiss = onDismiss,
		onOpenAs = {
			coroutineScope.launch {
				val cached = withContext(Dispatchers.IO) {
					cacheImageForAction(context, preview, referer = YKT_BASE_URL)
				}
				if (cached == null) {
					contextUtil.toast(R.string.save_failed)
					return@launch
				}
				AttachmentManager.openFileAs(context, cached.first, cached.second)
			}
		},
		onShare = {
			coroutineScope.launch {
				val cached = withContext(Dispatchers.IO) {
					cacheImageForAction(context, preview, referer = YKT_BASE_URL)
				}
				if (cached == null) {
					contextUtil.toast(R.string.save_failed)
					return@launch
				}
				AttachmentManager.shareFile(context, cached.first, cached.second)
			}
		},
		onSave = { onRequestSave(preview) },
	)
}
