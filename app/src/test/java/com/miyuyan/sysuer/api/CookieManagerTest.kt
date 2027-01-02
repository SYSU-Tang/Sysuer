package com.miyuyan.sysuer.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CookieManagerTest {

	@Test
	fun isLoginPageUrl_detectsCasAndCommonLoginRoutes() {
		assertTrue(CookieManager.isLoginPageUrl("https://cas.sysu.edu.cn/cas/login?service=https%3A%2F%2Fjwxt.sysu.edu.cn%2Fjwxt%2F"))
		assertTrue(CookieManager.isLoginPageUrl("https://lms.sysu.edu.cn/login/index.php"))
		assertTrue(CookieManager.isLoginPageUrl("https://www.ketangpai.com/#/login"))
		assertTrue(CookieManager.isLoginPageUrl("https://www.yuketang.cn/web?next=/v2/web/index"))
		assertFalse(CookieManager.isLoginPageUrl("https://jwxt.sysu.edu.cn/jwxt/"))
		assertFalse(CookieManager.isLoginPageUrl("https://www.ketangpai.com/#/main"))
	}

	@Test
	fun extractCasServiceUrl_decodesServiceParameter() {
		val url = "https://cas.sysu.edu.cn/cas/login?service=https%3A%2F%2Fjwxt.sysu.edu.cn%2Fjwxt%2F"
		assertEquals("https://jwxt.sysu.edu.cn/jwxt/", CookieManager.extractCasServiceUrl(url))
		assertEquals(null, CookieManager.extractCasServiceUrl("https://lms.sysu.edu.cn/login/index.php"))
	}

	@Test
	fun extractMatchingHosts_matchesExactSubdomainAndCasServiceHost() {
		val stored = listOf("jwxt.sysu.edu.cn", "lms.sysu.edu.cn", "www.yuketang.cn")
		assertEquals(
			listOf("jwxt.sysu.edu.cn"),
			CookieManager.extractMatchingHosts(
				"https://cas.sysu.edu.cn/cas/login?service=https%3A%2F%2Fjwxt.sysu.edu.cn%2Fjwxt%2F",
				stored,
			),
		)
		assertEquals(
			listOf("lms.sysu.edu.cn"),
			CookieManager.extractMatchingHosts("https://lms.sysu.edu.cn/login/index.php", stored),
		)
		assertTrue(
			CookieManager.extractMatchingHosts("https://example.com/login", stored).isEmpty(),
		)
	}
}
