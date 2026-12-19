package com.ehsaan.play.feature.tv.detail.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import com.ehsaan.play.core.ui.components.ActionBottomSheet
import com.ehsaan.play.data.local.entity.TvEpisodeEntity
import com.ehsaan.play.feature.tv.detail.components.EpisodeInfoSheetContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvDetailsEpisodeInfoSheet(
    episode: TvEpisodeEntity?,
    show: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    sheetState: SheetState
) {

    if (show && episode != null)
        ActionBottomSheet(
            sheetState = sheetState,
            onCancel = { onDismiss() },
            onConfirm = { onConfirm() },
            confirmBtnMaxWidth = true,
            confirmText = if (episode.isWatched) "Mark as unwatched" else "Mark as watched"
        ) {
            EpisodeInfoSheetContent(episode)
        }
}