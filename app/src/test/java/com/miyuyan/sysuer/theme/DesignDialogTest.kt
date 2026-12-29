package com.miyuyan.sysuer.theme

import com.miyuyan.sysuer.theme.design.buildDialogActionRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignDialogTest {

	@Test
	fun buildDialogActionRows_layoutsAndCapsRowsSafely() {
		assertTrue(buildDialogActionRows(emptyList<String>()).isEmpty())
		assertEquals(listOf(listOf("a")), buildDialogActionRows(listOf("a")))
		assertEquals(listOf(listOf("cancel", "ok")), buildDialogActionRows(listOf("cancel", "ok")))
		assertEquals(
			listOf(listOf("a"), listOf("b"), listOf("c")),
			buildDialogActionRows(listOf("a", "b", "c")),
		)
		assertEquals(
			listOf(listOf("a"), listOf("b"), listOf("c"), listOf("d")),
			buildDialogActionRows(listOf("a", "b", "c", "d")),
		)

		val five = buildDialogActionRows(listOf("1", "2", "3", "4", "5"))
		assertEquals(4, five.size)
		assertEquals(listOf("1", "2", "3", "4", "5"), five.flatten())
		assertTrue(five.all { it.isNotEmpty() })

		val eight = buildDialogActionRows((1..8).map { "$it" })
		assertEquals(4, eight.size)
		assertEquals((1..8).map { "$it" }, eight.flatten())
	}
}
