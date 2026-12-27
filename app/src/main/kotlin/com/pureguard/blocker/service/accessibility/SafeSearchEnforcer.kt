package com.pureguard.blocker.service.accessibility

import android.net.Uri

object SafeSearchEnforcer {
    fun enforceIfNeeded(rawUrl: String): String? {
        val uri = runCatching { Uri.parse(if (rawUrl.startsWith("http")) rawUrl else "https://$rawUrl") }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        return when {
            host.contains("google.") && uri.path?.startsWith("/search") == true -> ensureParam(uri, "safe", "active")
            host.contains("bing.com") && uri.path?.startsWith("/search") == true -> ensureParam(uri, "adlt", "strict")
            host.contains("duckduckgo.com") && uri.getQueryParameter("q") != null -> ensureParam(uri, "kp", "1")
            host.contains("search.brave.com") && uri.path?.startsWith("/search") == true -> ensureParam(uri, "safesearch", "strict")
            host.contains("yandex.") && uri.path?.startsWith("/search") == true -> ensureParam(uri, "family", "yes")
            else -> null
        }
    }

    private fun ensureParam(uri: Uri, key: String, value: String): String? {
        if (uri.getQueryParameter(key).equals(value, ignoreCase = true)) return null
        val b = uri.buildUpon().clearQuery()
        for (name in uri.queryParameterNames) if (name != key) uri.getQueryParameters(name).forEach { b.appendQueryParameter(name, it) }
        return b.appendQueryParameter(key, value).build().toString()
    }
}
