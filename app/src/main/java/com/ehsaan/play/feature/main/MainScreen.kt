package com.ehsaan.play.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection.Companion.Bottom
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.data.local.entity.WatchlistItemEntity
import com.ehsaan.play.feature.shared.WatchlistViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.ui.components.TooltipIconBtn
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.feature.home.HomeScreen
import com.ehsaan.play.feature.main.components.MainFloatingToolbar
import com.ehsaan.play.feature.movie.MovieHomeScreen
import com.ehsaan.play.feature.tv.TvHomeScreen

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun MainScreen(
    navController: NavController
) {

    val viewModel: MainScreenNavViewModel = viewModel()
    val watchlistViewModel: WatchlistViewModel = hiltViewModel()
    val watchlistItems by watchlistViewModel.watchlist.collectAsState()
    val seasonItems by watchlistViewModel.seasons.collectAsState()

    var showRandomDialog by remember { mutableStateOf(false) }
    var randomPick by remember { mutableStateOf<WatchlistItemEntity?>(null) }

    fun pickRandomForTab(tab: Int): WatchlistItemEntity? {
        val pool = when (tab) {
            1 -> watchlistItems.filter { it.mediaType == "movie" }
            2 -> watchlistItems.filter { it.mediaType == "tv" }
            else -> watchlistItems
        }
        if (pool.isEmpty()) return null
        return pool.random()
    }

    val selectedItem = viewModel.selectedItem
    val appBarTitles = listOf("Ehsaanplay", "Movies", "TV series")

    val scrollBehavior =
        FloatingToolbarDefaults.exitAlwaysScrollBehavior(exitDirection = Bottom)

    val scrollBehaviorTopBar = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopAppBar(
                scrollBehavior = scrollBehaviorTopBar,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = {
                    Text(appBarTitles[selectedItem])
                },
                actions = {
                    TooltipIconBtn(
                        onClick = {
                            val picked = pickRandomForTab(selectedItem)
                            if (picked == null) {
                                SnackbarManager.show("No titles available to pick from")
                            } else {
                                randomPick = picked
                                showRandomDialog = true
                            }
                        },
                        icon = R.drawable.refresh_24px,
                        tooltipText = "Random pick"
                    )
                    TooltipIconBtn(
                        onClick = { navController.navigate(NavRoutes.LISTS_SCREEN) },
                        icon = R.drawable.lists_24px,
                        tooltipText = "Lists"
                    )
                    TooltipIconBtn(
                        onClick = { navController.navigate(NavRoutes.SETTINGS) },
                        icon = R.drawable.settings_24px,
                        tooltipText = "Settings"
                    )
                }
            )
        },
        bottomBar = {
            MainFloatingToolbar(
                selectedItem = selectedItem,
                onItemSelected = { index -> viewModel.selectedItem = index },
                navController,
                scrollBehavior
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
        ) {

            when (selectedItem) {
                0 -> HomeScreen(
                    navController,
                    scrollBehavior = scrollBehavior,
                    scrollBehaviorTopBar = scrollBehaviorTopBar
                )

                1 -> MovieHomeScreen(
                    navController,
                    scrollBehavior,
                    scrollBehaviorTopBar,
                )

                2 -> {
                    TvHomeScreen(
                        navController,
                        scrollBehavior,
                        scrollBehaviorTopBar,
                    )
                }
            }
        }
    }

    if (showRandomDialog && randomPick != null) {
        val livePick = watchlistItems.find { it.id == randomPick!!.id } ?: randomPick!!
        val isFav = livePick.isFavorite
        val year = livePick.releaseDate?.take(4).orEmpty()
        val typeLabel = if (livePick.mediaType == "tv") "Series" else "Movie"
        val ratingText = livePick.avgRating?.takeIf { it > 0.0 }?.let {
            String.format(java.util.Locale.US, "%.1f", it)
        }

        var flipTrigger by remember { mutableStateOf(0) }
        val flipRotation by androidx.compose.animation.core.animateFloatAsState(
            targetValue = flipTrigger * 360f,
            animationSpec = androidx.compose.animation.core.tween(durationMillis = 550),
            label = "random_flip"
        )

        Dialog(
            onDismissRequest = { showRandomDialog = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar: Cross (exit) on left, Heart (favorite) on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { showRandomDialog = false },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Symbol(
                                icon = R.drawable.close_24px,
                                color = MaterialTheme.colorScheme.onSurface,
                                size = 20.dp
                            )
                        }
                        Text(
                            text = "Random pick",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FilledTonalIconButton(
                            onClick = {
                                watchlistViewModel.setFavorite(livePick.id, !isFav)
                                SnackbarManager.show(if (!isFav) "Added to favorites" else "Removed from favorites")
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (isFav) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Symbol(
                                icon = R.drawable.favorite_24px,
                                color = if (isFav) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                size = 20.dp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(200.dp)
                            .height(292.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        livePick.posterPath?.let { path ->
                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w500$path",
                                contentDescription = livePick.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Text(
                        text = livePick.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = typeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        if (year.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = year,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (ratingText != null) {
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
                                        size = 12.dp
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = ratingText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }

                    if (!livePick.overview.isNullOrBlank()) {
                        Text(
                            text = livePick.overview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Bottom split-pill buttons: Randomize (red) + Open details (primary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = {
                                flipTrigger += 1
                                randomPick = pickRandomForTab(selectedItem)
                            },
                            shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                        ) {
                            Text("Randomize")
                        }
                        Button(
                            onClick = {
                                showRandomDialog = false
                                if (livePick.mediaType == "movie") {
                                    navController.navigate(NavRoutes.movieDetail(livePick.id))
                                } else {
                                    val firstSeason = seasonItems.firstOrNull { it.showId == livePick.id }
                                    if (firstSeason != null) {
                                        navController.navigate(
                                            NavRoutes.tvDetail(livePick.id, firstSeason.seasonNumber, firstSeason.seasonId)
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 28.dp, bottomEnd = 28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                        ) {
                            Text("Open details")
                        }
                    }
                }
            }
        }
    }
}