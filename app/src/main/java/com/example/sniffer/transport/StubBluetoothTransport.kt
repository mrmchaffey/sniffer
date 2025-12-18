package com.example.sniffer.transport

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay

/**
 * Placeholder Bluetooth SPP transport. Replace internals with real adapter logic.
 */
class StubBluetoothTransport(
    private val config: TransportConfig,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) : Transport {
    private val _events = MutableSharedFlow<TransportEvent>(extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    override val events: Flow<TransportEvent> = _events.asSharedFlow()

    private val _status = MutableStateFlow(TransportStatus())
    override val status: StateFlow<TransportStatus> = _status.asStateFlow()

    override suspend fun connect() {
        _status.update { it.copy(description = "Connecting via Bluetooth…") }
        // TODO: Implement actual SPP discovery and socket connection using config.bluetoothName/MAC
        delay(300)
        _status.update { it.copy(connected = true, description = "Connected (stub)") }
        _events.emit(TransportEvent.Connected("Stub Bluetooth connected"))
    }

    override suspend fun disconnect() {
        _status.update { it.copy(connected = false, description = "Disconnected") }
        _events.emit(TransportEvent.Disconnected())
    }

    override suspend fun send(data: ByteArray) {
        // Guardrail: only allow sending when explicitly called by read-only protocol setup
        if (!_status.value.connected) {
            _events.emit(TransportEvent.Error("Cannot send while disconnected"))
            return
        }
        _status.update { it.copy(bytesSent = it.bytesSent + data.size) }
        _events.emit(TransportEvent.BytesSent(data))
    }

    /**
     * Helper to simulate incoming data during development. Replace with real socket reads.
     */
    fun injectIncoming(rawLine: String) {
        scope.launch {
            val bytes = (rawLine + "\r\n").toByteArray()
            _status.update { it.copy(bytesReceived = it.bytesReceived + bytes.size) }
            _events.emit(TransportEvent.BytesReceived(bytes))
        }
    }
}
