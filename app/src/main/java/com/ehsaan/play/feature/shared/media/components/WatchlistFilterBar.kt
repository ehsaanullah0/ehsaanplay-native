package com.ehsaan.play.feature.shared.media.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ehsaan.play.R
import com.ehsaan.play.core.model.WatchStatus
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.data.local.entity.WatchlistItemEntity

enum class WatchlistSortOption(val label: String) {
    RECENTLY_ADDED("Recently Added"),
    HIGHEST_RATED("Highest Rated"),
    LOWEST_RATED("Lowest Rated"),
    RELEASE_NEWEST("Release Date (Newest)"),
    RELEASE_OLDEST("Release Date (Oldest)"),
    TITLE_AZ("Title (A-Z)")
}

enum class WatchlistStatusFilter(val label: String) {
    ALL("All Library"),
    WATCHLIST("Watchlist"),
    WATCHED("Watched"),
    IN_PROGRESS("In Progress"),
    FAVORITES("Favorites")
}

enum class WatchlistFormatFilter(val label: String) {
    ALL("All Formats"),
    MOVIES("Movies Only"),
    TV("TV Series Only")
}

private val tmdbGenreMap = mapOf(
    "Action" to 28,
    "Adventure" to 12,
    "Animation" to 16,
    "Comedy" to 35,
    "Crime" to 80,
    "Documentary" to 99,
    "Drama" to 18,
    "Family" to 10751,
    "Fantasy" to 14,
    "History" to 36,
    "Horror" to 27,
    "Music" to 10402,
    "Mystery" to 9648,
    "Romance" to 10749,
    "Sci-Fi" to 878,
    "Thriller" to 53
)

fun applyWatchlistFilterAndSort(
    items: List<WatchlistItemEntity>,
    query: String,
    sortOption: WatchlistSortOption,
    statusFilter: WatchlistStatusFilter = WatchlistStatusFilter.ALL,
    formatFilter: WatchlistFormatFilter = WatchlistFormatFilter.ALL,
    selectedGenre: String = "All Genres"
): List<WatchlistItemEntity> {
    var filtered = items

    if (query.isNotBlank()) {
        filtered = filtered.filter { it.title.contains(query.trim(), ignoreCase = true) }
    }

    filtered = when (statusFilter) {
        WatchlistStatusFilter.ALL -> filtered
        WatchlistStatusFilter.WATCHLIST -> filtered.filter { it.status == WatchStatus.WANT_TO_WATCH }
        WatchlistStatusFilter.WATCHED -> filtered.filter { it.status == WatchStatus.FINISHED }
        WatchlistStatusFilter.IN_PROGRESS -> filtered.filter { it.status == WatchStatus.WATCHING }
        WatchlistStatusFilter.FAVORITES -> filtered.filter { it.isFavorite }
    }

    filtered = when (formatFilter) {
        WatchlistFormatFilter.ALL -> filtered
        WatchlistFormatFilter.MOVIES -> filtered.filter { it.mediaType == "movie" }
        WatchlistFormatFilter.TV -> filtered.filter { it.mediaType == "tv" }
    }

    if (selectedGenre != "All Genres") {
        val gid = tmdbGenreMap[selectedGenre]
        if (gid != null) {
            filtered = filtered.filter { it.genreIds?.contains(gid) == true }
        }
    }

    return when (sortOption) {
        WatchlistSortOption.RECENTLY_ADDED -> filtered.sortedByDescending { it.addedDate }
        WatchlistSortOption.HIGHEST_RATED -> filtered.sortedByDescending { it.avgRating ?: 0.0 }
        WatchlistSortOption.LOWEST_RATED -> filtered.sortedBy { it.avgRating ?: 0.0 }
        WatchlistSortOption.RELEASE_NEWEST -> filtered.sortedByDescending { it.releaseDate ?: "" }
        WatchlistSortOption.RELEASE_OLDEST -> filtered.sortedBy { it.releaseDate ?: "9999" }
        WatchlistSortOption.TITLE_AZ -> filtered.sortedBy { it.title.lowercase() }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WatchlistFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedSort: WatchlistSortOption,
    onSortChange: (WatchlistSortOption) -> Unit,
    selectedStatus: WatchlistStatusFilter = WatchlistStatusFilter.ALL,
    onStatusChange: (WatchlistStatusFilter) -> Unit = {},
    selectedFormat: WatchlistFormatFilter = WatchlistFormatFilter.ALL,
    onFormatChange: (WatchlistFormatFilter) -> Unit = {},
    selectedGenre: String = "All Genres",
    onGenreChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Symbol(
                    icon = R.drawable.search_24px,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    size = 18.dp
                )
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text(
                                text = "Filter by title...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }

        Surface(
            modifier = Modifier
                .height(44.dp)
                .clickable { showSheet = true },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.tertiaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Symbol(
                    icon = R.drawable.lists_24px,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    size = 18.dp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Filter & Sort",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }

    if (showSheet) {
        var draftSort by remember(selectedSort) { mutableStateOf(selectedSort) }
        var draftStatus by remember(selectedStatus) { mutableStateOf(selectedStatus) }
        var draftFormat by remember(selectedFormat) { mutableStateOf(selectedFormat) }
        var draftGenre by remember(selectedGenre) { mutableStateOf(selectedGenre) }

        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Filter & Sort",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Customise your shelf view",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { showSheet = false },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Symbol(
                            icon = R.drawable.close_24px,
                            color = MaterialTheme.colorScheme.onSurface,
                            size = 18.dp
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // STATUS
                FilterSectionHeader("STATUS")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WatchlistStatusFilter.entries.forEach { st ->
                        FilterChipPill(st.label, draftStatus == st) { draftStatus = st }
                    }
                }

                // FORMAT
                FilterSectionHeader("FORMAT")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WatchlistFormatFilter.entries.forEach { fmt ->
                        FilterChipPill(fmt.label, draftFormat == fmt) { draftFormat = fmt }
                    }
                }

                // SORT BY
                FilterSectionHeader("SORT BY")
                WatchlistSortOption.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { opt ->
                            val isSelected = draftSort == opt
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { draftSort = opt },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                // GENRE
                FilterSectionHeader("GENRE")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All Genres") + tmdbGenreMap.keys).forEach { genre ->
                        FilterChipPill(genre, draftGenre == genre) { draftGenre = genre }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Split-pill action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = {
                            draftSort = WatchlistSortOption.RECENTLY_ADDED
                            draftStatus = WatchlistStatusFilter.ALL
                            draftFormat = WatchlistFormatFilter.ALL
                            draftGenre = "All Genres"
                            onQueryChange("")
                        },
                        shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier
                            .weight(0.42f)
                            .height(52.dp)
                    ) {
                        Text("Reset Filters")
                    }
                    Button(
                        onClick = {
                            onSortChange(draftSort)
                            onStatusChange(draftStatus)
                            onFormatChange(draftFormat)
                            onGenreChange(draftGenre)
                            showSheet = false
                        },
                        shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 28.dp, bottomEnd = 28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(0.58f)
                            .height(52.dp)
                    ) {
                        Text("Apply Filters")
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}
