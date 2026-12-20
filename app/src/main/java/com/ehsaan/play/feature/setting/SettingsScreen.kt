package com.ehsaan.play.feature.setting

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.ehsaan.play.core.ui.components.SettingSection
import com.ehsaan.play.core.ui.components.SettingTile
import com.ehsaan.play.core.ui.components.SettingsTileIcon
import com.ehsaan.play.core.ui.components.TextAlertDialog
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.core.utils.AppUpdater
import com.ehsaan.play.feature.setting.components.ColorPickerBtn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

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

    var isExportDialogOpen by remember { mutableStateOf(false) }
    var isWarningImportDialogOpen by remember { mutableStateOf(false) }
    var isTmdbDialogOpen by remember { mutableStateOf(false) }
    var isOmdbDialogOpen by remember { mutableStateOf(false) }

    var tmdbDraft by remember(isTmdbDialogOpen) { mutableStateOf(prefs.customTmdbApiKey) }
    var omdbDraft by remember(isOmdbDialogOpen) { mutableStateOf(prefs.omdbApiKey) }
    var apiTestStatus by remember { mutableStateOf<String?>(null) }

    LargeTopBarScaffold(
        title = "Settings",
        navigationIcon = { NavigateUpBtn(navController) },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingSection(
                title = "App looks",
                tiles = listOf(
                    SettingTile.DialogOptionTile(
                        leading = { SettingsTileIcon(R.drawable.palette_24px) },
                        title = "App theme",
                        options = listOf(
                            "Dark",
                            "Light",
                            "System",
                        ),
                        selectedOption = prefs.appTheme,
                        onOptionSelected = {
                            prefs.setAppTheme(it)
                        }
                    ),
                    SettingTile.SwitchTile(
                        leading = {
                            SettingsTileIcon(R.drawable.palette_24px)
                        },
                        title = "AMOLED black",
                        description = "Use pure black surfaces in dark mode",
                        checked = prefs.isAmoledBlack,
                        onCheckedChange = { checked ->
                            prefs.setAmoledBlack(checked)
                        }
                    ),
                    SettingTile.SwitchTile(
                        leading = {
                            if (prefs.isCustomTheme) ColorPickerBtn() else SettingsTileIcon(
                                R.drawable.brush_24px
                            )
                        },
                        title = "Use custom color",
                        description = "Select a seed color to generate the theme",
                        checked = prefs.isCustomTheme,
                        enabled = !prefs.useDynamicColor,
                        onCheckedChange = { checked ->
                            prefs.useCustomTheme(checked)
                            if (!checked) {
                                prefs.setThemeColor("#2196f3")
                            }
                        }
                    ),
                    SettingTile.SwitchTile(
                        leading = {
                            SettingsTileIcon(
                                R.drawable.photo_24px
                            )
                        },
                        title = "Dynamic colors",
                        description = "Use wallpaper colors",
                        checked = prefs.useDynamicColor,
                        enabled = isAndroid12Plus && !prefs.isCustomTheme,
                        onCheckedChange = { checked ->
                            prefs.setDynamicColor(checked)
                        }
                    ),
                    SettingTile.SwitchTile(
                        leading = {
                            SettingsTileIcon(R.drawable.refresh_24px)
                        },
                        title = "Reduce animations",
                        description = "Minimize motion and screen transitions",
                        checked = prefs.reduceAnimations,
                        onCheckedChange = { checked ->
                            prefs.setReduceAnimations(checked)
                        }
                    ),
                ),
            )
            SettingSection(
                title = "General",
                tiles = listOf(
                    SettingTile.DialogOptionTile(
                        leading = { SettingsTileIcon(R.drawable.home_filled_24px) },
                        title = "Starting default screen",
                        options = listOf(
                            "Home",
                            "Movies",
                            "TV series",
                        ),
                        selectedOption = prefs.defaultTab,
                        onOptionSelected = {
                            prefs.setDefaultTab(it)
                        }
                    ),
                    SettingTile.SwitchTile(
                        leading = { SettingsTileIcon(R.drawable.view_apps_24px) },
                        title = "Grid view watchlist",
                        description = "Show movies and series in a 2-column poster grid",
                        checked = prefs.useGridView,
                        onCheckedChange = { checked ->
                            prefs.setUseGridView(checked)
                        }
                    )
                )
            )

            SettingSection(
                title = "API",
                tiles = listOf(
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.settings_24px) },
                        title = "Custom TMDB API key",
                        description = if (prefs.customTmdbApiKey.isBlank()) "Using built-in key" else "Custom key configured",
                        onClick = { isTmdbDialogOpen = true }
                    ),
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.settings_24px) },
                        title = "OMDb API key (fallback)",
                        description = if (prefs.omdbApiKey.isBlank()) "Not configured" else "Fallback key configured",
                        onClick = { isOmdbDialogOpen = true }
                    ),
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.check_24px) },
                        title = "Test live API keys",
                        description = apiTestStatus ?: "Verify TMDB and OMDb connectivity",
                        onClick = {
                            scope.launch {
                                apiTestStatus = "Testing..."
                                val tmdbKey = prefs.customTmdbApiKey.trim().ifBlank { BuildConfig.TMDB_API_KEY }
                                val tmdbOk = testUrl("https://api.tmdb.org/3/configuration?api_key=$tmdbKey")
                                val omdbKey = prefs.omdbApiKey.trim()
                                val omdbMsg = if (omdbKey.isBlank()) {
                                    "OMDb: skipped"
                                } else {
                                    val omdbOk = testUrl("https://www.omdbapi.com/?apikey=$omdbKey&t=Inception")
                                    if (omdbOk) "OMDb: OK" else "OMDb: failed"
                                }
                                val msg = "TMDB: ${if (tmdbOk) "OK" else "failed"} • $omdbMsg"
                                apiTestStatus = msg
                                SnackbarManager.show(msg)
                            }
                        }
                    )
                )
            )

            SettingSection(
                title = "Data",
                tiles = listOf(
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.upload_24px) },
                        title = "Export app data",
                        onClick = {
                            isExportDialogOpen = true
                        }
                    ),
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.download_24px) },
                        title = "Import app data",
                        onClick = {
                            isWarningImportDialogOpen = true
                        }
                    )
                )
            )

            SettingSection(
                title = "Updates",
                tiles = listOf(
                    SettingTile.SwitchTile(
                        leading = { SettingsTileIcon(R.drawable.download_24px) },
                        title = "Auto-update check",
                        description = "Prompt to install latest GitHub release on launch",
                        checked = prefs.autoUpdateEnabled,
                        onCheckedChange = { checked ->
                            prefs.setAutoUpdateEnabled(checked)
                        }
                    ),
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.refresh_24px) },
                        title = "Check for updates",
                        description = "Current version: ${BuildConfig.VERSION_NAME}",
                        onClick = {
                            scope.launch {
                                SnackbarManager.show("Checking GitHub Releases...")
                                val update = AppUpdater.checkForUpdate()
                                if (update == null) {
                                    SnackbarManager.show("You are on the latest version (${BuildConfig.VERSION_NAME})")
                                } else {
                                    SnackbarManager.show("Downloading ${update.versionTag}...")
                                    AppUpdater.downloadAndInstall(
                                        context = context,
                                        downloadUrl = update.apkDownloadUrl,
                                        onError = { msg -> SnackbarManager.show(msg) }
                                    )
                                }
                            }
                        }
                    )
                )
            )

            SettingSection(
                title = "About",
                tiles = listOf(
                    SettingTile.ActionTile(
                        leading = { SettingsTileIcon(R.drawable.star_24px) },
                        title = "What's new",
                        description = "Version 1.1.3 changelog",
                        onClick = {
                            navController.navigate(NavRoutes.CHANGELOG)
                        }
                    )
                )
            )

            // Bottom profile avatar & tagline
            Spacer(modifier = Modifier.height(20.dp))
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
        show = isTmdbDialogOpen,
        onConfirm = {
            prefs.setCustomTmdbApiKey(tmdbDraft.trim())
            isTmdbDialogOpen = false
            SnackbarManager.show("TMDB API key saved")
        },
        onDismiss = { isTmdbDialogOpen = false },
        title = "Custom TMDB API key"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = tmdbDraft,
                onValueChange = { tmdbDraft = it },
                label = { Text("TMDB API key") },
                placeholder = { Text("Leave blank to use default") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val key = tmdbDraft.trim().ifBlank { BuildConfig.TMDB_API_KEY }
                        val ok = testUrl("https://api.tmdb.org/3/configuration?api_key=$key")
                        SnackbarManager.show(if (ok) "TMDB API key is valid!" else "TMDB API key test failed")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test TMDB Key")
            }
        }
    }

    DialogBasic(
        show = isOmdbDialogOpen,
        onConfirm = {
            prefs.setOmdbApiKey(omdbDraft.trim())
            isOmdbDialogOpen = false
            SnackbarManager.show("OMDb API key saved")
        },
        onDismiss = { isOmdbDialogOpen = false },
        title = "OMDb API key (fallback)"
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = omdbDraft,
                onValueChange = { omdbDraft = it },
                label = { Text("OMDb API key") },
                placeholder = { Text("Enter your OMDb API key") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val key = omdbDraft.trim()
                        if (key.isBlank()) {
                            SnackbarManager.show("Enter an OMDb API key first")
                            return@launch
                        }
                        val ok = testUrl("https://www.omdbapi.com/?apikey=$key&t=Inception")
                        SnackbarManager.show(if (ok) "OMDb API key is valid!" else "OMDb API key test failed")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Test OMDb Key")
            }
        }
    }

    DialogBasic(
        show = isExportDialogOpen,
        onConfirm = {
            val intent = createNewDocumentIntent()
            exportLauncher(intent)
        },
        onDismiss = {
            isExportDialogOpen = false
        },
        title = "Export data",
        confirmBtnDisabled = !exportWatchlistChecked && !exportMovieListChecked,
    ) {
        Column() {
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
        onDismiss = {
            isWarningImportDialogOpen = false
        },
        title = "Import data",
        onConfirm = {
            val intent = createOpenDocumentIntent()
            importLauncher(intent)
        },
        message = "Importing data will replace the current data. Are you sure you want to continue?"
    )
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
