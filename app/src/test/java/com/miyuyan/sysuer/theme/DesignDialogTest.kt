package com.miyuyan.sysuer.theme

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.miyuyan.sysuer.theme.design.DesignOverlayDefaults
import com.miyuyan.sysuer.theme.design.buildDialogActionRows
import com.miyuyan.sysuer.theme.design.resolveCouiDialogLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

	@Test
	fun resolveCouiDialogLayout_preventsButtonOverlapOnTabletAndCompactLandscape() {
		val portrait = resolveCouiDialogLayout(
			isLandscape = false,
			screenHeightDp = 840,
			actionCount = 4,
		)
		assertFalse(portrait.useAdaptiveDialog)
		assertEquals(4, portrait.maxActionRows)

		val tabletLandscape = resolveCouiDialogLayout(
			isLandscape = true,
			screenHeightDp = 800,
			actionCount = 4,
		)
		assertTrue(tabletLandscape.useAdaptiveDialog)
		assertTrue(tabletLandscape.centerPlacement)
		assertEquals(632, tabletLandscape.maxCardHeightDp)
		assertEquals(4, tabletLandscape.maxActionRows)

		val compactLandscapeManyActions = resolveCouiDialogLayout(
			isLandscape = true,
			screenHeightDp = 360,
			actionCount = 4,
		)
		assertTrue(compactLandscapeManyActions.useAdaptiveDialog)
		assertEquals(2, compactLandscapeManyActions.maxActionRows)
		assertEquals(2, buildDialogActionRows(listOf("a", "b", "c", "d"), maxRows = 2).size)
	}

	@Test
	fun overlayDefaults_keepCrossThemePaddingContractConsistent() {
		assertEquals(24.dp, DesignOverlayDefaults.DialogContentHorizontalPadding)
		assertEquals(16.dp, DesignOverlayDefaults.DialogContentToActionsSpacing)
		assertEquals(
			DesignOverlayDefaults.DialogContentToActionsSpacing,
			DesignOverlayDefaults.DialogContentBottomPadding + 4.dp,
		)
		assertEquals(
			DpSize(24.dp, 24.dp),
			DesignOverlayDefaults.DialogInsideMargin,
		)
		assertEquals(DpSize(0.dp, 0.dp), DesignOverlayDefaults.SheetBodyInsideMargin)
		assertEquals(16.dp, DesignOverlayDefaults.SheetHeaderHorizontalPadding)
		assertEquals(16.dp, DesignOverlayDefaults.SheetBottomPadding)
	}
}
