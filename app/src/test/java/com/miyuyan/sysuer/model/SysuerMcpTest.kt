package com.miyuyan.sysuer.model

import com.miyuyan.sysuer.api.getIntValue
import com.miyuyan.sysuer.api.getJsonArray
import com.miyuyan.sysuer.api.parseJsonObject
import org.junit.Assert.assertEquals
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
		assertEquals(SysuerMcp.endpoints.size, parsed!!.getIntValue("endpointCount"))
		assertEquals(SysuerMcp.endpoints.size, parsed.getJsonArray("endpoints")!!.size)
	}
}
