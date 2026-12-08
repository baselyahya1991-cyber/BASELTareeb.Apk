package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.BrandConfig
import com.example.data.repository.UserSettings
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.ThemeAppearance

@Composable
fun SettingsScreen(
    settings: UserSettings,
    userEmail: String,
    userDisplayName: String,
    isAdmin: Boolean,
    brandConfig: BrandConfig,
    onLanguageChange: (AppLanguage) -> Unit,
    onAppearanceChange: (ThemeAppearance) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onOpenDeveloper: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    var activeDialog by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // User Account Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Person, null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(userDisplayName.ifBlank { "BASEL User" }, fontWeight = FontWeight.Bold)
                        Text(userEmail, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = ErrorCrimson)
                        Spacer(Modifier.width(4.dp))
                        Text(strings.signOut, color = ErrorCrimson)
                    }
                }
            }
        }

        // Owner Admin Panel Entry (Strictly gated by verified owner/admin)
        if (isAdmin) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalNavy900),
                    border = BorderStroke(1.dp, ChampagneGold500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAdminPanel)
                        .testTag("settings_admin_entry")
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, null, tint = ChampagneGold400)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.ownerAdminEntry,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "إدارة الثيمات، الأجهزة، الإعلانات، والمستخدمين" else "Manage themes, devices, alerts & users",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold400
                            )
                        }
                    }
                }
            }
        }

        // Language Selection
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Language, null)
                        Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = settings.language == AppLanguage.AR,
                            onClick = { onLanguageChange(AppLanguage.AR) },
                            label = { Text("العربية (RTL)") },
                            modifier = Modifier.testTag("lang_ar_chip")
                        )
                        FilterChip(
                            selected = settings.language == AppLanguage.EN,
                            onClick = { onLanguageChange(AppLanguage.EN) },
                            label = { Text("English (LTR)") },
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                    }
                }
            }
        }

        // Theme Appearance
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.DarkMode, null)
                        Text(strings.appearanceSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.appearance == ThemeAppearance.SYSTEM,
                            onClick = { onAppearanceChange(ThemeAppearance.SYSTEM) },
                            label = { Text(strings.appearanceSystem) }
                        )
                        FilterChip(
                            selected = settings.appearance == ThemeAppearance.DARK,
                            onClick = { onAppearanceChange(ThemeAppearance.DARK) },
                            label = { Text(strings.appearanceDark) }
                        )
                        FilterChip(
                            selected = settings.appearance == ThemeAppearance.LIGHT,
                            onClick = { onAppearanceChange(ThemeAppearance.LIGHT) },
                            label = { Text(strings.appearanceLight) }
                        )
                    }
                }
            }
        }

        // Toggles: Notifications & Wi-Fi Only
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Notifications, null)
                            Text(strings.notificationsSetting, style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = onNotificationsChange
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Wifi, null)
                            Text(strings.wifiOnlySetting, style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(
                            checked = settings.wifiOnlyDownloads,
                            onCheckedChange = onWifiOnlyChange
                        )
                    }
                }
            }
        }

        // Legal & About Links
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    SettingsActionRow(
                        title = strings.developerTitle,
                        icon = Icons.Rounded.Person,
                        onClick = onOpenDeveloper
                    )
                    SettingsActionRow(
                        title = strings.aboutAppSetting,
                        icon = Icons.Rounded.Info,
                        onClick = { activeDialog = "about" }
                    )
                    SettingsActionRow(
                        title = strings.privacyPolicySetting,
                        icon = Icons.Rounded.PrivacyTip,
                        onClick = { activeDialog = "privacy" }
                    )
                    SettingsActionRow(
                        title = strings.termsSetting,
                        icon = Icons.Rounded.Description,
                        onClick = { activeDialog = "terms" }
                    )
                }
            }
        }
    }

    if (activeDialog != null) {
        val (title, body) = when (activeDialog) {
            "about" -> strings.aboutAppSetting to (
                if (isAr) {
                    "BASEL Arabic — منصة باسل الشرعاوي الرسمية لثيمات Samsung One UI العربية والتعريب الموثوق.\nالإصدار: 1.0.0\nالمطور: ${brandConfig.developerNameAr} (${brandConfig.developerNameEn})"
                } else {
                    "BASEL Arabic — Official Samsung One UI Arabic themes & localization platform.\nVersion: 1.0.0\nDeveloper: ${brandConfig.developerNameAr} (${brandConfig.developerNameEn})"
                }
                )
            "privacy" -> strings.privacyPolicySetting to (
                if (isAr) {
                    "يحترم تطبيق BASEL Arabic خصوصيتك. تُستخدم بيانات حساب Google فقط للمزامنة الآمنة لعمليات التنزيل والتحقق عبر Firebase Firestore ولا يتم بيعها أو مشاركتها مع أي طرف ثالث."
                } else {
                    "BASEL Arabic respects your privacy. Google Sign-In data is used solely to secure your download records and sync verified theme metadata via Firebase Firestore. No personal data is sold or shared."
                }
                )
            else -> strings.termsSetting to (
                if (isAr) {
                    "تُوزّع حزم BASEL Arabic حصرياً عبر الآليات المعتمدة من أندرويد وسامسونج. تقع مسؤولية مراجعة توافق الجهاز واتباع دليل التثبيت الموثق على عاتق المستخدم."
                } else {
                    "BASEL Arabic theme projects and localization guides are provided via legitimate Android and Samsung mechanisms. Always verify SHA-256 checksums and device compatibility prior to applying packages."
                }
                )
        }
        AlertDialog(
            onDismissRequest = { activeDialog = null },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(body) },
            confirmButton = {
                TextButton(onClick = { activeDialog = null }) {
                    Text(strings.closeBtn)
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.secondary)
        Text(title, style = MaterialTheme.typography.bodyLarge)
    }
}
