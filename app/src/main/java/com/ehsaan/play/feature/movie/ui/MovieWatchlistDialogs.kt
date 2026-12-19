package com.ehsaan.play.feature.movie.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.feature.movie.MovieHomeViewModel
import com.ehsaan.play.feature.shared.WatchlistViewModel
import com.ehsaan.play.feature.shared.media.components.MediaConfirmationDialogContent
import com.ehsaan.play.feature.shared.media.components.MediaRatingDialogContent
import com.ehsaan.play.feature.shared.media.ui.watchstatus.confirmAction


@Composable
fun MovieWatchlistConfirmationDialog(
    watchlistViewModel: WatchlistViewModel,
    movieHomeViewModel: MovieHomeViewModel,
    watchlistItem: WatchlistItemEntity?,
) {
    val uiState = movieHomeViewModel.uiState.value

    watchlistItem?.let { item ->
        MediaConfirmationDialogContent(
            uiState.showConfirmationDialog,
            movieHomeViewModel::hideConfirmationDialog,
            onConfirm = {
                watchlistViewModel.delete(item.id)
                SnackbarManager.show("Movie deleted ${item.title}")
            }
        )
    }
}

@Composable
fun MovieWatchlistRatingDialog(
    watchlistViewModel: WatchlistViewModel,
    movieHomeViewModel: MovieHomeViewModel,
    watchlistItem: WatchlistItemEntity?,
) {
    val uiState = movieHomeViewModel.uiState.value

    watchlistItem?.let { item ->
        MediaRatingDialogContent(
            uiState.showRatingDialog,
            movieHomeViewModel::hideRatingDialog,
            isUpdateRating = uiState.isUpdateRating,
            originalRating = uiState.originalRating,
            onConfirm = { rating ->
                watchlistViewModel.setUserRating(item.id, rating)
                watchlistViewModel.finish(item.id)
                if (uiState.isUpdateRating) SnackbarManager.show("User rating updated")
            }
        )
    }
}


@Composable
fun MovieStatusWatchlistConfirmationDialog(
    watchlistViewModel: WatchlistViewModel,
    movieHomeViewModel: MovieHomeViewModel,
    watchlistItem: WatchlistItemEntity?,
) {
    val uiState = movieHomeViewModel.uiState.value

    watchlistItem?.let { item ->
        MediaConfirmationDialogContent(
            uiState.showStatusConfirmationDialog,
            movieHomeViewModel::hideStatusConfirmationDialog,
            status = item.status,
            onConfirm = {
                item.status.confirmAction(
                    start = {
                        watchlistViewModel.start(item.id)
                    },
                    finish = {
                    },
                    reset = {
                        watchlistViewModel.reset(item.id)
                    }
                )
            }
        )
    }
}