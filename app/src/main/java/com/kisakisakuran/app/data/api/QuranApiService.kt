package com.kisakisakuran.app.data.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface QuranApiService {
    @GET("chapters")
    suspend fun getChapters(@Query("language") language: String = "tr"): ChaptersResponseDto

    @GET("resources/translations")
    suspend fun getTranslations(@Query("language") language: String = "tr"): TranslationsListResponseDto

    @GET("verses/by_chapter/{chapter_number}")
    suspend fun getVersesByChapter(
        @Path("chapter_number") chapterNumber: Int,
        @Query("words") words: Boolean = true,
        @Query("word_fields") wordFields: String = "text_uthmani",
        @Query("translations") translations: Int? = null,
        @Query("per_page") perPage: Int = 50,
        @Query("page") page: Int = 1
    ): VersesResponseDto

    @GET("chapter_recitations/{reciter_id}/{chapter_number}")
    suspend fun getChapterRecitation(
        @Path("reciter_id") reciterId: Int,
        @Path("chapter_number") chapterNumber: Int,
        @Query("segments") segments: Boolean = true
    ): ChapterRecitationResponseDto
}
