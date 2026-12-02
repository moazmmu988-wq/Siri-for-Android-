package com.kittyai.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kittyai.data.ChatStore
import com.kittyai.diagnostics.DeviceDiagnostics
import com.kittyai.memory.KnowledgeStore
import com.kittyai.memory.KnowledgeType
import com.kittyai.runtime.UnavailableLocalAiRuntime
import com.kittyai.settings.AppPreferences
import com.kittyai.voice.OfflineVoiceStatus

private val FeatureBg = Color(0xFF090817)
private val FeaturePanel = Color(0xFF21163D)
private val FeaturePink = Color(0xFFFF63C3)
private val FeaturePurple = Color(0xFFB65CFF)
private val FeatureText = Color.White
private val FeatureMuted = Color(0xFFB8AECF)

@Composable
private fun FeaturePage(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(FeatureBg)
            .verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = FeaturePink, fontSize = 23.sp)
            TextButton(onClick = onBack) { Text("رجوع", color = FeaturePink) }
        }
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
fun KittyChatScreen(context: Context, onBack: () -> Unit) {
    val store = remember { ChatStore(context.applicationContext) }
    var conversations by remember { mutableStateOf(store.getConversations()) }
    var currentId by remember { mutableStateOf(conversations.firstOrNull()?.id) }
    var messages by remember {
        mutableStateOf(currentId?.let { store.getMessages(it) } ?: emptyList())
    }
    var draft by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(FeatureBg).padding(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("محادثاتي", color = FeaturePink, fontSize = 23.sp)
            TextButton(onClick = onBack) { Text("رجوع", color = FeaturePink) }
        }

        Text(
            "المحادثات محفوظة على جهازك. محرك الردود المحلي لم يتم توصيله بعد.",
            color = FeatureMuted,
            fontSize = 12.sp
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = {
                currentId = store.createConversation()
                conversations = store.getConversations()
                messages = emptyList()
            }) { Text("+ محادثة جديدة", color = FeaturePink) }
        }

        Row(Modifier.weight(1f)) {
            Column(
                Modifier.weight(0.34f).fillMaxHeight()
                    .background(FeaturePanel, RoundedCornerShape(12.dp))
                    .verticalScroll(rememberScrollState()).padding(5.dp)
            ) {
                conversations.forEach { chat ->
                    TextButton(onClick = {
                        currentId = chat.id
                        messages = store.getMessages(chat.id)
                    }) {
                        Text(chat.title, color = FeatureText, fontSize = 10.sp, maxLines = 2)
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(
                Modifier.weight(0.66f).fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                messages.forEach { message ->
                    Card(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.role == "user") FeaturePanel else Color(0xFF17132B)
                        )
                    ) {
                        Column(Modifier.padding(9.dp)) {
                            Text(
                                if (message.role == "user") "أنت" else "Kitty AI",
                                color = FeaturePink,
                                fontSize = 10.sp
                            )
                            Text(message.content, color = FeatureText, fontSize = 13.sp)
                        }
                    }
                }
                if (messages.isEmpty()) {
                    Text("ابدأ محادثة جديدة واكتب رسالتك.", color = FeatureMuted)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("اكتب رسالتك...") },
                maxLines = 3
            )
            Spacer(Modifier.width(6.dp))
            Button(onClick = {
                val text = draft.trim()
                if (text.isNotEmpty()) {
                    val id = currentId ?: store.createConversation().also { currentId = it }
                    store.addMessage(id, "user", text)
                    messages = store.getMessages(id)
                    conversations = store.getConversations()
                    draft = ""
                }
            }) { Text("حفظ") }
        }
    }
}

@Composable
fun KittySettingsScreen(context: Context, onBack: () -> Unit, onMemory: () -> Unit, onDiagnostics: () -> Unit) {
    val prefs = remember { AppPreferences(context.applicationContext) }
    var voice by remember { mutableStateOf(prefs.voiceEnabled) }
    var sound by remember { mutableStateOf(prefs.soundEnabled) }
    var contextLength by remember { mutableIntStateOf(prefs.contextLength) }

    FeaturePage("إعدادات Kitty AI", onBack) {
        Text("الصوت", color = FeaturePink, fontSize = 17.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("تفعيل خيار الصوت", color = FeatureText)
            Switch(checked = voice, onCheckedChange = {
                voice = it
                prefs.voiceEnabled = it
            })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("المؤثرات الصوتية", color = FeatureText)
            Switch(checked = sound, onCheckedChange = {
                sound = it
                prefs.soundEnabled = it
            })
        }

        Spacer(Modifier.height(16.dp))
        Text("طول السياق المحفوظ: $contextLength", color = FeatureText)
        Slider(
            value = contextLength.toFloat(),
            onValueChange = { contextLength = it.toInt() },
            onValueChangeFinished = { prefs.contextLength = contextLength },
            valueRange = 512f..8192f,
            steps = 14
        )

        Spacer(Modifier.height(12.dp))
        Button(onClick = onMemory, modifier = Modifier.fillMaxWidth()) {
            Text("إدارة الذاكرة")
        }
        OutlinedButton(onClick = onDiagnostics, modifier = Modifier.fillMaxWidth()) {
            Text("تشخيص الجهاز")
        }
        Text(
            "اختيارات الشخصية والنموذج يتم حفظها تلقائيًا عند تغييرها من الشاشة الرئيسية ومركز النماذج.",
            color = FeatureMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun KittyDiagnosticsScreen(context: Context, onBack: () -> Unit) {
    val report = remember { DeviceDiagnostics.collect(context.applicationContext) }
    val voice = remember { OfflineVoiceStatus.check(context.applicationContext) }
    val runtime = remember { UnavailableLocalAiRuntime().status(null) }

    FeaturePage("تشخيص الجهاز", onBack) {
        DiagnosticRow("إجمالي RAM", "${report.totalRamMb} MB")
        DiagnosticRow("RAM المتاحة", "${report.availableRamMb} MB")
        DiagnosticRow("حالة الذاكرة", if (report.lowMemory) "تحذير: الذاكرة منخفضة" else "طبيعية")
        DiagnosticRow("المساحة المتاحة", "${report.freeStorageMb} MB")
        DiagnosticRow("إجمالي مساحة التخزين", "${report.totalStorageMb} MB")

        Spacer(Modifier.height(18.dp))
        Text("محرك الذكاء المحلي", color = FeaturePink, fontSize = 17.sp)
        Text(runtime.message, color = FeatureMuted)

        Spacer(Modifier.height(18.dp))
        Text("الصوت والتعرف على الكلام", color = FeaturePink, fontSize = 17.sp)
        DiagnosticRow("خدمة التعرف", if (voice.recognitionAvailable) "متاحة" else "غير متاحة")
        DiagnosticRow("تعرف Offline", if (voice.offlineEngineIntegrated) "موصول" else "لم يتم توصيله")
        DiagnosticRow("صوت Offline", if (voice.ttsEngineIntegrated) "موصول" else "لم يتم توصيله")
        Text(voice.message, color = FeatureMuted, fontSize = 12.sp)
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = FeaturePanel)
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = FeatureMuted, fontSize = 13.sp)
            Text(value, color = FeatureText, fontSize = 13.sp)
        }
    }
}

@Composable
fun KittyMemoryScreen(context: Context, onBack: () -> Unit) {
    val store = remember { KnowledgeStore(context.applicationContext) }
    val userId = "local-user"
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val pending = remember(refresh) { store.getPending(userId) }

    FeaturePage("ذاكرة Kitty", onBack) {
        Text("أضف معلومة تريد من التطبيق الاحتفاظ بها. لن تُعتمد تلقائيًا.", color = FeatureMuted)
        OutlinedTextField(
            value = title, onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("عنوان المعلومة") }
        )
        OutlinedTextField(
            value = body, onValueChange = { body = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("المعلومة") }, minLines = 3
        )
        Button(
            onClick = {
                if (title.isNotBlank() && body.isNotBlank()) {
                    store.savePending(userId, KnowledgeType.MEMORY, title, body)
                    title = ""
                    body = ""
                    refresh++
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("حفظ للمراجعة") }

        Spacer(Modifier.height(16.dp))
        Text("المعلومات التي تنتظر موافقتك", color = FeaturePink, fontSize = 17.sp)
        if (pending.isEmpty()) Text("لا توجد معلومات معلّقة.", color = FeatureMuted)

        pending.forEach { item ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                colors = CardDefaults.cardColors(containerColor = FeaturePanel)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(item.title, color = FeaturePink)
                    Text(item.content, color = FeatureText, fontSize = 13.sp)
                    Row {
                        TextButton(onClick = {
                            store.approve(userId, item.id)
                            refresh++
                        }) { Text("موافقة", color = Color(0xFF42D6A4)) }
                        TextButton(onClick = {
                            store.delete(userId, item.id)
                            refresh++
                        }) { Text("حذف", color = FeaturePink) }
                    }
                }
            }
        }
    }
}
