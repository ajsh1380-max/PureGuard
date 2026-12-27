package com.pureguard.blocker.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pureguard.blocker.data.local.db.entity.BlockEventEntity
import com.pureguard.blocker.data.local.db.entity.BlockedDomainEntity
import com.pureguard.blocker.data.local.db.entity.KeywordRuleEntity
import com.pureguard.blocker.data.local.db.entity.WhitelistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlocklistDao {
    @Query("SELECT domain FROM blocked_domains") suspend fun getAllBlockedDomains(): List<String>
    @Query("SELECT domain FROM whitelisted_domains") suspend fun getAllWhitelistedDomains(): List<String>
    @Query("SELECT * FROM keyword_rules") suspend fun getAllKeywordRules(): List<KeywordRuleEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertBlockedDomains(items: List<BlockedDomainEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertWhitelist(item: WhitelistEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertKeywordRules(items: List<KeywordRuleEntity>)
    @Query("SELECT COUNT(*) FROM blocked_domains") suspend fun countBlockedDomains(): Int
}

@Dao
interface BlockEventDao {
    @Insert suspend fun insertEvent(event: BlockEventEntity)
    @Query("SELECT COUNT(*) FROM block_events WHERE timestampUtcMs >= :sinceUtcMs")
    fun observeCountSince(sinceUtcMs: Long): Flow<Int>
}
