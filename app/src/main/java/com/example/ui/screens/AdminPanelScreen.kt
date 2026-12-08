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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.Announcement
import com.example.data.model.BrandConfig
import com.example.data.model.DeviceEntry
import com.example.data.model.ThemePackage
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RoyalNavy950
import com.example.ui.theme.VerifiedGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    themesState: UiState<List<ThemePackage>>,
    devicesState: UiState<List<DeviceEntry>>,
    announcementsState: UiState<List<Announcement>>,
    brandConfig: BrandConfig,
    usersState: UiState<List<UserProfile>>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onGeneratePortfolioPdf: () -> Unit,
    onSaveTheme: (ThemePackage, String?) -> Unit,
    onDeleteTheme: (String) -> Unit,
    onSaveDevice: (DeviceEntry, String?) -> Unit,
    onDeleteDevice: (String) -> Unit,
    onSaveAnnouncement: (Announcement, String?) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveBrandConfig: (BrandConfig) -> Unit,
    onUpdateUserStatus: (String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    val context = androidx.compose.ui.platform.LocalContext.current

    if (!isAdmin) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = if (isAr) "هذه الصفحة مخصصة للمالك باسل الشرعاوي فقط." else "Owner access only.",
                color = ErrorCrimson,
                style = MaterialTheme.typography.titleMedium
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingTheme by remember { mutableStateOf<ThemePackage?>(null) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var editingDevice by remember { mutableStateOf<DeviceEntry?>(null) }
    var showDeviceDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        strings.adminThemesTab,
        strings.adminDevicesTab,
        strings.adminAnnouncementsTab,
        strings.adminBrandTab,
        strings.adminUsersTab
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("${strings.adminTitle} • ${brandConfig.developerNameAr}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onSeedCatalog, modifier = Modifier.testTag("admin_seed_button")) {
                        Icon(Icons.Rounded.Sync, contentDescription = strings.seedCatalogBtn)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab in 0..2) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> { editingTheme = null; showThemeDialog = true }
                            1 -> { editingDevice = null; showDeviceDialog = true }
                            2 -> { editingAnnouncement = null; showAnnouncementDialog = true }
                        }
                    },
                    containerColor = ChampagneGold500,
                    contentColor = RoyalNavy950,
                    modifier = Modifier.testTag("admin_add_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.addBtn)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    val themes = (themesState as? UiState.Success)?.data.orEmpty()
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.RoyalNavy900),
                                border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isAr) {
                                            "تجهيز ملفات اعتماد Samsung Partner (${brandConfig.brandingBanner})"
                                        } else {
                                            "Samsung Partner Deliverables (${brandConfig.brandingBanner})"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = com.example.ui.theme.ChampagneGold400,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isAr) {
                                            "تشترط سامسونج ملف PDF واحد يضم 3+ ثيمات كاملة لتقديمه في بوابة مصممي ثيمات سامسونج، ثم رفع حزم GTS الموقعة عبر Seller Portal."
                                        } else {
                                            "Samsung Theme Designer Recruitment requires a single PDF portfolio featuring 3+ complete concepts before GTS APK upload to Seller Portal."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.88f)
                                    )
                                    Button(
                                        onClick = onGeneratePortfolioPdf,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ChampagneGold500,
                                            contentColor = RoyalNavy950
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_export_portfolio_pdf_button")
                                    ) {
                                        Text(strings.generatePortfolioPdfBtn, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { com.example.core.device.SamsungDeviceInspector.openSamsungThemeDesignerPortal(context) },
                                        border = BorderStroke(1.dp, com.example.ui.theme.ChampagneGold400.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isAr) "فتح بوابة مطوري Galaxy Themes" else "Open Samsung Galaxy Themes Portal",
                                            color = androidx.compose.ui.graphics.Color.White
                                        )
                                    }
                                }
                            }
                        }

                        items(themes, key = { it.id }) { theme ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isAr) theme.titleAr else theme.titleEn, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "v${theme.version} • Android ${theme.minAndroidVersion}-${theme.maxAndroidVersion} • ${theme.distributionStatus}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    IconButton(onClick = { editingTheme = theme; showThemeDialog = true }) {
                                        Icon(Icons.Rounded.Edit, null)
                                    }
                                    IconButton(onClick = { onDeleteTheme(theme.id) }) {
                                        Icon(Icons.Rounded.Delete, null, tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val devices = (devicesState as? UiState.Success)?.data.orEmpty()
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(devices, key = { it.id }) { dev ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dev.modelName, fontWeight = FontWeight.Bold)
                                        Text("${dev.modelCode} • Android ${dev.minAndroidVersion}-${dev.maxAndroidVersion}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { editingDevice = dev; showDeviceDialog = true }) {
                                        Icon(Icons.Rounded.Edit, null)
                                    }
                                    IconButton(onClick = { onDeleteDevice(dev.id) }) {
                                        Icon(Icons.Rounded.Delete, null, tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val anns = (announcementsState as? UiState.Success)?.data.orEmpty()
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(anns, key = { it.id }) { ann ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(if (isAr) ann.titleAr else ann.titleEn, fontWeight = FontWeight.Bold)
                                        Text(if (isAr) ann.bodyAr else ann.bodyEn, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                    }
                                    IconButton(onClick = { editingAnnouncement = ann; showAnnouncementDialog = true }) {
                                        Icon(Icons.Rounded.Edit, null)
                                    }
                                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                        Icon(Icons.Rounded.Delete, null, tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    BrandConfigEditorTab(
                        brandConfig = brandConfig,
                        isArabic = isAr,
                        onSave = onSaveBrandConfig
                    )
                }

                4 -> {
                    val users = (usersState as? UiState.Success)?.data.orEmpty()
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(users, key = { it.id }) { user ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.displayName, fontWeight = FontWeight.Bold)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall)
                                        Text("${user.deviceModel} • ${user.androidVersion}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    StatusBadge(
                                        text = if (user.blocked) "BLOCKED" else user.role,
                                        containerColor = if (user.blocked) ErrorCrimson.copy(alpha = 0.2f) else VerifiedGreen.copy(alpha = 0.2f),
                                        contentColor = if (user.blocked) ErrorCrimson else VerifiedGreen
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Switch(
                                        checked = !user.blocked,
                                        onCheckedChange = { active ->
                                            onUpdateUserStatus(user.id, user.role, !active)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showThemeDialog) {
        ThemeEditorDialog(
            initial = editingTheme,
            onDismiss = { showThemeDialog = false },
            onSave = { theme, id ->
                onSaveTheme(theme, id)
                showThemeDialog = false
            }
        )
    }
    if (showDeviceDialog) {
        DeviceEditorDialog(
            initial = editingDevice,
            onDismiss = { showDeviceDialog = false },
            onSave = { dev, id ->
                onSaveDevice(dev, id)
                showDeviceDialog = false
            }
        )
    }
    if (showAnnouncementDialog) {
        AnnouncementEditorDialog(
            initial = editingAnnouncement,
            onDismiss = { showAnnouncementDialog = false },
            onSave = { ann, id ->
                onSaveAnnouncement(ann, id)
                showAnnouncementDialog = false
            }
        )
    }
}

@Composable
private fun BrandConfigEditorTab(
    brandConfig: BrandConfig,
    isArabic: Boolean,
    onSave: (BrandConfig) -> Unit
) {
    var devAr by remember(brandConfig) { mutableStateOf(brandConfig.developerNameAr) }
    var devEn by remember(brandConfig) { mutableStateOf(brandConfig.developerNameEn) }
    var banner by remember(brandConfig) { mutableStateOf(brandConfig.brandingBanner) }
    var phone by remember(brandConfig) { mutableStateOf(brandConfig.phoneNumber) }
    var email by remember(brandConfig) { mutableStateOf(brandConfig.supportEmail) }
    var telegram by remember(brandConfig) { mutableStateOf(brandConfig.telegramUrl) }
    var youtube by remember(brandConfig) { mutableStateOf(brandConfig.youtubeUrl) }
    var xUrl by remember(brandConfig) { mutableStateOf(brandConfig.xUrl) }
    var website by remember(brandConfig) { mutableStateOf(brandConfig.websiteUrl) }
    var notesAr by remember(brandConfig) { mutableStateOf(brandConfig.supportNotesAr) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(devAr, { devAr = it }, label = { Text("اسم المطور") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(devEn, { devEn = it }, label = { Text("Developer Name (EN)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(banner, { banner = it }, label = { Text("نص التوقيع (تعريب - باسل الشرعاوي)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(phone, { phone = it }, label = { Text("رقم الهاتف القابل للتعديل") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(email, { email = it }, label = { Text("بريد الدعم") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(telegram, { telegram = it }, label = { Text("Telegram URL") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(youtube, { youtube = it }, label = { Text("YouTube URL") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(xUrl, { xUrl = it }, label = { Text("X (Twitter) URL") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(website, { website = it }, label = { Text("Website URL") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(notesAr, { notesAr = it }, label = { Text("ملاحظات الدعم") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    onSave(
                        brandConfig.copy(
                            developerNameAr = devAr,
                            developerNameEn = devEn,
                            brandingBanner = banner,
                            phoneNumber = phone,
                            supportEmail = email,
                            telegramUrl = telegram,
                            youtubeUrl = youtube,
                            xUrl = xUrl,
                            websiteUrl = website,
                            supportNotesAr = notesAr
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold500,
                    contentColor = RoyalNavy950
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_save_brand_button")
            ) {
                Text(if (isArabic) "حفظ الهوية وبيانات التواصل" else "Save Brand & Contact", fontWeight = FontWeight.Bold)
            }
        }
    }
}
