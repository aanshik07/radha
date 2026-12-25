package com.example.system

import android.app.Activity
import android.app.ActivityManager
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.app.NotificationManagerCompat

data class EnforcementStatus(
    val isDeviceOwner: Boolean,
    val isAdminActive: Boolean,
    val isLockTaskActive: Boolean,
    val hasUsageAccess: Boolean,
    val hasNotifications: Boolean,
    val canScheduleExactAlarms: Boolean,
    val ignoringBatteryOptimizations: Boolean,
) {
    val activeTierLabel: String
        get() = when {
            isDeviceOwner -> "Device Owner · Full Lock Task"
            hasUsageAccess -> "Aware Reminder Mode"
            else -> "Gentle Reminder Mode"
        }
}

object LockTaskHelper {

    fun adminComponent(context: Context): ComponentName =
        ComponentName(context, NaamJapperDeviceAdminReceiver::class.java)

    fun dpmCommandForProvisioning(context: Context): String =
        "adb shell dpm set-device-owner ${context.packageName}/${NaamJapperDeviceAdminReceiver::class.java.name}"

    fun readStatus(context: Context): EnforcementStatus {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val isDeviceOwner = dpm?.isDeviceOwnerApp(context.packageName) == true
        val isAdminActive = dpm?.isAdminActive(adminComponent(context)) == true

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val isLockTaskActive = if (am != null) {
            am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        } else {
            false
        }

        val hasUsageAccess = checkUsageAccess(context)
        val hasNotifications = NotificationManagerCompat.from(context).areNotificationsEnabled()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val ignoringBattery = pm?.isIgnoringBatteryOptimizations(context.packageName) == true

        return EnforcementStatus(
            isDeviceOwner = isDeviceOwner,
            isAdminActive = isAdminActive,
            isLockTaskActive = isLockTaskActive,
            hasUsageAccess = hasUsageAccess,
            hasNotifications = hasNotifications,
            canScheduleExactAlarms = canExact,
            ignoringBatteryOptimizations = ignoringBattery,
        )
    }

    private fun checkUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun buildSafeLockTaskAllowlist(context: Context, userAllowedPackages: Set<String>): Array<String> {
        val allowlist = mutableSetOf<String>()
        allowlist.add(context.packageName)
        // Always permit WhatsApp & user-selected allowlisted apps
        allowlist.addAll(userAllowedPackages)
        // Always keep default phone dialer & emergency calling accessible
        runCatching {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            telecom?.defaultDialerPackage?.takeIf { it.isNotBlank() }?.let { allowlist.add(it) }
        }
        allowlist.add("com.android.phone")
        allowlist.add("com.android.server.telecom")
        allowlist.add("com.android.emergency")
        allowlist.add("com.google.android.dialer")
        allowlist.add("com.samsung.android.dialer")
        return allowlist.toTypedArray()
    }

    fun applyAllowlistAndEnterLockTask(activity: Activity, userAllowedPackages: Set<String>): Boolean {
        val dpm = activity.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return false
        if (!dpm.isDeviceOwnerApp(activity.packageName)) return false
        return runCatching {
            val allowlist = buildSafeLockTaskAllowlist(activity, userAllowedPackages)
            dpm.setLockTaskPackages(adminComponent(activity), allowlist)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Keep system info, home/notifications off during focused sadhana,
                // while emergency/dialer packages stay allowlisted!
                dpm.setLockTaskFeatures(
                    adminComponent(activity),
                    DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS or
                        DevicePolicyManager.LOCK_TASK_FEATURE_SYSTEM_INFO,
                )
            }
            activity.startLockTask()
            true
        }.getOrDefault(false)
    }

    fun exitLockTaskIfActive(activity: Activity) {
        val am = activity.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return
        if (am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE) {
            runCatching { activity.stopLockTask() }
        }
    }

    fun openUsageAccessSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            safeStart(context, intent)
        }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        val opened = safeStart(context, intent)
        if (!opened) {
            safeStart(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        }
        safeStart(context, intent)
    }

    fun openEmergencyDialer(context: Context) {
        safeStart(context, Intent(Intent.ACTION_DIAL))
    }

    fun launchAllowedApp(context: Context, packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return safeStart(context, launchIntent)
    }

    private fun safeStart(context: Context, intent: Intent): Boolean {
        return runCatching {
            if (context !is Activity) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
