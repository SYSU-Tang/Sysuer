package com.miyuyan.sysuer.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiStyleTest {
	@Test
	fun fromValue_mapsKnownValuesAndFallsBackToAuto() {
		assertEquals(UiStyle.AUTO, UiStyle.fromValue("0"))
		assertEquals(UiStyle.MATERIAL3, UiStyle.fromValue("1"))
		assertEquals(UiStyle.MIUIX, UiStyle.fromValue("2"))
		assertEquals(UiStyle.COUI, UiStyle.fromValue("3"))
		assertEquals(UiStyle.MIUIX_GLASS, UiStyle.fromValue("4"))
		assertEquals(UiStyle.AUTO, UiStyle.fromValue(null))
		assertEquals(UiStyle.AUTO, UiStyle.fromValue("unknown"))
	}

	@Test
	fun detectDeviceStyle_identifiesXiaomiOplusAndFallback() {
		assertEquals(
			UiStyle.MIUIX,
			UiStyle.detectDeviceStyle(
				manufacturer = "Xiaomi",
				brand = "Redmi",
				hasHyperOsOrMiuiProp = false,
				hasColorOsProp = false,
				sdkInt = 30,
			),
		)
		assertEquals(
			UiStyle.MIUIX,
			UiStyle.detectDeviceStyle(
				manufacturer = "Generic",
				brand = "Generic",
				hasHyperOsOrMiuiProp = true,
				hasColorOsProp = false,
				sdkInt = 28,
			),
		)
		assertEquals(
			UiStyle.COUI,
			UiStyle.detectDeviceStyle(
				manufacturer = "OPPO",
				brand = "OnePlus",
				hasHyperOsOrMiuiProp = false,
				hasColorOsProp = false,
				sdkInt = 34,
			),
		)
		assertEquals(
			UiStyle.MATERIAL3,
			UiStyle.detectDeviceStyle(
				manufacturer = "OPPO",
				brand = "realme",
				hasHyperOsOrMiuiProp = false,
				hasColorOsProp = true,
				sdkInt = 30,
			),
		)
		assertEquals(
			UiStyle.MATERIAL3,
			UiStyle.detectDeviceStyle(
				manufacturer = "Google",
				brand = "google",
				hasHyperOsOrMiuiProp = false,
				hasColorOsProp = false,
				sdkInt = 35,
			),
		)
	}

	@Test
	fun couiSupportAndFallback_respectsAndroid12Boundary() {
		assertFalse(UiStyle.COUI.isSupported(sdkInt = 30))
		assertTrue(UiStyle.COUI.isSupported(sdkInt = 31))
		assertTrue(UiStyle.MIUIX.isSupported(sdkInt = 26))
		assertTrue(UiStyle.MATERIAL3.isSupported(sdkInt = 26))

		assertEquals(
			UiStyle.MATERIAL3,
			UiStyle.resolveEffectiveStyle(UiStyle.COUI, sdkInt = 30, deviceStyle = UiStyle.MATERIAL3),
		)
		assertEquals(
			UiStyle.COUI,
			UiStyle.resolveEffectiveStyle(UiStyle.COUI, sdkInt = 31, deviceStyle = UiStyle.MATERIAL3),
		)
		assertEquals(
			UiStyle.MIUIX,
			UiStyle.resolveEffectiveStyle(UiStyle.AUTO, sdkInt = 31, deviceStyle = UiStyle.MIUIX),
		)
	}

	@Test
	fun miuixGlassSupportAndFallback_respectsAndroid13Boundary() {
		assertFalse(UiStyle.MIUIX_GLASS.isSupported(sdkInt = 32))
		assertTrue(UiStyle.MIUIX_GLASS.isSupported(sdkInt = 33))

		assertEquals(
			UiStyle.MATERIAL3,
			UiStyle.resolveEffectiveStyle(UiStyle.MIUIX_GLASS, sdkInt = 32, deviceStyle = UiStyle.MATERIAL3),
		)
		assertEquals(
			UiStyle.MIUIX_GLASS,
			UiStyle.resolveEffectiveStyle(UiStyle.MIUIX_GLASS, sdkInt = 33, deviceStyle = UiStyle.MATERIAL3),
		)
	}

	@Test
	fun detectDeviceStyle_selectsHyperOs3Or4ByVersion() {
		assertEquals(
			UiStyle.MIUIX,
			UiStyle.detectDeviceStyle(
				manufacturer = "Xiaomi",
				brand = "Xiaomi",
				hasHyperOsOrMiuiProp = true,
				sdkInt = 35,
				hyperOsVersionName = "OS3.0",
			),
		)
		assertEquals(
			UiStyle.MIUIX_GLASS,
			UiStyle.detectDeviceStyle(
				manufacturer = "Xiaomi",
				brand = "Xiaomi",
				hasHyperOsOrMiuiProp = true,
				sdkInt = 35,
				hyperOsVersionName = "OS4.0",
			),
		)
		assertEquals(
			UiStyle.MIUIX,
			UiStyle.detectDeviceStyle(
				manufacturer = "Xiaomi",
				brand = "Xiaomi",
				hasHyperOsOrMiuiProp = true,
				sdkInt = 32,
				hyperOsVersionName = "OS4.0",
			),
		)
		assertEquals(3, UiStyle.parseHyperOsMajorVersion("OS3.0.12.0"))
		assertEquals(4, UiStyle.parseHyperOsMajorVersion("OS4.0"))
	}

	@Test
	fun isSharedAnimationAllowed_disablesWhenOffOrDualPane() {
		assertTrue(isSharedAnimationAllowed(enabledByUser = true, isDualPane = false))
		assertFalse(isSharedAnimationAllowed(enabledByUser = false, isDualPane = false))
		assertFalse(isSharedAnimationAllowed(enabledByUser = true, isDualPane = true))
		assertFalse(isSharedAnimationAllowed(enabledByUser = false, isDualPane = true))
	}
}
