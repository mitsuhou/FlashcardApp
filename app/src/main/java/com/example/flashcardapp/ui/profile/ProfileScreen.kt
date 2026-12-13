package com.example.flashcardapp.ui.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flashcardapp.R
import com.example.flashcardapp.domain.isDuplicateProfileName
import com.example.flashcardapp.domain.isValidProfileName
import com.example.flashcardapp.ui.theme.FlashcardAppTheme

data class ProfileRow(val id: Long, val displayName: String)

sealed interface ProfileUiState {
    object Loading : ProfileUiState
    object Error : ProfileUiState
    data class Ready(
        val profiles: List<ProfileRow>,
        val activeProfileId: Long? = null,
        val writeStatus: ProfileWriteStatus = ProfileWriteStatus.Idle
    ) : ProfileUiState
}

enum class ProfileWriteStatus(@get:StringRes val message: Int?) {
    Idle(null),
    Saving(R.string.profile_saving),
    Created(R.string.profile_created),
    Renamed(R.string.profile_renamed),
    Deleted(R.string.profile_deleted),
    Failed(R.string.profile_write_failed),
    SelectionFailed(R.string.profile_selection_failed)
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onRetry: () -> Unit,
    onSelectProfile: (Long) -> Unit,
    onCreateProfile: (String) -> Unit,
    onRenameProfile: (Long, String) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            Text(
                text = stringResource(R.string.profiles_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            when (uiState) {
                ProfileUiState.Loading -> ProfileReadStatus()
                ProfileUiState.Error -> ProfileReadStatus(onRetry = onRetry)
                is ProfileUiState.Ready -> ProfileList(
                    uiState = uiState,
                    onSelectProfile = onSelectProfile,
                    onCreateProfile = onCreateProfile,
                    onRenameProfile = onRenameProfile,
                    onDeleteProfile = onDeleteProfile
                )
            }
        }
    }
}

@Composable
private fun ProfileReadStatus(onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (onRetry == null) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            Text(stringResource(R.string.profile_loading))
        } else {
            Text(stringResource(R.string.profile_read_failed))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.profile_retry))
            }
        }
    }
}

@Composable
private fun ProfileList(
    uiState: ProfileUiState.Ready,
    onSelectProfile: (Long) -> Unit,
    onCreateProfile: (String) -> Unit,
    onRenameProfile: (Long, String) -> Unit,
    onDeleteProfile: (Long) -> Unit
) {
    var creatingProfile by rememberSaveable { mutableStateOf(false) }
    var renamingProfileId by rememberSaveable { mutableStateOf<Long?>(null) }
    var nameDraft by rememberSaveable { mutableStateOf("") }
    var submittedName by rememberSaveable { mutableStateOf(false) }
    var deletingProfileId by rememberSaveable { mutableStateOf<Long?>(null) }

    val renamingProfile = uiState.profiles.find { it.id == renamingProfileId }
    val showCreateForm = creatingProfile || uiState.profiles.isEmpty()
    val saving = uiState.writeStatus == ProfileWriteStatus.Saving
    val canManageProfiles = !saving && !showCreateForm && renamingProfile == null
    val writeMessage = uiState.writeStatus.message
    val clearNameForm = {
        nameDraft = ""
        creatingProfile = false
        renamingProfileId = null
        submittedName = false
    }

    LaunchedEffect(uiState.writeStatus) {
        if (submittedName) {
            when (uiState.writeStatus) {
                ProfileWriteStatus.Created, ProfileWriteStatus.Renamed -> clearNameForm()
                ProfileWriteStatus.Failed -> submittedName = false
                else -> Unit
            }
        }
    }

    if (writeMessage != null) {
        Text(
            text = stringResource(writeMessage),
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp)
        )
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (uiState.profiles.isEmpty()) {
                    Text(stringResource(R.string.profile_empty))
                } else if (uiState.activeProfileId == null) {
                    Text(stringResource(R.string.profile_choose))
                }
                if (showCreateForm) {
                    val duplicateName = !saving &&
                        isDuplicateProfileName(nameDraft, uiState.profiles.map { it.displayName })
                    ProfileNameForm(
                        name = nameDraft,
                        onNameChange = { nameDraft = it },
                        submitLabel = R.string.profile_create,
                        onSubmit = {
                            submittedName = true
                            onCreateProfile(nameDraft)
                        },
                        onCancel = if (uiState.profiles.isEmpty()) null else clearNameForm,
                        enabled = !saving,
                        duplicateName = duplicateName
                    )
                } else {
                    Button(
                        onClick = {
                            nameDraft = ""
                            creatingProfile = true
                        },
                        enabled = canManageProfiles
                    ) {
                        Text(stringResource(R.string.profile_create))
                    }
                }
            }
        }
        items(items = uiState.profiles, key = { it.id }) { profile ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(profile.displayName, style = MaterialTheme.typography.titleMedium)
                    if (profile.id == uiState.activeProfileId) {
                        Text(
                            text = stringResource(R.string.profile_active),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (profile.id == renamingProfile?.id && !showCreateForm) {
                        val duplicateName = !saving && isDuplicateProfileName(
                            nameDraft,
                            uiState.profiles.filter { it.id != profile.id }.map { it.displayName }
                        )
                        ProfileNameForm(
                            name = nameDraft,
                            onNameChange = { nameDraft = it },
                            submitLabel = R.string.profile_save_name,
                            onSubmit = {
                                submittedName = true
                                onRenameProfile(profile.id, nameDraft)
                            },
                            onCancel = clearNameForm,
                            enabled = !saving,
                            duplicateName = duplicateName
                        )
                    } else {
                        Button(
                            onClick = { onSelectProfile(profile.id) },
                            enabled = canManageProfiles
                        ) {
                            Text(stringResource(R.string.profile_select))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProfileTextButton(
                                label = R.string.profile_rename,
                                onClick = {
                                    nameDraft = profile.displayName
                                    renamingProfileId = profile.id
                                },
                                enabled = canManageProfiles
                            )
                            ProfileTextButton(
                                label = R.string.profile_delete,
                                onClick = { deletingProfileId = profile.id },
                                enabled = canManageProfiles
                            )
                        }
                    }
                }
            }
        }
    }

    val deletingProfile = uiState.profiles.find { it.id == deletingProfileId }
    if (deletingProfile != null && !saving) {
        DeleteProfileDialog(
            profileName = deletingProfile.displayName,
            onCancel = { deletingProfileId = null },
            onConfirm = {
                deletingProfileId = null
                onDeleteProfile(deletingProfile.id)
            }
        )
    }
}

@Composable
private fun ProfileNameForm(
    name: String,
    onNameChange: (String) -> Unit,
    @StringRes submitLabel: Int,
    onSubmit: () -> Unit,
    onCancel: (() -> Unit)?,
    enabled: Boolean,
    duplicateName: Boolean
) {
    val validName = isValidProfileName(name)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.profile_name)) },
            supportingText = if (duplicateName) {
                { Text(stringResource(R.string.profile_duplicate_name)) }
            } else {
                null
            },
            isError = duplicateName,
            singleLine = true,
            enabled = enabled,
            colors = OutlinedTextFieldDefaults.colors(
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                cursorColor = MaterialTheme.colorScheme.secondary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSubmit, enabled = enabled && validName && !duplicateName) {
                Text(stringResource(submitLabel))
            }
            if (onCancel != null) {
                ProfileTextButton(
                    label = R.string.profile_cancel,
                    onClick = onCancel,
                    enabled = enabled
                )
            }
        }
    }
}

@Composable
private fun ProfileTextButton(
    @StringRes label: Int,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.secondary
        )
    ) {
        Text(stringResource(label))
    }
}

@Composable
private fun DeleteProfileDialog(
    profileName: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.profile_delete_title)) },
        text = {
            Text(
                text = stringResource(R.string.profile_delete_message, profileName),
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        dismissButton = { ProfileTextButton(R.string.profile_cancel, onCancel) },
        confirmButton = { ProfileTextButton(R.string.profile_delete, onConfirm) },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun ProfileLoadingPreview() {
    ProfilePreview(ProfileUiState.Loading)
}

@Preview(name = "First profile", showBackground = true)
@Composable
private fun ProfileEmptyPreview() {
    ProfilePreview(ProfileUiState.Ready(emptyList()))
}

@Preview(name = "Active profile", showBackground = true)
@Preview(name = "Active profile in landscape at 130%", widthDp = 640, heightDp = 360, fontScale = 1.3f)
@Composable
private fun ProfileListPreview() {
    ProfilePreview(
        ProfileUiState.Ready(
            profiles = listOf(ProfileRow(1, "Linh"), ProfileRow(2, "Minh")),
            activeProfileId = 1
        )
    )
}

@Preview(name = "Read error", showBackground = true)
@Composable
private fun ProfileReadErrorPreview() {
    ProfilePreview(ProfileUiState.Error)
}

@Preview(name = "Saving", showBackground = true)
@Composable
private fun ProfileSavingPreview() {
    ProfilePreview(ProfileUiState.Ready(emptyList(), writeStatus = ProfileWriteStatus.Saving))
}

@Preview(name = "Selection retry", showBackground = true)
@Composable
private fun ProfileSelectionRetryPreview() {
    ProfilePreview(
        ProfileUiState.Ready(
            profiles = listOf(ProfileRow(1, "Linh")),
            writeStatus = ProfileWriteStatus.SelectionFailed
        )
    )
}

@Preview(name = "Duplicate profile name", showBackground = true)
@Composable
private fun ProfileDuplicateNamePreview() {
    FlashcardAppTheme {
        Scaffold { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {
                ProfileNameForm(
                    name = "ĐẶNG",
                    onNameChange = {},
                    submitLabel = R.string.profile_create,
                    onSubmit = {},
                    onCancel = {},
                    enabled = true,
                    duplicateName = true
                )
            }
        }
    }
}

@Preview(name = "Delete confirmation", showBackground = true)
@Composable
private fun ProfileDeletePreview() {
    FlashcardAppTheme {
        DeleteProfileDialog(profileName = "Linh", onCancel = {}, onConfirm = {})
    }
}

@Composable
private fun ProfilePreview(uiState: ProfileUiState) {
    FlashcardAppTheme {
        ProfileScreen(
            uiState = uiState,
            onRetry = {},
            onSelectProfile = {},
            onCreateProfile = {},
            onRenameProfile = { _, _ -> },
            onDeleteProfile = {}
        )
    }
}
