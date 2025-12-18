package com.example.sniffer.transport

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed class TransportEvent {
    data class Connected(val details: String) : TransportEvent()
    data class Disconnected(val reason: String? = null) : TransportEvent()
    data class Error(val message: String) : TransportEvent()
    data class BytesReceived(val bytes: ByteArray) : TransportEvent()
    data class BytesSent(val bytes: ByteArray) : TransportEvent()
}

enum class ConnectionType {
    BLUETOOTH_SPP,
    USB_SERIAL
}

interface Transport {
    val events: Flow<TransportEvent>
    val status: StateFlow<TransportStatus>

    suspend fun connect()
    suspend fun disconnect()
    suspend fun send(data: ByteArray)
}

data class TransportConfig(
    val connectionType: ConnectionType,
    val bluetoothName: String? = null,
    val bluetoothMac: String? = null,
    val usbVid: Int? = null,
    val usbPid: Int? = null
)

data class TransportStatus(
    val connected: Boolean = false,
    val description: String = "Disconnected",
    val bytesReceived: Long = 0,
    val bytesSent: Long = 0
)
