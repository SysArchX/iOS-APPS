package com.SysArchX.ajustes.data.system

import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Stable
class SystemState(
    val snapshot: DeviceSnapshot,
    val repository: SystemSettingsRepository,
    private val refreshBlock: () -> Unit,
) {
    fun refresh() = refreshBlock()
}

/** Lê os dados reais e observa mudanças de bateria, rede, Wi-Fi, Bluetooth e modo avião. */
@Composable
fun rememberSystemState(): SystemState {
    val appContext = LocalContext.current.applicationContext
    val repository = remember(appContext) { SystemSettingsRepository(appContext) }
    var snapshot by remember(repository) { mutableStateOf(repository.snapshot()) }
    val refresh: () -> Unit = remember(repository) { { snapshot = repository.snapshot() } }

    DisposableEffect(repository) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                refresh()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_BATTERY_LOW)
            addAction(Intent.ACTION_BATTERY_OKAY)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction("android.net.conn.CONNECTIVITY_CHANGE")
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        }
        try {
            ContextCompat.registerReceiver(appContext, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (_: Throwable) {
            // sem observação em tempo real; o snapshot continua válido
        }
        onDispose {
            try {
                appContext.unregisterReceiver(receiver)
            } catch (_: Throwable) {
                // já removido
            }
        }
    }

    return remember(snapshot, repository, refresh) { SystemState(snapshot, repository, refresh) }
}
