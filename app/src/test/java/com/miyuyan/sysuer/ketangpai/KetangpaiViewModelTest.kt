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
}
