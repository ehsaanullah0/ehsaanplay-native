package com.ehsaan.play.feature.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ehsaan.play.R
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.components.AvatarIcon
import com.ehsaan.play.core.ui.components.AvatarMonogram
import com.ehsaan.play.core.ui.components.listItemShape
import com.ehsaan.play.core.ui.components.media.PosterBox
import com.ehsaan.play.data.local.entity.CustomListEntity
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.data.local.mapper.toIcon
import com.ehsaan.play.feature.shared.media.components.MediaListsRow

@Composable
fun ListsScreenContent(
    customLists: List<CustomListEntity>,
    onClick: (Long) -> Unit,
    watchlistItems: List<WatchlistItemEntity>
) {
    val useListGridView = LocalAppPrefs.current.useListGridView
    val interruptedItems = watchlistItems.filter { it.status == WatchStatus.INTERRUPTED }
    val unPinnedLists = customLists.filter { !it.isPinned }
    val pinnedLists = customLists.filter { it.isPinned }

    LazyColumn(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (useListGridView) 12.dp else 4.dp)
    ) {
        // Pre-built default list for Interrupted titles
        item {
            val colorScheme = MaterialTheme.colorScheme
            MediaListsRow(
                headline = "Interrupted",
                description = "${interruptedItems.size} paused title${if (interruptedItems.size == 1) "" else "s"}",
                shapes = RoundedCornerShape(22.dp),
                onClick = {},
                leading = {
                    AvatarIcon(
                        R.drawable.pause_24px,
                        containerColor = colorScheme.errorContainer,
                        contentColor = colorScheme.onErrorContainer,
                    )
                },
                media = {
                    if (interruptedItems.isNotEmpty()) {
                        Row(modifier = Modifier.padding(top = 8.dp)) {
                            interruptedItems.take(4).forEachIndexed { idx, mediaItem ->
                                Box(modifier = Modifier.offset(x = (-12).dp * idx)) {
                                    PosterBox(
                                        posterUrl = "https://image.tmdb.org/t/p/w154${mediaItem.posterPath}",
                                        apiPath = mediaItem.posterPath,
                                        width = 40.dp,
                                        height = 40.dp,
                                        circular = true
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "No interrupted titles",
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
        }

        if (useListGridView) {
            items(customLists.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        val filtered = watchlistItems.filter { item.ids.contains(it.id) }
                        ListGridCard(
                            item = item,
                            count = filtered.size,
                            modifier = Modifier.weight(1f),
                            onClick = { onClick(item.id) }
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            if (pinnedLists.isNotEmpty()) {
                item {
                    Text(
                        text = "Pinned",
                        modifier = Modifier.padding(bottom = 5.dp, start = 3.dp),
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                itemsIndexed(
                    pinnedLists,
                    key = { _, item -> item.id }
                ) { index, item ->
                    val watchlistItemsFiltered = watchlistItems.filter { item.ids.contains(it.id) }
                    ListItemRow(watchlistItemsFiltered, pinnedLists, index, item, onClick)
                }
            }

            if (unPinnedLists.isNotEmpty() && pinnedLists.isNotEmpty()) {
                item {
                    Text(
                        text = "Other",
                        modifier = Modifier.padding(bottom = 5.dp, start = 3.dp, top = 20.dp),
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            itemsIndexed(
                unPinnedLists,
                key = { _, item -> item.id }
            ) { index, item ->
                val watchlistItemsFiltered = watchlistItems.filter { item.ids.contains(it.id) }
                ListItemRow(watchlistItemsFiltered, unPinnedLists, index, item, onClick)
            }
        }
    }
}

@Composable
private fun ListGridCard(
    item: CustomListEntity,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surfaceContainerHigh,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AvatarIcon(
                item.icon?.toIcon() ?: R.drawable.folder_24px,
                containerColor = colorScheme.tertiaryContainer,
                contentColor = colorScheme.onTertiaryContainer,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$count title${if (count == 1) "" else "s"}",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ListItemRow(
    watchlistItemsFiltered: List<WatchlistItemEntity>,
    customLists: List<CustomListEntity>,
    index: Int,
    item: CustomListEntity,
    onClick: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isOnly = customLists.singleOrNull() == item
    val isFirst = index == 0
    val isLast = index == customLists.lastIndex
    val shape = listItemShape(isOnly, isFirst, isLast)

    MediaListsRow(
        headline = item.name,
        description = item.description,
        shapes = shape,
        onClick = { onClick(item.id) },
        leading = {
            Box(modifier = Modifier.padding(top = 0.dp)) {
                AvatarIcon(
                    item.icon?.toIcon() ?: R.drawable.folder_24px,
                    containerColor = colorScheme.tertiaryContainer,
                    contentColor = colorScheme.onTertiaryContainer,
                )
            }
        },
        media = {
            if (watchlistItemsFiltered.isNotEmpty()) {
                Row(modifier = Modifier.padding(top = 8.dp)) {
                    watchlistItemsFiltered.take(4).forEachIndexed { itemIndex, mediaItem ->
                        Box(modifier = Modifier.offset(x = (-12).dp * itemIndex)) {
                            PosterBox(
                                posterUrl = "https://image.tmdb.org/t/p/w154${mediaItem.posterPath}",
                                apiPath = mediaItem.posterPath,
                                width = 40.dp,
                                height = 40.dp,
                                circular = true
                            )
                        }
                    }

                    if (watchlistItemsFiltered.size > 4) {
                        Box(modifier = Modifier.offset(x = (-12).dp * 4)) {
                            AvatarMonogram(
                                "${watchlistItemsFiltered.size}+",
                                containerColor = colorScheme.surfaceContainer,
                                contentColor = colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                Text(
                    "No movies found",
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
