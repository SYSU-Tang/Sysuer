package com.miyuyan.sysuer.model

import com.miyuyan.sysuer.api.getIntValue
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.parseJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SysuerMcpTest {

	@Test
	fun endpoints_coverAllThirteenSystemsWithUniqueIds() {
		val ids = SysuerMcp.endpoints.map { it.id }
		assertEquals("Duplicate MCP endpoint IDs detected", ids.size, ids.toSet().size)

		val systems = SysuerMcp.endpoints.map { it.system }.toSet()
		for (sys in SysuerSystem.entries) {
			assertTrue("Missing endpoints for system ${sys.id}", sys.id in systems)
		}
	}

	@Test
	fun listFindAndCatalogJson_returnValidStructuredJson() {
		val jwxtList = SysuerMcp.listEndpoints("jwxt")
		assertTrue(jwxtList.isNotEmpty())
		assertTrue(jwxtList.all { it.system == "jwxt" })

		val first = jwxtList.first()
		assertEquals(first, SysuerMcp.findEndpoint(first.id))
		assertNull(SysuerMcp.findEndpoint("nonexistent.endpoint"))

		val parsed = parseJsonObject(SysuerMcp.toCatalogJsonString())
		assertNotNull(parsed)
		assertEquals("3.0.0", parsed!!["schemaVersion"]!!.jsonPrimitive.content)
		assertNotNull(parsed["parameterSchemaGuide"])
		assertNotNull(parsed["systems"])
		assertEquals(SysuerMcp.endpoints.size, parsed.getIntValue("endpointCount"))
		assertEquals(SysuerMcp.endpoints.size, parsed.getJsonArray("endpoints")!!.size)
	}

	@Test
	fun allEndpointParameters_haveLocationSourceAndValidEndpointRefs() {
		val validIds = SysuerMcp.endpoints.map { it.id }.toSet()
		for (ep in SysuerMcp.endpoints) {
			assertTrue("Missing name on ${ep.id}", ep.name.isNotBlank())
			assertTrue("Missing description on ${ep.id}", ep.description.isNotBlank())
			val props = ep.parameters["properties"]?.jsonObject
			assertNotNull("Missing parameters.properties on ${ep.id}", props)
			for ((paramName, rawMeta) in props!!) {
				val meta = rawMeta.jsonObject
				assertNotNull("Missing type on ${ep.id}.$paramName", meta["type"]?.jsonPrimitive?.content)
				assertNotNull("Missing in on ${ep.id}.$paramName", meta["in"]?.jsonPrimitive?.content)
				assertNotNull("Missing description on ${ep.id}.$paramName", meta["description"]?.jsonPrimitive?.content)
				val src = meta["source"]?.jsonObject
				assertNotNull("Missing source on ${ep.id}.$paramName", src)
				val srcType = src!!["type"]?.jsonPrimitive?.content
				assertNotNull("Missing source.type on ${ep.id}.$paramName", srcType)
				if (srcType == "endpoint") {
					val ref = src["endpointId"]?.jsonPrimitive?.content
					assertTrue("Broken endpoint source ref '$ref' in ${ep.id}.$paramName", ref in validIds)
				}
			}
		}

		// Ensure write course-selection endpoints are guarded properly.
		val choose = SysuerMcp.findEndpoint("jwxt.post_jwxt_choose_course_front_server_classcourseinfo_course_choose")!!
		assertFalse(choose.readOnly)
		assertTrue(choose.requiresConfirmation)
		val back = SysuerMcp.findEndpoint("jwxt.post_jwxt_choose_course_front_server_classcourseinfo_course_back")!!
		assertFalse(back.readOnly)
		assertTrue(back.requiresConfirmation)
	}
}
