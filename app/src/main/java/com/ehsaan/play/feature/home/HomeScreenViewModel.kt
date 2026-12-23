package com.ehsaan.play.feature.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ehsaan.play.core.model.Trending
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.data.repository.TrendingRepository
import com.ehsaan.play.data.repository.WatchlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContinueWatchingItem(
    val item: WatchlistItemEntity,
    val watchedEpisodes: Int,
    val totalEpisodes: Int,
    val seasonNumber: Int?,
    val seasonId: Long?
)

data class HomeUiState(
    val savedCount: Int = 0,
    val moviesCount: Int = 0,
    val tvCount: Int = 0,
    val inProgressCount: Int = 0,
    val watchedCount: Int = 0,
    val favoritesCount: Int = 0,
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val favorites: List<WatchlistItemEntity> = emptyList(),
    val recentlyAdded: List<WatchlistItemEntity> = emptyList(),
    val firstSeasonByShow: Map<Long, Pair<Int, Long>> = emptyMap()
)

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val trendingRepo: TrendingRepository,
    watchlistRepo: WatchlistRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        watchlistRepo.getWatchlist(),
        watchlistRepo.getAllSeasons()
    ) { items, seasons ->
        val seasonsByShow = seasons.groupBy { it.showId }
        val watchingItems = items
            .mapNotNull { item ->
                val showSeasons = seasonsByShow[item.id].orEmpty()
                val watchingSeason = showSeasons.firstOrNull { it.status == WatchStatus.WATCHING }
                val isWatching = item.status == WatchStatus.WATCHING || watchingSeason != null
                if (!isWatching) return@mapNotNull null

                val activeSeason = watchingSeason ?: showSeasons.firstOrNull()
                val watchedEps = activeSeason?.lastEpWatched ?: showSeasons.sumOf { it.lastEpWatched ?: 0 }
                val totalEps = (activeSeason?.episodeCount ?: showSeasons.sumOf { it.episodeCount }).coerceAtLeast(1)
                ContinueWatchingItem(
                    item = item,
                    watchedEpisodes = watchedEps,
                    totalEpisodes = totalEps,
                    seasonNumber = activeSeason?.seasonNumber,
                    seasonId = activeSeason?.seasonId
                )
            }

        val firstSeasonMap = seasonsByShow.mapNotNull { (showId, showSeasons) ->
            val s = showSeasons.firstOrNull { it.status == WatchStatus.WATCHING }
                ?: showSeasons.firstOrNull()
            s?.let { showId to (it.seasonNumber to it.seasonId) }
        }.toMap()

        HomeUiState(
            savedCount = items.size,
            moviesCount = items.count { it.mediaType == "movie" },
            tvCount = items.count { it.mediaType == "tv" },
            inProgressCount = items.count { it.status == WatchStatus.WATCHING },
            watchedCount = items.count { it.status == WatchStatus.FINISHED },
            favoritesCount = items.count { it.isFavorite },
            continueWatching = watchingItems,
            favorites = items.filter { it.isFavorite }.sortedByDescending { it.addedDate },
            recentlyAdded = items.sortedByDescending { it.addedDate }.take(10),
            firstSeasonByShow = firstSeasonMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    var trendingDay by mutableStateOf<List<Trending>>(emptyList())
        private set

    fun getTrending(mediaType: String, page: Int, trendingType: String) {
        if (trendingDay.isNotEmpty()) return

        viewModelScope.launch {
            val trending = try {
                trendingRepo.fetchTrending(mediaType, page, trendingType)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                return@launch
            }
            trendingDay = trending
        }
    }

    fun clearTrending(trendingType: String) {
        viewModelScope.launch {
            trendingRepo.clearTrending(trendingType)
        }
    }
}
