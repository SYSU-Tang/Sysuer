package com.miyuyan.sysuer.browser.data

import com.miyuyan.sysuer.api.toJsonArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScriptParserTest {

	@Test
	fun updateScriptByEntity_writesUnquotedMetadataPatterns() {
		val entity = JavaScriptEntity(
			title = "Test",
			matches = listOf("https://jwxt.sysu.edu.cn/*").toJsonArray(),
			excludes = listOf("https://jwxt.sysu.edu.cn/login*").toJsonArray(),
			script = "console.log('hi');",
		)

		val updated = ScriptParser.updateScriptByEntity(entity)
		assertTrue(updated.contains("// @match        https://jwxt.sysu.edu.cn/*"))
		assertTrue(updated.contains("// @exclude      https://jwxt.sysu.edu.cn/login*"))
		assertFalse(updated.contains("\"https://jwxt.sysu.edu.cn/*\""))
		assertFalse(updated.contains("\"https://jwxt.sysu.edu.cn/login*\""))
	}

	@Test
	fun getMatchingScripts_matchesUnquotedJsonArrayPatterns() {
		val entity = JavaScriptEntity(
			title = "Test",
			state = 1,
			matches = listOf("https://jwxt.sysu.edu.cn/*").toJsonArray(),
			excludes = listOf("https://jwxt.sysu.edu.cn/login*").toJsonArray(),
			script = "",
		)

		val matched = ScriptManager.getMatchingScripts("https://jwxt.sysu.edu.cn/home", listOf(entity))
		assertEquals(1, matched.size)

		val excluded = ScriptManager.getMatchingScripts("https://jwxt.sysu.edu.cn/login", listOf(entity))
		assertTrue(excluded.isEmpty())
	}
}
