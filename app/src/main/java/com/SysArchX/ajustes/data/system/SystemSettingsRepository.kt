package com.SysArchX.ajustes.data.system

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.telephony.TelephonyManager
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Locale

data class DeviceSnapshot(
    val manufacturer: String,
    val model: String,
    val deviceName: String,
    val androidVersion: String,
    val sdkInt: Int,
    val oneUiVersion: String?,
    val buildNumber: String,
    val batteryPercent: Int,
    val batteryCharging: Boolean,
    val batteryStatus: String,
    val batteryHealth: String,
    val batteryTemperatureC: Float?,
    val batteryVoltageMv: Int?,
    val batteryTechnology: String?,
    val wifiConnected: Boolean,
    val wifiSsid: String?,
    val networkLabel: String,
    val bluetoothEnabled: Boolean?,
    val airplaneMode: Boolean,
    val vpnConnected: Boolean,
    val cellularOperator: String?,
    val cellularConnected: Boolean,
    val storageUsedBytes: Long,
    val storageTotalBytes: Long,
    val storageFreeBytes: Long,
    val ipv4Address: String?,
    val nfcEnabled: Boolean?,
    val ramTotalBytes: Long,
    val ramAvailableBytes: Long,
) {
    val storageUsedPercent: Float
        get() = if (storageTotalBytes > 0L) storageUsedBytes.toFloat() / storageTotalBytes.toFloat() else 0f

    val wifiStatus: String
        get() = when {
            !wifiConnected -> "Desativado"
            !wifiSsid.isNullOrBlank() -> wifiSsid
            else -> "Conectado"
        }

    val bluetoothStatus: String
        get() = when (bluetoothEnabled) {
            true -> "Ativado"
            false -> "Desativado"
            null -> "—"
        }

    val vpnStatus: String
        get() = if (vpnConnected) "Conectado" else "Desativado"

    val cellularStatus: String
        get() = when {
            cellularConnected && !cellularOperator.isNullOrBlank() -> cellularOperator
            cellularConnected -> "Ativado"
            else -> "Sem serviço"
        }

    val hotspotStatus: String
        get() = "Desativado"
}

object SystemActions {
    const val WIFI_SETTINGS = Settings.ACTION_WIFI_SETTINGS
    const val BLUETOOTH_SETTINGS = Settings.ACTION_BLUETOOTH_SETTINGS
    const val DATA_USAGE_SETTINGS = Settings.ACTION_DATA_USAGE_SETTINGS
    const val VPN_SETTINGS = Settings.ACTION_VPN_SETTINGS
    const val AIRPLANE_SETTINGS = Settings.ACTION_AIRPLANE_MODE_SETTINGS
    const val ACCESSIBILITY_SETTINGS = Settings.ACTION_ACCESSIBILITY_SETTINGS
    const val PRIVACY_SETTINGS = Settings.ACTION_PRIVACY_SETTINGS
    const val SECURITY_SETTINGS = Settings.ACTION_SECURITY_SETTINGS
    const val SCREENSAVER_SETTINGS = "android.settings.SCREENSAVER_SETTINGS"
    const val NOTIFICATION_SETTINGS = "android.settings.NOTIFICATION_SETTINGS"
    const val SOUND_SETTINGS = Settings.ACTION_SOUND_SETTINGS
    const val ZEN_PRIORITY_SETTINGS = Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS
    const val ZEN_ACCESS_SETTINGS = Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
    const val USAGE_ACCESS_SETTINGS = Settings.ACTION_USAGE_ACCESS_SETTINGS
    const val APPLICATION_SETTINGS = Settings.ACTION_APPLICATION_SETTINGS
    const val DEVELOPMENT_SETTINGS = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
    const val LOCALE_SETTINGS = Settings.ACTION_LOCALE_SETTINGS
    const val INPUT_METHOD_SETTINGS = Settings.ACTION_INPUT_METHOD_SETTINGS
    const val DATE_SETTINGS = Settings.ACTION_DATE_SETTINGS
    const val DISPLAY_SETTINGS = Settings.ACTION_DISPLAY_SETTINGS
    const val BATTERY_SAVER_SETTINGS = Settings.ACTION_BATTERY_SAVER_SETTINGS
    const val NFC_SETTINGS = Settings.ACTION_NFC_SETTINGS
    const val DEVICE_INFO_SETTINGS = Settings.ACTION_DEVICE_INFO_SETTINGS
    const val EMERGENCY_SETTINGS = "android.settings.EMERGENCY_SETTINGS"
    const val WALLPAPER = Intent.ACTION_SET_WALLPAPER
}

/**
 * Camada de leitura/controle de configurações reais do Android.
 * Toda leitura é defensiva: permissões ausentes viram valores neutros.
 */
class SystemSettingsRepository(private val context: Context) {

    // ---------------- Snapshot completo ----------------

    fun snapshot(): DeviceSnapshot {
        val battery = readBattery()
        val network = readNetwork()
        val storage = readStorage()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = android.app.ActivityManager.MemoryInfo().also {
            activityManager?.getMemoryInfo(it)
        }
        val manufacturer = Build.MANUFACTURER.orEmpty()
            .replaceFirstChar { it.titlecase(Locale.getDefault()) }
            .ifBlank { "Android" }
        val model = Build.MODEL.orEmpty().ifBlank { "Desconhecido" }
        val name = if (model.startsWith(manufacturer, ignoreCase = true)) model else "$manufacturer $model"
        return DeviceSnapshot(
            manufacturer = manufacturer,
            model = model,
            deviceName = name,
            androidVersion = Build.VERSION.RELEASE ?: "—",
            sdkInt = Build.VERSION.SDK_INT,
            oneUiVersion = readSystemProperty("ro.build.version.oneui"),
            buildNumber = Build.DISPLAY ?: "—",
            batteryPercent = battery.percent,
            batteryCharging = battery.charging,
            batteryStatus = battery.status,
            batteryHealth = battery.health,
            batteryTemperatureC = battery.temperatureC,
            batteryVoltageMv = battery.voltageMv,
            batteryTechnology = battery.technology,
            wifiConnected = network.wifi,
            wifiSsid = network.ssid,
            networkLabel = network.label,
            bluetoothEnabled = readBluetoothEnabled(),
            airplaneMode = readAirplaneMode(),
            vpnConnected = network.vpn,
            cellularOperator = network.operatorName,
            cellularConnected = network.cellular,
            storageUsedBytes = storage.used,
            storageTotalBytes = storage.total,
            storageFreeBytes = storage.free,
            ipv4Address = readIpv4Address(),
            nfcEnabled = readNfcEnabled(),
            ramTotalBytes = memInfo.totalMem,
            ramAvailableBytes = memInfo.availMem,
        )
    }

    // ---------------- Bateria ----------------

    private data class BatteryInfo(
        val percent: Int,
        val charging: Boolean,
        val status: String,
        val health: String,
        val temperatureC: Float?,
        val voltageMv: Int?,
        val technology: String?,
    )

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun readBattery(): BatteryInfo {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val managerCapacity = manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: Int.MIN_VALUE
        val intent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Throwable) {
            null
        }
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = when {
            managerCapacity in 0..100 -> managerCapacity
            level >= 0 && scale > 0 -> (level * 100f / scale).toInt().coerceIn(0, 100)
            else -> 0
        }
        val rawStatus = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = rawStatus == BatteryManager.BATTERY_STATUS_CHARGING ||
            rawStatus == BatteryManager.BATTERY_STATUS_FULL ||
            manager?.isCharging == true
        val statusText = when (rawStatus) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Carregando"
            BatteryManager.BATTERY_STATUS_FULL -> "Carregada"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Descarregando"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Não está carregando"
            else -> "—"
        }
        val healthText = when (intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Boa"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Superaquecida"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Inoperante"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Tensão excessiva"
            BatteryManager.BATTERY_HEALTH_COLD -> "Fria"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Falha não especificada"
            else -> "—"
        }
        val temperature = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            ?.takeIf { it != Int.MIN_VALUE }
            ?.let { it / 10f }
        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)?.takeIf { it > 0 }
        val technology = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
        return BatteryInfo(percent, charging, statusText, healthText, temperature, voltage, technology)
    }

    // ---------------- Rede ----------------

    private data class NetworkData(
        val wifi: Boolean,
        val cellular: Boolean,
        val vpn: Boolean,
        val ethernet: Boolean,
        val ssid: String?,
        val operatorName: String?,
        val label: String,
    )

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private fun readNetwork(): NetworkData {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        var wifi = false
        var cellular = false
        var ethernet = false
        var vpn = false
        try {
            val active = cm?.activeNetwork
            val caps = active?.let { network -> cm.getNetworkCapabilities(network) }
            if (caps != null) {
                wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                cellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                ethernet = caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                vpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            }
            if (!vpn) {
                val all = try {
                    cm?.allNetworks ?: emptyArray()
                } catch (_: Throwable) {
                    emptyArray()
                }
                vpn = all.any { network ->
                    try {
                        cm?.getNetworkCapabilities(network)
                            ?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
                    } catch (_: Throwable) {
                        false
                    }
                }
            }
        } catch (_: Throwable) {
            // mantém valores neutros
        }

        var ssid: String? = null
        if (wifi) {
            try {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                val raw = wifiManager?.connectionInfo?.ssid
                if (!raw.isNullOrBlank() && raw != "<unknown ssid>") {
                    ssid = raw.trim('"')
                }
            } catch (_: Throwable) {
                ssid = null
            }
        }

        var operatorName: String? = null
        try {
            val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            operatorName = telephony?.networkOperatorName?.takeIf { it.isNotBlank() }
                ?: telephony?.simOperatorName?.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            operatorName = null
        }

        val label = when {
            wifi && !ssid.isNullOrBlank() -> ssid
            wifi -> "Wi-Fi"
            ethernet -> "Ethernet"
            cellular && !operatorName.isNullOrBlank() -> "Celular · $operatorName"
            cellular -> "Celular"
            vpn -> "VPN"
            else -> "Sem conexão"
        }
        return NetworkData(wifi, cellular, vpn, ethernet, ssid, operatorName, label)
    }

    @SuppressLint("MissingPermission")
    private fun readBluetoothEnabled(): Boolean? {
        return try {
            (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothAdapter)?.isEnabled
        } catch (_: Throwable) {
            null
        }
    }

    private fun readAirplaneMode(): Boolean {
        return try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        } catch (_: Throwable) {
            false
        }
    }

    private fun readNfcEnabled(): Boolean? {
        return try {
            NfcAdapter.getDefaultAdapter(context)?.isEnabled
        } catch (_: Throwable) {
            null
        }
    }

    private fun readIpv4Address(): String? {
        return try {
            NetworkInterface.getNetworkInterfaces()?.toList()
                ?.asSequence()
                ?.filter { it.isUp && !it.isLoopback }
                ?.flatMap { it.inetAddresses.toList().asSequence() }
                ?.filterIsInstance<Inet4Address>()
                ?.firstOrNull { it.isSiteLocalAddress }
                ?.hostAddress
        } catch (_: Throwable) {
            null
        }
    }

    // ---------------- Armazenamento ----------------

    private data class StorageData(val used: Long, val total: Long, val free: Long)

    private fun readStorage(): StorageData {
        return try {
            val stat = StatFs(Environment.getDataDirectory().absolutePath)
            val total = stat.totalBytes
            val free = stat.availableBytes
            StorageData(used = (total - free).coerceAtLeast(0L), total = total, free = free)
        } catch (_: Throwable) {
            StorageData(0L, 0L, 0L)
        }
    }

    // ---------------- Propriedades do sistema ----------------

    private fun readSystemProperty(key: String): String? {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java)
            (method.invoke(null, key) as? String)?.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        }
    }

    // ---------------- Ações: Intents nativos ----------------

    /** Abre uma tela de configurações do sistema. Se a ação falhar, tenta o fallback. */
    fun openSettings(action: String, fallback: String? = Settings.ACTION_SETTINGS): Boolean {
        return try {
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Throwable) {
            if (!fallback.isNullOrBlank() && fallback != action) {
                try {
                    context.startActivity(Intent(fallback).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    true
                } catch (_: Throwable) {
                    false
                }
            } else {
                false
            }
        }
    }

    fun openIntent(intent: Intent): Boolean {
        return try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun openWriteSettingsPermission() {
        try {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            openSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun openAppDetails() {
        try {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}"),
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            openSettings(Settings.ACTION_APPLICATION_SETTINGS)
        }
    }

    // ---------------- Brilho ----------------

    fun canWriteSystemSettings(): Boolean = try {
        Settings.System.canWrite(context)
    } catch (_: Throwable) {
        false
    }

    fun systemBrightness(): Int = try {
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
    } catch (_: Throwable) {
        128
    }

    fun setSystemBrightness(value: Int): Boolean {
        if (!canWriteSystemSettings()) return false
        return try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value.coerceIn(1, 255),
            )
            true
        } catch (_: Throwable) {
            false
        }
    }

    // ---------------- Settings.System genérico (com root opcional) ----------------

    fun systemInt(key: String, default: Int = 0): Int = try {
        Settings.System.getInt(context.contentResolver, key, default)
    } catch (_: Throwable) {
        default
    }

    /**
     * Grava um Settings.System. Usa WRITE_SETTINGS quando concedido; se não,
     * tenta `settings put` via root (RootShell). Retorna false se não conseguiu.
     */
    fun setSystemInt(key: String, value: Int): Boolean {
        if (canWriteSystemSettings()) {
            return try {
                Settings.System.putInt(context.contentResolver, key, value)
                true
            } catch (_: Throwable) {
                false
            }
        }
        if (RootShell.isRootAvailable()) {
            return RootShell.settingsPut("system", key, value.toString())
        }
        return false
    }

    // ---------------- Áudio / vibração ----------------

    fun audioManager(): AudioManager? =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
}
