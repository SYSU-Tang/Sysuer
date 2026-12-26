package com.miyuyan.sysuer

import com.miyuyan.sysuer.ClassIsland.CourseState
import com.miyuyan.sysuer.home.CourseInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class ClassIslandTimerTest {

	private fun sampleCourse(
		name: String = "高等数学",
		date: String = "2026-12-26",
		startTime: String = "10:00",
		endTime: String = "11:40",
	) = CourseInfo(
			courseName = name,
			location = "东C301",
			date = date,
			startTime = startTime,
			endTime = endTime,
			startSection = 3,
			endSection = 4,
			useflag = "TD",
	)

	@Test
	fun calculateState_returnsNoClassToday_whenTodayIsEmpty() {
		val recent = listOf(sampleCourse(name = "线性代数", date = "2026-12-27"))
		val now = LocalDateTime.of(2026, 12, 26, 9, 0)

		val result = ClassIsland.calculateState(emptyList(), recent, now)

		assertEquals(CourseState.NO_CLASS_TODAY, result.state)
		assertEquals(now, result.now)
		assertEquals("线性代数", result.next?.courseName)
		assertEquals(0f, result.progress, 0.0001f)
		assertNull(ClassIsland.computeNextDelayMillis(result, now))
	}

	@Test
	fun calculateState_returnsNoClassToday_afterLastCourseEnds() {
		val today = listOf(sampleCourse(startTime = "10:00", endTime = "11:40"))
		val now = LocalDateTime.of(2026, 12, 26, 11, 40)

		val result = ClassIsland.calculateState(today, emptyList(), now)

		assertEquals(CourseState.NO_CLASS_TODAY, result.state)
		assertNull(result.current)
		assertNull(ClassIsland.computeNextDelayMillis(result, now))
	}

	@Test
	fun calculateState_returnsBreak_whenMoreThan30MinutesBeforeClass() {
		val today = listOf(sampleCourse(startTime = "10:00", endTime = "11:40"))
		val now = LocalDateTime.of(2026, 12, 26, 9, 15, 20)

		val result = ClassIsland.calculateState(today, emptyList(), now)

		assertEquals(CourseState.BREAK, result.state)
		assertEquals(44L, result.remainingMinutes)
		// 下次唤醒应精确对齐到 09:16:00（40 秒）
		assertEquals(40_000L, ClassIsland.computeNextDelayMillis(result, now))
	}

	@Test
	fun calculateState_returnsBeforeClass_within30Minutes() {
		val today = listOf(sampleCourse(startTime = "10:00", endTime = "11:40"))
		val now = LocalDateTime.of(2026, 12, 26, 9, 45, 10)

		val result = ClassIsland.calculateState(today, emptyList(), now)

		assertEquals(CourseState.BEFORE_CLASS, result.state)
		assertEquals(14L, result.remainingMinutes)
		// 普通课前对齐到整分钟 09:46:00（50 秒）
		assertEquals(50_000L, ClassIsland.computeNextDelayMillis(result, now))
	}

	@Test
	fun calculateState_usesSecondTick_inFinalMinuteBeforeClass() {
		val today = listOf(sampleCourse(startTime = "10:00", endTime = "11:40"))
		val now = LocalDateTime.of(2026, 12, 26, 9, 59, 30, 250_000_000)

		val result = ClassIsland.calculateState(today, emptyList(), now)

		assertEquals(CourseState.BEFORE_CLASS, result.state)
		assertEquals(29L, result.remainingSeconds)
		// 最后 1 分钟对齐到下一整秒 09:59:31.000
		assertEquals(750L, ClassIsland.computeNextDelayMillis(result, now))
	}

	@Test
	fun calculateState_returnsInClassAtExactStart_withConsistentMillisProgress() {
		val today = listOf(sampleCourse(startTime = "10:00", endTime = "11:40"))
		val start = LocalDateTime.of(2026, 12, 26, 10, 0, 0)
		val mid = LocalDateTime.of(2026, 12, 26, 10, 50, 0)

		val atStart = ClassIsland.calculateState(today, emptyList(), start)
		assertEquals(CourseState.IN_CLASS, atStart.state)
		assertEquals(0L, atStart.elapsedMillis)
		assertEquals(100L * 60_000L, atStart.totalMillis)
		assertEquals(0f, atStart.progress, 0.0001f)

		val atMid = ClassIsland.calculateState(today, emptyList(), mid)
		assertEquals(CourseState.IN_CLASS, atMid.state)
		assertEquals(50L * 60_000L, atMid.elapsedMillis)
		assertEquals(100L * 60_000L, atMid.totalMillis)
		assertEquals(0.5f, atMid.progress, 0.0001f)
		assertEquals(50L, atMid.remainingMinutes)
		assertEquals(50L * 60L, atMid.remainingSeconds)
		// 上课中普通时段按 30 秒对齐
		assertEquals(30_000L, ClassIsland.computeNextDelayMillis(atMid, mid))
	}

	@Test
	fun computeNextDelayMillis_hitsExactCountdownBoundaryDuringClass() {
		val today = listOf(sampleCourse(startTime = "10:00", endTime = "11:40"))
		val beforeCountdown = LocalDateTime.of(2026, 12, 26, 11, 38, 45)
		val inCountdown = LocalDateTime.of(2026, 12, 26, 11, 39, 15, 400_000_000)

		val beforeResult = ClassIsland.calculateState(today, emptyList(), beforeCountdown)
		// 距 11:39:00（进入最后 60 秒倒计时）和 11:39:00（30s 对齐）都是 15 秒
		assertEquals(15_000L, ClassIsland.computeNextDelayMillis(beforeResult, beforeCountdown))

		val countdownResult = ClassIsland.calculateState(today, emptyList(), inCountdown)
		assertEquals(44L, countdownResult.remainingSeconds)
		assertEquals(600L, ClassIsland.computeNextDelayMillis(countdownResult, inCountdown))
	}

	@Test
	fun calculateState_skipsMalformedCourseEntries() {
		val malformed = CourseInfo(
				courseName = "异常课程",
				location = "未知",
				date = "invalid-date",
				startTime = "99:99",
				endTime = "10:00",
				useflag = "TD",
		)
		val valid = sampleCourse(name = "正常课程", startTime = "10:00", endTime = "11:40")
		val now = LocalDateTime.of(2026, 12, 26, 10, 10)

		val result = ClassIsland.calculateState(listOf(malformed, valid), emptyList(), now)

		assertEquals(CourseState.IN_CLASS, result.state)
		assertNotNull(result.current)
		assertEquals("正常课程", result.current?.courseName)
	}
}
