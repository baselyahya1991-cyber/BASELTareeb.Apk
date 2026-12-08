package com.example

import androidx.compose.ui.unit.LayoutDirection
import com.example.core.device.SamsungDeviceInspector
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.ArabicStrings
import com.example.core.i18n.EnglishStrings
import com.example.core.samsung.SamsungThemeProjectGenerator
import com.example.data.model.DeviceCompatibilityStatus
import com.example.data.model.DownloadStatus
import com.example.data.model.SeedCatalog
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun official_identity_and_spelling_are_preserved() {
        assertEquals("BASEL Arabic", ArabicStrings.appName)
        assertEquals("باسل الشرعاوي", ArabicStrings.developerName)
        assertEquals("BASEL AL-SHARAWI", EnglishStrings.developerNameEn)
        assertEquals("تعريب - باسل الشرعاوي", ArabicStrings.brandingPhrase)
        assertFalse(ArabicStrings.appName.contains("BASSEL", ignoreCase = true))
        assertFalse(EnglishStrings.developerNameEn.contains("BASSEL", ignoreCase = true))
        assertEquals("Baselyahya1991@gmail.com", SeedCatalog.OWNER_EMAIL)
    }

    @Test
    fun language_layout_directions_match_rtl_and_ltr() {
        assertEquals(LayoutDirection.Rtl, AppLanguage.AR.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.EN.layoutDirection)
        assertEquals(AppLanguage.AR, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.EN, AppLanguage.fromCode("en"))
    }

    @Test
    fun android_major_version_parser_supports_android_11_to_16() {
        assertEquals(11, SamsungDeviceInspector.parseAndroidMajor("11", 30))
        assertEquals(12, SamsungDeviceInspector.parseAndroidMajor("12", 31))
        assertEquals(13, SamsungDeviceInspector.parseAndroidMajor("13", 33))
        assertEquals(14, SamsungDeviceInspector.parseAndroidMajor("14", 34))
        assertEquals(15, SamsungDeviceInspector.parseAndroidMajor("15", 35))
        assertEquals(16, SamsungDeviceInspector.parseAndroidMajor("16", 36))
    }

    @Test
    fun baseline_catalog_covers_all_categories_and_galaxy_families() {
        val categories = SeedCatalog.baselineThemes.map { it.category }.toSet()
        assertEquals(ThemeCategory.entries.size, categories.size)

        val families = SeedCatalog.baselineDevices.map { it.family }.toSet()
        assertTrue(families.containsAll(listOf("S", "A", "Note", "M", "Z")))
    }

    @Test
    fun theme_create_map_excludes_document_id_and_nulls() {
        val theme = SeedCatalog.baselineThemes.first()
        val map = theme.toCreateMap("owner_uid_1")
        assertFalse(map.containsKey("id"))
        assertEquals("owner_uid_1", map["createdBy"])
        assertEquals("باسل الشرعاوي", map["developerName"])
        assertTrue(map.values.none { it == null })
    }

    @Test
    fun sha256_checksum_computation_is_deterministic() {
        val tmp = File.createTempFile("basel_test_", ".txt")
        try {
            tmp.writeText("BASEL Arabic - باسل الشرعاوي")
            val hash1 = SamsungThemeProjectGenerator.computeSha256(tmp)
            val hash2 = SamsungThemeProjectGenerator.computeSha256(tmp)
            assertEquals(64, hash1.length)
            assertEquals(hash1, hash2)
        } finally {
            tmp.delete()
        }
    }

    @Test
    fun safe_enum_parsing_falls_back_cleanly() {
        assertEquals(ThemeCategory.FULL_ARABIC, ThemeCategory.safeParse("UNKNOWN"))
        assertEquals(DownloadStatus.QUEUED, DownloadStatus.safeParse("INVALID"))
        assertEquals(DeviceCompatibilityStatus.PARTIAL, DeviceCompatibilityStatus.safeParse(null))
        assertEquals(ThemePackage().developerName, "باسل الشرعاوي")
    }

    @Test
    fun galaxy_themes_content_id_and_uri_builders_work_accurately() {
        assertEquals("000007123456", SamsungDeviceInspector.extractContentId("000007123456"))
        assertEquals(
            "000007123456",
            SamsungDeviceInspector.extractContentId("samsungapps://ThemeDetail/000007123456")
        )
        assertEquals(
            "000007123456",
            SamsungDeviceInspector.extractContentId("https://apps.samsung.com/theme/ProductDetail.as?productId=000007123456")
        )
        assertEquals(
            "samsungapps://ThemeDetail/000007123456",
            SamsungDeviceInspector.buildGalaxyThemeDeepLink("000007123456")
        )
        assertEquals(
            "https://apps.samsung.com/theme/ProductDetail.as?productId=000007123456",
            SamsungDeviceInspector.buildGalaxyThemeWebFallbackUrl("samsungapps://ThemeDetail/000007123456")
        )
        assertEquals(null, SamsungDeviceInspector.extractContentId(""))
    }

    @Test
    fun samsung_theme_studio_deliverables_include_stp_workflow_and_basel_attribution() {
        val theme = SeedCatalog.baselineThemes.first()
        val manifest = SamsungThemeProjectGenerator.buildManifestJson(theme)
        val assetsSpec = SamsungThemeProjectGenerator.buildAssetsSpecJson(theme)
        val checklist = SamsungThemeProjectGenerator.buildPartnerChecklistJson(theme)
        val guide = SamsungThemeProjectGenerator.buildPublishingGuide(theme)

        assertTrue(manifest.contains(".stp"))
        assertTrue(manifest.contains("تعريب - باسل الشرعاوي"))
        assertTrue(assetsSpec.contains("quick_panel_and_notifications"))
        assertTrue(checklist.contains("verifiedOnPhysicalSamsungDevicePinchToThemes\": false"))
        assertTrue(guide.contains("Two-Finger Pinch -> Themes -> My Stuff"))
        assertTrue(guide.contains("seller.samsungapps.com"))
    }
}
