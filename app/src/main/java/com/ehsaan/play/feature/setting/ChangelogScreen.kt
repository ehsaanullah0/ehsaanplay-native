package com.ehsaan.play.feature.setting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.components.NavigateUpBtn
import com.ehsaan.play.core.ui.components.Symbol

private data class ChangelogItem(
    val title: String,
    val description: String,
    val icon: Int,
    val badgeShape: Shape,
    val colorPair: (ColorScheme) -> Pair<Color, Color>
)

private data class ChangelogVersion(
    val version: String,
    val items: List<ChangelogItem>
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun rememberEhsaanplayChangelog(): List<ChangelogVersion> {
    val cookie9 = MaterialShapes.Cookie9Sided.toShape()
    val cookie7 = MaterialShapes.Cookie7Sided.toShape()
    val cookie6 = MaterialShapes.Cookie6Sided.toShape()
    val cookie4 = MaterialShapes.Cookie4Sided.toShape()
    return remember(cookie9, cookie7, cookie6, cookie4) {
        listOf(
            ChangelogVersion(
                version = "v1.2.1",
                items = listOf(
                    ChangelogItem(
                        title = "Title & Production Details Card",
                        description = "Added a themed details card showing Runtime, Release Date, Starring, Rating, and Status without duplicate genre pills.",
                        icon = R.drawable.description_24px,
                        badgeShape = cookie9,
                        colorPair = { it.primaryContainer to it.onPrimaryContainer }
                    ),
                    ChangelogItem(
                        title = "Full-Screen Random Pick & Flip",
                        description = "Upgraded Random Pick to edge-to-edge full screen with a bigger poster, synopsis, and flip animation on Randomize.",
                        icon = R.drawable.refresh_24px,
                        badgeShape = cookie7,
                        colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
                    ),
                    ChangelogItem(
                        title = "Expressive Split-Pill Buttons",
                        description = "Applied pill-outer, flat-center split buttons across Add to Watchlist, Random Pick, Details status & Where to watch, Update, and Filter sheets.",
                        icon = R.drawable.star_24px,
                        badgeShape = cookie6,
                        colorPair = { it.secondaryContainer to it.onSecondaryContainer }
                    ),
                    ChangelogItem(
                        title = "Filter & Sort on Movies & Series",
                        description = "Added Search pill and Filter & Sort bottom sheet with Status, Format, Sort By, and 16 Genres. Also added stepped poster-size slider and fixed Recently Added hide toggle.",
                        icon = R.drawable.lists_24px,
                        badgeShape = cookie4,
                        colorPair = { it.primaryContainer to it.onPrimaryContainer }
                    )
                )
            ),
            ChangelogVersion(
                version = "v1.2.0",
                items = listOf(
                    ChangelogItem(
                        title = "Icons-Only Bottom Navigation",
                        description = "Added a toggle under Settings → Tweaks to hide text labels from the bottom navigation pill.",
                        icon = R.drawable.home_filled_24px,
                        badgeShape = cookie9,
                        colorPair = { it.primaryContainer to it.onPrimaryContainer }
                    ),
                    ChangelogItem(
                        title = "Continue Watching Progress Fix",
                        description = "Fixed TV series Continue Watching cards to read active season watched episodes and total count accurately.",
                        icon = R.drawable.tv_24px,
                        badgeShape = cookie7,
                        colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
                    ),
                    ChangelogItem(
                        title = "Latest Added First",
                        description = "Movies and TV series watchlist grids now sort the most recently added titles at the top.",
                        icon = R.drawable.view_apps_24px,
                        badgeShape = cookie6,
                        colorPair = { it.secondaryContainer to it.onSecondaryContainer }
                    ),
                    ChangelogItem(
                        title = "List Icon Colors & Favorite Action",
                        description = "Added color swatches in the custom list icon picker and added Favorite action in the watchlist long-press sheet.",
                        icon = R.drawable.favorite_24px,
                        badgeShape = cookie4,
                        colorPair = { it.errorContainer to it.onErrorContainer }
                    ),
                    ChangelogItem(
                        title = "Random Pick & Smart Season Tabs",
                        description = "Added Random Pick dialog on Home/Movies/TV with favorite heart, Randomize & Open details pills. Formatted season tabs (Season 1, S-2...) and added DESELECT ALL + last-season rating trigger.",
                        icon = R.drawable.refresh_24px,
                        badgeShape = cookie9,
                        colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
                    )
                )
            ),
            ChangelogVersion(
                version = "v1.1.9",
                items = listOf(
                    ChangelogItem(
                        title = "Trending Now & Home Customization",
                        description = "Added Trending now carousel below Recently added and a pencil button next to Your Cinema Shelf to hide/unhide home sections.",
                        icon = R.drawable.trending_up_24px,
                        badgeShape = cookie9,
                        colorPair = { it.primaryContainer to it.onPrimaryContainer }
                    ),
                    ChangelogItem(
                        title = "Scrollable TopBar & Smooth Lists",
                        description = "Made TopBar scroll across all tabs and fixed nested-scroll lock on Movies & TV series pages.",
                        icon = R.drawable.home_filled_24px,
                        badgeShape = cookie7,
                        colorPair = { it.secondaryContainer to it.onSecondaryContainer }
                    ),
                    ChangelogItem(
                        title = "Full-Screen Updater & Side-by-Side Actions",
                        description = "Edge-to-edge Update/Up-to-date window with Releases + Close/Download side-by-side buttons.",
                        icon = R.drawable.download_24px,
                        badgeShape = cookie6,
                        colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
                    ),
                    ChangelogItem(
                        title = "Refresh All Titles from TMDB",
                        description = "Added a pill under Settings → Tweaks to refresh watchlist metadata with a wavy progress bar and live count. Dynamic colors enabled by default.",
                        icon = R.drawable.refresh_24px,
                        badgeShape = cookie4,
                        colorPair = { it.primaryContainer to it.onPrimaryContainer }
                    )
                )
            ),
            ChangelogVersion(
                version = "v1.1.8",
        items = listOf(
            ChangelogItem(
                title = "Your Cinema Shelf Redesign",
                description = "Redesigned the Personal Library card with bold 2×2 Movies, TV Series, Watched, and Watchlist stats.",
                icon = R.drawable.movie_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Redesigned Continue Watching",
                description = "Updated Continue Watching cards in tertiaryContainer with larger posters, S:E subtitle, and thick rounded progress bar.",
                icon = R.drawable.home_filled_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            ),
            ChangelogItem(
                title = "Bottom Nav & Rounded-Square Search",
                description = "Highlighted active tab in primary color, matched search button height to the pill (56dp), and connected Home scroll auto-hide.",
                icon = R.drawable.search_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "Rounded Google Sans Flex & Theme Polish",
                description = "Enabled full rounded Google Sans Flex (ROND 100) across all text & numbers, luminance-aware dark shades, TV Continue Watching fix, and auto-start Watching on episode check.",
                icon = R.drawable.star_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.7",
        items = listOf(
            ChangelogItem(
                title = "Grid View Everywhere",
                description = "Added 2-column watchlist card grid to Custom Lists and Interrupted lists, and enabled grid view by default.",
                icon = R.drawable.view_apps_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Unified Toolbar Colors",
                description = "Matched the bottom navigation pill and circular search button colors to the Search window toolbar.",
                icon = R.drawable.search_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "See Their Work Bottom Sheet",
                description = "Replaced the alert dialog with a Material 3 bottom sheet matching the Search window's add-to-watchlist prompt.",
                icon = R.drawable.movie_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            ),
            ChangelogItem(
                title = "Smart Progress & Episode Sync",
                description = "0% resets to Pending, 1-99% sets Watching, 100% / last episode opens rating dialog, and ticking an episode auto-marks previous ones.",
                icon = R.drawable.check_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Expressive Home Cards & No Old Splash",
                description = "Removed the old WatchMaster splash window, themed Your Library with red icon & expressive pills, and enlarged Continue Watching with static wavy progress bars.",
                icon = R.drawable.home_filled_24px,
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.6",
        items = listOf(
            ChangelogItem(
                title = "See Their Work (2-Column Grid)",
                description = "Actor profiles now fetch combined TMDB credits and display movies & TV shows in a 2-column poster grid.",
                icon = R.drawable.movie_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Real Custom List Persistence",
                description = "Wired mediaId into Movie & TV detail toolbars so added titles save and appear immediately in custom lists.",
                icon = R.drawable.lists_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "Refined Full-Screen Updater",
                description = "Removed release notes text, added top-right close button, blocked back-dismiss, and added Up-to-date Material sticker state.",
                icon = R.drawable.download_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            ),
            ChangelogItem(
                title = "Ehsaanplay Theme Identity & Ratings",
                description = "Renamed app themes to Theme.Ehsaanplay, moved rating badges below See their work cards, and added add-to-watchlist prompt.",
                icon = R.drawable.star_24px,
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp),
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.5",
        items = listOf(
            ChangelogItem(
                title = "Full-Screen Update Window",
                description = "Redesigned updater with rotating wavy icon, live wavy progress bar, Download & Install, and red Go to release button.",
                icon = R.drawable.download_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Online / Offline Artwork Mode",
                description = "Added Coil disk-cache toggle under Tweaks so TMDB images can stream online to save storage while keeping all app data local.",
                icon = R.drawable.photo_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            ),
            ChangelogItem(
                title = "Import, Delete All & Lists Fixes",
                description = "Fixed backup import crash & R8 rules, fixed Delete All Data, branded backup filenames, made Interrupted list interactive, and added side Add-to-List popup.",
                icon = R.drawable.lists_24px,
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "UI Polish & Navigation Fixes",
                description = "Fixed Recently Added TV click navigation, kept Home top bar always visible, matched bottom nav to tonal spot colors, animated actor wavy circle, and added See their work.",
                icon = R.drawable.star_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.4",
        items = listOf(
            ChangelogItem(
                title = "Bottom Navigation Fixed",
                description = "Fixed floating bottom bar alignment during scrolling and styled the search button in secondary Material color.",
                icon = R.drawable.home_filled_24px,
                badgeShape = CircleShape,
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "Reorganized Settings",
                description = "Streamlined Settings into single tiles: Appearance, Tweaks, API & Connections, Backup & Restore, and Developer & About.",
                icon = R.drawable.settings_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Live API Tester & Delete All",
                description = "Added red Test API button, animated update checker, and ehsaanplay-webapp compatible backup notice.",
                icon = R.drawable.refresh_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.errorContainer to it.onErrorContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.3",
        items = listOf(
            ChangelogItem(
                title = "Favorite Heart Button Fixed",
                description = "Wired the heart button into both Movie and TV detail headers opposite the back button.",
                icon = R.drawable.favorite_24px,
                badgeShape = CircleShape,
                colorPair = { it.errorContainer to it.onErrorContainer }
            ),
            ChangelogItem(
                title = "Movie Watch Progress Bar",
                description = "Added a Material 3 0%–100% progress slider for movies that automatically marks them Watched at 100%.",
                icon = R.drawable.movie_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "2-Row Continue Watching Carousel",
                description = "Continue Watching now scrolls horizontally with two stacked titles per column.",
                icon = R.drawable.home_filled_24px,
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            ),
            ChangelogItem(
                title = "Favorites Grid on Home",
                description = "Moved Personal Favorites to the bottom of the Home screen in a 2-column watchlist card grid.",
                icon = R.drawable.view_apps_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.2",
        items = listOf(
            ChangelogItem(
                title = "Continue Watching & Favorites",
                description = "Added Continue Watching with watched episode count and progress bar plus Personal Favorites on Home.",
                icon = R.drawable.home_filled_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "Grid View Watchlist",
                description = "Added a Settings toggle to display movies and series in a 2-column poster card grid.",
                icon = R.drawable.view_apps_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.1",
        items = listOf(
            ChangelogItem(
                title = "TMDB Endpoint Fix",
                description = "Switched TMDB API host to api.tmdb.org to bypass ISP timeouts for faster search results.",
                icon = R.drawable.search_24px,
                badgeShape = CircleShape,
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            ),
            ChangelogItem(
                title = "In-App GitHub Updater",
                description = "Added update check, auto-update toggle, and themed install prompt directly from GitHub Releases.",
                icon = R.drawable.download_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            ),
            ChangelogItem(
                title = "Subtle UI Animations",
                description = "Added smooth fade/slide animations across screens with a Reduce animations toggle in Settings.",
                icon = R.drawable.star_24px,
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp),
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "Material Changelog Theme",
                description = "Updated What's New to use dynamic Material 3 colors and shapes.",
                icon = R.drawable.palette_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.1.0",
        items = listOf(
            ChangelogItem(
                title = "Combined Search & ProGuard Fix",
                description = "Combined Movie & TV search into one screen and kept Gson DTOs in release builds.",
                icon = R.drawable.search_24px,
                badgeShape = CircleShape,
                colorPair = { it.secondaryContainer to it.onSecondaryContainer }
            ),
            ChangelogItem(
                title = "Live API Key Tester",
                description = "Redesigned the API section to match Settings with a live Test button for TMDB and OMDb keys.",
                icon = R.drawable.settings_24px,
                badgeShape = CutCornerShape(10.dp),
                colorPair = { it.tertiaryContainer to it.onTertiaryContainer }
            )
        )
    ),
    ChangelogVersion(
        version = "v1.0.9",
        items = listOf(
            ChangelogItem(
                title = "AMOLED Black & Episodes Grid",
                description = "Added pure black OLED toggle, 2-column Episodes & Seasons grid, and separated circular action button.",
                icon = R.drawable.tv_24px,
                badgeShape = RoundedCornerShape(12.dp),
                colorPair = { it.primaryContainer to it.onPrimaryContainer }
            )
        )
    )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangelogScreen(navController: NavController) {
    val colorScheme = MaterialTheme.colorScheme
    val ehsaanplayChangelog = rememberEhsaanplayChangelog()
    val reduceAnimations = LocalAppPrefs.current.reduceAnimations
    var visible by remember { mutableStateOf(reduceAnimations) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold(
        containerColor = colorScheme.surfaceContainer,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surfaceContainer
                ),
                title = {},
                navigationIcon = { NavigateUpBtn(navController) }
            )
        }
    ) { paddingValues ->
        AnimatedVisibility(
            visible = visible,
            enter = if (reduceAnimations) fadeIn() else fadeIn() + slideInVertically { it / 16 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "What's New",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Normal,
                    color = colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "See recent features and improvements",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                ehsaanplayChangelog.forEach { release ->
                    Text(
                        text = release.version,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        release.items.forEach { item ->
                            val (badgeBg, iconTint) = item.colorPair(colorScheme)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                color = colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(item.badgeShape)
                                            .background(badgeBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Symbol(
                                            icon = item.icon,
                                            color = iconTint,
                                            size = 20.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
