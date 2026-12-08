package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.BrandConfig
import com.example.ui.components.BaselBrandLogo
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.RoyalNavy950

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperAndBrandingScreen(
    brandConfig: BrandConfig,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(strings.developerTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
            // Official Developer Identity Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalNavy900),
                    border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BaselBrandLogo(size = 84.dp)
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = brandConfig.developerNameAr,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = brandConfig.developerNameEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampagneGold400
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ChampagneGold500.copy(alpha = 0.18f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, null, tint = ChampagneGold400)
                                Text(
                                    text = "Brand: ${brandConfig.brandName}",
                                    color = ChampagneGold400,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isAr) brandConfig.supportNotesAr else brandConfig.supportNotesEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${brandConfig.phoneNumber}"))
                                    runCatching { context.startActivity(dial) }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold500,
                                    contentColor = RoyalNavy950
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Call, null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.callDeveloperBtn, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${brandConfig.supportEmail}"))
                                    runCatching { context.startActivity(mail) }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Email, null, tint = ChampagneGold400)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.emailDeveloperBtn, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Social & Official Channels
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isAr) "بيانات التواصل والروابط الرسمية" else "Official Contact & Links",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Phone: ${brandConfig.phoneNumber}")
                        Text("Email: ${brandConfig.supportEmail}")
                        val links = listOfNotNull(
                            brandConfig.telegramUrl.takeIf { it.isNotBlank() }?.let { "Telegram" to it },
                            brandConfig.youtubeUrl.takeIf { it.isNotBlank() }?.let { "YouTube" to it },
                            brandConfig.xUrl.takeIf { it.isNotBlank() }?.let { "X (Twitter)" to it },
                            brandConfig.websiteUrl.takeIf { it.isNotBlank() }?.let { "Samsung Themes Portal" to it }
                        )
                        links.forEach { (label, url) ->
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Language, null)
                                Spacer(Modifier.width(8.dp))
                                Text(label)
                            }
                        }
                    }
                }
            }

            // Honest Technical Investigation: Branding Inside Samsung Settings > About phone
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.55f)),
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
                            Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = strings.phoneBrandingTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Official Signature Card Preview
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalNavy950,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = brandConfig.brandingBanner,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold400,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Developer: ${brandConfig.developerNameAr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Phone Number: ${brandConfig.phoneNumber}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Text(
                            text = if (isAr) {
                                "الحقيقة التقنية: صفحة «الإعدادات > حول الهاتف» (SecSettings) محمية بتوقيع النظام (Platform Key) وصلاحيات System/Priv-App. لا يمكن لأي تطبيق عادي أو ثيم Galaxy Themes تعديل نصوص «حول الهاتف» الأصلية دون صلاحيات النظام أو حزمة RRO موقعة بمفتاح النظام. لذلك يوفر BASEL Arabic البديل الشرعي الموثوق: بطاقة توقيع المطور الحية أعلاه (القابلة للتعديل فوراً من لوحة تحكم المالك) وتضمينها داخل حزم Theme Studio المصدرة."
                            } else {
                                "Technical Reality: Samsung's 'Settings > About phone' (SecSettings) is protected by Android's platform signature and system-level CSC/RRO overlays. Standard Play-compliant APKs and Galaxy Themes cannot inject custom lines into the OS 'About phone' screen without system/platform signing. BASEL Arabic provides the reliable legitimate alternative: the live Owner-editable Branding Certificate above, plus automatic embedding inside every exported Theme Studio bundle."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
