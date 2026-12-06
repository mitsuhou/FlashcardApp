package com.example.flashcardapp.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flashcardapp.R
import com.example.flashcardapp.ui.study.StudyMode
import com.example.flashcardapp.ui.theme.FlashcardAppTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

data class SetDetailCardRow(val id: Long, val front: String, val nextReviewDate: LocalDate? = null)

enum class SetDeletionStatus { Idle, Deleting, Failed }

sealed interface StudyStartState {
    object Idle : StudyStartState
    object Checking : StudyStartState
    object Empty : StudyStartState
    object Error : StudyStartState
    data class Ready(val mode: StudyMode) : StudyStartState
}

sealed interface SetDetailUiState {
    object Loading : SetDetailUiState
    object Error : SetDetailUiState
    object Unavailable : SetDetailUiState
    data class Ready(
        val setName: String,
        val description: String?,
        val eligibleCount: Int,
        val cards: List<SetDetailCardRow>,
        val deletionStatus: SetDeletionStatus = SetDeletionStatus.Idle,
        val studyStart: StudyStartState = StudyStartState.Idle
    ) : SetDetailUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetDetailScreen(
    uiState: SetDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onAddCard: () -> Unit,
    onEditSet: () -> Unit,
    onEditCard: (Long) -> Unit,
    onDeleteSet: () -> Unit,
    onStartStudy: () -> Unit,
    onStartReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    val details = uiState as? SetDetailUiState.Ready
    val actionsEnabled = details != null &&
        details.deletionStatus != SetDeletionStatus.Deleting &&
        details.studyStart != StudyStartState.Checking &&
        details.studyStart !is StudyStartState.Ready

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.set_detail_title),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text(stringResource(R.string.set_detail_back))
                    }
                },
                actions = {
                    if (details != null && actionsEnabled) {
                        SetDetailActions(
                            onEditSet = onEditSet,
                            onShowDeleteConfirmation = { showDeleteConfirmation = true }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .wrapContentWidth()
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (uiState) {
                SetDetailUiState.Unavailable -> Unit
                SetDetailUiState.Loading -> item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(stringResource(R.string.set_detail_loading))
                    }
                }
                SetDetailUiState.Error -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.set_detail_read_failed))
                        TextButton(
                            onClick = onRetry,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(stringResource(R.string.set_detail_retry))
                        }
                    }
                }
                is SetDetailUiState.Ready -> {
                    item {
                        SetDetailHeader(
                            details = uiState,
                            actionsEnabled = actionsEnabled,
                            onAddCard = onAddCard,
                            onStartStudy = onStartStudy,
                            onStartReview = onStartReview
                        )
                    }
                    items(items = uiState.cards, key = { it.id }) { card ->
                        SetDetailCard(card, enabled = actionsEnabled, onClick = { onEditCard(card.id) })
                    }
                }
            }
        }
    }

    if (details != null && showDeleteConfirmation && actionsEnabled) {
        DeleteSetDialog(
            setName = details.setName,
            onCancel = { showDeleteConfirmation = false },
            onConfirm = {
                showDeleteConfirmation = false
                onDeleteSet()
            }
        )
    }
}

@Composable
private fun SetDetailActions(onEditSet: () -> Unit, onShowDeleteConfirmation: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier = Modifier.padding(end = 8.dp)) {
        TextButton(
            onClick = { expanded = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text(stringResource(R.string.set_detail_actions))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.set_detail_edit_set)) },
                onClick = {
                    expanded = false
                    onEditSet()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.set_detail_delete_set)) },
                onClick = {
                    expanded = false
                    onShowDeleteConfirmation()
                }
            )
        }
    }
}

@Composable
private fun SetDetailHeader(
    details: SetDetailUiState.Ready,
    actionsEnabled: Boolean,
    onAddCard: () -> Unit,
    onStartStudy: () -> Unit,
    onStartReview: () -> Unit
) {
    val cardCount = details.cards.size
    val outlinedButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.secondary,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = details.setName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        if (details.description != null) {
            Text(details.description)
        }
        Text(
            text = pluralStringResource(
                R.plurals.set_list_card_counts, cardCount, cardCount, details.eligibleCount
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onStartStudy,
            enabled = details.eligibleCount > 0 && actionsEnabled,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text(stringResource(R.string.set_detail_start_study))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onStartReview,
                enabled = cardCount > 0 && actionsEnabled,
                modifier = Modifier.weight(1f),
                colors = outlinedButtonColors
            ) {
                Text(stringResource(R.string.set_detail_start_review))
            }
            OutlinedButton(
                onClick = onAddCard,
                enabled = actionsEnabled,
                modifier = Modifier.weight(1f),
                colors = outlinedButtonColors
            ) {
                Text(stringResource(R.string.set_detail_add_card))
            }
        }
        if (cardCount == 0) {
            Text(stringResource(R.string.set_detail_empty))
        } else if (details.eligibleCount == 0) {
            Text(stringResource(R.string.set_detail_no_eligible_cards))
        } else if (details.studyStart == StudyStartState.Empty) {
            Text(stringResource(R.string.set_detail_no_study_cards))
        }
        when (details.studyStart) {
            StudyStartState.Checking -> Text(stringResource(R.string.set_detail_checking_cards))
            StudyStartState.Error -> Text(stringResource(R.string.set_detail_study_start_failed))
            else -> Unit
        }
        when (details.deletionStatus) {
            SetDeletionStatus.Idle -> Unit
            SetDeletionStatus.Deleting -> Text(stringResource(R.string.set_detail_deleting))
            SetDeletionStatus.Failed -> Text(stringResource(R.string.set_detail_delete_failed))
        }
    }
}

@Composable
private fun SetDetailCard(card: SetDetailCardRow, enabled: Boolean, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.front,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.set_detail_edit_card),
                    color = if (enabled) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
            val nextReviewDate = card.nextReviewDate
            if (nextReviewDate != null) {
                val date = nextReviewDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
                Text(
                    text = stringResource(R.string.set_detail_next_review, date),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun DeleteSetDialog(setName: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
    val buttonColors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.set_detail_delete_title)) },
        text = {
            Text(
                text = stringResource(R.string.set_detail_delete_message, setName),
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        dismissButton = {
            TextButton(onClick = onCancel, colors = buttonColors) {
                Text(stringResource(R.string.set_detail_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, colors = buttonColors) {
                Text(stringResource(R.string.set_detail_delete_set))
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(name = "Loading", widthDp = 360, heightDp = 640)
@Composable
private fun SetDetailLoadingPreview() {
    SetDetailPreview(SetDetailUiState.Loading)
}

@Preview(name = "Read error", widthDp = 360, heightDp = 640)
@Composable
private fun SetDetailErrorPreview() {
    SetDetailPreview(SetDetailUiState.Error)
}

@Preview(name = "Empty set at 130%", widthDp = 360, heightDp = 640, fontScale = 1.3f)
@Composable
private fun SetDetailEmptyPreview() {
    SetDetailPreview(
        SetDetailUiState.Ready(
            setName = "Compose layouts",
            description = null,
            eligibleCount = 0,
            cards = emptyList()
        )
    )
}

@Preview(name = "No eligible cards at 130%", widthDp = 360, heightDp = 640, fontScale = 1.3f)
@Composable
private fun SetDetailNoEligiblePreview() {
    SetDetailPreview(
        SetDetailUiState.Ready(
            setName = "Compose layouts",
            description = null,
            eligibleCount = 0,
            cards = listOf(
                SetDetailCardRow(
                    id = 1,
                    front = "When do you use a LazyColumn?",
                    nextReviewDate = LocalDate.of(2026, 12, 4)
                )
            )
        )
    )
}

@Preview(name = "With cards", widthDp = 360, heightDp = 640)
@Composable
private fun SetDetailPopulatedPreview() {
    SetDetailPreview(populatedSetDetailPreviewState)
}

@Preview(name = "Landscape at 130%", widthDp = 640, heightDp = 360, fontScale = 1.3f)
@Composable
private fun SetDetailLandscapePreview() {
    SetDetailPreview(populatedSetDetailPreviewState)
}

@Preview(name = "Deleting", widthDp = 360, heightDp = 640)
@Composable
private fun SetDetailDeletingPreview() {
    SetDetailPreview(populatedSetDetailPreviewState.copy(deletionStatus = SetDeletionStatus.Deleting))
}

@Preview(name = "Delete failed", widthDp = 360, heightDp = 640)
@Composable
private fun SetDetailDeleteFailedPreview() {
    SetDetailPreview(populatedSetDetailPreviewState.copy(deletionStatus = SetDeletionStatus.Failed))
}

@Preview(name = "Delete confirmation", widthDp = 360, heightDp = 640)
@Composable
private fun DeleteSetDialogPreview() {
    FlashcardAppTheme {
        DeleteSetDialog(setName = "Compose layouts", onCancel = {}, onConfirm = {})
    }
}

private val populatedSetDetailPreviewState = SetDetailUiState.Ready(
    setName = "Compose layouts",
    description = "Layout components and when to use them.",
    eligibleCount = 1,
    cards = listOf(
        SetDetailCardRow(
            id = 1,
            front = "When do you use a LazyColumn?",
            nextReviewDate = LocalDate.of(2026, 12, 4)
        ),
        SetDetailCardRow(id = 2, front = "How does a Box arrange its children?")
    )
)

@Composable
private fun SetDetailPreview(uiState: SetDetailUiState) {
    FlashcardAppTheme {
        SetDetailScreen(
            uiState = uiState,
            onBack = {},
            onRetry = {},
            onAddCard = {},
            onEditSet = {},
            onEditCard = {},
            onDeleteSet = {},
            onStartStudy = {},
            onStartReview = {}
        )
    }
}
