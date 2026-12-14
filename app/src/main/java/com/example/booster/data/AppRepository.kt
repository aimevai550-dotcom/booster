package com.example.booster.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent

data class AppInfo(val label: String, val pkg: String)

object AppRepository {

    @Suppress("DEPRECATION")
    fun launchableApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != context.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }

    /** Asks Android to end background processes of all launchable apps. */
    fun killBackground(context: Context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        launchableApps(context).forEach {
            try { am.killBackgroundProcesses(it.pkg) } catch (_: Exception) {}
        }
    }
}
