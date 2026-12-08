package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ThemeCategory(val titleAr: String, val titleEn: String) {
    FULL_ARABIC("ثيمات عربية كاملة", "Full Arabic Themes"),
    ARABIC_LIGHT("ثيمات عربية فاتحة", "Arabic Light Themes"),
    ARABIC_DARK("ثيمات عربية داكنة", "Arabic Dark Themes"),
    PREMIUM("ثيمات فاخرة", "Premium Themes"),
    CLASSIC_SAMSUNG("ثيمات سامسونج الكلاسيكية", "Classic Samsung Themes"),
    NEW_RELEASES("إصدارات جديدة", "New Releases");

    companion object {
        fun safeParse(raw: String?): ThemeCategory =
            entries.firstOrNull { it.name == raw } ?: FULL_ARABIC
    }
}

enum class PackageFormat(val labelAr: String, val labelEn: String) {
    SAMSUNG_THEME_PROJECT("مشروع Samsung Theme Studio", "Samsung Theme Studio Project"),
    APK_ICON_PACK("حزمة أيقونات متوافقة", "Compatible Icon Pack"),
    LOCALE_GUIDE("حزمة تعريب وإرشادات", "Localization Package & Guide");

    companion object {
        fun safeParse(raw: String?): PackageFormat =
            entries.firstOrNull { it.name == raw } ?: SAMSUNG_THEME_PROJECT
    }
}

enum class DistributionStatus(val labelAr: String, val labelEn: String) {
    VERIFIED_PACKAGE("حزمة موثقة جاهزة للتنزيل", "Verified Downloadable Package"),
    GALAXY_STORE_PENDING("بانتظار اعتماد متجر Galaxy Themes", "Pending Galaxy Themes Approval"),
    LOCAL_STUDIO_PROJECT("مشروع Theme Studio للتصدير", "Exportable Theme Studio Project");

    companion object {
        fun safeParse(raw: String?): DistributionStatus =
            entries.firstOrNull { it.name == raw } ?: LOCAL_STUDIO_PROJECT
    }
}

enum class DeviceCompatibilityStatus(val labelAr: String, val labelEn: String) {
    VERIFIED("متوافق ومعتمد بالكامل", "Fully Verified"),
    PARTIAL("توافق جزئي (مظهر فقط)", "Partial (Visual Theme Only)"),
    NEEDS_ADB_LOCALE("يتطلب تفعيل التعريب عبر ADB", "Requires ADB Locale Activation"),
    UNSUPPORTED("غير مدعوم حالياً", "Currently Unsupported");

    companion object {
        fun safeParse(raw: String?): DeviceCompatibilityStatus =
            entries.firstOrNull { it.name == raw } ?: PARTIAL
    }
}

enum class LocalizationMethod(val labelAr: String, val labelEn: String) {
    GALAXY_THEMES_PLUS_LOCALE("متجر Galaxy Themes + إعدادات اللغة", "Galaxy Themes + System Locale"),
    ADB_WIRELESS_LOCALE("التصحيح اللاسلكي ADB بدون روت", "Wireless ADB Locale (No Root)"),
    SAMSUNG_SETTINGS_LOCALE("إعدادات اللغة الأصلية في سامسونج", "Native Samsung Language Settings"),
    VISUAL_THEME_ONLY("تخصيص بصري عبر الواجهة فقط", "Visual Interface Customization Only");

    companion object {
        fun safeParse(raw: String?): LocalizationMethod =
            entries.firstOrNull { it.name == raw } ?: SAMSUNG_SETTINGS_LOCALE
    }
}

enum class DownloadStatus(val labelAr: String, val labelEn: String) {
    QUEUED("في الانتظار", "Queued"),
    DOWNLOADING("جاري التنزيل...", "Downloading..."),
    COMPLETED("مكتمل (بانتظار الفحص)", "Completed (Unverified)"),
    VERIFIED("مكتمل وموثق SHA-256", "Verified SHA-256"),
    FAILED("فشل التنزيل أو التحقق", "Failed");

    companion object {
        fun safeParse(raw: String?): DownloadStatus =
            entries.firstOrNull { it.name == raw } ?: QUEUED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "USER",
    val blocked: Boolean = false,
    val deviceModel: String = "",
    val androidVersion: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ThemePackage(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val descriptionAr: String = "",
    val descriptionEn: String = "",
    val category: String = ThemeCategory.FULL_ARABIC.name,
    val version: String = "1.0.0",
    val sizeMb: Double = 10.0,
    val minAndroidVersion: Long = 11L,
    val maxAndroidVersion: Long = 16L,
    val supportedOneUi: String = "One UI 3.1 - One UI 8.0",
    val supportedFamilies: List<String> = listOf("Galaxy S", "Galaxy A"),
    val previewKey: String = "royal_navy",
    val previewImageUrl: String = "",
    val primaryHex: String = "#0B1B36",
    val accentHex: String = "#D4AF37",
    val surfaceHex: String = "#10254A",
    val packageUrl: String = "",
    val galaxyStoreUrl: String = "",
    val packageSha256: String = "",
    val packageFormat: String = PackageFormat.SAMSUNG_THEME_PROJECT.name,
    val distributionStatus: String = DistributionStatus.LOCAL_STUDIO_PROJECT.name,
    val featured: Boolean = false,
    val published: Boolean = true,
    val downloadCount: Long = 0L,
    val developerName: String = "باسل الشرعاوي",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "titleAr" to titleAr.trim(),
            "titleEn" to titleEn.trim(),
            "descriptionAr" to descriptionAr.trim(),
            "descriptionEn" to descriptionEn.trim(),
            "category" to ThemeCategory.safeParse(category).name,
            "version" to version.trim(),
            "sizeMb" to sizeMb.coerceIn(0.1, 500.0),
            "minAndroidVersion" to minAndroidVersion.coerceIn(11L, 16L),
            "maxAndroidVersion" to maxAndroidVersion.coerceIn(minAndroidVersion.coerceIn(11L, 16L), 16L),
            "supportedOneUi" to supportedOneUi.trim(),
            "supportedFamilies" to supportedFamilies.ifEmpty { listOf("Galaxy S") }.take(10),
            "previewKey" to previewKey.trim().ifBlank { "royal_navy" },
            "previewImageUrl" to previewImageUrl.trim().takeIf { it.isNotEmpty() },
            "primaryHex" to primaryHex.trim().ifBlank { "#0B1B36" },
            "accentHex" to accentHex.trim().ifBlank { "#D4AF37" },
            "surfaceHex" to surfaceHex.trim().ifBlank { "#10254A" },
            "packageUrl" to packageUrl.trim().takeIf { it.isNotEmpty() },
            "galaxyStoreUrl" to galaxyStoreUrl.trim().takeIf { it.isNotEmpty() },
            "packageSha256" to packageSha256.trim().takeIf { it.isNotEmpty() },
            "packageFormat" to PackageFormat.safeParse(packageFormat).name,
            "distributionStatus" to DistributionStatus.safeParse(distributionStatus).name,
            "featured" to featured,
            "published" to published,
            "downloadCount" to downloadCount.coerceAtLeast(0L),
            "developerName" to developerName.trim().ifBlank { "باسل الشرعاوي" },
            "createdBy" to ownerUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class DeviceEntry(
    @DocumentId val id: String = "",
    val family: String = "S",
    val modelName: String = "",
    val modelCode: String = "",
    val minAndroidVersion: Long = 11L,
    val maxAndroidVersion: Long = 16L,
    val supportedOneUi: String = "",
    val screenResolution: String = "",
    val compatibilityStatus: String = DeviceCompatibilityStatus.VERIFIED.name,
    val localizationMethod: String = LocalizationMethod.GALAXY_THEMES_PLUS_LOCALE.name,
    val notesAr: String = "",
    val notesEn: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "family" to family,
        "modelName" to modelName.trim(),
        "modelCode" to modelCode.trim(),
        "minAndroidVersion" to minAndroidVersion.coerceIn(11L, 16L),
        "maxAndroidVersion" to maxAndroidVersion.coerceIn(minAndroidVersion.coerceIn(11L, 16L), 16L),
        "supportedOneUi" to supportedOneUi.trim(),
        "screenResolution" to screenResolution.trim(),
        "compatibilityStatus" to DeviceCompatibilityStatus.safeParse(compatibilityStatus).name,
        "localizationMethod" to LocalizationMethod.safeParse(localizationMethod).name,
        "notesAr" to notesAr.trim(),
        "notesEn" to notesEn.trim(),
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class DownloadRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeId: String = "",
    val themeTitle: String = "",
    val version: String = "",
    val fileName: String = "",
    val sizeBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val sha256Expected: String = "",
    val sha256Actual: String = "",
    val verified: Boolean = false,
    val status: String = DownloadStatus.QUEUED.name,
    val errorMessage: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val bodyAr: String = "",
    val bodyEn: String = "",
    val priority: String = "IMPORTANT",
    val active: Boolean = true,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> = mapOf(
        "titleAr" to titleAr.trim(),
        "titleEn" to titleEn.trim(),
        "bodyAr" to bodyAr.trim(),
        "bodyEn" to bodyEn.trim(),
        "priority" to priority.ifBlank { "NORMAL" },
        "active" to active,
        "createdBy" to ownerUid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class BrandConfig(
    @DocumentId val id: String = "brand_settings",
    val developerNameAr: String = "باسل الشرعاوي",
    val developerNameEn: String = "BASEL AL-SHARAWI",
    val brandName: String = "BASEL",
    val brandingBanner: String = "تعريب - باسل الشرعاوي",
    val phoneNumber: String = "+962 79 000 0000",
    val supportEmail: String = "Baselyahya1991@gmail.com",
    val telegramUrl: String = "https://t.me/basel_arabic_themes",
    val youtubeUrl: String = "https://youtube.com",
    val xUrl: String = "https://x.com",
    val websiteUrl: String = "https://basel-arabic.dev",
    val supportNotesAr: String = "الدعم الفني الرسمي لمنصة BASEL Arabic بإشراف المطور باسل الشرعاوي.",
    val supportNotesEn: String = "Official technical support for BASEL Arabic by Basel Al-Sharawi.",
    val updatedAt: Timestamp? = null
) {
    fun toSaveMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "developerNameAr" to developerNameAr.trim().ifBlank { "باسل الشرعاوي" },
            "developerNameEn" to developerNameEn.trim().ifBlank { "BASEL AL-SHARAWI" },
            "brandName" to brandName.trim().ifBlank { "BASEL" },
            "brandingBanner" to brandingBanner.trim().ifBlank { "تعريب - باسل الشرعاوي" },
            "phoneNumber" to phoneNumber.trim().ifBlank { "+962 79 000 0000" },
            "supportEmail" to supportEmail.trim().ifBlank { "Baselyahya1991@gmail.com" },
            "telegramUrl" to telegramUrl.trim().takeIf { it.isNotEmpty() },
            "youtubeUrl" to youtubeUrl.trim().takeIf { it.isNotEmpty() },
            "xUrl" to xUrl.trim().takeIf { it.isNotEmpty() },
            "websiteUrl" to websiteUrl.trim().takeIf { it.isNotEmpty() },
            "supportNotesAr" to supportNotesAr.trim().takeIf { it.isNotEmpty() },
            "supportNotesEn" to supportNotesEn.trim().takeIf { it.isNotEmpty() },
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}
