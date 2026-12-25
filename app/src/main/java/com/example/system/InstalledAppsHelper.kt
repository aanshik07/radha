package com.example.system

import android.content.Context
import android.content.Intent
import com.example.data.UserPreferences

data class LaunchableApp(
    val packageName: String,
    val label: String,
    val isWhatsApp: Boolean,
)

object InstalledAppsHelper {
    fun loadLaunchableApps(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = runCatching {
            pm.queryIntentActivities(intent, 0)
        }.getOrDefault(emptyList())

        val apps = resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                LaunchableApp(
                    packageName = pkg,
                    label = label,
                    isWhatsApp = pkg == UserPreferences.WHATSAPP_PACKAGE ||
                        pkg == UserPreferences.WHATSAPP_BUSINESS_PACKAGE,
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(compareByDescending<LaunchableApp> { it.isWhatsApp }.thenBy { it.label.lowercase() })

        // Ensure WhatsApp entry is always visible in the allowlist screen even on emulators without it installed
        val hasWhatsApp = apps.any { it.packageName == UserPreferences.WHATSAPP_PACKAGE }
        return if (hasWhatsApp) {
            apps
        } else {
            listOf(
                LaunchableApp(
                    packageName = UserPreferences.WHATSAPP_PACKAGE,
                    label = "WhatsApp",
                    isWhatsApp = true,
                )
            ) + apps
        }
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return context.packageManager.getLaunchIntentForPackage(packageName) != null
    }
}
