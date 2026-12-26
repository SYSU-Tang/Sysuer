package com.miyuyan.sysuer.api

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadGuardTest {

	@Test
	fun tryStart_blocksDuplicateWhileInFlightAndAfterLoaded() {
		val guard = LoadGuard<String>()

		assertTrue(guard.tryStart("term-1"))
		// 请求中重复调用被拦截
		assertFalse(guard.tryStart("term-1"))

		guard.markLoaded("term-1")
		assertTrue(guard.isLoaded("term-1"))
		// 已加载同 key 被拦截
		assertFalse(guard.tryStart("term-1"))
	}

	@Test
	fun tryStart_allowsDifferentKeyAndForceRefresh() {
		val guard = LoadGuard<String>()

		assertTrue(guard.tryStart("course-A"))
		guard.markLoaded("course-A")

		// 不同参数 key 允许重新加载
		assertTrue(guard.tryStart("course-B"))
		guard.markLoaded("course-B")
		assertFalse(guard.isLoaded("course-A"))
		assertTrue(guard.isLoaded("course-B"))

		// 强制刷新允许重拉同 key
		assertTrue(guard.tryStart("course-B", force = true))
	}

	@Test
	fun markFailed_allowsRetryForSameKey() {
		val guard = LoadGuard<Unit>()

		assertTrue(guard.tryStart(Unit))
		guard.markFailed(Unit)
		assertFalse(guard.isLoaded(Unit))

		assertTrue(guard.tryStart(Unit))
	}

	@Test
	fun invalidate_clearsLoadedState() {
		val guard = LoadGuard<Pair<String, Int>>()
		val key = "2026-1" to 26

		assertTrue(guard.tryStart(key))
		guard.markLoaded(key)
		assertFalse(guard.tryStart(key))

		guard.invalidate()
		assertFalse(guard.isLoaded(key))
		assertTrue(guard.tryStart(key))
	}
}
