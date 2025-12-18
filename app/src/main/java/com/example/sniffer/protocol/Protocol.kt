package com.example.sniffer.protocol

import com.example.sniffer.logging.LogRecord
import kotlinx.coroutines.flow.Flow

interface Protocol {
    suspend fun initReadOnly(): List<String>
    suspend fun startMonitor(): List<String>
    suspend fun stopMonitor(): List<String>
    fun parseLine(raw: String, logStartMillis: Long): Frame?
}

data class Frame(
    val absoluteTimestampMs: Long,
    val relativeTimestampMs: Long,
    val raw: String,
    val arbitrationId: String? = null,
    val dataBytes: List<String> = emptyList(),
    val length: Int = 0
) {
    fun toLogRecord(): LogRecord = LogRecord(
        absoluteTimestampMs = absoluteTimestampMs,
        relativeTimestampMs = relativeTimestampMs,
        raw = raw,
        arbitrationId = arbitrationId,
        dataBytes = dataBytes,
        length = length
    )
}
