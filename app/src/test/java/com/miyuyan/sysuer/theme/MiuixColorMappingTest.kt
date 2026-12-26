package com.miyuyan.sysuer.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.itos.coui.theme.CouiPresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

class MiuixColorMappingTest {
	@Test
	fun lightMapping_usesSoftContainersInsteadOfGarishDefaults() {
		val miuix = miuixLightColorScheme()
		val mapped = mapMiuixToMaterial3(miuix, lightColorScheme())

		assertEquals(miuix.tertiaryContainer, mapped.primaryContainer)
		assertEquals(miuix.onTertiaryContainer, mapped.onPrimaryContainer)
		assertNotEquals(miuix.primaryContainer, mapped.primaryContainer)
		assertNotEquals(miuix.secondaryContainer, mapped.secondaryContainer)
		assertNotEquals(miuix.onSecondaryContainer, mapped.onSecondaryContainer)
		assertEquals(miuix.surface, mapped.background)
		assertEquals(miuix.surfaceContainer, mapped.surfaceContainer)
		assertEquals(miuix.surfaceContainerHigh, mapped.surfaceVariant)
	}

	@Test
	fun darkMapping_usesSoftContainersInsteadOfGarishDefaults() {
		val miuix = miuixDarkColorScheme()
		val mapped = mapMiuixToMaterial3(miuix, darkColorScheme())

		assertEquals(miuix.tertiaryContainer, mapped.primaryContainer)
		assertEquals(miuix.onTertiaryContainer, mapped.onPrimaryContainer)
		assertNotEquals(miuix.primaryContainer, mapped.primaryContainer)
		assertNotEquals(miuix.secondaryContainer, mapped.secondaryContainer)
		assertNotEquals(miuix.onSecondaryContainer, mapped.onSecondaryContainer)
		assertEquals(miuix.surface, mapped.background)
		assertEquals(miuix.surfaceContainer, mapped.surfaceContainer)
		assertEquals(miuix.surfaceContainerHigh, mapped.surfaceVariant)
	}

	@Test
	fun couiMapping_replacesAllLegacyGreenContainers() {
		val baseLight = lightColorScheme()
		val mappedLight = mapCouiToMaterial3(CouiPresets.Light, baseLight, darkTheme = false)
		assertEquals(CouiPresets.Light.accent, mappedLight.primary)
		assertNotEquals(baseLight.primaryContainer, mappedLight.primaryContainer)
		assertNotEquals(baseLight.secondaryContainer, mappedLight.secondaryContainer)
		assertNotEquals(baseLight.surfaceVariant, mappedLight.surfaceVariant)
		assertEquals(CouiPresets.Light.background, mappedLight.background)

		val baseDark = darkColorScheme()
		val mappedDark = mapCouiToMaterial3(CouiPresets.Dark, baseDark, darkTheme = true)
		assertEquals(CouiPresets.Dark.accent, mappedDark.primary)
		assertNotEquals(baseDark.primaryContainer, mappedDark.primaryContainer)
		assertNotEquals(baseDark.secondaryContainer, mappedDark.secondaryContainer)
		assertNotEquals(baseDark.surfaceVariant, mappedDark.surfaceVariant)
		assertEquals(CouiPresets.Dark.background, mappedDark.background)
	}
}
