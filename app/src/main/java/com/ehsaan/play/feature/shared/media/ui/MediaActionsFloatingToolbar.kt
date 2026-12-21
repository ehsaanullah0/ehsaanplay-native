package com.ehsaan.play.feature.shared.media.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarDefaults.ScreenOffset
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ehsaan.play.R
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.components.TextAlertDialog
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.core.ui.theme.ShapeRadius
import com.ehsaan.play.feature.shared.media.ui.watchstatus.buttonIcon
import com.ehsaan.play.feature.shared.media.ui.watchstatus.actionLabel
import com.ehsaan.play.feature.shared.media.ui.watchstatus.confirmAction
import com.ehsaan.play.feature.shared.media.ui.watchstatus.dialogMessage


private data class MenuItemOptionList(
    val title: String,
    val leading: Int,
    val action: () -> Unit,
    val isInterruptOption: Boolean = false
)

private data class UiState(
    val showDialog: Boolean = false,
    val expanded: Boolean = false
)


@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun MediaActionsFloatingToolbar(
    scrollBehavior: FloatingToolbarScrollBehavior,
    itemStatus: WatchStatus,
    actions: FloatingToolbarMediaActionsParams,
    isPinned: Boolean = false,
    isTv: Boolean = false,
    mediaId: Long = -1L,
) {

    val systemInsets = WindowInsets.systemBars.asPaddingValues()
    val context = androidx.compose.ui.platform.LocalContext.current
    val listsViewModel: com.ehsaan.play.feature.lists.ListsViewModel =
        androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
    val customListsState by listsViewModel.customLists.collectAsState()
    var showListPopup by remember { mutableStateOf(false) }
    val menuItemContentColor = MaterialTheme.colorScheme.onTertiaryContainer
    val menuItemContentTextStyle = MaterialTheme.typography.labelLarge
    var uiState by remember { mutableStateOf(UiState()) }

    val menuItemOptionList = listOf(
        MenuItemOptionList(
            "Interrupt",
            R.drawable.pause_24px,
            { actions.interruptWatching() }, isInterruptOption = true
        ),
        MenuItemOptionList(
            if (isPinned) "Unpin" else "Pin",
            R.drawable.keep_24px,
            {
                actions.togglePin()
                SnackbarManager.show(if (!isPinned) "Media pinned" else "Media unpinned")
            }),
        MenuItemOptionList(
            "List",
            R.drawable.lists_24px,
            {
                showListPopup = true
            }),
        MenuItemOptionList(
            "Share",
            R.drawable.share_24px,
            {
                val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        android.content.Intent.EXTRA_TEXT,
                        "Check this out on Ehsaanplay!"
                    )
                }
                context.startActivity(
                    android.content.Intent.createChooser(shareIntent, "Share via Ehsaanplay")
                )
            }),
        MenuItemOptionList(
            "Delete",
            R.drawable.delete_24px,
            { actions.delete() })
    )

    Box(
        Modifier
            .fillMaxWidth(),
    ) {
        HorizontalFloatingToolbar(
            expandedShadowElevation = 1.dp,
            scrollBehavior = scrollBehavior,
            modifier = Modifier
                .padding(
                    top = ScreenOffset,
                    bottom = systemInsets.calculateBottomPadding()
                            + ScreenOffset
                )
                .align(Alignment.BottomCenter)
                .zIndex(1f),
            colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
            expanded = true,
            content = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StatusMainActionBtn(
                        onClick = {
                            when (itemStatus) {
                                WatchStatus.WATCHING -> actions.finishWatching()
                                WatchStatus.WANT_TO_WATCH,
                                WatchStatus.INTERRUPTED -> actions.startWatching()
                                else -> uiState = uiState.copy(showDialog = true)
                            }
                        },
                        itemStatus = itemStatus
                    )
                    Box {
                        FilledIconButton(
                            modifier = Modifier.size(48.dp),
                            onClick = { uiState = uiState.copy(expanded = true) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                        ) {
                            Symbol(
                                R.drawable.more_vert_24px,
                                color = MaterialTheme.colorScheme.primaryContainer
                            )
                        }

                        DropdownMenu(
                            expanded = showListPopup,
                            onDismissRequest = { showListPopup = false },
                            offset = androidx.compose.ui.unit.DpOffset(x = (-140).dp, y = 0.dp),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(ShapeRadius.Large)
                        ) {
                            if (customListsState.isEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "No custom lists yet",
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            style = menuItemContentTextStyle
                                        )
                                    },
                                    onClick = { showListPopup = false }
                                )
                            } else {
                                customListsState.forEach { listItem ->
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Symbol(
                                                R.drawable.folder_24px,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        },
                                        text = {
                                            Text(
                                                listItem.name,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                style = menuItemContentTextStyle
                                            )
                                        },
                                        onClick = {
                                            showListPopup = false
                                            if (mediaId != -1L) {
                                                listsViewModel.addMediaToList(listItem.id, mediaId)
                                                SnackbarManager.show("Added to ${listItem.name}")
                                            } else {
                                                SnackbarManager.show("Selected list: ${listItem.name}")
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = uiState.expanded,
                            onDismissRequest = { uiState = uiState.copy(expanded = false) },
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(ShapeRadius.Large)
                        ) {
                            menuItemOptionList.forEach { option ->

                                if (option.isInterruptOption && itemStatus != WatchStatus.WATCHING) {
                                    return@forEach
                                }

                                DropdownMenuItem(
                                    modifier = Modifier.widthIn(min = if (option.isInterruptOption) 130.dp else 112.dp),
                                    leadingIcon = {
                                        Symbol(option.leading, color = menuItemContentColor)
                                    },
                                    text = {
                                        Text(
                                            option.title,
                                            color = menuItemContentColor,
                                            style = menuItemContentTextStyle
                                        )
                                    },
                                    onClick = {
                                        uiState = uiState.copy(expanded = false)
                                        option.action()
                                    }
                                )
                            }
                        }
                    }

                }
            },
        )
    }


    TextAlertDialog(
        show = uiState.showDialog,
        title = "Watch status",
        message = itemStatus.dialogMessage(isTv = isTv),
        confirmText = "Confirm",
        onConfirm = {
            itemStatus.confirmAction(
                start = { actions.startWatching() },
                reset = { actions.resetWatching() },
                finish = { actions.finishWatching() }
            )
        },
        onDismiss = {
            uiState = uiState.copy(showDialog = false)
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusMainActionBtn(onClick: () -> Unit, itemStatus: WatchStatus) {
    Button(
        modifier = Modifier
            .height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        onClick = {
            onClick()
        },
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
    ) {
        Symbol(
            itemStatus.buttonIcon,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(48.dp)))
        Text(
            itemStatus.actionLabel,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

