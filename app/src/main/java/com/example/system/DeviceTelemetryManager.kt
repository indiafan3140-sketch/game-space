package com.example.system

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.Display
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt

data class DeviceTelemetry(
    val deviceModel: String = "${Build.MANUFACTURER} ${Build.MODEL}",
    val androidVersion: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val cpuFreqMhz: Int? = null,
    val totalRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val usedRamPercent: Int = 0,
    val batteryPercent: Int = 100,
    val batteryTempCelsius: Float = 32.0f,
    val isCharging: Boolean = false,
    val batteryVoltageMv: Int = 4000,
    val thermalStatusLabel: String = "Optimal",
    val supportedRefreshRates: List<Int> = listOf(60),
    val currentRefreshRate: Int = 60,
    val screenResolution: String = "1080 × 2400",
    val currentSmallestWidthDp: Int = 360,
    val densityDpi: Int = 420,
    val networkType: String = "Checking...",
    val pingMs: Int? = null,
    val pingHistory: List<Int> = emptyList(),
    val canDrawOverlays: Boolean = false,
    val hasDndPolicyAccess: Boolean = false,
    val isDndCurrentlyActive: Boolean = false
)

data class BoostResult(
    val freedMb: Int,
    val beforePercent: Int,
    val afterPercent: Int
)

class DeviceTelemetryManager(private val context: Context) {

    fun readSnapshot(previousPings: List<Int> = emptyList(), latestPing: Int? = null): DeviceTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedPct = (((totalMb - availMb).toFloat() / totalMb.toFloat()) * 100f)
            .roundToInt()
            .coerceIn(0, 100)

        val batteryIntent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 100
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320) ?: 320
        val tempC = tempTenths / 10f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4000) ?: 4000

        val thermalLabel = readThermalLabel(tempC)

        val displayMetrics = context.resources.displayMetrics
        val config = context.resources.configuration
        val resolution = "${displayMetrics.widthPixels} × ${displayMetrics.heightPixels}"
        val swDp = config.smallestScreenWidthDp.takeIf { it > 0 } ?: 360
        val dpi = displayMetrics.densityDpi

        val (supportedHz, currentHz) = readDisplayRefreshRates()
        val cpuMhz = readCpuFreqMhz()
        val netType = readNetworkType()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val hasDnd = nm?.isNotificationPolicyAccessGranted == true
        val dndActive = try {
            nm?.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        } catch (_: Exception) {
            false
        }

        val updatedPings = if (latestPing != null) {
            (previousPings + latestPing).takeLast(16)
        } else {
            previousPings
        }

        return DeviceTelemetry(
            deviceModel = formatDeviceName(),
            androidVersion = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuFreqMhz = cpuMhz,
            totalRamMb = totalMb,
            availableRamMb = availMb,
            usedRamPercent = usedPct,
            batteryPercent = batteryPct,
            batteryTempCelsius = tempC,
            isCharging = isCharging,
            batteryVoltageMv = voltage,
            thermalStatusLabel = thermalLabel,
            supportedRefreshRates = supportedHz,
            currentRefreshRate = currentHz,
            screenResolution = resolution,
            currentSmallestWidthDp = swDp,
            densityDpi = dpi,
            networkType = netType,
            pingMs = latestPing ?: previousPings.lastOrNull(),
            pingHistory = updatedPings,
            canDrawOverlays = Settings.canDrawOverlays(context),
            hasDndPolicyAccess = hasDnd,
            isDndCurrentlyActive = dndActive
        )
    }

    private fun formatDeviceName(): String {
        val mfg = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        return if (model.startsWith(mfg, ignoreCase = true)) model else "$mfg $model"
    }

    private fun readThermalLabel(tempC: Float): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            when (pm?.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> return "Cool"
                PowerManager.THERMAL_STATUS_LIGHT -> return "Warm"
                PowerManager.THERMAL_STATUS_MODERATE -> return "Elevated"
                PowerManager.THERMAL_STATUS_SEVERE,
                PowerManager.THERMAL_STATUS_CRITICAL,
                PowerManager.THERMAL_STATUS_EMERGENCY,
                PowerManager.THERMAL_STATUS_SHUTDOWN -> return "Hot"
            }
        }
        return when {
            tempC < 36f -> "Cool"
            tempC < 41f -> "Optimal"
            tempC < 45f -> "Warm"
            else -> "Hot"
        }
    }

    private fun readDisplayRefreshRates(): Pair<List<Int>, Int> {
        return try {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display != null) {
                val modes = display.supportedModes.map { it.refreshRate.roundToInt() }.distinct().sorted()
                val cur = display.mode.refreshRate.roundToInt()
                (modes.ifEmpty { listOf(60) }) to cur
            } else {
                listOf(60) to 60
            }
        } catch (_: Exception) {
            listOf(60) to 60
        }
    }

    private fun readCpuFreqMhz(): Int? {
        return try {
            val file = File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
            if (file.exists() && file.canRead()) {
                val khz = file.readText().trim().toLongOrNull() ?: return null
                (khz / 1000L).toInt()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readNetworkType(): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return "Offline"
        val network = cm.activeNetwork ?: return "Offline"
        val caps = cm.getNetworkCapabilities(network) ?: return "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile 4G/5G"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
    }

    suspend fun measureLivePingMs(): Int? = withContext(Dispatchers.IO) {
        val targets = listOf("1.1.1.1" to 443, "8.8.8.8" to 53)
        for ((host, port) in targets) {
            var socket: Socket? = null
            try {
                val start = System.nanoTime()
                socket = Socket()
                socket.connect(InetSocketAddress(host, port), 1500)
                val elapsedMs = ((System.nanoTime() - start) / 1_000_000L).toInt().coerceAtLeast(1)
                return@withContext elapsedMs
            } catch (_: Exception) {
                // Try fallback endpoint
            } finally {
                try {
                    socket?.close()
                } catch (_: Exception) {
                }
            }
        }
        null
    }

    suspend fun boostDeviceMemory(): BoostResult = withContext(Dispatchers.IO) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val beforeInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(beforeInfo)
        val totalMb = (beforeInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val beforeAvail = beforeInfo.availMem / (1024L * 1024L)
        val beforePct = (((totalMb - beforeAvail).toFloat() / totalMb.toFloat()) * 100f).roundToInt()

        Runtime.getRuntime().gc()
        kotlinx.coroutines.delay(350)

        val afterInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(afterInfo)
        val afterAvail = afterInfo.availMem / (1024L * 1024L)
        val afterPct = (((totalMb - afterAvail).toFloat() / totalMb.toFloat()) * 100f).roundToInt()
        val freed = (afterAvail - beforeAvail).toInt().coerceAtLeast(0)

        BoostResult(
            freedMb = freed,
            beforePercent = beforePct,
            afterPercent = afterPct
        )
    }

    fun toggleDndShield(enable: Boolean): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        if (!nm.isNotificationPolicyAccessGranted) return false
        return try {
            val filter = if (enable) {
                NotificationManager.INTERRUPTION_FILTER_PRIORITY
            } else {
                NotificationManager.INTERRUPTION_FILTER_ALL
            }
            nm.setInterruptionFilter(filter)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
    }

    fun openDndPolicySettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
    }

    fun openDeveloperOptionsOrDisplaySettings() {
        val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(devIntent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
            }
        }
    }

    fun launchGameOrStore(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        } else {
            val storeIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(storeIntent)
            } catch (_: Exception) {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(webIntent)
                } catch (_: Exception) {
                }
            }
            false
        }
    }
}
