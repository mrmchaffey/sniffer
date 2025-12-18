package com.example.sniffer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sniffer.logging.LogRecord
import com.example.sniffer.logging.LogWriter
import com.example.sniffer.protocol.Frame
import com.example.sniffer.protocol.Protocol
import com.example.sniffer.protocol.VtV2Protocol
import com.example.sniffer.transport.ConnectionType
import com.example.sniffer.transport.Transport
import com.example.sniffer.transport.TransportConfig
import com.example.sniffer.transport.TransportEvent
import com.example.sniffer.transport.TransportStatus
import com.example.sniffer.transport.StubBluetoothTransport
import com.example.sniffer.transport.StubUsbTransport
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class SnifferViewModel(
    private val context: Context,
    private val protocol: Protocol = VtV2Protocol(),
    private val transportProvider: (TransportConfig) -> Transport = { config ->
        when (config.connectionType) {
            ConnectionType.BLUETOOTH_SPP -> StubBluetoothTransport(config)
            ConnectionType.USB_SERIAL -> StubUsbTransport(config)
        }
    }
) : ViewModel() {
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 32, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val messages = _messages.asSharedFlow()

    private val _transportStatus = MutableStateFlow(TransportStatus())
    val transportStatus: StateFlow<TransportStatus> = _transportStatus

    private val _frames = MutableStateFlow<List<Frame>>(emptyList())
    val frames: StateFlow<List<Frame>> = _frames

    private val _logging = MutableStateFlow(false)
    val logging: StateFlow<Boolean> = _logging

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected

    private val _filters = MutableStateFlow(LogFilters())
    val filters: StateFlow<LogFilters> = _filters

    private val _metrics = MutableStateFlow(StreamMetrics())
    val metrics: StateFlow<StreamMetrics> = _metrics

    private val _logs = MutableStateFlow<List<File>>(emptyList())
    val logs: StateFlow<List<File>> = _logs

    private val logger = LogWriter(context)
    private var logStartTime: Long = 0L
    private var currentTransport: Transport? = null
    private var listenJob: Job? = null
    private var metricsWindowStart: Long = System.currentTimeMillis()
    private var bytesInWindow: Long = 0
    private var framesInWindow: Int = 0

    init {
        _logs.value = logger.listLogs()
        viewModelScope.launch {
            logger.events.collect {
                _logs.value = logger.listLogs()
            }
        }
    }

    fun updateFilters(newFilters: LogFilters) {
        _filters.value = newFilters
    }

    fun connect(config: TransportConfig) {
        viewModelScope.launch {
            val transport = transportProvider(config)
            currentTransport = transport
            _messages.emit("Connecting via ${config.connectionType}…")
            transport.connect()
            _connected.value = true
            _transportStatus.value = transport.status.value
            listenToTransport(transport)
            sendProtocolCommands(protocol.initReadOnly())
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            currentTransport?.disconnect()
            listenJob?.cancel()
            _connected.value = false
            _logging.value = false
            _messages.emit("Disconnected")
        }
    }

    fun startLogging() {
        viewModelScope.launch {
            if (currentTransport == null) {
                _messages.emit("Connect to adapter first")
                return@launch
            }
            logStartTime = System.currentTimeMillis()
            logger.start()
            _logs.value = logger.listLogs()
            _logging.value = true
            sendProtocolCommands(protocol.startMonitor())
        }
    }

    fun stopLogging() {
        viewModelScope.launch {
            sendProtocolCommands(protocol.stopMonitor())
            logger.stop()
            _logging.value = false
            _logs.value = logger.listLogs()
        }
    }

    fun bookmark(label: String) {
        viewModelScope.launch {
            if (!_logging.value) return@launch
            val now = System.currentTimeMillis()
            val rel = now - logStartTime
            logger.bookmark(label, now, rel)
        }
    }

    private suspend fun sendProtocolCommands(commands: List<String>) {
        val tx = currentTransport ?: return
        for (cmd in commands) {
            tx.send((cmd + "\r").toByteArray())
            _messages.emit("TX: $cmd")
        }
    }

    private fun listenToTransport(transport: Transport) {
        listenJob?.cancel()
        listenJob = viewModelScope.launch {
            transport.events.collect { event ->
                when (event) {
                    is TransportEvent.BytesReceived -> {
                        _transportStatus.value =
                            _transportStatus.value.copy(
                                bytesReceived = _transportStatus.value.bytesReceived + event.bytes.size
                            )
                        handleIncoming(String(event.bytes))
                    }
                    is TransportEvent.BytesSent -> {
                        _transportStatus.value =
                            _transportStatus.value.copy(
                                bytesSent = _transportStatus.value.bytesSent + event.bytes.size
                            )
                        _messages.emit("Sent ${event.bytes.size} bytes")
                    }
                    is TransportEvent.Connected -> {
                        _transportStatus.value =
                            _transportStatus.value.copy(connected = true, description = event.details)
                        _messages.emit(event.details)
                    }
                    is TransportEvent.Disconnected -> {
                        _transportStatus.value =
                            _transportStatus.value.copy(connected = false, description = event.reason ?: "Disconnected")
                        _messages.emit("Disconnected: ${event.reason ?: ""}")
                    }
                    is TransportEvent.Error -> _messages.emit(event.message)
                }
            }
        }
    }

    private suspend fun handleIncoming(rawChunk: String) {
        val lines = rawChunk.split("\n")
        val filteredFrames = mutableListOf<Frame>()
        lines.forEach { line ->
            val baseStart = if (logStartTime == 0L) System.currentTimeMillis() else logStartTime
            val frame = protocol.parseLine(line, baseStart) ?: return@forEach
            if (_filters.value.matches(frame)) {
                filteredFrames.add(frame)
            }
            if (_logging.value) {
                logger.write(frame.toLogRecord())
            }
            framesInWindow += 1
        }
        bytesInWindow += rawChunk.toByteArray().size
        if (filteredFrames.isNotEmpty()) {
            _frames.value = (_frames.value + filteredFrames).takeLast(200)
        }
        updateMetricsIfNeeded()
    }

    private fun updateMetricsIfNeeded() {
        val now = System.currentTimeMillis()
        if (now - metricsWindowStart >= 1000) {
            _metrics.value = StreamMetrics(
                bytesPerSecond = bytesInWindow,
                framesPerSecond = framesInWindow,
                droppedFrames = 0
            )
            metricsWindowStart = now
            bytesInWindow = 0
            framesInWindow = 0
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return SnifferViewModel(context.applicationContext) as T
            }
        }
    }
}

data class StreamMetrics(
    val bytesPerSecond: Long = 0,
    val framesPerSecond: Int = 0,
    val droppedFrames: Long = 0
)

data class LogFilters(
    val includeId: String? = null,
    val excludeId: String? = null,
    val includeText: String? = null,
    val excludeText: String? = null
) {
    fun matches(frame: Frame): Boolean {
        if (!includeId.isNullOrBlank() && frame.arbitrationId?.contains(includeId, ignoreCase = true) != true) return false
        if (!excludeId.isNullOrBlank() && frame.arbitrationId?.contains(excludeId, ignoreCase = true) == true) return false
        if (!includeText.isNullOrBlank() && !frame.raw.contains(includeText, ignoreCase = true)) return false
        if (!excludeText.isNullOrBlank() && frame.raw.contains(excludeText, ignoreCase = true)) return false
        return true
    }
}
