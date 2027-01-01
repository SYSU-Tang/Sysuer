package com.miyuyan.sysuer.rainClass

import com.miyuyan.sysuer.api.parseJsonObjectOrEmpty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RainClassViewModelTest {

	@Test
	fun findFileUrl_findsDirectLinkInTopLevelField() {
		val contentInfo = parseJsonObjectOrEmpty(
			"""{"file_url": "https://cdn.yuketang.cn/courseware/lecture1.pdf"}"""
		)
		assertEquals(
			"https://cdn.yuketang.cn/courseware/lecture1.pdf",
			RainClassViewModel.findFileUrl(contentInfo)
		)
	}

	@Test
	fun findFileUrl_findsNestedLinkWithQueryAndFragment() {
		val contentInfo = parseJsonObjectOrEmpty(
			"""
			{
				"id": 123,
				"empty": null,
				"active": true,
				"page": "https://www.yuketang.cn/v2/web/lms/123/graph/456",
				"attachments": [
					{"name": "not-a-url.pdf"},
					{"url": "HTTPS://oss.example.com/files/chapter1.PPTX?token=abc#slide=2"}
				]
			}
			""".trimIndent()
		)
		assertEquals(
			"HTTPS://oss.example.com/files/chapter1.PPTX?token=abc#slide=2",
			RainClassViewModel.findFileUrl(contentInfo)
		)
	}

	@Test
	fun findFileUrl_returnsNullWhenNoDirectFileLinkExists() {
		val contentInfo = parseJsonObjectOrEmpty(
			"""
			{
				"id": 456,
				"url": "https://www.yuketang.cn/v2/web/lms/123/graph/456",
				"fake": "httpfoo.pdf",
				"relative": "files/test.pdf"
			}
			""".trimIndent()
		)
		assertNull(RainClassViewModel.findFileUrl(contentInfo))
	}

	@Test
	fun filterUnfinished_keepsOnlyUnfinishedOrActiveItems() {
		val items = listOf(
			parseJsonObjectOrEmpty("""{"title":"A","unfinished":1,"status":1}"""),
			parseJsonObjectOrEmpty("""{"title":"B","unfinished":0,"status":2}"""),
			parseJsonObjectOrEmpty("""{"title":"C","status":0}"""),
		)
		val result = RainClassViewModel.filterUnfinished(items)
		assertEquals(2, result.size)
		assertEquals("A", result[0]["title"]?.toString()?.trim('"'))
		assertEquals("C", result[1]["title"]?.toString()?.trim('"'))
	}

	@Test
	fun isActivityOverdue_handlesSecondsAndMillisDeadlines() {
		val now = 1_700_000_000_000L
		val overdueSec = parseJsonObjectOrEmpty("""{"deadline":1699999999}""")
		val overdueScoreDeadline = parseJsonObjectOrEmpty("""{"score_deadline":1699999999000}""")
		val overdueFlag = parseJsonObjectOrEmpty("""{"is_expired":true}""")
		val futureMs = parseJsonObjectOrEmpty("""{"deadline":1700000005000}""")
		val none = parseJsonObjectOrEmpty("""{"deadline":0}""")
		assertEquals(true, RainClassViewModel.isActivityOverdue(overdueSec, now))
		assertEquals(true, RainClassViewModel.isActivityOverdue(overdueScoreDeadline, now))
		assertEquals(true, RainClassViewModel.isActivityOverdue(overdueFlag, now))
		assertEquals(false, RainClassViewModel.isActivityOverdue(futureMs, now))
		assertEquals(false, RainClassViewModel.isActivityOverdue(none, now))
	}

	@Test
	fun stripInlineBgAndColor_removesHardcodedWhiteBackgrounds() {
		val raw = """<p style="background-color: rgb(255, 255, 255); color: #000000; font-weight: bold;" bgcolor="#ffffff">Hello</p>"""
		val cleaned = stripInlineBgAndColor(raw)
		assertEquals(false, cleaned.contains("background-color", ignoreCase = true))
		assertEquals(false, cleaned.contains("bgcolor", ignoreCase = true))
		assertEquals(true, cleaned.contains("font-weight: bold"))
	}

	@Test
	fun filterActivitiesByQuery_matchesTitleOrContentCaseInsensitively() {
		val items = listOf(
			parseJsonObjectOrEmpty("""{"title":"Notice Alpha","content":"hello"}"""),
			parseJsonObjectOrEmpty("""{"title":"Other","content":"World"}"""),
		)
		assertEquals(2, RainClassViewModel.filterActivitiesByQuery(items, "").size)
		assertEquals(1, RainClassViewModel.filterActivitiesByQuery(items, "alpha").size)
		assertEquals(1, RainClassViewModel.filterActivitiesByQuery(items, "world").size)
	}

	@Test
	fun collectCoursewareLeaves_flattensNestedChaptersAndDeduplicatesById() {
		val chapters = listOf(
			parseJsonObjectOrEmpty(
				"""
				{
				  "section_leaf_list": [
				    {"id": 10, "leaf_type": 3, "name": "Slide 1"},
				    {"id": 11, "leaf_type": 6, "name": "HW 1"},
				    {"id": 12, "leaf_list": [
				      {"id": 13, "leaf_type": 3, "name": "Slide 2"},
				      {"id": 10, "leaf_type": 3, "name": "Slide 1 dup"}
				    ]}
				  ]
				}
				""".trimIndent(),
			),
		)
		val result = RainClassViewModel.collectCoursewareLeaves(chapters)
		assertEquals(2, result.size)
		assertEquals("Slide 1", result[0]["name"]?.toString()?.trim('"'))
		assertEquals("Slide 2", result[1]["name"]?.toString()?.trim('"'))
	}

	@Test
	fun parseRainClassMyAnswer_handlesChoiceBlankSubjectiveAndRemark() {
		val choice = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty(
				"""{"my_answer":["A","C"],"is_right":true,"explain":{"remark":"Well done"}}"""
			),
			problemType = 2,
		)
		assertEquals(listOf("A, C"), choice.textLines)
		assertEquals(true, choice.isRight)
		assertEquals("Well done", choice.teacherRemark)

		val choiceMap = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty(
				"""{"my_answer":{},"my_answers":{"C":false,"A":true}}"""
			),
			problemType = 2,
		)
		assertEquals(listOf("A, C"), choiceMap.textLines)
		assertEquals(mapOf("A" to true, "C" to false), choiceMap.optionResults)
		assertEquals(false, choiceMap.isRight)

		val unansweredWithRef = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty("""{"my_answer":{},"answer":"B"}"""),
			problemType = 1,
		)
		assertEquals(true, unansweredWithRef.isEmpty)

		val blanks = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty(
				"""{"my_answers":{"2":{"answer":"beta","is_right":false},"1":{"answer":"alpha","is_right":true}}}"""
			),
			problemType = 4,
		)
		assertEquals(listOf("1. alpha ✓", "2. beta ✗"), blanks.textLines)
		assertEquals(false, blanks.isRight)

		val subjective = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty(
				"""{"my_answer":{"content":"<p>My solution</p>","pics":[{"pic":"//cdn.example.com/a.png"},{"url":"https://cdn.example.com/b.jpg"}],"oSubject":{"attachments":{"filelist":[{"name":"work.pdf","url":"https://cdn.example.com/work.pdf"},{"name":"ans.png","url":"https://cdn.example.com/ans.png"}]}}},"annotation":{"content":"Good steps"}}"""
			),
			problemType = 5,
		)
		assertEquals(listOf("<p>My solution</p>"), subjective.textLines)
		assertEquals(
			listOf("https://cdn.example.com/a.png", "https://cdn.example.com/b.jpg", "https://cdn.example.com/ans.png"),
			subjective.imageUrls,
		)
		assertEquals(listOf("work.pdf" to "https://cdn.example.com/work.pdf"), subjective.attachmentLinks)
		assertEquals("Good steps", subjective.teacherRemark)

		val oj = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty("""{"my_answer":{"language":"python","code":"print(42)"}}"""),
			problemType = 9,
		)
		assertEquals(listOf("```python\nprint(42)\n```"), oj.textLines)

		val fileUrlAndMerge = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty(
				"""{"my_answer":{"content":"see attached"},"my_answers":{"pics":[{"fileUrl":"https://cdn.example.com/p1.png"}],"attachments":{"filelist":[{"fileName":"report.pdf","fileUrl":"https://cdn.example.com/report.pdf"},{"fileName":"fig.jpg","address":"https://cdn.example.com/fig.jpg"}]}}}"""
			),
			problemType = 5,
		)
		assertEquals(listOf("see attached"), fileUrlAndMerge.textLines)
		assertEquals(
			listOf("https://cdn.example.com/p1.png", "https://cdn.example.com/fig.jpg"),
			fileUrlAndMerge.imageUrls,
		)
		assertEquals(
			listOf("report.pdf" to "https://cdn.example.com/report.pdf"),
			fileUrlAndMerge.attachmentLinks,
		)

		val emptyRemarkObj = parseRainClassMyAnswer(
			parseJsonObjectOrEmpty("""{"my_answer":["A"],"explain":{},"annotation":{}}"""),
			problemType = 1,
		)
		assertNull(emptyRemarkObj.teacherRemark)
	}

	@Test
	fun resolveYktUrl_normalizesRelativeAndProtocolRelativeUrls() {
		assertEquals("https://cdn.example.com/f.woff2", resolveYktUrl("//cdn.example.com/f.woff2"))
		assertEquals("https://www.yuketang.cn/static/f.woff2", resolveYktUrl("/static/f.woff2"))
		assertEquals("https://cdn.example.com/f.woff2", resolveYktUrl("https://cdn.example.com/f.woff2"))
		assertNull(resolveYktUrl("   "))
	}

	@Test
	fun discussionOlForTab_matchesLiveCapturedParams() {
		assertEquals(1, RainClassViewModel.discussionOlForTab(0))
		assertEquals(4, RainClassViewModel.discussionOlForTab(1))
		assertEquals(8, RainClassViewModel.discussionOlForTab(2))
		assertEquals(5, RainClassViewModel.discussionOlForTab(3))
		assertEquals(1, RainClassViewModel.discussionOlForTab(99))
	}

	@Test
	fun extractDiscussionComments_mergesGoodAndNewListsAndDeduplicates() {
		val data = parseJsonObjectOrEmpty(
			"""
			{
			  "good_comment_list": {"results": [{"id": 10, "content": {"text": "best"}}]},
			  "new_comment_list": {"results": [
			    {"id": 10, "content": {"text": "best dup"}},
			    {"id": 11, "content": {"text": "latest"}}
			  ]}
			}
			""".trimIndent(),
		)
		val comments = RainClassViewModel.extractDiscussionComments(data)
		assertEquals(2, comments.size)
		assertEquals("10", comments[0]["id"]?.toString())
		assertEquals("11", comments[1]["id"]?.toString())
	}

	@Test
	fun extractAnnouncements_andGroupItems_andFormatFileSize() {
		val annData = parseJsonObjectOrEmpty("""{"data": [{"id": 1, "title": "Notice"}]}""")
		assertEquals(1, RainClassViewModel.extractAnnouncements(annData).size)
		val annFallback = parseJsonObjectOrEmpty("""{"results": [{"id": 2}]}""")
		assertEquals(1, RainClassViewModel.extractAnnouncements(annFallback).size)

		val groupData = parseJsonObjectOrEmpty(
			"""{"team_list":[{"name":"T1"}],"self_chosen_group":[{"name":"S1"}],"activating_free_group":[{"name":"F1"}]}"""
		)
		assertEquals(3, RainClassViewModel.extractGroupItems(groupData).size)

		assertEquals("", RainClassViewModel.formatFileSize(0L))
		assertEquals("512 B", RainClassViewModel.formatFileSize(512L))
		assertEquals("2.0 KB", RainClassViewModel.formatFileSize(2048L))
		assertEquals("1.5 MB", RainClassViewModel.formatFileSize(1_572_864L))
	}
}
