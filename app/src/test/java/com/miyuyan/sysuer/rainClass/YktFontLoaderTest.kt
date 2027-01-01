package com.miyuyan.sysuer.rainClass

import androidx.compose.ui.text.font.FontFamily
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.Deflater

class YktFontLoaderTest {

	@Test
	fun convertFontBytesToSfnt_passesThroughTtfAndOtf() {
		val ttf = byteArrayOf(0x00, 0x01, 0x00, 0x00, 0x01, 0x02, 0x03)
		assertArrayEquals(ttf, convertFontBytesToSfnt(ttf))

		val otf = "OTTOabc".toByteArray(Charsets.ISO_8859_1)
		assertArrayEquals(otf, convertFontBytesToSfnt(otf))
	}

	@Test
	fun convertFontBytesToSfnt_rejectsWoff2AndInvalidBytes() {
		val woff2 = byteArrayOf('w'.code.toByte(), 'O'.code.toByte(), 'F'.code.toByte(), '2'.code.toByte(), 0, 0)
		assertNull(convertFontBytesToSfnt(woff2))
		assertNull(convertFontBytesToSfnt(byteArrayOf(1, 2)))
	}

	@Test
	fun convertFontBytesToSfnt_decodesCompressedWoff1ToValidSfnt() {
		val headData = "HEAD_TABLE_DATA!".toByteArray(Charsets.ISO_8859_1)
		val cmapData = "CMAP_DATA_123456789_".repeat(8).toByteArray(Charsets.ISO_8859_1)

		val deflater = Deflater()
		deflater.setInput(cmapData)
		deflater.finish()
		val compBuf = ByteArray(256)
		val compLen = deflater.deflate(compBuf)
		deflater.end()
		val cmapComp = compBuf.copyOf(compLen)
		assertTrue(cmapComp.size < cmapData.size)

		val dirEnd = 44 + 2 * 20
		val woffSize = dirEnd + headData.size + cmapComp.size
		val woff = ByteArray(woffSize)
		val buf = ByteBuffer.wrap(woff).order(ByteOrder.BIG_ENDIAN)
		buf.putInt(0x774F4646) // 'wOFF'
		buf.putInt(0x00010000) // flavor: TTF
		buf.putInt(woffSize)
		buf.putShort(2) // numTables
		buf.putShort(0) // reserved
		buf.putInt(12 + 32 + 16 + 20)
		buf.position(44)
		// Intentionally put 'head' before 'cmap' to verify SFNT output sorts tags ('cmap' < 'head')
		buf.put("head".toByteArray(Charsets.ISO_8859_1))
		buf.putInt(dirEnd)
		buf.putInt(headData.size)
		buf.putInt(headData.size)
		buf.putInt(0x11223344)

		buf.put("cmap".toByteArray(Charsets.ISO_8859_1))
		buf.putInt(dirEnd + headData.size)
		buf.putInt(cmapComp.size)
		buf.putInt(cmapData.size)
		buf.putInt(0x55667788)

		System.arraycopy(headData, 0, woff, dirEnd, headData.size)
		System.arraycopy(cmapComp, 0, woff, dirEnd + headData.size, cmapComp.size)

		val sfnt = convertFontBytesToSfnt(woff)
		assertNotNull(sfnt)
		val out = ByteBuffer.wrap(sfnt!!).order(ByteOrder.BIG_ENDIAN)
		assertEquals(0x00010000, out.int)
		assertEquals(2, out.short.toInt())
		assertEquals(32, out.short.toInt()) // searchRange = 2 * 16
		assertEquals(1, out.short.toInt()) // entrySelector = log2(2)
		assertEquals(0, out.short.toInt()) // rangeShift = 32 - 32

		val firstTag = String(sfnt, 12, 4, Charsets.ISO_8859_1)
		assertEquals("cmap", firstTag)
		val cmapOutOffset = out.getInt(12 + 8)
		val cmapOutLen = out.getInt(12 + 12)
		assertEquals(cmapData.size, cmapOutLen)
		assertArrayEquals(cmapData, sfnt.copyOfRange(cmapOutOffset, cmapOutOffset + cmapOutLen))

		val secondTag = String(sfnt, 28, 4, Charsets.ISO_8859_1)
		assertEquals("head", secondTag)
		val headOutOffset = out.getInt(28 + 8)
		val headOutLen = out.getInt(28 + 12)
		assertEquals(headData.size, headOutLen)
		assertArrayEquals(headData, sfnt.copyOfRange(headOutOffset, headOutOffset + headOutLen))
	}

	@Test
	fun parseYktHtmlBlocks_appliesDecryptFontAndSplitsImages() {
		val html = """<p style="background:#fff">Normal <span class="xuetangx-com-encrypted-font">Secret</span><img src="//cdn.example.com/q.png" alt="fig1">Tail</p>"""
		val blocks = parseYktHtmlBlocks(html, "https://www.yuketang.cn/", FontFamily.Monospace)
		assertEquals(3, blocks.size)
		val first = blocks[0] as YktContentBlock.Text
		assertEquals("Normal Secret", first.annotated.text)
		assertTrue(first.annotated.spanStyles.any { it.item.fontFamily == FontFamily.Monospace && it.start == 7 && it.end == 13 })
		val img = blocks[1] as YktContentBlock.Image
		assertEquals("https://cdn.example.com/q.png", img.url)
		assertEquals("fig1", img.alt)
		val tail = blocks[2] as YktContentBlock.Text
		assertEquals("Tail", tail.annotated.text)
	}
}
