package com.pureguard.blocker.core.text

import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.text.Normalizer
import java.util.Locale

object TextNormalizer {
    private val DIACRITICS = Regex("[\\p{Mn}\\u064B-\\u065F\\u0670\\u0640]")
    private val INVISIBLE = Regex("[\\u200B-\\u200F\\u202A-\\u202E\\uFEFF]")
    private val SPACES = Regex("\\s+")

    fun normalizeText(raw: String): String {
        if (raw.isBlank()) return ""
        val decoded = try { URLDecoder.decode(raw, StandardCharsets.UTF_8.name()) } catch (_: Exception) { raw }
        val visible = INVISIBLE.replace(DIACRITICS.replace(Normalizer.normalize(decoded, Normalizer.Form.NFKC), ""), " ")
        val sb = StringBuilder(visible.length)
        for (ch in visible.lowercase(Locale.ROOT)) {
            when (ch) {
                'ي', 'ى', 'ئ' -> sb.append('ی')
                'ك' -> sb.append('ک')
                'ة', 'ۀ' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'أ', 'إ', 'آ' -> sb.append('ا')
                '0' -> sb.append('o')
                '1', '!' -> sb.append('i')
                '3' -> sb.append('e')
                '4', '@' -> sb.append('a')
                '5', '$' -> sb.append('s')
                '_', '-', '.', '/', '?', '&', '=', '+' -> sb.append(' ')
                else -> sb.append(ch)
            }
        }
        return SPACES.replace(sb.toString(), " ").trim()
    }

    fun extractNormalizedHost(rawUrl: String): String? {
        val trimmed = rawUrl.trim().lowercase(Locale.ROOT)
        if (trimmed.isEmpty() || trimmed.contains(' ')) return null
        val host = trimmed
            .removePrefix("https://").removePrefix("http://").removePrefix("www.").removePrefix("m.")
            .substringBefore('/').substringBefore('?').substringBefore('#').substringBefore(':').trimEnd('.')
        return if (host.contains('.') && host.length >= 4) host else null
    }
}
