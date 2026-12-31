package com.miyuyan.sysuer.api

import org.junit.Assert.assertEquals
import org.junit.Test

class HttpManagerTest {

	@Test
	fun formatAcceptLanguage_expandsPrimaryAndDecaysWeights() {
		assertEquals("zh-CN,zh;q=0.9", HttpManager.formatAcceptLanguage(listOf("zh-CN")))
		assertEquals("en", HttpManager.formatAcceptLanguage(listOf("en")))
		assertEquals("en-US,en;q=0.9", HttpManager.formatAcceptLanguage(listOf("en-US")))
		assertEquals(
			"zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7",
			HttpManager.formatAcceptLanguage(listOf("zh-CN", "en-US")),
		)
	}

	@Test
	fun formatAcceptLanguage_normalizesUnderscoresAndDeduplicates() {
		assertEquals(
			"zh-CN,zh;q=0.9",
			HttpManager.formatAcceptLanguage(listOf("zh_CN", "zh-CN", "zh", "")),
		)
		assertEquals("", HttpManager.formatAcceptLanguage(emptyList()))
	}
}
