package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.Announcement
import com.example.data.model.DeviceCompatibilityStatus
import com.example.data.model.DeviceEntry
import com.example.data.model.DistributionStatus
import com.example.data.model.LocalizationMethod
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackage

@Composable
fun ThemeEditorDialog(
    initial: ThemePackage?,
    onDismiss: () -> Unit,
    onSave: (ThemePackage, String?) -> Unit
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic

    var titleAr by remember { mutableStateOf(initial?.titleAr ?: "") }
    var titleEn by remember { mutableStateOf(initial?.titleEn ?: "") }
    var descAr by remember { mutableStateOf(initial?.descriptionAr ?: "") }
    var descEn by remember { mutableStateOf(initial?.descriptionEn ?: "") }
    var version by remember { mutableStateOf(initial?.version ?: "1.0.0") }
    var sizeText by remember { mutableStateOf((initial?.sizeMb ?: 15.0).toString()) }
    var minAndroid by remember { mutableStateOf((initial?.minAndroidVersion ?: 11L).toString()) }
    var maxAndroid by remember { mutableStateOf((initial?.maxAndroidVersion ?: 16L).toString()) }
    var oneUi by remember { mutableStateOf(initial?.supportedOneUi ?: "One UI 3.1 - One UI 8.0") }
    var familiesText by remember { mutableStateOf(initial?.supportedFamilies?.joinToString(", ") ?: "Galaxy S, Galaxy A") }
    var category by remember { mutableStateOf(ThemeCategory.safeParse(initial?.category)) }
    var previewKey by remember { mutableStateOf(initial?.previewKey ?: "royal_navy") }
    var previewImageUrl by remember { mutableStateOf(initial?.previewImageUrl ?: "") }
    var packageUrl by remember { mutableStateOf(initial?.packageUrl ?: "") }
    var galaxyStoreUrl by remember { mutableStateOf(initial?.galaxyStoreUrl ?: "") }
    var sha256 by remember { mutableStateOf(initial?.packageSha256 ?: "") }
    var distStatus by remember { mutableStateOf(DistributionStatus.safeParse(initial?.distributionStatus)) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var published by remember { mutableStateOf(initial?.published ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) {
                    if (isAr) "إضافة ثيم عربي جديد" else "Add Arabic Theme"
                } else {
                    if (isAr) "تعديل الثيم" else "Edit Theme"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(titleAr, { titleAr = it }, label = { Text("العنوان بالعربية") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(descAr, { descAr = it }, label = { Text("الوصف بالعربية") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(descEn, { descEn = it }, label = { Text("Description (English)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(version, { version = it }, label = { Text("Version") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(sizeText, { sizeText = it }, label = { Text("Size MB") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minAndroid, { minAndroid = it }, label = { Text("Min Android (11-16)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxAndroid, { maxAndroid = it }, label = { Text("Max Android (11-16)") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(oneUi, { oneUi = it }, label = { Text("One UI Compatibility") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(familiesText, { familiesText = it }, label = { Text("Device Families (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(previewImageUrl, { previewImageUrl = it }, label = { Text("Preview Image URL (optional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(packageUrl, { packageUrl = it }, label = { Text("Verified Package HTTPS URL (optional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    galaxyStoreUrl,
                    { galaxyStoreUrl = it },
                    label = { Text("Galaxy Themes Content ID or samsungapps:// URL") },
                    supportingText = {
                        Text(
                            if (isAr) {
                                "مثال: 000007123456 أو samsungapps://ThemeDetail/000007123456"
                            } else {
                                "Example: 000007123456 or samsungapps://ThemeDetail/000007123456"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(sha256, { sha256 = it }, label = { Text("Package SHA-256 (optional)") }, modifier = Modifier.fillMaxWidth())

                Text(if (isAr) "حالة التوزيع في سامسونج:" else "Samsung Distribution Status:", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DistributionStatus.entries.forEach { st ->
                        FilterChip(
                            selected = distStatus == st,
                            onClick = { distStatus = st },
                            label = { Text(if (isAr) st.labelAr else st.labelEn) }
                        )
                    }
                }

                Text("Category:", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeCategory.entries.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ThemeCategory.entries.drop(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                        )
                    }
                }

                Text("Preview Template:", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("royal_navy", "pearl_light", "obsidian_dark").forEach { key ->
                        FilterChip(
                            selected = previewKey == key,
                            onClick = { previewKey = key },
                            label = { Text(key) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text(if (isAr) "مميز" else "Featured")
                    Checkbox(checked = published, onCheckedChange = { published = it })
                    Text(if (isAr) "منشور للمستخدمين" else "Published")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (titleAr.isNotBlank() && titleEn.isNotBlank()) {
                        val minA = (minAndroid.toLongOrNull() ?: 11L).coerceIn(11L, 16L)
                        val maxA = (maxAndroid.toLongOrNull() ?: 16L).coerceIn(minA, 16L)
                        val normalizedStoreLink = com.example.core.device.SamsungDeviceInspector
                            .buildGalaxyThemeDeepLink(galaxyStoreUrl)
                            ?: galaxyStoreUrl.trim()
                        val updated = (initial ?: ThemePackage()).copy(
                            titleAr = titleAr.trim(),
                            titleEn = titleEn.trim(),
                            descriptionAr = descAr.ifBlank { titleAr },
                            descriptionEn = descEn.ifBlank { titleEn },
                            category = category.name,
                            version = version.ifBlank { "1.0.0" },
                            sizeMb = sizeText.toDoubleOrNull() ?: 15.0,
                            minAndroidVersion = minA,
                            maxAndroidVersion = maxA,
                            supportedOneUi = oneUi.ifBlank { "One UI 5.1 - One UI 8.0" },
                            supportedFamilies = familiesText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            previewKey = previewKey,
                            previewImageUrl = previewImageUrl.trim(),
                            packageUrl = packageUrl.trim(),
                            galaxyStoreUrl = normalizedStoreLink,
                            packageSha256 = sha256.trim(),
                            distributionStatus = if (packageUrl.startsWith("https://")) {
                                DistributionStatus.VERIFIED_PACKAGE.name
                            } else {
                                distStatus.name
                            },
                            featured = featured,
                            published = published,
                            developerName = "باسل الشرعاوي"
                        )
                        onSave(updated, initial?.id)
                    }
                }
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@Composable
fun DeviceEditorDialog(
    initial: DeviceEntry?,
    onDismiss: () -> Unit,
    onSave: (DeviceEntry, String?) -> Unit
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic

    var family by remember { mutableStateOf(initial?.family ?: "S") }
    var modelName by remember { mutableStateOf(initial?.modelName ?: "") }
    var modelCode by remember { mutableStateOf(initial?.modelCode ?: "") }
    var minAndroid by remember { mutableStateOf((initial?.minAndroidVersion ?: 11L).toString()) }
    var maxAndroid by remember { mutableStateOf((initial?.maxAndroidVersion ?: 16L).toString()) }
    var oneUi by remember { mutableStateOf(initial?.supportedOneUi ?: "One UI 5.1 - 8.0") }
    var resolution by remember { mutableStateOf(initial?.screenResolution ?: "1080 x 2340 px") }
    var status by remember { mutableStateOf(DeviceCompatibilityStatus.safeParse(initial?.compatibilityStatus)) }
    var method by remember { mutableStateOf(LocalizationMethod.safeParse(initial?.localizationMethod)) }
    var notesAr by remember { mutableStateOf(initial?.notesAr ?: "متوافق") }
    var notesEn by remember { mutableStateOf(initial?.notesEn ?: "Verified") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isAr) "بيانات توافق جهاز Galaxy" else "Galaxy Device Compatibility", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("S", "A", "Note", "M", "Z").forEach { fam ->
                        FilterChip(selected = family == fam, onClick = { family = fam }, label = { Text(fam) })
                    }
                }
                OutlinedTextField(modelName, { modelName = it }, label = { Text("Model Name (e.g. Galaxy S25 Ultra)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(modelCode, { modelCode = it }, label = { Text("Model Code (e.g. SM-S938B)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minAndroid, { minAndroid = it }, label = { Text("Min Android") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxAndroid, { maxAndroid = it }, label = { Text("Max Android") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(oneUi, { oneUi = it }, label = { Text("Supported One UI") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(resolution, { resolution = it }, label = { Text("Screen Resolution") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notesAr, { notesAr = it }, label = { Text("ملاحظات بالعربية") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notesEn, { notesEn = it }, label = { Text("Notes (English)") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DeviceCompatibilityStatus.entries.take(2).forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.name) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LocalizationMethod.entries.take(2).forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.name) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (modelName.isNotBlank() && modelCode.isNotBlank()) {
                        val minA = (minAndroid.toLongOrNull() ?: 11L).coerceIn(11L, 16L)
                        val maxA = (maxAndroid.toLongOrNull() ?: 16L).coerceIn(minA, 16L)
                        onSave(
                            DeviceEntry(
                                id = initial?.id ?: "",
                                family = family,
                                modelName = modelName.trim(),
                                modelCode = modelCode.trim(),
                                minAndroidVersion = minA,
                                maxAndroidVersion = maxA,
                                supportedOneUi = oneUi.trim(),
                                screenResolution = resolution.trim(),
                                compatibilityStatus = status.name,
                                localizationMethod = method.name,
                                notesAr = notesAr.ifBlank { "متوافق" },
                                notesEn = notesEn.ifBlank { "Verified" },
                                active = true
                            ),
                            initial?.id
                        )
                    }
                }
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}

@Composable
fun AnnouncementEditorDialog(
    initial: Announcement?,
    onDismiss: () -> Unit,
    onSave: (Announcement, String?) -> Unit
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    var titleAr by remember { mutableStateOf(initial?.titleAr ?: "") }
    var titleEn by remember { mutableStateOf(initial?.titleEn ?: "") }
    var bodyAr by remember { mutableStateOf(initial?.bodyAr ?: "") }
    var bodyEn by remember { mutableStateOf(initial?.bodyEn ?: "") }
    var priority by remember { mutableStateOf(initial?.priority ?: "IMPORTANT") }
    var active by remember { mutableStateOf(initial?.active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAr) "إعلان رسمي" else "Platform Announcement", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(titleAr, { titleAr = it }, label = { Text("العنوان بالعربية") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text("Title (English)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bodyAr, { bodyAr = it }, label = { Text("النص بالعربية") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(bodyEn, { bodyEn = it }, label = { Text("Body (English)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NORMAL", "IMPORTANT", "UPDATE").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text(if (isAr) "نشط" else "Active")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (titleAr.isNotBlank() && bodyAr.isNotBlank()) {
                        onSave(
                            Announcement(
                                id = initial?.id ?: "",
                                titleAr = titleAr.trim(),
                                titleEn = titleEn.ifBlank { titleAr }.trim(),
                                bodyAr = bodyAr.trim(),
                                bodyEn = bodyEn.ifBlank { bodyAr }.trim(),
                                priority = priority,
                                active = active
                            ),
                            initial?.id
                        )
                    }
                }
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
        }
    )
}
