package com.miyuyan.sysuer.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class AppThemeColorTest {

	@Test
	fun defaultFallsBackToSysuGreen() {
		assertEquals(AppThemeColor.SYSU_GREEN, AppThemeColor.fromValue(null))
		assertEquals(AppThemeColor.SYSU_GREEN, AppThemeColor.fromValue(""))
		assertEquals(AppThemeColor.SYSU_GREEN, AppThemeColor.fromValue("unknown"))
	}

	@Test
	fun allValuesAreUniqueAndRoundTrip() {
		val values = AppThemeColor.entries.map { it.value }
		assertEquals(values.size, values.toSet().size)
		AppThemeColor.entries.forEach { option ->
			assertEquals(option, AppThemeColor.fromValue(option.value))
		}
	}

	@Test
	fun seedColorsMatchSchemePrimary() {
		AppThemeColor.entries.forEach { option ->
			assertEquals(option.colorScheme(false).primary, option.seedColor(false))
			assertEquals(option.colorScheme(true).primary, option.seedColor(true))
			assertEquals(option.colorScheme(false).onPrimary, option.onSeedColor(false))
			assertEquals(option.colorScheme(true).onPrimary, option.onSeedColor(true))
		}
		assertEquals(LightPrimary, AppThemeColor.SYSU_GREEN.seedColor(false))
		assertEquals(DarkPrimary, AppThemeColor.SYSU_GREEN.seedColor(true))
	}
}
