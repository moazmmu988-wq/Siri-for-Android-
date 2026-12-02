package com.kittyai.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.kittyai.R
import com.kittyai.models.AiModel
import com.kittyai.models.ModelCatalog
import com.kittyai.models.ModelDownloadRepository
import java.io.File

private val Background = Color(0xFF10111D)
private val Panel = Color(0xFF1D2031)
private val Pink = Color(0xFFFF86B7)
private val Purple = Color(0xFFB49AFF)
private val Cyan = Color(0xFF78DCE8)

private data class KittyCharacter(
    val name: String,
    val subtitle: String,
    val description: String,
    val image: Int,
    val color: Color,
    val greeting: String
)

private val characters = listOf(
    KittyCharacter(
        "Kitty",
        "المساعدة السريعة",
        "رفيقتك للمحادثات والأفكار والمساعدة اليومية",
        R.drawable.kitty_pink,
        Pink,
        "أهلاً! أنا Kitty، جاهزة أساعدك."
    ),
    KittyCharacter(
        "ALPHA",
        "خبيرة البرمجة",
        "للكود وتحليل المشاكل وشرح الحلول التقنية",
        R.drawable.alpha_gray,
        Purple,
        "أهلاً، أنا ALPHA. خلينا نحل المشكلة."
    ),
    KittyCharacter(
        "STACY",
        "المعلمة الذكية",
        "للتعلم والشرح والتدريب على اللغات",
        R.drawable.stacy_orange,
        Cyan,
        "مرحباً! أنا STACY، مستعدة نبدأ التعلم."
    )
)

@Composable
fun ModelHubScreen() {
    val context = LocalContext.current
    val repository = remember { ModelDownloadRepository(context) }
    val models = ModelCatalog.models
    val pagerState = rememberPagerState(pageCount = { characters.size })

    var showSettings by remember { mutableStateOf(false) }
    var selectedModel by remember { mutableStateOf<AiModel?>(null) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var downloadTask by remember { mutableStateOf<ModelDownloadRepository.DownloadTask?>(null) }
    var downloadedBytes by remember { mutableLongStateOf(0L) }
    var totalBytes by remember { mutableStateOf<Long?>(null) }
    var status by remember { mutableStateOf("اختار قطتك المفضلة وابدأ") }
    var completedFile by remember { mutableStateOf<File?>(null) }
    var showChatNotice by remember { mutableStateOf(false) }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val currentCharacter = characters[pagerState.currentPage]

    fun startDownload(model: AiModel) {
        if (downloadingId != null) return

        if (repository.isPresent(model)) {
            selectedModel = model
            completedFile = repository.modelFile(model)
            status = "النموذج موجود على الجهاز"
            return
        }

        if (!repository.hasEnoughSpace(model)) {
            status = "المساحة المتاحة قد لا تكفي"
            return
        }

        downloadingId = model.id
        downloadedBytes = 0L
        totalBytes = null
        completedFile = null
        status = "جارٍ بدء التنزيل..."

        try {
            downloadTask = repository.startDownload(
                model = model,
                onProgress = { current, total ->
                    mainHandler.post {
                        downloadedBytes = current
                        totalBytes = total
                        status = "جارٍ التنزيل..."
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
                .background(Background)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("مركز النماذج", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("إدارة نماذج الذكاء الاصطناعي", color = Color.LightGray, fontSize = 12.sp)
                }
                TextButton(onClick = { showSettings = false }) {
                    Text("رجوع", color = Pink)
                }
            }

            Spacer(Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text(status, color = Color.White)
                    if (downloadingId != null) {
                        Spacer(Modifier.height(12.dp))
                        val fraction = totalBytes?.takeIf { it > 0L }
                            ?.let { (downloadedBytes.toFloat() / it).coerceIn(0f, 1f) }

                        if (fraction != null) {
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier.fillMaxWidth(),
                                color = Pink
                            )
                            Text(
                                "${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes!!)}",
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = Pink
                            )
                            Text(formatBytes(downloadedBytes), color = Color.LightGray)
                        }

                        OutlinedButton(
                            onClick = {
                                downloadTask?.cancel()
                                status = "جارٍ إلغاء التنزيل..."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("إلغاء التنزيل")
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            models.forEach { model ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(model.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "${model.parameterCount} · ${model.quantization.label}",
                            color = Pink
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(model.description, color = Color.LightGray, fontSize = 13.sp)
                        Spacer(Modifier.height(12.dp))

                        when {
                            downloadingId == model.id -> {
                                Text("التنزيل جارٍ...", color = Pink)
                            }
                            repository.isPresent(model) -> {
                                Text("موجود على الجهاز", color = Color(0xFF62D6B5))
                                OutlinedButton(
                                    onClick = {
                                        selectedModel = model
                                        completedFile = repository.modelFile(model)
                                        status = "تم اختيار ${model.name}"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("اختيار النموذج")
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { startDownload(model) },
                                    enabled = downloadingId == null,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Pink)
                                ) {
                                    Text("تنزيل النموذج", color = Background)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Text(
                "تنزيل GGUF لا يعني أن تشغيل النموذج أصبح متاحاً. محرك التشغيل المحلي لم يتم توصيله بعد.",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF171526), Background, Color(0xFF111827))
                )
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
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
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Text("عالمك الصغير من الذكاء", color = Color.LightGray, fontSize = 12.sp)
            }

            IconButton(
                onClick = { showSettings = true },
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Panel)
            ) {
                Text("⚙", color = Pink, fontSize = 23.sp)
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "اختار صديقك",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "اسحب يمين أو شمال للتبديل بين الشخصيات",
            color = Color.LightGray,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(12.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 5.dp),
            pageSpacing = 14.dp
        ) { page ->
            val character = characters[page]

            Card(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    character.color.copy(alpha = 0.19f),
                                    Panel,
                                    Color(0xFF171927)
                                )
                            )
                        )
                        .padding(17.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(character.image),
                            contentDescription = character.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Text(
                        character.name,
                        color = character.color,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        character.subtitle,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        character.description,
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(15.dp))

                    Button(
                        onClick = { showChatNotice = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = character.color
                        )
                    ) {
                        Text(
                            "ابدأ مع ${character.name}",
                            color = Background,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            characters.forEachIndexed { index, character ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (pagerState.currentPage == index) 22.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (pagerState.currentPage == index) character.color
                            else Color.DarkGray
                        )
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("النموذج المختار", color = Color.LightGray, fontSize = 12.sp)
                Text(
                    selectedModel?.name ?: "لم يتم اختيار نموذج",
                    color = Pink,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (completedFile != null) "ملف النموذج محفوظ على الجهاز"
                    else status,
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showSettings = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("إدارة النماذج والتنزيلات", color = Color.White)
                }
            }
        }
    }

    if (showChatNotice) {
        AlertDialog(
            onDismissRequest = { showChatNotice = false },
            containerColor = Panel,
            title = {
                Text("قريباً", color = Pink, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "واجهة الشخصيات جاهزة، لكن المحادثة ومحرك الذكاء الاصطناعي لم يتم توصيلهما بعد. لن نعرض ردوداً وهمية.",
                    color = Color.White
                )
            },
            confirmButton = {
                TextButton(onClick = { showChatNotice = false }) {
                    Text("تمام", color = Pink)
                }
            }
        )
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
