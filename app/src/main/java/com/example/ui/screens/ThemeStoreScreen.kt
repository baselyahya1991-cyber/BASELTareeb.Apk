package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackage
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.components.ThemePreviewImage
import com.example.ui.theme.ChampagneGold500

@Composable
fun ThemeStoreScreen(
    themesState: UiState<List<ThemePackage>>,
    onThemeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ThemeCategory?>(null) }
    var selectedAndroidVersion by remember { mutableStateOf<Int?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = strings.storeTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = strings.cancelBtn)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_search_input")
            )
            Spacer(Modifier.height(10.dp))

            // Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.allCategories) }
                    )
                }
                items(ThemeCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = if (selectedCategory == category) null else category
                        },
                        label = { Text(if (isAr) category.titleAr else category.titleEn) }
                    )
                }
            }

            // Android Version Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedAndroidVersion == null,
                        onClick = { selectedAndroidVersion = null },
                        label = { Text(strings.allAndroidVersions) }
                    )
                }
                items((11..16).toList()) { ver ->
                    FilterChip(
                        selected = selectedAndroidVersion == ver,
                        onClick = {
                            selectedAndroidVersion = if (selectedAndroidVersion == ver) null else ver
                        },
                        label = { Text("${strings.androidVersionPrefix} $ver") }
                    )
                }
            }
        }

        when (themesState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(themesState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val filteredThemes by remember(themesState.data, searchQuery, selectedCategory, selectedAndroidVersion) {
                    derivedStateOf {
                        themesState.data.filter { theme ->
                            val matchesSearch = searchQuery.isBlank() ||
                                theme.titleAr.contains(searchQuery, ignoreCase = true) ||
                                theme.titleEn.contains(searchQuery, ignoreCase = true) ||
                                theme.supportedOneUi.contains(searchQuery, ignoreCase = true)
                            val matchesCategory = selectedCategory == null ||
                                theme.category == selectedCategory!!.name
                            val matchesAndroid = selectedAndroidVersion == null ||
                                (selectedAndroidVersion!!.toLong() in theme.minAndroidVersion..theme.maxAndroidVersion)
                            matchesSearch && matchesCategory && matchesAndroid
                        }
                    }
                }

                if (filteredThemes.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.Palette,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(strings.noThemesFound, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredThemes, key = { it.id }) { theme ->
                            ThemeCatalogCard(
                                theme = theme,
                                isArabic = isAr,
                                onClick = { onThemeSelected(theme.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeCatalogCard(
    theme: ThemePackage,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    val category = ThemeCategory.safeParse(theme.category)
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.id}")
    ) {
        Column {
            ThemePreviewImage(
                theme = theme,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) theme.titleAr else theme.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    StatusBadge(
                        text = "v${theme.version}",
                        containerColor = ChampagneGold500.copy(alpha = 0.22f),
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isArabic) theme.descriptionAr else theme.descriptionEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = if (isArabic) category.titleAr else category.titleEn,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    StatusBadge(
                        text = "${theme.sizeMb} MB",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val hasStoreLink = com.example.core.device.SamsungDeviceInspector
                        .extractContentId(theme.galaxyStoreUrl) != null
                    StatusBadge(
                        text = if (hasStoreLink) {
                            if (isArabic) "Galaxy Themes" else "Galaxy Themes"
                        } else {
                            if (isArabic) "حزمة Studio" else "Studio Kit"
                        },
                        containerColor = if (hasStoreLink) {
                            com.example.ui.theme.VerifiedGreen.copy(alpha = 0.18f)
                        } else {
                            ChampagneGold500.copy(alpha = 0.2f)
                        },
                        contentColor = if (hasStoreLink) {
                            com.example.ui.theme.VerifiedGreen
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${theme.supportedOneUi} • ${theme.supportedFamilies.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
