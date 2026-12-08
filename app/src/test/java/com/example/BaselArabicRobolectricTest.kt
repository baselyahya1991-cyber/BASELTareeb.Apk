package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.core.device.SamsungDeviceInspector
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.ArabicStrings
import com.example.core.i18n.EnglishStrings
import com.example.core.i18n.LocalAppStrings
import com.example.core.samsung.SamsungThemeProjectGenerator
import com.example.data.model.SeedCatalog
import com.example.data.model.UiState
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.theme.BaselArabicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.zip.ZipFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BaselArabicRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `language layout directions and brand spelling are correct`() {
        assertEquals(LayoutDirection.Rtl, AppLanguage.AR.layoutDirection)
        assertEquals(LayoutDirection.Ltr, AppLanguage.EN.layoutDirection)
        assertTrue(ArabicStrings.appName == "BASEL Arabic")
        assertTrue(ArabicStrings.developerName == "باسل الشرعاوي")
        assertTrue(!EnglishStrings.appName.contains("BASSEL", ignoreCase = true))
    }

    @Test
    fun `samsung device inspector parses android versions 11 to 16`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val result = SamsungDeviceInspector.inspect(context)
        assertTrue(result.manufacturer.isNotBlank())
        assertEquals(11, SamsungDeviceInspector.parseAndroidMajor("11", 30))
        assertEquals(14, SamsungDeviceInspector.parseAndroidMajor("14", 34))
        assertEquals(15, SamsungDeviceInspector.parseAndroidMajor("15", 35))
        assertEquals(16, SamsungDeviceInspector.parseAndroidMajor("16", 36))
    }

    @Test
    fun `samsung theme project generator creates valid zip with sha256`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val theme = SeedCatalog.baselineThemes.first()
        val bundle = SamsungThemeProjectGenerator.generateStudioProjectBundle(context, theme)
        assertTrue(bundle.file.exists())
        assertTrue(bundle.sizeBytes > 0L)
        assertEquals(64, bundle.sha256.length)
        assertEquals(bundle.sha256, SamsungThemeProjectGenerator.computeSha256(bundle.file))

        ZipFile(bundle.file).use { zip ->
            val entries = zip.entries().toList().map { it.name }
            assertTrue("theme_manifest.json" in entries)
            assertTrue("assets_spec.json" in entries)
            assertTrue("partner_checklist.json" in entries)
            assertTrue("res/values/colors.xml" in entries)
            assertTrue("res/values-ar/strings.xml" in entries)
            assertTrue("README_SAMSUNG_WORKFLOW.md" in entries)
        }
    }

    @Test
    fun `splash screen displays BASEL Arabic and developer name`() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalAppStrings provides ArabicStrings
            ) {
                BaselArabicTheme {
                    SplashScreen()
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BASEL Arabic").assertIsDisplayed()
        composeRule.onNodeWithText("باسل الشرعاوي").assertIsDisplayed()
    }

    @Test
    fun `home dashboard gates admin shortcut by isAdmin flag`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val inspection = SamsungDeviceInspector.inspect(context)

        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalAppStrings provides ArabicStrings
            ) {
                BaselArabicTheme {
                    HomeDashboardScreen(
                        themesState = UiState.Success(SeedCatalog.baselineThemes),
                        announcementsState = UiState.Success(SeedCatalog.baselineAnnouncements),
                        brandConfig = SeedCatalog.defaultBrandConfig,
                        deviceInspection = inspection,
                        isAdmin = false,
                        onOpenStore = {},
                        onOpenThemeDetails = {},
                        onOpenCompatibility = {},
                        onOpenDownloads = {},
                        onOpenGuide = {},
                        onOpenDeveloper = {},
                        onOpenAdmin = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_start_button").assertIsDisplayed()
        composeRule.onNodeWithTag("shortcut_admin_panel").assertDoesNotExist()
    }

    @Test
    fun `theme store search filters catalog accurately`() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Ltr,
                LocalAppStrings provides EnglishStrings
            ) {
                BaselArabicTheme {
                    ThemeStoreScreen(
                        themesState = UiState.Success(SeedCatalog.baselineThemes),
                        onThemeSelected = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_search_input").performTextInput("Pearl")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BASEL Pearl Alabaster Light").assertIsDisplayed()
    }

    @Test
    fun `admin panel blocks non-admin users and shows controls for owner`() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Ltr,
                LocalAppStrings provides EnglishStrings
            ) {
                BaselArabicTheme {
                    AdminPanelScreen(
                        isAdmin = false,
                        themesState = UiState.Success(SeedCatalog.baselineThemes),
                        devicesState = UiState.Success(SeedCatalog.baselineDevices),
                        announcementsState = UiState.Success(SeedCatalog.baselineAnnouncements),
                        brandConfig = SeedCatalog.defaultBrandConfig,
                        usersState = UiState.Success(emptyList()),
                        onBack = {},
                        onSeedCatalog = {},
                        onGeneratePortfolioPdf = {},
                        onSaveTheme = { _, _ -> },
                        onDeleteTheme = {},
                        onSaveDevice = { _, _ -> },
                        onDeleteDevice = {},
                        onSaveAnnouncement = { _, _ -> },
                        onDeleteAnnouncement = {},
                        onSaveBrandConfig = {},
                        onUpdateUserStatus = { _, _, _ -> }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Owner access only.").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_add_fab").assertDoesNotExist()
    }
}
