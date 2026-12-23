package com.ehsaan.play.core.prefs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import com.ehsaan.play.core.utils.PreferencesHelper
import com.ehsaan.play.core.ui.theme.ThemeVariantType

object AppPrefs {
    private val _appTheme = mutableStateOf("System")
    private val _themeColor = mutableStateOf("#2196f3")
    private val _isCustomTheme = mutableStateOf(false)
    private val _useDynamicColor = mutableStateOf(true)
    private val _isAmoledBlack = mutableStateOf(false)
    private val _reduceAnimations = mutableStateOf(false)
    private val _autoUpdateEnabled = mutableStateOf(true)
    private val _useGridView = mutableStateOf(true)
    private val _useListGridView = mutableStateOf(true)
    private val _onlineArtworkOnly = mutableStateOf(false)
    private val _hideBottomNavLabels = mutableStateOf(false)
    private val _defaultTab = mutableStateOf("Home")
    private val _customTmdbApiKey = mutableStateOf("")
    private val _omdbApiKey = mutableStateOf("")

    private val _themeVariant =
        mutableStateOf(ThemeVariantType.EXPRESSIVE)

    fun customTmdbApiKeyValue(): String = _customTmdbApiKey.value.trim()
    fun omdbApiKeyValue(): String = _omdbApiKey.value.trim()
    fun reduceAnimationsValue(): Boolean = _reduceAnimations.value
    fun onlineArtworkOnlyValue(): Boolean = _onlineArtworkOnly.value

    fun initPrefs(context: Context) {
        PreferencesHelper.init(context)

        _appTheme.value =
            PreferencesHelper.getString("app_theme") ?: "System"
        _themeColor.value = PreferencesHelper.getString("theme_color") ?: "#2196f3"
        _isCustomTheme.value = PreferencesHelper.getBool("isCustomTheme") ?: false
        _useDynamicColor.value = PreferencesHelper.getBool("useDynamicColor") ?: true
        _isAmoledBlack.value = PreferencesHelper.getBool("isAmoledBlack") ?: false
        _reduceAnimations.value = PreferencesHelper.getBool("reduceAnimations") ?: false
        _autoUpdateEnabled.value = PreferencesHelper.getBool("autoUpdateEnabled") ?: true
        _useGridView.value = PreferencesHelper.getBool("useGridView") ?: true
        _useListGridView.value = PreferencesHelper.getBool("useListGridView") ?: true
        _onlineArtworkOnly.value = PreferencesHelper.getBool("onlineArtworkOnly") ?: false
        _hideBottomNavLabels.value = PreferencesHelper.getBool("hideBottomNavLabels") ?: false
        _themeVariant.value =
            PreferencesHelper.getString("theme_variant")
                ?.let {
                    runCatching { ThemeVariantType.valueOf(it) }.getOrNull()
                }
                ?: ThemeVariantType.EXPRESSIVE
        _defaultTab.value = PreferencesHelper.getString("default_tab") ?: "Home"
        _customTmdbApiKey.value = PreferencesHelper.getString("custom_tmdb_api_key") ?: ""
        _omdbApiKey.value = PreferencesHelper.getString("omdb_api_key") ?: ""
    }

    @Composable
    fun state(): AppPrefsState = AppPrefsState(
        appTheme = _appTheme.value,
        setAppTheme = {
            _appTheme.value = it
            PreferencesHelper.setString("app_theme", it)
        },

        themeColor = _themeColor.value,
        setThemeColor = {
            _themeColor.value = it
            PreferencesHelper.setString("theme_color", it)
        },

        isCustomTheme = _isCustomTheme.value,
        useCustomTheme = {
            _isCustomTheme.value = it
            PreferencesHelper.setBool("isCustomTheme", it)
        },

        useDynamicColor = _useDynamicColor.value,
        setDynamicColor = {
            _useDynamicColor.value = it
            PreferencesHelper.setBool("useDynamicColor", it)
        },

        isAmoledBlack = _isAmoledBlack.value,
        setAmoledBlack = {
            _isAmoledBlack.value = it
            PreferencesHelper.setBool("isAmoledBlack", it)
        },

        reduceAnimations = _reduceAnimations.value,
        setReduceAnimations = {
            _reduceAnimations.value = it
            PreferencesHelper.setBool("reduceAnimations", it)
        },

        autoUpdateEnabled = _autoUpdateEnabled.value,
        setAutoUpdateEnabled = {
            _autoUpdateEnabled.value = it
            PreferencesHelper.setBool("autoUpdateEnabled", it)
        },

        useGridView = _useGridView.value,
        setUseGridView = {
            _useGridView.value = it
            PreferencesHelper.setBool("useGridView", it)
        },

        useListGridView = _useListGridView.value,
        setUseListGridView = {
            _useListGridView.value = it
            PreferencesHelper.setBool("useListGridView", it)
        },

        onlineArtworkOnly = _onlineArtworkOnly.value,
        setOnlineArtworkOnly = {
            _onlineArtworkOnly.value = it
            PreferencesHelper.setBool("onlineArtworkOnly", it)
        },

        hideBottomNavLabels = _hideBottomNavLabels.value,
        setHideBottomNavLabels = {
            _hideBottomNavLabels.value = it
            PreferencesHelper.setBool("hideBottomNavLabels", it)
        },

        themeVariant = _themeVariant.value,
        setThemeVariant = {
            _themeVariant.value = it
            PreferencesHelper.setString("theme_variant", it.name)
        },

        defaultTab = _defaultTab.value,
        setDefaultTab = {
            _defaultTab.value = it
            PreferencesHelper.setString("default_tab", it)
        },

        customTmdbApiKey = _customTmdbApiKey.value,
        setCustomTmdbApiKey = {
            _customTmdbApiKey.value = it
            PreferencesHelper.setString("custom_tmdb_api_key", it)
        },

        omdbApiKey = _omdbApiKey.value,
        setOmdbApiKey = {
            _omdbApiKey.value = it
            PreferencesHelper.setString("omdb_api_key", it)
        }
    )
}
