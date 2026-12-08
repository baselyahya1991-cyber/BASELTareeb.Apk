package com.example.core.samsung

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.core.device.SamsungDeviceInspector
import com.example.data.model.BrandConfig
import com.example.data.model.ThemePackage
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class GeneratedThemeBundle(
    val file: File,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String
)

object SamsungThemeProjectGenerator {

    fun packageDirectory(context: Context): File {
        val dir = File(context.filesDir, "basel_packages")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * Generates a complete Samsung Galaxy Themes Studio specification & asset starter pack (.zip)
     * aligned with Samsung's official `.stp` -> GTS `Export APK` -> Seller Portal workflow.
     */
    fun generateStudioProjectBundle(context: Context, theme: ThemePackage): GeneratedThemeBundle {
        val safeSlug = theme.id.ifBlank { "basel_theme" }
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val fileName = "${safeSlug}_v${theme.version}_GTS_Starter.zip"
        val outFile = File(packageDirectory(context), fileName)

        ZipOutputStream(FileOutputStream(outFile)).use { zip ->
            writeZipEntry(zip, "theme_manifest.json", buildManifestJson(theme))
            writeZipEntry(zip, "assets_spec.json", buildAssetsSpecJson(theme))
            writeZipEntry(zip, "partner_checklist.json", buildPartnerChecklistJson(theme))
            writeZipEntry(zip, "res/values/colors.xml", buildOneUiColorsXml(theme))
            writeZipEntry(zip, "res/values-ar/strings.xml", buildArabicLocaleXml(theme))
            writeZipEntry(zip, "res/values/dimens.xml", buildOneUiDimensXml())
            writeZipEntry(zip, "README_SAMSUNG_WORKFLOW.md", buildPublishingGuide(theme))
        }

        val sha256 = computeSha256(outFile)
        return GeneratedThemeBundle(
            file = outFile,
            fileName = fileName,
            sizeBytes = outFile.length(),
            sha256 = sha256
        )
    }

    /**
     * Generates a multi-page Partner Portfolio PDF ready for Samsung Theme Designer Recruitment
     * (minimum 3 original theme concepts covering Lock Screen, Home Screen, App Icons, Quick Panel,
     * Dialer/Messages, and Settings UI) with official attribution: تعريب - باسل الشرعاوي.
     */
    fun generatePartnerPortfolioPdf(
        context: Context,
        themes: List<ThemePackage>,
        brandConfig: BrandConfig
    ): GeneratedThemeBundle {
        val fileName = "BASEL_Arabic_Samsung_Partner_Portfolio.pdf"
        val outFile = File(packageDirectory(context), fileName)
        val concepts = themes.take(6)

        val pdf = PdfDocument()
        val pageWidth = 595 // A4 portrait @ 72dpi
        val pageHeight = 842

        // Cover Page
        val coverInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val coverPage = pdf.startPage(coverInfo)
        drawPortfolioCoverPage(coverPage.canvas, pageWidth, pageHeight, concepts, brandConfig)
        pdf.finishPage(coverPage)

        // Individual Theme Concept Pages
        concepts.forEachIndexed { index, theme ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 2).create()
            val page = pdf.startPage(pageInfo)
            drawThemeConceptPage(page.canvas, pageWidth, pageHeight, index + 1, theme, brandConfig)
            pdf.finishPage(page)
        }

        FileOutputStream(outFile).use { stream ->
            pdf.writeTo(stream)
        }
        pdf.close()

        val sha256 = computeSha256(outFile)
        return GeneratedThemeBundle(
            file = outFile,
            fileName = fileName,
            sizeBytes = outFile.length(),
            sha256 = sha256
        )
    }

    private fun drawPortfolioCoverPage(
        canvas: Canvas,
        width: Int,
        height: Int,
        concepts: List<ThemePackage>,
        brandConfig: BrandConfig
    ) {
        val bgPaint = Paint().apply { color = Color.parseColor("#0B1B36") }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D4AF37") }
        val whiteTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val goldSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5C662")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCE6F7")
            textSize = 11.5f
        }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#132B52") }

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        canvas.drawRect(40f, 52f, width - 40f, 56f, goldPaint)

        canvas.drawText("BASEL Arabic", 40f, 96f, whiteTitle)
        canvas.drawText("Samsung Galaxy Themes Partner Portfolio Submission", 40f, 122f, goldSub)
        canvas.drawText(
            "${brandConfig.brandingBanner}  |  ${brandConfig.developerNameEn}",
            40f,
            148f,
            bodyPaint
        )

        canvas.drawRoundRect(RectF(40f, 178f, width - 40f, 326f), 14f, 14f, cardPaint)
        canvas.drawText("Submission Compliance Summary", 58f, 208f, goldSub)
        val summaryLines = listOf(
            "1. Applicant / Brand: ${brandConfig.brandName} (${brandConfig.developerNameEn})",
            "2. Arabic Attribution: ${brandConfig.brandingBanner}",
            "3. Included Concepts: ${concepts.size} original themes (Samsung minimum required: 3)",
            "4. Target OS & UI: Android 11 - 16 / Samsung One UI 3.1 - One UI 8.0",
            "5. Package Pipeline: .stp (Galaxy Themes Studio) -> Export APK -> Samsung Seller Portal",
            "6. Contact Email: ${brandConfig.supportEmail}"
        )
        var y = 232f
        summaryLines.forEach { line ->
            canvas.drawText(line, 58f, y, bodyPaint)
            y += 17f
        }

        canvas.drawText("Included Theme Concepts", 40f, 362f, goldSub)
        var cardTop = 380f
        concepts.forEachIndexed { idx, theme ->
            canvas.drawRoundRect(
                RectF(40f, cardTop, width - 40f, cardTop + 58f),
                10f,
                10f,
                cardPaint
            )
            val swatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = safeColorInt(theme.primaryHex, "#0B1B36")
            }
            val accentDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = safeColorInt(theme.accentHex, "#D4AF37")
            }
            canvas.drawCircle(68f, cardTop + 29f, 14f, swatchPaint)
            canvas.drawCircle(68f, cardTop + 29f, 6f, accentDot)

            canvas.drawText(
                "Concept ${idx + 1}: ${theme.titleEn} (${theme.titleAr})",
                96f,
                cardTop + 24f,
                goldSub.apply { textSize = 12.5f }
            )
            canvas.drawText(
                "v${theme.version}  |  Android ${theme.minAndroidVersion}-${theme.maxAndroidVersion}  |  ${theme.supportedOneUi}",
                96f,
                cardTop + 44f,
                bodyPaint
            )
            cardTop += 68f
        }

        canvas.drawText(
            "Note: Galaxy Themes visibility requires Samsung Partner approval & real device verification.",
            40f,
            height - 42f,
            bodyPaint
        )
    }

    private fun drawThemeConceptPage(
        canvas: Canvas,
        width: Int,
        height: Int,
        conceptIndex: Int,
        theme: ThemePackage,
        brandConfig: BrandConfig
    ) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B1B36") }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val darkLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1B36")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val darkBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 10.5f
        }

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        canvas.drawRect(0f, 0f, width.toFloat(), 108f, navyPaint)

        canvas.drawText("CONCEPT #$conceptIndex  -  ${theme.titleEn}", 36f, 44f, titlePaint)
        canvas.drawText("${theme.titleAr}  |  ${brandConfig.brandingBanner}", 36f, 70f, goldPaint)
        canvas.drawText(
            "Target: Android ${theme.minAndroidVersion}-${theme.maxAndroidVersion} | ${theme.supportedOneUi} | v${theme.version}",
            36f,
            92f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1"); textSize = 10.5f }
        )

        val primaryColor = safeColorInt(theme.primaryHex, "#0B1B36")
        val accentColor = safeColorInt(theme.accentHex, "#D4AF37")
        val surfaceColor = safeColorInt(theme.surfaceHex, "#10254A")

        // Draw 3 phone mockups side by side: Lock Screen, Home Screen, Quick Panel / Dialer
        val frameTop = 136f
        val frameWidth = 154f
        val frameHeight = 290f
        val gaps = listOf(36f, 220f, 404f)
        val labels = listOf("Lock Screen & Clock", "Home & App Icons", "Quick Panel & Dialer")

        gaps.forEachIndexed { col, x ->
            canvas.drawText(labels[col], x, frameTop - 8f, darkLabel)
            val phonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceColor }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
            val rect = RectF(x, frameTop, x + frameWidth, frameTop + frameHeight)
            canvas.drawRoundRect(rect, 18f, 18f, phonePaint)
            canvas.drawRoundRect(rect, 18f, 18f, borderPaint)

            val innerHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor }
            val accentBrush = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
            val mockupText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isColorDark(surfaceColor)) Color.WHITE else Color.parseColor("#0B1B36")
                textSize = 11f
            }

            when (col) {
                0 -> {
                    canvas.drawText(
                        "10:09",
                        x + 42f,
                        frameTop + 92f,
                        Paint(accentBrush).apply { textSize = 26f; typeface = Typeface.DEFAULT_BOLD }
                    )
                    canvas.drawText(brandConfig.brandingBanner, x + 22f, frameTop + 122f, mockupText)
                    canvas.drawRoundRect(
                        RectF(x + 14f, frameTop + 190f, x + frameWidth - 14f, frameTop + 245f),
                        10f,
                        10f,
                        innerHeader
                    )
                    canvas.drawText("RTL Notification", x + 28f, frameTop + 222f, Paint(mockupText).apply { color = Color.WHITE })
                }
                1 -> {
                    canvas.drawRoundRect(
                        RectF(x + 14f, frameTop + 34f, x + frameWidth - 14f, frameTop + 90f),
                        12f,
                        12f,
                        innerHeader
                    )
                    canvas.drawText("BASEL Weather", x + 26f, frameTop + 66f, Paint(mockupText).apply { color = Color.WHITE })
                    for (r in 0..1) {
                        for (c in 0..2) {
                            val ix = x + 18f + c * 42f
                            val iy = frameTop + 135f + r * 52f
                            canvas.drawRoundRect(RectF(ix, iy, ix + 32f, iy + 32f), 9f, 9f, accentBrush)
                        }
                    }
                }
                else -> {
                    for (c in 0..3) {
                        canvas.drawCircle(x + 26f + c * 34f, frameTop + 56f, 12f, if (c != 2) accentBrush else innerHeader)
                    }
                    for (r in 0..2) {
                        val ry = frameTop + 96f + r * 46f
                        canvas.drawRoundRect(
                            RectF(x + 14f, ry, x + frameWidth - 14f, ry + 34f),
                            10f,
                            10f,
                            innerHeader
                        )
                    }
                }
            }
        }

        // Spec Breakdown Table
        val specTop = 468f
        canvas.drawText("Galaxy Themes Studio Technical Asset Specification", 36f, specTop, darkLabel)
        val specs = listOf(
            "Primary Token: ${theme.primaryHex}   |   Accent Token: ${theme.accentHex}   |   Surface Token: ${theme.surfaceHex}",
            "Supported Device Families: ${theme.supportedFamilies.joinToString(", ")}",
            "Coverage: Home Screen, Lock Screen, Squircle Icons, Quick Panel, Dialer, Messages, Settings",
            "Content ID / Deep Link: ${SamsungDeviceInspector.buildGalaxyThemeDeepLink(theme.galaxyStoreUrl) ?: "Pending Partner Approval"}",
            "Distribution Status: ${theme.distributionStatus}   |   Developer: ${brandConfig.developerNameEn} (${brandConfig.developerNameAr})"
        )
        var sy = specTop + 22f
        specs.forEach { line ->
            canvas.drawText("• $line", 36f, sy, darkBody)
            sy += 20f
        }

        // Description box
        val descBox = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRoundRect(RectF(36f, sy + 14f, width - 36f, sy + 94f), 10f, 10f, descBox)
        canvas.drawText("Theme Description:", 48f, sy + 36f, darkLabel)
        val chunkedDesc = theme.descriptionEn.chunked(82).take(2)
        chunkedDesc.forEachIndexed { idx, line ->
            canvas.drawText(line, 48f, sy + 56f + idx * 16f, darkBody)
        }

        canvas.drawText(
            "Generated by BASEL Arabic • ${brandConfig.brandingBanner}",
            36f,
            height - 32f,
            darkBody
        )
    }

    private fun safeColorInt(hex: String, fallback: String): Int =
        runCatching { Color.parseColor(hex) }
            .getOrElse { Color.parseColor(fallback) }

    private fun isColorDark(colorInt: Int): Boolean {
        val r = Color.red(colorInt) / 255.0
        val g = Color.green(colorInt) / 255.0
        val b = Color.blue(colorInt) / 255.0
        return (0.299 * r + 0.587 * g + 0.114 * b) < 0.55
    }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun sharePackageFile(context: Context, file: File): Boolean {
        if (!file.exists()) return false
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mime = when {
            file.name.endsWith(".apk", ignoreCase = true) -> "application/vnd.android.package-archive"
            file.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            else -> "application/zip"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "BASEL Arabic - ${file.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "BASEL Arabic").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(chooser) }.isSuccess
    }

    private fun writeZipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    fun buildManifestJson(theme: ThemePackage): String = """
        {
          "platform": "BASEL Arabic - Samsung Galaxy Themes Studio Project",
          "authoringProjectFormat": ".stp (Samsung Theme Project)",
          "exportOutputFormat": "GTS-exported Partner-signed .apk",
          "themeId": "${theme.id}",
          "titleAr": "${theme.titleAr}",
          "titleEn": "${theme.titleEn}",
          "version": "${theme.version}",
          "developer": "باسل الشرعاوي (BASEL AL-SHARAWI)",
          "brandingPhrase": "تعريب - باسل الشرعاوي",
          "brand": "BASEL",
          "galaxyStoreDeepLink": "${SamsungDeviceInspector.buildGalaxyThemeDeepLink(theme.galaxyStoreUrl) ?: ""}",
          "targetAndroidRange": "${theme.minAndroidVersion}-${theme.maxAndroidVersion}",
          "targetOneUi": "${theme.supportedOneUi}",
          "supportedFamilies": ${theme.supportedFamilies.joinToString(prefix = "[", postfix = "]") { "\"$it\"" }},
          "tokens": {
            "primaryColor": "${theme.primaryHex}",
            "accentColor": "${theme.accentHex}",
            "surfaceColor": "${theme.surfaceHex}"
          }
        }
    """.trimIndent()

    fun buildAssetsSpecJson(theme: ThemePackage): String = """
        {
          "studioVersion": "Samsung Galaxy Themes Studio (latest matching One UI ${theme.supportedOneUi})",
          "requiredModulesForSamsungQA": [
            { "module": "lock_screen", "elements": ["wallpaper_or_video", "clock_widget_style", "shortcut_icons"] },
            { "module": "home_screen", "elements": ["home_wallpaper", "page_indicator", "folder_popup", "badge_color"] },
            { "module": "app_icons", "elements": ["32_plus_custom_samsung_app_icons", "3rd_party_icon_tray_frame"] },
            { "module": "quick_panel_and_notifications", "elements": ["qs_tile_active_tint", "brightness_slider", "notification_card_bg"] },
            { "module": "dialer_contacts_messages", "elements": ["keypad_tint", "action_fab", "chat_bubble_rtl"] },
            { "module": "settings_and_aod", "elements": ["header_accent", "list_divider", "aod_clock_tint"] }
          ],
          "attribution": "تعريب - باسل الشرعاوي"
        }
    """.trimIndent()

    fun buildPartnerChecklistJson(theme: ThemePackage): String = """
        {
          "portfolioPdfSubmitted": false,
          "partnerDesignerApproved": ${SamsungDeviceInspector.extractContentId(theme.galaxyStoreUrl) != null},
          "stpProjectCompiledInGts": false,
          "gtsApkSignedAndUploadedToSellerPortal": ${SamsungDeviceInspector.extractContentId(theme.galaxyStoreUrl) != null},
          "verifiedOnPhysicalSamsungDevicePinchToThemes": false,
          "sellerPortalUrl": "${SamsungDeviceInspector.URL_SAMSUNG_SELLER_PORTAL}",
          "developerPortalUrl": "${SamsungDeviceInspector.URL_SAMSUNG_THEMES_PORTAL}"
        }
    """.trimIndent()

    private fun buildOneUiColorsXml(theme: ThemePackage): String = """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <!-- BASEL Arabic One UI Color Tokens | تعريب - باسل الشرعاوي -->
            <color name="sesl_primary_color">${theme.primaryHex}</color>
            <color name="sesl_accent_gold">${theme.accentHex}</color>
            <color name="sesl_background_color">${theme.surfaceHex}</color>
            <color name="quick_panel_bg">${theme.surfaceHex}</color>
            <color name="quick_panel_toggle_active">${theme.accentHex}</color>
            <color name="notification_card_bg">${theme.primaryHex}</color>
            <color name="lockscreen_clock_color">${theme.accentHex}</color>
            <color name="settings_header_accent">${theme.accentHex}</color>
        </resources>
    """.trimIndent()

    private fun buildArabicLocaleXml(theme: ThemePackage): String = """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <string name="basel_theme_title">${theme.titleAr}</string>
            <string name="basel_branding">تعريب - باسل الشرعاوي</string>
            <string name="basel_brand_owner">باسل الشرعاوي</string>
            <string name="basel_category">${theme.category}</string>
        </resources>
    """.trimIndent()

    private fun buildOneUiDimensXml(): String = """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <dimen name="sesl_card_corner_radius">24dp</dimen>
            <dimen name="sesl_icon_squircle_radius">18dp</dimen>
            <dimen name="quick_panel_tile_radius">20dp</dimen>
        </resources>
    """.trimIndent()

    fun buildPublishingGuide(theme: ThemePackage): String = """
        # Samsung Galaxy Themes Publishing & Pinch-to-Apply Workflow — ${theme.titleEn}
        Brand: BASEL Arabic
        Attribution: تعريب - باسل الشرعاوي (BASEL AL-SHARAWI)

        ## Verified Samsung Technical Architecture
        - Authoring format: `.stp` (Samsung Theme Project) created in **Samsung Galaxy Themes Studio (GTS)**.
        - Exported binary format: GTS-exported `.apk` signed and distributed through **Galaxy Themes** (`com.samsung.android.themestore` / `com.samsung.android.theme.themecenter`).
        - Security boundary: Third-party Android apps outside Samsung's Partner pipeline cannot silently insert themes into Home Screen Pinch -> Themes.

        ## Remaining Steps to Appear Inside Samsung Home Screen Pinch -> Themes
        1. Apply during **Samsung Theme Designer Recruitment** using the generated 3+ concept Portfolio PDF (`developer.samsung.com/galaxy-themes`).
        2. Build the `.stp` project in Galaxy Themes Studio using `assets_spec.json` and `res/values/colors.xml`.
        3. Use GTS **Export APK** targeting Android ${theme.minAndroidVersion}-${theme.maxAndroidVersion} (${theme.supportedOneUi}) and upload to **Samsung Seller Portal** (`seller.samsungapps.com`).
        4. After QA approval, paste the published Content ID (`samsungapps://ThemeDetail/<ContentID>`) in the BASEL Arabic Owner Admin Panel.
        5. Verify on a real Samsung Galaxy device: Home Screen -> Two-Finger Pinch -> Themes -> My Stuff -> Select Theme -> Apply.
    """.trimIndent()
}
