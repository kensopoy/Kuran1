package com.kisakisakuran.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val nameTurkish: String,
    val nameTransliteration: String,
    val revelationPlace: String,
    val versesCount: Int
)

@Entity(tableName = "surah_texts")
data class SurahTextEntity(
    @PrimaryKey val surahNumber: Int,
    val versesJson: String,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "recitation_caches",
    primaryKeys = ["surahNumber", "reciterId"]
)
data class RecitationCacheEntity(
    val surahNumber: Int,
    val reciterId: Int,
    val audioUrl: String?,
    val timestampsJson: String,
    val updatedAtMillis: Long
)
