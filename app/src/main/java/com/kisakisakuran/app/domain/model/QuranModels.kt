package com.kisakisakuran.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class QWord(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val hasTiming: Boolean = true
)

@Serializable
data class QAyah(
    val number: Int,
    val words: List<QWord>,
    val startMs: Long = 0L,
    val endMs: Long = 0L,
    val translationText: String? = null
)

@Serializable
data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameTurkish: String,
    val nameTransliteration: String,
    val revelationPlace: String,
    val versesCount: Int
)

data class ReciterInfo(
    val id: Int,
    val nameTurkish: String,
    val style: String
)

data class SurahContent(
    val surah: SurahInfo,
    val ayahs: List<QAyah>,
    val audioUrl: String?
)

data class ReaderSettings(
    val fontSizeSp: Float = 32f,
    val reciterId: Int = 7,
    val wordHighlightEnabled: Boolean = true,
    val showTranslation: Boolean = false,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1
)

object DefaultReciters {
    val list = listOf(
        ReciterInfo(id = 7, nameTurkish = "Mişari Raşid el-Afasi", style = "Murattal"),
        ReciterInfo(id = 2, nameTurkish = "Abdülbasit Abdüssamed", style = "Murattal"),
        ReciterInfo(id = 3, nameTurkish = "Abdurrahman es-Sudeys", style = "Murattal"),
        ReciterInfo(id = 5, nameTurkish = "Hani er-Rifai", style = "Murattal"),
        ReciterInfo(id = 6, nameTurkish = "Mahmud Halil el-Husari", style = "Murattal")
    )
}
