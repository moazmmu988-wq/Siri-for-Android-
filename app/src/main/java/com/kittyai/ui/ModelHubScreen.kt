package com.kittyai.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kittyai.models.ModelCatalog
import com.kittyai.models.AiModel

@Composable
fun ModelHubScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp)
    ) {
        Text("Kitty AI", style = MaterialTheme.typography.headlineLarge)
        Text("إدارة النماذج المحلية", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ModelCatalog.models, key = { it.id }) { model ->
                ModelCard(model)
            }
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    "بعد إضافة بيانات نموذج موثوقة، سيظهر خيار التحميل. " +
                        "اختيار النموذج والشخصية منفصل: الشخصية تحدد أسلوب الرد وSystem Prompt، " +
                        "أما النموذج فيحدد محرك الذكاء الاصطناعي المستخدم."
                )
            }
        }
    }
}

@Composable
private fun ModelCard(model: AiModel) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(model.name, style = MaterialTheme.typography.titleLarge)
            Text(model.description)
            Spacer(Modifier.height(8.dp))
            Text("الفئة: ${model.tier.label}")
            Text("الضغط: ${model.quantization.label}")
            Text("الرامات الموصى بها: ${model.recommendedRamMb} MB")
            Text("حجم الملف: ${model.sizeBytes?.let { AiModelSize.format(it) } ?: "غير محدد"}")
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {},
                enabled = model.isDownloadConfigured,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (model.isDownloadConfigured) "تحميل النموذج" else "بيانات النموذج غير مكتملة")
            }
        }
    }
}

private object AiModelSize {
    fun format(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) "%.2f GB".format(gb)
        else "%.0f MB".format(bytes / (1024.0 * 1024.0))
    }
}
