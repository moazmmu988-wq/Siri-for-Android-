package com.kittyai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class CharacterInfo(
    val name: String,
    val role: String,
    val description: String,
    val voice: String,
    val decorations: String,
    val colors: List<Color>
)

private val characters = listOf(
    CharacterInfo(
        name = "Kitty",
        role = "المساعدة الشخصية",
        description = "مساعدة لطيفة للأسئلة والمهام اليومية.\nتحب ألعاب القطط وكور الخيط.",
        voice = "صوت ناعم ومستقل",
        decorations = "كور خيط • ألعاب قطط • آثار أقدام",
        colors = listOf(Color(0xFF35234F), Color(0xFFB66FAE), Color(0xFFFFD9EC))
    ),
    CharacterInfo(
        name = "ALPHA",
        role = "المبرمج",
        description = "مساعد برمجي يشرح الأكواد ويساعد في حل الأخطاء.\nشخصيته تقنية وواثقة.",
        voice = "صوت تقني مختلف",
        decorations = "أكواد • دوائر إلكترونية • أدوات برمجة",
        colors = listOf(Color(0xFF071D35), Color(0xFF087E9B), Color(0xFF8AEAFF))
    ),
    CharacterInfo(
        name = "المعلمة",
        role = "المعلمة الذكية",
        description = "تشرح وتصحح الأخطاء بحزم وتوبيخ خفيف.\nنصف إنسانة ونصف روبوت.",
        voice = "صوت بطابع معلمة",
        decorations = "كتب • سبورة • رموز تعليمية",
        colors = listOf(Color(0xFF30251B), Color(0xFF98734A), Color(0xFFFFE0A3))
    )
)

@Composable
fun ModelHubScreen() {
    val selectedCharacter = remember { mutableStateOf(0) }
    val selectedModel = remember { mutableStateOf("Qwen2 1.5B Instruct • Q4_K_M") }
    val character = characters[selectedCharacter.value]

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF10111A)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(character.colors))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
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
                            fontWeight = FontWeight.Black
                        )
                        Text("اختار الشخصية والموديل", color = Color.White.copy(alpha = 0.75f))
                    }
                    Text("● ONLINE", color = character.colors[2], fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    characters.forEachIndexed { index, item ->
                        if (index == selectedCharacter.value) {
                            Button(onClick = { selectedCharacter.value = index }) {
                                Text(item.name)
                            }
                        } else {
                            OutlinedButton(onClick = { selectedCharacter.value = index }) {
                                Text(item.name, color = Color.White)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.10f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                character.decorations,
                                color = character.colors[2],
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(Modifier.height(22.dp))

                            // مكان المجسم ثلاثي الأبعاد الذي سنضيف ملفه لاحقًا
                            Box(
                                modifier = Modifier
                                    .size(190.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                character.colors[2].copy(alpha = 0.35f),
                                                Color.Transparent
                                            )
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "3D",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.displayLarge,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            Text(
                                character.name,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                character.role,
                                color = character.colors[2],
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                character.description,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                character.voice,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF151620).copy(alpha = 0.88f)
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "النموذج المحلي",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            selectedModel.value,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    selectedModel.value =
                                        if (selectedModel.value.startsWith("Qwen2")) {
                                            "اختيار نموذج آخر (قريبًا)"
                                        } else {
                                            "Qwen2 1.5B Instruct • Q4_K_M"
                                        }
                                }
                            ) {
                                Text("تغيير النموذج")
                            }
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = { },
                                enabled = false
                            ) {
                                Text("التنزيل قريبًا")
                            }
                        }
                        Text(
                            "واجهة الاختيار جاهزة مبدئيًا؛ التنزيل الفعلي يحتاج ربط ملف النموذج والتحقق من بياناته.",
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
