package com.kisakisakuran.app.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kisakisakuran.app.data.preferences.ReaderPreferences
import com.kisakisakuran.app.data.repository.QuranRepository
import com.kisakisakuran.app.domain.model.SurahInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SurahListContentState {
    data object Loading : SurahListContentState
    data class Success(val surahs: List<SurahInfo>) : SurahListContentState
    data class Error(val message: String) : SurahListContentState
}

data class SurahListUiState(
    val contentState: SurahListContentState = SurahListContentState.Loading,
    val searchQuery: String = "",
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1
)

@HiltViewModel
class SurahListViewModel @Inject constructor(
    private val repository: QuranRepository,
    preferences: ReaderPreferences
) : ViewModel() {
    private val rawSurahs = MutableStateFlow<SurahListContentState>(SurahListContentState.Loading)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<SurahListUiState> = combine(rawSurahs, searchQuery, preferences.settingsFlow) { state, query, settings ->
        val filteredState = if (state is SurahListContentState.Success && query.isNotBlank()) {
            val q = query.trim().lowercase()
            SurahListContentState.Success(state.surahs.filter {
                it.nameTurkish.lowercase().contains(q) || it.nameTransliteration.lowercase().contains(q) ||
                    it.nameArabic.contains(q) || it.number.toString() == q
            })
        } else state
        SurahListUiState(filteredState, query, settings.lastSurahNumber, settings.lastAyahNumber)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SurahListUiState())

    init { loadSurahs() }

    fun loadSurahs(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            rawSurahs.value = SurahListContentState.Loading
            repository.getSurahs(forceRefresh)
                .onSuccess { rawSurahs.value = SurahListContentState.Success(it) }
                .onFailure { rawSurahs.value = SurahListContentState.Error(it.localizedMessage ?: "Sure listesi yüklenemedi.") }
        }
    }

    fun onSearchQueryChange(query: String) { searchQuery.value = query }
}
