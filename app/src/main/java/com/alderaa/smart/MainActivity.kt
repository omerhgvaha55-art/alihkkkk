package com.alderaa.smart

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class CheckResult(val title: String, val detail: String, val safe: Boolean?)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartShieldScreen { runSecurityChecks() } }
    }

    private fun runSecurityChecks(): List<CheckResult> {
        val keyguard = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
        val lockEnabled = keyguard.isDeviceSecure
        val developerOptions = Settings.Global.getInt(
            contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) == 1
        val usbDebugging = Settings.Global.getInt(
            contentResolver, Settings.Global.ADB_ENABLED, 0
        ) == 1

        return listOf(
            CheckResult(
                "قفل الشاشة",
                if (lockEnabled) "يوجد رمز أو نمط أو وسيلة آمنة لقفل الشاشة."
                else "لا يظهر وجود قفل آمن. يفضّل تفعيل PIN أو كلمة مرور أو نمط.",
                lockEnabled
            ),
            CheckResult(
                "خيارات المطور",
                if (developerOptions) "مفعلة. عطّلها إذا لم تكن تحتاجها."
                else "غير مفعلة.", !developerOptions
            ),
            CheckResult(
                "تصحيح USB",
                if (usbDebugging) "مفعّل. عطّله إذا لم تكن تستخدمه."
                else "غير مفعّل.", !usbDebugging
            ),
            CheckResult(
                "إصدار Android",
                "الإصدار ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}).",
                null
            ),
            CheckResult(
                "تحديث أمان Android",
                "مستوى تصحيح الأمان: ${Build.VERSION.SECURITY_PATCH}. " +
                    "قارن التاريخ بآخر تحديث متاح لهاتفك.",
                null
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SmartShieldScreen(onScan: () -> List<CheckResult>) {
    var results by remember { mutableStateOf<List<CheckResult>>(emptyList()) }

    MaterialTheme {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("الدرع الذكي", fontWeight = FontWeight.Bold) }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("مركز الحماية", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("الفحص محلي على جهازك. لا يتم إرسال بياناتك إلى خادم.")
                    Button(
                        onClick = { results = onScan() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("ابدأ الفحص الأمني") }
                }
                item {
                    InfoCard(
                        "تشفير البيانات",
                        "يتضمن المشروع مساعد AES-256-GCM باستخدام Android Keystore."
                    )
                }
                item {
                    InfoCard(
                        "الأجهزة المرتبطة",
                        "ربط أي جهاز آخر يتطلب موافقة واضحة من صاحبه. " +
                            "الربط عن بعد غير مفعّل في هذه النسخة."
                    )
                }
                item {
                    InfoCard(
                        "الخصوصية",
                        "لا يوجد تجسس خفي أو سرقة كلمات مرور أو تسجيل رسائل أو مكالمات أو موقع."
                    )
                }
                if (results.isNotEmpty()) {
                    item {
                        val warnings = results.count { it.safe == false }
                        Text(
                            "نتيجة الفحص — ملاحظات تحتاج انتباه: $warnings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    items(results) { result ->
                        Card {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                val status = when (result.safe) {
                                    true -> "جيد"
                                    false -> "راجع الإعداد"
                                    null -> "معلومات الجهاز"
                                }
                                Text("${result.title} — $status", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text(result.detail)
                            }
                        }
                    }
                    item {
                        Text(
                            "تنبيه: هذا فحص أساسي لبعض الإعدادات فقط، " +
                                "ولا يستطيع تأكيد خلو الهاتف من البرمجيات الخبيثة.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(4.dp))
            Text(body)
        }
    }
}
