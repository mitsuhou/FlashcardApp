package com.example.flashcardapp.ui.profile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.ProfileRepository
import com.example.flashcardapp.data.local.Profile
import com.example.flashcardapp.data.local.ProfileDao
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    private val dataStore = FakePreferencesDataStore()
    private val repository = ProfileRepository(FakeProfileDao(), dataStore)
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }
        Dispatchers.resetMain()
    }

    @Test
    fun startsLoadingThenShowsCreationForAnEmptyList() = runTest {
        viewModel = ProfileViewModel(repository)
        assertEquals(ProfileUiState.Loading, viewModel.uiState.value)

        runCurrent()

        assertEquals(ProfileUiState.Ready(emptyList()), viewModel.uiState.value)
    }

    @Test
    fun retryAfterReadFailureRestoresTheSavedProfile() = runTest {
        val profileId = repository.createProfile("Linh")
        repository.selectProfile(profileId)
        dataStore.failNextRead = true
        viewModel = ProfileViewModel(repository)
        runCurrent()
        assertEquals(ProfileUiState.Error, viewModel.uiState.value)

        viewModel.retry()
        assertEquals(ProfileUiState.Loading, viewModel.uiState.value)
        runCurrent()

        assertEquals(
            ProfileUiState.Ready(listOf(ProfileRow(profileId, "Linh")), profileId),
            viewModel.uiState.value
        )
    }

    @Test
    fun creationRequiresExplicitSelectionAndFailedSelectionRetriesTheSameId() = runTest {
        viewModel = ProfileViewModel(repository)
        runCurrent()

        viewModel.createProfile("  Linh  ")
        assertEquals(ProfileWriteStatus.Saving, readyState().writeStatus)
        runCurrent()
        val created = readyState().profiles.single()
        assertEquals("Linh", created.displayName)
        assertEquals(ProfileWriteStatus.Created, readyState().writeStatus)
        assertNull(readyState().activeProfileId)

        dataStore.failNextWrite = true
        viewModel.selectProfile(created.id)
        assertEquals(ProfileWriteStatus.Saving, readyState().writeStatus)
        runCurrent()
        assertEquals(ProfileWriteStatus.SelectionFailed, readyState().writeStatus)
        assertNull(readyState().activeProfileId)

        viewModel.selectProfile(created.id)
        runCurrent()
        assertEquals(
            ProfileUiState.Ready(listOf(created), created.id),
            viewModel.uiState.value
        )
    }

    @Test
    fun renameFailureKeepsTheNameAndRetryPublishesRenamed() = runTest {
        val profileId = repository.createProfile("Linh")
        repository.selectProfile(profileId)
        viewModel = ProfileViewModel(repository)
        runCurrent()

        viewModel.renameProfile(profileId, "   ")
        assertEquals(ProfileWriteStatus.Saving, readyState().writeStatus)
        runCurrent()
        assertEquals(ProfileWriteStatus.Failed, readyState().writeStatus)
        assertEquals(listOf(ProfileRow(profileId, "Linh")), readyState().profiles)

        viewModel.renameProfile(profileId, "An")
        assertEquals(ProfileWriteStatus.Saving, readyState().writeStatus)
        runCurrent()
        assertEquals(
            ProfileUiState.Ready(
                listOf(ProfileRow(profileId, "An")), profileId, ProfileWriteStatus.Renamed
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun duplicateCreateLeavesTheExistingProfileIntact() = runTest {
        val profileId = repository.createProfile("Đặng")
        viewModel = ProfileViewModel(repository)
        runCurrent()

        viewModel.createProfile("  ĐẶNG  ")
        runCurrent()

        assertEquals(
            ProfileUiState.Ready(
                listOf(ProfileRow(profileId, "Đặng")),
                writeStatus = ProfileWriteStatus.Failed
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun duplicateRenameLeavesBothProfilesIntact() = runTest {
        val linhId = repository.createProfile("Linh")
        val minhId = repository.createProfile("Minh")
        viewModel = ProfileViewModel(repository)
        runCurrent()

        viewModel.renameProfile(minhId, "  LINH  ")
        runCurrent()

        assertEquals(
            ProfileUiState.Ready(
                listOf(ProfileRow(linhId, "Linh"), ProfileRow(minhId, "Minh")),
                writeStatus = ProfileWriteStatus.Failed
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun renamingTheSameProfileWithDifferentCaseSucceeds() = runTest {
        val profileId = repository.createProfile("linh")
        repository.selectProfile(profileId)
        viewModel = ProfileViewModel(repository)
        runCurrent()

        viewModel.renameProfile(profileId, "Linh")
        runCurrent()

        assertEquals(
            ProfileUiState.Ready(
                listOf(ProfileRow(profileId, "Linh")), profileId, ProfileWriteStatus.Renamed
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun deletingTheActiveProfileLeavesOneSurvivorUnselected() = runTest {
        val activeId = repository.createProfile("Linh")
        val survivorId = repository.createProfile("Minh")
        repository.selectProfile(activeId)
        viewModel = ProfileViewModel(repository)
        runCurrent()

        viewModel.deleteProfile(activeId)
        assertEquals(ProfileWriteStatus.Saving, readyState().writeStatus)
        runCurrent()
        assertEquals(listOf(ProfileRow(survivorId, "Minh")), readyState().profiles)
        assertEquals(ProfileWriteStatus.Deleted, readyState().writeStatus)
        assertNull(readyState().activeProfileId)

        viewModel.selectProfile(survivorId)
        runCurrent()
        assertEquals(survivorId, readyState().activeProfileId)
    }

    private fun readyState(): ProfileUiState.Ready =
        viewModel.uiState.value as ProfileUiState.Ready
}

private class FakeProfileDao : ProfileDao {
    private val profiles = MutableStateFlow<List<Profile>>(emptyList())
    private var nextId = 1L

    override fun observeProfiles(): Flow<List<Profile>> = profiles

    override suspend fun getProfiles(): List<Profile> = profiles.value

    override suspend fun getProfile(profileId: Long): Profile? =
        profiles.value.find { it.id == profileId }

    override suspend fun insertProfile(profile: Profile): Long {
        val id = nextId++
        profiles.value = profiles.value + profile.copy(id = id)
        return id
    }

    override suspend fun renameProfile(profileId: Long, displayName: String): Int {
        val profile = getProfile(profileId) ?: return 0
        profiles.value = profiles.value.map {
            if (it.id == profileId) profile.copy(displayName = displayName) else it
        }
        return 1
    }

    override suspend fun deleteProfile(profileId: Long): Int {
        val previousSize = profiles.value.size
        profiles.value = profiles.value.filter { it.id != profileId }
        return previousSize - profiles.value.size
    }
}

private class FakePreferencesDataStore : DataStore<Preferences> {
    private val preferences = MutableStateFlow(emptyPreferences())
    var failNextRead = false
    var failNextWrite = false

    override val data: Flow<Preferences> = flow {
        if (failNextRead) {
            failNextRead = false
            throw IOException("Test read failure")
        }
        emitAll(preferences)
    }

    override suspend fun updateData(
        transform: suspend (Preferences) -> Preferences
    ): Preferences {
        if (failNextWrite) {
            failNextWrite = false
            throw IOException("Test write failure")
        }
        val updated = transform(preferences.value)
        preferences.value = updated
        return updated
    }
}
