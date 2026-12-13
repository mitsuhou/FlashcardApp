package com.example.flashcardapp.ui.study

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.ReviewRepository
import com.example.flashcardapp.data.local.Flashcard
import com.example.flashcardapp.data.local.ReviewCounts
import com.example.flashcardapp.data.local.ReviewDao
import com.example.flashcardapp.data.local.SessionCounts
import com.example.flashcardapp.domain.ReviewGrade
import com.example.flashcardapp.ui.library.PROFILE_ID_ARG
import com.example.flashcardapp.ui.library.SET_ID_ARG
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val PROFILE_ID = 7L
private const val SET_ID = 12L

@OptIn(ExperimentalCoroutinesApi::class)
class GradedStudyViewModelTest {
    private val dao = FakeReviewDao()
    private lateinit var viewModel: GradedStudyViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun frozenStudyQueueSkipsMissingCardAndKeepsItsOriginalSlot() = runTest {
        dao.cards[1L] = card(1L)
        dao.cards[2L] = card(2L)
        dao.cards[3L] = card(3L)
        dao.eligibleIds = listOf(1L, 2L, 3L)
        dao.summary = SessionCounts(remembered = 1, forgot = 1)
        openSession(StudyMode.Study)
        runCurrent()
        assertEquals(1, ready().position)

        dao.cards.remove(2L)
        dao.cards[4L] = card(4L)
        dao.eligibleIds = listOf(1L, 3L, 4L)
        viewModel.flip()
        viewModel.rate(ReviewGrade.REMEMBERED)
        runCurrent()

        val next = ready()
        assertEquals("Front 3", next.cardText)
        assertEquals(3, next.position)
        assertEquals(3, next.queueSize)
        assertEquals(1, next.ratedCount)
        assertEquals(StudyCardFace.Front, next.face)
        assertFalse(next.answerRevealed)

        viewModel.flip()
        viewModel.rate(ReviewGrade.FORGOT)
        runCurrent()
        assertEquals(GradedStudyUiState.Finished(dao.summary), viewModel.uiState.value)
        assertEquals(listOf(1L, 3L), dao.attempts.map { it.cardId })
        assertEquals(1, dao.queueReads)
    }

    @Test
    fun reviewRequiresRevealAndCountsBothRatingsInMemory() = runTest {
        dao.cards[1L] = card(1L).copy(dueDay = LocalDate.MAX.toEpochDay())
        dao.cards[2L] = card(2L)
        dao.allIds = listOf(1L, 2L)
        openSession(StudyMode.Review)
        runCurrent()
        val initial = ready()
        assertEquals("Front 1", initial.cardText)

        viewModel.rate(ReviewGrade.FORGOT)
        assertEquals(initial, ready())
        viewModel.flip()
        assertEquals("Back 1", ready().cardText)
        viewModel.flip()
        assertEquals(StudyCardFace.Front, ready().face)
        assertTrue(ready().answerRevealed)
        viewModel.rate(ReviewGrade.REMEMBERED)
        runCurrent()

        assertEquals("Front 2", ready().cardText)
        assertEquals(1, ready().ratedCount)
        assertFalse(ready().answerRevealed)
        viewModel.flip()
        viewModel.rate(ReviewGrade.FORGOT)
        assertEquals(
            GradedStudyUiState.Finished(SessionCounts(remembered = 1, forgot = 1)),
            viewModel.uiState.value
        )
        assertTrue(dao.attempts.isEmpty())
        assertTrue(dao.summarySessions.isEmpty())
    }

    @Test
    fun failedStudyGradeKeepsTheAnswerAndRetryUsesTheSameSession() = runTest {
        dao.cards[1L] = card(1L)
        dao.eligibleIds = listOf(1L)
        dao.summary = SessionCounts(remembered = 1, forgot = 0)
        dao.failNextGrade = true
        val releaseGrade = CompletableDeferred<Unit>()
        dao.releaseGrade = releaseGrade
        openSession(StudyMode.Study)
        runCurrent()

        viewModel.flip()
        val revealed = ready()
        viewModel.rate(ReviewGrade.REMEMBERED)
        runCurrent()
        viewModel.rate(ReviewGrade.FORGOT)
        viewModel.flip()
        viewModel.finishSession()
        assertEquals(revealed.copy(gradeStatus = StudyGradeStatus.Saving), ready())
        assertEquals(1, dao.attempts.size)
        assertTrue(dao.summarySessions.isEmpty())

        releaseGrade.complete(Unit)
        runCurrent()
        assertEquals(revealed.copy(gradeStatus = StudyGradeStatus.Failed), ready())

        viewModel.retry()
        runCurrent()
        assertEquals(GradedStudyUiState.Finished(dao.summary), viewModel.uiState.value)
        val firstAttempt = dao.attempts.first()
        assertEquals(ReviewGrade.REMEMBERED, firstAttempt.grade)
        assertEquals(listOf(firstAttempt, firstAttempt), dao.attempts)
        assertEquals(listOf(firstAttempt.sessionId), dao.summarySessions)
    }

    @Test
    fun emptyQueueDoesNotReadSummaryOrSubmitGrade() = runTest {
        openSession(StudyMode.Study)
        assertEquals(GradedStudyUiState.Loading, viewModel.uiState.value)
        runCurrent()

        assertEquals(GradedStudyUiState.Closed, viewModel.uiState.value)
        assertTrue(dao.summarySessions.isEmpty())
        assertTrue(dao.attempts.isEmpty())
    }

    private fun openSession(mode: StudyMode) {
        viewModel = GradedStudyViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf(PROFILE_ID_ARG to PROFILE_ID, SET_ID_ARG to SET_ID, STUDY_MODE_ARG to mode.name)
            ),
            reviewRepository = ReviewRepository(dao)
        )
    }

    private fun ready() = viewModel.uiState.value as GradedStudyUiState.Ready

    private fun card(id: Long) = Flashcard(
        id = id, setId = SET_ID, front = "Front $id", back = "Back $id", createdAt = id
    )
}

private data class GradeAttempt(val sessionId: String, val cardId: Long, val grade: ReviewGrade)

private class FakeReviewDao : ReviewDao {
    val cards = mutableMapOf<Long, Flashcard>()
    var eligibleIds = emptyList<Long>()
    var allIds = emptyList<Long>()
    var queueReads = 0
        private set
    var summary = SessionCounts(remembered = 0, forgot = 0)
    val attempts = mutableListOf<GradeAttempt>()
    val summarySessions = mutableListOf<String>()
    var failNextGrade = false
    var releaseGrade: CompletableDeferred<Unit>? = null

    override suspend fun getEligibleCardIds(profileId: Long, setId: Long, today: Long): List<Long> {
        assertScope(profileId, setId)
        queueReads++
        return eligibleIds
    }

    override suspend fun getAllCardIds(profileId: Long, setId: Long): List<Long> {
        assertScope(profileId, setId)
        queueReads++
        return allIds
    }

    override suspend fun getCard(profileId: Long, setId: Long, cardId: Long): Flashcard? {
        assertScope(profileId, setId)
        return cards[cardId]
    }

    override suspend fun submitGrade(
        profileId: Long,
        setId: Long,
        sessionId: String,
        cardId: Long,
        grade: ReviewGrade,
        reviewedAt: Long,
        reviewDate: LocalDate
    ): Boolean {
        assertScope(profileId, setId)
        attempts.add(GradeAttempt(sessionId = sessionId, cardId = cardId, grade = grade))
        releaseGrade?.await()
        if (failNextGrade) {
            failNextGrade = false
            throw IOException("Test grade failure")
        }
        return true
    }

    override suspend fun getSessionCounts(profileId: Long, setId: Long, sessionId: String): SessionCounts {
        assertScope(profileId, setId)
        summarySessions.add(sessionId)
        return summary
    }

    private fun assertScope(profileId: Long, setId: Long) {
        assertEquals(PROFILE_ID, profileId)
        assertEquals(SET_ID, setId)
    }

    override fun observeReviewCounts(profileId: Long, setId: Long, today: Long): Flow<ReviewCounts> =
        error("The study session reads its queue once")

    override suspend fun hasGrade(profileId: Long, setId: Long, sessionId: String, cardId: Long): Boolean =
        error("Only the DAO transaction checks existing grades")

    override suspend fun insertGrade(
        profileId: Long, setId: Long, sessionId: String, cardId: Long, grade: ReviewGrade, reviewedAt: Long
    ): Unit = error("Only the DAO transaction inserts grades")

    override suspend fun updateSchedule(profileId: Long, setId: Long, cardId: Long, stage: Int, dueDay: Long): Int =
        error("Only the DAO transaction updates schedules")
}
