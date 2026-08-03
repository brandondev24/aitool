package com.example.data.model

data class SystemDiagnostic(
    val batteryPercentage: Int = 92,
    val isCharging: Boolean = false,
    val freeStorageMB: Long = 42800,
    val totalStorageMB: Long = 64000,
    val cpuArchitecture: String = "ARM64-v8a Octa-Core",
    val ramUsedMB: Int = 3450,
    val ramTotalMB: Int = 6144,
    val osVersion: String = "Android 15 (API 35)",
    val wifiConnected: Boolean = true,
    val bluetoothActive: Boolean = true
)
