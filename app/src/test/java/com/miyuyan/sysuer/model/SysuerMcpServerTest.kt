package com.miyuyan.sysuer.model

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SysuerMcpServerTest {
	private val noopCaller: suspend (String, String?, String?, Int, Boolean) -> String = { id, _, _, _, _ ->
		"""{"ok":true,"endpointId":"$id"}"""
	}

	@Test
	fun initialize_and_notification_followJsonRpc() = runBlocking {
		val initResp = SysuerMcpServer.handleJsonRpc(
			body = """{"jsonrpc":"2.0","id":1,"method":"initialize","params":{}}""",
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)
		assertNotNull(initResp)
		val json = Json.parseToJsonElement(initResp!!).jsonObject
		assertEquals("2.0", json["jsonrpc"]?.jsonPrimitive?.content)
		assertEquals(1, json["id"]?.jsonPrimitive?.int)
		val result = json["result"]!!.jsonObject
		assertEquals(SysuerMcpServer.MCP_PROTOCOL_VERSION, result["protocolVersion"]?.jsonPrimitive?.content)
		assertEquals(SysuerMcpServer.SERVER_NAME, result["serverInfo"]!!.jsonObject["name"]?.jsonPrimitive?.content)

		val notifResp = SysuerMcpServer.handleJsonRpc(
			body = """{"jsonrpc":"2.0","method":"notifications/initialized"}""",
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)
		assertNull(notifResp)
	}

	@Test
	fun toolsList_and_listEndpoints_returnCatalog() = runBlocking {
		val listResp = SysuerMcpServer.handleJsonRpc(
			body = """{"jsonrpc":"2.0","id":2,"method":"tools/list"}""",
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)!!
		val tools = Json.parseToJsonElement(listResp).jsonObject["result"]!!.jsonObject["tools"]!!.jsonArray
		assertEquals(3, tools.size)

		val callResp = SysuerMcpServer.handleJsonRpc(
			body = """{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"sysuer_list_endpoints","arguments":{"system":"external"}}}""",
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)!!
		val callResult = Json.parseToJsonElement(callResp).jsonObject["result"]!!.jsonObject
		assertFalse(callResult["isError"]!!.jsonPrimitive.boolean)
		val text = callResult["content"]!!.jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
		val catalog = Json.parseToJsonElement(text).jsonObject
		assertEquals("3.0.0", catalog["schemaVersion"]!!.jsonPrimitive.content)
		assertTrue(catalog["count"]!!.jsonPrimitive.int > 0)
		val firstListed = catalog["endpoints"]!!.jsonArray[0].jsonObject
		assertEquals(setOf("id", "name", "method", "readOnly"), firstListed.keys)

		val filteredResp = SysuerMcpServer.handleJsonRpc(
			body = """{"jsonrpc":"2.0","id":31,"method":"tools/call","params":{"name":"sysuer_list_endpoints","arguments":{"system":"gym","keyword":"slots"}}}""",
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)!!
		val filteredText = Json.parseToJsonElement(filteredResp).jsonObject["result"]!!.jsonObject["content"]!!.jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
		val filteredJson = Json.parseToJsonElement(filteredText).jsonObject
		assertEquals(1, filteredJson["count"]!!.jsonPrimitive.int)

		val detailResp = SysuerMcpServer.handleJsonRpc(
			body = """{"jsonrpc":"2.0","id":32,"method":"tools/call","params":{"name":"sysuer_get_endpoint","arguments":{"endpointId":"gym.get_api_venue_available_slots_range"}}}""",
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)!!
		val detailText = Json.parseToJsonElement(detailResp).jsonObject["result"]!!.jsonObject["content"]!!.jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
		val detailProps = Json.parseToJsonElement(detailText).jsonObject["parameters"]!!.jsonObject["properties"]!!.jsonObject
		assertEquals("M-dd", detailProps["start"]!!.jsonObject["format"]!!.jsonPrimitive.content)
		assertEquals("gym.get_api_venuetype_all", detailProps["venueTypeId"]!!.jsonObject["source"]!!.jsonObject["endpointId"]!!.jsonPrimitive.content)
	}

	@Test
	fun readOnlyMode_blocksMutatingEndpoint_andAllowsWhenDisabled() = runBlocking {
		val mutating = SysuerMcp.endpoints.first { !it.readOnly }
		val req = """{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"sysuer_call_endpoint","arguments":{"endpointId":"${mutating.id}"}}}"""

		val blockedResp = SysuerMcpServer.handleJsonRpc(
			body = req,
			readOnly = true,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)!!
		assertTrue(Json.parseToJsonElement(blockedResp).jsonObject["result"]!!.jsonObject["isError"]!!.jsonPrimitive.boolean)

		val allowedResp = SysuerMcpServer.handleJsonRpc(
			body = req,
			readOnly = false,
			serverVersion = "2.5.0",
			endpointCaller = noopCaller,
		)!!
		assertFalse(Json.parseToJsonElement(allowedResp).jsonObject["result"]!!.jsonObject["isError"]!!.jsonPrimitive.boolean)
	}

	@Test
	fun authAndOriginChecks_enforceLocalhostSecurity() {
		assertTrue(SysuerMcpServer.isAllowedOrigin("http://127.0.0.1:18765"))
		assertTrue(SysuerMcpServer.isAllowedOrigin("http://localhost:3000"))
		assertFalse(SysuerMcpServer.isAllowedOrigin("https://evil.example.com"))

		assertTrue(SysuerMcpServer.isAuthorized(null, ""))
		assertFalse(SysuerMcpServer.isAuthorized(null, "secret"))
		assertFalse(SysuerMcpServer.isAuthorized("Bearer wrong", "secret"))
		assertTrue(SysuerMcpServer.isAuthorized("Bearer secret", "secret"))
	}
}
