package com.example.flashcardapp.ui.profile

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.Lifecycle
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
import com.example.flashcardapp.ui.library.SetListViewModel
import com.example.flashcardapp.ui.navigation.FlashcardNavHost
import com.example.flashcardapp.ui.theme.FlashcardAppTheme
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileNavigationTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: NavHostController
    private lateinit var viewModel: ProfileViewModel
    private lateinit var database: FlashcardDatabase
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var preferencesFile: File
    private lateinit var repository: ProfileRepository
    private val storeScope = CoroutineScope(Dispatchers.IO)

    @Before
    fun openStorage() {
        val context = composeTestRule.activity.applicationContext
        database = Room.inMemoryDatabaseBuilder(context, FlashcardDatabase::class.java).build()
        preferencesFile = File(context.cacheDir, "profile-ui-${UUID.randomUUID()}.preferences_pb")
        dataStore = PreferenceDataStoreFactory.create(
            scope = storeScope,
            produceFile = { preferencesFile }
        )
        repository = ProfileRepository(database.profileDao(), dataStore)
    }

    @After
    fun closeStorage() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }
        runBlocking { storeScope.coroutineContext.job.cancelAndJoin() }
        database.close()
        preferencesFile.delete()
    }

    @Test
    fun firstRunCreationWaitsForExplicitSelection() {
        showNavHost()
        waitForText(string(R.string.profile_empty))
        text(R.string.profile_empty).assertIsDisplayed()
        text(R.string.profile_create).assertIsNotEnabled()

        composeTestRule.onNode(hasSetTextAction()).performTextInput("Linh")
        text(R.string.profile_create).performClick()
        waitForText(string(R.string.profile_created))
        waitForText(string(R.string.profile_choose))
        composeTestRule.onNodeWithText("Linh").assertIsDisplayed()
        text(R.string.set_list_title).assertDoesNotExist()

        text(R.string.profile_select).performClick()
        val profileId = runBlocking { repository.observeProfiles().first().single().id }
        assertSetList("Linh", profileId)
    }

    @Test
    fun nameFormsDisableDuplicatesAndAllowCaseOnlyRename() {
        runBlocking {
            repository.createProfile("An")
            repository.createProfile("Đặng")
        }
        showNavHost()
        waitForText("An")
        val nameField = composeTestRule.onNode(hasSetTextAction())
        val duplicateMessage = text(R.string.profile_duplicate_name)

        text(R.string.profile_create).performClick()
        nameField.performTextInput("  đẶNG ")
        duplicateMessage.assertIsDisplayed()
        text(R.string.profile_create).assertIsNotEnabled()
        text(R.string.profile_cancel).performClick()

        composeTestRule.onAllNodesWithText(string(R.string.profile_rename)).onFirst().performClick()
        nameField.performTextReplacement("  ĐẶNG ")
        duplicateMessage.assertIsDisplayed()
        text(R.string.profile_save_name).assertIsNotEnabled()

        nameField.performTextReplacement("AN")
        duplicateMessage.assertDoesNotExist()
        text(R.string.profile_save_name).assertIsEnabled().performClick()
        waitForText(string(R.string.profile_renamed))
        composeTestRule.onNodeWithText("AN").assertIsDisplayed()
    }

    @Test
    fun retryAfterReadErrorOpensTheSavedProfilesSetList() {
        val profileId = runBlocking {
            val created = repository.createProfile("Linh")
            repository.selectProfile(created)
            created
        }
        val failingStore = object : DataStore<Preferences> by dataStore {
            private var failNextRead = true
            override val data: Flow<Preferences> = flow {
                if (failNextRead) {
                    failNextRead = false
                    throw IOException("Test read failure")
                }
                emitAll(dataStore.data)
            }
        }
        showNavHost(ProfileRepository(database.profileDao(), failingStore))

        waitForText(string(R.string.profile_read_failed))
        text(R.string.profile_read_failed).assertIsDisplayed()
        text(R.string.set_list_title).assertDoesNotExist()

        text(R.string.profile_retry).performClick()
        assertSetList("Linh", profileId)
    }

    @Test
    fun switchingProfilesClearsThePreviousStackBeforeBack() {
        val previousId = runBlocking { repository.createProfile("Minh") }
        val nextId = runBlocking {
            val created = repository.createProfile("Linh")
            repository.selectProfile(previousId)
            created
        }
        showNavHost()
        assertSetList("Minh", previousId)

        text(R.string.set_list_profile_label).performClick()
        // Linh is the first row because Room orders the list by display name.
        composeTestRule.onAllNodesWithText(string(R.string.profile_select)).onFirst().performClick()
        assertSetList("Linh", nextId)
        composeTestRule.onNodeWithText("Minh").assertDoesNotExist()

        val activity = composeTestRule.activity
        composeTestRule.runOnIdle {
            assertNull(navController.previousBackStackEntry)
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            !activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
    }

    @Test
    fun deletingTheActiveProfileLeavesTheSurvivorWaitingForSelection() {
        val activeId = runBlocking { repository.createProfile("Linh") }
        val survivorId = runBlocking {
            val created = repository.createProfile("Minh")
            repository.selectProfile(activeId)
            created
        }
        showNavHost()
        assertSetList("Linh", activeId)

        text(R.string.set_list_profile_label).performClick()
        composeTestRule.onAllNodesWithText(string(R.string.profile_delete)).onFirst().performClick()
        composeTestRule.onNodeWithText(string(R.string.profile_delete_message, "Linh"))
            .assertIsDisplayed()
        composeTestRule.onNode(hasText(string(R.string.profile_delete)) and hasAnyAncestor(isDialog()))
            .performClick()

        waitForText(string(R.string.profile_deleted))
        waitForText(string(R.string.profile_choose))
        composeTestRule.onNodeWithText("Minh").assertIsDisplayed()
        composeTestRule.onNodeWithText("Linh").assertDoesNotExist()
        text(R.string.profile_active).assertDoesNotExist()
        text(R.string.set_list_title).assertDoesNotExist()

        text(R.string.profile_select).performClick()
        assertSetList("Minh", survivorId)
    }

    private fun showNavHost(profileRepository: ProfileRepository = repository) {
        val libraryRepository = LibraryRepository(database.libraryDao())
        val testViewModelFactory = viewModelFactory {
            initializer {
                val profileViewModel = ProfileViewModel(profileRepository)
                viewModel = profileViewModel
                profileViewModel
            }
            initializer {
                SetListViewModel(createSavedStateHandle(), libraryRepository)
            }
        }
        composeTestRule.setContent {
            val controller = rememberNavController()
            navController = controller
            FlashcardAppTheme {
                FlashcardNavHost(
                    navController = controller,
                    viewModelFactory = testViewModelFactory
                )
            }
        }
    }

    private fun assertSetList(name: String, profileId: Long) {
        waitForText(string(R.string.set_list_empty))
        text(R.string.set_list_title).assertIsDisplayed()
        text(R.string.set_list_profile_label).assertIsDisplayed()
        composeTestRule.onNodeWithText(name).assertIsDisplayed()
        composeTestRule.runOnIdle {
            assertEquals(profileId, navController.currentBackStackEntry?.arguments?.getLong("profileId"))
        }
    }

    private fun waitForText(value: String) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun string(@StringRes id: Int, vararg args: Any): String =
        composeTestRule.activity.getString(id, *args)

    private fun text(@StringRes id: Int) = composeTestRule.onNodeWithText(string(id))
}
