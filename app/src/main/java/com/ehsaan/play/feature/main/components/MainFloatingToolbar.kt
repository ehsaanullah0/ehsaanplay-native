package com.ehsaan.play.feature.main.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarDefaults.ScreenOffset
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.motionScheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.ui.components.Symbol
import com.ehsaan.play.core.ui.components.Tooltip
import com.ehsaan.play.core.ui.navigation.NavRoutes
import com.ehsaan.play.feature.search.SearchType

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainFloatingToolbar(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit,
    navController: NavController,
    scrollBehavior: FloatingToolbarScrollBehavior
) {
    val labelList = listOf("Home", "Movies", "TV series")
    val unSelectedIcons = listOf(
        R.drawable.home_24px,
        R.drawable.movie_24px,
        R.drawable.tv_24px,
    )
    val selectedIcons = listOf(
        R.drawable.home_filled_24px,
        R.drawable.movie_filled_24px,
        R.drawable.tv_filled_24px,
    )

    val colorScheme = MaterialTheme.colorScheme
    val systemInsets = WindowInsets.systemBars.asPaddingValues()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = ScreenOffset,
                bottom = systemInsets.calculateBottomPadding() + ScreenOffset
            )
            .zIndex(1f),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Unified auto-hide on scroll for both navigation pill AND search button together
        Row(
            modifier = Modifier.graphicsLayer {
                translationY = -scrollBehavior.state.offset
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val isDark = colorScheme.surface.luminance() < 0.5f
            val pillBg = if (isDark) lerp(colorScheme.primaryContainer, Color.Black, 0.18f) else colorScheme.primaryContainer
            val searchBg = if (isDark) lerp(colorScheme.tertiaryContainer, Color.Black, 0.18f) else colorScheme.tertiaryContainer
            HorizontalFloatingToolbar(
                expandedShadowElevation = 2.dp,
                scrollBehavior = null,
                colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                    toolbarContainerColor = pillBg,
                    toolbarContentColor = colorScheme.onPrimaryContainer
                ),
                expanded = true,
                content = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        labelList.forEachIndexed { index, label ->
                            Tooltip(
                                label,
                                preferredPosition = TooltipAnchorPosition.Above,
                                spacing = 8.dp
                            ) {
                                ToggleButton(
                                    modifier = Modifier.height(40.dp),
                                    checked = selectedItem == index,
                                    onCheckedChange = { onItemSelected(index) },
                                    shapes = ToggleButtonDefaults.shapes(
                                        CircleShape,
                                        CircleShape,
                                        CircleShape
                                    ),
                                    colors = ToggleButtonDefaults.toggleButtonColors(
                                        containerColor = Color.Transparent,
                                        checkedContainerColor = colorScheme.primary
                                    ),
                                ) {
                                    Crossfade(selectedItem == index, label = "nav_icon") {
                                        if (it) Symbol(
                                            selectedIcons[index],
                                            color = colorScheme.onPrimary,
                                            size = 20.dp
                                        ) else Symbol(
                                            unSelectedIcons[index],
                                            color = colorScheme.onPrimaryContainer,
                                            size = 20.dp
                                        )
                                    }
                                    val hideLabels = com.ehsaan.play.core.prefs.LocalAppPrefs.current.hideBottomNavLabels
                                    AnimatedVisibility(
                                        visible = selectedItem == index && !hideLabels,
                                        enter = expandHorizontally(motionScheme.defaultSpatialSpec()),
                                        exit = shrinkHorizontally(motionScheme.defaultSpatialSpec())
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Clip,
                                            color = if (selectedItem == index) colorScheme.onPrimary else colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(start = ButtonDefaults.IconSpacing)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Rounded-square search button inspired by the Search screen
            Tooltip(
                if (selectedItem == 0) "Search" else if (selectedItem == 1) "Add movie" else "Add tv series",
                preferredPosition = TooltipAnchorPosition.Above,
                spacing = 8.dp
            ) {
                FilledIconButton(
                    modifier = Modifier.size(56.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = searchBg,
                        contentColor = colorScheme.onTertiaryContainer
                    ),
                    onClick = {
                        navController.navigate(NavRoutes.search(SearchType.MULTI))
                    },
                ) {
                    Symbol(
                        if (selectedItem == 0) R.drawable.search_24px else R.drawable.add_24px,
                        color = colorScheme.onTertiaryContainer,
                        size = 24.dp
                    )
                }
            }
        }
    }
}
