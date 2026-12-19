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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val savedCount: Int = 0,
    val inProgressCount: Int = 0,
    val watchedCount: Int = 0,
    val favoritesCount: Int = 0,
    val recentlyAdded: List<WatchlistItemEntity> = emptyList()
)

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val trendingRepo: TrendingRepository,
    watchlistRepo: WatchlistRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = watchlistRepo.getWatchlist()
        .map { items ->
            HomeUiState(
                savedCount = items.size,
                inProgressCount = items.count { it.status == WatchStatus.WATCHING },
                watchedCount = items.count { it.status == WatchStatus.FINISHED },
                favoritesCount = items.count { it.isFavorite },
                recentlyAdded = items.sortedByDescending { it.addedDate }.take(10)
            )
        }
        .stateIn(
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
