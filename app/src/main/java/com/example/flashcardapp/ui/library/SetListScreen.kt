package com.example.flashcardapp.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flashcardapp.R
import com.example.flashcardapp.data.local.SetWithCounts
import com.example.flashcardapp.ui.theme.FlashcardAppTheme

sealed interface SetListUiState {
    object Loading : SetListUiState
    object Error : SetListUiState
    data class Ready(val sets: List<SetWithCounts>) : SetListUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetListScreen(
    profileName: String,
    uiState: SetListUiState,
    onManageProfiles: () -> Unit,
    onCreateSet: () -> Unit,
    onOpenSet: (Long) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.set_list_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(
                        onClick = onManageProfiles,
                        modifier = Modifier
                            .widthIn(max = 168.dp)
                            .padding(end = 8.dp),
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.set_list_profile_label),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = profileName,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Button(onClick = onCreateSet) {
                    Text(stringResource(R.string.set_list_create))
                }
            }
            when (uiState) {
                SetListUiState.Loading -> item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(stringResource(R.string.set_list_loading))
                    }
                }
                SetListUiState.Error -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.set_list_read_failed))
                        TextButton(
                            onClick = onRetry,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(stringResource(R.string.set_list_retry))
                        }
                    }
                }
                is SetListUiState.Ready -> {
                    if (uiState.sets.isEmpty()) {
                        item { Text(stringResource(R.string.set_list_empty)) }
                    } else {
                        items(items = uiState.sets, key = { it.id }) { set ->
                            SetListCard(set = set, onClick = { onOpenSet(set.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetListCard(set: SetWithCounts, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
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
            Text(
                text = set.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = pluralStringResource(
                    R.plurals.set_list_card_counts,
                    set.cardCount,
                    set.cardCount,
                    set.eligibleCount
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(name = "Loading", widthDp = 360, heightDp = 640)
@Composable
private fun SetListLoadingPreview() {
    SetListPreview(SetListUiState.Loading)
}

@Preview(name = "Empty", widthDp = 360, heightDp = 640)
@Composable
private fun SetListEmptyPreview() {
    SetListPreview(SetListUiState.Ready(emptyList()))
}

@Preview(name = "Read error", widthDp = 360, heightDp = 640)
@Composable
private fun SetListErrorPreview() {
    SetListPreview(SetListUiState.Error)
}

@Preview(name = "With study sets", widthDp = 360, heightDp = 640)
@Preview(name = "Landscape at 130%", widthDp = 640, heightDp = 360, fontScale = 1.3f)
@Composable
private fun SetListPopulatedPreview() {
    SetListPreview(
        SetListUiState.Ready(
            listOf(
                SetWithCounts(id = 1, name = "Android Basics", cardCount = 12, eligibleCount = 4),
                SetWithCounts(id = 2, name = "Compose layouts", cardCount = 1, eligibleCount = 1),
                SetWithCounts(id = 3, name = "Kotlin vocabulary", cardCount = 0, eligibleCount = 0)
            )
        )
    )
}

@Composable
private fun SetListPreview(uiState: SetListUiState) {
    FlashcardAppTheme {
        SetListScreen(
            profileName = "Linh",
            uiState = uiState,
            onManageProfiles = {},
            onCreateSet = {},
            onOpenSet = {},
            onRetry = {}
        )
    }
}
