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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.device.SamsungDeviceInspector
import com.example.core.i18n.LocalAppStrings
import com.example.ui.theme.ChampagneGold400
import com.example.ui.theme.ChampagneGold500
import com.example.ui.theme.RoyalNavy900
import com.example.ui.theme.RoyalNavy950

private data class GuideStep(
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstallationGuideScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isAr = strings.isArabic
    val context = LocalContext.current

    val userPinchSteps = listOf(
        GuideStep(
            "تثبيت الثيم المعتمد في Galaxy Themes",
            "Install Verified Theme via Galaxy Themes",
            "افتح رابط الثيم داخل Samsung Galaxy Themes واضغط تنزيل (Download)، أو ثبّت ملف .apk المصدّر والموقع من شريك سامسونج.",
            "Open the theme link inside Samsung Galaxy Themes and tap Download, or install a Samsung Partner-signed GTS theme APK."
        ),
        GuideStep(
            "العودة إلى شاشة One UI الرئيسية",
            "Return to Samsung Home Screen",
            "اضغط زر الرئيسية (أو استخدم زر «الانتقال للشاشة الرئيسية» أدناه) للوقوف على شاشة Samsung One UI Launcher.",
            "Return to your Samsung Galaxy One UI Home Screen (or use the Home Screen button below)."
        ),
        GuideStep(
            "حركة القرص بإصبعين (Two-Finger Pinch)",
            "Two-Finger Pinch Gesture",
            "ضع إصبعين على مساحة فارغة من الشاشة الرئيسية وقم بضمهما للداخل لفتح قائمة تخصيص الشاشة الرئيسية في سامسونج.",
            "Place two fingers on an empty space on the home screen and pinch inward to open Samsung's Home Screen customization view."
        ),
        GuideStep(
            "الدخول إلى «الثيمات > أغراضي (Themes > My Stuff)»",
            "Open 'Themes > My Stuff'",
            "اضغط أيقونة «الثيمات / Themes» في الشريط السفلي ثم افتح القائمة «أغراضي / My Stuff» للعثور على ثيمات BASEL Arabic المثبتة.",
            "Tap the 'Themes' icon at the bottom, then open 'Menu > My Stuff > Themes' to locate your installed BASEL Arabic themes."
        ),
        GuideStep(
            "فتح تفاصيل الثيم والضغط على «تطبيق / Apply»",
            "Select Theme & Tap Apply",
            "اختر ثيم BASEL Arabic واضغط «تطبيق / Apply». سيتم تفعيل المظهر والأيقونات وشاشة القفل ولوحة التحكم عبر خدمة ثيمات سامسونج الرسمية.",
            "Select your BASEL Arabic theme and tap 'Apply'. Samsung's Theme Service applies the package across Home, Lock, Icons, and Quick Panel."
        )
    )

    val partnerStudioSteps = listOf(
        GuideStep(
            "١. تقديم ملف الأعمال (3+ ثيمات PDF) لاعتماد الشريك",
            "1. Samsung Theme Designer Recruitment Approval",
            "تفتح سامسونج باب التسجيل الدوري للمصممين، وتشترط تقديم ملف PDF واحد مبني على Starter Kit يحتوي 3 مفاهيم كاملة (قفل، رئيسية، أيقونات، هاتف، رسائل، ضبط سريع).",
            "Samsung requires passing Theme Designer Recruitment using a single PDF portfolio built from the Starter Kit with 3+ complete concepts across all required One UI screens."
        ),
        GuideStep(
            "٢. إنشاء مشروع .stp في Galaxy Themes Studio (GTS)",
            "2. Author .stp Project in Galaxy Themes Studio",
            "صدّر حزمة الموارد (.zip) من BASEL Arabic ثم استورد الألوان والخطوط والأيقونات داخل برنامج Galaxy Themes Studio على الكمبيوتر بصيغة .stp.",
            "Export the Starter Asset Kit (.zip) from BASEL Arabic, then author the official .stp project inside Samsung Galaxy Themes Studio matching your target One UI version."
        ),
        GuideStep(
            "٣. تصدير .apk من GTS ورفعه في Samsung Seller Portal",
            "3. GTS 'Export APK' & Samsung Seller Portal Upload",
            "بعد الموافقة، صدّر حزمة .apk الموقعة من GTS وقم برفعها عبر تبويب Binary في seller.samsungapps.com لاجتياز فحص الجودة (QA).",
            "Inside GTS, run 'Export APK' targeting Android 11–16 and upload the binary under the Binary tab on seller.samsungapps.com for Samsung QA review."
        ),
        GuideStep(
            "٤. ربط Content ID والتحقق على جهاز Samsung حقيقي",
            "4. Link Content ID & Verify on Physical Galaxy Device",
            "بعد النشر الرسمي، أدخل Content ID (samsungapps://ThemeDetail/<ID>) في لوحة تحكم المالك لتفعيل الفتح المباشر. لا يتم تأكيد الظهور في Galaxy Themes إلا بعد الاختبار على جهاز سامسونج فعلي.",
            "Once live, enter the published Content ID (samsungapps://ThemeDetail/<ID>) in the Owner Admin Panel. Visibility in Pinch -> Themes must always be verified on a real Samsung Galaxy device."
        )
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(strings.guideTitle) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalNavy900),
                    border = BorderStroke(1.dp, ChampagneGold500.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Security, null, tint = ChampagneGold400)
                            Text(
                                text = "${strings.samsungPublishingNoteTitle} • ${strings.brandingPhrase}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ChampagneGold400,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isAr) {
                                "حقيقة تقنية مهمة: لا يستطيع أي تطبيق أندرويد خارجي إدراج ثيمات تلقائياً في شاشة القرص بإصبعين. يجب أن تمر الحزمة عبر مشروع .stp في Galaxy Themes Studio ثم Export APK وتوقيع واعتماد Samsung Seller Portal."
                            } else {
                                "Important Technical Scope: Standard Android apps cannot inject themes directly into Samsung's Home Screen Pinch -> Themes catalog. Themes must be compiled as .stp -> GTS Export APK -> Samsung Seller Portal QA with Partner Designer approval."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { SamsungDeviceInspector.openGalaxyThemes(context) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold500,
                                    contentColor = RoyalNavy950
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Launch, null)
                                Spacer(Modifier.width(6.dp))
                                Text(strings.openGalaxyThemesBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { SamsungDeviceInspector.openSamsungHomeScreenForPinch(context) },
                                border = BorderStroke(1.dp, ChampagneGold400),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("guide_home_pinch_button")
                            ) {
                                Icon(Icons.Rounded.Home, null, tint = ChampagneGold400)
                                Spacer(Modifier.width(6.dp))
                                Text(if (isAr) "الشاشة الرئيسية" else "Home Screen", color = Color.White, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = { SamsungDeviceInspector.openSamsungSellerPortal(context) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Public, null, tint = ChampagneGold400)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.openSellerPortalBtn, color = Color.White)
                        }
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Icon(Icons.Rounded.TouchApp, null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = if (isAr) "أولاً: خطوات المستخدم للتطبيق بالقرص بإصبعين" else "Part 1: End-User Home Screen Pinch -> Themes Flow",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            itemsIndexed(userPinchSteps) { index, step ->
                GuideStepCard(index = index + 1, step = step, isAr = isAr)
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(Icons.Rounded.Security, null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = if (isAr) "ثانياً: خطوات النشر الرسمي في Samsung Theme Studio" else "Part 2: Official Samsung Theme Studio & Partner Approval",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            itemsIndexed(partnerStudioSteps) { index, step ->
                GuideStepCard(index = index + 1, step = step, isAr = isAr)
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    index: Int,
    step: GuideStep,
    isAr: Boolean
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = RoyalNavy900,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$index",
                        color = ChampagneGold400,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isAr) step.titleAr else step.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isAr) step.descAr else step.descEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
