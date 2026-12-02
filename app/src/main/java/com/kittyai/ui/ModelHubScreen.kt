package com.kittyai.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.kittyai.models.AiModel
import com.kittyai.models.ModelCatalog
import com.kittyai.models.ModelDownloadRepository
import java.io.File

private val PageBg = Color(0xFF10121B)
private val PanelBg = Color(0xFF1B1E2B)
private val KittyPink = Color(0xFFFF83B5)

@Composable
fun ModelHubScreen() {
    val context = LocalContext.current
    val repository = remember { ModelDownloadRepository(context) }
    val models = ModelCatalog.models

    var showSettings by remember { mutableStateOf(false) }
    var selectedModel by remember { mutableStateOf<AiModel?>(null) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var downloadTask by remember { mutableStateOf<ModelDownloadRepository.DownloadTask?>(null) }
    var downloadedBytes by remember { mutableLongStateOf(0L) }
    var totalBytes by remember { mutableStateOf<Long?>(null) }
    var status by remember { mutableStateOf("اختار نموذجًا لبدء التنزيل") }
    var completedFile by remember { mutableStateOf<File?>(null) }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    fun startDownload(model: AiModel) {
        if (downloadingId != null) return
        if (repository.isPresent(model)) {
            selectedModel = model
            status = "النموذج موجود على الجهاز"
            completedFile = repository.modelFile(model)
            return
        }
        if (!repository.hasEnoughSpace(model)) {
            status = "المساحة المتاحة قد لا تكفي لتنزيل النموذج"
            return
        }

        downloadingId = model.id
        downloadedBytes = 0L
        totalBytes = null
        completedFile = null
        status = "جارٍ بدء التنزيل…"

        try {
            downloadTask = repository.startDownload(
                model = model,
                onProgress = { current, total ->
                    mainHandler.post {
                        downloadedBytes = current
                        totalBytes = total
                        status = "جارٍ التنزيل…"
                    }
                },
                onComplete = { result ->
                    mainHandler.post {
                        downloadingId = null
                        downloadTask = null
                        result.onSuccess { file ->
                            completedFile = file
                            selectedModel = model
                            status = "اكتمل تنزيل الملف"
                        }.onFailure { error ->
                            status = error.message ?: "فشل التنزيل"
                        }
                    }
                }
            )
        } catch (error: Exception) {
            downloadingId = null
            downloadTask = null
            status = error.message ?: "تعذر بدء التنزيل"
        }
    }

    if (showSettings) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBg)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("النماذج", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { showSettings = false }) { Text("رجوع") }
            }

            Spacer(Modifier.height(8.dp))
            Text(status, color = Color.LightGray)
            if (downloadingId != null) {
                Spacer(Modifier.height(10.dp))
                val fraction = totalBytes?.takeIf { it > 0L }
                    ?.let { (downloadedBytes.toFloat() / it).coerceIn(0f, 1f) }
                if (fraction != null) {
                    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                    Text(
                        "${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes!!)}",
                        color = Color.LightGray
                    )
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(formatBytes(downloadedBytes), color = Color.LightGray)
                }
                OutlinedButton(
                    onClick = {
                        downloadTask?.cancel()
                        status = "جارٍ إلغاء التنزيل…"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("إلغاء التنزيل") }
            }

            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(models, key = { it.id }) { model ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PanelBg),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(model.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${model.parameterCount} · ${model.quantization.label}",
                                color = KittyPink
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(model.description, color = Color.LightGray)
                            Spacer(Modifier.height(10.dp))
                            when {
                                downloadingId == model.id -> Text("التنزيل جارٍ…", color = KittyPink)
                                repository.isPresent(model) -> Text("موجود على الجهاز", color = Color(0xFF62D6B5))
                                else -> Button(
                                    onClick = { startDownload(model) },
                                    enabled = downloadingId == null,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("تنزيل النموذج") }
                            }
                            if (repository.isPresent(model)) {
                                OutlinedButton(
                                    onClick = {
                                        selectedModel = model
                                        completedFile = repository.modelFile(model)
                                        status = "تم اختيار ${model.name}"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("اختيار النموذج") }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "التنزيل يحفظ ملفات GGUF فقط. تشغيل النموذج داخل المحادثة لم يتم توصيله بعد.",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("KITTY AI", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("مساعدك الذكي", color = Color.LightGray)
            }
            OutlinedButton(onClick = { showSettings = true }) { Text("⚙ النماذج") }
        }

        Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = PanelBg)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🐱", fontSize = 90.sp)
                Spacer(Modifier.height(16.dp))
                Text("Kitty", color = KittyPink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("المساعدة السريعة", color = Color.LightGray)
                Spacer(Modifier.height(18.dp))
                Text(
                    "اختار نموذجًا من الإعدادات لتنزيله على جهازك.",
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PanelBg)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("النموذج المختار", color = Color.White, fontWeight = FontWeight.Bold)
                Text(selectedModel?.name ?: "لم يتم اختيار نموذج", color = KittyPink)
                Text(status, color = Color.LightGray)
                if (completedFile != null) {
                    Text("الملف: ${completedFile!!.name}", color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showSettings = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("إدارة النماذج والتنزيلات") }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format("%.2f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}
