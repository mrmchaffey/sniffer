package com.example.sniffer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sniffer.SnifferViewModel

@Composable
fun LiveScreen(viewModel: SnifferViewModel, padding: PaddingValues) {
    val frames by viewModel.frames.collectAsState()
    val logging by viewModel.logging.collectAsState()
    val filters by viewModel.filters.collectAsState()
    val metrics by viewModel.metrics.collectAsState()
    val connected by viewModel.connected.collectAsState()
    val console = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            console.add(message)
            if (console.size > 100) console.removeFirst()
        }
    }

    var includeId by remember { mutableStateOf(filters.includeId.orEmpty()) }
    var excludeId by remember { mutableStateOf(filters.excludeId.orEmpty()) }
    var includeText by remember { mutableStateOf(filters.includeText.orEmpty()) }
    var excludeText by remember { mutableStateOf(filters.excludeText.orEmpty()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(padding).padding(16.dp)) {
        Text("Status: ${if (connected) "Connected" else "Disconnected"} | Logging: ${if (logging) "On" else "Off"}")
        Text("Bytes/sec: ${metrics.bytesPerSecond} | Frames/sec: ${metrics.framesPerSecond} | Dropped: ${metrics.droppedFrames}")

        RowFilters(
            includeId = includeId,
            excludeId = excludeId,
            includeText = includeText,
            excludeText = excludeText,
            onApply = {
                viewModel.updateFilters(
                    filters.copy(
                        includeId = includeId.ifBlank { null },
                        excludeId = excludeId.ifBlank { null },
                        includeText = includeText.ifBlank { null },
                        excludeText = excludeText.ifBlank { null }
                    )
                )
            }
        )

        Button(onClick = { if (logging) viewModel.stopLogging() else viewModel.startLogging() }) {
            Text(if (logging) "Stop logging" else "Start logging")
        }

        Button(onClick = { viewModel.bookmark("Event") }, enabled = logging) {
            Text("Bookmark")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(frames.takeLast(200)) { frame ->
                Text("${frame.relativeTimestampMs}ms | ${frame.raw}")
            }
        }

        Text("Diagnostic console (TX/RX)")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(console.toList()) { msg ->
                Text(msg)
            }
        }
    }
}

@Composable
private fun RowFilters(
    includeId: String,
    excludeId: String,
    includeText: String,
    excludeText: String,
    onApply: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(value = includeId, onValueChange = { includeId = it }, label = { Text("Include ID") }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("e.g., 10F") })
        OutlinedTextField(value = excludeId, onValueChange = { excludeId = it }, label = { Text("Exclude ID") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = includeText, onValueChange = { includeText = it }, label = { Text("Include text") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = excludeText, onValueChange = { excludeText = it }, label = { Text("Exclude text") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) { Text("Apply filters") }
    }
}
