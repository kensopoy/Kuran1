package com.kisakisakuran.app.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChaptersResponseDto(
    val chapters: List<ChapterDto> = emptyList()
)

@Serializable
data class ChapterDto(
    val id: Int,
    @SerialName("name_arabic") val nameArabic: String = "",
    @SerialName("name_simple") val nameSimple: String = "",
    @SerialName("revelation_place") val revelationPlace: String = "",
    @SerialName("verses_count") val versesCount: Int = 0,
    @SerialName("translated_name") val translatedName: TranslatedNameDto? = null
)

@Serializable
data class TranslatedNameDto(
    @SerialName("language_name") val languageName: String = "",
    val name: String = ""
)

@Serializable
data class TranslationsListResponseDto(
    val translations: List<TranslationResourceDto> = emptyList()
)

@Serializable
data class TranslationResourceDto(
    val id: Int,
    val name: String = "",
    @SerialName("author_name") val authorName: String = "",
    @SerialName("language_name") val languageName: String = ""
)

@Serializable
data class VersesResponseDto(
    val verses: List<VerseDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class PaginationDto(
    @SerialName("per_page") val perPage: Int = 50,
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("next_page") val nextPage: Int? = null,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("total_records") val totalRecords: Int = 0
)

@Serializable
data class VerseDto(
    val id: Int = 0,
    @SerialName("verse_number") val verseNumber: Int,
    @SerialName("verse_key") val verseKey: String = "",
    val words: List<WordDto> = emptyList(),
    val translations: List<VerseTranslationDto> = emptyList()
)

@Serializable
data class VerseTranslationDto(
    @SerialName("resource_id") val resourceId: Int = 0,
    val text: String = ""
)

@Serializable
data class WordDto(
    val id: Long = 0L,
    val position: Int = 0,
    @SerialName("char_type_name") val charTypeName: String = "word",
    @SerialName("text_uthmani") val textUthmani: String? = null,
    val text: String? = null
)

@Serializable
data class ChapterRecitationResponseDto(
    @SerialName("audio_file") val audioFile: AudioFileDto? = null
)

@Serializable
data class AudioFileDto(
    val id: Long = 0L,
    @SerialName("chapter_id") val chapterId: Int = 0,
    @SerialName("audio_url") val audioUrl: String? = null,
    val timestamps: List<VerseTimestampDto> = emptyList()
)

@Serializable
data class VerseTimestampDto(
    @SerialName("verse_key") val verseKey: String = "",
    @SerialName("timestamp_from") val timestampFrom: Long = 0L,
    @SerialName("timestamp_to") val timestampTo: Long = 0L,
    val segments: List<List<Long>>? = null
)
