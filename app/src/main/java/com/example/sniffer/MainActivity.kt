package com.example.sniffer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sniffer.ui.SnifferNavHost
import com.example.sniffer.ui.theme.SnifferTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SnifferViewModel by viewModels {
        SnifferViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppContent(viewModel)
        }
    }
}

@Composable
private fun AppContent(viewModel: SnifferViewModel) {
    SnifferTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            SnifferNavHost(viewModel)
        }
    }
}
