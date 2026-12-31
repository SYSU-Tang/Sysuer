package com.miyuyan.sysuer.widget

import com.miyuyan.sysuer.api.jsonArrayOf
import com.miyuyan.sysuer.api.jsonObjectOf
import com.miyuyan.sysuer.view.shouldLoadMore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WidgetUpdateSchedulerTest {

	@Test
	fun shouldLoadMore_triggersAtThreeRemainingInvisibleItems() {
		assertFalse(shouldLoadMore(totalItemsCount = 0, lastVisibleIndex = 0))
		assertFalse(shouldLoadMore(totalItemsCount = 20, lastVisibleIndex = null))
		// total=20, indices 0..19: lastVisible=15 leaves 16,17,18,19 (4 invisible)
		assertFalse(shouldLoadMore(totalItemsCount = 20, lastVisibleIndex = 15))
		// lastVisible=16 leaves 17,18,19 (3 invisible) -> trigger!
		assertTrue(shouldLoadMore(totalItemsCount = 20, lastVisibleIndex = 16))
		assertTrue(shouldLoadMore(totalItemsCount = 20, lastVisibleIndex = 19))
	}

	@Test
	fun resolveNextUpdateDelayMillis_picksEarliestUpcomingCourseBoundary() {
		val now = LocalDateTime.of(2026, 12, 31, 9, 0)
		val data = jsonArrayOf(
			jsonObjectOf("code" to 200),
			jsonObjectOf("code" to 200),
			jsonObjectOf(
				"code" to 200,
				"data" to jsonArrayOf(
					jsonObjectOf("teachingDate" to "2026-12-31", "startTime" to "08:00", "endTime" to "08:45"),
					jsonObjectOf("teachingDate" to "2026-12-31", "startTime" to "10:00", "endTime" to "11:40"),
					jsonObjectOf("teachingDate" to "2026-12-31", "startTime" to "14:00", "endTime" to "15:40"),
				),
			),
		)
		assertEquals(60 * 60_000L, WidgetUpdateScheduler.resolveNextUpdateDelayMillis(data, now))
	}

	@Test
	fun resolveNextUpdateDelayMillis_fallsBackToNextMidnightWithMinimumFloor() {
		val now = LocalDateTime.of(2026, 12, 31, 23, 59, 50)
		val data = jsonArrayOf(jsonObjectOf("code" to 200), jsonObjectOf("code" to 200), jsonObjectOf("code" to 200))
		assertEquals(WidgetUpdateScheduler.MIN_SCHEDULE_DELAY_MILLIS, WidgetUpdateScheduler.resolveNextUpdateDelayMillis(data, now))
	}

	@Test
	fun shouldEnqueueImmediate_deduplicatesByTermAndDate() {
		val date = LocalDate.of(2099, 1, 1)
		assertTrue(WidgetUpdateScheduler.shouldEnqueueImmediate("2099-1", date))
		assertFalse(WidgetUpdateScheduler.shouldEnqueueImmediate("2099-1", date))
		assertTrue(WidgetUpdateScheduler.shouldEnqueueImmediate("2099-2", date))
		assertTrue(WidgetUpdateScheduler.shouldEnqueueImmediate("2099-1", date.plusDays(1)))
	}
}
