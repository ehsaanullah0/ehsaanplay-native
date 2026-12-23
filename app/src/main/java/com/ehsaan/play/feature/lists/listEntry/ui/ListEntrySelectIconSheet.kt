package com.ehsaan.play.feature.lists.listEntry.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ehsaan.play.core.model.MediaListsIcons
import com.ehsaan.play.core.ui.components.ActionBottomSheet
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.data.local.mapper.toIcon
import com.ehsaan.play.feature.lists.ListsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListEntrySelectIconSheet(
    viewModel: ListsViewModel,
    sheetState: SheetState,
) {

    val uiState = viewModel.uiState.value
    val icons = MediaListsIcons.entries.toList()

    if (uiState.isSelectListIconSheetOpen) {

        var selectedIcon by remember { mutableStateOf(uiState.listIcon) }

        ActionBottomSheet(
            sheetState = sheetState,
            onConfirm = {
                viewModel.updateListIcon(selectedIcon)
            },
            confirmBtnMaxWidth = true,
            onCancel = {
                viewModel.hideSelectListIconSheet()
            },
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Color selector row for custom list icon
                val colorOptions = listOf(
                    "#6750A4", "#0061A4", "#006E1C", "#B3261E", "#7D5260", "#E65100", "#00838F"
                )
                var selectedColorHex by remember {
                    mutableStateOf(
                        com.ehsaan.play.core.utils.PreferencesHelper.getString("last_list_icon_color")
                            ?: colorOptions.first()
                    )
                }
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colorOptions.forEach { hex ->
                        val c = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex))
                        androidx.compose.material3.Surface(
                            onClick = {
                                selectedColorHex = hex
                                com.ehsaan.play.core.utils.PreferencesHelper.setString("last_list_icon_color", hex)
                            },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            color = c,
                            modifier = Modifier.size(if (selectedColorHex == hex) 34.dp else 28.dp),
                            border = if (selectedColorHex == hex) {
                                androidx.compose.foundation.BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface)
                            } else null
                        ) {}
                    }
                }

                FlowRow(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    icons.forEach { icon ->
                        val iconResource = icon.toIcon()

                        FilledTonalIconToggleButton(
                            checked = icon == selectedIcon,
                            modifier = Modifier.size(48.dp),
                            shapes = IconButtonDefaults.toggleableShapes(),
                            onCheckedChange = {
                                selectedIcon = icon
                            }
                        ) {
                            Symbol(
                                iconResource,
                                color = if (icon == selectedIcon) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                    }
                }
            }
        }
    }
}