package com.miyuyan.sysuer.model

import com.miyuyan.sysuer.api.parseJsonObject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.miyuyan.sysuer.api.AuthorizationManager
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class SysuerCliTest {

	@Test
	fun unifiedEnvelope_containsAllEightStandardFields() {
		val resp = SysuerCliFormatter.parseResponse(
			system = SysuerSystem.JWXT,
			httpCode = 200,
			content = """{"code":200,"message":"ok","data":{"name":"SYSU"}}""",
			isJsonContentType = true,
			requestCode = 7,
		)

		assertTrue(resp.ok)
		assertEquals(SysuerCliStatus.NORMAL, resp.status)
		assertEquals(200, resp.httpCode)
		assertEquals(200, resp.code)
		assertEquals("ok", resp.message)
		assertEquals("jwxt", resp.system)
		assertEquals(7, resp.requestCode)
		assertTrue(resp.data is JsonObject)

		val serialized = parseJsonObject(resp.toJsonString())!!
		assertEquals(
			setOf("ok", "status", "httpCode", "code", "message", "data", "system", "requestCode"),
			serialized.keys,
		)
		assertTrue(serialized["ok"]!!.jsonPrimitive.boolean)
		assertEquals("NORMAL", serialized["status"]!!.jsonPrimitive.content)
		assertEquals(200, serialized["httpCode"]!!.jsonPrimitive.int)
		assertEquals(200, serialized["code"]!!.jsonPrimitive.int)
		assertEquals("jwxt", serialized["system"]!!.jsonPrimitive.content)
		assertEquals(7, serialized["requestCode"]!!.jsonPrimitive.int)
	}

	@Test
	fun parseResponse_handlesAllSystemSpecificAuthRules() {
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.JWXT, 200, """{"code":53000007}""").status,
		)
		val jwxtLocked = SysuerCliFormatter.parseResponse(
			SysuerSystem.JWXT,
			200,
			"""{"code":53000000,"message":"你因异常访问已被系统锁定，暂无法登陆系统，请联系教务部。"}""",
		)
		assertFalse(jwxtLocked.ok)
		assertEquals(53000000, jwxtLocked.code)
		assertEquals("你因异常访问已被系统锁定，暂无法登陆系统，请联系教务部。", jwxtLocked.message)
		assertEquals(SysuerCliStatus.NORMAL, jwxtLocked.status)
		assertEquals(
			SysuerCliStatus.NEEDS_CAMPUS_NETWORK,
			SysuerCliFormatter.parseResponse(SysuerSystem.XGXT, 0, "").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(
				SysuerSystem.XGXT, 200, """{"meta":{"statusCode":302}}"""
			).status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(
				SysuerSystem.PORTAL, 200, """{"meta":{"success":false,"statusCode":302}}"""
			).status,
		)
		for (code in listOf(10003, 496, 497)) {
			assertEquals(
				SysuerCliStatus.NEEDS_LOGIN,
				SysuerCliFormatter.parseResponse(
					SysuerSystem.IPORTAL, 200, """{"code":$code}"""
				).status,
			)
		}
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.PAY, 200, """{"code":1003}""").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(
				SysuerSystem.NETPAY, 200, """{"success":false,"msg":"expired"}"""
			).status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.ZHNY, 200, """{"code":401}""").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.GYM, 200, "<html>人机识别检测</html>").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_CAMPUS_NETWORK,
			SysuerCliFormatter.parseResponse(SysuerSystem.PJXT, 403, "").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.PJXT, 0, "").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.XINFANG, 401, "").status,
		)
		assertEquals(
			SysuerCliStatus.NEEDS_LOGIN,
			SysuerCliFormatter.parseResponse(SysuerSystem.YUKETANG, 401, "").status,
		)
		assertEquals(
			SysuerCliStatus.NORMAL,
			SysuerCliFormatter.parseResponse(SysuerSystem.TICE, 200, "<html>ok</html>").status,
		)
	}

	@Test
	fun parseResponse_handlesLmsArrayErrorsAndJsonNullSafety() {
		val lmsError = SysuerCliFormatter.parseResponse(
			system = SysuerSystem.LMS,
			httpCode = 200,
			content = """[{"error":true,"exception":{"message":"Invalid login token"}}]""",
			isJsonContentType = true,
		)
		assertFalse(lmsError.ok)
		assertEquals("Invalid login token", lmsError.message)
		assertTrue(lmsError.data is JsonArray)

		val nullFields = SysuerCliFormatter.parseResponse(
			system = SysuerSystem.JWXT,
			httpCode = 200,
			content = """{"code":null,"message":null,"data":null}""",
			isJsonContentType = true,
		)
		assertTrue(nullFields.ok)
		assertNull(nullFields.code)
		assertEquals("", nullFields.message)
		assertEquals(JsonNull, nullFields.data)
		assertEquals(JsonNull, parseJsonObject(nullFields.toJsonString())!!["data"])
	}

	@Test
	fun parseResponse_handlesGymTransactionsHttpErrorsPlainTextAndFailures() {
		val gymOrders = SysuerCliFormatter.parseResponse(
			system = SysuerSystem.GYM,
			httpCode = 200,
			content = """{"Code":200,"Transactions":[{"id":1}],"Result":"ok"}""",
			isJsonContentType = true,
		)
		assertTrue(gymOrders.ok)
		assertEquals(200, gymOrders.code)
		assertEquals("ok", gymOrders.message)
		assertTrue(gymOrders.data is JsonArray)

		val httpError = SysuerCliFormatter.parseResponse(
			system = SysuerSystem.TICE,
			httpCode = 500,
			content = "server error",
		)
		assertFalse(httpError.ok)
		assertEquals(SysuerCliStatus.HTTP_ERROR, httpError.status)
		assertEquals("server error", (httpError.data as JsonPrimitive).content)

		val pjxtFail = SysuerCliFormatter.fromFailure(
			SysuerSystem.PJXT, IOException("unexpected code 21"), requestCode = 3
		)
		assertFalse(pjxtFail.ok)
		assertEquals(SysuerCliStatus.NEEDS_LOGIN, pjxtFail.status)
		assertEquals(JsonNull, pjxtFail.data)
		assertEquals(3, pjxtFail.requestCode)

		val genericFail = SysuerCliFormatter.fromFailure(
			SysuerSystem.JWXT, IOException("timeout")
		)
		assertFalse(genericFail.ok)
		assertEquals(SysuerCliStatus.NETWORK_ERROR, genericFail.status)
		assertEquals("timeout", genericFail.message)
	}

	@Test
	fun fromId_andFromJsonObject_workAcrossAllThirteenSystems() {
		assertEquals(13, SysuerSystem.entries.size)
		for (sys in SysuerSystem.entries) {
			assertEquals(sys, SysuerSystem.fromId(sys.id))
			assertEquals(sys, SysuerSystem.fromId(sys.name))
		}
		assertNull(SysuerSystem.fromId("unknown"))

		val wrapped = parseJsonObject("""{"code":200,"msg":"done","data":[1,2]}""")!!
		val cliResp = SysuerCliFormatter.fromJsonObject(SysuerSystem.JWXT, wrapped, requestCode = 9)
		assertTrue(cliResp.ok)
		assertEquals("done", cliResp.message)
		assertEquals(2, (cliResp.data as JsonArray).size)
		assertEquals(9, cliResp.requestCode)
	}

	@Test
	fun webVpnFallback_detectsUnreachableErrorsAndSwitchesOnce() {
		assertTrue(SysuerCli.shouldFallbackToWebVpn(UnknownHostException("gym.sysu.edu.cn")))
		assertTrue(SysuerCli.shouldFallbackToWebVpn(ConnectException("refused")))
		assertTrue(SysuerCli.shouldFallbackToWebVpn(SocketTimeoutException("timeout")))
		assertTrue(SysuerCli.shouldFallbackToWebVpn(IOException("wrap", UnknownHostException("jwxt.sysu.edu.cn"))))
		assertFalse(SysuerCli.shouldFallbackToWebVpn(IOException("other")))

		val withFallback = AuthorizationManager("gym.sysu.edu.cn", "gym-443.webvpn.sysu.edu.cn")
		assertTrue(SysuerCli.trySwitchToWebVpn(withFallback))
		assertEquals("gym-443.webvpn.sysu.edu.cn", withFallback.host)
		// Already switched: should not trigger another fallback loop.
		assertFalse(SysuerCli.trySwitchToWebVpn(withFallback))

		val withoutFallback = AuthorizationManager("lms.sysu.edu.cn")
		assertFalse(SysuerCli.trySwitchToWebVpn(withoutFallback))
		assertTrue(withoutFallback.isAccessible)

		assertTrue(SysuerCli.shouldRevertWebVpnFallback(true, SysuerCliStatus.NETWORK_ERROR))
		assertFalse(SysuerCli.shouldRevertWebVpnFallback(true, SysuerCliStatus.NEEDS_LOGIN))
		assertFalse(SysuerCli.shouldRevertWebVpnFallback(false, SysuerCliStatus.NETWORK_ERROR))

		SysuerCli.revertWebVpnFallback(withFallback)
		assertTrue(withFallback.isAccessible)
		assertEquals("gym.sysu.edu.cn", withFallback.host)

		assertTrue(SysuerCli.isTransientConnectionAbort(java.net.SocketException("Software caused connection abort")))
		assertTrue(SysuerCli.isTransientConnectionAbort(java.net.SocketException("Connection reset")))
		assertTrue(SysuerCli.isTransientConnectionAbort(java.io.EOFException()))
		assertFalse(SysuerCli.isTransientConnectionAbort(UnknownHostException("iportal.sysu.edu.cn")))
		assertFalse(SysuerCli.shouldFallbackToWebVpn(java.net.SocketException("Software caused connection abort")))
	}
}
