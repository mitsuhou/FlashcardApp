package com.example.flashcardapp.ui.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.LibraryRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal const val PROFILE_ID_ARG = "profileId"

class SetListViewModel(
    savedStateHandle: SavedStateHandle,
    libraryRepository: LibraryRepository
) : ViewModel() {
    private val profileId: Long = checkNotNull(savedStateHandle[PROFILE_ID_ARG])
    private val retryCount = MutableStateFlow(0)

    val uiState: StateFlow<SetListUiState> = flow {
        while (true) {
            val attempt = retryCount.value
            emit(SetListUiState.Loading)
            val today = LocalDate.now().toEpochDay()
            val sets: Flow<SetListUiState> = libraryRepository.observeSets(profileId, today)
                .map { SetListUiState.Ready(it) }
            emitAll(sets.catch { emit(SetListUiState.Error) })
            retryCount.first { it != attempt }
        }
    }.stateIn(
        scope = viewModelScope,
        // The route collects while resumed. Each new subscription reads the current day.
        started = SharingStarted.WhileSubscribed(replayExpirationMillis = 0),
        initialValue = SetListUiState.Loading
    )

    fun retry() {
        if (uiState.value == SetListUiState.Error) {
            retryCount.value += 1
        }
    }
}
