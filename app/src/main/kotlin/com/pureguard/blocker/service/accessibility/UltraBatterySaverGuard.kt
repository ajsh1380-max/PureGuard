package com.pureguard.blocker.service.accessibility

import android.view.accessibility.AccessibilityNodeInfo

object UltraBatterySaverGuard {
    private val MONITORED = setOf(
        "com.android.systemui", "com.android.settings", "com.samsung.android.settings", "com.samsung.android.lool",
        "com.miui.powerkeeper", "com.miui.securitycenter", "com.coloros.oppoguardelf", "com.oplus.battery",
        "com.huawei.powergenie", "com.huawei.systemmanager", "com.vivo.abe"
    )
    private val KW = listOf(
        "ultra power saving", "ultra battery saver", "super power saving", "extreme battery saver",
        "maximum power saving", "emergency mode",
        "ذخیره انرژی فوق العاده", "ذخیره انرژی فوق‌العاده", "صرفه‌جویی فوق‌العاده", "حداکثر صرفه‌جویی"
    )
    private val TRIGGERS = listOf("turn on", "enable", "ok", "confirm", "activate", "روشن کردن", "فعال کردن", "تایید", "تأیید")

    fun shouldIntercept(pkg: String, root: AccessibilityNodeInfo): Boolean {
        if (pkg !in MONITORED) return false
        val text = SettingsBypassGuard.collectShortText(root, 70)
        if (KW.none { text.contains(it) }) return false
        return pkg == "com.android.systemui" || TRIGGERS.any { text.contains(it) } || text.contains("ultra") || text.contains("فوق")
    }
}
