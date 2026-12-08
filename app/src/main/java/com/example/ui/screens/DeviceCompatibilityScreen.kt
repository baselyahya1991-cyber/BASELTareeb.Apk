package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.device.CompatibilityVerdict
import com.example.core.device.DeviceInspectionResult
import com.example.core.device.SamsungDeviceInspector
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.DeviceCompatibilityStatus
import com.example.data.model.DeviceEntry
import com.example.data.model.LocalizationMethod
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.RoyalNavy950
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber

@Composable
fun DeviceCompatibilityScreen(
    inspection: DeviceInspectionResult,
    devicesState: UiState<List<DeviceEntry>>,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var selectedFamily by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val adbCommand = "adb shell settings put system system_locales ar-SA && adb reboot"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = strings.deviceTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Detected Device Hardware Card
        item {
            val verdictColor = when (inspection.compatibilityVerdict) {
                CompatibilityVerdict.FULL_SAMSUNG_COMPATIBLE -> VerifiedGreen
                CompatibilityVerdict.SAMSUNG_REQUIRES_ADB_LOCALE -> WarningAmber
                CompatibilityVerdict.PARTIAL_NON_SAMSUNG_ANDROID -> WarningAmber
                CompatibilityVerdict.LEGACY_ANDROID_UNSUPPORTED -> ErrorCrimson
            }
            val verdictText = when (inspection.compatibilityVerdict) {
                CompatibilityVerdict.FULL_SAMSUNG_COMPATIBLE ->
                    if (isAr) "سامسونج متوافق بالكامل" else "Full Samsung Compatibility"
                CompatibilityVerdict.SAMSUNG_REQUIRES_ADB_LOCALE ->
                    if (isAr) "سامسونج — يتطلب تفعيل التعريب أو متجر الثيمات" else "Samsung — Requires Store/ADB"
                CompatibilityVerdict.PARTIAL_NON_SAMSUNG_ANDROID ->
                    if (isAr) "جهاز أندرويد غير سامسونج (توافق جزئي)" else "Non-Samsung Android (Partial)"
                CompatibilityVerdict.LEGACY_ANDROID_UNSUPPORTED ->
                    if (isAr) "إصدار أندرويد أقدم من 11" else "Android < 11 Unsupported"
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalNavy900),
                border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.PhoneAndroid, null, tint = ChampagneGold400)
                            Text(
                                text = strings.yourDeviceCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StatusBadge(
                            text = verdictText,
                            containerColor = verdictColor.copy(alpha = 0.22f),
                            contentColor = verdictColor
                        )
                    }
                    DeviceSpecRow(strings.manufacturerLabel, inspection.manufacturer)
                    DeviceSpecRow(strings.modelLabel, "${inspection.model} (${inspection.deviceCode})")
                    DeviceSpecRow(strings.androidLabel, inspection.androidVersionLabel)
                    DeviceSpecRow(strings.oneUiLabel, inspection.oneUiVersion)
                    DeviceSpecRow(strings.resolutionLabel, inspection.screenResolution)
                    DeviceSpecRow(
                        strings.galaxyThemesStatusLabel,
                        if (inspection.isGalaxyThemesInstalled) strings.installedYes else strings.installedNo
                    )
                }
            }
        }

        // Genuine Arabic System Localization Engine (Honest, Non-Root Methods)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Language, null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = strings.localizationEngineTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isAr) {
                            "الفرق التقني الحقيقي: ثيمات Galaxy Themes تغير المظهر والأيقونات والألوان فقط ولا تترجم نصوص نظام التشغيل. لتعريب لغة النظام بدون روت على أندرويد 11-16، استخدم إحدى الطريقتين الموثقتين أدناه:"
                        } else {
                            "Technical Distinction: Galaxy Themes customize visuals (icons, colors, panels) and do not translate OS system strings. For genuine rootless Arabic OS localization on Android 11-16, use the verified methods below:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { SamsungDeviceInspector.openSystemLanguageSettings(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold500,
                            contentColor = RoyalNavy950
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_system_languages_button")
                    ) {
                        Icon(Icons.Rounded.Language, null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.openSystemLanguagesBtn, fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalNavy950,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Terminal, null, tint = ChampagneGold400)
                                Text(
                                    text = if (isAr) "أمر التعريب عبر التصحيح اللاسلكي (بدون روت)" else "Wireless ADB Locale Command (No Root)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold400
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = adbCommand,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(adbCommand))
                                feedback = strings.copiedMsg
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_adb_command_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.copyAdbCommandBtn, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { SamsungDeviceInspector.openDeveloperOptions(context) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_dev_options_button")
                        ) {
                            Icon(Icons.Rounded.DeveloperMode, null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.openDevOptionsBtn, maxLines = 1)
                        }
                    }

                    if (feedback != null) {
                        Text(feedback!!, color = VerifiedGreen, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Device Compatibility Database Header + Family Filter
        item {
            Text(
                text = strings.deviceDatabaseTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            val families = listOf("S", "A", "Note", "M", "Z")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedFamily == null,
                        onClick = { selectedFamily = null },
                        label = { Text(strings.allCategories) }
                    )
                }
                items(families) { fam ->
                    FilterChip(
                        selected = selectedFamily == fam,
                        onClick = { selectedFamily = if (selectedFamily == fam) null else fam },
                        label = { Text("Galaxy $fam") }
                    )
                }
            }
        }

        when (devicesState) {
            is UiState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(devicesState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val filtered = devicesState.data.filter {
                    selectedFamily == null || it.family.equals(selectedFamily, ignoreCase = true)
                }
                items(filtered, key = { it.id }) { device ->
                    val status = DeviceCompatibilityStatus.safeParse(device.compatibilityStatus)
                    val method = LocalizationMethod.safeParse(device.localizationMethod)
                    val badgeColor = when (status) {
                        DeviceCompatibilityStatus.VERIFIED -> VerifiedGreen
                        DeviceCompatibilityStatus.PARTIAL -> WarningAmber
                        DeviceCompatibilityStatus.NEEDS_ADB_LOCALE -> ChampagneGold500
                        DeviceCompatibilityStatus.UNSUPPORTED -> ErrorCrimson
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = device.modelName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(
                                    text = if (isAr) status.labelAr else status.labelEn,
                                    containerColor = badgeColor.copy(alpha = 0.16f),
                                    contentColor = badgeColor
                                )
                            }
                            Text(
                                text = "${device.modelCode} • Android ${device.minAndroidVersion}-${device.maxAndroidVersion} • ${device.supportedOneUi}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${if (isAr) "طريقة التعريب:" else "Method:"} ${if (isAr) method.labelAr else method.labelEn}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isAr) device.notesAr else device.notesEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneGold400,
            fontWeight = FontWeight.SemiBold
        )
    }
}
