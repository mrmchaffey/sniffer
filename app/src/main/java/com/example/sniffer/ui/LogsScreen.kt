package com.example.sniffer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sniffer.SnifferViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import android.content.Intent

@Composable
fun LogsScreen(viewModel: SnifferViewModel, padding: PaddingValues) {
    val logs by viewModel.logs.collectAsState()
    val logging by viewModel.logging.collectAsState()
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(padding).padding(16.dp)) {
        Text("Export logs")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs) { file ->
                Text(file.name)
            }
        }
        if (logs.isNotEmpty()) {
            Button(onClick = {
                val uri = FileProvider.getUriForFile(context, context.packageName + ".provider", logs.first())
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Share log"))
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Share newest log")
            }
        }
        Button(onClick = { viewModel.stopLogging() }, enabled = logging, modifier = Modifier.fillMaxWidth()) {
            Text("Stop logging")
        }
    }
}
