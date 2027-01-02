package com.miyuyan.sysuer.ketangpai

import com.miyuyan.sysuer.api.parseJsonElement
import com.miyuyan.sysuer.api.parseJsonObjectOrEmpty
import com.miyuyan.sysuer.model.KetangpaiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KetangpaiViewModelTest {

	@Test
	fun isUnauthorized_detects20003AndExpiredMessage() {
		assertTrue(
			KetangpaiModel.isUnauthorized(
				parseJsonObjectOrEmpty("""{"status":0,"code":20003,"message":"帐号登陆已过期，请重新登陆","data":[]}""")
			)
		)
		assertTrue(
			KetangpaiModel.isUnauthorized(
				parseJsonObjectOrEmpty("""{"status":0,"code":999,"message":"用户未登录"}""")
			)
		)
		assertFalse(
			KetangpaiModel.isUnauthorized(
				parseJsonObjectOrEmpty("""{"status":1,"code":10000,"message":"访问成功","data":{}}""")
			)
		)
		assertFalse(
			KetangpaiModel.isUnauthorized(
				parseJsonObjectOrEmpty("""{"status":0,"code":36002,"message":"课堂id不能为空","data":{}}""")
			)
		)
	}

	@Test
	fun extractList_handlesDirectArrayAndWrappedObjects() {
		val arrayElem = parseJsonElement("""[{"id":"1"},{"id":"2"}]""")
		assertEquals(2, KetangpaiViewModel.extractList(arrayElem).size)

		val listObj = parseJsonElement("""{"list":[{"id":"a"}],"total":1}""")
		assertEquals(1, KetangpaiViewModel.extractList(listObj).size)

		val listsObj = parseJsonElement("""{"lists":[{"id":"b"},{"id":"c"},{"id":"d"}]}""")
		assertEquals(3, KetangpaiViewModel.extractList(listsObj).size)

		assertTrue(KetangpaiViewModel.extractList(null).isEmpty())
	}

	@Test
	fun formatTimestamp_supportsSecondsAndMilliseconds() {
		val sec = KetangpaiViewModel.formatTimestamp(1700000000L)
		val ms = KetangpaiViewModel.formatTimestamp(1700000000000L)
		assertEquals(sec, ms)
		assertEquals("", KetangpaiViewModel.formatTimestamp(0L))
		assertEquals("", KetangpaiViewModel.formatTimestamp(null))
	}

	@Test
	fun getCourseSubtitle_joinsNonBlankSemesterAndTerm() {
		val full = parseJsonObjectOrEmpty("""{"semester":"2026-2027","term":"第一学期"}""")
		assertEquals("2026-2027 第一学期", KetangpaiViewModel.getCourseSubtitle(full))

		val numeric = parseJsonObjectOrEmpty("""{"semester":"2026-2027","term":"1"}""")
		assertEquals("2026-2027 第1学期", KetangpaiViewModel.getCourseSubtitle(numeric))

		val onlySemester = parseJsonObjectOrEmpty("""{"semester":"2026-2027","term":""}""")
		assertEquals("2026-2027", KetangpaiViewModel.getCourseSubtitle(onlySemester))
	}

	@Test
	fun normalizeUrl_resolvesRelativeAndProtocolRelativePaths() {
		assertEquals(
			"https://www.ketangpai.com/Public/Common/img/40/38.png",
			KetangpaiViewModel.normalizeUrl("/Public/Common/img/40/38.png"),
		)
		assertEquals(
			"https://assets.ketangpai.com/theme/min/07.jpg",
			KetangpaiViewModel.normalizeUrl("//assets.ketangpai.com/theme/min/07.jpg"),
		)
		assertEquals(
			"https://img.ketangpai.com/a.jpg",
			KetangpaiViewModel.normalizeUrl("https://img.ketangpai.com/a.jpg"),
		)
		assertEquals(null, KetangpaiViewModel.normalizeUrl("  "))
	}

	@Test
	fun buildSubmitHomeworkPayload_joinsNonBlankIdsAndTrimsComment() {
		val payload = KetangpaiViewModel.buildSubmitHomeworkPayload(
			homeworkId = "hw_123",
			attachmentIds = listOf("f1", "", "f2"),
			comment = "  done  ",
		)
		assertEquals("hw_123", payload["homeworkid"].toString().trim('"'))
		assertEquals("f1|f2", payload["attachment"].toString().trim('"'))
		assertEquals("done", payload["comment"].toString().trim('"'))
	}

	@Test
	fun resolveHomeworkStatusCode_handlesStringAndIntFields() {
		assertEquals("2", KetangpaiViewModel.resolveHomeworkStatusCode(parseJsonObjectOrEmpty("""{"mstatus":"2"}""")))
		assertEquals("0", KetangpaiViewModel.resolveHomeworkStatusCode(parseJsonObjectOrEmpty("""{"mstatus":0}""")))
		assertEquals("", KetangpaiViewModel.resolveHomeworkStatusCode(parseJsonObjectOrEmpty("""{}""")))
	}

	@Test
	fun isHomeworkOverdue_supportsSecondsAndMilliseconds() {
		val now = 1_700_000_000_000L
		assertTrue(KetangpaiViewModel.isHomeworkOverdue(1_699_999_999L, now))
		assertTrue(KetangpaiViewModel.isHomeworkOverdue(1_699_999_999_000L, now))
		assertFalse(KetangpaiViewModel.isHomeworkOverdue(1_700_000_001L, now))
		assertFalse(KetangpaiViewModel.isHomeworkOverdue(0L, now))
		assertFalse(KetangpaiViewModel.isHomeworkOverdue(null, now))
	}

	@Test
	fun formatAttachmentMeta_fallsBackToFilenameExtension() {
		val full = parseJsonObjectOrEmpty("""{"ext_type":"pdf","size":"1.2 MB","name":"a.pdf"}""")
		assertEquals("PDF · 1.2 MB", KetangpaiViewModel.formatAttachmentMeta(full))

		val fallback = parseJsonObjectOrEmpty("""{"name":"report.docx","size":"24 KB"}""")
		assertEquals("DOCX · 24 KB", KetangpaiViewModel.formatAttachmentMeta(fallback))
	}

	@Test
	fun isCoursewareFolder_detectsFolderAndChapterTypes() {
		assertTrue(KetangpaiViewModel.isCoursewareFolder(parseJsonObjectOrEmpty("""{"item_type":"3"}""")))
		assertTrue(KetangpaiViewModel.isCoursewareFolder(parseJsonObjectOrEmpty("""{"item_type":2}""")))
		assertFalse(KetangpaiViewModel.isCoursewareFolder(parseJsonObjectOrEmpty("""{"item_type":"1"}""")))
		assertFalse(KetangpaiViewModel.isCoursewareFolder(parseJsonObjectOrEmpty("""{}""")))
	}

	@Test
	fun isImageAttachment_matchesCommonExtensions() {
		assertTrue(KetangpaiViewModel.isImageAttachment(parseJsonObjectOrEmpty("""{"ext_type":"PNG"}""")))
		assertTrue(KetangpaiViewModel.isImageAttachment(parseJsonObjectOrEmpty("""{"name":"diagram.jpeg"}""")))
		assertTrue(KetangpaiViewModel.isImageAttachment(parseJsonObjectOrEmpty("""{"isPic":1,"name":"photo"}""")))
		assertTrue(KetangpaiViewModel.isImageAttachment(parseJsonObjectOrEmpty("""{"ext":"webp"}""")))
		assertFalse(KetangpaiViewModel.isImageAttachment(parseJsonObjectOrEmpty("""{"name":"slides.pdf"}""")))
	}

	@Test
	fun extractHandupSubmission_unwrapsDoubleNestedData() {
		val doubleNested = parseJsonObjectOrEmpty(
			"""
			{
			  "status": 1,
			  "code": 10000,
			  "data": {
			    "data": {
			      "mstatus": "1",
			      "attachment": [{"fileid": "f1", "url": "https://img.example/a.jpg", "isPic": 1}]
			    },
			    "homework": {
			      "title": "Lab 1",
			      "fullscore": "100"
			    }
			  }
			}
			""".trimIndent(),
		)
		val sub = KetangpaiViewModel.extractHandupSubmission(doubleNested)
		val hw = KetangpaiViewModel.extractHandupHomeworkInfo(doubleNested)
		assertEquals("1", sub?.let { KetangpaiViewModel.resolveHomeworkStatusCode(it) })
		assertEquals("Lab 1", hw?.get("title")?.toString()?.trim('"'))
		assertEquals("https://img.example/a.jpg", KetangpaiViewModel.resolveAttachmentUrl(
			parseJsonObjectOrEmpty("""{"url":"https://img.example/a.jpg"}"""),
		))
	}

	@Test
	fun extractAttendanceListAndSummary_parsesSummaryApiShape() {
		val dataObj = parseJsonObjectOrEmpty(
			"""
			{
			  "status": 1,
			  "data": [
			    {"id": "a1", "title": "2026.06.25", "type": "3", "state": "0", "signTime": "1782353103"},
			    {"id": "a2", "title": "2026.06.18", "type": "3", "state": "2", "signTime": "1781748348"}
			  ],
			  "total": 14,
			  "attenceCount": 12,
			  "lateCount": 1,
			  "absentCount": 0,
			  "pleaseCount": 1,
			  "totalPleaseCount": 1,
			  "leaveEarlyCount": 0
			}
			""".trimIndent(),
		)
		val list = KetangpaiViewModel.extractAttendanceList(dataObj)
		assertEquals(2, list.size)
		val summary = KetangpaiViewModel.extractAttendanceSummary(dataObj)
		assertEquals(AttendanceSummary(total = 14, present = 12, late = 1, absent = 0, leave = 1, leaveEarly = 0), summary)

		val fallbackObj = parseJsonObjectOrEmpty("""{"data":[{"id":"a1"}],"pleaseCount":2}""")
		val fallbackSummary = KetangpaiViewModel.extractAttendanceSummary(fallbackObj)
		assertEquals(1, fallbackSummary.total)
		assertEquals(2, fallbackSummary.leave)
	}

	@Test
	fun findDefaultGradeModule_prefersTotalScoreModule() {
		val modules = listOf(
			parseJsonObjectOrEmpty("""{"id":"hw","title":"作业成绩","displayType":"4","typeenum":"4"}"""),
			parseJsonObjectOrEmpty("""{"id":"total","title":"总成绩","displayType":"0","typeenum":"0"}"""),
			parseJsonObjectOrEmpty("""{"id":"att","title":"考勤成绩","displayType":"15","typeenum":"15"}"""),
		)
		assertEquals("total", KetangpaiViewModel.findDefaultGradeModule(modules)?.get("id")?.toString()?.trim('"'))
		assertEquals("hw", KetangpaiViewModel.findDefaultGradeModule(modules.filterIndexed { i, _ -> i != 1 })?.get("id")?.toString()?.trim('"'))
	}

	@Test
	fun extractGradeStatistics_handlesNumbersAndStrings() {
		val data = parseJsonObjectOrEmpty("""{"statistics":[16,1,"0"]}""")
		assertEquals(listOf("16", "1", "0"), KetangpaiViewModel.extractGradeStatistics(data))
		assertTrue(KetangpaiViewModel.extractGradeStatistics(null).isEmpty())
	}

	@Test
	fun formatGradeItemScore_handlesPublishedUnpublishedAndZeroFullScore() {
		val hiddenByDisplay = parseJsonObjectOrEmpty("""{"display":"0","fullScore":"100","studentGrade":"未公布"}""")
		assertEquals(null, KetangpaiViewModel.formatGradeItemScore(hiddenByDisplay, "2"))

		val publishedWithFull = parseJsonObjectOrEmpty("""{"display":"1","fullScore":"100.0","studentGrade":70}""")
		assertEquals("70/100.0", KetangpaiViewModel.formatGradeItemScore(publishedWithFull, "2"))
		assertEquals("70", KetangpaiViewModel.formatGradeItemScore(publishedWithFull, "1"))

		val publishedZeroFull = parseJsonObjectOrEmpty("""{"display":"1","fullScore":"0","studentGrade":0}""")
		assertEquals("0", KetangpaiViewModel.formatGradeItemScore(publishedZeroFull, "2"))
	}

	@Test
	fun parseLearningAnalytics_extractsMixedTypesAndIgnoresPii() {
		val dataObj = parseJsonObjectOrEmpty(
			"""
			{
			  "user": {
			    "user_info": {"uid": 123, "username": "hidden", "avatar": "https://example/a.png"},
			    "user_check": {"checkInCount": 10, "lateCount": 1, "absenceCount": 0, "pleaseCount": 2},
			    "user_summary": {"attendance": "10/10", "participation": "6/6", "performance": 5}
			  },
			  "list": {
			    "radar": {
			      "avg": {"attenceRate": 93.1, "interactRate": 87.2, "topicRate": 0, "handupRate": 99.4, "performStar": 1},
			      "self": {"attenceRate": 100, "interactRate": 100, "topicRate": 12.5, "handupRate": 100, "performStar": 2}
			    },
			    "interactive": {"participation": 33.3, "questions": 2, "answer": 50, "interactive": 100, "barrage": "4", "interactive_success": 60},
			    "test": {"test_for": "2", "test_num": 2, "test_average": "100/100"},
			    "homework": {"homework_for": 7, "homework_num": 8, "homework_average": 88.5},
			    "topic": {"discuss_num": "1", "reply_num": 3, "give_num": 5, "essence_num": "0"},
			    "material": {"learnFinished": "13", "totalCount": 13, "studyLength": "00:28:41", "progress": 100},
			    "courseware": {"learnFinished": "9", "totalCount": 10, "studyLength": "00:10:00", "progress": 90},
			    "interactCourseware": {"learnFinished": 1, "totalCount": 7, "studyLength": "00:02:00", "progress": 14}
			  }
			}
			""".trimIndent(),
		)
		val parsed = KetangpaiViewModel.parseLearningAnalytics(dataObj)!!
		assertEquals("10/10", parsed.attendanceSummary)
		assertEquals("6/6", parsed.participationSummary)
		assertEquals("5", parsed.performanceSummary)
		assertEquals(LearningCheckStat(present = 10, late = 1, absent = 0, leave = 2), parsed.check)
		assertEquals(100.0, parsed.rates.attendanceSelf, 0.001)
		assertEquals(93.1, parsed.rates.attendanceAvg, 0.001)
		assertEquals(LearningProgressStat(finished = 13, total = 13, progress = 100, studyLength = "00:28:41"), parsed.material)
		assertEquals(LearningProgressStat(finished = 1, total = 7, progress = 14, studyLength = "00:02:00"), parsed.interactCourseware)
		assertEquals(LearningTaskStat(completed = 2, total = 2, average = "100/100"), parsed.test)
		assertEquals(LearningTaskStat(completed = 7, total = 8, average = "88.5"), parsed.homework)
		assertEquals(60.0, parsed.interactive.accuracyRate, 0.001)
		assertEquals(4, parsed.interactive.barrage)
		assertEquals(LearningTopicStat(posts = 1, replies = 3, likes = 5, essence = 0), parsed.topic)
		assertEquals(null, KetangpaiViewModel.parseLearningAnalytics(null))
	}
}
