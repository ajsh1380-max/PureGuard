package com.pureguard.blocker.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_domains", indices = [Index(value = ["domain"], unique = true)])
data class BlockedDomainEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domain: String,
    val category: String = "adult",
    val isCustom: Boolean = false,
    val addedAtUtcMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "whitelisted_domains", indices = [Index(value = ["domain"], unique = true)])
data class WhitelistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domain: String,
    val addedAtUtcMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "keyword_rules", indices = [Index(value = ["pattern"], unique = true)])
data class KeywordRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val isRegex: Boolean = false,
    val language: String = "en",
    val isCustom: Boolean = false
)

@Entity(tableName = "block_events", indices = [Index(value = ["timestampUtcMs"])])
data class BlockEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampUtcMs: Long = System.currentTimeMillis(),
    val source: String,
    val reason: String,
    val targetLabel: String
)
