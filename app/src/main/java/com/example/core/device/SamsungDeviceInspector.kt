package com.example.core.device

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.WindowManager
import java.util.Locale

data class DeviceInspectionResult(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val deviceCode: String,
    val androidVersionLabel: String,
    val androidMajorNumber: Int,
    val sdkInt: Int,
    val oneUiVersion: String,
    val screenResolution: String,
    val currentLocaleTag: String,
    val isSamsungDevice: Boolean,
    val isGalaxyThemesInstalled: Boolean,
    val isThemeCenterInstalled: Boolean,
    val isGalaxyStoreInstalled: Boolean,
    val compatibilityVerdict: CompatibilityVerdict,
    val availableMethods: List<LocalizationCapability>
)

enum class CompatibilityVerdict {
    FULL_SAMSUNG_COMPATIBLE,
    SAMSUNG_REQUIRES_ADB_LOCALE,
    PARTIAL_NON_SAMSUNG_ANDROID,
    LEGACY_ANDROID_UNSUPPORTED
}

enum class LocalizationCapability {
    SAMSUNG_GALAXY_THEMES,
    NATIVE_ANDROID_LOCALE_SETTINGS,
    WIRELESS_ADB_LOCALE,
    THEME_STUDIO_PROJECT_EXPORT
}

enum class GalaxyThemesLaunchOutcome {
    OPENED_THEME_DETAIL_APP,
    OPENED_THEME_STORE_CATALOG,
    OPENED_WEB_FALLBACK,
    NOT_AVAILABLE_ON_DEVICE
}

object SamsungDeviceInspector {

    const val PKG_GALAXY_THEMES = "com.samsung.android.themestore"
    const val PKG_THEME_CENTER = "com.samsung.android.theme.themecenter"
    const val PKG_GALAXY_STORE = "com.sec.android.app.samsungapps"
    const val URL_SAMSUNG_THEMES_PORTAL = "https://developer.samsung.com/galaxy-themes"
    const val URL_SAMSUNG_SELLER_PORTAL = "https://seller.samsungapps.com"

    fun inspect(context: Context): DeviceInspectionResult {
        val manufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "Unknown" }
        val brand = Build.BRAND.orEmpty().ifBlank { manufacturer }
        val model = Build.MODEL.orEmpty().ifBlank { "Unknown" }
        val deviceCode = Build.DEVICE.orEmpty().ifBlank { "Unknown" }
        val sdkInt = Build.VERSION.SDK_INT
        val androidRelease = Build.VERSION.RELEASE.orEmpty().ifBlank { sdkInt.toString() }
        val androidMajor = parseAndroidMajor(androidRelease, sdkInt)
        val isSamsung = manufacturer.equals("samsung", ignoreCase = true) ||
            brand.equals("samsung", ignoreCase = true)

        val oneUi = detectOneUiVersion(isSamsung, androidMajor)
        val resolution = detectScreenResolution(context)
        val localeTag = Locale.getDefault().toLanguageTag()

        val hasGalaxyThemes = isPackageInstalled(context, PKG_GALAXY_THEMES)
        val hasThemeCenter = isPackageInstalled(context, PKG_THEME_CENTER)
        val hasGalaxyStore = isPackageInstalled(context, PKG_GALAXY_STORE)

        val verdict = when {
            androidMajor < 11 -> CompatibilityVerdict.LEGACY_ANDROID_UNSUPPORTED
            isSamsung && (hasGalaxyThemes || hasThemeCenter) -> CompatibilityVerdict.FULL_SAMSUNG_COMPATIBLE
            isSamsung -> CompatibilityVerdict.SAMSUNG_REQUIRES_ADB_LOCALE
            else -> CompatibilityVerdict.PARTIAL_NON_SAMSUNG_ANDROID
        }

        val methods = buildList {
            if (hasGalaxyThemes || hasThemeCenter) add(LocalizationCapability.SAMSUNG_GALAXY_THEMES)
            add(LocalizationCapability.NATIVE_ANDROID_LOCALE_SETTINGS)
            add(LocalizationCapability.WIRELESS_ADB_LOCALE)
            add(LocalizationCapability.THEME_STUDIO_PROJECT_EXPORT)
        }

        return DeviceInspectionResult(
            manufacturer = manufacturer.replaceFirstChar { it.uppercase() },
            brand = brand.replaceFirstChar { it.uppercase() },
            model = model,
            deviceCode = deviceCode,
            androidVersionLabel = "Android $androidRelease (API $sdkInt)",
            androidMajorNumber = androidMajor,
            sdkInt = sdkInt,
            oneUiVersion = oneUi,
            screenResolution = resolution,
            currentLocaleTag = localeTag,
            isSamsungDevice = isSamsung,
            isGalaxyThemesInstalled = hasGalaxyThemes,
            isThemeCenterInstalled = hasThemeCenter,
            isGalaxyStoreInstalled = hasGalaxyStore,
            compatibilityVerdict = verdict,
            availableMethods = methods
        )
    }

    internal fun parseAndroidMajor(release: String, sdkInt: Int): Int {
        val parsed = release.substringBefore(".").toIntOrNull()
        if (parsed != null && parsed >= 10) return parsed
        return when {
            sdkInt >= 36 -> 16
            sdkInt == 35 -> 15
            sdkInt == 34 -> 14
            sdkInt == 33 -> 13
            sdkInt in 31..32 -> 12
            sdkInt == 30 -> 11
            else -> 10
        }
    }

    /**
     * Extracts a valid Samsung Galaxy Themes Content ID from:
     * - Raw Content ID (e.g. "000007123456" or "com.basel.theme.royal")
     * - Native URI ("samsungapps://ThemeDetail/000007123456")
     * - Product URL ("https://apps.samsung.com/theme/ProductDetail.as?productId=000007123456")
     */
    fun extractContentId(input: String?): String? {
        val raw = input?.trim().orEmpty()
        if (raw.isEmpty()) return null

        val themeDetailPrefix = "samsungapps://ThemeDetail/"
        if (raw.startsWith(themeDetailPrefix, ignoreCase = true)) {
            return raw.substring(themeDetailPrefix.length)
                .substringBefore("?")
                .substringBefore("/")
                .trim()
                .takeIf { it.isNotEmpty() }
        }

        val queryMatch = Regex("""(?:productId|contentId)=([A-Za-z0-9._\-]+)""", RegexOption.IGNORE_CASE)
            .find(raw)
        if (queryMatch != null) {
            return queryMatch.groupValues[1]
        }

        if (!raw.contains("://") && Regex("""^[A-Za-z0-9._\-]{6,64}$""").matches(raw)) {
            return raw
        }

        return null
    }

    fun buildGalaxyThemeDeepLink(contentIdOrUrl: String?): String? {
        val contentId = extractContentId(contentIdOrUrl) ?: return null
        return "samsungapps://ThemeDetail/$contentId"
    }

    fun buildGalaxyThemeWebFallbackUrl(contentIdOrUrl: String?): String? {
        val contentId = extractContentId(contentIdOrUrl) ?: return null
        return "https://apps.samsung.com/theme/ProductDetail.as?productId=$contentId"
    }

    private fun detectOneUiVersion(isSamsung: Boolean, androidMajor: Int): String {
        if (!isSamsung) return "N/A (Non-Samsung)"
        val semInt = runCatching {
            val field = Build.VERSION::class.java.getDeclaredField("SEM_PLATFORM_INT")
            field.getInt(null)
        }.getOrNull()

        if (semInt != null && semInt >= 100000) {
            val major = (semInt - 90000) / 10000
            val minor = (semInt % 10000) / 100
            return "One UI $major.$minor"
        }
        return when (androidMajor) {
            16 -> "One UI 8.0"
            15 -> "One UI 7.0"
            14 -> "One UI 6.x"
            13 -> "One UI 5.x"
            12 -> "One UI 4.x"
            11 -> "One UI 3.x"
            else -> "One UI"
        }
    }

    @Suppress("DEPRECATION")
    private fun detectScreenResolution(context: Context): String {
        return runCatching {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bounds = wm.currentWindowMetrics.bounds
                "${bounds.width()} x ${bounds.height()} px"
            } else {
                val metrics = DisplayMetrics()
                wm.defaultDisplay.getRealMetrics(metrics)
                "${metrics.widthPixels} x ${metrics.heightPixels} px"
            }
        }.getOrDefault("Unavailable")
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Attempts genuine Samsung Galaxy Themes resolution in order:
     * 1. Native deep link `samsungapps://ThemeDetail/<ContentID>` targeting `com.samsung.android.themestore`
     * 2. Direct VIEW intent for custom `galaxyStoreUrl`
     * 3. Launch `com.samsung.android.themestore` (Galaxy Themes home / My Stuff access)
     * 4. Web fallback `https://apps.samsung.com/theme/ProductDetail.as?productId=<ContentID>` if Content ID exists
     */
    fun openGalaxyThemeContent(context: Context, storeUrlOrContentId: String? = null): GalaxyThemesLaunchOutcome {
        val deepLink = buildGalaxyThemeDeepLink(storeUrlOrContentId)
        val hasGalaxyThemes = isPackageInstalled(context, PKG_GALAXY_THEMES)

        if (deepLink != null && hasGalaxyThemes) {
            val targeted = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
                setPackage(PKG_GALAXY_THEMES)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(targeted) }.isSuccess) {
                return GalaxyThemesLaunchOutcome.OPENED_THEME_DETAIL_APP
            }
            val generic = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(generic) }.isSuccess) {
                return GalaxyThemesLaunchOutcome.OPENED_THEME_DETAIL_APP
            }
        }

        val rawUrl = storeUrlOrContentId?.trim().orEmpty()
        if (rawUrl.startsWith("samsungapps://", ignoreCase = true) || rawUrl.startsWith("https://", ignoreCase = true)) {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(viewIntent) }.isSuccess) {
                return if (rawUrl.startsWith("https://", ignoreCase = true)) {
                    GalaxyThemesLaunchOutcome.OPENED_WEB_FALLBACK
                } else {
                    GalaxyThemesLaunchOutcome.OPENED_THEME_DETAIL_APP
                }
            }
        }

        val launchIntent = context.packageManager.getLaunchIntentForPackage(PKG_GALAXY_THEMES)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchIntent != null && runCatching { context.startActivity(launchIntent) }.isSuccess) {
            return GalaxyThemesLaunchOutcome.OPENED_THEME_STORE_CATALOG
        }

        val webFallback = buildGalaxyThemeWebFallbackUrl(storeUrlOrContentId)
        if (webFallback != null) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webFallback)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(webIntent) }.isSuccess) {
                return GalaxyThemesLaunchOutcome.OPENED_WEB_FALLBACK
            }
        }

        return GalaxyThemesLaunchOutcome.NOT_AVAILABLE_ON_DEVICE
    }

    fun openGalaxyThemes(context: Context, storeUrl: String? = null): Boolean {
        val outcome = openGalaxyThemeContent(context, storeUrl)
        return outcome != GalaxyThemesLaunchOutcome.NOT_AVAILABLE_ON_DEVICE
    }

    /**
     * Navigates directly to the user's device Home Screen so they can perform the
     * Samsung two-finger pinch gesture -> Themes -> My Stuff -> Select -> Apply.
     */
    fun openSamsungHomeScreenForPinch(context: Context): Boolean {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(homeIntent) }.isSuccess
    }

    fun openSamsungThemeDesignerPortal(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(URL_SAMSUNG_THEMES_PORTAL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openSamsungSellerPortal(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(URL_SAMSUNG_SELLER_PORTAL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openSystemLanguageSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_LOCALE_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openDeveloperOptions(context: Context): Boolean {
        val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(devIntent) }.isSuccess) return true
        val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(settingsIntent) }.isSuccess
    }
}
