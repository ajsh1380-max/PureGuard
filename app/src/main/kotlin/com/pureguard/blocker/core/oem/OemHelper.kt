package com.pureguard.blocker.core.oem

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

enum class OemVendor(val label: String, val steps: List<String>) {
    SAMSUNG("Samsung (One UI)", listOf(
        "Settings → Apps → PureGuard → Battery → 'Unrestricted'.",
        "Device Care → Battery → Background usage limits → Never sleeping apps → add PureGuard."
    )),
    XIAOMI("Xiaomi / HyperOS", listOf(
        "Security → Permissions → Autostart → enable PureGuard.",
        "App Info → Battery saver → 'No restrictions'.",
        "Lock PureGuard in Recents."
    )),
    OPPO("Oppo / Realme (ColorOS)", listOf(
        "App Info → Battery usage → Allow background activity & auto-launch."
    )),
    VIVO("Vivo / iQOO", listOf(
        "iManager → App Manager → Autostart manager → enable PureGuard."
    )),
    HUAWEI("Huawei / Honor", listOf(
        "Settings → Battery → App launch → PureGuard → Manual → enable all 3 toggles."
    )),
    ONEPLUS("OnePlus (OxygenOS)", listOf(
        "App Info → Battery usage → Allow foreground & background activity."
    )),
    GENERIC("Android", listOf(
        "Disable battery optimization for PureGuard.",
        "On Android 13+, if Accessibility is grayed out: App Info → ⋮ → Allow restricted settings."
    ))
}

object OemHelper {
    fun detectVendor(): OemVendor {
        val m = Build.MANUFACTURER.lowercase()
        return when {
            "samsung" in m -> OemVendor.SAMSUNG
            "xiaomi" in m || "redmi" in m || "poco" in m -> OemVendor.XIAOMI
            "oppo" in m || "realme" in m -> OemVendor.OPPO
            "vivo" in m || "iqoo" in m -> OemVendor.VIVO
            "huawei" in m || "honor" in m -> OemVendor.HUAWEI
            "oneplus" in m -> OemVendor.ONEPLUS
            else -> OemVendor.GENERIC
        }
    }

    fun openAutoStartOrBatterySettings(context: Context): Boolean {
        val candidates = listOf(
            Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
            Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
            Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")),
            Intent().setComponent(ComponentName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity")),
            Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
            Intent().setComponent(ComponentName("com.oneplus.security", "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity")),
            Intent().setComponent(ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"))
        )
        for (i in candidates) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(i) }.isSuccess) return true
        }
        return openAppInfo(context)
    }

    fun openAppInfo(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}
