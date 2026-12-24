package com.ehsaan.play.feature.setting

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ehsaan.play.BuildConfig
import com.ehsaan.play.R
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.components.CheckboxRow
import com.ehsaan.play.core.ui.components.DialogBasic
import com.ehsaan.play.core.ui.components.LargeTopBarScaffold
import com.ehsaan.play.core.ui.components.NavigateUpBtn
import com.ehsaan.play.core.ui.components.SettingsTileIcon
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.components.TextAlertDialog
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.core.utils.AppUpdater
import com.ehsaan.play.feature.setting.components.ColorPickerBtn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(navController: NavController) {

    val prefs = LocalAppPrefs.current
    val isAndroid12Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var exportWatchlistChecked by remember { mutableStateOf(true) }
    var exportMovieListChecked by remember { mutableStateOf(false) }

    val exportLauncher = exportLauncher(context, exportWatchlistChecked, exportMovieListChecked)
    val importLauncher = importLauncher(context)

    var expandedSection by remember { mutableStateOf<String?>(null) }
    var isExportDialogOpen by remember { mutableStateOf(false) }
    var isWarningImportDialogOpen by remember { mutableStateOf(false) }
    var isDeleteAllDialogOpen by remember { mutableStateOf(false) }

    var tmdbDraft by remember(prefs.customTmdbApiKey) { mutableStateOf(prefs.customTmdbApiKey) }
    var omdbDraft by remember(prefs.omdbApiKey) { mutableStateOf(prefs.omdbApiKey) }
    var apiTestStatus by remember { mutableStateOf<String?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isRefreshingLibrary by remember { mutableStateOf(false) }
    var refreshCurrent by remember { mutableStateOf(0) }
    var refreshTotal by remember { mutableStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "update_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    LargeTopBarScaffold(
        title = "Settings",
        navigationIcon = { NavigateUpBtn(navController) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Appearance
            SettingsCategoryCard(
                icon = R.drawable.palette_24px,
                title = "Appearance",
                subtitle = "Theme, AMOLED black, colors & motion",
                expanded = expandedSection == "appearance",
                onToggle = { expandedSection = if (expandedSection == "appearance") null else "appearance" }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Dark", "Light", "System").forEach { mode ->
                        val selected = prefs.appTheme == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { prefs.setAppTheme(mode) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        ) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                SettingsSwitchRow("AMOLED black", "Pure black surfaces in dark mode", prefs.isAmoledBlack) {
                    prefs.setAmoledBlack(it)
                }
                SettingsSwitchRow(
                    title = "Use custom color",
                    subtitle = "Select a seed color for the theme",
                    checked = prefs.isCustomTheme,
                    trailingExtra = { if (prefs.isCustomTheme) ColorPickerBtn() }
                ) { checked ->
                    prefs.useCustomTheme(checked)
                    if (!checked) prefs.setThemeColor("#2196f3")
                }
                SettingsSwitchRow(
                    title = "Dynamic colors",
                    subtitle = if (isAndroid12Plus) "Use wallpaper colors" else "Android 12+ required",
                    checked = prefs.useDynamicColor
                ) {
                    if (isAndroid12Plus && !prefs.isCustomTheme) prefs.setDynamicColor(it)
                }
                SettingsSwitchRow("Reduce animations", "Minimize motion across screens", prefs.reduceAnimations) {
                    prefs.setReduceAnimations(it)
                }
            }

            // Tweaks
            SettingsCategoryCard(
                icon = R.drawable.view_apps_24px,
                title = "Tweaks",
                subtitle = "Start screen & grid layout options",
                expanded = expandedSection == "tweaks",
                onToggle = { expandedSection = if (expandedSection == "tweaks") null else "tweaks" }
            ) {
                Text(
                    text = "Starting default screen",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Home", "Movies", "TV series").forEach { tab ->
                        val selected = prefs.defaultTab == tab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { prefs.setDefaultTab(tab) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                SettingsSwitchRow(
                    "Grid view watchlist",
                    "Show movies and series in a 2-column poster grid",
                    prefs.useGridView
                ) { prefs.setUseGridView(it) }
                SettingsSwitchRow(
                    "Grid view lists",
                    "Show Lists section in a 2-column card grid",
                    prefs.useListGridView
                ) { prefs.setUseListGridView(it) }
                SettingsSwitchRow(
                    "Icons-only bottom navigation",
                    "Hide tab text labels from the bottom navigation pill",
                    prefs.hideBottomNavLabels
                ) { prefs.setHideBottomNavLabels(it) }

                var detailCardScale by remember {
                    mutableStateOf(
                        com.ehsaan.play.core.utils.PreferencesHelper.getString("detail_poster_scale")
                            ?.toFloatOrNull() ?: 1.0f
                    )
                }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Details poster size",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(detailCardScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    androidx.compose.material3.Slider(
                        value = detailCardScale,
                        onValueChange = {
                            detailCardScale = it
                            com.ehsaan.play.core.utils.PreferencesHelper.setString("detail_poster_scale", it.toString())
                        },
                        valueRange = 0.85f..1.25f,
                        steps = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                SettingsSwitchRow(
                    "Online artwork only",
                    "Stream posters & backdrops directly from TMDB to save storage (off = cache offline)",
                    prefs.onlineArtworkOnly
                ) { prefs.setOnlineArtworkOnly(it) }

                Button(
                    enabled = !isRefreshingLibrary,
                    onClick = {
                        scope.launch {
                            isRefreshingLibrary = true
                            refreshCurrent = 0
                            refreshTotal = 0
                            val count = withContext(Dispatchers.IO) {
                                val db = com.ehsaan.play.data.local.WatchMasterDatabase.getInstance(context)
                                val all = db.watchlistDao().getAll().first()
                                withContext(Dispatchers.Main) { refreshTotal = all.size }
                                val apiKey = prefs.customTmdbApiKey.trim().ifBlank { BuildConfig.TMDB_API_KEY }
                                all.forEachIndexed { idx, item ->
                                    runCatching {
                                        val endpoint = if (item.mediaType == "tv") "tv/${item.id}" else "movie/${item.id}"
                                        val conn = (URL("https://api.tmdb.org/3/$endpoint?api_key=$apiKey&language=en-US")
                                            .openConnection() as HttpURLConnection).apply {
                                            requestMethod = "GET"
                                            connectTimeout = 7000
                                            readTimeout = 7000
                                        }
                                        if (conn.responseCode in 200..299) {
                                            val json = org.json.JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                                            val updated = item.copy(
                                                posterPath = json.optString("poster_path", item.posterPath ?: "").ifBlank { item.posterPath },
                                                backdropPath = json.optString("backdrop_path", item.backdropPath ?: "").ifBlank { item.backdropPath },
                                                overview = json.optString("overview", item.overview ?: "").ifBlank { item.overview },
                                                avgRating = json.optDouble("vote_average", item.avgRating ?: 0.0)
                                            )
                                            db.watchlistDao().insert(updated)
                                        }
                                        conn.disconnect()
                                    }
                                    withContext(Dispatchers.Main) { refreshCurrent = idx + 1 }
                                }
                                all.size
                            }
                            isRefreshingLibrary = false
                            SnackbarManager.show("Refreshed $count title${if (count == 1) "" else "s"} from TMDB")
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isRefreshingLibrary) "Refreshing $refreshCurrent / $refreshTotal..." else "Refresh all titles from TMDB")
                }

                if (isRefreshingLibrary && refreshTotal > 0) {
                    LinearWavyProgressIndicator(
                        progress = { (refreshCurrent.toFloat() / refreshTotal.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "$refreshCurrent / $refreshTotal titles updated",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // API & Connections
            SettingsCategoryCard(
                icon = R.drawable.settings_24px,
                title = "API & Connections",
                subtitle = apiTestStatus ?: "Custom TMDB, OMDb fallback & live test",
                expanded = expandedSection == "api",
                onToggle = { expandedSection = if (expandedSection == "api") null else "api" }
            ) {
                OutlinedTextField(
                    value = tmdbDraft,
                    onValueChange = {
                        tmdbDraft = it
                        prefs.setCustomTmdbApiKey(it.trim())
                    },
                    label = { Text("Custom TMDB API key (optional)") },
                    placeholder = { Text("Leave blank to use default") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = omdbDraft,
                    onValueChange = {
                        omdbDraft = it
                        prefs.setOmdbApiKey(it.trim())
                    },
                    label = { Text("OMDb API key (fallback)") },
                    placeholder = { Text("Enter your OMDb API key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = {
                        scope.launch {
                            apiTestStatus = "Testing..."
                            val tmdbKey = tmdbDraft.trim().ifBlank { BuildConfig.TMDB_API_KEY }
                            val tmdbOk = testUrl("https://api.tmdb.org/3/configuration?api_key=$tmdbKey")
                            val omdbKey = omdbDraft.trim()
                            val omdbMsg = if (omdbKey.isBlank()) "OMDb: skipped"
                            else if (testUrl("https://www.omdbapi.com/?apikey=$omdbKey&t=Inception")) "OMDb: OK"
                            else "OMDb: failed"
                            val msg = "TMDB: ${if (tmdbOk) "OK" else "failed"} • $omdbMsg"
                            apiTestStatus = msg
                            SnackbarManager.show(msg)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Live Test API Keys")
                }
            }

            // Backup & Restore
            SettingsCategoryCard(
                icon = R.drawable.download_24px,
                title = "Backup & Restore",
                subtitle = "This import is compatible with ehsaanplay-webapp",
                expanded = expandedSection == "backup",
                onToggle = { expandedSection = if (expandedSection == "backup") null else "backup" }
            ) {
                Text(
                    text = "This import is compatible with ehsaanplay-webapp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { isExportDialogOpen = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Export")
                    }
                    OutlinedButton(
                        onClick = { isWarningImportDialogOpen = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Import")
                    }
                }
                Button(
                    onClick = { isDeleteAllDialogOpen = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete all data")
                }
            }

            // Developer & About
            SettingsCategoryCard(
                icon = R.drawable.star_24px,
                title = "Developer & About",
                subtitle = "What's new, updates & creator",
                expanded = expandedSection == "about",
                onToggle = { expandedSection = if (expandedSection == "about") null else "about" }
            ) {
                SettingsSwitchRow(
                    "Auto-update check",
                    "Prompt to install latest GitHub release on launch",
                    prefs.autoUpdateEnabled
                ) { prefs.setAutoUpdateEnabled(it) }

                Button(
                    onClick = {
                        AppUpdater.showUpdateScreen.value = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Symbol(
                        icon = R.drawable.refresh_24px,
                        color = MaterialTheme.colorScheme.onPrimary,
                        size = 18.dp,
                        modifier = Modifier.rotate(if (isCheckingUpdate) spinAngle else 0f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Check for updates (v${BuildConfig.VERSION_NAME})")
                }

                OutlinedButton(
                    onClick = { navController.navigate(NavRoutes.CHANGELOG) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("What's New (Changelog)")
                }
            }

            // Bottom profile avatar & tagline
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.csehsaan_avatar),
                    contentDescription = "csehsaan",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "make with love by csehsaan",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    DialogBasic(
        show = isExportDialogOpen,
        onConfirm = {
            val intent = createNewDocumentIntent()
            exportLauncher(intent)
        },
        onDismiss = { isExportDialogOpen = false },
        title = "Export data",
        confirmBtnDisabled = !exportWatchlistChecked && !exportMovieListChecked,
    ) {
        Column {
            CheckboxRow(
                label = "Include lists",
                checked = exportMovieListChecked
            ) { exportMovieListChecked = it }

            Text(
                "Always make sure to create a data export after updating the app to a new version; there’s a high chance that older backups won’t work.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 10.dp, start = 16.dp, end = 16.dp)
            )
        }
    }

    TextAlertDialog(
        show = isWarningImportDialogOpen,
        onDismiss = { isWarningImportDialogOpen = false },
        title = "Import data",
        onConfirm = {
            val intent = createOpenDocumentIntent()
            importLauncher(intent)
        },
        message = "Importing data will replace the current data. Compatible with ehsaanplay-webapp exports."
    )

    TextAlertDialog(
        show = isDeleteAllDialogOpen,
        onDismiss = { isDeleteAllDialogOpen = false },
        title = "Delete all data",
        onConfirm = {
            isDeleteAllDialogOpen = false
            scope.launch {
                withContext(Dispatchers.IO) {
                    val db = com.ehsaan.play.data.local.WatchMasterDatabase.getInstance(context)
                    db.watchlistDao().clearAll()
                    db.seasonDao().clearAll()
                    db.movieListsDao().clearAll()
                }
                SnackbarManager.show("All app data deleted successfully")
            }
        },
        message = "This will permanently delete your watchlist, lists, and cached items. Are you sure?"
    )
}

@Composable
private fun SettingsCategoryCard(
    icon: Int,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsTileIcon(icon)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    trailingExtra: (@Composable () -> Unit)? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            trailingExtra?.invoke()
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

private suspend fun testUrl(urlString: String): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
        }
        val code = conn.responseCode
        conn.disconnect()
        code in 200..299
    }.getOrDefault(false)
}
