package com.miyuyan.sysuer.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlToMarkdownTest {

	@Test
	fun convertsHeadingsParagraphsInlineStylesAndStripsNoise() {
		val html = """
			<style>body { color: red; }</style>
			<h2>通知标题</h2>
			<p>请各位同学<strong>务必&nbsp;注意</strong>截止时间。</p>
			<p>详情见<em>附件说明</em>。</p>
			<script>alert('x')</script>
		""".trimIndent()

		val md = htmlToMarkdown(html)

		assertFalse(md.contains("color: red"))
		assertFalse(md.contains("alert"))
		assertTrue(md.contains("## 通知标题"))
		assertTrue(md.contains("**务必 注意**"))
		assertTrue(md.contains("*附件说明*"))
	}

	@Test
	fun resolvesRelativeLinksAndFormatsLists() {
		val html = """
			<p>下载：<a href="/jwxt/file/a.pdf">附件1</a></p>
			<ol>
				<li>第一步</li>
				<li>第二步</li>
			</ol>
		""".trimIndent()

		val md = htmlToMarkdown(html, baseUri = "https://jwxt.sysu.edu.cn/")

		assertTrue(md.contains("[附件1](https://jwxt.sysu.edu.cn/jwxt/file/a.pdf)"))
		assertTrue(md.contains("1. 第一步"))
		assertTrue(md.contains("2. 第二步"))
	}

	@Test
	fun formatsTableWithColspanAndEscapesPipes() {
		val html = """
			<table>
				<tr><th>项目</th><th colspan="2">时间</th></tr>
				<tr><td>报名|确认</td><td>周一</td><td>周二</td></tr>
			</table>
		""".trimIndent()

		val expected = """
			| 项目 | 时间 |  |
			| --- | --- | --- |
			| 报名\|确认 | 周一 | 周二 |
		""".trimIndent()

		assertEquals(expected, htmlToMarkdown(html))
	}

	@Test
	fun preservesBase64DataImageWithoutWhitespace() {
		val html = """
			<p><img alt="示意图" src="data:image/png;base64,iVBORw0KGgo
			AAAANSUhEUg==" /></p>
		""".trimIndent()

		assertEquals("![示意图](data:image/png;base64,iVBORw0KGgoAAAANSUhEUg==)", htmlToMarkdown(html))
	}

	@Test
	fun encodesSpacesAndParenthesesInLinksAndImages() {
		val html = """
			<p><a href="https://jwxt.sysu.edu.cn/files/my notice (2026).pdf">下载通知</a></p>
			<p><img alt="图片" src="https://jwxt.sysu.edu.cn/img/a b(1).png" /></p>
		""".trimIndent()

		val md = htmlToMarkdown(html, baseUri = "https://jwxt.sysu.edu.cn/")

		assertTrue(md.contains("[下载通知](https://jwxt.sysu.edu.cn/files/my%20notice%20%282026%29.pdf)"))
		assertTrue(md.contains("![图片](https://jwxt.sysu.edu.cn/img/a%20b%281%29.png)"))
	}

	@Test
	fun returnsEmptyForBlankHtml() {
		assertEquals("", htmlToMarkdown("   "))
	}

	@Test
	fun resolvesDataSrcAndProtocolRelativeImages() {
		val html = """<p>题目</p><img data-src="/uploads/q.png" alt="q" /><img src="//img.ketangpai.com/a.jpg?x=1&amp;y=2" />"""
		val md = htmlToMarkdown(html, baseUri = "https://www.ketangpai.com/")
		assertTrue(md.contains("![q](https://www.ketangpai.com/uploads/q.png)"))
		assertTrue(md.contains("![](https://img.ketangpai.com/a.jpg?x=1&y=2)"))
	}

	@Test
	fun splitMarkdownImageBlocks_separatesTextAndImages() {
		val md = "第一段文字![图1](https://example.com/1.png)第二段![](https://example.com/2.jpg)"
		val blocks = splitMarkdownImageBlocks(md)
		assertEquals(4, blocks.size)
		assertEquals(MarkdownBlock.Text("第一段文字"), blocks[0])
		assertEquals(MarkdownBlock.Image("图1", "https://example.com/1.png"), blocks[1])
		assertEquals(MarkdownBlock.Text("第二段"), blocks[2])
		assertEquals(MarkdownBlock.Image("", "https://example.com/2.jpg"), blocks[3])
	}
}
