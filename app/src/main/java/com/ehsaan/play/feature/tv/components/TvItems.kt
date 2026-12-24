package com.ehsaan.play.feature.tv.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults.ScreenOffset
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.data.local.entity.SeasonEntity
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.feature.shared.media.components.WatchlistFilterBar
import com.ehsaan.play.feature.shared.media.components.WatchlistGridCard
import com.ehsaan.play.feature.shared.media.components.WatchlistSortOption
import com.ehsaan.play.feature.shared.media.components.applyWatchlistFilterAndSort
import com.ehsaan.play.feature.shared.media.components.tv.TvWatchlistRow

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TvItems(
    scrollBehavior: FloatingToolbarScrollBehavior,
    scrollBehaviorTopBar: TopAppBarScrollBehavior,
    navController: NavController,
    onLongActionTvSeasonRequest: (SeasonEntity?, WatchlistItemEntity) -> Unit,
    pinnedItems: List<WatchlistItemEntity>,
    normalItems: List<WatchlistItemEntity>,
    seasons: List<SeasonEntity>,
) {
    val seasonsByShow = remember(seasons) {
        seasons.groupBy { it.showId }
    }
    val useGridView = LocalAppPrefs.current.useGridView
    var filterQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf(WatchlistSortOption.RECENTLY_ADDED) }
    var statusFilter by remember { mutableStateOf(com.ehsaan.play.feature.shared.media.components.WatchlistStatusFilter.ALL) }
    var formatFilter by remember { mutableStateOf(com.ehsaan.play.feature.shared.media.components.WatchlistFormatFilter.ALL) }
    var selectedGenre by remember { mutableStateOf("All Genres") }
    val sortedPinned = applyWatchlistFilterAndSort(pinnedItems, filterQuery, sortOption, statusFilter, formatFilter, selectedGenre)
    val sortedNormal = applyWatchlistFilterAndSort(normalItems, filterQuery, sortOption, statusFilter, formatFilter, selectedGenre)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehaviorTopBar.nestedScrollConnection)
            .nestedScroll(scrollBehavior)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (useGridView) 16.dp else 2.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            WatchlistFilterBar(
                query = filterQuery,
                onQueryChange = { filterQuery = it },
                selectedSort = sortOption,
                onSortChange = { sortOption = it },
                selectedStatus = statusFilter,
                onStatusChange = { statusFilter = it },
                selectedFormat = formatFilter,
                onFormatChange = { formatFilter = it },
                selectedGenre = selectedGenre,
                onGenreChange = { selectedGenre = it }
            )
        }

        if (pinnedItems.isNotEmpty()) {
            item {
                Text(
                    text = "Pinned",
                    modifier = Modifier.padding(bottom = 5.dp, start = 3.dp),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (useGridView) {
                items(sortedPinned.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            val firstSeason = seasonsByShow[item.id]?.firstOrNull()
                            WatchlistGridCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (firstSeason != null) {
                                        navController.navigate(
                                            NavRoutes.tvDetail(item.id, firstSeason.seasonNumber, firstSeason.seasonId)
                                        )
                                    } else {
                                        onLongActionTvSeasonRequest(null, item)
                                    }
                                },
                                onLongClick = { onLongActionTvSeasonRequest(firstSeason, item) }
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                itemsIndexed(pinnedItems, key = { _, item -> item.id }) { index, item ->
                    val filteredSeasons = seasonsByShow[item.id].orEmpty()
                    TvWatchlistRow(
                        item,
                        index,
                        pinnedItems,
                        navController,
                        onLongActionTvSeasonRequest,
                        filteredSeasons,
                    )
                }
            }

            if (normalItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Other",
                        modifier = Modifier.padding(bottom = 5.dp, start = 3.dp, top = 16.dp),
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (useGridView) {
            items(sortedNormal.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        val firstSeason = seasonsByShow[item.id]?.firstOrNull()
                        WatchlistGridCard(
                            item = item,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (firstSeason != null) {
                                    navController.navigate(
                                        NavRoutes.tvDetail(item.id, firstSeason.seasonNumber, firstSeason.seasonId)
                                    )
                                } else {
                                    onLongActionTvSeasonRequest(null, item)
                                }
                            },
                            onLongClick = { onLongActionTvSeasonRequest(firstSeason, item) }
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            itemsIndexed(normalItems, key = { _, item -> item.id }) { index, item ->
                val filteredSeasons = seasonsByShow[item.id].orEmpty()
                TvWatchlistRow(
                    item,
                    index,
                    normalItems,
                    navController,
                    onLongActionTvSeasonRequest,
                    filteredSeasons,
                )
            }
        }

        item {
            Spacer(
                Modifier.height(
                    WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                            + ScreenOffset + 80.dp
                )
            )
        }
    }
}
