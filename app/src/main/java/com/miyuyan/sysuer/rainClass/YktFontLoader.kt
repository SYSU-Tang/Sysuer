package com.miyuyan.sysuer.rainClass

import android.content.Context
import android.graphics.Typeface
import android.util.Log
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.em
import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.nodes.Node
import com.fleeksoft.ksoup.nodes.TextNode
import com.miyuyan.sysuer.api.CookieManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.zip.Inflater

private const val TAG = "YktFontLoader"
private const val YKT_FONT_REFERER = "https://www.yuketang.cn/"
private const val YKT_FONT_HOST = "www.yuketang.cn"
private const val WOFF1_HEADER_SIZE = 44
private const val WOFF1_DIR_ENTRY_SIZE = 20
private const val SFNT_HEADER_SIZE = 12
private const val SFNT_TABLE_RECORD_SIZE = 16

private val memoryFontCache = ConcurrentHashMap<String, FontFamily>()

private val sharedFontHttpClient: OkHttpClient by lazy {
	OkHttpClient.Builder()
		.connectTimeout(15, TimeUnit.SECONDS)
		.readTimeout(20, TimeUnit.SECONDS)
		.build()
}

private data class WoffTableEntry(
	val tagInt: Int,
	val tagUnsigned: Long,
	val offset: Int,
	val compLength: Int,
	val origLength: Int,
	val origChecksum: Int,
)

/**
 * 将下载到的字体字节转为 Android [Typeface.createFromFile] 可直接加载的 SFNT（TTF/OTF/TTC）：
 * - TTF / OTF / TTC：原样返回
 * - WOFF1 (`wOFF`)：使用内置 zlib [Inflater] 解压各表并重建 SFNT 头与目录
 * - WOFF2 (`wOF2`) / 未知格式：返回 `null`
 */
internal fun convertFontBytesToSfnt(bytes: ByteArray): ByteArray? {
	if (bytes.size < 4) return null
	return when (val magic = ByteBuffer.wrap(bytes, 0, 4).order(ByteOrder.BIG_ENDIAN).int) {
		0x00010000, // TrueType TTF
		0x4F54544F, // OpenType CFF ('OTTO')
		0x74727565, // Apple TrueType ('true')
		0x74746366, // TrueType Collection ('ttcf')
		-> bytes
		0x774F4646, // WOFF1 ('wOFF')
		-> decodeWoff1ToSfnt(bytes)
		0x774F4632, // WOFF2 ('wOF2')
		-> {
			runCatching { Log.w(TAG, "Unsupported dynamic font format: wOF2") }
			null
		}
		else -> {
			runCatching { Log.w(TAG, "Unsupported dynamic font magic: 0x${magic.toUInt().toString(16)}") }
			null
		}
	}
}

private fun decodeWoff1ToSfnt(woff: ByteArray): ByteArray? {
	if (woff.size < WOFF1_HEADER_SIZE) return null
	val header = ByteBuffer.wrap(woff).order(ByteOrder.BIG_ENDIAN)
	header.position(4)
	val flavor = header.int
	header.position(12)
	val numTables = header.short.toInt() and 0xFFFF
	if (numTables <= 0) return null
	val dirEnd = WOFF1_HEADER_SIZE + numTables * WOFF1_DIR_ENTRY_SIZE
	if (dirEnd > woff.size) return null

	val entries = ArrayList<WoffTableEntry>(numTables)
	var pos = WOFF1_HEADER_SIZE
	repeat(numTables) {
		val tagInt = header.getInt(pos)
		val tagUnsigned = tagInt.toLong() and 0xFFFFFFFFL
		val offset = header.getInt(pos + 4)
		val compLength = header.getInt(pos + 8)
		val origLength = header.getInt(pos + 12)
		val origChecksum = header.getInt(pos + 16)
		if (offset < 0 || compLength < 0 || origLength < 0 || offset.toLong() + compLength > woff.size) {
			return null
		}
		entries.add(WoffTableEntry(tagInt, tagUnsigned, offset, compLength, origLength, origChecksum))
		pos += WOFF1_DIR_ENTRY_SIZE
	}

	// SFNT 规范要求表记录按 tag 无符号升序排列
	entries.sortBy { it.tagUnsigned }

	val inflatedTables = ArrayList<ByteArray>(numTables)
	var totalDataSize = 0
	for ((_, _, offset, compLength, origLength) in entries) {
		val tableBytes = if (compLength < origLength) {
			val inflater = Inflater()
			try {
				inflater.setInput(woff, offset, compLength)
				val out = ByteArray(origLength)
				var written = 0
				while (written < origLength && !inflater.finished()) {
					val count = inflater.inflate(out, written, origLength - written)
					if (count == 0) {
						if (inflater.needsInput() || inflater.needsDictionary()) return null
					}
					written += count
				}
				if (written != origLength) return null
				out
			} catch (_: Exception) {
				return null
			} finally {
				inflater.end()
			}
		} else {
			woff.copyOfRange(offset, offset + origLength)
		}
		inflatedTables.add(tableBytes)
		val padded = (tableBytes.size + 3) and 3.inv()
		totalDataSize += padded
	}

	val headerSize = SFNT_HEADER_SIZE + numTables * SFNT_TABLE_RECORD_SIZE
	val output = ByteArray(headerSize + totalDataSize)
	val outBuf = ByteBuffer.wrap(output).order(ByteOrder.BIG_ENDIAN)

	val maxPow2 = Integer.highestOneBit(numTables)
	val searchRange = maxPow2 * 16
	val entrySelector = Integer.numberOfTrailingZeros(maxPow2)
	val rangeShift = numTables * 16 - searchRange

	outBuf.putInt(flavor)
	outBuf.putShort(numTables.toShort())
	outBuf.putShort(searchRange.toShort())
	outBuf.putShort(entrySelector.toShort())
	outBuf.putShort(rangeShift.toShort())

	var dataCursor = headerSize
	for (i in 0 until numTables) {
		val entry = entries[i]
		val data = inflatedTables[i]
		outBuf.putInt(entry.tagInt)
		outBuf.putInt(entry.origChecksum)
		outBuf.putInt(dataCursor)
		outBuf.putInt(data.size)
		System.arraycopy(data, 0, output, dataCursor, data.size)
		dataCursor += (data.size + 3) and 3.inv()
	}
	return output
}

private fun sha256Hex(input: String): String {
	val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
	return digest.joinToString("") { "%02x".format(it) }.take(24)
}

/**
 * 下载并缓存雨课堂动态混淆字体，返回可直接用于 Jetpack Compose `Text` 的原生 [FontFamily]。
 * 完全绕开 `WebView`，支持 TTF / OTF / TTC 及 WOFF1（纯 Kotlin 解码）。
 */
suspend fun loadYktDecryptFontFamily(
	context: Context,
	fontUrl: String,
): FontFamily? {
	memoryFontCache[fontUrl]?.let { return it }
	return withContext(Dispatchers.IO) {
		runCatching {
			val cacheDir = File(context.cacheDir, "ykt_fonts").apply { mkdirs() }
			val cachedFile = File(cacheDir, "${sha256Hex(fontUrl)}.sfnt")
			val sfntFile = if (cachedFile.isFile && cachedFile.length() > 0L) {
				cachedFile
			} else {
				val reqBuilder = Request.Builder()
					.url(fontUrl)
					.header("Referer", YKT_FONT_REFERER)
				val cookieHeader = runCatching {
					CookieManager(context).get(YKT_FONT_HOST)
				}.getOrNull()?.takeIf { it.isNotEmpty() }?.joinToString("; ")
				if (!cookieHeader.isNullOrBlank()) {
					reqBuilder.header("Cookie", cookieHeader)
				}
				val rawBytes = sharedFontHttpClient.newCall(reqBuilder.build()).execute().use { resp ->
					if (!resp.isSuccessful) return@withContext null
					resp.body.bytes()
				}
				val sfnt = convertFontBytesToSfnt(rawBytes) ?: return@withContext null
				val tmpFile = File(cacheDir, "${cachedFile.name}.tmp")
				tmpFile.writeBytes(sfnt)
				if (!tmpFile.renameTo(cachedFile)) {
					cachedFile.writeBytes(sfnt)
					tmpFile.delete()
				}
				cachedFile
			}
			val typeface = try {
				Typeface.createFromFile(sfntFile)
			} catch (e: Exception) {
				sfntFile.delete()
				throw e
			}
			FontFamily(typeface).also { memoryFontCache[fontUrl] = it }
		}.getOrNull()
	}
}

/** 纯 Compose 原生渲染块（避免 `WebView` 带来的无法滑动、闪退与白底问题） */
internal sealed interface YktContentBlock {
	data class Text(val annotated: AnnotatedString) : YktContentBlock
	data class Image(val url: String, val alt: String?) : YktContentBlock
}

private val BLOCK_TAGS = setOf("p", "div", "li", "tr", "h1", "h2", "h3", "h4", "h5", "h6", "blockquote", "pre")
private val IGNORED_TAGS = setOf("script", "style", "head", "meta", "link", "noscript", "title")

private data class YktSpanFlags(
	val encrypted: Boolean = false,
	val bold: Boolean = false,
	val italic: Boolean = false,
	val underline: Boolean = false,
	val superscript: Boolean = false,
	val subscript: Boolean = false,
)

/**
 * 使用 [Ksoup] 将雨课堂 HTML 解析为纯 Compose 渲染块：
 * - 对含 `xuetangx-com-encrypted-font` 类的节点仅对其文字挂载 [decryptFontFamily]
 * - 自动忽略所有内联白色背景与硬编码颜色
 * - 将 `<img>` 拆为独立图片块供原生 [YktRemoteImage] 与 [com.miyuyan.sysuer.view.ImageViewerDialog] 渲染
 */
internal fun parseYktHtmlBlocks(
	html: String,
	baseUri: String,
	decryptFontFamily: FontFamily?,
): List<YktContentBlock> {
	if (html.isBlank()) return emptyList()
	val doc = Ksoup.parseBodyFragment(html, baseUri)
	val blocks = mutableListOf<YktContentBlock>()
	var textBuilder = AnnotatedString.Builder()
	var lastChar: Char? = null

	fun appendText(text: String, style: SpanStyle? = null) {
		if (text.isEmpty()) return
		val start = textBuilder.length
		textBuilder.append(text)
		lastChar = text.last()
		if (style != null && style != SpanStyle()) {
			textBuilder.addStyle(style, start, textBuilder.length)
		}
	}

	fun flushText() {
		if (textBuilder.length > 0) {
			val built = textBuilder.toAnnotatedString()
			val trimmedStart = built.text.indexOfFirst { !it.isWhitespace() }
			val trimmedEnd = built.text.indexOfLast { !it.isWhitespace() }
			if (trimmedStart in 0..trimmedEnd) {
				blocks.add(YktContentBlock.Text(built.subSequence(trimmedStart, trimmedEnd + 1)))
			}
			textBuilder = AnnotatedString.Builder()
			lastChar = null
		}
	}

	fun ensureLineBreak() {
		if (lastChar != null && lastChar != '\n') {
			appendText("\n")
		}
	}

	fun walk(node: Node, flags: YktSpanFlags) {
		when (node) {
			is TextNode -> {
				val raw = node.getWholeText().replace('\u00A0', ' ')
				val collapsed = raw.replace(Regex("[ \\t\\r\\n]+"), " ")
				if (collapsed.isEmpty()) return
				val text = if (lastChar == null || lastChar == '\n') collapsed.trimStart() else collapsed
				if (text.isEmpty()) return
				val style = SpanStyle(
					fontFamily = if (flags.encrypted) decryptFontFamily else null,
					fontWeight = if (flags.bold) FontWeight.Bold else null,
					fontStyle = if (flags.italic) FontStyle.Italic else null,
					textDecoration = if (flags.underline) TextDecoration.Underline else null,
					baselineShift = when {
						flags.superscript -> BaselineShift.Superscript
						flags.subscript -> BaselineShift.Subscript
						else -> null
					},
					fontSize = if (flags.superscript || flags.subscript) 0.75.em else androidx.compose.ui.unit.TextUnit.Unspecified,
				)
				appendText(text, style)
			}
			is Element -> {
				val tag = node.tagName().lowercase()
				if (tag in IGNORED_TAGS) return
				if (tag == "br") {
					appendText("\n")
					return
				}
				if (tag == "img") {
					val rawSrc = node.attr("src").ifBlank { node.attr("data-src") }
					val absUrl = resolveYktUrl(if (rawSrc.startsWith("http") || rawSrc.startsWith("data:") || rawSrc.startsWith("//") || rawSrc.startsWith("/")) rawSrc else node.absUrl("src").ifBlank { rawSrc })
					if (!absUrl.isNullOrBlank()) {
						flushText()
						blocks.add(YktContentBlock.Image(url = absUrl, alt = node.attr("alt").takeIf { it.isNotBlank() }))
					}
					return
				}

				val nextFlags = flags.copy(
					encrypted = flags.encrypted ||
						node.hasClass("xuetangx-com-encrypted-font") ||
						node.attr("style").contains("exam-data-decrypt-font", ignoreCase = true),
					bold = flags.bold || tag == "strong" || tag == "b",
					italic = flags.italic || tag == "em" || tag == "i",
					underline = flags.underline || tag == "u",
					superscript = flags.superscript || tag == "sup",
					subscript = flags.subscript || tag == "sub",
				)
				val isBlock = tag in BLOCK_TAGS
				if (isBlock) {
					ensureLineBreak()
					if (tag == "li") appendText("• ")
				}
				node.childNodes().forEach { walk(it, nextFlags) }
				if (isBlock) {
					ensureLineBreak()
				}
			}
		}
	}

	doc.body().childNodes().forEach { walk(it, YktSpanFlags()) }
	flushText()
	return blocks
}
