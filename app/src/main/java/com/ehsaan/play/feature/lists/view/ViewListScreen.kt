package com.ehsaan.play.feature.lists.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection.Companion.Bottom
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.ui.components.ActionBottomSheet
import com.ehsaan.play.core.ui.components.AvatarIcon
import com.ehsaan.play.core.ui.components.Gap
import com.ehsaan.play.core.ui.components.LargeTopBarScaffold
import com.ehsaan.play.core.ui.components.LoadingScreenPlaceholder
import com.ehsaan.play.core.ui.components.NavigateUpBtn
import com.ehsaan.play.core.ui.components.SettingSection
import com.ehsaan.play.core.ui.components.SettingTile
import com.ehsaan.play.core.ui.components.SettingsTileIcon
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.components.TextAlertDialog
import com.ehsaan.play.core.ui.components.Tooltip
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.data.local.mapper.toIcon
import com.ehsaan.play.feature.lists.ListsViewModel
import com.ehsaan.play.feature.lists.view.components.ViewListFloatingToolbar
import com.ehsaan.play.feature.shared.WatchlistViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewListScreen(navController: NavController, id: Long) {

    val viewModel: ListsViewModel = hiltViewModel()
    val watchlistViewModel: WatchlistViewModel = hiltViewModel()

    val watchlistItems by watchlistViewModel.watchlist.collectAsStateWithLifecycle()
    val watchlistItemsLoading by watchlistViewModel.isLoading.collectAsStateWithLifecycle(
        initialValue = true
    )
    val customListsLoading by viewModel.isLoading.collectAsStateWithLifecycle(initialValue = true)
    val customLists by viewModel.customLists.collectAsStateWithLifecycle(initialValue = emptyList())

    val isInterruptedList = id == -999L
    val customListEntity = if (isInterruptedList) null else customLists.find { it.id == id }

    val movies = if (isInterruptedList) {
        watchlistItems.filter { it.mediaType == "movie" && it.status == com.ehsaan.play.core.model.WatchStatus.INTERRUPTED }
    } else {
        watchlistItems.filter { it.mediaType == "movie" && customListEntity?.ids?.contains(it.id) == true }
    }
    val tv = if (isInterruptedList) {
        watchlistItems.filter { it.mediaType == "tv" && it.status == com.ehsaan.play.core.model.WatchStatus.INTERRUPTED }
    } else {
        watchlistItems.filter { it.mediaType == "tv" && customListEntity?.ids?.contains(it.id) == true }
    }

    val isPinned = !(customListEntity?.isPinned ?: false)

    var isConfirmationDialogOpen by remember { mutableStateOf(false) }

    val seasonItems by watchlistViewModel.seasons.collectAsState()


    if (watchlistItemsLoading || customListsLoading) {
        LoadingScreenPlaceholder()
        return
    }

    var selectedTab by remember { mutableIntStateOf(if (movies.isEmpty()) 1 else 0) }
    val floatingToolbarScrollBehavior =
        FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = Bottom)


    LargeTopBarScaffold(
        title = if (isInterruptedList) "Interrupted" else (customListEntity?.name ?: "List"),
        navigationIcon = { NavigateUpBtn(navController) },
        actions = {
            AvatarIcon(
                if (isInterruptedList) R.drawable.pause_24px else (customListEntity?.icon?.toIcon() ?: R.drawable.folder_24px),
                if (isInterruptedList) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
                if (isInterruptedList) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
            )
            Gap(horizontal = 8.dp)
        },
        bottomBar = {
            ViewListFloatingToolbar(
                selectedTab,
                { selectedTab = it },
                floatingToolbarScrollBehavior,
                onAction = { action ->
                    when (action) {
                        "EDIT_ACTION" -> navController.navigate(NavRoutes.listEntryScreen(id))
                        "DELETE_ACTION" -> isConfirmationDialogOpen = true
                        "PIN_ACTION" -> {
                            viewModel.setPinned(id, isPinned)
                            SnackbarManager.show("${if (isPinned) "Pinned" else "Unpinned"} list")
                        }
                    }
                },
                !isPinned
            )
        }
    ) { pad ->

        Box(
            modifier = Modifier
                .padding(top = pad.calculateTopPadding())
                .fillMaxSize()
        ) {
            ViewListContent(
                movies,
                tv,
                seasonItems,
                navController,
                customListEntity?.description ?: "",
                floatingToolbarScrollBehavior,
                selectedTab
            )
        }
    }


    TextAlertDialog(
        show = isConfirmationDialogOpen,
        onConfirm = {
            SnackbarManager.show("Deleted ${customListEntity?.name ?: "list"}")
            viewModel.delete(id)
            navController.popBackStack()
        },
        onDismiss = { isConfirmationDialogOpen = false },
        title = "Delete ${customListEntity?.name ?: "list"}",
        message = "Are you sure you want to delete this list? This can’t be undone"
    )
}

