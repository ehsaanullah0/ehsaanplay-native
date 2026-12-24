package com.ehsaan.play.feature.movie.detail

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import com.ehsaan.play.core.utils.PreferencesHelper
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.LoadingIndicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.ui.components.media.MediaStatusSection
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.data.local.entity.MovieBundle
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.feature.movie.detail.components.MovieHeroHeader
import com.ehsaan.play.feature.shared.WatchlistViewModel
import com.ehsaan.play.feature.shared.media.components.CastMovieSection
import com.ehsaan.play.feature.shared.media.components.NotesSection
import com.ehsaan.play.feature.shared.media.components.OverviewSection

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MovieDetailsContent(
    movieItem: MovieBundle,
    watchlistItem: WatchlistItemEntity?,
    navController: NavController,
    scrollBehavior: FloatingToolbarScrollBehavior,
    viewModel: MovieDetailsViewModel,
    watchlistViewModel: WatchlistViewModel
) {
    val isFinished = watchlistItem?.status == WatchStatus.FINISHED
    val cachedHrs = movieItem.cachedAt / 1000 / 60 / 60
    val currentHrs = System.currentTimeMillis() / 1000 / 60 / 60

    val refreshUnlocked = currentHrs.minus(cachedHrs) > 24

    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()


    PullToRefreshBox(
        isRefreshing = isRefreshing,
        state = pullToRefreshState,
        onRefresh = {
            isRefreshing = true

            if (refreshUnlocked) {
                SnackbarManager.show("Fetching...")
                viewModel.load(
                    movieItem.id,
                    forceFetch = true,
                    onError = {
                        SnackbarManager.show("Failed to fetch movie data")
                    })
                isRefreshing = false
            } else {
                SnackbarManager.show("Data is already up to date")
                isRefreshing = false
            }
        },
        indicator = {
            LoadingIndicator(
                pullToRefreshState,
                isRefreshing,
                modifier = Modifier
                    .zIndex(99999f)
                    .align(Alignment.TopCenter)
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior)
    ) {
        LazyColumn(
            modifier = Modifier
                .nestedScroll(scrollBehavior)
                .imePadding()
        )
        {

            item {
                if (watchlistItem != null) {
                    MovieHeroHeader(
                        movieItem,
                        watchlistItem,
                        navController,
                        isFinished,
                        watchlistItem.userRating,
                        onUpdateRating = { newRating ->
                            watchlistViewModel.setUserRating(watchlistItem.id, newRating)
                            SnackbarManager.show("User rating updated")
                        }
                    )
                    MediaStatusSection(
                        status = watchlistItem.status,
                        onClick = { viewModel.showWatchProviderSheet(movieItem.watchProviders?.results["US"]) })
                    val prefKey = "movie_progress_${watchlistItem.id}"
                    var progressPct by remember(watchlistItem.id, isFinished) {
                        val saved = PreferencesHelper.getString(prefKey)?.toFloatOrNull()
                        mutableStateOf(if (isFinished) 100f else (saved ?: 0f))
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Watch progress",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${progressPct.toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = progressPct,
                                onValueChange = { value ->
                                    progressPct = value
                                    PreferencesHelper.setString(prefKey, value.toInt().toString())
                                },
                                onValueChangeFinished = {
                                    when {
                                        progressPct >= 99.5f -> {
                                            progressPct = 100f
                                            PreferencesHelper.setString(prefKey, "100")
                                            if (!isFinished) {
                                                viewModel.showRatingDialog()
                                            }
                                        }
                                        progressPct <= 0.5f -> {
                                            progressPct = 0f
                                            PreferencesHelper.setString(prefKey, "0")
                                            if (watchlistItem.status != WatchStatus.WANT_TO_WATCH) {
                                                watchlistViewModel.reset(watchlistItem.id)
                                            }
                                        }
                                        else -> {
                                            if (watchlistItem.status != WatchStatus.WATCHING) {
                                                watchlistViewModel.start(watchlistItem.id)
                                            }
                                        }
                                    }
                                },
                                valueRange = 0f..100f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    OverviewSection(movieItem.overview)
                    com.ehsaan.play.core.ui.components.media.TitleProductionDetailsCard(
                        rows = listOf(
                            "Runtime" to (movieItem.runtime?.takeIf { it > 0 }?.let { "${it} min" } ?: ""),
                            "Release Date" to (watchlistItem.releaseDate ?: ""),
                            "Starring" to (movieItem.credits.cast.take(3).joinToString(", ") { it.name }),
                            "Rating" to (watchlistItem.avgRating?.takeIf { it > 0.0 }?.let { String.format(java.util.Locale.US, "★ %.1f", it) } ?: ""),
                            "Status" to watchlistItem.status.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }
                        )
                    )
                    NotesSection(
                        watchlistItem.notes.isNullOrBlank(),
                        { viewModel.showNoteDialog(watchlistItem.notes ?: "") },
                        watchlistItem.notes ?: ""
                    )
                    CastMovieSection(movieItem, onCastClick = { personId ->
                        navController.navigate(
                            NavRoutes.personScreen(personId)
                        )
                    })
                    Spacer(modifier = Modifier.height(56.dp))
                }
            }
        }
    }

}