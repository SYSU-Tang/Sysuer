package com.miyuyan.sysuer.api

import com.fleeksoft.ksoup.Ksoup
import com.fleeksoft.ksoup.nodes.Element
import com.fleeksoft.ksoup.nodes.Node
import com.fleeksoft.ksoup.nodes.TextNode

/** Markdown 块切分结果：将图片从段落文本中独立出来，避免内联渲染与文本行重叠 */
sealed interface MarkdownBlock {
	data class Text(val markdown: String) : MarkdownBlock
	data class Image(val alt: String, val url: String) : MarkdownBlock
}

private val MARKDOWN_IMAGE_REGEX = Regex("""!\[([^]]*)]\(([^)\s]+)\)""")

/** 将 Markdown 中的 `![alt](url)` 拆分为独立的文本块与图片块 */
fun splitMarkdownImageBlocks(markdown: String): List<MarkdownBlock> {
	if (markdown.isBlank()) return emptyList()
	val blocks = mutableListOf<MarkdownBlock>()
	var cursor = 0
	for (match in MARKDOWN_IMAGE_REGEX.findAll(markdown)) {
		if (match.range.first > cursor) {
			val before = markdown.substring(cursor, match.range.first).trim()
			if (before.isNotEmpty()) blocks.add(MarkdownBlock.Text(before))
		}
		val alt = match.groupValues[1]
		val url = match.groupValues[2]
		if (url.isNotBlank()) blocks.add(MarkdownBlock.Image(alt = alt, url = url))
		cursor = match.range.last + 1
	}
	if (cursor < markdown.length) {
		val tail = markdown.substring(cursor).trim()
		if (tail.isNotEmpty()) blocks.add(MarkdownBlock.Text(tail))
	}
	return blocks
}

/**
 * 使用 Ksoup 将 HTML 片段解析并重新排版为适合 [com.miyuyan.sysuer.browser.RichTextRoute] 展示的 Markdown。
 */
fun htmlToMarkdown(
	html: String,
	baseUri: String = "",
): String {
	if (html.isBlank()) return ""
	val document = Ksoup.parse(html, baseUri)
	val builder = StringBuilder()
	renderChildren(document.body(), builder, listDepth = 0, inTableCell = false)
	return normalizeMarkdown(builder.toString())
}

private val SKIPPED_TAGS = setOf("script", "style", "head", "meta", "link", "noscript", "title")

private fun renderChildren(
	parent: Node,
	out: StringBuilder,
	listDepth: Int,
	inTableCell: Boolean,
) {
	for (child in parent.childNodes()) {
		renderNode(child, out, listDepth, inTableCell)
	}
}

private fun renderNode(
	node: Node,
	out: StringBuilder,
	listDepth: Int,
	inTableCell: Boolean,
) {
	when (node) {
		is TextNode -> {
			val raw = node.getWholeText().replace('\u00A0', ' ')
			val collapsed = raw.replace(Regex("[ \\t\\r\\n]+"), " ")
			if (collapsed.isNotEmpty()) {
				// 避免行首残留多余空格
				val atLineStart = out.isEmpty() || out.last() == '\n'
				val text = if (atLineStart) collapsed.trimStart() else collapsed
				out.append(text)
			}
		}

		is Element -> {
			val tag = node.tagName().lowercase()
			if (tag in SKIPPED_TAGS) return

			when (tag) {
				"h1", "h2", "h3", "h4", "h5", "h6" -> {
					val level = tag[1] - '0'
					ensureBlankLine(out, inTableCell)
					if (!inTableCell) out.append("#".repeat(level)).append(' ')
					renderChildren(node, out, listDepth, inTableCell)
					ensureBlankLine(out, inTableCell)
				}

				"p", "div", "section", "article", "header", "footer", "main" -> {
					val inner = renderFragment(node, listDepth, inTableCell).trim()
					if (inner.isNotEmpty()) {
						ensureBlankLine(out, inTableCell)
						out.append(inner)
						ensureBlankLine(out, inTableCell)
					}
				}

				"br" -> {
					if (inTableCell) out.append(' ') else out.append('\n')
				}

				"hr" -> {
					if (!inTableCell) {
						ensureBlankLine(out, false)
						out.append("---")
						ensureBlankLine(out, false)
					}
				}

				"strong", "b" -> {
					wrapInline(node, out, "**", "**", listDepth, inTableCell)
				}

				"em", "i" -> {
					wrapInline(node, out, "*", "*", listDepth, inTableCell)
				}

				"s", "del", "strike" -> {
					wrapInline(node, out, "~~", "~~", listDepth, inTableCell)
				}

				"code" -> {
					val codeText = node.text().replace('\u00A0', ' ')
					if (codeText.isNotEmpty()) out.append('`').append(codeText).append('`')
				}

				"pre" -> {
					val codeText = node.text().trimEnd('\r', '\n')
					if (codeText.isNotEmpty()) {
						if (inTableCell) {
							out.append(codeText.replace('\n', ' '))
						} else {
							ensureBlankLine(out, false)
							out.append("```\n").append(codeText).append("\n```")
							ensureBlankLine(out, false)
						}
					}
				}

				"a" -> {
					val rawHref = node.attr("href").trim()
					val resolved = node.absUrl("href").ifBlank { rawHref }.trim()
					val href = encodeMarkdownUrl(resolved)
					val label = renderFragment(node, listDepth, inTableCell).trim()
					if (href.isNotEmpty() && !href.startsWith("javascript:", ignoreCase = true)) {
						val display = label.ifEmpty { resolved }
						out.append('[').append(display).append("](").append(href).append(')')
					} else if (label.isNotEmpty()) {
						out.append(label)
					}
				}

				"img" -> {
					val rawSrc = node.attr("src").ifBlank { node.attr("data-src") }.trim()
					val src = if (rawSrc.startsWith("data:", ignoreCase = true)) {
						// data URI 不能走 absUrl，且 base64 中可能含换行/空白导致 Markdown 图片语法解析失败
						rawSrc.replace(Regex("\\s+"), "")
					} else {
						val absSrc = node.absUrl("src").ifBlank { node.absUrl("data-src") }
						encodeMarkdownUrl(absSrc.ifBlank { rawSrc })
					}
					val alt = node.attr("alt").trim()
					if (src.isNotEmpty()) {
						out.append("![").append(alt).append("](").append(src).append(')')
					}
				}

				"ul" -> {
					if (listDepth == 0) ensureBlankLine(out, inTableCell)
					else ensureNewline(out, inTableCell)
					for (item in node.children()) {
						if (item.tagName().equals("li", ignoreCase = true)) {
							renderListItem(item, out, listDepth, orderedIndex = null, inTableCell)
						}
					}
					if (listDepth == 0) ensureBlankLine(out, inTableCell)
				}

				"ol" -> {
					if (listDepth == 0) ensureBlankLine(out, inTableCell)
					else ensureNewline(out, inTableCell)
					var index = 1
					for (item in node.children()) {
						if (item.tagName().equals("li", ignoreCase = true)) {
							renderListItem(item, out, listDepth, orderedIndex = index++, inTableCell)
						}
					}
					if (listDepth == 0) ensureBlankLine(out, inTableCell)
				}

				"blockquote" -> {
					val inner = renderFragment(node, listDepth, inTableCell).trim()
					if (inner.isNotEmpty()) {
						if (inTableCell) {
							out.append(inner)
						} else {
							ensureBlankLine(out, false)
							inner.lines().forEach { line ->
								out.append("> ").append(line).append('\n')
							}
							ensureBlankLine(out, false)
						}
					}
				}

				"table" -> {
					if (inTableCell) {
						out.append(renderFragment(node, listDepth, inTableCell = true))
					} else {
						renderTable(node, out)
					}
				}

				else -> {
					renderChildren(node, out, listDepth, inTableCell)
				}
			}
		}
	}
}

private fun renderFragment(
	node: Node,
	listDepth: Int,
	inTableCell: Boolean,
): String {
	val sb = StringBuilder()
	renderChildren(node, sb, listDepth, inTableCell)
	return sb.toString()
}

private fun wrapInline(
	node: Element,
	out: StringBuilder,
	prefix: String,
	suffix: String,
	listDepth: Int,
	inTableCell: Boolean,
) {
	val raw = renderFragment(node, listDepth, inTableCell)
	val trimmed = raw.trim()
	if (trimmed.isEmpty()) return
	val leading = raw.substringBefore(trimmed)
	val trailing = raw.substringAfter(trimmed)
	out.append(leading).append(prefix).append(trimmed).append(suffix).append(trailing)
}

private fun renderListItem(
	item: Element,
	out: StringBuilder,
	listDepth: Int,
	orderedIndex: Int?,
	inTableCell: Boolean,
) {
	if (inTableCell) {
		val text = renderFragment(item, listDepth + 1, true).trim()
		if (text.isNotEmpty()) {
			val marker = if (orderedIndex != null) "$orderedIndex. " else "- "
			out.append(marker).append(text).append(' ')
		}
		return
	}
	ensureNewline(out, false)
	val indent = "  ".repeat(listDepth)
	val marker = if (orderedIndex != null) "$orderedIndex. " else "- "
	out.append(indent).append(marker)
	val content = renderFragment(item, listDepth + 1, false).trim()
	out.append(content).append('\n')
}

private fun renderTable(table: Element, out: StringBuilder) {
	val rows = mutableListOf<List<String>>()
	val trElements = collectTableRows(table)
	for (tr in trElements) {
		val cells = mutableListOf<String>()
		for (cell in tr.children()) {
			val tag = cell.tagName().lowercase()
			if (tag != "td" && tag != "th") continue
			val text = renderFragment(cell, listDepth = 0, inTableCell = true)
				.replace('\n', ' ')
				.replace(Regex("[ \\t]+"), " ")
				.trim()
				.replace("|", "\\|")
			cells.add(text)
			val colspan = cell.attr("colspan").toIntOrNull()?.coerceAtLeast(1) ?: 1
			repeat(colspan - 1) { cells.add("") }
		}
		if (cells.isNotEmpty()) rows.add(cells)
	}
	if (rows.isEmpty()) return

	val columnCount = rows.maxOf { it.size }.coerceAtLeast(1)
	val normalizedRows = rows.map { row ->
		if (row.size < columnCount) row + List(columnCount - row.size) { "" } else row
	}

	ensureBlankLine(out, false)
	// GFM 表格要求至少一行表头和分隔行
	out.append("| ").append(normalizedRows.first().joinToString(" | ")).append(" |\n")
	out.append("| ").append(List(columnCount) { "---" }.joinToString(" | ")).append(" |\n")
	for (row in normalizedRows.drop(1)) {
		out.append("| ").append(row.joinToString(" | ")).append(" |\n")
	}
	ensureBlankLine(out, false)
}

private fun collectTableRows(table: Element): List<Element> {
	val result = mutableListOf<Element>()
	for (child in table.children()) {
		when (child.tagName().lowercase()) {
			"tr" -> result.add(child)
			"thead", "tbody", "tfoot" -> {
				for (grandChild in child.children()) {
					if (grandChild.tagName().equals("tr", ignoreCase = true)) {
						result.add(grandChild)
					}
				}
			}
		}
	}
	return result
}

private fun ensureNewline(out: StringBuilder, inTableCell: Boolean) {
	if (inTableCell) {
		if (out.isNotEmpty() && out.last() != ' ') out.append(' ')
		return
	}
	if (out.isNotEmpty() && out.last() != '\n') out.append('\n')
}

private fun ensureBlankLine(out: StringBuilder, inTableCell: Boolean) {
	if (inTableCell) {
		if (out.isNotEmpty() && out.last() != ' ') out.append(' ')
		return
	}
	if (out.isEmpty()) return
	trimTrailingSpaces(out)
	val len = out.length
	when {
		len >= 2 && out[len - 1] == '\n' && out[len - 2] == '\n' -> Unit
		out[len - 1] == '\n' -> out.append('\n')
		else -> out.append("\n\n")
	}
}

private fun trimTrailingSpaces(out: StringBuilder) {
	while (out.isNotEmpty() && (out.last() == ' ' || out.last() == '\t')) {
		out.deleteCharAt(out.length - 1)
	}
}

private fun encodeMarkdownUrl(raw: String): String =
	raw.trim()
		.replace("\r", "")
		.replace("\n", "")
		.replace(" ", "%20")
		.replace("(", "%28")
		.replace(")", "%29")

private fun normalizeMarkdown(raw: String): String {
	return raw
		.replace("\r\n", "\n")
		.replace('\r', '\n')
		.lines()
		.joinToString("\n") { it.trimEnd() }
		.replace(Regex("\n{3,}"), "\n\n")
		.trim()
}
