package com.miyuyan.sysuer.home.data

import com.miyuyan.sysuer.home.resolveNoticeRoute
import com.miyuyan.sysuer.nav.CourseSchedule
import com.miyuyan.sysuer.nav.JsList
import com.miyuyan.sysuer.nav.LeaveReturnRegistration
import com.miyuyan.sysuer.nav.Setting
import com.miyuyan.sysuer.nav.Update
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class RemoteNoticeTest {

	private val zone = ZoneId.of("Asia/Shanghai")

	@Test
	fun parseRemoteNotices_supportsWrappedObjectAndTopLevelArray() {
		val wrapped = """
			{
			  "notices": [
			    {
			      "id": "n1",
			      "title": "维护通知",
			      "title_en": "Maintenance",
			      "content": "今晚维护",
			      "content_en": "Maintenance tonight",
			      "level": "warning",
			      "url": "https://example.com",
			      "actionText": "详情",
			      "actionText_en": "Details",
			      "dismissible": false,
			      "priority": 5,
			      "minVersion": 1900,
			      "maxVersion": 2000,
			      "startTime": "2026-12-28 20:00",
			      "endTime": "2026-12-29 02:00"
			    }
			  ]
			}
		""".trimIndent()
		val array = """[{"id":"n2","title":"普通公告"}]"""

		val list1 = parseRemoteNotices(wrapped, zone)
		assertEquals(1, list1.size)
		assertEquals("n1", list1[0].id)
		assertEquals(NoticeLevel.WARNING, list1[0].level)
		assertFalse(list1[0].dismissible)
		assertEquals("Maintenance", list1[0].localizedTitle(isEnglish = true))
		assertEquals("维护通知", list1[0].localizedTitle(isEnglish = false))
		assertEquals("Maintenance tonight", list1[0].localizedContent(isEnglish = true))
		assertEquals(1, list1[0].actions.size)
		assertEquals(NoticeActionType.VIEW, list1[0].actions[0].type)
		assertEquals("Details", list1[0].actions[0].localizedLabel(isEnglish = true))

		val list2 = parseRemoteNotices(array, zone)
		assertEquals(1, list2.size)
		assertEquals("n2", list2[0].id)
		assertEquals(NoticeLevel.INFO, list2[0].level)
		assertTrue(list2[0].dismissible)
		assertTrue(list2[0].actions.isEmpty())
		assertEquals("普通公告", list2[0].localizedTitle(isEnglish = true))
	}

	@Test
	fun parseRemoteNotices_supportsMultipleActionsAndSingleActionObject() {
		val multiJson = """
			{
			  "notices": [
			    {
			      "id": "m1",
			      "title": "新版本",
			      "actions": [
			        { "type": "update", "label": "更新", "label_en": "Update" },
			        { "type": "download", "url": "https://example.com/a.apk", "fileName": "../a.apk" },
			        { "type": "route", "target": "course_schedule" },
			        { "type": "copy", "target": "12345" },
			        { "type": "share", "target": "hello" },
			        { "type": "external", "url": "mqqopensdkapi://test" },
			        { "type": "unknown_future", "url": "https://example.com/fallback" },
			        { "type": "unknown_no_url" }
			      ]
			    },
			    {
			      "id": "s1",
			      "title": "单对象动作",
			      "action": { "type": "update", "label": "去更新" }
			    }
			  ]
			}
		""".trimIndent()

		val parsed = parseRemoteNotices(multiJson, zone)
		assertEquals(2, parsed.size)
		val types = parsed[0].actions.map { it.type }
		assertEquals(
			listOf(
				NoticeActionType.UPDATE,
				NoticeActionType.DOWNLOAD,
				NoticeActionType.ROUTE,
				NoticeActionType.COPY,
				NoticeActionType.SHARE,
				NoticeActionType.EXTERNAL,
				NoticeActionType.VIEW,
			),
			types,
		)
		assertEquals(1, parsed[1].actions.size)
		assertEquals(NoticeActionType.UPDATE, parsed[1].actions[0].type)
	}

	@Test
	fun sanitizeAndValidation_preventTraversalAndInvalidSchemes() {
		assertTrue(isHttpUrl("https://sysu.edu.cn"))
		assertTrue(isHttpUrl("http://example.com/a"))
		assertFalse(isHttpUrl("javascript:alert(1)"))
		assertFalse(isHttpUrl("file:///etc/passwd"))

		assertEquals("guide.pdf", sanitizeDownloadFileName("../../dir/guide.pdf", "https://example.com/x.bin"))
		assertEquals("app-release.apk", sanitizeDownloadFileName("", "https://example.com/app-release.apk?token=1"))
		assertEquals("download", sanitizeDownloadFileName("../..", "https://example.com/"))

		assertEquals(Update, resolveNoticeRoute("update"))
		assertEquals(Setting, resolveNoticeRoute("SETTINGS"))
		assertEquals(CourseSchedule, resolveNoticeRoute("course_schedule"))
		assertEquals(LeaveReturnRegistration, resolveNoticeRoute("LeaveReturnRegistration"))
		assertEquals(LeaveReturnRegistration, resolveNoticeRoute("leave_return_registration"))
		assertEquals(JsList(), resolveNoticeRoute("JsList"))
		assertNull(resolveNoticeRoute("com.example.EvilActivity"))
	}

	@Test
	fun parseRemoteNotices_ignoresInvalidJsonAndIncompleteEntries() {
		assertTrue(parseRemoteNotices("", zone).isEmpty())
		assertTrue(parseRemoteNotices("{not valid json", zone).isEmpty())
		val partial = """[{"id":"","title":"无ID"},{"id":"x","title":""},{"id":"ok","title":"有效"}]"""
		val parsed = parseRemoteNotices(partial, zone)
		assertEquals(listOf("ok"), parsed.map { it.id })
	}

	@Test
	fun filterActiveNotices_appliesEnabledDismissedVersionTimeAndSorting() {
		val now = parseNoticeTimeMillis("2026-12-28 22:00", zone)!!
		val notices = listOf(
			RemoteNotice(id = "disabled", title = "禁用", enabled = false),
			RemoteNotice(id = "dismissed", title = "已关闭", dismissible = true),
			RemoteNotice(id = "sticky", title = "不可关闭", dismissible = false, level = NoticeLevel.ERROR),
			RemoteNotice(id = "too_old", title = "版本过低", maxVersion = 1900),
			RemoteNotice(id = "too_new", title = "版本过高", minVersion = 2000),
			RemoteNotice(id = "future", title = "未开始", startTimeMillis = now + 10_000),
			RemoteNotice(id = "expired", title = "已结束", endTimeMillis = now - 10_000),
			RemoteNotice(id = "low", title = "低优先级", priority = 1, level = NoticeLevel.INFO),
			RemoteNotice(id = "high", title = "高优先级", priority = 10, level = NoticeLevel.WARNING),
			RemoteNotice(id = "same_prio_err", title = "同优先级错误", priority = 1, level = NoticeLevel.ERROR),
		)

		val active = filterActiveNotices(
			notices = notices,
			dismissedIds = setOf("dismissed", "sticky"),
			currentVersionCode = 1945L,
			nowMillis = now,
		)
		assertEquals(listOf("high", "same_prio_err", "low", "sticky"), active.map { it.id })
	}

	@Test
	fun filterActiveNotices_filtersBetaNoticesByUserFlag() {
		val parsed = parseRemoteNotices(
			"""
				[
				  { "id": "normal", "title": "普通通知" },
				  { "id": "beta_only", "title": "测试通知", "beta": true }
				]
			""".trimIndent(),
			zone,
		)
		assertFalse(parsed[0].beta)
		assertTrue(parsed[1].beta)

		val nonBeta = filterActiveNotices(parsed, emptySet(), 1945L, 0L, isBetaUser = false)
		assertEquals(listOf("normal"), nonBeta.map { it.id })

		val beta = filterActiveNotices(parsed, emptySet(), 1945L, 0L, isBetaUser = true)
		assertEquals(listOf("normal", "beta_only"), beta.map { it.id })
	}

	@Test
	fun shouldFetchNotices_respectsIntervalAndCacheAndForce() {
		val now = 10_000_000L
		val interval = NOTICE_REFRESH_INTERVAL_MILLIS
		assertTrue(shouldFetchNotices(now, now - 1000L, cachedJson = "", minIntervalMillis = interval))
		assertTrue(shouldFetchNotices(now, lastFetchMillis = 0L, cachedJson = "{}", minIntervalMillis = interval))
		assertTrue(shouldFetchNotices(now, now - 1000L, cachedJson = "{}", minIntervalMillis = interval, force = true))
		assertFalse(shouldFetchNotices(now, now - interval + 1L, cachedJson = "{}", minIntervalMillis = interval))
		assertTrue(shouldFetchNotices(now, now - interval, cachedJson = "{}", minIntervalMillis = interval))
		assertTrue(shouldFetchNotices(now - 5000L, now, cachedJson = "{}", minIntervalMillis = interval))
	}
}
