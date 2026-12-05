package com.example.flashcardapp.ui.library

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.Lifecycle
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
import com.example.flashcardapp.data.local.FlashcardDatabase
import com.example.flashcardapp.data.local.LibraryDao
import com.example.flashcardapp.domain.ReviewGrade
import com.example.flashcardapp.ui.navigation.FlashcardNavHost
import com.example.flashcardapp.ui.profile.ProfileViewModel
import com.example.flashcardapp.ui.theme.FlashcardAppTheme
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.TimeZone
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryNavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController
    private lateinit var database: FlashcardDatabase
    private lateinit var profiles: ProfileRepository
    private lateinit var library: LibraryRepository
    private lateinit var preferencesFile: File
    private val storeScope = CoroutineScope(Dispatchers.IO)
    private val viewModels = mutableListOf<ViewModel>()

    @Before
    fun openStorage() {
        val context = composeTestRule.activity.applicationContext
        database = Room.inMemoryDatabaseBuilder(context, FlashcardDatabase::class.java).build()
        preferencesFile = File(context.cacheDir, "library-ui-${UUID.randomUUID()}.preferences_pb")
        val store = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { preferencesFile }
        )
        profiles = ProfileRepository(database.profileDao(), store)
        library = LibraryRepository(database.libraryDao())
    }

    @After
    fun closeStorage() {
        val activeViewModels = composeTestRule.runOnIdle { viewModels.toList() }
        runBlocking {
            for (viewModel in activeViewModels) {
                viewModel.viewModelScope.coroutineContext.job.cancelAndJoin()
            }
            storeScope.coroutineContext.job.cancelAndJoin()
        }
        database.close()
        preferencesFile.delete()
    }

    @Test
    fun populatedListShowsOnlyOwnedSetsAndStaleRoutesReturnToThatList() {
        val profileId = createActiveProfile()
        val (setId, otherProfileId, otherSetId) = runBlocking {
            val set = library.createSet(profileId, "Owned set", "")
            library.createCard(profileId, set, "Owned front", "Owned back")
            val otherProfile = profiles.createProfile("Other owner")
            val otherSet = library.createSet(otherProfile, "Other set", "")
            Triple(set, otherProfile, otherSet)
        }
        showNavHost()
        waitForText("Owned set")
        composeTestRule.onNodeWithText(cardCounts(1, 1)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Other set").assertDoesNotExist()

        for (route in listOf(
            "set_detail/$profileId/$otherSetId",
            "edit_set/$profileId/0",
            "edit_set/$otherProfileId/$otherSetId"
        )) {
            composeTestRule.runOnIdle { navController.navigate(route) }
            waitForRoute("set_list/{profileId}")
            waitForText("Owned set")
            composeTestRule.onNodeWithText("Other set").assertDoesNotExist()
            text(R.string.editor_set_name).assertDoesNotExist()
            composeTestRule.runOnIdle {
                assertEquals(profileId, navController.currentBackStackEntry?.arguments?.getLong(PROFILE_ID_ARG))
                assertNull(navController.previousBackStackEntry)
            }
        }

        composeTestRule.onNodeWithText("Owned set").performClick()
        waitForText("Owned front")
        assertSetDetail(setId)
    }

    @Test
    fun invalidCardCannotSaveAndDraftSurvivesAFailedWriteAndRestoration() {
        val profileId = createActiveProfile()
        val (setId, cardId) = runBlocking {
            val set = library.createSet(profileId, "Vocabulary", "")
            Pair(set, library.createCard(profileId, set, "Stored front", "Stored back"))
        }
        val dao = database.libraryDao()
        val failingDao = object : LibraryDao by dao {
            private var failNextSave = true

            override suspend fun updateCardText(
                profileId: Long,
                setId: Long,
                cardId: Long,
                front: String,
                back: String
            ): Int {
                if (failNextSave) {
                    failNextSave = false
                    throw IOException("Test write failure")
                }
                return dao.updateCardText(profileId, setId, cardId, front, back)
            }
        }
        val restoration = StateRestorationTester(composeTestRule)
        showNavHost(LibraryRepository(failingDao), restoration)
        waitForText("Vocabulary")
        composeTestRule.onNodeWithText("Vocabulary").performClick()
        waitForText("Stored front")
        composeTestRule.onNodeWithText("Stored front").performClick()
        waitForText(string(R.string.editor_edit_card))

        firstField().performTextReplacement(" ")
        text(R.string.editor_card_face_error).performScrollTo().assertIsDisplayed()
        text(R.string.editor_save).performScrollTo().assertIsNotEnabled()
        firstField().performScrollTo().performTextReplacement("Draft front")
        composeTestRule.onAllNodes(hasSetTextAction()).onLast()
            .performScrollTo().performTextReplacement("Draft back")
        text(R.string.editor_save).performScrollTo().assertIsEnabled().performClick()
        waitForText(string(R.string.editor_write_failed))
        assertEquals("Stored front", runBlocking { library.observeCard(profileId, setId, cardId).first()?.front })

        restoration.emulateSavedInstanceStateRestore()
        waitForText(string(R.string.editor_edit_card))
        composeTestRule.onNodeWithText("Draft front").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Draft back").performScrollTo().assertIsDisplayed()
        text(R.string.editor_save).performScrollTo().performClick()
        waitForText(string(R.string.set_detail_title))
        waitForText("Draft front")
        assertSetDetail(setId)
        val saved = runBlocking { library.observeCard(profileId, setId, cardId).first() }
        assertEquals("Draft front", saved?.front)
        assertEquals("Draft back", saved?.back)
    }

    @Test
    fun countsRefreshOnResumeOnTheNextLocalDayWithoutChangingSavedReview() {
        val originalZone = TimeZone.getDefault()
        val now = Instant.now()
        // These zones are one day apart. Shift both offsets when UTC is near noon.
        val earlierOffset = if (now.atOffset(ZoneOffset.UTC).hour in 11..12) 10 else 12
        val before = TimeZone.getTimeZone("GMT-$earlierOffset:00")
        val after = TimeZone.getTimeZone("GMT+${24 - earlierOffset}:00")
        try {
            TimeZone.setDefault(before)
            val reviewDate = LocalDate.now()
            val dueDate = reviewDate.plusDays(1)
            val profileId = createActiveProfile()
            val reviewDao = database.reviewDao()
            val (setId, cardId) = runBlocking {
                val set = library.createSet(profileId, "Scheduled set", "")
                val card = library.createCard(profileId, set, "Scheduled front", "Scheduled back")
                assertTrue(reviewDao.submitGrade(
                    profileId, set, "seed", card, ReviewGrade.REMEMBERED, now.toEpochMilli(), reviewDate
                ))
                Pair(set, card)
            }
            val cardBefore = checkNotNull(runBlocking { reviewDao.getCard(profileId, setId, cardId) })
            val reviewBefore = runBlocking { reviewDao.getSessionCounts(profileId, setId, "seed") }
            assertEquals(dueDate.toEpochDay(), cardBefore.dueDay)
            showNavHost()
            waitForText(cardCounts(1, 0))
            composeTestRule.onNodeWithText("Scheduled set").performClick()
            waitForText(string(R.string.set_detail_no_eligible_cards))
            text(R.string.set_detail_start_study).assertIsNotEnabled()
            text(R.string.set_detail_start_review).assertIsEnabled()
            val dateLabel = string(
                R.string.set_detail_next_review,
                dueDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
            )
            composeTestRule.onNodeWithText(dateLabel).performScrollTo().assertIsDisplayed()

            val scenario = composeTestRule.activityRule.scenario
            scenario.moveToState(Lifecycle.State.CREATED)
            TimeZone.setDefault(after)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertEquals(dueDate, LocalDate.now())
            waitForText(cardCounts(1, 1))
            text(R.string.set_detail_start_study).assertIsEnabled()
            composeTestRule.onNodeWithText(dateLabel).performScrollTo().assertIsDisplayed()
            text(R.string.set_detail_back).performClick()
            waitForRoute("set_list/{profileId}")
            waitForText(cardCounts(1, 1))

            assertEquals(cardBefore, runBlocking { reviewDao.getCard(profileId, setId, cardId) })
            assertEquals(reviewBefore, runBlocking { reviewDao.getSessionCounts(profileId, setId, "seed") })
        } finally {
            TimeZone.setDefault(originalZone)
        }
    }

    private fun createActiveProfile(): Long = runBlocking {
        val profileId = profiles.createProfile("Active owner")
        profiles.selectProfile(profileId)
        profileId
    }

    private fun showNavHost(
        repository: LibraryRepository = library,
        restoration: StateRestorationTester = StateRestorationTester(composeTestRule)
    ) {
        val factory = viewModelFactory {
            initializer { track(ProfileViewModel(profiles)) }
            initializer { track(SetListViewModel(createSavedStateHandle(), repository)) }
            initializer { track(SetDetailViewModel(createSavedStateHandle(), repository)) }
            initializer { track(EditorViewModel(createSavedStateHandle(), repository)) }
        }
        restoration.setContent {
            navController = rememberNavController()
            FlashcardAppTheme {
                FlashcardNavHost(navController = navController, viewModelFactory = factory)
            }
        }
    }

    private fun <T : ViewModel> track(viewModel: T): T {
        viewModels.add(viewModel)
        return viewModel
    }

    private fun assertSetDetail(setId: Long) {
        composeTestRule.runOnIdle {
            assertEquals("set_detail/{profileId}/{setId}", navController.currentDestination?.route)
            assertEquals(setId, navController.currentBackStackEntry?.arguments?.getLong(SET_ID_ARG))
        }
    }

    private fun waitForRoute(route: String) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.runOnIdle { navController.currentDestination?.route == route }
        }
    }

    private fun waitForText(value: String) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onNodeWithText(value).isDisplayed()
        }
    }

    private fun firstField() = composeTestRule.onAllNodes(hasSetTextAction()).onFirst()

    private fun cardCounts(total: Int, eligible: Int): String =
        composeTestRule.activity.resources.getQuantityString(R.plurals.set_list_card_counts, total, total, eligible)

    private fun text(@StringRes id: Int) = composeTestRule.onNodeWithText(string(id))

    private fun string(@StringRes id: Int, vararg args: Any): String =
        composeTestRule.activity.getString(id, *args)
}
