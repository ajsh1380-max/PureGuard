package com.pureguard.blocker.data.local.seed

import com.pureguard.blocker.core.text.DomainMatcher
import com.pureguard.blocker.data.local.db.dao.BlocklistDao
import com.pureguard.blocker.data.local.db.entity.BlockedDomainEntity
import com.pureguard.blocker.data.local.db.entity.KeywordRuleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultBlocklistSeeder @Inject constructor(
    private val blocklistDao: BlocklistDao,
    private val domainMatcher: DomainMatcher
) {
    suspend fun seedAndHydrateMatcher() = withContext(Dispatchers.IO) {
        if (blocklistDao.countBlockedDomains() == 0) {
            blocklistDao.insertBlockedDomains(
                listOf(
                    "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", "redtube.com",
                    "youporn.com", "spankbang.com", "eporner.com", "tnaflix.com", "hqporner.com",
                    "chaturbate.com", "stripchat.com", "camsoda.com", "bongacams.com", "onlyfans.com",
                    "rule34.xxx", "nhentai.net", "hanime.tv", "hentaihaven.xxx", "e-hentai.org"
                ).map { BlockedDomainEntity(domain = it) }
            )
            blocklistDao.insertKeywordRules(
                listOf(
                    KeywordRuleEntity(pattern = "pornhub", language = "en"),
                    KeywordRuleEntity(pattern = "xnxx", language = "en"),
                    KeywordRuleEntity(pattern = "xvideos", language = "en"),
                    KeywordRuleEntity(pattern = "hentai", language = "en"),
                    KeywordRuleEntity(pattern = "پورن", language = "fa"),
                    KeywordRuleEntity(pattern = "فیلم سوپر", language = "fa"),
                    KeywordRuleEntity(pattern = "سایت سکسی", language = "fa"),
                    KeywordRuleEntity(pattern = "عکس لختی", language = "fa"),
                    KeywordRuleEntity(pattern = "أفلام إباحية", language = "ar")
                )
            )
        }
        val rules = blocklistDao.getAllKeywordRules()
        domainMatcher.updateRules(
            blockedDomains = blocklistDao.getAllBlockedDomains().toSet(),
            whitelistedDomains = blocklistDao.getAllWhitelistedDomains().toSet(),
            keywords = rules.filter { !it.isRegex }.map { it.pattern }.toSet(),
            regexPatterns = rules.filter { it.isRegex }.map { it.pattern }
        )
    }
}
