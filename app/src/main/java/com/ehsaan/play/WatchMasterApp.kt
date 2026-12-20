package com.ehsaan.play

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.motionScheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.toColorInt
import androidx.navigation.compose.rememberNavController
import com.ehsaan.play.core.prefs.AppPrefs
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.navigation.AppNavHost
import com.ehsaan.play.core.ui.snackbar.LocalSnackbarHostState
import com.ehsaan.play.core.ui.snackbar.SnackbarManager
import com.ehsaan.play.core.ui.theme.WatchMasterTheme
import com.ehsaan.play.core.utils.AppUpdater
import com.ehsaan.play.core.utils.ReleaseUpdateInfo
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WatchMasterApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingUpdate by remember { mutableStateOf<ReleaseUpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        SnackbarManager.events.collectLatest { event ->
            snackbarHostState.currentSnackbarData?.dismiss()

            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.actionLabel,
                withDismissAction = event.actionLabel == null,
                duration = SnackbarDuration.Short
            )

            if (result == SnackbarResult.ActionPerformed) {
                event.onAction?.invoke()
            }
        }
    }

    CompositionLocalProvider(
        LocalSnackbarHostState provides snackbarHostState,
        LocalAppPrefs provides AppPrefs.state()
    ) {
        val prefs = LocalAppPrefs.current

        LaunchedEffect(prefs.autoUpdateEnabled) {
            if (prefs.autoUpdateEnabled && pendingUpdate == null) {
                pendingUpdate = AppUpdater.checkForUpdate()
            }
        }

        val appTheme = when (prefs.appTheme) {
            "Dark" -> true
            "Light" -> false
            "System" -> isSystemInDarkTheme()
            else -> isSystemInDarkTheme()
        }

        WatchMasterTheme(
            darkTheme = appTheme,
            themeVariantType = prefs.themeVariant,
            dynamicColor = prefs.useDynamicColor,
            amoledBlack = prefs.isAmoledBlack,
            seedColor = Color(prefs.themeColor.toColorInt())
        ) {
            AppNavHost(
                navController = navController,
                snackbarHostState = snackbarHostState,
                motionScheme = motionScheme,
            )

            pendingUpdate?.let { update ->
                AlertDialog(
                    onDismissRequest = { if (!isDownloadingUpdate) pendingUpdate = null },
                    title = {
                        Text(
                            text = "Update available (${update.versionTag})",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    },
                    text = {
                        Text(
                            text = if (isDownloadingUpdate) {
                                "Downloading update from GitHub Releases..."
                            } else {
                                update.releaseNotes.ifBlank {
                                    "A new version of Ehsaanplay is ready to install."
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        Button(
                            enabled = !isDownloadingUpdate,
                            onClick = {
                                isDownloadingUpdate = true
                                scope.launch {
                                    AppUpdater.downloadAndInstall(
                                        context = context,
                                        downloadUrl = update.apkDownloadUrl,
                                        onError = { msg ->
                                            isDownloadingUpdate = false
                                            SnackbarManager.show(msg)
                                        }
                                    )
                                    isDownloadingUpdate = false
                                    pendingUpdate = null
                                }
                            }
                        ) {
                            Text(if (isDownloadingUpdate) "Downloading..." else "Install")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            enabled = !isDownloadingUpdate,
                            onClick = { pendingUpdate = null }
                        ) {
                            Text("Later")
                        }
                    }
                )
            }
        }
    }
}
