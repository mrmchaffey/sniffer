package com.example.sniffer.transport

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * Placeholder USB serial transport. Replace with real UsbManager + serial stack.
 */
class StubUsbTransport(
    private val config: TransportConfig,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : Transport {
    private val _events = MutableSharedFlow<TransportEvent>(extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    override val events: Flow<TransportEvent> = _events.asSharedFlow()

    private val _status = MutableStateFlow(TransportStatus())
    override val status: StateFlow<TransportStatus> = _status.asStateFlow()

    override suspend fun connect() {
        // TODO: Detect and open USB device using config.usbVid/config.usbPid
        _status.update { it.copy(connected = true, description = "Connected (stub USB)") }
        _events.emit(TransportEvent.Connected("Stub USB connected"))
    }

    override suspend fun disconnect() {
        _status.update { it.copy(connected = false, description = "Disconnected") }
        _events.emit(TransportEvent.Disconnected())
    }

    override suspend fun send(data: ByteArray) {
        if (!_status.value.connected) {
            _events.emit(TransportEvent.Error("Cannot send while disconnected"))
            return
        }
        _status.update { it.copy(bytesSent = it.bytesSent + data.size) }
        _events.emit(TransportEvent.BytesSent(data))
    }
}
