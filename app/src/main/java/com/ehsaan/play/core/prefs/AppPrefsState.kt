package com.ehsaan.play.core.prefs

import com.ehsaan.play.core.ui.theme.ThemeVariantType

data class AppPrefsState(
    val appTheme: String,
    val setAppTheme: (String) -> Unit,

    val themeColor: String,
    val setThemeColor: (String) -> Unit,

    val isCustomTheme: Boolean,
    val useCustomTheme: (Boolean) -> Unit,

    val useDynamicColor: Boolean,
    val setDynamicColor: (Boolean) -> Unit,

    val isAmoledBlack: Boolean,
    val setAmoledBlack: (Boolean) -> Unit,

    val reduceAnimations: Boolean,
    val setReduceAnimations: (Boolean) -> Unit,

    val autoUpdateEnabled: Boolean,
    val setAutoUpdateEnabled: (Boolean) -> Unit,

    val useGridView: Boolean,
    val setUseGridView: (Boolean) -> Unit,

    val useListGridView: Boolean,
    val setUseListGridView: (Boolean) -> Unit,

    val onlineArtworkOnly: Boolean,
    val setOnlineArtworkOnly: (Boolean) -> Unit,

    val hideBottomNavLabels: Boolean,
    val setHideBottomNavLabels: (Boolean) -> Unit,

    val themeVariant: ThemeVariantType,
    val setThemeVariant: (ThemeVariantType) -> Unit,

    val defaultTab: String,
    val setDefaultTab: (String) -> Unit,

    val customTmdbApiKey: String,
    val setCustomTmdbApiKey: (String) -> Unit,

    val omdbApiKey: String,
    val setOmdbApiKey: (String) -> Unit
)
