package com.miyuyan.sysuer

import com.haibin.calendarview.LunarUtil
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LunarUtilTest {
	@Test
	fun solarToLunar_handlesMonth12Day30AndRange() {
		// 2027-02-05 is lunar 2026-12-29 (or 2026-12-30 depending on LUNAR_MONTH_DAYS table);
		// previously return@forEach continued into slot 12 and returned month 13 day 1.
		var date = LocalDate.of(2020, 1, 1)
		val end = LocalDate.of(2035, 12, 31)
		while (!date.isAfter(end)) {
			val lunar = LunarUtil.solarToLunar(date.year, date.monthValue, date.dayOfMonth)
			assertTrue("Invalid lunar month ${lunar[1]} for $date", lunar[1] in 1..12)
			assertTrue("Invalid lunar day ${lunar[2]} for $date", lunar[2] in 1..30)
			date = date.plusDays(1)
		}
		// Specifically verify 2027-02-05 round-trips without overflowing month 12.
		val target = LunarUtil.solarToLunar(2027, 2, 5)
		val back = LunarUtil.lunarToSolar(target[0], target[1], target[2], target[3] == 1)
		assertArrayEquals(intArrayOf(2027, 2, 5), intArrayOf(back[0], back[1], back[2]))
	}
}
