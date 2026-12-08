package com.kisakisakuran.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    suspend fun getAllSurahs(): List<SurahEntity>

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): SurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Query("SELECT * FROM surah_texts WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getSurahText(surahNumber: Int): SurahTextEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahText(entity: SurahTextEntity)

    @Query("SELECT * FROM recitation_caches WHERE surahNumber = :surahNumber AND reciterId = :reciterId LIMIT 1")
    suspend fun getRecitationCache(surahNumber: Int, reciterId: Int): RecitationCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecitationCache(entity: RecitationCacheEntity)
}
