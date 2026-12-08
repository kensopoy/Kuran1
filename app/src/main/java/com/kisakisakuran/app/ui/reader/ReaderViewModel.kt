package com.kisakisakuran.app.ui.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kisakisakuran.app.audio.PlaybackUiState
import com.kisakisakuran.app.audio.PlayerController
import com.kisakisakuran.app.data.preferences.ReaderPreferences
import com.kisakisakuran.app.data.repository.QuranRepository
import com.kisakisakuran.app.domain.model.DefaultReciters
import com.kisakisakuran.app.domain.model.QAyah
import com.kisakisakuran.app.domain.model.QWord
import com.kisakisakuran.app.domain.model.ReaderSettings
import com.kisakisakuran.app.domain.model.SurahContent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TimedWordRef(val ayahIndex: Int, val wordIndex: Int, val startMs: Long, val endMs: Long)

sealed interface ReaderContentState {
    data object Loading : ReaderContentState
    data class Success(val content: SurahContent) : ReaderContentState
    data class Error(val message: String) : ReaderContentState
}

data class ReaderUiState(
    val surahNumber: Int = 1,
    val contentState: ReaderContentState = ReaderContentState.Loading,
    val settings: ReaderSettings = ReaderSettings(),
    val playback: PlaybackUiState = PlaybackUiState(),
    val initialScrollAyahNumber: Int = 1
)

@OptIn(FlowPreview::class)
@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: QuranRepository,
    private val preferences: ReaderPreferences,
    private val playerController: PlayerController
) : ViewModel() {
    private val surahNumber: Int = savedStateHandle.get<Int>("surahNumber") ?: 1
    private val argAyahNumber: Int = savedStateHandle.get<Int>("ayahNumber") ?: -1
    private val contentState = MutableStateFlow<ReaderContentState>(ReaderContentState.Loading)
    private val initialScrollAyah = MutableStateFlow(1)
    private val lastVisibleAyah = MutableStateFlow<Int?>(null)
    private var sortedTimedWords: List<TimedWordRef> = emptyList()

    val uiState: StateFlow<ReaderUiState> = combine(contentState, preferences.settingsFlow, playerController.uiState, initialScrollAyah) {
        content, settings, playback, scrollAyah ->
        ReaderUiState(surahNumber, content, settings, playback, scrollAyah)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReaderUiState(surahNumber = surahNumber))

    init {
        viewModelScope.launch {
            val saved = preferences.settingsFlow.first()
            val startAyah = when {
                argAyahNumber > 0 -> argAyahNumber
                saved.lastSurahNumber == surahNumber -> saved.lastAyahNumber
                else -> 1
            }
            initialScrollAyah.value = startAyah
            loadSurah(reciterId = saved.reciterId)
        }
        viewModelScope.launch {
            lastVisibleAyah.debounce(600).distinctUntilChanged().collect { ayah ->
                if (ayah != null && ayah > 0) preferences.saveLastPosition(surahNumber, ayah)
            }
        }
    }

    fun loadSurah(reciterId: Int? = null) {
        viewModelScope.launch {
            contentState.value = ReaderContentState.Loading
            val activeReciterId = reciterId ?: preferences.settingsFlow.first().reciterId
            repository.getSurahContent(surahNumber, activeReciterId)
                .onSuccess { content ->
                    sortedTimedWords = buildTimedWordIndex(content.ayahs)
                    contentState.value = ReaderContentState.Success(content)
                    val audioUrl = content.audioUrl
                    if (!audioUrl.isNullOrBlank()) {
                        val reciterName = DefaultReciters.list.firstOrNull { it.id == activeReciterId }?.nameTurkish ?: "Kur'an Tilaveti"
                        val startAyahMs = content.ayahs.firstOrNull { it.number == initialScrollAyah.value }?.startMs ?: 0L
                        playerController.prepareMedia(audioUrl, "${content.surah.nameTurkish} (${content.surah.number})", reciterName, startAyahMs, false)
                    }
                }
                .onFailure { contentState.value = ReaderContentState.Error(it.localizedMessage ?: "Sure verisi yüklenemedi.") }
        }
    }

    fun findActiveWord(positionMs: Long): Pair<Int, Int>? {
        val list = sortedTimedWords
        if (list.isEmpty() || positionMs < 0L) return null
        var low = 0
        var high = list.lastIndex
        while (low <= high) {
            val mid = (low + high) ushr 1
            val item = list[mid]
            when {
                positionMs < item.startMs -> high = mid - 1
                positionMs >= item.endMs -> low = mid + 1
                else -> return item.ayahIndex to item.wordIndex
            }
        }
        val prevIdx = high
        if (prevIdx in list.indices) {
            val prev = list[prevIdx]
            val next = list.getOrNull(prevIdx + 1)
            val gapMs = if (next != null) next.startMs - prev.endMs else Long.MAX_VALUE
            if (positionMs >= prev.endMs && gapMs in 1..450 && next?.ayahIndex == prev.ayahIndex) {
                return prev.ayahIndex to prev.wordIndex
            }
        }
        return null
    }

    fun currentPositionMs(): Long = playerController.currentPositionMs()
    fun togglePlayPause() = playerController.togglePlayPause()
    fun seekToMs(positionMs: Long) = playerController.seekTo(positionMs)
    fun seekToWord(word: QWord) { if (word.hasTiming && word.startMs >= 0L) playerController.seekTo(word.startMs, playAfterSeek = true) }
    fun seekToAyah(ayah: QAyah) {
        val targetMs = if (ayah.startMs > 0L) ayah.startMs else ayah.words.firstOrNull { it.hasTiming }?.startMs ?: return
        playerController.seekTo(targetMs)
    }
    fun previousAyah(currentAyahIndex: Int) {
        val ayahs = (contentState.value as? ReaderContentState.Success)?.content?.ayahs ?: return
        ayahs.getOrNull((currentAyahIndex - 1).coerceAtLeast(0))?.let { seekToAyah(it) }
    }
    fun nextAyah(currentAyahIndex: Int) {
        val ayahs = (contentState.value as? ReaderContentState.Success)?.content?.ayahs ?: return
        ayahs.getOrNull((currentAyahIndex + 1).coerceAtMost(ayahs.lastIndex))?.let { seekToAyah(it) }
    }
    fun setSpeed(speed: Float) = playerController.setSpeed(speed)
    fun setFontSize(fontSizeSp: Float) { viewModelScope.launch { preferences.setFontSize(fontSizeSp) } }
    fun setWordHighlightEnabled(enabled: Boolean) { viewModelScope.launch { preferences.setWordHighlightEnabled(enabled) } }
    fun setShowTranslation(enabled: Boolean) { viewModelScope.launch { preferences.setShowTranslation(enabled) } }
    fun setReciter(reciterId: Int) { viewModelScope.launch { preferences.setReciterId(reciterId); loadSurah(reciterId) } }
    fun onAyahVisible(ayahNumber: Int) { lastVisibleAyah.value = ayahNumber }
    fun clearPlaybackError() = playerController.clearError()

    private fun buildTimedWordIndex(ayahs: List<QAyah>): List<TimedWordRef> {
        val result = ArrayList<TimedWordRef>()
        ayahs.forEachIndexed { aIdx, ayah ->
            ayah.words.forEachIndexed { wIdx, word ->
                if (word.hasTiming && word.startMs >= 0L && word.endMs > word.startMs) {
                    result.add(TimedWordRef(aIdx, wIdx, word.startMs, word.endMs))
                }
            }
        }
        result.sortBy { it.startMs }
        return result
    }
}
