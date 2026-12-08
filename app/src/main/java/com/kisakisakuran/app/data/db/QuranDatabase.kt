package com.kisakisakuran.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SurahEntity::class, SurahTextEntity::class, RecitationCacheEntity::class],
    version = 1,
    exportSchema = true
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
}
