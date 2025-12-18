package com.example.sniffer

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class SnifferApp : Application() {
    val appScope = CoroutineScope(SupervisorJob())

    override fun onTerminate() {
        super.onTerminate()
        try {
            appScope.cancel()
        } catch (t: Throwable) {
            Log.w("SnifferApp", "Failed to cancel scope", t)
        }
    }
}
