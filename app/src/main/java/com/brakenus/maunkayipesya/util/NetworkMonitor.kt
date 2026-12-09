package com.brakenus.maunkayipesya.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConnectivityUiState(
    val isOnline: Boolean,
    val lastCheckedTime: String,
    val recheck: () -> Boolean
)

/**
 * Cihazın aktif internet bağlantısını ConnectivityManager üzerinden güvenle izler.
 */
object NetworkMonitor {

    fun checkIsOnline(context: Context): Boolean = runCatching {
        val manager = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager ?: return false
        val activeNetwork = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(activeNetwork) ?: return false
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }.getOrDefault(false)

    fun currentTimeLabel(): String {
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag("tr-TR"))
        return formatter.format(Date())
    }
}

@Composable
fun rememberConnectivityState(): ConnectivityUiState {
    val context = LocalContext.current.applicationContext
    var isOnline by remember { mutableStateOf(NetworkMonitor.checkIsOnline(context)) }
    var lastCheckedTime by remember { mutableStateOf(NetworkMonitor.currentTimeLabel()) }

    DisposableEffect(context) {
        val mainHandler = Handler(Looper.getMainLooper())
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        val updateFromSystem = {
            mainHandler.post {
                isOnline = NetworkMonitor.checkIsOnline(context)
                lastCheckedTime = NetworkMonitor.currentTimeLabel()
            }
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                updateFromSystem()
            }

            override fun onLost(network: Network) {
                updateFromSystem()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val onlineNow = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                mainHandler.post {
                    isOnline = onlineNow
                    lastCheckedTime = NetworkMonitor.currentTimeLabel()
                }
            }
        }

        val registered = runCatching {
            manager?.registerDefaultNetworkCallback(callback)
            manager != null
        }.getOrDefault(false)

        onDispose {
            if (registered) {
                runCatching { manager?.unregisterNetworkCallback(callback) }
            }
        }
    }

    val recheck = remember(context) {
        {
            val onlineNow = NetworkMonitor.checkIsOnline(context)
            isOnline = onlineNow
            lastCheckedTime = NetworkMonitor.currentTimeLabel()
            onlineNow
        }
    }

    return ConnectivityUiState(
        isOnline = isOnline,
        lastCheckedTime = lastCheckedTime,
        recheck = recheck
    )
}
