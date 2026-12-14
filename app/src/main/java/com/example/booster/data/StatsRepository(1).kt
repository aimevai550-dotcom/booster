package com.example.booster.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs

data class SystemStats(
    val ramUsed: Long,
    val ramTotal: Long,
    val storageUsed: Long,
    val storageTotal: Long,
    val batteryPercent: Int,
    val batteryTempC: Float,
    val charging: Boolean,
)

class StatsRepository(private val context: Context) {

    fun read(): SystemStats {
        // RAM
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }

        // Internal storage
        val fs = StatFs(Environment.getDataDirectory().path)
        val storageTotal = fs.totalBytes
        val storageFree = fs.availableBytes

        // Battery (sticky broadcast, no permission needed)
        val bat: Intent? = context.registerReceiver(
            null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = bat?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = bat?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val tempTenths = bat?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val status = bat?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return SystemStats(
            ramUsed = mem.totalMem - mem.availMem,
            ramTotal = mem.totalMem,
            storageUsed = storageTotal - storageFree,
            storageTotal = storageTotal,
            batteryPercent = if (level >= 0) level * 100 / scale else 0,
            batteryTempC = tempTenths / 10f,
            charging = charging,
        )
    }
}
