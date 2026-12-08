package com.kisakisakuran.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.kisakisakuran.app.domain.model.ReaderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReaderPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val FONT_SIZE_SP = floatPreferencesKey("reader_font_size_sp")
        val RECITER_ID = intPreferencesKey("reader_reciter_id")
        val WORD_HIGHLIGHT = booleanPreferencesKey("reader_word_highlight")
        val SHOW_TRANSLATION = booleanPreferencesKey("reader_show_translation")
        val LAST_SURAH = intPreferencesKey("reader_last_surah")
        val LAST_AYAH = intPreferencesKey("reader_last_ayah")
    }

    val settingsFlow: Flow<ReaderSettings> = dataStore.data.map { prefs ->
        ReaderSettings(
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 32f).coerceIn(24f, 48f),
            reciterId = prefs[Keys.RECITER_ID] ?: 7,
            wordHighlightEnabled = prefs[Keys.WORD_HIGHLIGHT] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: false,
            lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            lastAyahNumber = prefs[Keys.LAST_AYAH] ?: 1
        )
    }

    suspend fun setFontSize(fontSizeSp: Float) {
        dataStore.edit { it[Keys.FONT_SIZE_SP] = fontSizeSp.coerceIn(24f, 48f) }
    }

    suspend fun setReciterId(reciterId: Int) {
        dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setWordHighlightEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.WORD_HIGHLIGHT] = enabled }
    }

    suspend fun setShowTranslation(enabled: Boolean) {
        dataStore.edit { it[Keys.SHOW_TRANSLATION] = enabled }
    }

    suspend fun saveLastPosition(surahNumber: Int, ayahNumber: Int) {
        dataStore.edit {
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_AYAH] = ayahNumber
        }
    }
}
