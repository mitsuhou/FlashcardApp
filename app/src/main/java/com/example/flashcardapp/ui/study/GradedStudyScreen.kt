package com.example.flashcardapp.ui.study

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flashcardapp.R
import com.example.flashcardapp.data.local.SessionCounts
import com.example.flashcardapp.domain.ReviewGrade
import com.example.flashcardapp.ui.theme.FlashcardAppTheme
import com.example.flashcardapp.ui.theme.Forgot
import com.example.flashcardapp.ui.theme.GradeActionSurface
import com.example.flashcardapp.ui.theme.Remembered

enum class StudyMode { Study, Review }

enum class StudyCardFace { Front, Back }

enum class StudyGradeStatus { Idle, Saving, Failed }

sealed interface GradedStudyUiState {
    object Loading : GradedStudyUiState
    object Error : GradedStudyUiState
    object Empty : GradedStudyUiState
    object Closed : GradedStudyUiState
    data class Finished(val counts: SessionCounts) : GradedStudyUiState
    data class Ready(
        val cardText: String,
        val face: StudyCardFace,
        val position: Int,
        val queueSize: Int,
        val ratedCount: Int,
        val answerRevealed: Boolean,
        val gradeStatus: StudyGradeStatus = StudyGradeStatus.Idle
    ) : GradedStudyUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradedStudyScreen(
    mode: StudyMode,
    uiState: GradedStudyUiState,
    onFlip: () -> Unit,
    onGrade: (ReviewGrade) -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExitConfirmation by rememberSaveable { mutableStateOf(false) }
    val gradeStatus = if (uiState is GradedStudyUiState.Ready) {
        uiState.gradeStatus
    } else {
        StudyGradeStatus.Idle
    }
    val saving = gradeStatus == StudyGradeStatus.Saving
    fun requestExit() {
        if (saving) return
        if (uiState is GradedStudyUiState.Ready) {
            showExitConfirmation = true
        } else {
            onExit()
        }
    }
    val title = when (mode) {
        StudyMode.Study -> R.string.graded_study_title
        StudyMode.Review -> R.string.graded_study_review_title
    }
    val textButtonColors = ButtonDefaults.textButtonColors(
        contentColor = MaterialTheme.colorScheme.secondary,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    BackHandler(onBack = ::requestExit)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title), fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = ::requestExit, enabled = !saving, colors = textButtonColors) {
                        Text(stringResource(R.string.graded_study_exit))
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val landscape = maxWidth > maxHeight && maxWidth >= 480.dp
            val cardHeight = if (landscape) {
                (maxHeight * 0.46f).coerceIn(112.dp, 224.dp)
            } else {
                (maxHeight * 0.62f).coerceIn(168.dp, 400.dp)
            }
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (uiState) {
                    GradedStudyUiState.Empty,
                    GradedStudyUiState.Closed,
                    is GradedStudyUiState.Finished -> Unit
                    GradedStudyUiState.Loading -> StudyProgress(R.string.graded_study_loading)
                    GradedStudyUiState.Error -> {
                        Text(stringResource(R.string.graded_study_read_failed))
                        TextButton(onClick = onRetry, colors = textButtonColors) {
                            Text(stringResource(R.string.graded_study_retry))
                        }
                    }
                    is GradedStudyUiState.Ready -> GradedStudyContent(
                        uiState = uiState,
                        landscape = landscape,
                        cardHeight = cardHeight,
                        textButtonColors = textButtonColors,
                        onFlip = onFlip,
                        onGrade = onGrade,
                        onRetry = onRetry
                    )
                }
            }
        }
    }

    if (showExitConfirmation && uiState is GradedStudyUiState.Ready && !saving) {
        ExitStudyDialog(
            onDismiss = { showExitConfirmation = false },
            onConfirm = {
                showExitConfirmation = false
                onExit()
            }
        )
    }
}

@Composable
private fun GradedStudyContent(
    uiState: GradedStudyUiState.Ready,
    landscape: Boolean,
    cardHeight: Dp,
    textButtonColors: ButtonColors,
    onFlip: () -> Unit,
    onGrade: (ReviewGrade) -> Unit,
    onRetry: () -> Unit
) {
    val position = stringResource(
        R.string.graded_study_position, uiState.position, uiState.queueSize
    )
    val saving = uiState.gradeStatus == StudyGradeStatus.Saving
    val canRate = uiState.answerRevealed && !saving

    StudyCard(uiState = uiState, height = cardHeight, saving = saving, onFlip = onFlip)
    Column {
        if (!landscape) {
            Text(position)
        }
        Text(
            text = stringResource(R.string.graded_study_rated, uiState.ratedCount),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RatingButton(
            grade = ReviewGrade.FORGOT,
            enabled = canRate,
            onClick = { onGrade(ReviewGrade.FORGOT) },
            modifier = Modifier.weight(1f)
        )
        if (landscape) {
            Text(
                text = position,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }
        RatingButton(
            grade = ReviewGrade.REMEMBERED,
            enabled = canRate,
            onClick = { onGrade(ReviewGrade.REMEMBERED) },
            modifier = Modifier.weight(1f)
        )
    }
    when (uiState.gradeStatus) {
        StudyGradeStatus.Idle -> Unit
        StudyGradeStatus.Saving -> StudyProgress(R.string.graded_study_saving)
        StudyGradeStatus.Failed -> Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.graded_study_save_failed),
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry, colors = textButtonColors) {
                Text(stringResource(R.string.graded_study_retry))
            }
        }
    }
}

@Composable
private fun StudyCard(
    uiState: GradedStudyUiState.Ready,
    height: Dp,
    saving: Boolean,
    onFlip: () -> Unit
) {
    val faceLabel = when (uiState.face) {
        StudyCardFace.Front -> R.string.graded_study_front
        StudyCardFace.Back -> R.string.graded_study_back
    }
    Card(
        onClick = onFlip,
        modifier = Modifier.fillMaxWidth().height(height),
        enabled = !saving,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(faceLabel),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.graded_study_flip),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            key(uiState.position, uiState.face) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.cardText,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingButton(
    grade: ReviewGrade,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when (grade) {
        ReviewGrade.FORGOT -> R.string.graded_study_forgot
        ReviewGrade.REMEMBERED -> R.string.graded_study_remembered
    }
    val accent = when (grade) {
        ReviewGrade.FORGOT -> Forgot
        ReviewGrade.REMEMBERED -> Remembered
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GradeActionSurface,
            contentColor = accent,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(text = stringResource(label), textAlign = TextAlign.Center)
    }
}

@Composable
private fun StudyProgress(@StringRes message: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            color = MaterialTheme.colorScheme.secondary
        )
        Text(stringResource(message))
    }
}

@Composable
private fun ExitStudyDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.graded_study_exit_title)) },
        text = {
            Text(
                text = stringResource(R.string.graded_study_exit_message),
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = colors) {
                Text(stringResource(R.string.graded_study_continue))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, colors = colors) {
                Text(stringResource(R.string.graded_study_exit))
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(name = "Study front before reveal", widthDp = 360, heightDp = 640)
@Composable
private fun StudyFrontPreview() {
    GradedStudyPreview(previewFront)
}

@Preview(name = "Study back after reveal", widthDp = 360, heightDp = 640, fontScale = 1.3f)
@Composable
private fun StudyBackPreview() {
    GradedStudyPreview(previewBack)
}

@Preview(name = "Review after reveal in landscape at 130%", widthDp = 640, heightDp = 360, fontScale = 1.3f)
@Composable
private fun ReviewLandscapePreview() {
    GradedStudyPreview(uiState = previewFront.copy(answerRevealed = true), mode = StudyMode.Review)
}

@Preview(name = "Saving rating", widthDp = 360, heightDp = 640)
@Composable
private fun StudySavingPreview() {
    GradedStudyPreview(previewBack.copy(gradeStatus = StudyGradeStatus.Saving))
}

@Preview(name = "Rating failed", widthDp = 360, heightDp = 640)
@Composable
private fun StudySaveFailedPreview() {
    GradedStudyPreview(previewBack.copy(gradeStatus = StudyGradeStatus.Failed))
}

@Preview(name = "Exit confirmation", widthDp = 360, heightDp = 640)
@Composable
private fun StudyExitPreview() {
    GradedStudyPreview(previewBack) {
        ExitStudyDialog(onDismiss = {}, onConfirm = {})
    }
}

@Preview(name = "Study loading", widthDp = 360, heightDp = 640)
@Composable
private fun StudyLoadingPreview() {
    GradedStudyPreview(GradedStudyUiState.Loading)
}

@Preview(name = "Study load failed", widthDp = 360, heightDp = 640)
@Composable
private fun StudyLoadFailedPreview() {
    GradedStudyPreview(GradedStudyUiState.Error)
}

private val previewFront = GradedStudyUiState.Ready(
    cardText = "What is state hoisting?",
    face = StudyCardFace.Front,
    position = 3,
    queueSize = 8,
    ratedCount = 1,
    answerRevealed = false
)

private val previewBack = previewFront.copy(
    cardText = "Moving state to the caller so it can pass the value and event callbacks into a composable.",
    face = StudyCardFace.Back,
    answerRevealed = true
)

@Composable
private fun GradedStudyPreview(
    uiState: GradedStudyUiState,
    mode: StudyMode = StudyMode.Study,
    dialog: @Composable () -> Unit = {}
) {
    FlashcardAppTheme {
        GradedStudyScreen(
            mode = mode,
            uiState = uiState,
            onFlip = {},
            onGrade = {},
            onRetry = {},
            onExit = {}
        )
        dialog()
    }
}
