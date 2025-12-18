package com.example.sniffer.logging

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogWriter(private val context: Context) {
    private val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
    private var logFile: File? = null
    private var csvFile: File? = null

    private val _events = MutableSharedFlow<LogEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    suspend fun start(): File = withContext(Dispatchers.IO) {
        val ts = dateFormat.format(Date())
        val dir = File(context.filesDir, "logs").apply { mkdirs() }
        logFile = File(dir, "sniffer_$ts.log")
        csvFile = File(dir, "sniffer_$ts.csv")
        logFile!!.createNewFile()
        csvFile!!.createNewFile()
        _events.emit(LogEvent.Started(logFile!!))
        logFile!!
    }

    suspend fun write(record: LogRecord) = withContext(Dispatchers.IO) {
        val rawLine = buildString {
            append(record.absoluteTimestampMs)
            append(",")
            append(record.relativeTimestampMs)
            append(",")
            append(record.raw)
            if (record.bookmark != null) {
                append(",bookmark:")
                append(record.bookmark)
            }
        }
        logFile?.appendText(rawLine + "\n")
        csvFile?.appendText(record.toCsvRow() + "\n")
    }

    suspend fun bookmark(label: String, timestampMs: Long, relativeMs: Long) {
        write(
            LogRecord(
                absoluteTimestampMs = timestampMs,
                relativeTimestampMs = relativeMs,
                raw = "BOOKMARK",
                bookmark = label
            )
        )
    }

    suspend fun stop() = withContext(Dispatchers.IO) {
        val lf = logFile
        logFile = null
        csvFile = null
        if (lf != null) {
            _events.emit(LogEvent.Stopped(lf))
        }
    }

    fun listLogs(): List<File> {
        val dir = File(context.filesDir, "logs")
        return dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun latestCsv(): File? = csvFile
}

sealed class LogEvent {
    data class Started(val file: File) : LogEvent()
    data class Stopped(val file: File) : LogEvent()
}
