package com.ehsaan.play.feature.lists.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.components.EmptyContainerPlaceholder
import com.ehsaan.play.core.ui.components.Gap
import com.ehsaan.play.core.ui.components.media.MediaSectionCard
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.data.local.entity.SeasonEntity
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.feature.shared.media.components.MovieWatchlistRow
import com.ehsaan.play.feature.shared.media.components.WatchlistGridCard
import com.ehsaan.play.feature.shared.media.components.tv.TvWatchlistRow

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewListContent(
    movies: List<WatchlistItemEntity>,
    tv: List<WatchlistItemEntity>,
    seasonItems: List<SeasonEntity>,
    navController: NavController,
    description: String,
    toolBarScrollBehavior: FloatingToolbarScrollBehavior,
    selectedTab: Int
) {
    val useGridView = LocalAppPrefs.current.useGridView
    val seasonsByShow = remember(seasonItems) {
        seasonItems.groupBy { it.showId }
    }

    if ((selectedTab == 0 && movies.isEmpty()) || (selectedTab == 1 && tv.isEmpty())) {
        EmptyContainerPlaceholder(
            text = if (selectedTab == 0) "No movies found" else "No series found",
            description = "Add ${if (selectedTab == 0) "movies" else "series"} to this list to get started",
            icon = R.drawable.lists_24px
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .nestedScroll(toolBarScrollBehavior),
        verticalArrangement = Arrangement.spacedBy(if (useGridView) 16.dp else 2.dp)
    ) {
        item {
            if (description.isNotBlank()) {
                MediaSectionCard(
                    title = "Description",
                    titleIcon = R.drawable.description_24px,
                    noPadding = true
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        text = description,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Gap(12.dp)
            }
        }

        if (selectedTab == 0) {
            if (useGridView) {
                items(movies.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { mov ->
                            WatchlistGridCard(
                                item = mov,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(NavRoutes.movieDetail(mov.id)) },
                                onLongClick = {}
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                itemsIndexed(movies, key = ({ _, movie -> movie.id })) { index, mov ->
                    MovieWatchlistRow(
                        mov,
                        index,
                        movies,
                        navController,
                        onLongActionMovieRequest = {}
                    )
                    Gap(2.dp)
                }
            }
        }

        if (selectedTab == 1) {
            if (useGridView) {
                items(tv.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { tvItem ->
                            val firstSeason = seasonsByShow[tvItem.id]?.firstOrNull()
                            WatchlistGridCard(
                                item = tvItem,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (firstSeason != null) {
                                        navController.navigate(
                                            NavRoutes.tvDetail(tvItem.id, firstSeason.seasonNumber, firstSeason.seasonId)
                                        )
                                    }
                                },
                                onLongClick = {}
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                itemsIndexed(tv, key = ({ _, tv -> tv.id })) { index, tvItem ->
                    val filteredSeasons = seasonsByShow[tvItem.id].orEmpty()
                    TvWatchlistRow(
                        tvItem,
                        index,
                        tv,
                        navController,
                        onLongActionTvSeasonRequest = { _, _ -> },
                        seasons = filteredSeasons
                    )
                    Gap(2.dp)
                }
            }
        }

        item {
            Spacer(
                Modifier.height(
                    WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 80.dp
                )
            )
        }
    }
}
