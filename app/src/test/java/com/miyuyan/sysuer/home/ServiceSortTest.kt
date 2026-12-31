package com.miyuyan.sysuer.home

import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceSortTest {

	@Test
	fun indexKeyOf_handlesLatinDigitsAndChinese() {
		assertEquals("B", ServiceIndexHelper.indexKeyOf("bus"))
		assertEquals("G", ServiceIndexHelper.indexKeyOf("GPA Calculator"))
		assertEquals("#", ServiceIndexHelper.indexKeyOf("123"))
		assertEquals("#", ServiceIndexHelper.indexKeyOf("  "))
		assertEquals("X", ServiceIndexHelper.indexKeyOf("学籍"))
		assertEquals("K", ServiceIndexHelper.indexKeyOf("课表"))
	}

	@Test
	fun groupAlphabetically_ordersLettersBeforeHash() {
		val items = listOf(
			ServiceConfig(id = 1, name = "99 服务"),
			ServiceConfig(id = 2, name = "Zebra"),
			ServiceConfig(id = 3, name = "alpha"),
			ServiceConfig(id = 4, name = "Beta"),
		)
		val grouped = ServiceIndexHelper.groupAlphabetically(items)
		assertEquals(listOf("A", "B", "Z", "#"), grouped.map { it.first })
	}

	@Test
	fun categoryIndexKeys_disambiguatesDuplicateInitials() {
		val groups = listOf(
			"校园生活" to emptyList<ServiceConfig>(),
			"校内交通" to emptyList(),
			"学业" to emptyList(),
		)
		assertEquals(listOf("校园", "校内", "学"), ServiceIndexHelper.categoryIndexKeys(groups))
	}

	@Test
	fun resolveServiceColumns_adaptsToWidthWithMinimumFloor() {
		assertEquals(2, resolveServiceColumns(availableWidthDp = 280f, minItemWidthDp = SERVICE_MULTI_COL_MIN_WIDTH_DP, minColumns = 2))
		assertEquals(2, resolveServiceColumns(availableWidthDp = 320f, minItemWidthDp = SERVICE_MULTI_COL_MIN_WIDTH_DP, minColumns = 2))
		assertEquals(3, resolveServiceColumns(availableWidthDp = 500f, minItemWidthDp = SERVICE_MULTI_COL_MIN_WIDTH_DP, minColumns = 2))
		assertEquals(4, resolveServiceColumns(availableWidthDp = 660f, minItemWidthDp = SERVICE_MULTI_COL_MIN_WIDTH_DP, minColumns = 2))
		assertEquals(3, resolveServiceColumns(availableWidthDp = 320f, minItemWidthDp = SERVICE_GRID_MIN_WIDTH_DP, minColumns = 3))
		assertEquals(4, resolveServiceColumns(availableWidthDp = 420f, minItemWidthDp = SERVICE_GRID_MIN_WIDTH_DP, minColumns = 3))
		assertEquals(6, resolveServiceColumns(availableWidthDp = 640f, minItemWidthDp = SERVICE_GRID_MIN_WIDTH_DP, minColumns = 3))
	}
}
