package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.PersonPin
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.device.DeviceInspectionResult
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.Announcement
import com.example.data.model.BrandConfig
import com.example.data.model.ThemePackage
import com.example.data.model.UiState
import com.example.ui.components.BaselBrandLogo
import com.example.ui.components.StatusBadge
import com.example.ui.components.ThemePreviewImage
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.RoyalNavy800
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.RoyalNavy950
import com.example.ui.theme.VerifiedGreen

@Composable
fun HomeDashboardScreen(
    themesState: UiState<List<ThemePackage>>,
    announcementsState: UiState<List<Announcement>>,
    brandConfig: BrandConfig,
    deviceInspection: DeviceInspectionResult,
    isAdmin: Boolean,
    onOpenStore: () -> Unit,
    onOpenThemeDetails: (String) -> Unit,
    onOpenCompatibility: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenDeveloper: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Welcome Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = RoyalNavy900)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_basel_royal_1796735267557),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(26.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        RoyalNavy950.copy(alpha = 0.92f),
                                        RoyalNavy900.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            BaselBrandLogo(size = 56.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.developerLabel} ${brandConfig.developerNameAr}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold400
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = strings.welcomeBack,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.brandTagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onOpenStore,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold500,
                                    contentColor = RoyalNavy950
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("home_start_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.startExplore, fontWeight = FontWeight.Bold)
                            }
                            StatusBadge(
                                text = "${deviceInspection.manufacturer} • ${deviceInspection.oneUiVersion}",
                                containerColor = RoyalNavy800,
                                contentColor = ChampagneGold400
                            )
                        }
                    }
                }
            }
        }

        // Announcements
        if (announcementsState is UiState.Success && announcementsState.data.isNotEmpty()) {
            item {
                Text(
                    text = strings.announcementsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                announcementsState.data.take(2).forEach { ann ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) ann.titleAr else ann.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isAr) ann.bodyAr else ann.bodyEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Shortcuts Grid
        item {
            Text(
                text = strings.quickShortcuts,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShortcutTile(
                        title = strings.shortcutCompatibility,
                        icon = Icons.Rounded.PhoneAndroid,
                        onClick = onOpenCompatibility,
                        modifier = Modifier.weight(1f).testTag("shortcut_compatibility")
                    )
                    ShortcutTile(
                        title = strings.shortcutDownloads,
                        icon = Icons.Rounded.DownloadForOffline,
                        onClick = onOpenDownloads,
                        modifier = Modifier.weight(1f).testTag("shortcut_downloads")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShortcutTile(
                        title = strings.shortcutGuide,
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        onClick = onOpenGuide,
                        modifier = Modifier.weight(1f).testTag("shortcut_guide")
                    )
                    ShortcutTile(
                        title = strings.shortcutDeveloper,
                        icon = Icons.Rounded.PersonPin,
                        onClick = onOpenDeveloper,
                        modifier = Modifier.weight(1f).testTag("shortcut_developer")
                    )
                }
                if (isAdmin) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalNavy900),
                        border = BorderStroke(1.dp, ChampagneGold500),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAdmin)
                            .testTag("shortcut_admin_panel")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, null, tint = ChampagneGold400)
                                Column {
                                    Text(
                                        text = strings.shortcutAdmin,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = brandConfig.developerNameAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGold400
                                    )
                                }
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = ChampagneGold400)
                        }
                    }
                }
            }
        }

        // Featured Themes Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.featuredThemes,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.allCategories,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.clickable(onClick = onOpenStore)
                )
            }
            Spacer(Modifier.height(10.dp))
            when (themesState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Text(themesState.message, color = MaterialTheme.colorScheme.error)
                }
                is UiState.Success -> {
                    val featured = themesState.data.filter { it.featured }.ifEmpty { themesState.data }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(featured, key = { it.id }) { theme ->
                            FeaturedThemeCard(
                                theme = theme,
                                isArabic = isAr,
                                onClick = { onOpenThemeDetails(theme.id) }
                            )
                        }
                    }
                }
            }
        }

        // Latest Themes List
        if (themesState is UiState.Success) {
            item {
                Text(
                    text = strings.latestThemes,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(themesState.data.take(3), key = { "latest_${it.id}" }) { theme ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThemeDetails(theme.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThemePreviewImage(
                            theme = theme,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) theme.titleAr else theme.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${theme.supportedOneUi} • ${theme.sizeMb} MB",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(
                                    text = "Android ${theme.minAndroidVersion}-${theme.maxAndroidVersion}",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                StatusBadge(
                                    text = "v${theme.version}",
                                    containerColor = ChampagneGold500.copy(alpha = 0.2f),
                                    contentColor = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Icon(Icons.Rounded.Verified, null, tint = VerifiedGreen)
                    }
                }
            }
        }

        // Supported Android Versions
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.supportedAndroidTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items((11..16).toList()) { ver ->
                            StatusBadge(
                                text = "${strings.androidVersionPrefix} $ver",
                                containerColor = RoyalNavy900,
                                contentColor = ChampagneGold400
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
            .height(82.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeaturedThemeCard(
    theme: ThemePackage,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .width(240.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column {
            ThemePreviewImage(
                theme = theme,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isArabic) theme.titleAr else theme.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = theme.developerName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${theme.sizeMb} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Android ${theme.minAndroidVersion}-${theme.maxAndroidVersion}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
