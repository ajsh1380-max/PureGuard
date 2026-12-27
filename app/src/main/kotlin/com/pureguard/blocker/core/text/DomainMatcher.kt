package com.pureguard.blocker.core.text

import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

data class CompiledRules(
    val blockedDomains: Set<String>,
    val whitelistedDomains: Set<String>,
    val normalizedKeywords: Set<String>,
    val regexRules: List<Regex>
)

sealed interface MatchResult {
    data object Allow : MatchResult
    data class BlockDomain(val domain: String) : MatchResult
    data class BlockKeyword(val keyword: String) : MatchResult
    data class BlockRegex(val pattern: String) : MatchResult
}

@Singleton
class DomainMatcher @Inject constructor() {
    private val rulesRef = AtomicReference(
        CompiledRules(
            blockedDomains = DEFAULT_DOMAINS,
            whitelistedDomains = emptySet(),
            normalizedKeywords = DEFAULT_KEYWORDS.map { TextNormalizer.normalizeText(it) }.toSet(),
            regexRules = DEFAULT_REGEX.map { Regex(it, RegexOption.IGNORE_CASE) }
        )
    )

    fun updateRules(blockedDomains: Set<String>, whitelistedDomains: Set<String>, keywords: Set<String>, regexPatterns: List<String>) {
        rulesRef.set(
            CompiledRules(
                blockedDomains = DEFAULT_DOMAINS + blockedDomains.map { it.lowercase().trim() },
                whitelistedDomains = whitelistedDomains.map { it.lowercase().trim() }.toSet(),
                normalizedKeywords = (DEFAULT_KEYWORDS + keywords).map { TextNormalizer.normalizeText(it) }.filter { it.length >= 3 }.toSet(),
                regexRules = (DEFAULT_REGEX + regexPatterns).mapNotNull { runCatching { Regex(it, RegexOption.IGNORE_CASE) }.getOrNull() }
            )
        )
    }

    fun matchUrl(rawUrl: String): MatchResult {
        val rules = rulesRef.get()
        TextNormalizer.extractNormalizedHost(rawUrl)?.let { host ->
            if (findSuffix(host, rules.whitelistedDomains) != null) return MatchResult.Allow
            findSuffix(host, rules.blockedDomains)?.let { return MatchResult.BlockDomain(it) }
        }
        return matchText(rawUrl)
    }

    fun matchText(rawText: String): MatchResult {
        val rules = rulesRef.get()
        val norm = TextNormalizer.normalizeText(rawText)
        if (norm.isEmpty()) return MatchResult.Allow
        val padded = " $norm "
        for (kw in rules.normalizedKeywords) if (padded.contains(" $kw ")) return MatchResult.BlockKeyword(kw)
        for (rx in rules.regexRules) if (rx.containsMatchIn(norm)) return MatchResult.BlockRegex(rx.pattern)
        return MatchResult.Allow
    }

    fun isHostBlocked(host: String): Boolean {
        val clean = host.lowercase().trim().trimEnd('.')
        val rules = rulesRef.get()
        if (findSuffix(clean, rules.whitelistedDomains) != null) return false
        return findSuffix(clean, rules.blockedDomains) != null
    }

    private fun findSuffix(host: String, set: Set<String>): String? {
        var c = host
        while (c.isNotEmpty()) {
            if (set.contains(c)) return c
            val dot = c.indexOf('.')
            if (dot == -1) break
            c = c.substring(dot + 1)
        }
        return null
    }

    companion object {
        private val DEFAULT_DOMAINS = setOf(
            "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "redtube.com",
            "youporn.com", "spankbang.com", "chaturbate.com", "stripchat.com", "onlyfans.com",
            "camsoda.com", "bongacams.com", "eporner.com", "rule34.xxx", "nhentai.net", "hentaihaven.xxx"
        )
        private val DEFAULT_KEYWORDS = setOf(
            "porn", "pornhub", "xnxx", "xvideos", "xhamster", "nsfw", "hentai",
            "redtube", "youporn", "chaturbate", "sex video", "xxx video", "nude leak",
            "پورن", "فیلم سوپر", "سکس", "سکسی", "سایت سکسی", "پورن هاب", "عکس لختی"
        )
        private val DEFAULT_REGEX = listOf(
            """\b(free|hd|live)\s+(porn|xxx|sex\s*cams?)\b""",
            """\b(x{3}|p[o0]rn|hent[a@]i)\s*(tube|hub|vid|stream)\b""",
            """(دانلود|تماشای)\s*(فیلم)?\s*(سکس|پورن|سوپر)"""
        )
    }
}
