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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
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
import androidx.compose.ui.graphics.Shape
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
    val badgeShape: Shape,
    val iconTint: Color = Color.White
)

private data class ChangelogVersion(
    val version: String,
    val items: List<ChangelogItem>
)

private val ehsaanplayChangelog = listOf(
    ChangelogVersion(
        version = "v1.1.0",
        items = listOf(
            ChangelogItem(
                title = "Fixed Search & Combined Results",
                description = "Fixed built-in API deserialization in release builds and combined Movie & TV search into one screen.",
                icon = R.drawable.search_24px,
                badgeColor = Color(0xFF1E8E3E),
                badgeShape = CircleShape
            ),
            ChangelogItem(
                title = "Live API Key Tester",
                description = "Redesigned the API section to match Settings with a live Test button for TMDB and OMDb keys.",
                icon = R.drawable.settings_24px,
                badgeColor = Color(0xFF0077B6),
                badgeShape = CutCornerShape(10.dp)
            ),
            ChangelogItem(
                title = "Ehsaanplay Home Branding",
                description = "Updated the top-left header on the home screen to display Ehsaanplay.",
                icon = R.drawable.home_filled_24px,
                badgeColor = Color(0xFF6C63FF),
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
            ),
            ChangelogItem(
                title = "Varied Changelog Shapes",
                description = "Compact, distinct badge shapes for each changelog entry.",
                icon = R.drawable.star_24px,
                badgeColor = Color(0xFF4F5D75),
                badgeShape = RoundedCornerShape(12.dp)
            )
        )
    ),
    ChangelogVersion(
        version = "v1.9.0",
        items = listOf(
            ChangelogItem(
                title = "AMOLED Black Mode",
                description = "Added a true black toggle in Settings for deeper contrast on OLED displays.",
                icon = R.drawable.palette_24px,
                badgeColor = Color(0xFF1E8E3E),
                badgeShape = CircleShape
            ),
            ChangelogItem(
                title = "New Episodes & Seasons Grid",
                description = "Replaced the carousel with a clean 2-column episode grid with counts and Mark All.",
                icon = R.drawable.tv_24px,
                badgeColor = Color(0xFF6C63FF),
                badgeShape = CutCornerShape(10.dp)
            ),
            ChangelogItem(
                title = "Separated Circular Action Button",
                description = "Separated the circular search/add button from the bottom navigation pill.",
                icon = R.drawable.add_24px,
                badgeColor = Color(0xFF4F5D75),
                badgeShape = RoundedCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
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
                badgeColor = Color(0xFF2E7D32),
                badgeShape = RoundedCornerShape(12.dp)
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
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(item.badgeShape)
                                        .background(item.badgeColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Symbol(
                                        icon = item.icon,
                                        color = item.iconTint,
                                        size = 20.dp
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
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
