package com.pureguard.blocker.di

import android.content.Context
import androidx.room.Room
import com.pureguard.blocker.data.local.db.PureGuardDatabase
import com.pureguard.blocker.data.local.db.dao.BlockEventDao
import com.pureguard.blocker.data.local.db.dao.BlocklistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PureGuardDatabase =
        Room.databaseBuilder(context, PureGuardDatabase::class.java, "pureguard.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides fun provideBlocklistDao(db: PureGuardDatabase): BlocklistDao = db.blocklistDao()
    @Provides fun provideBlockEventDao(db: PureGuardDatabase): BlockEventDao = db.blockEventDao()
}
