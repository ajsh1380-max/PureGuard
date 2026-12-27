package com.pureguard.blocker.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pureguard.blocker.data.local.db.dao.BlockEventDao
import com.pureguard.blocker.data.local.db.dao.BlocklistDao
import com.pureguard.blocker.data.local.db.entity.BlockEventEntity
import com.pureguard.blocker.data.local.db.entity.BlockedDomainEntity
import com.pureguard.blocker.data.local.db.entity.KeywordRuleEntity
import com.pureguard.blocker.data.local.db.entity.WhitelistEntity

@Database(
    entities = [BlockedDomainEntity::class, WhitelistEntity::class, KeywordRuleEntity::class, BlockEventEntity::class],
    version = 1,
    exportSchema = true
)
abstract class PureGuardDatabase : RoomDatabase() {
    abstract fun blocklistDao(): BlocklistDao
    abstract fun blockEventDao(): BlockEventDao
}
