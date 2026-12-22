package com.ehsaan.play.feature.tv.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ehsaan.play.R
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.data.local.entity.SeasonEntity
import com.ehsaan.play.data.local.entity.TvEpisodeEntity
import com.ehsaan.play.feature.tv.detail.TvDetailsViewModel
import com.ehsaan.play.feature.tv.detail.ui.TvDetailsEpisodeInfoSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodesSection(
    episodes: List<TvEpisodeEntity>,
    viewModel: TvDetailsViewModel,
    season: SeasonEntity
) {
    var showSheet by remember { mutableStateOf(false) }
    var currentEp by remember { mutableStateOf<TvEpisodeEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val watchedCount = episodes.count { it.isWatched }
    val watchlistViewModel: com.ehsaan.play.feature.shared.WatchlistViewModel =
        androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()

    LaunchedEffect(season.status, episodes) {
        if (season.status == WatchStatus.FINISHED && episodes.all { !it.isWatched } && episodes.isNotEmpty()) {
            viewModel.markAllEpsWatched(season.seasonId, episodes.size)
        }
        if (season.lastEpWatched != null && season.lastEpWatched > 0 && episodes.all { !it.isWatched }) {
            viewModel.markEpWatchedFromCount(season.seasonId, season.lastEpWatched)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header row: Title, count pill, Mark All button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Episodes &\nSeasons",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = "S${season.seasonNumber} · ${episodes.size}\nEps",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.clickable {
                            if (episodes.isNotEmpty()) {
                                viewModel.markAllEpsWatched(season.seasonId, episodes.size)
                            }
                        }
                    ) {
                        Text(
                            text = if (watchedCount == episodes.size && episodes.isNotEmpty()) "ALL\nDONE" else "MARK\nALL",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Season chip
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Season ${season.seasonNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(16.dp))

            // 2-column episode grid
            val rows = episodes.chunked(2)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            EpisodePillItem(
                                episode = item,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (item.isWatched) {
                                        viewModel.markEpUnWatched(
                                            item.epId,
                                            season.seasonId,
                                            item.episode_number
                                        )
                                    } else {
                                        // Auto-start season as Watching if still pending/interrupted
                                        if (season.status != WatchStatus.WATCHING && season.status != WatchStatus.FINISHED) {
                                            watchlistViewModel.startSeason(season.seasonId)
                                        }
                                        // Auto-mark this episode and all previous episodes
                                        if (item.episode_number >= episodes.size) {
                                            viewModel.markAllEpsWatched(season.seasonId, episodes.size)
                                            viewModel.showRatingDialog()
                                        } else {
                                            viewModel.markEpWatchedFromCount(season.seasonId, item.episode_number)
                                        }
                                    }
                                }
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    TvDetailsEpisodeInfoSheet(
        show = showSheet,
        episode = currentEp,
        onDismiss = { showSheet = false },
        onConfirm = {
            currentEp?.let {
                if (season.status == WatchStatus.WANT_TO_WATCH || season.status == WatchStatus.FINISHED) {
                    SnackbarManager.show("Please mark the season as 'Watching' to track episodes")
                    return@let
                }
                if (it.isWatched) {
                    viewModel.markEpUnWatched(it.epId, season.seasonId, it.episode_number)
                } else {
                    viewModel.markEpWatched(it.epId, season.seasonId, it.episode_number)
                }
            }
        },
        sheetState = sheetState
    )
}

@Composable
private fun EpisodePillItem(
    episode: TvEpisodeEntity,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor = if (episode.isWatched) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
    }
    val contentColor = if (episode.isWatched) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .height(50.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (episode.isWatched) containerColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Ep. ${episode.episode_number}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
            if (episode.isWatched) {
                Symbol(
                    icon = R.drawable.check_24px,
                    color = contentColor,
                    size = 18.dp
                )
            }
        }
    }
}
