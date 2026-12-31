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

data class Check(val title: String, val detail: String, val good: Boolean?)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ScanUI { scan() } }
    }

    private fun scan(): List<Check> {
        val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
        val hasSecureLock = keyguardManager.isDeviceSecure
        val developerOptionsEnabled =
            Settings.Global.getInt(contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
        val usbDebuggingEnabled =
            Settings.Global.getInt(contentResolver, Settings.Global.ADB_ENABLED, 0) == 1

        return listOf(
            Check(
                "قفل الشاشة",
                if (hasSecureLock) "يوجد قفل آمن للشاشة."
                else "لا يظهر قفل آمن. فعّل PIN أو كلمة مرور أو نمطا.",
                hasSecureLock
            ),
            Check(
                "خيارات المطور",
                if (developerOptionsEnabled) "مفعلة؛ عطّلها إذا لم تكن تحتاجها."
                else "غير مفعلة.",
                !developerOptionsEnabled
            ),
            Check(
                "تصحيح USB",
                if (usbDebuggingEnabled) "مفعّل؛ عطّله إذا لم تكن تستخدمه."
                else "غير مفعّل.",
                !usbDebuggingEnabled
            ),
            Check("إصدار Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", null),
            Check("تحديث الأمان", "مستوى التصحيح: ${Build.VERSION.SECURITY_PATCH}", null)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanUI(runScan: () -> List<Check>) {
    var checks by remember { mutableStateOf<List<Check>>(emptyList()) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("الدرع الذكي", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("الفحص الأمني", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("يفحص إعدادات الحماية الظاهرة فقط، ولا يقرأ ملفاتك أو رسائلك.")
                Button(onClick = { checks = runScan() }, modifier = Modifier.fillMaxWidth()) {
                    Text("ابدأ الفحص الآن")
                }
            }
            if (checks.isNotEmpty()) {
                item {
                    Text(
                        "اكتمل الفحص — ملاحظات تحتاج انتباه: ${checks.count { it.good == false }}",
                        fontWeight = FontWeight.Bold
                    )
                }
                items(checks) { check ->
                    Card {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            val status = when (check.good) {
                                true -> "جيد"
                                false -> "راجع الإعداد"
                                null -> "معلومات"
                            }
                            Text("${check.title} — $status", fontWeight = FontWeight.Bold)
                            Text(check.detail)
                        }
                    }
                }
                item {
                    Text(
                        "هذا فحص أساسي ولا يثبت خلو الهاتف من البرمجيات الخبيثة.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
