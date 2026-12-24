package com.ehsaan.play.feature.person

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FloatingToolbarDefaults.ScreenOffset
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.ui.components.ErrorContainer
import com.ehsaan.play.core.ui.components.Gap
import com.ehsaan.play.core.ui.components.LargeTopBarScaffold
import com.ehsaan.play.core.ui.components.LoadingScreenPlaceholder
import com.ehsaan.play.core.ui.components.NavigateUpBtn
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.components.media.MediaChip
import com.ehsaan.play.core.ui.components.media.MediaSectionCard
import com.ehsaan.play.core.ui.components.media.PosterBox
import com.ehsaan.play.core.ui.theme.ShapeRadius
import kotlinx.coroutines.launch


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PersonScreen(id: Long, navController: NavController) {

    val viewModel: PersonViewModel = hiltViewModel()
    val data = viewModel.personData
    val loading = viewModel.loading

    var isError by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        viewModel.fetchPersonData(id, onError = { isError = true })
    }


    if (isError) {
        ErrorContainer(
            onRetry = {
                isError = false
                viewModel.fetchPersonData(id, onError = { isError = true })
            },
            errorDescription = "Failed to fetch person data"
        )
    }

    if (loading) {
        LoadingScreenPlaceholder()
    }

    if (data != null)

        LargeTopBarScaffold(
            title = "Person",
            navigationIcon = {
                NavigateUpBtn(navController)
            },
            defaultCollapsed = true
        ) { paddingValues ->
            LazyColumn(
                Modifier
                    .padding(top = paddingValues.calculateTopPadding())
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    val infiniteTransition = rememberInfiniteTransition(label = "wavy_spin")
                    val rotation by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(18000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "wavy_rotation"
                    )
                    Box(
                        modifier = Modifier.size(216.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(216.dp)
                                .rotate(rotation)
                                .clip(MaterialShapes.Cookie9Sided.toShape())
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                        )
                        PosterBox(
                            posterUrl = "https://image.tmdb.org/t/p/original${data.profilePath}",
                            apiPath = data.profilePath,
                            width = 192.dp,
                            height = 192.dp,
                            shape = MaterialShapes.Cookie9Sided.toShape(),
                            progressIndicatorSize = 56.dp
                        )
                    }
                    Text(
                        data.name,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Gap(8.dp)
                    MediaChip(
                        data.knownForDepartment,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        icon = R.drawable.work_24px
                    )
                    Gap(12.dp)
                    Row() {
                        PersonDetailChip(data.birthday, R.drawable.cake_24px)
                        Gap(horizontal = 5.dp)
                        PersonDetailChip(
                            if (data.gender == 1) "Female" else "Male",
                            if (data.gender == 1) R.drawable.female_24px else R.drawable.male_24px
                        )
                    }

                    Gap(16.dp)

                    MediaSectionCard(
                        title = "Biography",
                        titleIcon = R.drawable.article_person_24px
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            text = data.biography,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    Gap(16.dp)

                    MediaSectionCard(
                        title = "See their work",
                        titleIcon = R.drawable.movie_24px
                    ) {
                        val creditItems = viewModel.credits
                        var selectedCredit by remember {
                            mutableStateOf<com.ehsaan.play.core.network.PersonCreditDto?>(null)
                        }
                        if (selectedCredit != null) {
                            val c = selectedCredit!!
                            val cTitle = c.title ?: c.name ?: "Untitled"
                            val cYear = (c.release_date ?: c.first_air_date)?.take(4).orEmpty()
                            val cType = if (c.media_type == "tv") "Series" else "Movie"
                            val cRating = if (c.vote_average > 0.0) {
                                String.format(java.util.Locale.US, "%.1f", c.vote_average)
                            } else null
                            androidx.compose.material3.ModalBottomSheet(
                                onDismissRequest = { selectedCredit = null },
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
                                        PosterBox(
                                            posterUrl = "https://image.tmdb.org/t/p/w342${c.poster_path}",
                                            apiPath = c.poster_path,
                                            width = 96.dp,
                                            height = 140.dp,
                                            cornerRadius = ShapeRadius.Medium
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = cTitle,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (cYear.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(ShapeRadius.Full),
                                                        color = MaterialTheme.colorScheme.secondaryContainer
                                                    ) {
                                                        Text(
                                                            text = cYear,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                                if (cRating != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(ShapeRadius.Full),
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
                                                            Gap(horizontal = 4.dp)
                                                            Text(
                                                                text = cRating,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(ShapeRadius.Full),
                                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                                            ) {
                                                Text(
                                                    text = cType,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        androidx.compose.material3.Button(
                                            onClick = { selectedCredit = null },
                                            shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                            ),
                                            modifier = Modifier.weight(0.4f).height(54.dp)
                                        ) {
                                            Text("Cancel")
                                        }
                                        val ctx = androidx.compose.ui.platform.LocalContext.current
                                        val scope = androidx.compose.runtime.rememberCoroutineScope()
                                        androidx.compose.material3.Button(
                                            onClick = {
                                                selectedCredit = null
                                                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                    val db = com.ehsaan.play.data.local.WatchMasterDatabase.getInstance(ctx)
                                                    db.watchlistDao().insert(
                                                        com.ehsaan.play.data.local.entity.WatchlistItemEntity(
                                                            id = c.id,
                                                            mediaType = c.media_type ?: "movie",
                                                            title = cTitle,
                                                            overview = null,
                                                            posterPath = c.poster_path,
                                                            backdropPath = null,
                                                            genreIds = null,
                                                            releaseDate = c.release_date ?: c.first_air_date,
                                                            addedDate = java.time.Instant.now(),
                                                            avgRating = c.vote_average
                                                        )
                                                    )
                                                    com.ehsaan.play.core.ui.snackbar.SnackbarManager.show("Added \"$cTitle\" to watchlist")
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

                        if (creditItems.isEmpty()) {
                            Text(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                text = "No credits available yet.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                creditItems.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        pair.forEach { credit ->
                                            val title = credit.title ?: credit.name ?: "Untitled"
                                            val year = (credit.release_date ?: credit.first_air_date)?.take(4).orEmpty()
                                            val typeLabel = if (credit.media_type == "tv") "Series" else "Movie"
                                            val ratingText = if (credit.vote_average > 0.0) {
                                                String.format(java.util.Locale.US, "%.1f", credit.vote_average)
                                            } else null
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(ShapeRadius.Medium))
                                                    .clickable { selectedCredit = credit }
                                            ) {
                                                PosterBox(
                                                    posterUrl = "https://image.tmdb.org/t/p/w342${credit.poster_path}",
                                                    apiPath = credit.poster_path,
                                                    width = 160.dp,
                                                    height = 220.dp,
                                                    cornerRadius = ShapeRadius.Medium
                                                )
                                                Gap(6.dp)
                                                Text(
                                                    text = title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1
                                                )
                                                Gap(3.dp)
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (year.isNotBlank()) "$year • $typeLabel" else typeLabel,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1
                                                    )
                                                    if (ratingText != null) {
                                                        Surface(
                                                            shape = RoundedCornerShape(ShapeRadius.Full),
                                                            color = MaterialTheme.colorScheme.tertiaryContainer
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Symbol(
                                                                    icon = R.drawable.star_24px,
                                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                                    size = 11.dp
                                                                )
                                                                Gap(horizontal = 3.dp)
                                                                Text(
                                                                    text = ratingText,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Gap(WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 30.dp)
                }
            }
        }
}

@Composable
private fun PersonDetailChip(text: String, icon: Int) {

    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(ShapeRadius.Full)
    ) {
        Column(
            modifier = Modifier.size(100.dp, 50.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Symbol(
                icon,
                size = 18.dp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Gap(3.dp)
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
