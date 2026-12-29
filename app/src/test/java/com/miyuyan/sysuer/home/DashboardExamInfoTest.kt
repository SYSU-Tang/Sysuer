package com.miyuyan.sysuer.home

import com.miyuyan.sysuer.api.jsonObjectOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardExamInfoTest {

	@Test
	fun isExamWeek_matchesOnly18And19() {
		assertTrue(isExamWeek("18"))
		assertTrue(isExamWeek(" 19 "))
		assertFalse(isExamWeek("17"))
		assertFalse(isExamWeek("20"))
		assertFalse(isExamWeek(""))
	}

	@Test
	fun buildExamNextInfo_prefersTodayThenUpcomingThenEmpty() {
		val today = jsonObjectOf(
			"examSubjectName" to "高等数学",
			"classroomNumber" to "东B201",
			"durationTime" to "09:00~11:00",
			"examDate" to "2027-01-10",
			"status" to "in",
		)
		val upcoming = jsonObjectOf(
			"examSubjectName" to "大学英语",
			"classroomNumber" to "西A102",
			"durationTime" to "14:00~16:00",
			"examDate" to "2027-01-12",
			"status" to "after",
		)
		val finished = jsonObjectOf(
			"examSubjectName" to "线性代数",
			"status" to "before",
		)

		val inExam = buildExamNextInfo(
			exams = listOf(finished, upcoming, today),
			noExamTodayTitle = "今天没有考试",
			noExamTitle = "没有考试",
			nextExamLabel = "下一场",
			locationLabel = "地点",
			timeLabel = "时间",
			dateLabel = "日期",
			noneText = "无",
		)
		assertEquals("高等数学", inExam["title"])
		assertEquals("东B201", inExam["地点"])
		assertEquals("09:00~11:00", inExam["时间"])
		assertEquals("2027-01-10", inExam["日期"])

		val nextExam = buildExamNextInfo(
			exams = listOf(finished, upcoming),
			noExamTodayTitle = "今天没有考试",
			noExamTitle = "没有考试",
			nextExamLabel = "下一场",
			locationLabel = "地点",
			timeLabel = "时间",
			dateLabel = "日期",
			noneText = "无",
		)
		assertEquals("今天没有考试", nextExam["title"])
		assertEquals("大学英语", nextExam["下一场"])
		assertEquals("西A102", nextExam["地点"])

		val emptyExam = buildExamNextInfo(
			exams = listOf(finished),
			noExamTodayTitle = "今天没有考试",
			noExamTitle = "没有考试",
			nextExamLabel = "下一场",
			locationLabel = "地点",
			timeLabel = "时间",
			dateLabel = "日期",
			noneText = "无",
		)
		assertEquals("没有考试", emptyExam["title"])
		assertEquals("无", emptyExam["下一场"])
	}
}
