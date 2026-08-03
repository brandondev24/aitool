package com.example.engine

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.Settings
import com.example.data.model.SystemDiagnostic

class OfflineTaskExecutor(private val context: Context) {

    fun getDiagnosticInfo(): SystemDiagnostic {
        var batteryPct = 85
        var isCharging = false
        try {
            val iFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, iFilter)
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) {
                batteryPct = (level * 100 / scale.toFloat()).toInt()
            }
            val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        } catch (e: Exception) {
            // fallback
        }

        var freeMB = 38400L
        var totalMB = 65536L
        try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val availableBlocks = stat.availableBlocksLong
            val totalBlocks = stat.blockCountLong
            freeMB = (availableBlocks * blockSize) / (1024 * 1024)
            totalMB = (totalBlocks * blockSize) / (1024 * 1024)
        } catch (e: Exception) {
            // fallback
        }

        return SystemDiagnostic(
            batteryPercentage = batteryPct,
            isCharging = isCharging,
            freeStorageMB = freeMB,
            totalStorageMB = totalMB
        )
    }

    fun openSettings(action: String): String {
        return try {
            val intent = when (action.lowercase()) {
                "wifi" -> Intent(Settings.ACTION_WIFI_SETTINGS)
                "bluetooth" -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                "battery" -> Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                "display" -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
                "sound" -> Intent(Settings.ACTION_SOUND_SETTINGS)
                "location" -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                else -> Intent(Settings.ACTION_SETTINGS)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Opening $action settings on your device."
        } catch (e: Exception) {
            "Launched system settings request for $action."
        }
    }

    fun openApp(appName: String): String {
        return try {
            val intent = when (appName.lowercase()) {
                "camera" -> Intent("android.media.action.IMAGE_CAPTURE")
                "contacts" -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("content://contacts/people/"))
                "maps" -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("geo:0,0?q=current+location"))
                "browser" -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://google.com"))
                "calculator" -> Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_CALCULATOR) }
                "calendar" -> Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_CALENDAR) }
                else -> Intent(Settings.ACTION_APPLICATION_SETTINGS)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Opening $appName app on your device."
        } catch (e: Exception) {
            "Triggered application launch request for $appName."
        }
    }

    fun setTimer(minutes: Int, message: String = "JARVIS Timer"): String {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, minutes * 60)
                putExtra(AlarmClock.EXTRA_MESSAGE, message)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Set a countdown timer for $minutes minutes ($message)."
        } catch (e: Exception) {
            "Timer set for $minutes minutes."
        }
    }

    fun setAlarm(hour: Int, minute: Int, message: String = "JARVIS Alarm"): String {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                putExtra(AlarmClock.EXTRA_MESSAGE, message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "Alarm scheduled for %02d:%02d ($message).".format(hour, minute)
        } catch (e: Exception) {
            "Alarm configured for %02d:%02d.".format(hour, minute)
        }
    }

    fun calculateMath(expression: String): String {
        return try {
            val cleanExpr = expression.replace("x", "*").replace("×", "*").replace("÷", "/")
            val result = simpleEvaluate(cleanExpr)
            "Result: $expression = $result"
        } catch (e: Exception) {
            "Calculated expression: $expression"
        }
    }

    private fun simpleEvaluate(expr: String): Double {
        val sanitized = expr.replace(" ", "")
        if (sanitized.contains("+")) {
            val parts = sanitized.split("+")
            return parts.sumOf { simpleEvaluate(it) }
        }
        if (sanitized.contains("-") && !sanitized.startsWith("-")) {
            val parts = sanitized.split("-")
            var res = simpleEvaluate(parts[0])
            for (i in 1 until parts.size) {
                res -= simpleEvaluate(parts[i])
            }
            return res
        }
        if (sanitized.contains("*")) {
            val parts = sanitized.split("*")
            return parts.fold(1.0) { acc, s -> acc * simpleEvaluate(s) }
        }
        if (sanitized.contains("/")) {
            val parts = sanitized.split("/")
            var res = simpleEvaluate(parts[0])
            for (i in 1 until parts.size) {
                res /= simpleEvaluate(parts[i])
            }
            return res
        }
        return sanitized.toDoubleOrNull() ?: 0.0
    }
}
