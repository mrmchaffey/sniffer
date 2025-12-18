package com.example.sniffer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sniffer.SnifferViewModel
import com.example.sniffer.transport.ConnectionType
import com.example.sniffer.transport.TransportConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectScreen(viewModel: SnifferViewModel, padding: PaddingValues) {
    var connectionType by remember { mutableStateOf(ConnectionType.BLUETOOTH_SPP) }
    var bluetoothName by remember { mutableStateOf("BT_DEVICE") }
    var bluetoothMac by remember { mutableStateOf("AA:BB:CC:DD:EE:FF") }
    var usbVid by remember { mutableStateOf("USB_VID") }
    var usbPid by remember { mutableStateOf("USB_PID") }
    var safetyChecked by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(padding).padding(16.dp)
    ) {
        Text("Connection type")
        RowedToggle(connectionType) { connectionType = it }
        if (connectionType == ConnectionType.BLUETOOTH_SPP) {
            OutlinedTextField(
                value = bluetoothName,
                onValueChange = { bluetoothName = it },
                label = { Text("BT device name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bluetoothMac,
                onValueChange = { bluetoothMac = it },
                label = { Text("BT MAC (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            OutlinedTextField(
                value = usbVid,
                onValueChange = { usbVid = it },
                label = { Text("USB VID") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = usbPid,
                onValueChange = { usbPid = it },
                label = { Text("USB PID") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Divider()
        Text("Safety: read-only capture only. No flashing or active tests.")
        RowWithCheckbox(checked = safetyChecked, onCheckedChange = { safetyChecked = it })

        Button(
            enabled = safetyChecked,
            onClick = {
                val config = TransportConfig(
                    connectionType = connectionType,
                    bluetoothName = bluetoothName,
                    bluetoothMac = bluetoothMac,
                    usbVid = usbVid.toIntOrNull(),
                    usbPid = usbPid.toIntOrNull()
                )
                viewModel.connect(config)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Connect") }

        Button(onClick = { viewModel.disconnect() }, modifier = Modifier.fillMaxWidth()) {
            Text("Disconnect")
        }
    }
}

@Composable
private fun RowedToggle(selected: ConnectionType, onSelected: (ConnectionType) -> Unit) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = { onSelected(ConnectionType.BLUETOOTH_SPP) }) {
            Text("Bluetooth SPP ${if (selected == ConnectionType.BLUETOOTH_SPP) "✓" else ""}")
        }
        TextButton(onClick = { onSelected(ConnectionType.USB_SERIAL) }) {
            Text("USB Serial ${if (selected == ConnectionType.USB_SERIAL) "✓" else ""}")
        }
    }
}

@Composable
private fun RowWithCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text("I UNDERSTAND this app is read-only and avoids any flash/actuator commands.")
    }
}
