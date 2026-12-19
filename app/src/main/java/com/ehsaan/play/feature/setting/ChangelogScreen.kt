package com.ehsaan.play.feature.setting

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ehsaan.play.R
import com.ehsaan.play.core.ui.components.NavigateUpBtn
import com.ehsaan.play.core.ui.components.Symbol

private data class ChangelogItem(
    val title: String,
    val description: String,
    val icon: Int,
    val badgeColor: Color,
    val iconTint: Color = Color.White
)

private data class ChangelogVersion(
    val version: String,
    val items: List<ChangelogItem>
)

private val ehsaanplayChangelog = listOf(
    ChangelogVersion(
        version = "v1.9.0",
        items = listOf(
            ChangelogItem(
                title = "AMOLED Black Mode",
                description = "Added a true black toggle in Settings for deeper contrast on OLED displays.",
                icon = R.drawable.palette_24px,
                badgeColor = Color(0xFF1E8E3E)
            ),
            ChangelogItem(
                title = "Custom API Keys",
                description = "Added optional TMDB and OMDb (fallback) API key input fields in Settings.",
                icon = R.drawable.settings_24px,
                badgeColor = Color(0xFF0077B6)
            ),
            ChangelogItem(
                title = "New Episodes & Seasons Grid",
                description = "Replaced the carousel with a clean 2-column episode grid with counts and Mark All.",
                icon = R.drawable.tv_24px,
                badgeColor = Color(0xFF6C63FF)
            ),
            ChangelogItem(
                title = "Separated Circular Action Button",
                description = "Separated the circular search/add button from the bottom navigation pill.",
                icon = R.drawable.add_24px,
                badgeColor = Color(0xFF4F5D75)
            ),
            ChangelogItem(
                title = "Adaptive App Icon & Changelog",
                description = "Refined adaptive icon padding and added this full-screen What's New page.",
                icon = R.drawable.star_24px,
                badgeColor = Color(0xFF2E7D32)
            )
        )
    ),
    ChangelogVersion(
        version = "v1.8.0",
        items = listOf(
            ChangelogItem(
                title = "Ehsaanplay Identity",
                description = "Rebranded the app to Ehsaanplay with package name com.ehsaan.play.",
                icon = R.drawable.movie_24px,
                badgeColor = Color(0xFF1E8E3E)
            ),
            ChangelogItem(
                title = "Redesigned Home Screen",
                description = "Added the Your library summary card, stat pills, and Recently added carousel.",
                icon = R.drawable.home_filled_24px,
                badgeColor = Color(0xFF4F5D75)
            )
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangelogScreen(navController: NavController) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = {},
                navigationIcon = { NavigateUpBtn(navController) }
            )
        }
    ) { paddingValues ->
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
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "See recent features and improvements",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            ehsaanplayChangelog.forEach { release ->
                Text(
                    text = release.version,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4CAF50)
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    release.items.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(item.badgeColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Symbol(
                                        icon = item.icon,
                                        color = item.iconTint,
                                        size = 26.dp
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
