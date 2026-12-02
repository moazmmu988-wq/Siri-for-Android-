package com.kittyai.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.kittyai.R
import com.kittyai.settings.AppPreferences
import com.kittyai.models.AiModel
import com.kittyai.models.ModelCatalog
import com.kittyai.models.ModelDownloadRepository
import java.io.File

private val Bg = Color(0xFFEAF4FF)
private val Panel = Color(0xDDFBFDFF)
private val Panel2 = Color(0xFFE0EEFF)
private val Purple = Color(0xFF2878D8)
private val Pink = Color(0xFF16BDEB)
private val Cyan = Color(0xFF2478D8)
private val Green = Color(0xFF168B78)
private val Muted = Color(0xFF526985)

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
        "ALPHA", "المساعدة الشخصية",
        "للمحادثات والأفكار والمساعدة اليومية",
        R.drawable.alpha_cyber, Pink,
        "أهلاً! أنا ALPHA، جاهزة أساعدك."
    ),
    KittyCharacter(
        "NEXUS", "خبيرة التقنية",
        "للبرمجة وتحليل المشاكل والأكواد",
        R.drawable.nexus_cyber, Purple,
        "أنا NEXUS. ابعتلي مشكلتك التقنية."
    ),
    KittyCharacter(
        "المُعَلِّمة", "المعلمة الذكية",
        "للتعلم والشرح والتدريب",
        R.drawable.teacher_cyber, Cyan,
        "أنا المُعَلِّمة، يلا نتعلم حاجة جديدة."
    )
)

@Composable
fun ModelHubScreen() {
    val context = LocalContext.current
    val repository = remember { ModelDownloadRepository(context) }
    val models = ModelCatalog.models
    val preferences = remember { AppPreferences(context.applicationContext) }
    var activePage by remember { mutableStateOf("home") }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var selectedCharacter by remember {
        mutableIntStateOf(
            characters.indexOfFirst { it.name.equals(preferences.selectedCharacter, true) }
                .coerceAtLeast(0)
        )
    }
    var showModelHub by remember { mutableStateOf(false) }
    var selectedModel by remember { mutableStateOf<AiModel?>(null) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var downloadTask by remember {
        mutableStateOf<ModelDownloadRepository.DownloadTask?>(null)
    }
    var downloadedBytes by remember { mutableLongStateOf(0L) }
    var totalBytes by remember { mutableStateOf<Long?>(null) }
    var status by remember { mutableStateOf("اختار شخصيتك وابدأ") }
    var completedFile by remember { mutableStateOf<File?>(null) }
    var favorite by remember { mutableStateOf(false) }

    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    fun notice(title: String, message: String) {
        dialogTitle = title
        dialogMessage = message
        showDialog = true
    }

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

    if (activePage == "chat") {
        KittyChatScreen(context, onBack = { activePage = "home" })
        return
    }
    if (activePage == "settings") {
        KittySettingsScreen(
            context,
            onBack = { activePage = "home" },
            onMemory = { activePage = "memory" },
            onDiagnostics = { activePage = "diagnostics" }
        )
        return
    }
    if (activePage == "memory") {
        KittyMemoryScreen(context, onBack = { activePage = "settings" })
        return
    }
    if (activePage == "diagnostics") {
        KittyDiagnosticsScreen(context, onBack = { activePage = "settings" })
        return
    }

    if (showModelHub) {
        ModelManagerScreen(
            models = models,
            repository = repository,
            selectedModel = selectedModel,
            downloadingId = downloadingId,
            downloadedBytes = downloadedBytes,
            totalBytes = totalBytes,
            status = status,
            completedFile = completedFile,
            onBack = { showModelHub = false },
            onDownload = { startDownload(it) },
            onSelect = {
                selectedModel = it
                preferences.selectedModel = it.id
                completedFile = repository.modelFile(it)
                status = "تم اختيار ${it.name}"
            },
            onCancel = {
                downloadTask?.cancel()
                status = "جارٍ إلغاء التنزيل..."
            }
        )
        return
    }

    val current = characters[selectedCharacter]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFF8FCFF), Bg, Color(0xFFDCEBFF))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Panel2)
                            .border(1.dp, Purple.copy(alpha = .6f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("A", color = Cyan, fontSize = 29.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "Alpha AI",
                            color = Color(0xFF17324D),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "مساعدك الذكي",
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        notice("القائمة", "أقسام التطبيق الإضافية قيد التطوير.")
                    }) {
                        Text("☰", color = Color(0xFF17324D), fontSize = 25.sp)
                    }
                    IconButton(
                        onClick = { showModelHub = true },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Panel2)
                    ) {
                        Text("⚙", color = Pink, fontSize = 24.sp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Main character hero
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .border(1.dp, Purple.copy(alpha = .55f), RoundedCornerShape(26.dp)),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFE8F4FF), Color(0xFFF9FCFF), Color(0xFFD8E9FA))
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.62f))
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.95f),
                                    RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(current.image),
                                contentDescription = current.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(5.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "مرحباً بك في",
                                color = Color(0xFF17324D),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Alpha AI",
                                color = current.color,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                current.greeting,
                                color = Color(0xFF17324D),
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = Color(0xFFDCEBFA),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Text(
                                    "✦  ${current.name}",
                                    color = current.color,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }
                    }
                    Text(
                        "✦",
                        color = Pink.copy(alpha = .8f),
                        fontSize = 25.sp,
                        modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Egyptian voice status
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Pink.copy(alpha = .5f), RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "الصوت المصري",
                            color = Color(0xFF17324D),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("♫", color = Pink, fontSize = 25.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCEBFA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("▶", color = Pink, fontSize = 21.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "KemeTone",
                                color = Color(0xFF17324D),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "لهجة مصرية قاهرية",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            color = Color(0xFFDCEBFA),
                            shape = RoundedCornerShape(30.dp)
                        ) {
                            Text(
                                "تجريبي",
                                color = Pink,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFF17324D).copy(alpha = .12f))
                    Spacer(Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("●", color = Green, fontSize = 12.sp)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            "نجح التصدير والاختبار على الكمبيوتر",
                            color = Green,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        "لم يتم توصيل محرك الصوت بأندرويد بعد.",
                        color = Muted,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(start = 18.dp, top = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            SectionHeading("الشخصيات", "اختار مساعدك", "♟")

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                characters.forEachIndexed { index, character ->
                    CharacterTile(
                        character = character,
                        selected = selectedCharacter == index,
                        onClick = {
                            selectedCharacter = index
                            preferences.selectedCharacter = character.name
                        }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            SectionHeading("اختصارات سريعة", "كل أدواتك في مكان واحد", "⚡")

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = if (favorite) "تمت الإضافة" else "المفضلة",
                    subtitle = "شخصيتك",
                    symbol = "★",
                    color = Pink,
                    onClick = { favorite = !favorite }
                )
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "إدارة النماذج",
                    subtitle = "تنزيل وتشغيل",
                    symbol = "⇩",
                    color = Green,
                    onClick = { showModelHub = true }
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "الإعدادات",
                    subtitle = "تخصيص التطبيق",
                    symbol = "☷",
                    color = Cyan,
                    onClick = { activePage = "settings" }
                )
                QuickAction(
                    modifier = Modifier.weight(1f),
                    title = "عن التطبيق",
                    subtitle = "معلومات Alpha AI",
                    symbol = "ⓘ",
                    color = Color(0xFFFFB04F),
                    onClick = {
                        notice(
                            "عن Alpha AI",
                            "Alpha AI: مساعد شخصي بهوية روبوتية، مع دعم مخطط للنماذج المحلية والصوت المصري."
                        )
                    }
                )
            }

            Spacer(Modifier.height(18.dp))

            // Current model card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Purple.copy(alpha = .35f), RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("النموذج المحلي", color = Muted, fontSize = 12.sp)
                        Text("AI MODEL", color = Purple, fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        selectedModel?.name ?: "لم يتم اختيار نموذج",
                        color = Color(0xFF17324D),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (completedFile != null) "ملف النموذج محفوظ على الجهاز"
                        else "اختار نموذجاً من مركز النماذج",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showModelHub = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Purple)
                    ) {
                        Text("فتح مركز النماذج")
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
        }

        // Bottom navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF5FAFF))
                .border(
                    width = 1.dp,
                    color = Purple.copy(alpha = .25f),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                )
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomItem("⌂", "الرئيسية", activePage == "home") { activePage = "home" }
            BottomItem("▣", "النماذج", false) { showModelHub = true }

            Button(
                onClick = {
                    notice(
                        "المحادثة الصوتية",
                        "المحادثة ومحرك الصوت لسه قيد التوصيل. مش هنشغّل زر وهمي أو نعرض ردود غير حقيقية."
                    )
                },
                modifier = Modifier.size(62.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple)
            ) {
                Text("🎙", fontSize = 25.sp)
            }

            BottomItem("▥", "الإحصائيات", activePage == "diagnostics") { activePage = "diagnostics" }
            BottomItem("⋯", "المزيد", activePage == "memory") { activePage = "memory" }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Panel2,
            title = {
                Text(dialogTitle, color = Pink, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(dialogMessage, color = Color(0xFF17324D), lineHeight = 21.sp)
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("تمام", color = Pink)
                }
            }
        )
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String, symbol: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(title, color = Color(0xFF17324D), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Text(symbol, color = Purple, fontSize = 24.sp)
    }
}

@Composable
private fun CharacterTile(
    character: KittyCharacter,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(124.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (selected) Color(0xFFEAF5FF) else Color(0xFFF7FBFF),
                        if (selected) Color(0xFFD7E9FF) else Color(0xFFE8F2FC)
                    )
                )
            )
            .border(
                1.dp,
                if (selected) character.color else Color(0xFF8CA9C5).copy(alpha = .35f),
                RoundedCornerShape(19.dp)
            )
            .clickable(onClick = onClick)
            .padding(9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color.White.copy(alpha = 0.72f))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.95f),
                    RoundedCornerShape(15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(character.image),
                contentDescription = character.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .padding(3.dp),
                contentScale = ContentScale.Fit
            )
        }
        Text(
            character.name,
            color = character.color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            character.subtitle,
            color = Muted,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        if (selected) {
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFD7F4EA))
                    .padding(horizontal = 11.dp, vertical = 4.dp)
            ) {
                Text(
                    "✓ مختارة",
                    color = Color(0xFF168B78),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickAction(
    modifier: Modifier,
    title: String,
    subtitle: String,
    symbol: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.96f),
                        color.copy(alpha = 0.10f)
                    )
                )
            )
            .border(1.dp, color.copy(alpha = 0.32f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(symbol, color = color, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            title,
            color = Color(0xFF17324D),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            subtitle,
            color = Muted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BottomItem(
    symbol: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (selected) Color(0xFFDCEBFA) else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            symbol,
            color = if (selected) Purple else Muted,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = if (selected) Color(0xFF17324D) else Muted,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun ModelManagerScreen(
    models: List<AiModel>,
    repository: ModelDownloadRepository,
    selectedModel: AiModel?,
    downloadingId: String?,
    downloadedBytes: Long,
    totalBytes: Long?,
    status: String,
    completedFile: File?,
    onBack: () -> Unit,
    onDownload: (AiModel) -> Unit,
    onSelect: (AiModel) -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(17.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "مركز النماذج",
                    color = Color(0xFF17324D),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("إدارة النماذج المحلية", color = Muted, fontSize = 12.sp)
            }
            TextButton(onClick = onBack) {
                Text("رجوع", color = Pink)
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Purple.copy(alpha = .4f), RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(15.dp)) {
                Text("حالة التنزيل", color = Purple, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text(status, color = Color(0xFF17324D), fontSize = 13.sp)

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
                            color = Muted,
                            fontSize = 11.sp
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Pink
                        )
                        Text(formatBytes(downloadedBytes), color = Muted, fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إلغاء التنزيل", color = Color(0xFF17324D))
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        models.forEach { model ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, Purple.copy(alpha = .22f), RoundedCornerShape(19.dp)),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(19.dp)
            ) {
                Column(Modifier.padding(15.dp)) {
                    Text(
                        model.name,
                        color = Color(0xFF17324D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        "${model.parameterCount} · ${model.quantization.label}",
                        color = Pink,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        model.description,
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(12.dp))

                    when {
                        downloadingId == model.id -> {
                            Text("التنزيل جارٍ...", color = Pink)
                        }
                        repository.isPresent(model) -> {
                            Text("موجود على الجهاز", color = Green)
                            Button(
                                onClick = { onSelect(model) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Purple)
                            ) {
                                Text(
                                    if (selectedModel?.id == model.id) "النموذج المختار"
                                    else "اختيار النموذج",
                                    color = Color.White
                                )
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onDownload(model) },
                                enabled = downloadingId == null,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Purple)
                            ) {
                                Text("تنزيل النموذج", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Text(
            "تنزيل ملف GGUF لا يعني أن تشغيل الذكاء الاصطناعي أصبح متاحاً. محرك الاستدلال المحلي لم يتم توصيله بعد.",
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 17.sp
        )
        if (completedFile != null) {
            Text(
                "الملف المحدد: ${completedFile.name}",
                color = Green,
                fontSize = 11.sp
            )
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
