package com.example.sniffer

import com.example.sniffer.protocol.VtV2Protocol
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ProtocolParserTest {
    @Test
    fun parsesSimpleLine() {
        val protocol = VtV2Protocol()
        val frame = protocol.parseLine("10F 01 02 03", logStartMillis = 1000)
        assertNotNull(frame)
        assertEquals("10F", frame.arbitrationId)
        assertEquals(listOf("01", "02", "03"), frame.dataBytes)
        assertEquals(3, frame.length)
    }
}
