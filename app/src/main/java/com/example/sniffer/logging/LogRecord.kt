package com.example.sniffer.logging

data class LogRecord(
    val absoluteTimestampMs: Long,
    val relativeTimestampMs: Long,
    val raw: String,
    val arbitrationId: String? = null,
    val dataBytes: List<String> = emptyList(),
    val length: Int = 0,
    val bookmark: String? = null
)

fun LogRecord.toCsvRow(): String {
    val data = if (dataBytes.isEmpty()) "" else dataBytes.joinToString(" ")
    return listOf(
        absoluteTimestampMs.toString(),
        relativeTimestampMs.toString(),
        arbitrationId.orEmpty(),
        length.toString(),
        data,
        bookmark.orEmpty(),
        raw
    ).joinToString(",")
}
