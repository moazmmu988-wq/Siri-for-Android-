package com.kittyai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class KittyCharacter(
    val name: String,
    val role: String,
    val description: String,
    val accent: Color
)

@Composable
fun ModelHubScreen() {
    val characters = remember {
        listOf(
            KittyCharacter(
                "Kitty",
                "المساعدة السريعة",
                "ردود خفيفة وسريعة ومحادثة يومية",
                Color(0xFFFF83B5)
            ),
            KittyCharacter(
                "ALPHA",
                "المبرمج",
                "مساعدة في البرمجة مع مراجعة الإجابات",
                Color(0xFF8B9CFF)
            ),
            KittyCharacter(
                "STACY",
                "المعلمة",
                "شرح ومراجعة أسئلة الدراسة بلغات متعددة حسب قدرة النموذج",
                Color(0xFF62D6B5)
            )
        )
    }

    var selectedIndex by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var searchEnabled by remember { mutableStateOf(false) }
    var memoryEnabled by remember { mutableStateOf(true) }
    var helperEnabled by remember { mutableStateOf(false) }
    var selectedModel by remember { mutableStateOf("لم يتم توصيل نموذج بعد") }

    val character = characters[selectedIndex]

    if (showSettings) {
        SettingsScreen(
            selectedModel = selectedModel,
            onModelChange = { selectedModel = it },
            searchEnabled = searchEnabled,
            onSearchChange = { searchEnabled = it },
            memoryEnabled = memoryEnabled,
            onMemoryChange = { memoryEnabled = it },
            helperEnabled = helperEnabled,
            onHelperChange = { helperEnabled = it },
            onBack = { showSettings = false }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10121B))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "KITTY AI",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("اختار شخصيتك", color = Color.LightGray)
            }
            OutlinedButton(onClick = { showSettings = true }) {
                Text("⚙ الإعدادات")
            }
        }

        Spacer(Modifier.height(22.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(selectedIndex) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, amount -> totalDrag += amount },
                        onDragEnd = {
                            if (totalDrag < -55f) {
                                selectedIndex = (selectedIndex + 1) % characters.size
                            } else if (totalDrag > 55f) {
                                selectedIndex =
                                    (selectedIndex - 1 + characters.size) % characters.size
                            }
                            totalDrag = 0f
                        }
                    )
                },
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1E2B))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .background(character.accent.copy(alpha = 0.15f), CircleShape)
                        .border(2.dp, character.accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🐱",
                        style = MaterialTheme.typography.displayLarge
                    )
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    character.name,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(character.role, color = character.accent)
                Spacer(Modifier.height(10.dp))
                Text(
                    character.description,
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(20.dp))
                Text("اسحب يمين أو شمال لتغيير الشخصية", color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    characters.forEachIndexed { index, item ->
                        Box(
                            modifier = Modifier
                                .size(if (index == selectedIndex) 12.dp else 8.dp)
                                .background(
                                    if (index == selectedIndex) character.accent
                                    else Color.Gray,
                                    CircleShape
                                )
                                .clickable { selectedIndex = index }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1E2B)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("النموذج الحالي", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(selectedModel, color = Color.LightGray)
                Text(
                    "واجهة اختيار النموذج موجودة، لكن التنزيل والاستدلال المحلي لم يتم توصيلهما بعد.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { showSettings = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إعدادات النماذج")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    selectedModel: String,
    onModelChange: (String) -> Unit,
    searchEnabled: Boolean,
    onSearchChange: (Boolean) -> Unit,
    memoryEnabled: Boolean,
    onMemoryChange: (Boolean) -> Unit,
    helperEnabled: Boolean,
    onHelperChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10121B))
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "الإعدادات",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = onBack) { Text("رجوع") }
        }

        Spacer(Modifier.height(18.dp))

        SettingsCard("النماذج") {
            Text("النموذج الرئيسي: $selectedModel", color = Color.White)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onModelChange("اختيار نموذج من الكتالوج (غير موصول بعد)") }
            ) {
                Text("اختيار النموذج")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("تفعيل نموذج مساعد صغير", color = Color.White, modifier = Modifier.weight(1f))
                Switch(checked = helperEnabled, onCheckedChange = onHelperChange)
            }
            Text(
                "النموذج المساعد غير متصل حاليًا. تفعيله هنا لا يشغّل نموذجًا فعليًا.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        SettingsCard("البحث") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("السماح بالبحث لكل الشخصيات", color = Color.White)
                    Text(
                        "إعداد واجهة فقط حتى يتم توصيل مصدر بحث فعلي.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = searchEnabled, onCheckedChange = onSearchChange)
            }
            Text(
                "تسجيل Google لا يمنح البحث البرمجي صلاحية تلقائية. البحث والمصادر سيتم توصيلهما بشكل مستقل.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        SettingsCard("الذاكرة والمهارات") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("استخدام الذاكرة المحفوظة", color = Color.White)
                    Text(
                        "قاعدة المعرفة المحلية أُضيفت، لكن لم يتم ربطها بالمحادثة بعد.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(checked = memoryEnabled, onCheckedChange = onMemoryChange)
            }
            OutlinedButton(onClick = {}) {
                Text("إدارة المهارات المحفوظة (قريبًا)")
            }
        }

        SettingsCard("الأداء والخصوصية") {
            Text("سيتم إضافة فحص RAM، وضع الذاكرة المنخفضة، اختبار الأداء وسجل الأداء في مرحلة ربط النماذج.", color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text("الصوت والعمل بالخلفية يحتاجان صلاحيات واضحة وخدمة أمامية، ولم يتم تفعيل الميكروفون.", color = Color.Gray)
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1E2B))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color(0xFFFF83B5), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
