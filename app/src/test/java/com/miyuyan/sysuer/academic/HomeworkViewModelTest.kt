package com.miyuyan.sysuer.academic

import com.miyuyan.sysuer.api.parseJsonObjectOrEmpty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeworkViewModelTest {

	@Test
	fun isKetangpaiHomeworkTodo_filtersHomeworkOnly() {
		assertTrue(HomeworkViewModel.isKetangpaiHomeworkTodo(parseJsonObjectOrEmpty("""{"contenttypename":"作业"}""")))
		assertTrue(HomeworkViewModel.isKetangpaiHomeworkTodo(parseJsonObjectOrEmpty("""{"contenttype":"4"}""")))
		assertTrue(HomeworkViewModel.isKetangpaiHomeworkTodo(parseJsonObjectOrEmpty("""{"contenttype":1}""")))
		assertFalse(HomeworkViewModel.isKetangpaiHomeworkTodo(parseJsonObjectOrEmpty("""{"contenttypename":"公告","contenttype":"7"}""")))
	}

	@Test
	fun isInCurrentAcademicYear_filtersPreviousYearBySemesterCourseAndDate() {
		val currentIds = setOf("c_2026_1", "c_2026_2")

		// Matches latest academic year via courseId
		assertTrue(
			HomeworkViewModel.isInCurrentAcademicYear(
				parseJsonObjectOrEmpty("""{"courseid":"c_2026_1","endtime":"1790000000"}"""),
				latestAcademicYear = "2026-2027",
				currentYearCourseIds = currentIds,
			),
		)
		// Previous year courseId rejected
		assertFalse(
			HomeworkViewModel.isInCurrentAcademicYear(
				parseJsonObjectOrEmpty("""{"courseid":"c_2025_1","endtime":"1750000000"}"""),
				latestAcademicYear = "2026-2027",
				currentYearCourseIds = currentIds,
			),
		)
		// Explicit semester field takes priority
		assertFalse(
			HomeworkViewModel.isInCurrentAcademicYear(
				parseJsonObjectOrEmpty("""{"semester":"2025-2026","courseid":"c_2026_1"}"""),
				latestAcademicYear = "2026-2027",
				currentYearCourseIds = currentIds,
			),
		)
		// Fallback date check when courseId list unavailable
		assertFalse(
			HomeworkViewModel.isInCurrentAcademicYear(
				parseJsonObjectOrEmpty("""{"endtime":"1750000000"}"""), // 2025-06
				latestAcademicYear = "2026-2027",
				currentYearCourseIds = emptySet(),
			),
		)
		assertTrue(
			HomeworkViewModel.isInCurrentAcademicYear(
				parseJsonObjectOrEmpty("""{"endtime":"1790000000"}"""), // 2026-09
				latestAcademicYear = "2026-2027",
				currentYearCourseIds = emptySet(),
			),
		)
	}

	@Test
	fun isRainClassHomeworkActivity_includesLeafAndStudyLogHomeworkTypes() {
		assertTrue(HomeworkViewModel.isRainClassHomeworkActivity(parseJsonObjectOrEmpty("""{"leaf_type":6}""")))
		assertTrue(HomeworkViewModel.isRainClassHomeworkActivity(parseJsonObjectOrEmpty("""{"leaf_type":5}""")))
		assertTrue(HomeworkViewModel.isRainClassHomeworkActivity(parseJsonObjectOrEmpty("""{"type":19}""")))
		assertTrue(HomeworkViewModel.isRainClassHomeworkActivity(parseJsonObjectOrEmpty("""{"type":5}""")))
		assertTrue(HomeworkViewModel.isRainClassHomeworkActivity(parseJsonObjectOrEmpty("""{"title":"第一章作业"}""")))
		assertFalse(HomeworkViewModel.isRainClassHomeworkActivity(parseJsonObjectOrEmpty("""{"type":16,"title":"绪论课件"}""")))
	}

	@Test
	fun cookieManagerHelpers_normalizeUrlAndAppendPath() {
		assertEquals(
			"https://lms.sysu.edu.cn/",
			com.miyuyan.sysuer.api.CookieManager.normalizeWebViewCookieUrl("lms.sysu.edu.cn"),
		)
		assertEquals(
			"https://sysu.edu.cn/",
			com.miyuyan.sysuer.api.CookieManager.normalizeWebViewCookieUrl(".sysu.edu.cn"),
		)
		assertEquals(
			"https://www.yuketang.cn/",
			com.miyuyan.sysuer.api.CookieManager.normalizeWebViewCookieUrl("https://www.yuketang.cn"),
		)
		assertEquals(
			"sessionid=abc; Path=/",
			com.miyuyan.sysuer.api.CookieManager.prepareCookieForWebView("sessionid=abc"),
		)
		assertEquals(
			"MoodleSession=xyz; path=/; secure",
			com.miyuyan.sysuer.api.CookieManager.prepareCookieForWebView("MoodleSession=xyz; path=/; secure"),
		)
		assertEquals(null, com.miyuyan.sysuer.api.CookieManager.prepareCookieForWebView("  "))
	}

	@Test
	fun matchesOverdueFilter_handlesAllActiveAndOverdue() {
		assertTrue(HomeworkViewModel.matchesOverdueFilter(isOverdue = false, filterIndex = 0))
		assertTrue(HomeworkViewModel.matchesOverdueFilter(isOverdue = true, filterIndex = 0))
		assertTrue(HomeworkViewModel.matchesOverdueFilter(isOverdue = false, filterIndex = 1))
		assertFalse(HomeworkViewModel.matchesOverdueFilter(isOverdue = true, filterIndex = 1))
		assertFalse(HomeworkViewModel.matchesOverdueFilter(isOverdue = false, filterIndex = 2))
		assertTrue(HomeworkViewModel.matchesOverdueFilter(isOverdue = true, filterIndex = 2))
	}

	@Test
	fun collectAndMergeRainClassHomeworkLeaves_includesCompletedAndEnrichesFromTodo() {
		val chapters = listOf(
			parseJsonObjectOrEmpty(
				"""
				{
					"section_leaf_list": [
						{"id": 101, "name": "课件1", "leaf_type": 3},
						{"id": 201, "name": "作业1", "leaf_type": 6, "score_deadline": 1700000000000},
						{
							"id": 300,
							"name": "测验组",
							"leaf_list": [
								{"id": 202, "name": "期中试卷", "leaf_type": 5},
								{"id": 201, "name": "作业1", "leaf_type": 6}
							]
						}
					]
				}
				""".trimIndent(),
			),
		)
		val leaves = HomeworkViewModel.collectRainClassHomeworkLeaves(chapters)
		assertEquals(2, leaves.size)
		assertEquals(201L, leaves[0]["id"].toString().toLong())
		assertEquals(202L, leaves[1]["id"].toString().toLong())

		val todos = listOf(
			parseJsonObjectOrEmpty("""{"leaf_id": 201, "deadline": 1790000000000, "is_expired": false}"""),
			parseJsonObjectOrEmpty("""{"leaf_id": 203, "title": "随堂作业", "leaf_type": 6}"""),
		)
		val merged = HomeworkViewModel.mergeRainClassHomeworkActivities(leaves, todos)
		assertEquals(3, merged.size)
		assertEquals("1790000000000", merged[0]["deadline"].toString())
		assertEquals("作业1", merged[0]["name"].toString().trim('"'))
		assertEquals("202", merged[1]["id"].toString())
		assertEquals("203", merged[2]["leaf_id"].toString())
	}
}
