package com.kittyai.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs

data class DeviceReport(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val lowMemory: Boolean,
    val freeStorageMb: Long,
    val totalStorageMb: Long
)

object DeviceDiagnostics {
    fun collect(context: Context): DeviceReport {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)
        val stat = StatFs(context.filesDir.absolutePath)
        return DeviceReport(
            totalRamMb = memory.totalMem / 1048576,
            availableRamMb = memory.availMem / 1048576,
            lowMemory = memory.lowMemory,
            freeStorageMb = stat.availableBytes / 1048576,
            totalStorageMb = stat.totalBytes / 1048576
        )
    }
}
