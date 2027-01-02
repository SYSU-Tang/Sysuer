package com.miyuyan.sysuer.extra

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AppUpdateHelperTest {

	@Test
	fun isGithubApkUrl_matchesGithubAndObjectsHosts() {
		assertTrue(
			AppUpdateHelper.isGithubApkUrl(
				"https://github.com/SYSU-Tang/Sysuer/releases/latest/download/app-release.apk"
			)
		)
		assertTrue(
			AppUpdateHelper.isGithubApkUrl(
				"https://objects.githubusercontent.com/github-production-release-asset-123/app-release.apk?sp=r"
			)
		)
		assertFalse(
			AppUpdateHelper.isGithubApkUrl(
				"https://github.com/SYSU-Tang/Sysuer/releases/tag/2.6.0"
			)
		)
		assertFalse(
			AppUpdateHelper.isGithubApkUrl(
				"https://example.com/app-release.apk"
			)
		)
	}

	@Test
	fun sha256SidecarUrl_appendsSha256PreservingQuery() {
		assertEquals(
			"https://github.com/SYSU-Tang/Sysuer/releases/download/2.6.0/app-release.apk.sha256",
			AppUpdateHelper.sha256SidecarUrl(
				"https://github.com/SYSU-Tang/Sysuer/releases/download/2.6.0/app-release.apk"
			),
		)
		assertEquals(
			"https://github.com/SYSU-Tang/Sysuer/releases/download/2.6.0/app-release.apk.sha256?foo=1",
			AppUpdateHelper.sha256SidecarUrl(
				"https://github.com/SYSU-Tang/Sysuer/releases/download/2.6.0/app-release.apk?foo=1"
			),
		)
		assertNull(AppUpdateHelper.sha256SidecarUrl("https://example.com/app-release.apk"))
	}

	@Test
	fun parseSha256Text_supportsBareAndSha256sumFormats() {
		val hash = "341efeac3cf6a2faba7997ecef4dddee2ed3cb170f7beb30924ff107e9a58b1d"
		assertEquals(hash, AppUpdateHelper.parseSha256Text(hash))
		assertEquals(hash, AppUpdateHelper.parseSha256Text("\uFEFF${hash.uppercase()}  app-release.apk\n"))
		assertNull(AppUpdateHelper.parseSha256Text("not-a-hash"))
		assertNull(AppUpdateHelper.parseSha256Text(""))
	}

	@Test
	fun computeFileSha256_andVerifyApkSha256() = runBlocking {
		val temp = File.createTempFile("sysuer_test_", ".apk")
		try {
			temp.writeText("abc", Charsets.UTF_8)
			val expectedAbc = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
			assertEquals(expectedAbc, AppUpdateHelper.computeFileSha256(temp))

			val ghUrl = "https://github.com/SYSU-Tang/Sysuer/releases/latest/download/app-release.apk"
			assertEquals(
				ApkVerificationResult.Verified,
				AppUpdateHelper.verifyApkSha256(ghUrl, temp, expectedAbc),
			)
			val mismatch = AppUpdateHelper.verifyApkSha256(ghUrl, temp, "0".repeat(64))
			assertTrue(mismatch is ApkVerificationResult.Mismatch)
			assertEquals(
				ApkVerificationResult.NotRequired,
				AppUpdateHelper.verifyApkSha256("https://example.com/a.apk", temp, null),
			)
			assertEquals(
				ApkVerificationResult.FileMissing,
				AppUpdateHelper.verifyApkSha256(ghUrl, File(temp.parentFile, "missing.apk"), expectedAbc),
			)
		} finally {
			temp.delete()
		}
	}

	@Test
	fun formatDownloadProgress_formatsMbAndKb() {
		assertEquals("512KB/10.0MB", AppUpdateHelper.formatDownloadProgress(512L * 1024, 10L * 1024 * 1024))
		assertEquals("3.5MB", AppUpdateHelper.formatDownloadProgress((3.5 * 1024 * 1024).toLong(), -1L))
	}
}
