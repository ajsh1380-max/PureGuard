package com.pureguard.blocker.service.accessibility

import android.view.accessibility.AccessibilityNodeInfo

object BrowserUrlExtractor {
    val SUPPORTED_BROWSERS = mapOf(
        "com.android.chrome" to listOf("com.android.chrome:id/url_bar"),
        "com.brave.browser" to listOf("com.brave.browser:id/url_bar"),
        "com.microsoft.emmx" to listOf("com.microsoft.emmx:id/url_bar"),
        "com.kiwibrowser.browser" to listOf("com.kiwibrowser.browser:id/url_bar"),
        "org.mozilla.firefox" to listOf("org.mozilla.firefox:id/mozac_browser_toolbar_url_view", "org.mozilla.firefox:id/url_bar_title"),
        "org.mozilla.focus" to listOf("org.mozilla.focus:id/display_url"),
        "com.opera.browser" to listOf("com.opera.browser:id/url_field"),
        "com.opera.mini.native" to listOf("com.opera.mini.native:id/url_field"),
        "com.sec.android.app.sbrowser" to listOf("com.sec.android.app.sbrowser:id/location_bar_edit_text"),
        "com.duckduckgo.mobile.android" to listOf("com.duckduckgo.mobile.android:id/omnibarTextInput")
    )
    private val INCOGNITO = listOf("incognito", "inprivate", "private tab", "private browsing", "ناشناس", "حالت ناشناس", "تب خصوصی")

    fun isKnownBrowser(pkg: String): Boolean = SUPPORTED_BROWSERS.containsKey(pkg)

    fun extractUrl(root: AccessibilityNodeInfo, pkg: String): String? {
        for (id in SUPPORTED_BROWSERS[pkg] ?: return null) {
            for (node in root.findAccessibilityNodeInfosByViewId(id)) {
                val text = node.text?.toString()?.trim()
                if (!text.isNullOrEmpty() && !text.equals("Search or type web address", ignoreCase = true)) return text
            }
        }
        return null
    }

    fun isIncognitoWindow(root: AccessibilityNodeInfo, pkg: String): Boolean =
        pkg == "org.mozilla.focus" || scan(root, 0)

    private fun scan(node: AccessibilityNodeInfo, depth: Int): Boolean {
        if (depth > 5) return false
        val d = node.contentDescription?.toString()?.lowercase()
        val t = node.text?.toString()?.lowercase()
        if (d != null && INCOGNITO.any { d.contains(it) }) return true
        if (t != null && t.length < 48 && INCOGNITO.any { t.contains(it) }) return true
        for (i in 0 until node.childCount.coerceAtMost(12)) {
            if (node.getChild(i)?.let { scan(it, depth + 1) } == true) return true
        }
        return false
    }
}
