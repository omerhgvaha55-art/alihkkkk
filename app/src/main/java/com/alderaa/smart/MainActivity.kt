package com.alderaa.smart
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { AppScreen() } }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AppScreen() {
 MaterialTheme {
  Scaffold(topBar={ CenterAlignedTopAppBar(title={ Text("الدرع الذكي", fontWeight=FontWeight.Bold) }) }) { pad ->
   LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
    item { Card { Column(Modifier.padding(18.dp)) { Text("مركز الحماية", fontSize=22.sp, fontWeight=FontWeight.Bold); Text("حالة التطبيق: يعمل محليا"); Text("لا يتم جمع بياناتك أو إرسالها إلى خادم.") } } }
    item { Info("فحص أمني", "واجهة أولية لفحص إعدادات الحماية.") }
    item { Info("تشفير البيانات", "المشروع مهيأ لإضافة تشفير AES-256-GCM عبر Android Keystore.") }
    item { Info("الأجهزة المرتبطة", "ربط أي جهاز آخر يتطلب موافقة واضحة من صاحبه.") }
    item { Info("الخصوصية", "لا يوجد تجسس خفي أو سرقة كلمات مرور أو تسجيل رسائل أو مكالمات أو موقع.") }
   }
  }
 }
}
@Composable private fun Info(title:String, body:String) { Card { Column(Modifier.padding(16.dp)) { Text(title, fontWeight=FontWeight.Bold); Text(body) } } }
