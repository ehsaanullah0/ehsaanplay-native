package com.ehsaan.play.feature.search.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import com.ehsaan.play.core.ui.components.ActionBottomSheet
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.feature.search.SearchViewModel
import com.ehsaan.play.feature.search.components.SearchItemInfoSheetContent
import com.ehsaan.play.feature.shared.WatchlistViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchItemInfoBottomSheet(
    viewModel: SearchViewModel,
    watchlistViewModel: WatchlistViewModel,
    sheetState: SheetState,
    show: Boolean,
    navController: NavController
) {

    val item = viewModel.uiState.value.selectedItem
    val tvDetailsList = viewModel.uiState.value.selectedSeasonList
    val scope = rememberCoroutineScope()
    val disabled = (item?.mediaType != "movie" && tvDetailsList.isNullOrEmpty())

    if (show && item != null)
        ActionBottomSheet(
            sheetState = sheetState,
            onCancel = {
                viewModel.hideSheet()
            },
            confirmText = "Add to watchlist",
            confirmBtnMaxWidth = true,
            isConfirmDisabled = disabled,
            onConfirm = {
                scope.launch {
                    viewModel.addToWatchlist(item, tvDetailsList, watchlistViewModel)
                    SnackbarManager.show("Added to watchlist")
                }
            }
        ) {
            SearchItemInfoSheetContent(
                item = item,
                seasonLoading = viewModel.seasonLoading,
                seasonData = viewModel.seasonData,
                onSelectedSeason = { seasons ->
                    viewModel.updateSelectedSeasonList(seasons)
                },
                watchlistViewModel
            )
        }
}