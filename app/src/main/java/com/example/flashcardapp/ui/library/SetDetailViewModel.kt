package com.example.flashcardapp.ui.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.LibraryRepository
import com.example.flashcardapp.domain.isEligibleForReview
import com.example.flashcardapp.ui.study.StudyMode
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal const val SET_ID_ARG = "setId"

class SetDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val libraryRepository: LibraryRepository
) : ViewModel() {
    private val profileId: Long = checkNotNull(savedStateHandle[PROFILE_ID_ARG])
    private val setId: Long = checkNotNull(savedStateHandle[SET_ID_ARG])
    private val retryCount = MutableStateFlow(0)
    private val deletionStatus = MutableStateFlow(SetDeletionStatus.Idle)
    private val localDay = MutableStateFlow(LocalDate.now())

    private val details: Flow<SetDetailUiState> = flow {
        while (true) {
            val attempt = retryCount.value
            emit(SetDetailUiState.Loading)
            refreshLocalDay()
            val setDetails: Flow<SetDetailUiState> = combine(
                libraryRepository.observeSet(profileId, setId),
                libraryRepository.observeCards(profileId, setId),
                localDay
            ) { set, cards, today ->
                if (set == null) {
                    SetDetailUiState.Unavailable
                } else {
                    val rows = cards.map { card ->
                        val dueDay = card.dueDay
                        val nextReviewDate = if (dueDay == null) null else LocalDate.ofEpochDay(dueDay)
                        SetDetailCardRow(id = card.id, front = card.front, nextReviewDate = nextReviewDate)
                    }
                    SetDetailUiState.Ready(
                        setName = set.name,
                        description = set.description,
                        eligibleCount = rows.count { isEligibleForReview(it.nextReviewDate, today) },
                        cards = rows
                    )
                }
            }
            emitAll(setDetails.catch { emit(SetDetailUiState.Error) })
            retryCount.first { it != attempt }
        }
    }

    val uiState: StateFlow<SetDetailUiState> = combine(details, deletionStatus) { detail, status ->
        if (detail is SetDetailUiState.Ready) {
            detail.copy(deletionStatus = status)
        } else {
            detail
        }
    }.stateIn(
        scope = viewModelScope,
        // The route collects while resumed so a fresh subscription uses the current day.
        started = SharingStarted.WhileSubscribed(replayExpirationMillis = 0),
        initialValue = SetDetailUiState.Loading
    )

    fun retry() {
        if (uiState.value == SetDetailUiState.Error) {
            retryCount.value += 1
        }
    }

    private fun refreshLocalDay(): LocalDate {
        val today = LocalDate.now()
        localDay.value = today
        return today
    }

    fun canStartStudy(mode: StudyMode): Boolean {
        val state = uiState.value as? SetDetailUiState.Ready ?: return false
        if (deletionStatus.value == SetDeletionStatus.Deleting) return false
        val today = refreshLocalDay()
        return when (mode) {
            StudyMode.Study -> state.cards.any { isEligibleForReview(it.nextReviewDate, today) }
            StudyMode.Review -> state.cards.isNotEmpty()
        }
    }

    fun deleteSet() {
        if (uiState.value !is SetDetailUiState.Ready || deletionStatus.value == SetDeletionStatus.Deleting) {
            return
        }
        deletionStatus.value = SetDeletionStatus.Deleting
        viewModelScope.launch {
            try {
                if (!libraryRepository.deleteSet(profileId, setId)) {
                    deletionStatus.value = SetDeletionStatus.Failed
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                deletionStatus.value = SetDeletionStatus.Failed
            }
        }
    }
}
