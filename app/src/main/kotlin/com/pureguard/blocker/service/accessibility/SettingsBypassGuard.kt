package com.pureguard.blocker.service.accessibility

import android.view.accessibility.AccessibilityNodeInfo

enum class BypassReason { APP_INFO_OR_FORCE_STOP, UNINSTALL_DIALOG, DEVICE_ADMIN_DEACTIVATE, ACCESSIBILITY_SETTINGS, DATE_TIME_SETTINGS, SETTINGS_LOCKED_STRICT }

object SettingsBypassGuard {
    private val SETTINGS_PKGS = setOf("com.android.settings", "com.samsung.android.settings", "com.miui.securitycenter", "com.coloros.safecenter", "com.oplus.safecenter", "com.huawei.systemmanager")
    private val INSTALLER_PKGS = setOf("com.google.android.packageinstaller", "com.android.packageinstaller", "com.samsung.android.packageinstaller", "com.miui.packageinstaller")
    private val SAFE_KW = listOf("wi-fi", "wifi", "bluetooth", "hotspot", "brightness", "sound", "وای فای", "وای‌فای", "بلوتوث")
    private val DATE_KW = listOf("date & time", "date and time", "set time", "set date", "تاریخ و زمان", "تنظیم زمان", "تنظیم تاریخ")
    private val ADMIN_KW = listOf("device admin", "deactivate", "pureguard uninstall lock", "مدیر دستگاه")
    private val A11Y_KW = listOf("pureguard protection engine", "accessibility", "دسترسی‌پذیری")

    fun evaluate(pkg: String, className: String, root: AccessibilityNodeInfo, appName: String, blockAllSettings: Boolean): BypassReason? {
        val isSettings = pkg in SETTINGS_PKGS
        val isInstaller = pkg in INSTALLER_PKGS
        if (!isSettings && !isInstaller) return null
        val text = collectShortText(root, 80)
        val self = appName.lowercase()
        if (isInstaller && text.contains(self)) return BypassReason.UNINSTALL_DIALOG
        if (!isSettings) return null
        val cls = className.lowercase()
        if (cls.contains("datetime") || DATE_KW.any { text.contains(it) }) return BypassReason.DATE_TIME_SETTINGS
        val hitSelf = text.contains(self) || text.contains("com.pureguard.blocker")
        if (hitSelf && (cls.contains("installedappdetails") || cls.contains("appinfo") || text.contains("force stop") || text.contains("clear data") || text.contains("uninstall") || text.contains("توقف اجباری"))) {
            return BypassReason.APP_INFO_OR_FORCE_STOP
        }
        if (cls.contains("deviceadmin") || (hitSelf && ADMIN_KW.any { text.contains(it) })) return BypassReason.DEVICE_ADMIN_DEACTIVATE
        if (hitSelf && A11Y_KW.any { text.contains(it) }) return BypassReason.ACCESSIBILITY_SETTINGS
        if (blockAllSettings && SAFE_KW.none { text.contains(it) }) return BypassReason.SETTINGS_LOCKED_STRICT
        return null
    }

    internal fun collectShortText(root: AccessibilityNodeInfo, maxNodes: Int): String {
        val sb = StringBuilder(512)
        val stack = ArrayDeque<AccessibilityNodeInfo>().apply { addLast(root) }
        var visited = 0
        while (stack.isNotEmpty() && visited < maxNodes) {
            val n = stack.removeLast(); visited++
            n.text?.let { if (it.length < 120) sb.append(it.toString().lowercase()).append(' ') }
            n.contentDescription?.let { if (it.length < 120) sb.append(it.toString().lowercase()).append(' ') }
            for (i in 0 until n.childCount.coerceAtMost(15)) n.getChild(i)?.let { stack.addLast(it) }
        }
        return sb.toString()
    }
}
