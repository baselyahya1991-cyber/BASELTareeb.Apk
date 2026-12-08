package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.device.DeviceInspectionResult
import com.example.core.device.GalaxyThemesLaunchOutcome
import com.example.core.device.SamsungDeviceInspector
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.DistributionStatus
import com.example.data.model.PackageFormat
import com.example.data.model.ThemePackage
import com.example.ui.components.OneUiInteractivePreview
import com.example.ui.components.PreviewMode
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.RoyalNavy950
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeDetailsScreen(
    theme: ThemePackage,
    deviceInspection: DeviceInspectionResult,
    downloadProgress: Float?,
    onBack: () -> Unit,
    onDownloadOrBuild: (ThemePackage) -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    val context = LocalContext.current

    var previewMode by remember { mutableStateOf(PreviewMode.SHOWCASE) }
    var storeStatusNote by remember { mutableStateOf<String?>(null) }

    val previewTabs = listOf(
        PreviewMode.SHOWCASE to strings.tabShowcase,
        PreviewMode.HOME_SCREEN to strings.tabHome,
        PreviewMode.LOCK_SCREEN to strings.tabLock,
        PreviewMode.ICONS_GRID to strings.tabIcons,
        PreviewMode.SETTINGS_UI to strings.tabSettings,
        PreviewMode.ARABIC_TEXT to strings.tabArabicText
    )

    val distStatus = DistributionStatus.safeParse(theme.distributionStatus)
    val pkgFormat = PackageFormat.safeParse(theme.packageFormat)
    val contentId = SamsungDeviceInspector.extractContentId(theme.galaxyStoreUrl)
    val deepLink = SamsungDeviceInspector.buildGalaxyThemeDeepLink(theme.galaxyStoreUrl)
    val isStorePublished = contentId != null
    val isAndroidCompatible = deviceInspection.androidMajorNumber.toLong() in
        theme.minAndroidVersion..theme.maxAndroidVersion

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(if (isAr) theme.titleAr else theme.titleEn, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Samsung Home Screen Pinch -> Themes -> Apply Integration Card (Primary Flow)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalNavy900),
                    border = BorderStroke(1.2.dp, ChampagneGold500.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.TouchApp, null, tint = ChampagneGold400)
                                Text(
                                    text = if (isAr) {
                                        "مسار التثبيت والتطبيق في سامسونج"
                                    } else {
                                        "Samsung Pinch-to-Themes Workflow"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampagneGold400,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            StatusBadge(
                                text = if (isStorePublished) {
                                    strings.galaxyThemesReadyBadge
                                } else {
                                    strings.partnerApprovalPendingBadge
                                },
                                containerColor = if (isStorePublished) {
                                    VerifiedGreen.copy(alpha = 0.22f)
                                } else {
                                    WarningAmber.copy(alpha = 0.22f)
                                },
                                contentColor = if (isStorePublished) VerifiedGreen else ChampagneGold400
                            )
                        }

                        Text(
                            text = if (isAr) {
                                "١) التثبيت عبر Galaxy Themes (أو حزمة GTS الموقعة للشريك)\n٢) العودة للشاشة الرئيسية -> حركة القرص بإصبعين\n٣) الثيمات (Themes) -> أغراضي (My Stuff) -> اختيار ثيم BASEL Arabic -> تطبيق (Apply)"
                            } else {
                                "1) Install via Galaxy Themes (or Partner-signed GTS APK)\n2) Return to Home Screen -> Two-finger pinch gesture\n3) Themes -> My Stuff -> Select BASEL Arabic theme -> Apply"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )

                        if (deepLink != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoyalNavy950,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = deepLink,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = ChampagneGold400,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val outcome = SamsungDeviceInspector.openGalaxyThemeContent(
                                    context = context,
                                    storeUrlOrContentId = theme.galaxyStoreUrl
                                )
                                storeStatusNote = when (outcome) {
                                    GalaxyThemesLaunchOutcome.OPENED_THEME_DETAIL_APP -> if (isAr) {
                                        "تم فتح صفحة الثيم داخل Samsung Galaxy Themes. اضغط تنزيل ثم عد للشاشة الرئيسية واستخدم القرص بإصبعين للتطبيق."
                                    } else {
                                        "Opened theme detail in Samsung Galaxy Themes. Tap Download, then return to Home Screen and pinch with two fingers to Apply."
                                    }
                                    GalaxyThemesLaunchOutcome.OPENED_THEME_STORE_CATALOG -> if (isAr) {
                                        "تم فتح Galaxy Themes. ملاحظة: لن يظهر هذا الثيم داخل Galaxy Themes إلا بعد اعتماد شريك سامسونج ورفعه عبر Seller Portal والتحقق على جهاز سامسونج حقيقي."
                                    } else {
                                        "Opened Galaxy Themes. Note: this theme only appears inside Galaxy Themes after Samsung Partner approval, Seller Portal upload, and verification on a real Samsung device."
                                    }
                                    GalaxyThemesLaunchOutcome.OPENED_WEB_FALLBACK -> if (isAr) {
                                        "تم فتح رابط المتجر عبر المتصفح."
                                    } else {
                                        "Opened Galaxy Themes web product link."
                                    }
                                    GalaxyThemesLaunchOutcome.NOT_AVAILABLE_ON_DEVICE -> if (isAr) {
                                        "تطبيق Samsung Galaxy Themes غير مثبت على هذا الجهاز (${deviceInspection.manufacturer}). يلزم اختبار التطبيق على هاتف Samsung Galaxy حقيقي."
                                    } else {
                                        "Samsung Galaxy Themes is not installed on this device (${deviceInspection.manufacturer}). Verification requires a physical Samsung Galaxy device."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold500,
                                contentColor = RoyalNavy950
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_galaxy_themes_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Launch, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isStorePublished) strings.openGalaxyThemeDetailBtn else strings.openGalaxyThemesBtn,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val wentHome = SamsungDeviceInspector.openSamsungHomeScreenForPinch(context)
                                if (!wentHome) {
                                    storeStatusNote = if (isAr) {
                                        "تعذر الانتقال إلى الشاشة الرئيسية."
                                    } else {
                                        "Could not launch Home Screen."
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ChampagneGold400.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("go_home_pinch_button")
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = ChampagneGold400)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.goToHomePinchBtn, color = Color.White)
                        }

                        if (storeStatusNote != null) {
                            Text(
                                text = storeStatusNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold400
                            )
                        }
                    }
                }
            }

            // Title & Developer Attribution
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) theme.titleAr else theme.titleEn,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${strings.brandingPhrase} • v${theme.version} • ${theme.sizeMb} MB",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = if (isAr) theme.descriptionAr else theme.descriptionEn,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Visual Reference Strip (Supporting Preview)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(previewTabs) { (mode, label) ->
                        FilterChip(
                            selected = previewMode == mode,
                            onClick = { previewMode = mode },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OneUiInteractivePreview(
                    theme = theme,
                    mode = previewMode,
                    isArabic = isAr
                )
            }

            // Compatibility Info Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.compatibilitySection,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            StatusBadge(
                                text = if (isAndroidCompatible) {
                                    if (isAr) "متوافق مع أندرويد جهازك" else "Compatible OS"
                                } else {
                                    if (isAr) "تحقق من إصدار أندرويد" else "Check OS Version"
                                },
                                containerColor = if (isAndroidCompatible) VerifiedGreen.copy(alpha = 0.2f) else WarningAmber.copy(alpha = 0.2f),
                                contentColor = if (isAndroidCompatible) VerifiedGreen else WarningAmber
                            )
                        }
                        Text("• ${strings.androidVersionPrefix}: ${theme.minAndroidVersion} - ${theme.maxAndroidVersion}")
                        Text("• One UI: ${theme.supportedOneUi}")
                        Text("• ${if (isAr) "الأجهزة:" else "Devices:"} ${theme.supportedFamilies.joinToString(" • ")}")
                        Text("• ${if (isAr) "نوع الحزمة:" else "Package Type:"} ${if (isAr) pkgFormat.labelAr else pkgFormat.labelEn}")
                    }
                }
            }

            // Official Samsung Theme Studio & Approval Notice
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = strings.distributionSection,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isAr) distStatus.labelAr else distStatus.labelEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isAr) {
                                "متطلبات Galaxy Themes الرسمية: لا يمكن لأي تطبيق عادي إدخال ثيمات داخل قائمة «القرص بإصبعين > الثيمات» مباشرة. الصيغة المعتمدة هي مشروع .stp داخل Samsung Galaxy Themes Studio يتم تصديره كملف .apk موقع ومعتمد عبر Samsung Seller Portal من حساب شريك مقبول (تعريب - باسل الشرعاوي)."
                            } else {
                                "Official Samsung Requirements: Third-party apps cannot inject themes directly into Home Screen Pinch > Themes. Themes must be authored as .stp projects in Samsung Galaxy Themes Studio, exported as signed APKs via GTS, and published via Samsung Seller Portal by an approved Theme Partner (تعريب - باسل الشرعاوي)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (theme.packageSha256.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Security, null, tint = VerifiedGreen)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${strings.sha256Label}: ${theme.packageSha256}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Studio Kit Export / Verified Download + Guide Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (downloadProgress != null) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = { onDownloadOrBuild(theme) },
                        enabled = downloadProgress == null,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("download_theme_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (theme.packageUrl.startsWith("https://")) {
                                strings.downloadPackageBtn
                            } else {
                                strings.exportStudioBundleBtn
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenGuide,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_install_guide_button")
                    ) {
                        Text(strings.installGuideTitle)
                    }
                }
            }
        }
    }
}
