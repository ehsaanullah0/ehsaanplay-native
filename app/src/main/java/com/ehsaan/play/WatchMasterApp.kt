package com.ehsaan.play

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.motionScheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.toColorInt
import androidx.navigation.compose.rememberNavController
import com.ehsaan.play.core.prefs.AppPrefs
import com.ehsaan.play.core.prefs.LocalAppPrefs
import com.ehsaan.play.core.ui.components.Symbol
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
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    val showUpdateScreen by AppUpdater.showUpdateScreen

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

        // Auto-check on launch
        LaunchedEffect(prefs.autoUpdateEnabled) {
            if (prefs.autoUpdateEnabled && pendingUpdate == null) {
                val found = AppUpdater.checkForUpdate()
                if (found != null) {
                    pendingUpdate = found
                    AppUpdater.showUpdateScreen.value = true
                }
            }
        }

        // Manual check when user taps "Check for updates" in Settings
        LaunchedEffect(showUpdateScreen) {
            if (showUpdateScreen && pendingUpdate == null && !isCheckingUpdate) {
                isCheckingUpdate = true
                pendingUpdate = AppUpdater.checkForUpdate()
                isCheckingUpdate = false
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

            if (showUpdateScreen) {
                Dialog(
                    onDismissRequest = {},
                    properties = DialogProperties(
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "update_wave")
                    val waveRotation by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(12000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "wave_rotation"
                    )

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 32.dp)
                        ) {
                            // Top-right close (X) button — only way to dismiss
                            if (!isDownloadingUpdate) {
                                FilledTonalIconButton(
                                    onClick = { AppUpdater.showUpdateScreen.value = false },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(44.dp)
                                ) {
                                    Symbol(
                                        icon = R.drawable.close_24px,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        size = 22.dp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 56.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                val update = pendingUpdate
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Spacer(Modifier.height(36.dp))
                                    Box(
                                        modifier = Modifier.size(148.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(148.dp)
                                                .rotate(waveRotation)
                                                .clip(MaterialShapes.Cookie9Sided.toShape())
                                                .background(
                                                    if (update != null) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.tertiaryContainer
                                                )
                                        )
                                        Symbol(
                                            icon = if (isCheckingUpdate) R.drawable.refresh_24px
                                            else if (update != null) R.drawable.download_24px
                                            else R.drawable.check_24px,
                                            color = if (update != null) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onTertiaryContainer,
                                            size = 56.dp
                                        )
                                    }

                                    Spacer(Modifier.height(32.dp))
                                    Text(
                                        text = when {
                                            isCheckingUpdate -> "Checking for updates..."
                                            update != null -> "Update available"
                                            else -> "You're up to date!"
                                        },
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = when {
                                            isCheckingUpdate -> "Contacting GitHub Releases..."
                                            update != null -> "${update.versionTag} is ready to install"
                                            else -> "Ehsaanplay v${BuildConfig.VERSION_NAME} is the latest version."
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (update != null) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    if (isDownloadingUpdate) {
                                        Spacer(Modifier.height(36.dp))
                                        LinearWavyProgressIndicator(
                                            progress = { downloadProgress },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "Downloading... ${(downloadProgress * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (update != null && !isCheckingUpdate) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Button(
                                            enabled = !isDownloadingUpdate,
                                            onClick = {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(update.releasePageUrl))
                                                )
                                            },
                                            shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                            ),
                                            modifier = Modifier
                                                .weight(0.42f)
                                                .height(54.dp)
                                        ) {
                                            Text("Release")
                                        }

                                        Button(
                                            enabled = !isDownloadingUpdate,
                                            onClick = {
                                                isDownloadingUpdate = true
                                                downloadProgress = 0f
                                                scope.launch {
                                                    AppUpdater.downloadAndInstall(
                                                        context = context,
                                                        downloadUrl = update.apkDownloadUrl,
                                                        onProgress = { progress -> downloadProgress = progress },
                                                        onError = { msg ->
                                                            isDownloadingUpdate = false
                                                            SnackbarManager.show(msg)
                                                        }
                                                    )
                                                    isDownloadingUpdate = false
                                                    AppUpdater.showUpdateScreen.value = false
                                                }
                                            },
                                            shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 28.dp, bottomEnd = 28.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier
                                                .weight(0.58f)
                                                .height(54.dp)
                                        ) {
                                            Text(if (isDownloadingUpdate) "Downloading..." else "Download")
                                        }
                                    }
                                } else if (!isCheckingUpdate) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse("https://github.com/ehsaanullah0/ehsaanplay-native/releases")
                                                    )
                                                )
                                            },
                                            shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                            ),
                                            modifier = Modifier
                                                .weight(0.45f)
                                                .height(54.dp)
                                        ) {
                                            Text("Releases")
                                        }

                                        Button(
                                            onClick = { AppUpdater.showUpdateScreen.value = false },
                                            shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 28.dp, bottomEnd = 28.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            ),
                                            modifier = Modifier
                                                .weight(0.55f)
                                                .height(54.dp)
                                        ) {
                                            Text("Close")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
