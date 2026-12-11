package com.example.flashcardapp.ui.study

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.flashcardapp.R
import com.example.flashcardapp.data.LibraryRepository
import com.example.flashcardapp.data.ProfileRepository
import com.example.flashcardapp.data.ReviewRepository
import com.example.flashcardapp.data.local.FlashcardDatabase
import com.example.flashcardapp.data.local.ReviewDao
import com.example.flashcardapp.domain.ReviewGrade
import com.example.flashcardapp.ui.library.PROFILE_ID_ARG
import com.example.flashcardapp.ui.library.SET_ID_ARG
import com.example.flashcardapp.ui.library.EditorViewModel
import com.example.flashcardapp.ui.library.SetDetailViewModel
import com.example.flashcardapp.ui.library.SetListViewModel
import com.example.flashcardapp.ui.navigation.FlashcardNavHost
import com.example.flashcardapp.ui.profile.ProfileViewModel
import com.example.flashcardapp.ui.theme.FlashcardAppTheme
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudyNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController
    private lateinit var database: FlashcardDatabase
    private lateinit var profiles: ProfileRepository
    private lateinit var library: LibraryRepository
    private lateinit var reviews: ReviewRepository
    private lateinit var preferencesFile: File
    private val storeScope = CoroutineScope(Dispatchers.IO)
    private val viewModels = mutableListOf<ViewModel>()
    private val originalTimeZone = TimeZone.getDefault()
    private var profileId = 0L
    private var setId = 0L

    @Before
    fun openStorage() = runBlocking {
        val context = compose.activity.applicationContext
        database = Room.inMemoryDatabaseBuilder(context, FlashcardDatabase::class.java).build()
        preferencesFile = File(context.cacheDir, "study-ui-${UUID.randomUUID()}.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = storeScope, produceFile = { preferencesFile })
        profiles = ProfileRepository(database.profileDao(), store)
        library = LibraryRepository(database.libraryDao())
        reviews = ReviewRepository(database.reviewDao())
        profileId = profiles.createProfile("Learner")
        profiles.selectProfile(profileId)
        setId = library.createSet(profileId, "Study set", "")
    }

    @After
    fun closeStorage() {
        val activeModels = compose.runOnIdle { viewModels.toList() }
        runBlocking {
            for (model in activeModels) model.viewModelScope.coroutineContext.job.cancelAndJoin()
            storeScope.coroutineContext.job.cancelAndJoin()
        }
        TimeZone.setDefault(originalTimeZone)
        database.close()
        preferencesFile.delete()
    }

    @Test
    fun studySavesOnlyAfterRatingAndRetriesARolledBackGrade() {
        val first = addCard("First prompt", "First answer", 10)
        val second = addCard("Second prompt", "Second answer", 20)
        val ungraded = addCard("Ungraded prompt", "Ungraded answer", 30)
        val dao = database.reviewDao()
        val originalFirst = runBlocking { dao.getCard(profileId, setId, first) }
        val saving = CompletableDeferred<Unit>()
        val allowSave = CompletableDeferred<Unit>()
        val delayedDao = object : ReviewDao by dao {
            override suspend fun submitGrade(
                profileId: Long, setId: Long, sessionId: String, cardId: Long,
                grade: ReviewGrade, reviewedAt: Long, reviewDate: LocalDate
            ): Boolean {
                if (cardId == first) {
                    saving.complete(Unit)
                    allowSave.await()
                }
                return dao.submitGrade(profileId, setId, sessionId, cardId, grade, reviewedAt, reviewDate)
            }
        }
        val sqlite = database.openHelper.writableDatabase
        sqlite.execSQL("""
            CREATE TRIGGER fail_schedule BEFORE UPDATE OF stage, dueDay ON flashcards
            WHEN EXISTS (SELECT 1 FROM review_logs WHERE cardId = NEW.id)
            BEGIN SELECT RAISE(ABORT, 'test schedule failure'); END
        """)
        val restoration = StateRestorationTester(compose)
        openDetail(repository = ReviewRepository(delayedDao), restoration = restoration)
        node(R.string.set_detail_start_study).performClick()
        waitForText("First prompt")
        assertMode(StudyMode.Study)
        node(R.string.graded_study_remembered).assertIsNotEnabled()
        node(R.string.graded_study_forgot).assertIsNotEnabled()
        node(R.string.graded_study_flip).performTouchInput { click() }
        restoration.emulateSavedInstanceStateRestore()
        waitForText("First answer")
        node(R.string.graded_study_remembered).assertIsEnabled()
        assertFalse(saving.isCompleted)
        assertTrue(reviewLogs().isEmpty())

        node(R.string.graded_study_remembered).performClick()
        waitForText(string(R.string.graded_study_saving))
        assertTrue(saving.isCompleted)
        node(R.string.graded_study_exit).assertIsNotEnabled()
        node(R.string.graded_study_remembered).assertIsNotEnabled()
        node(R.string.graded_study_forgot).assertIsNotEnabled()
        node(R.string.graded_study_flip).assertIsNotEnabled().performTouchInput { click() }
        compose.onNodeWithText("First answer").assertIsDisplayed()
        pressBack()
        node(R.string.graded_study_exit_title).assertDoesNotExist()
        compose.onNodeWithText("First answer").assertIsDisplayed()
        allowSave.complete(Unit)

        waitForText(string(R.string.graded_study_save_failed))
        compose.onNodeWithText("First answer").assertIsDisplayed()
        node(R.string.graded_study_exit).assertIsEnabled()
        assertEquals(originalFirst, runBlocking { dao.getCard(profileId, setId, first) })
        assertTrue(reviewLogs().isEmpty())

        sqlite.execSQL("DROP TRIGGER fail_schedule")
        node(R.string.graded_study_retry).performClick()
        waitForText("Second prompt")
        node(R.string.graded_study_rated, 1).assertIsDisplayed()
        node(R.string.graded_study_forgot).assertIsNotEnabled()
        revealAndRate(R.string.graded_study_forgot)
        waitForText("Ungraded prompt")
        node(R.string.graded_study_exit).performClick()
        confirmExit()

        waitForText(string(R.string.review_summary_title))
        node(R.string.review_summary_percent, 50).assertIsDisplayed()
        compose.onNodeWithText("2").assertIsDisplayed()
        compose.onAllNodesWithText("1").assertCountEquals(2)
        node(R.string.review_summary_done).performClick()
        assertOrigin()
        val logs = reviewLogs().associateBy { it.cardId }
        assertEquals(setOf(first, second), logs.keys)
        val firstLog = requireNotNull(logs[first])
        val secondLog = requireNotNull(logs[second])
        assertEquals(firstLog.sessionId, secondLog.sessionId)
        assertEquals(ReviewGrade.REMEMBERED.name, firstLog.grade)
        assertEquals(ReviewGrade.FORGOT.name, secondLog.grade)
        runBlocking {
            val firstDay = localDay(firstLog.reviewedAt)
            val secondDay = localDay(secondLog.reviewedAt)
            assertEquals(listOf(ungraded), reviews.getEligibleCardIds(profileId, setId, firstDay))
            val firstCard = requireNotNull(dao.getCard(profileId, setId, first))
            val secondCard = requireNotNull(dao.getCard(profileId, setId, second))
            assertEquals(1, firstCard.stage)
            assertEquals(0, secondCard.stage)
            assertEquals(firstDay.plusDays(1).toEpochDay(), firstCard.dueDay)
            assertEquals(secondDay.plusDays(1).toEpochDay(), secondCard.dueDay)
        }
    }

    @Test
    fun reviewUsesCreationAndIdOrderAndPreservesSchedulesAndLogs() {
        val last = addCard("Created last", "Last answer", 20)
        val future = addCard("Future card", "Future answer", 10)
        val middle = addCard("Same creation time", "Middle answer", 10)
        val ids = listOf(future, middle, last)
        val before = runBlocking {
            val today = LocalDate.now()
            val gradeTime = today.atTime(12, 0).atZone(ZoneId.systemDefault())
            assertEquals(1, database.reviewDao().updateSchedule(profileId, setId, future, 1, today.toEpochDay()))
            assertTrue(reviews.submitGrade(profileId, setId, "seed", future, ReviewGrade.REMEMBERED, gradeTime))
            assertEquals(listOf(middle, last), reviews.getEligibleCardIds(profileId, setId, today))
            ids.map { reviews.getCard(profileId, setId, it) }
        }
        val originalLogs = reviewLogs()

        openDetail()
        node(R.string.set_detail_start_review).performClick()
        waitForText("Future card")
        assertMode(StudyMode.Review)
        revealAndRate(R.string.graded_study_remembered)
        waitForText("Same creation time")
        revealAndRate(R.string.graded_study_forgot)
        waitForText("Created last")
        revealAndRate(R.string.graded_study_remembered)

        waitForText(string(R.string.review_summary_title))
        node(R.string.review_summary_percent, 67).assertIsDisplayed()
        compose.onNodeWithText("3").assertIsDisplayed()
        compose.onNodeWithText("2").assertIsDisplayed()
        compose.onNodeWithText("1").assertIsDisplayed()
        node(R.string.review_summary_done).performClick()
        assertOrigin()
        assertEquals(before, runBlocking { ids.map { reviews.getCard(profileId, setId, it) } })
        assertEquals(originalLogs, reviewLogs())
    }

    @Test
    fun futureOnlySetSupportsReviewAndDoneFromAZeroRatingSummary() {
        val card = addCard("Future prompt", "Answer", 10)
        runBlocking {
            val future = LocalDate.now().plusDays(3).toEpochDay()
            assertEquals(1, database.reviewDao().updateSchedule(profileId, setId, card, 2, future))
        }
        openDetail()
        node(R.string.set_detail_start_study).assertIsNotEnabled()
        node(R.string.set_detail_start_review).assertIsEnabled().performClick()
        waitForText("Future prompt")
        assertMode(StudyMode.Review)
        pressBack()
        confirmExit()

        waitForText(string(R.string.review_summary_title))
        compose.onAllNodesWithText("0").assertCountEquals(3)
        node(R.string.review_summary_recall).assertDoesNotExist()
        node(R.string.review_summary_done).performClick()
        assertOrigin()
        assertTrue(reviewLogs().isEmpty())
    }

    @Test
    fun emptySetKeepsBothStartsDisabledAndOffersAddCard() {
        openDetail()
        node(R.string.set_detail_start_study).assertIsNotEnabled()
        node(R.string.set_detail_start_review).assertIsNotEnabled()
        node(R.string.set_detail_empty).assertIsDisplayed()
        node(R.string.set_detail_add_card).assertIsEnabled()
        assertOrigin()
    }

    @Test
    fun startStudyRechecksEligibilityBeforeLeavingSetDetail() {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT+14:00"))
        val dueDay = LocalDate.now().toEpochDay()
        val card = addCard("Due on the later local day", "Answer", 10)
        runBlocking { database.reviewDao().updateSchedule(profileId, setId, card, 1, dueDay) }
        openDetail()
        node(R.string.set_detail_start_study).assertIsEnabled()

        TimeZone.setDefault(TimeZone.getTimeZone("GMT-12:00"))
        assertTrue(LocalDate.now().toEpochDay() < dueDay)
        node(R.string.set_detail_start_study).performClick()
        waitForText(string(R.string.set_detail_no_eligible_cards))
        node(R.string.set_detail_start_study).assertIsNotEnabled()
        node(R.string.set_detail_start_review).assertIsEnabled()
        assertOrigin()
    }

    private fun openDetail(
        repository: ReviewRepository = reviews,
        restoration: StateRestorationTester = StateRestorationTester(compose)
    ) {
        val factory = viewModelFactory {
            initializer { track(ProfileViewModel(profiles)) }
            initializer { track(SetListViewModel(createSavedStateHandle(), library)) }
            initializer { track(SetDetailViewModel(createSavedStateHandle(), library)) }
            initializer { track(EditorViewModel(createSavedStateHandle(), library)) }
            initializer { track(GradedStudyViewModel(createSavedStateHandle(), repository)) }
        }
        restoration.setContent {
            navController = rememberNavController()
            FlashcardAppTheme {
                FlashcardNavHost(navController = navController, viewModelFactory = factory)
            }
        }
        waitForRoute("set_list/{profileId}")
        waitForText("Study set")
        compose.onNodeWithText("Study set").performClick()
        waitForText(string(R.string.set_detail_start_review))
        assertOrigin()
    }

    private fun <T : ViewModel> track(model: T): T {
        viewModels.add(model)
        return model
    }

    private fun addCard(front: String, back: String, createdAt: Long): Long = runBlocking {
        database.libraryDao().insertCard(profileId, setId, front, back, createdAt)
    }

    private fun reviewLogs(): List<StoredReview> {
        val rows = mutableListOf<StoredReview>()
        database.openHelper.readableDatabase.query(
            "SELECT sessionId, cardId, grade, reviewedAt FROM review_logs ORDER BY sessionId, cardId"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                rows.add(
                    StoredReview(
                        sessionId = cursor.getString(0), cardId = cursor.getLong(1),
                        grade = cursor.getString(2), reviewedAt = cursor.getLong(3)
                    )
                )
            }
        }
        return rows
    }

    private fun localDay(reviewedAt: Long): LocalDate =
        Instant.ofEpochMilli(reviewedAt).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun assertOrigin() {
        waitForRoute("set_detail/{profileId}/{setId}")
        compose.runOnIdle {
            val args = navController.currentBackStackEntry?.arguments
            assertEquals(profileId, args?.getLong(PROFILE_ID_ARG))
            assertEquals(setId, args?.getLong(SET_ID_ARG))
        }
    }

    private fun assertMode(mode: StudyMode) {
        waitForRoute("graded_study/{profileId}/{setId}/{mode}")
        compose.runOnIdle {
            assertEquals(mode.name, navController.currentBackStackEntry?.arguments?.getString(STUDY_MODE_ARG))
        }
    }

    private fun waitForRoute(route: String) {
        compose.waitUntil(10_000) {
            compose.runOnIdle { navController.currentDestination?.route == route }
        }
    }

    private fun waitForText(value: String) {
        compose.waitUntil(10_000) { compose.onNodeWithText(value).isDisplayed() }
    }

    private fun node(@StringRes id: Int, vararg args: Any) = compose.onNodeWithText(string(id, *args))

    private fun string(@StringRes id: Int, vararg args: Any): String = compose.activity.getString(id, *args)

    private fun revealAndRate(@StringRes rating: Int) {
        node(R.string.graded_study_flip).performTouchInput { click() }
        node(rating).performClick()
    }

    private fun confirmExit() {
        waitForText(string(R.string.graded_study_exit_title))
        compose.onNode(hasText(string(R.string.graded_study_exit)) and hasAnyAncestor(isDialog())).performClick()
    }

    private fun pressBack() {
        compose.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
    }
}

private data class StoredReview(val sessionId: String, val cardId: Long, val grade: String, val reviewedAt: Long)
