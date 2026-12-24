package com.ehsaan.play.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ehsaan.play.R
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.core.utils.PreferencesHelper
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.ehsaan.play.feature.shared.media.components.WatchlistGridCard

@OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)
@Composable
fun HomeScreen(
    navController: NavController,
    scrollBehavior: androidx.compose.material3.FloatingToolbarScrollBehavior? = null,
    scrollBehaviorTopBar: androidx.compose.material3.TopAppBarScrollBehavior? = null,
    viewModel: HomeScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var selectedTrending by remember { mutableStateOf<com.ehsaan.play.core.model.Trending?>(null) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var showContinueWatching by remember { mutableStateOf(PreferencesHelper.getBool("home_show_cw") ?: true) }
    var showRecentlyAdded by remember { mutableStateOf(PreferencesHelper.getBool("home_show_recent") ?: true) }
    var showTrending by remember { mutableStateOf(PreferencesHelper.getBool("home_show_trending") ?: true) }
    var showFavorites by remember { mutableStateOf(PreferencesHelper.getBool("home_show_favs") ?: true) }

    LaunchedEffect(Unit) {
        viewModel.getTrending("all", 1, "day")
    }

    if (selectedTrending != null) {
        val t = selectedTrending!!
        val tTitle = t.title ?: t.name ?: "Untitled"
        val tYear = (t.releaseDate ?: t.firstAirDate)?.take(4).orEmpty()
        val tType = if (t.mediaType == "tv") "Series" else "Movie"
        val tRating = t.avgRating?.takeIf { it > 0.0 }?.let {
            String.format(java.util.Locale.US, "%.1f", it)
        }
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { selectedTrending = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w342${t.posterPath}",
                            contentDescription = tTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (tYear.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = tYear,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (tRating != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Symbol(
                                            icon = R.drawable.star_24px,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            size = 13.dp
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = tRating,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                        ) {
                            Text(
                                text = tType,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                if (t.overview.isNotBlank()) {
                    Text(
                        text = t.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    androidx.compose.material3.Button(
                        onClick = { selectedTrending = null },
                        shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier.weight(0.4f).height(54.dp)
                    ) {
                        Text("Cancel")
                    }
                    androidx.compose.material3.Button(
                        onClick = {
                            selectedTrending = null
                            scope.launch(Dispatchers.IO) {
                                val db = com.ehsaan.play.data.local.WatchMasterDatabase.getInstance(ctx)
                                db.watchlistDao().insert(
                                    WatchlistItemEntity(
                                        id = t.id,
                                        mediaType = t.mediaType,
                                        title = tTitle,
                                        overview = t.overview,
                                        posterPath = t.posterPath,
                                        backdropPath = t.backdropPath,
                                        genreIds = t.genreIds,
                                        releaseDate = t.releaseDate ?: t.firstAirDate,
                                        addedDate = java.time.Instant.now(),
                                        avgRating = t.avgRating
                                    )
                                )
                                com.ehsaan.play.core.ui.snackbar.SnackbarManager.show("Added \"$tTitle\" to watchlist")
                            }
                        },
                        shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 28.dp, bottomEnd = 28.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.weight(0.6f).height(54.dp)
                    ) {
                        Text("Add to watchlist")
                    }
                }
            }
        }
    }

    if (showCustomizeDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCustomizeDialog = false },
            title = { Text("Customize home page") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeSectionToggleRow("Continue watching", showContinueWatching) {
                        showContinueWatching = it
                        PreferencesHelper.setBool("home_show_cw", it)
                    }
                    HomeSectionToggleRow("Recently added", showRecentlyAdded) {
                        showRecentlyAdded = it
                        PreferencesHelper.setBool("home_show_recent", it)
                    }
                    HomeSectionToggleRow("Trending now", showTrending) {
                        showTrending = it
                        PreferencesHelper.setBool("home_show_trending", it)
                    }
                    HomeSectionToggleRow("Personal favorites", showFavorites) {
                        showFavorites = it
                        PreferencesHelper.setBool("home_show_favs", it)
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showCustomizeDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (scrollBehaviorTopBar != null) Modifier.nestedScroll(scrollBehaviorTopBar.nestedScrollConnection)
                else Modifier
            )
            .then(
                if (scrollBehavior != null) Modifier.nestedScroll(scrollBehavior)
                else Modifier
            )
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Personal Library section matching screenshot
        Text(
            text = "PERSONAL LIBRARY",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 2.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Your Cinema\nShelf",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = MaterialTheme.typography.displaySmall.lineHeight
            )
            androidx.compose.material3.FilledTonalIconButton(
                onClick = { showCustomizeDialog = true },
                modifier = Modifier.size(44.dp)
            ) {
                Symbol(
                    icon = R.drawable.edit_24px,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    size = 20.dp
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val libraryCardBg = if (isDark) {
            lerp(MaterialTheme.colorScheme.primaryContainer, Color.Black, 0.22f)
        } else {
            MaterialTheme.colorScheme.primaryContainer
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = libraryCardBg
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    CinemaStatBlock(
                        label = "MOVIES",
                        count = uiState.moviesCount,
                        modifier = Modifier.weight(1f)
                    )
                    CinemaStatBlock(
                        label = "TV SERIES",
                        count = uiState.tvCount,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    CinemaStatBlock(
                        label = "WATCHED",
                        count = uiState.watchedCount,
                        modifier = Modifier.weight(1f)
                    )
                    CinemaStatBlock(
                        label = "WATCHLIST",
                        count = uiState.savedCount,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Continue Watching: horizontally scrollable, 2 stacked titles per column
        if (showContinueWatching && uiState.continueWatching.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Continue watching",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Pick up right where you left off",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            val columns = uiState.continueWatching.chunked(2)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(columns) { pair ->
                    Column(
                        modifier = Modifier.width(280.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { entry ->
                            ContinueWatchingCard(
                                entry = entry,
                                onClick = {
                                    if (entry.item.mediaType == "movie") {
                                        navController.navigate(NavRoutes.movieDetail(entry.item.id))
                                    } else if (entry.seasonNumber != null && entry.seasonId != null) {
                                        navController.navigate(
                                            NavRoutes.tvDetail(entry.item.id, entry.seasonNumber, entry.seasonId)
                                        )
                                    } else {
                                        navController.navigate(NavRoutes.search())
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showRecentlyAdded) {
            Spacer(modifier = Modifier.height(28.dp))

            // "Recently added" section
            Text(
                text = "Recently added",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your latest additions to Ehsaanplay",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.recentlyAdded.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No titles added yet. Tap search to add movies and TV shows.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(
                    items = uiState.recentlyAdded,
                    key = { "${it.mediaType}_${it.id}" }
                ) { item ->
                    RecentlyAddedCard(
                        item = item,
                        onClick = {
                            if (item.mediaType == "movie") {
                                navController.navigate(NavRoutes.movieDetail(item.id))
                            } else {
                                val seasonPair = uiState.firstSeasonByShow[item.id]
                                if (seasonPair != null) {
                                    navController.navigate(NavRoutes.tvDetail(item.id, seasonPair.first, seasonPair.second))
                                } else {
                                    navController.navigate(NavRoutes.movieDetail(item.id))
                                }
                            }
                        }
                    )
                }
            }
        }
        }

        // Trending Now section (below Recently added)
        if (showTrending && viewModel.trendingDay.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Trending now",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Popular movies and TV series today",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(
                    items = viewModel.trendingDay.take(15),
                    key = { "trend_${it.mediaType}_${it.id}" }
                ) { t ->
                    val tTitle = t.title ?: t.name ?: "Untitled"
                    val tType = if (t.mediaType == "tv") "TV show" else "Movie"
                    val tPoster = "https://image.tmdb.org/t/p/w342${t.posterPath}"
                    Card(
                        modifier = Modifier
                            .width(148.dp)
                            .clickable {
                                val seasonPair = uiState.firstSeasonByShow[t.id]
                                val inWatchlist = uiState.recentlyAdded.any { it.id == t.id } ||
                                    uiState.continueWatching.any { it.item.id == t.id } ||
                                    uiState.favorites.any { it.id == t.id } ||
                                    seasonPair != null
                                if (inWatchlist) {
                                    if (t.mediaType == "movie") {
                                        navController.navigate(NavRoutes.movieDetail(t.id))
                                    } else if (seasonPair != null) {
                                        navController.navigate(NavRoutes.tvDetail(t.id, seasonPair.first, seasonPair.second))
                                    } else {
                                        selectedTrending = t
                                    }
                                } else {
                                    selectedTrending = t
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.68f)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            ) {
                                AsyncImage(
                                    model = tPoster,
                                    contentDescription = tTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = tTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = tType,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Personal Favorites 2-column grid at the very bottom
        if (showFavorites && uiState.favorites.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Personal favorites",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Titles you hearted",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                uiState.favorites.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            WatchlistGridCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (item.mediaType == "movie") {
                                        navController.navigate(NavRoutes.movieDetail(item.id))
                                    } else {
                                        val seasonPair = uiState.firstSeasonByShow[item.id]
                                        if (seasonPair != null) {
                                            navController.navigate(NavRoutes.tvDetail(item.id, seasonPair.first, seasonPair.second))
                                        } else {
                                            navController.navigate(NavRoutes.movieDetail(item.id))
                                        }
                                    }
                                },
                                onLongClick = {}
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // Bottom spacing so content clears floating bottom toolbar
        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
private fun HomeSectionToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun CinemaStatBlock(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun ContinueWatchingCard(
    entry: ContinueWatchingItem,
    onClick: () -> Unit
) {
    val item = entry.item
    val posterUrl = item.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" }
    val moviePct = if (item.mediaType == "movie") {
        PreferencesHelper.getString("movie_progress_${item.id}")?.toFloatOrNull() ?: 0f
    } else 0f

    val progress = if (item.mediaType == "tv" && entry.totalEpisodes > 0) {
        (entry.watchedEpisodes.toFloat() / entry.totalEpisodes.toFloat()).coerceIn(0f, 1f)
    } else if (item.mediaType == "movie") {
        (moviePct / 100f).coerceIn(0f, 1f)
    } else {
        0f
    }

    val subtitle = if (item.mediaType == "tv" && entry.seasonNumber != null) {
        "S${entry.seasonNumber} : E${entry.watchedEpisodes}  •  Series"
    } else if (item.mediaType == "movie") {
        "${moviePct.toInt()}%  •  Movie"
    } else {
        "In progress"
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cwBg = if (isDark) {
        lerp(MaterialTheme.colorScheme.tertiaryContainer, Color.Black, 0.20f)
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = cwBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                if (posterUrl != null) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    trackColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
private fun LibraryStatPill(
    count: Int,
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentlyAddedCard(
    item: WatchlistItemEntity,
    onClick: () -> Unit
) {
    val posterUrl = item.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" }
    val typeLabel = if (item.mediaType == "tv") "TV show" else "Movie"

    Card(
        modifier = Modifier
            .width(148.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.68f)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                if (posterUrl != null) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
