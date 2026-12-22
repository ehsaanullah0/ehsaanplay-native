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
import androidx.compose.ui.Modifier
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
}