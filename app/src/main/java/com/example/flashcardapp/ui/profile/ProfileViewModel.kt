package com.example.flashcardapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var writeStatus = ProfileWriteStatus.Idle

    init {
        observeProfiles()
    }

    fun retry() {
        if (_uiState.value == ProfileUiState.Error) {
            observeProfiles()
        }
    }

    private fun observeProfiles() {
        if (writeStatus != ProfileWriteStatus.Saving) {
            writeStatus = ProfileWriteStatus.Idle
        }
        _uiState.value = ProfileUiState.Loading
        viewModelScope.launch {
            combine(
                profileRepository.observeProfiles(),
                profileRepository.selectedProfileId
            ) { profiles, selectedProfileId ->
                val rows = profiles.map { profile ->
                    ProfileRow(id = profile.id, displayName = profile.displayName)
                }
                val activeProfileId = rows.find { it.id == selectedProfileId }?.id
                ProfileUiState.Ready(profiles = rows, activeProfileId = activeProfileId)
            }.catch {
                _uiState.value = ProfileUiState.Error
            }.collect { ready ->
                _uiState.value = ready.copy(writeStatus = writeStatus)
            }
        }
    }

    fun selectProfile(profileId: Long) {
        if (!startWrite()) return
        viewModelScope.launch {
            try {
                profileRepository.selectProfile(profileId)
                updateWriteStatus(ProfileWriteStatus.Idle)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateWriteStatus(ProfileWriteStatus.SelectionFailed)
            }
        }
    }

    fun createProfile(displayName: String) {
        if (!startWrite()) return
        viewModelScope.launch {
            try {
                profileRepository.createProfile(displayName)
                updateWriteStatus(ProfileWriteStatus.Created)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateWriteStatus(ProfileWriteStatus.Failed)
            }
        }
    }

    fun renameProfile(profileId: Long, displayName: String) {
        if (!startWrite()) return
        viewModelScope.launch {
            try {
                val renamed = profileRepository.renameProfile(profileId, displayName)
                updateWriteStatus(if (renamed) ProfileWriteStatus.Renamed else ProfileWriteStatus.Failed)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateWriteStatus(ProfileWriteStatus.Failed)
            }
        }
    }

    fun deleteProfile(profileId: Long) {
        if (!startWrite()) return
        viewModelScope.launch {
            try {
                val deleted = profileRepository.deleteProfile(profileId)
                updateWriteStatus(if (deleted) ProfileWriteStatus.Deleted else ProfileWriteStatus.Failed)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateWriteStatus(ProfileWriteStatus.Failed)
            }
        }
    }

    private fun startWrite(): Boolean {
        if (_uiState.value !is ProfileUiState.Ready || writeStatus == ProfileWriteStatus.Saving) {
            return false
        }
        updateWriteStatus(ProfileWriteStatus.Saving)
        return true
    }

    private fun updateWriteStatus(status: ProfileWriteStatus) {
        writeStatus = status
        val state = _uiState.value
        if (state is ProfileUiState.Ready) {
            _uiState.value = state.copy(writeStatus = status)
        }
    }
}
