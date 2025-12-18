package com.example.sniffer.protocol

import java.util.Locale

/**
 * Single location to paste the VT v2 initialization + monitor commands when known.
 * The defaults are intentionally inert and only enter a theoretical read-only monitor mode.
 */
class VtV2Protocol : Protocol {
    override suspend fun initReadOnly(): List<String> {
        // TODO: Replace with safe adapter initialization commands (e.g., wakeup, set VPW, passive monitor).
        // Keep this list read-only only. Do not add flash/program commands.
        return listOf(
            "ATZ" // reset placeholder
        )
    }

    override suspend fun startMonitor(): List<String> {
        // TODO: Replace with the exact VT v2 monitor command (passive listen). Example placeholder:
        return listOf("ATMA")
    }

    override suspend fun stopMonitor(): List<String> {
        // TODO: Replace with stop command if required by the adapter (often sending a single ESC or similar)
        return listOf("\\")
    }

    override fun parseLine(raw: String, logStartMillis: Long): Frame? {
        val cleaned = raw.trim()
        if (cleaned.isBlank()) return null
        val absolute = System.currentTimeMillis()
        val relative = absolute - logStartMillis
        val tokens = cleaned.split(" ")
        val id = tokens.firstOrNull()?.takeIf { it.all { ch -> ch.isLetterOrDigit() } }
        val data = tokens.drop(1).map { it.uppercase(Locale.US) }
        val length = data.size
        return Frame(
            absoluteTimestampMs = absolute,
            relativeTimestampMs = relative,
            raw = cleaned,
            arbitrationId = id,
            dataBytes = data,
            length = length
        )
    }
}
