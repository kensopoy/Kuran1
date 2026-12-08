package com.kisakisakuran.app.data.repository

import com.kisakisakuran.app.data.api.AudioFileDto
import com.kisakisakuran.app.data.api.QuranApiService
import com.kisakisakuran.app.data.api.VerseDto
import com.kisakisakuran.app.data.api.VerseTimestampDto
import com.kisakisakuran.app.data.db.QuranDao
import com.kisakisakuran.app.data.db.RecitationCacheEntity
import com.kisakisakuran.app.data.db.SurahEntity
import com.kisakisakuran.app.data.db.SurahTextEntity
import com.kisakisakuran.app.domain.model.QAyah
import com.kisakisakuran.app.domain.model.QWord
import com.kisakisakuran.app.domain.model.SurahContent
import com.kisakisakuran.app.domain.model.SurahInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuranRepository @Inject constructor(
    private val api: QuranApiService,
    private val dao: QuranDao,
    private val json: Json
) {
    private var cachedTurkishTranslationId: Int? = null

    suspend fun getSurahs(forceRefresh: Boolean = false): Result<List<SurahInfo>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cached = dao.getAllSurahs()
                if (cached.isNotEmpty() && !forceRefresh) {
                    return@runCatching cached.map { it.toDomain() }
                }
                val response = api.getChapters(language = "tr")
                val entities = response.chapters.map { dto ->
                    val turkishName = dto.translatedName?.name?.takeIf { it.isNotBlank() } ?: dto.nameSimple
                    SurahEntity(
                        number = dto.id,
                        nameArabic = dto.nameArabic,
                        nameTurkish = turkishName,
                        nameTransliteration = dto.nameSimple,
                        revelationPlace = dto.revelationPlace,
                        versesCount = dto.versesCount
                    )
                }
                if (entities.isNotEmpty()) dao.insertSurahs(entities)
                entities.map { it.toDomain() }
            }.recoverCatching { error ->
                val fallback = dao.getAllSurahs()
                if (fallback.isNotEmpty()) fallback.map { it.toDomain() } else throw error
            }
        }

    suspend fun getSurahContent(surahNumber: Int, reciterId: Int): Result<SurahContent> =
        withContext(Dispatchers.IO) {
            runCatching {
                val surahInfo = ensureSurahInfo(surahNumber)
                val verses = getOrFetchVerses(surahNumber)
                val audioFile = getOrFetchRecitation(surahNumber, reciterId)
                val ayahs = mergeVersesAndTimings(verses, audioFile?.timestamps.orEmpty())
                SurahContent(surah = surahInfo, ayahs = ayahs, audioUrl = audioFile?.audioUrl)
            }
        }

    private suspend fun ensureSurahInfo(surahNumber: Int): SurahInfo {
        dao.getSurah(surahNumber)?.let { return it.toDomain() }
        val surahs = getSurahs().getOrThrow()
        return surahs.firstOrNull { it.number == surahNumber } ?: SurahInfo(
            number = surahNumber, nameArabic = "", nameTurkish = "Sure $surahNumber",
            nameTransliteration = "Surah $surahNumber", revelationPlace = "", versesCount = 0
        )
    }

    private suspend fun resolveTurkishTranslationId(): Int? {
        cachedTurkishTranslationId?.let { return it }
        return runCatching {
            val res = api.getTranslations(language = "tr")
            val tr = res.translations.firstOrNull {
                it.languageName.equals("turkish", ignoreCase = true)
            } ?: res.translations.firstOrNull()
            tr?.id?.also { cachedTurkishTranslationId = it }
        }.getOrNull()
    }

    private suspend fun getOrFetchVerses(surahNumber: Int): List<VerseDto> {
        dao.getSurahText(surahNumber)?.let { cached ->
            val decoded = json.decodeFromString<List<VerseDto>>(cached.versesJson)
            if (decoded.firstOrNull()?.translations?.isNotEmpty() == true) {
                return decoded
            }
        }
        val translationId = resolveTurkishTranslationId()
        val allVerses = mutableListOf<VerseDto>()
        var page = 1
        var totalPages = 1
        do {
            val response = api.getVersesByChapter(
                chapterNumber = surahNumber,
                words = true,
                wordFields = "text_uthmani",
                translations = translationId,
                perPage = 50,
                page = page
            )
            allVerses.addAll(response.verses)
            totalPages = response.pagination?.totalPages ?: 1
            page++
        } while (page <= totalPages)

        dao.insertSurahText(
            SurahTextEntity(surahNumber, json.encodeToString(allVerses), System.currentTimeMillis())
        )
        return allVerses
    }

    private suspend fun getOrFetchRecitation(surahNumber: Int, reciterId: Int): AudioFileDto? {
        dao.getRecitationCache(surahNumber, reciterId)?.let { cached ->
            val timestamps = json.decodeFromString<List<VerseTimestampDto>>(cached.timestampsJson)
            return AudioFileDto(chapterId = surahNumber, audioUrl = cached.audioUrl, timestamps = timestamps)
        }
        val response = runCatching {
            api.getChapterRecitation(reciterId = reciterId, chapterNumber = surahNumber, segments = true)
        }.getOrNull() ?: return null
        val audioFile = response.audioFile ?: return null
        dao.insertRecitationCache(
            RecitationCacheEntity(
                surahNumber = surahNumber, reciterId = reciterId, audioUrl = audioFile.audioUrl,
                timestampsJson = json.encodeToString(audioFile.timestamps), updatedAtMillis = System.currentTimeMillis()
            )
        )
        return audioFile
    }

    private fun mergeVersesAndTimings(verses: List<VerseDto>, timestamps: List<VerseTimestampDto>): List<QAyah> {
        val timingByAyahNumber = timestamps.associateBy { ts -> ts.verseKey.substringAfter(":", "").toIntOrNull() }
        return verses.map { verse ->
            val ts = timingByAyahNumber[verse.verseNumber]
            val wordTokens = verse.words.filter { it.charTypeName == "word" }
            val segmentMap = mutableMapOf<Int, Pair<Long, Long>>()
            ts?.segments.orEmpty().forEach { seg ->
                if (seg.size >= 3) {
                    val wordIndex = seg[0].toInt()
                    val startMs = seg[1]
                    val endMs = seg[2]
                    if (wordIndex > 0 && endMs > startMs) {
                        val existing = segmentMap[wordIndex]
                        segmentMap[wordIndex] = if (existing == null) startMs to endMs
                        else minOf(existing.first, startMs) to maxOf(existing.second, endMs)
                    }
                }
            }
            val qWords = wordTokens.mapIndexed { idx, wordDto ->
                val timing = segmentMap[idx + 1]
                val displayWord = wordDto.textUthmani?.takeIf { it.isNotBlank() } ?: wordDto.text.orEmpty()
                if (timing != null) QWord(displayWord, timing.first, timing.second, true)
                else QWord(displayWord, -1L, -1L, false)
            }
            val ayahStart = ts?.timestampFrom ?: qWords.firstOrNull { it.hasTiming }?.startMs ?: 0L
            val ayahEnd = ts?.timestampTo ?: qWords.lastOrNull { it.hasTiming }?.endMs ?: 0L
            val rawTranslation = verse.translations.firstOrNull()?.text
            val cleanTranslation = rawTranslation
                ?.replace(Regex("<sup[^>]*>.*?</sup>"), "")
                ?.replace(Regex("<[^>]*>"), "")
                ?.trim()
                ?.takeIf { it.isNotBlank() }

            QAyah(verse.verseNumber, qWords, ayahStart, ayahEnd, cleanTranslation)
        }
    }

    private fun SurahEntity.toDomain() = SurahInfo(
        number, nameArabic, nameTurkish, nameTransliteration, revelationPlace, versesCount
    )
}
