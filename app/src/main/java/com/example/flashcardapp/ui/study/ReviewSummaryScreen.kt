package com.example.flashcardapp.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flashcardapp.R
import com.example.flashcardapp.data.local.SessionCounts
import com.example.flashcardapp.domain.recallRatePercent
import com.example.flashcardapp.ui.theme.FlashcardAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewSummaryScreen(
    counts: SessionCounts,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reviewed = counts.remembered.toLong() + counts.forgot
    val recall = recallRatePercent(remembered = counts.remembered, forgot = counts.forgot)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.review_summary_title),
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .wrapContentWidth()
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow(
                        label = stringResource(R.string.review_summary_reviewed),
                        value = stringResource(R.string.review_summary_count, reviewed)
                    )
                    SummaryRow(
                        label = stringResource(R.string.review_summary_remembered),
                        value = stringResource(R.string.review_summary_count, counts.remembered)
                    )
                    SummaryRow(
                        label = stringResource(R.string.review_summary_forgot),
                        value = stringResource(R.string.review_summary_count, counts.forgot)
                    )
                    if (recall != null) {
                        SummaryRow(
                            label = stringResource(R.string.review_summary_recall),
                            value = stringResource(R.string.review_summary_percent, recall)
                        )
                    }
                }
            }
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.review_summary_done))
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(name = "Rated review summary", widthDp = 360, heightDp = 640)
@Preview(name = "Review summary landscape at 130%", widthDp = 640, heightDp = 360, fontScale = 1.3f)
@Composable
private fun RatedReviewSummaryPreview() {
    FlashcardAppTheme {
        ReviewSummaryScreen(counts = SessionCounts(remembered = 1, forgot = 1), onDone = {})
    }
}

@Preview(name = "Review summary with zero ratings", widthDp = 360, heightDp = 640)
@Composable
private fun ZeroRatingReviewSummaryPreview() {
    FlashcardAppTheme {
        ReviewSummaryScreen(counts = SessionCounts(remembered = 0, forgot = 0), onDone = {})
    }
}
