package com.miyuyan.sysuer.rainClass

import com.miyuyan.sysuer.api.parseJsonObjectOrEmpty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RainClassViewModelTest {

	@Test
	fun findFileUrl_findsDirectLinkInTopLevelField() {
		val contentInfo = parseJsonObjectOrEmpty(
			"""{"file_url": "https://cdn.yuketang.cn/courseware/lecture1.pdf"}"""
		)
		assertEquals(
			"https://cdn.yuketang.cn/courseware/lecture1.pdf",
			RainClassViewModel.findFileUrl(contentInfo)
		)
	}

	@Test
	fun findFileUrl_findsNestedLinkWithQueryAndFragment() {
		val contentInfo = parseJsonObjectOrEmpty(
			"""
			{
				"id": 123,
				"empty": null,
				"active": true,
				"page": "https://www.yuketang.cn/v2/web/lms/123/graph/456",
				"attachments": [
					{"name": "not-a-url.pdf"},
					{"url": "HTTPS://oss.example.com/files/chapter1.PPTX?token=abc#slide=2"}
				]
			}
			""".trimIndent()
		)
		assertEquals(
			"HTTPS://oss.example.com/files/chapter1.PPTX?token=abc#slide=2",
			RainClassViewModel.findFileUrl(contentInfo)
		)
	}

	@Test
	fun findFileUrl_returnsNullWhenNoDirectFileLinkExists() {
		val contentInfo = parseJsonObjectOrEmpty(
			"""
			{
				"id": 456,
				"url": "https://www.yuketang.cn/v2/web/lms/123/graph/456",
				"fake": "httpfoo.pdf",
				"relative": "files/test.pdf"
			}
			""".trimIndent()
		)
		assertNull(RainClassViewModel.findFileUrl(contentInfo))
	}
}
