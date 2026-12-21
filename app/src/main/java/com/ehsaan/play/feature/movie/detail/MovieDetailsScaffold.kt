package com.ehsaan.play.feature.movie.detail

import android.annotation.SuppressLint
import android.widget.Space
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.ui.components.LoadingScreenPlaceholder
import com.ehsaan.play.feature.movie.detail.ui.MovieDetailsConfirmationDialog
import com.ehsaan.play.feature.movie.detail.ui.MovieDetailsNoteDialog
import com.ehsaan.play.feature.movie.detail.ui.MovieDetailsRatingDialog
import com.ehsaan.play.feature.movie.detail.ui.MovieWatchProviderSheet
import com.ehsaan.play.feature.shared.WatchlistViewModel
import com.ehsaan.play.feature.shared.media.ui.FloatingToolbarMediaActionsParams
import com.ehsaan.play.feature.shared.media.ui.MediaActionsFloatingToolbar
import com.ehsaan.play.feature.tv.detail.ui.TvWatchProviderSheet

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MovieDetailsScaffold(
    id: Long,
    scrollBehavior: FloatingToolbarScrollBehavior,
    viewModel: MovieDetailsViewModel,
    watchlistViewModel: WatchlistViewModel,
    navController: NavController
) {

    val watchlistFlow = remember(id) { watchlistViewModel.item(id) }
    val watchlistItem by watchlistFlow.collectAsStateWithLifecycle()

    val movieItem = viewModel.state

    val loading = viewModel.loading
    val isMoviePinned = watchlistItem?.isPinned == true

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (loading || movieItem == null) {
        LoadingScreenPlaceholder()
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        bottomBar = {
            MediaActionsFloatingToolbar(
                scrollBehavior,
                watchlistItem?.status ?: WatchStatus.WATCHING,
                actions = FloatingToolbarMediaActionsParams(
                    startWatching = { watchlistViewModel.start(id) },
                    resetWatching = { watchlistViewModel.reset(id) },
                    finishWatching = { viewModel.showRatingDialog() },
                    interruptWatching = { watchlistViewModel.interrupt(id) },
                    delete = { viewModel.showConfirmationDialog() },
                    togglePin = { watchlistViewModel.setPinned(id, !isMoviePinned) }
                ),
                isPinned = isMoviePinned,
                mediaId = id
            )
        },

        ) { _ ->
        MovieDetailsContent(
            movieItem,
            watchlistItem,
            navController,
            scrollBehavior,
            viewModel,
            watchlistViewModel,
        )
    }


    MovieDetailsNoteDialog(viewModel, watchlistViewModel, watchlistItem)
    MovieDetailsRatingDialog(viewModel, watchlistViewModel, watchlistItem)
    MovieDetailsConfirmationDialog(viewModel, watchlistViewModel, watchlistItem, navController)
    MovieWatchProviderSheet(
        sheetState,
        onDismiss = { viewModel.hideWatchProviderSheet() },
        viewModel
    )
}