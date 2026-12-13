package com.example.flashcardapp.ui.study

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.ReviewRepository
import com.example.flashcardapp.data.local.Flashcard
import com.example.flashcardapp.data.local.SessionCounts
import com.example.flashcardapp.domain.ReviewGrade
import com.example.flashcardapp.ui.library.PROFILE_ID_ARG
import com.example.flashcardapp.ui.library.SET_ID_ARG
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal const val STUDY_MODE_ARG = "mode"

class GradedStudyViewModel(
    savedStateHandle: SavedStateHandle,
    private val reviewRepository: ReviewRepository
) : ViewModel() {
    private val profileId: Long = checkNotNull(savedStateHandle[PROFILE_ID_ARG])
    private val setId: Long = checkNotNull(savedStateHandle[SET_ID_ARG])
    val mode: StudyMode = StudyMode.valueOf(checkNotNull(savedStateHandle[STUDY_MODE_ARG]))
    private val sessionId = UUID.randomUUID().toString()

    private val _uiState = MutableStateFlow<GradedStudyUiState>(GradedStudyUiState.Loading)
    val uiState: StateFlow<GradedStudyUiState> = _uiState.asStateFlow()

    private var frozenCardIds: List<Long>? = null
    private var cardIndex = 0
    private var currentCard: Flashcard? = null
    private var ratedCount = 0
    private var rememberedInReview = 0
    private var failedGrade: ReviewGrade? = null
    private var finishing = false

    init {
        loadNextState()
    }

    fun flip() {
        val state = _uiState.value
        if (state !is GradedStudyUiState.Ready || state.gradeStatus == StudyGradeStatus.Saving) return
        val card = currentCard ?: return
        _uiState.value = when (state.face) {
            StudyCardFace.Front -> state.copy(
                cardText = card.back,
                face = StudyCardFace.Back,
                answerRevealed = true
            )
            StudyCardFace.Back -> state.copy(cardText = card.front, face = StudyCardFace.Front)
        }
    }

    fun rate(grade: ReviewGrade) {
        val state = _uiState.value
        if (state !is GradedStudyUiState.Ready || !state.answerRevealed) return
        if (state.gradeStatus == StudyGradeStatus.Saving) return
        val card = currentCard ?: return

        when (mode) {
            StudyMode.Review -> recordReviewGrade(grade)
            StudyMode.Study -> submitStudyGrade(state, card.id, grade)
        }
    }

    fun retry() {
        when (val state = _uiState.value) {
            GradedStudyUiState.Error -> {
                if (finishing) loadSummary() else loadNextState()
            }
            is GradedStudyUiState.Ready -> {
                val grade = failedGrade
                if (state.gradeStatus == StudyGradeStatus.Failed && grade != null) rate(grade)
            }
            else -> Unit
        }
    }

    fun finishSession() {
        val state = _uiState.value
        if (state is GradedStudyUiState.Ready && state.gradeStatus == StudyGradeStatus.Saving) return
        if (finishing) {
            if (state == GradedStudyUiState.Error) {
                _uiState.value = GradedStudyUiState.Closed
            }
            return
        }
        if (currentCard == null) {
            finishing = true
            _uiState.value = GradedStudyUiState.Closed
        } else {
            loadSummary()
        }
    }

    private fun recordReviewGrade(grade: ReviewGrade) {
        if (grade == ReviewGrade.REMEMBERED) rememberedInReview++
        ratedCount++
        cardIndex++
        if (cardIndex == frozenCardIds?.size) {
            loadSummary()
        } else {
            loadNextState()
        }
    }

    private fun submitStudyGrade(state: GradedStudyUiState.Ready, cardId: Long, grade: ReviewGrade) {
        val reviewedAt = ZonedDateTime.now()
        _uiState.value = state.copy(gradeStatus = StudyGradeStatus.Saving)
        viewModelScope.launch {
            val committed = try {
                reviewRepository.submitGrade(
                    profileId = profileId,
                    setId = setId,
                    sessionId = sessionId,
                    cardId = cardId,
                    grade = grade,
                    reviewedAt = reviewedAt
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                failedGrade = grade
                _uiState.value = state.copy(gradeStatus = StudyGradeStatus.Failed)
                return@launch
            }

            failedGrade = null
            if (committed) ratedCount++
            cardIndex++
            loadNextState()
        }
    }

    private fun loadNextState() {
        _uiState.value = GradedStudyUiState.Loading
        viewModelScope.launch {
            try {
                val nextCard = findNextCard()
                if (finishing) return@launch
                if (nextCard != null) {
                    currentCard = nextCard
                    _uiState.value = GradedStudyUiState.Ready(
                        cardText = nextCard.front,
                        face = StudyCardFace.Front,
                        position = cardIndex + 1,
                        queueSize = checkNotNull(frozenCardIds).size,
                        ratedCount = ratedCount,
                        answerRevealed = false
                    )
                } else if (currentCard == null) {
                    finishing = true
                    _uiState.value = GradedStudyUiState.Closed
                } else {
                    loadSummary()
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                if (!finishing) _uiState.value = GradedStudyUiState.Error
            }
        }
    }

    private fun loadSummary() {
        finishing = true
        if (mode == StudyMode.Review) {
            _uiState.value = GradedStudyUiState.Finished(
                counts = SessionCounts(
                    remembered = rememberedInReview,
                    forgot = ratedCount - rememberedInReview
                )
            )
            return
        }

        _uiState.value = GradedStudyUiState.Loading
        viewModelScope.launch {
            try {
                val counts = reviewRepository.getSessionCounts(profileId, setId, sessionId)
                _uiState.value = GradedStudyUiState.Finished(counts)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = GradedStudyUiState.Error
            }
        }
    }

    private suspend fun findNextCard(): Flashcard? {
        val cardIds = frozenCardIds ?: when (mode) {
            StudyMode.Study -> reviewRepository.getEligibleCardIds(profileId, setId, LocalDate.now())
            StudyMode.Review -> reviewRepository.getAllCardIds(profileId, setId)
        }
        frozenCardIds = cardIds

        while (!finishing && cardIndex < cardIds.size) {
            val cardId = cardIds[cardIndex]
            val card = when (mode) {
                StudyMode.Study -> reviewRepository.getEligibleCard(profileId, setId, cardId, LocalDate.now())
                StudyMode.Review -> reviewRepository.getCard(profileId, setId, cardId)
            }
            if (finishing) return null
            if (card != null) return card
            cardIndex++
        }
        return null
    }
}
