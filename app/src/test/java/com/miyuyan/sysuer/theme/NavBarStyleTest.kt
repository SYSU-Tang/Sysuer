package com.miyuyan.sysuer.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavBarStyleTest {
	@Test
	fun fromValue_mapsKnownValuesAndFallsBackToFollowTheme() {
		assertEquals(NavBarStyle.FOLLOW_THEME, NavBarStyle.fromValue("0"))
		assertEquals(NavBarStyle.MATERIAL3, NavBarStyle.fromValue("1"))
		assertEquals(NavBarStyle.LIQUID_GLASS, NavBarStyle.fromValue("2"))
		assertEquals(NavBarStyle.MIUIX, NavBarStyle.fromValue("3"))
		assertEquals(NavBarStyle.COUI, NavBarStyle.fromValue("4"))
		assertEquals(NavBarStyle.MIUIX_GLASS, NavBarStyle.fromValue("5"))
		assertEquals(NavBarStyle.FOLLOW_THEME, NavBarStyle.fromValue(null))
		assertEquals(NavBarStyle.FOLLOW_THEME, NavBarStyle.fromValue("bad"))
	}

	@Test
	fun followTheme_mapsStrictlyToActiveUiStyleWithApiFallback() {
		assertEquals(
			NavBarStyle.MATERIAL3,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.FOLLOW_THEME, UiStyle.MATERIAL3, sdkInt = 35),
		)
		assertEquals(
			NavBarStyle.MIUIX,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.FOLLOW_THEME, UiStyle.MIUIX, sdkInt = 28),
		)
		assertEquals(
			NavBarStyle.MIUIX_GLASS,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.FOLLOW_THEME, UiStyle.MIUIX_GLASS, sdkInt = 33),
		)
		assertEquals(
			NavBarStyle.MATERIAL3,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.FOLLOW_THEME, UiStyle.MIUIX_GLASS, sdkInt = 32),
		)
		assertEquals(
			NavBarStyle.COUI,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.FOLLOW_THEME, UiStyle.COUI, sdkInt = 34),
		)
		assertEquals(
			NavBarStyle.MATERIAL3,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.FOLLOW_THEME, UiStyle.COUI, sdkInt = 33),
		)
	}

	@Test
	fun explicitSelection_respectsCrossShellAndApiBoundaries() {
		assertFalse(NavBarStyle.LIQUID_GLASS.isSupported(sdkInt = 30))
		assertTrue(NavBarStyle.LIQUID_GLASS.isSupported(sdkInt = 31))
		assertFalse(NavBarStyle.COUI.isSupported(sdkInt = 33))
		assertTrue(NavBarStyle.COUI.isSupported(sdkInt = 34))

		assertEquals(
			NavBarStyle.COUI,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.COUI, UiStyle.MIUIX, sdkInt = 34),
		)
		assertEquals(
			NavBarStyle.MIUIX,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.MIUIX, UiStyle.MATERIAL3, sdkInt = 26),
		)
		assertEquals(
			NavBarStyle.MATERIAL3,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.COUI, UiStyle.COUI, sdkInt = 31),
		)
		assertEquals(
			NavBarStyle.MATERIAL3,
			NavBarStyle.resolveEffectiveStyle(NavBarStyle.LIQUID_GLASS, UiStyle.MATERIAL3, sdkInt = 30),
		)
	}
}
