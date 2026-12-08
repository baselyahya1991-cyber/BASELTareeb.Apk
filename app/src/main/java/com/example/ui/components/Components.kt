package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ThemePackage
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.RoyalNavy950

@DrawableRes
fun resolvePreviewDrawable(previewKey: String): Int = when (previewKey.lowercase()) {
    "pearl_light" -> R.drawable.img_theme_pearl_light_1796735268306
    "obsidian_dark" -> R.drawable.img_theme_obsidian_dark_1796735268856
    else -> R.drawable.img_theme_royal_navy_1796735268246
}

fun parseHexColor(hex: String, fallback: Color): Color =
    runCatching {
        val clean = hex.trim().removePrefix("#")
        val value = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000L or value) else Color(value)
    }.getOrDefault(fallback)

@Composable
fun BaselBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(18.dp),
        color = RoyalNavy900,
        border = BorderStroke(1.5.dp, ChampagneGold500.copy(alpha = 0.7f)),
        shadowElevation = 6.dp
    ) {
        Image(
            painter = painterResource(id = R.drawable.basel_arabic_icon_1796735267473),
            contentDescription = "BASEL Arabic Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun ThemePreviewImage(
    theme: ThemePackage,
    modifier: Modifier = Modifier
) {
    if (theme.previewImageUrl.startsWith("http", ignoreCase = true)) {
        AsyncImage(
            model = theme.previewImageUrl,
            contentDescription = theme.titleEn,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = resolvePreviewDrawable(theme.previewKey)),
            contentDescription = theme.titleEn,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

enum class PreviewMode {
    SHOWCASE,
    HOME_SCREEN,
    LOCK_SCREEN,
    ICONS_GRID,
    SETTINGS_UI,
    ARABIC_TEXT
}

@Composable
fun OneUiInteractivePreview(
    theme: ThemePackage,
    mode: PreviewMode,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = parseHexColor(theme.primaryHex, RoyalNavy900)
    val accent = parseHexColor(theme.accentHex, ChampagneGold400)
    val surface = parseHexColor(theme.surfaceHex, RoyalNavy950)
    val isDarkBg = (surface.red * 0.299f + surface.green * 0.587f + surface.blue * 0.114f) < 0.55f
    val onSurface = if (isDarkBg) Color(0xFFF5F8FF) else Color(0xFF0B1B36)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = surface)
    ) {
        when (mode) {
            PreviewMode.SHOWCASE -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    ThemePreviewImage(theme = theme, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, RoyalNavy950.copy(alpha = 0.78f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) theme.titleAr else theme.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${theme.supportedOneUi} • v${theme.version}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold400
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = ChampagneGold400
                        )
                    }
                }
            }

            PreviewMode.HOME_SCREEN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(primary, surface)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("10:09", color = onSurface, style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Wifi, null, tint = onSurface, modifier = Modifier.size(14.dp))
                            Icon(Icons.Rounded.SignalCellularAlt, null, tint = onSurface, modifier = Modifier.size(14.dp))
                            Icon(Icons.Rounded.BatteryFull, null, tint = accent, modifier = Modifier.size(14.dp))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = onSurface.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "الثلاثاء، ٨ ديسمبر" else "Tue, Dec 8",
                                    color = accent,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "BASEL Arabic • One UI",
                                    color = onSurface.copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text("24°C", color = onSurface, style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val icons = listOf(
                            Icons.Rounded.Call to if (isArabic) "الهاتف" else "Phone",
                            Icons.AutoMirrored.Rounded.Message to if (isArabic) "الرسائل" else "Messages",
                            Icons.Rounded.CameraAlt to if (isArabic) "الكاميرا" else "Camera",
                            Icons.Rounded.Settings to if (isArabic) "الإعدادات" else "Settings"
                        )
                        icons.forEach { (icon, label) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(accent.copy(alpha = 0.22f))
                                        .border(1.dp, accent, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(label, color = onSurface, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            PreviewMode.LOCK_SCREEN -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.radialGradient(listOf(primary, surface)))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = accent, modifier = Modifier.size(22.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "10:09",
                            style = MaterialTheme.typography.displaySmall,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) "الثلاثاء • تعريب باسل الشرعاوي" else "Tuesday • BASEL Arabic",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = onSurface.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Notifications, null, tint = accent, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isArabic) "إشعارات One UI معربة بالكامل" else "Arabic One UI Notification Card",
                                color = onSurface,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            PreviewMode.ICONS_GRID -> {
                val sampleIcons = listOf(
                    Icons.Rounded.Call to "الهاتف",
                    Icons.AutoMirrored.Rounded.Message to "الرسائل",
                    Icons.Rounded.PhotoLibrary to "الاستوديو",
                    Icons.Rounded.CameraAlt to "الكاميرا",
                    Icons.Rounded.Settings to "الضبط",
                    Icons.Rounded.Public to "الإنترنت",
                    Icons.Rounded.Folder to "ملفاتي",
                    Icons.Rounded.Email to "البريد"
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = if (isArabic) "حزمة أيقونات One UI العربية" else "One UI Squircle Icon Pack",
                        color = accent,
                        style = MaterialTheme.typography.titleSmall
                    )
                    sampleIcons.chunked(4).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            row.forEach { (icon, label) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(primary)
                                            .border(1.2.dp, accent, RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(label, color = onSurface, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            PreviewMode.SETTINGS_UI -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isArabic) "الضبط السريع والواجهة" else "One UI Settings & Quick Panel",
                        color = accent,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(Icons.Rounded.Wifi, Icons.Rounded.Bluetooth, Icons.Rounded.DarkMode, Icons.Rounded.Palette)
                            .forEachIndexed { idx, ic ->
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(if (idx != 1) accent else onSurface.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        ic,
                                        null,
                                        tint = if (idx != 1) RoyalNavy950 else onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                    }
                    val rows = if (isArabic) {
                        listOf("الاتصالات والشبكة", "الشاشة والخطوط العربية", "حول الهاتف • تعريب - باسل الشرعاوي")
                    } else {
                        listOf("Connections & Network", "Display & Arabic Typography", "About Phone • BASEL Signature")
                    }
                    rows.forEach { title ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = primary.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = title,
                                color = onSurface,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            PreviewMode.ARABIC_TEXT -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(surface)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "معاينة النصوص العربية والاتجاه RTL",
                        style = MaterialTheme.typography.titleLarge,
                        color = accent
                    )
                    Text(
                        text = "أبجد هوز حطي كلمن • تجربة قراءة عربية واضحة وموزونة على شاشات Samsung Galaxy بتصميم باسل الشرعاوي.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge("Cairo Bold", primary, accent)
                        StatusBadge("Tajawal Regular", accent, RoyalNavy950)
                        StatusBadge("RTL Ready", primary, Color.White)
                    }
                }
            }
        }
    }
}
