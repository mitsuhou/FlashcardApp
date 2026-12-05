package com.example.flashcardapp.ui.library

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flashcardapp.R
import com.example.flashcardapp.domain.isValidCardFace
import com.example.flashcardapp.domain.isValidDescription
import com.example.flashcardapp.domain.isValidSetName
import com.example.flashcardapp.domain.trimField
import com.example.flashcardapp.ui.theme.FlashcardAppTheme

sealed interface EditorForm {
    val id: Long?

    data class Set(
        val name: String = "",
        val description: String = "",
        override val id: Long? = null
    ) : EditorForm

    data class Card(
        val front: String = "",
        val back: String = "",
        override val id: Long? = null
    ) : EditorForm
}

enum class EditorWriteStatus(@get:StringRes val message: Int?) {
    Idle(null),
    Busy(R.string.editor_busy),
    Failed(R.string.editor_write_failed)
}

sealed interface EditorUiState {
    object Loading : EditorUiState
    object Error : EditorUiState
    object Unavailable : EditorUiState
    object Finished : EditorUiState
    data class Ready(
        val initialForm: EditorForm,
        val writeStatus: EditorWriteStatus = EditorWriteStatus.Idle
    ) : EditorUiState
}

@Composable
fun EditorScreen(
    uiState: EditorUiState,
    onRetry: () -> Unit,
    onSave: (EditorForm) -> Unit,
    onCancel: () -> Unit,
    onDeleteCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        EditorUiState.Loading, EditorUiState.Error -> EditorLoadStatus(
            failed = uiState == EditorUiState.Error,
            onRetry = onRetry,
            onCancel = onCancel,
            modifier = modifier
        )
        is EditorUiState.Ready -> when (val form = uiState.initialForm) {
            is EditorForm.Set -> SetEditorContent(
                initialSet = form,
                onSave = onSave,
                onCancel = onCancel,
                modifier = modifier,
                writeStatus = uiState.writeStatus
            )
            is EditorForm.Card -> CardEditorContent(
                initialCard = form,
                onSave = onSave,
                onCancel = onCancel,
                onDeleteCard = onDeleteCard,
                modifier = modifier,
                writeStatus = uiState.writeStatus
            )
        }
        EditorUiState.Unavailable, EditorUiState.Finished -> Unit
    }
}

@Composable
private fun EditorLoadStatus(
    failed: Boolean,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier
) {
    BackHandler(onBack = onCancel)
    val buttonColors = ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.secondary
    )
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (failed) {
                Text(stringResource(R.string.editor_read_failed))
                TextButton(onClick = onRetry, colors = buttonColors) {
                    Text(stringResource(R.string.editor_retry))
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(stringResource(R.string.editor_loading))
                }
            }
            TextButton(onClick = onCancel, colors = buttonColors) {
                Text(stringResource(R.string.editor_cancel))
            }
        }
    }
}

@Composable
private fun SetEditorContent(
    initialSet: EditorForm.Set,
    onSave: (EditorForm.Set) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier,
    writeStatus: EditorWriteStatus
) {
    var nameDraft by rememberSaveable(initialSet.id) { mutableStateOf(initialSet.name) }
    var descriptionDraft by rememberSaveable(initialSet.id) { mutableStateOf(initialSet.description) }
    var showDiscardDialog by rememberSaveable(initialSet.id) { mutableStateOf(false) }

    val isBusy = writeStatus == EditorWriteStatus.Busy
    val isEditingExisting = initialSet.id != null
    val hasChanges = nameDraft != initialSet.name || descriptionDraft != initialSet.description
    val isNameValid = isValidSetName(nameDraft)
    val isDescriptionValid = isValidDescription(descriptionDraft)

    EditorFormLayout(
        title = if (isEditingExisting) R.string.editor_edit_set else R.string.editor_create_set,
        writeStatus = writeStatus,
        canSave = isNameValid && isDescriptionValid,
        onSave = { onSave(initialSet.copy(name = nameDraft, description = descriptionDraft)) },
        onCancel = {
            if (hasChanges) {
                showDiscardDialog = true
            } else {
                onCancel()
            }
        },
        modifier = modifier
    ) {
        EditorTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            label = R.string.editor_set_name,
            error = if (!isNameValid && (nameDraft != initialSet.name || nameDraft.isNotEmpty())) {
                R.string.editor_set_name_error
            } else {
                null
            },
            enabled = !isBusy,
            singleLine = true
        )
        EditorTextField(
            value = descriptionDraft,
            onValueChange = { descriptionDraft = it },
            label = R.string.editor_set_description,
            error = if (!isDescriptionValid &&
                (descriptionDraft != initialSet.description || descriptionDraft.isNotEmpty())
            ) {
                R.string.editor_description_error
            } else {
                null
            },
            enabled = !isBusy
        )
    }

    if (showDiscardDialog) {
        EditorDiscardDialog(
            name = if (isEditingExisting) initialSet.name else nameDraft,
            unnamedMessage = R.string.editor_discard_new_set_message,
            onDismiss = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                onCancel()
            }
        )
    }
}

@Composable
private fun CardEditorContent(
    initialCard: EditorForm.Card,
    onSave: (EditorForm.Card) -> Unit,
    onCancel: () -> Unit,
    onDeleteCard: () -> Unit,
    modifier: Modifier,
    writeStatus: EditorWriteStatus
) {
    var frontDraft by rememberSaveable(initialCard.id) { mutableStateOf(initialCard.front) }
    var backDraft by rememberSaveable(initialCard.id) { mutableStateOf(initialCard.back) }
    var showDiscardDialog by rememberSaveable(initialCard.id) { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable(initialCard.id) { mutableStateOf(false) }

    val isBusy = writeStatus == EditorWriteStatus.Busy
    val isEditingExisting = initialCard.id != null
    val hasChanges = frontDraft != initialCard.front || backDraft != initialCard.back
    val isFrontValid = isValidCardFace(frontDraft)
    val isBackValid = isValidCardFace(backDraft)

    EditorFormLayout(
        title = if (isEditingExisting) R.string.editor_edit_card else R.string.editor_create_card,
        writeStatus = writeStatus,
        canSave = isFrontValid && isBackValid,
        onSave = { onSave(initialCard.copy(front = frontDraft, back = backDraft)) },
        onCancel = {
            if (hasChanges) {
                showDeleteDialog = false
                showDiscardDialog = true
            } else {
                onCancel()
            }
        },
        modifier = modifier,
        onDeleteCard = if (isEditingExisting) {
            {
                showDiscardDialog = false
                showDeleteDialog = true
            }
        } else {
            null
        }
    ) {
        EditorTextField(
            value = frontDraft,
            onValueChange = { frontDraft = it },
            label = R.string.editor_card_front,
            error = if (!isFrontValid && (frontDraft != initialCard.front || frontDraft.isNotEmpty())) {
                R.string.editor_card_face_error
            } else {
                null
            },
            enabled = !isBusy
        )
        EditorTextField(
            value = backDraft,
            onValueChange = { backDraft = it },
            label = R.string.editor_card_back,
            error = if (!isBackValid && (backDraft != initialCard.back || backDraft.isNotEmpty())) {
                R.string.editor_card_face_error
            } else {
                null
            },
            enabled = !isBusy
        )
    }

    if (showDiscardDialog) {
        EditorDiscardDialog(
            name = if (isEditingExisting) initialCard.front else frontDraft,
            unnamedMessage = R.string.editor_discard_new_card_message,
            onDismiss = { showDiscardDialog = false },
            onConfirm = {
                showDiscardDialog = false
                onCancel()
            }
        )
    } else if (showDeleteDialog) {
        EditorConfirmDialog(
            title = R.string.editor_delete_title,
            message = stringResource(R.string.editor_delete_message, initialCard.front),
            dismissLabel = R.string.editor_cancel,
            confirmLabel = R.string.editor_delete_card,
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                onDeleteCard()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorFormLayout(
    @StringRes title: Int,
    writeStatus: EditorWriteStatus,
    canSave: Boolean,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier,
    onDeleteCard: (() -> Unit)? = null,
    formFields: @Composable () -> Unit
) {
    val isBusy = writeStatus == EditorWriteStatus.Busy
    val textButtonColors = ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.secondary,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    BackHandler {
        if (!isBusy) {
            onCancel()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title), fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(
                        onClick = onCancel,
                        enabled = !isBusy,
                        colors = textButtonColors
                    ) {
                        Text(stringResource(R.string.editor_cancel))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .wrapContentWidth()
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            formFields()
            val message = writeStatus.message
            if (message != null) {
                Text(stringResource(message), color = MaterialTheme.colorScheme.secondary)
            }
            Button(
                onClick = onSave,
                enabled = !isBusy && canSave,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(stringResource(R.string.editor_save))
            }
            if (onDeleteCard != null) {
                TextButton(onClick = onDeleteCard, enabled = !isBusy, colors = textButtonColors) {
                    Text(stringResource(R.string.editor_delete_card))
                }
            }
        }
    }
}

@Composable
private fun EditorDiscardDialog(
    name: String,
    @StringRes unnamedMessage: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val trimmedName = trimField(name)
    val message = if (trimmedName.isNotEmpty()) {
        stringResource(R.string.editor_discard_named_message, trimmedName)
    } else {
        stringResource(unnamedMessage)
    }
    EditorConfirmDialog(
        title = R.string.editor_discard_title,
        message = message,
        dismissLabel = R.string.editor_keep_editing,
        confirmLabel = R.string.editor_discard,
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
private fun EditorTextField(
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    @StringRes error: Int?,
    enabled: Boolean,
    singleLine: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(label)) },
        supportingText = if (error == null) null else {
            { Text(stringResource(error)) }
        },
        isError = error != null,
        enabled = enabled,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        maxLines = if (singleLine) 1 else 5,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedLabelColor = MaterialTheme.colorScheme.secondary,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            cursorColor = MaterialTheme.colorScheme.secondary,
            disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun EditorConfirmDialog(
    @StringRes title: Int,
    message: String,
    @StringRes dismissLabel: Int,
    @StringRes confirmLabel: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = { Text(message, modifier = Modifier.verticalScroll(rememberScrollState())) },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = colors) { Text(stringResource(dismissLabel)) }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, colors = colors) { Text(stringResource(confirmLabel)) }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(name = "Editor loading", widthDp = 360, heightDp = 640)
@Composable
private fun EditorLoadingPreview() {
    EditorPreview(EditorUiState.Loading)
}

@Preview(name = "Editor read error", widthDp = 360, heightDp = 640, fontScale = 1.3f)
@Composable
private fun EditorReadErrorPreview() {
    EditorPreview(EditorUiState.Error)
}

@Preview(name = "Create set", widthDp = 360, heightDp = 640)
@Composable
private fun EditorCreateSetPreview() {
    EditorPreview(EditorUiState.Ready(EditorForm.Set()))
}

@Preview(name = "Edit set", widthDp = 360, heightDp = 640)
@Composable
private fun EditorEditSetPreview() {
    val set = EditorForm.Set(
        name = "Compose layouts",
        description = "Layout components and when to use them.",
        id = 1
    )
    EditorPreview(EditorUiState.Ready(set))
}

@Preview(name = "Edit set with field errors", widthDp = 360, heightDp = 640, fontScale = 1.3f)
@Composable
private fun EditorInvalidSetPreview() {
    val set = EditorForm.Set(name = " ", description = "Review layout examples. ".repeat(23), id = 1)
    EditorPreview(EditorUiState.Ready(set))
}

@Preview(name = "Create card", widthDp = 360, heightDp = 640)
@Composable
private fun EditorCreateCardPreview() {
    EditorPreview(EditorUiState.Ready(EditorForm.Card()))
}

@Preview(name = "Edit card landscape at 130%", widthDp = 640, heightDp = 360, fontScale = 1.3f)
@Composable
private fun EditorEditCardPreview() {
    EditorPreview(EditorUiState.Ready(previewCard))
}

@Preview(name = "Saving set", widthDp = 360, heightDp = 640)
@Composable
private fun EditorSavingPreview() {
    EditorPreview(
        EditorUiState.Ready(
            initialForm = EditorForm.Set(name = "Study notes"),
            writeStatus = EditorWriteStatus.Busy
        )
    )
}

@Preview(name = "Card draft after save failure", widthDp = 360, heightDp = 640)
@Composable
private fun EditorSaveFailedPreview() {
    EditorPreview(EditorUiState.Ready(initialForm = previewCard, writeStatus = EditorWriteStatus.Failed))
}

@Preview(name = "Discard confirmation", widthDp = 360, heightDp = 640)
@Composable
private fun EditorDiscardPreview() {
    EditorPreview(EditorUiState.Ready(EditorForm.Set(name = "Study notes"))) {
        EditorConfirmDialog(
            title = R.string.editor_discard_title,
            message = stringResource(R.string.editor_discard_named_message, "Study notes"),
            dismissLabel = R.string.editor_keep_editing,
            confirmLabel = R.string.editor_discard,
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@Preview(name = "Delete card confirmation", widthDp = 360, heightDp = 640)
@Composable
private fun EditorDeletePreview() {
    EditorPreview(EditorUiState.Ready(previewCard)) {
        EditorConfirmDialog(
            title = R.string.editor_delete_title,
            message = stringResource(R.string.editor_delete_message, previewCard.front),
            dismissLabel = R.string.editor_cancel,
            confirmLabel = R.string.editor_delete_card,
            onDismiss = {},
            onConfirm = {}
        )
    }
}

private val previewCard = EditorForm.Card(
    front = "What is state hoisting?",
    back = "Moving state to a caller.",
    id = 2
)

@Composable
private fun EditorPreview(
    uiState: EditorUiState,
    dialog: @Composable () -> Unit = {}
) {
    FlashcardAppTheme {
        EditorScreen(
            uiState = uiState,
            onRetry = {},
            onSave = {},
            onCancel = {},
            onDeleteCard = {}
        )
        dialog()
    }
}
