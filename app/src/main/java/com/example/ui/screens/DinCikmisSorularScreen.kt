package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.PastExamQuestion
import com.example.data.SubjectPastQuestionsCatalog
import com.example.ui.components.BranchNeonPalette
import com.example.ui.components.CompactBackIconButton
import com.example.ui.components.PastQuestionVectorDiagram
import com.example.ui.theme.BlockCrimson
import com.example.ui.theme.BlockGreen
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val OPTION_LETTERS = listOf("A", "B", "C", "D", "E")

private data class SubjectQuizPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val accent: Color,
    val tacticBgDark: Color,
    val tacticBgLight: Color,
    val artworkStyle: Int // 0=star, 1=compass, 2=constellation, 3=waves, 4=grid
)

private fun paletteForSubject(subjectId: String): SubjectQuizPalette = when (subjectId) {
    "turkce" -> SubjectQuizPalette(
        gradientStart = Color(0xFFBE123C),
        gradientEnd = Color(0xFFE11D48),
        accent = Color(0xFFFB7185),
        tacticBgDark = Color(0xFF2E0B16),
        tacticBgLight = Color(0xFFFFF1F2),
        artworkStyle = 3
    )
    "mat" -> SubjectQuizPalette(
        gradientStart = Color(0xFF1D4ED8),
        gradientEnd = Color(0xFF2563EB),
        accent = Color(0xFF60A5FA),
        tacticBgDark = Color(0xFF0A1D3D),
        tacticBgLight = Color(0xFFEFF6FF),
        artworkStyle = 4
    )
    "tarih" -> SubjectQuizPalette(
        gradientStart = Color(0xFFB45309),
        gradientEnd = Color(0xFFDC2626),
        accent = Color(0xFFF59E0B),
        tacticBgDark = Color(0xFF2B1908),
        tacticBgLight = Color(0xFFFFFBEB),
        artworkStyle = 1
    )
    "cografya" -> SubjectQuizPalette(
        gradientStart = Color(0xFF0369A1),
        gradientEnd = Color(0xFF0284C7),
        accent = Color(0xFF38BDF8),
        tacticBgDark = Color(0xFF082032),
        tacticBgLight = Color(0xFFF0F9FF),
        artworkStyle = 1
    )
    "felsefe" -> SubjectQuizPalette(
        gradientStart = Color(0xFF6D28D9),
        gradientEnd = Color(0xFFDB2777),
        accent = Color(0xFFA855F7),
        tacticBgDark = Color(0xFF221136),
        tacticBgLight = Color(0xFFF5F3FF),
        artworkStyle = 2
    )
    "fizik" -> SubjectQuizPalette(
        gradientStart = Color(0xFF0E7490),
        gradientEnd = Color(0xFF0284C7),
        accent = Color(0xFF22D3EE),
        tacticBgDark = Color(0xFF082530),
        tacticBgLight = Color(0xFFECFEFF),
        artworkStyle = 2
    )
    "kimya" -> SubjectQuizPalette(
        gradientStart = Color(0xFF7E22CE),
        gradientEnd = Color(0xFF4F46E5),
        accent = Color(0xFFC084FC),
        tacticBgDark = Color(0xFF211038),
        tacticBgLight = Color(0xFFFAF5FF),
        artworkStyle = 4
    )
    "biyoloji" -> SubjectQuizPalette(
        gradientStart = Color(0xFF0F766E),
        gradientEnd = Color(0xFF16A34A),
        accent = Color(0xFF2DD4BF),
        tacticBgDark = Color(0xFF072824),
        tacticBgLight = Color(0xFFF0FDFA),
        artworkStyle = 3
    )
    else -> SubjectQuizPalette( // din
        gradientStart = Color(0xFF047857),
        gradientEnd = Color(0xFF0D9488),
        accent = Color(0xFF10B981),
        tacticBgDark = Color(0xFF0B2921),
        tacticBgLight = Color(0xFFECFDF5),
        artworkStyle = 0
    )
}

private data class MathCategoryGroupMeta(
    val id: String,
    val title: String,
    val subtitle: String,
    val neonColor: Color
)

private val MATH_CATEGORY_GROUPS = listOf(
    MathCategoryGroupMeta(
        id = "ilk_12",
        title = "İlk 12 Konu",
        subtitle = "Temel Kavramlar, Sayılar, Üslü, Köklü, Denklem ve Eşitsizlikler",
        neonColor = BranchNeonPalette.Matematik
    ),
    MathCategoryGroupMeta(
        id = "problemler",
        title = "Problemler",
        subtitle = "Sayı-Kesir, Yaş, Hareket-Hız, Yüzde-Kâr, Karışım, Oran ve Grafik",
        neonColor = Color(0xFF7C3AED)
    ),
    MathCategoryGroupMeta(
        id = "diger_konular",
        title = "Diğer Konular",
        subtitle = "Mantık, Kümeler, Fonksiyon, Olasılık, Veri ve Geometri",
        neonColor = BranchNeonPalette.Fen
    )
)

@Composable
fun SubjectPastQuestionsRoute(
    subjectId: String,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val meta = remember(subjectId) { SubjectPastQuestionsCatalog.metaFor(subjectId) }
    val questions = remember(context, subjectId) {
        SubjectPastQuestionsCatalog.loadQuestions(context, subjectId)
    }
    val palette = remember(subjectId) { paletteForSubject(subjectId) }

    // For Matematik: 3-block category selector (İlk 12 Konu, Problemler, Diğer Konular) -> Fine Subtopics -> Question Deck
    if (subjectId == "mat" && questions.isNotEmpty()) {
        var selectedGroupId by remember { mutableStateOf<String?>(null) }
        var selectedSubtopic by remember { mutableStateOf<String?>(null) }
        var openAllMath by remember { mutableStateOf(false) }

        when {
            openAllMath -> {
                SubjectCikmisSorularScreen(
                    subjectLabel = "TYT Matematik · Tümü",
                    questions = questions,
                    availableYears = SubjectPastQuestionsCatalog.availableYears,
                    tagPrefix = "mat_all",
                    palette = palette,
                    onBack = { openAllMath = false },
                    onAtBottomChanged = onAtBottomChanged
                )
            }
            selectedGroupId != null && selectedSubtopic != null -> {
                val groupMeta = MATH_CATEGORY_GROUPS.firstOrNull { it.id == selectedGroupId }
                val subQuestions = remember(questions, selectedGroupId, selectedSubtopic) {
                    if (selectedSubtopic == "__ALL__") {
                        questions.filter { it.categoryGroup == selectedGroupId }
                    } else {
                        questions.filter { it.categoryGroup == selectedGroupId && it.subtopic == selectedSubtopic }
                    }
                }
                val deckTitle = if (selectedSubtopic == "__ALL__") {
                    groupMeta?.title ?: "TYT Matematik"
                } else {
                    selectedSubtopic!!
                }
                SubjectCikmisSorularScreen(
                    subjectLabel = deckTitle,
                    questions = subQuestions,
                    availableYears = SubjectPastQuestionsCatalog.availableYears,
                    tagPrefix = "mat_${selectedGroupId}_${selectedSubtopic}",
                    palette = palette,
                    onBack = { selectedSubtopic = null },
                    onAtBottomChanged = onAtBottomChanged
                )
            }
            selectedGroupId != null -> {
                val groupMeta = MATH_CATEGORY_GROUPS.first { it.id == selectedGroupId }
                val groupQuestions = remember(questions, selectedGroupId) {
                    questions.filter { it.categoryGroup == selectedGroupId }
                }
                MathSubtopicPickerScreen(
                    group = groupMeta,
                    groupQuestions = groupQuestions,
                    onSelectSubtopic = { sub -> selectedSubtopic = sub },
                    onBack = { selectedGroupId = null },
                    onAtBottomChanged = onAtBottomChanged
                )
            }
            else -> {
                MathCategoryGroupPickerScreen(
                    allQuestions = questions,
                    onSelectGroup = { grpId -> selectedGroupId = grpId },
                    onOpenAll = { openAllMath = true },
                    onBack = onBack,
                    onAtBottomChanged = onAtBottomChanged
                )
            }
        }
        return
    }

    SubjectCikmisSorularScreen(
        subjectLabel = meta.title,
        questions = questions,
        availableYears = SubjectPastQuestionsCatalog.availableYears,
        tagPrefix = subjectId,
        palette = palette,
        onBack = onBack,
        onAtBottomChanged = onAtBottomChanged
    )
}

@Composable
private fun MathCategoryGroupPickerScreen(
    allQuestions: List<PastExamQuestion>,
    onSelectGroup: (String) -> Unit,
    onOpenAll: () -> Unit,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { onAtBottomChanged(false) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("mat_past_categories_screen")
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompactBackIconButton(
                    onClick = onBack,
                    testTag = "mat_past_categories_back"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TYT Matematik · Çıkmış Sorular",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "2018–2026 · ${allQuestions.size} soru · Bölüm seç",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(MATH_CATEGORY_GROUPS, key = { it.id }) { group ->
            val groupQs = remember(allQuestions, group.id) {
                allQuestions.filter { it.categoryGroup == group.id }
            }
            val subCount = remember(groupQs) {
                groupQs.map { it.subtopic }.filter { it.isNotBlank() }.distinct().size
            }
            val shape = RoundedCornerShape(20.dp)
            val cardBrush = if (isDark) {
                Brush.linearGradient(
                    colors = listOf(
                        group.neonColor.copy(alpha = 0.24f),
                        Color(0xFF0A0C12)
                    )
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        group.neonColor.copy(alpha = 0.14f),
                        Color(0xFFF8FAFF)
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, shape, ambientColor = group.neonColor.copy(alpha = 0.35f), spotColor = group.neonColor.copy(alpha = 0.45f))
                    .clip(shape)
                    .background(cardBrush)
                    .border(1.2.dp, group.neonColor.copy(alpha = 0.65f), shape)
                    .clickable { onSelectGroup(group.id) }
                    .padding(horizontal = 18.dp, vertical = 18.dp)
                    .testTag("mat_group_card_${group.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = group.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = group.neonColor.copy(alpha = if (isDark) 0.25f else 0.15f)
                        ) {
                            Text(
                                text = "${groupQs.size} Soru",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else group.neonColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "$subCount Alt Konu",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(group.neonColor.copy(alpha = 0.20f))
                        .border(1.dp, group.neonColor.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Aç",
                        tint = if (isDark) Color.White else group.neonColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenAll,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mat_open_all_questions_btn")
            ) {
                Text(
                    text = "Tüm TYT Matematik Sorularını Aç (${allQuestions.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MathSubtopicPickerScreen(
    group: MathCategoryGroupMeta,
    groupQuestions: List<PastExamQuestion>,
    onSelectSubtopic: (String) -> Unit,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) { onAtBottomChanged(false) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val subtopicEntries = remember(groupQuestions) {
        groupQuestions
            .groupBy { it.subtopic.ifBlank { it.topic } }
            .entries
            .sortedByDescending { it.value.size }
            .map { it.key to it.value.size }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("mat_subtopics_screen_${group.id}")
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompactBackIconButton(
                    onClick = onBack,
                    testTag = "mat_subtopics_back"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${subtopicEntries.size} alt konu · ${groupQuestions.size} çıkmış soru",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Open all questions in this category
        item {
            val allShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(allShape)
                    .background(group.neonColor.copy(alpha = if (isDark) 0.24f else 0.14f))
                    .border(1.2.dp, group.neonColor.copy(alpha = 0.72f), allShape)
                    .clickable { onSelectSubtopic("__ALL__") }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("mat_subtopic_all_${group.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tüm ${group.title} Soruları",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = group.neonColor
                ) {
                    Text(
                        text = "${groupQuestions.size} Soru",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Individual subtopic cards
        items(subtopicEntries, key = { it.first }) { (subtopicName, count) ->
            val rowShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, group.neonColor.copy(alpha = if (isDark) 0.36f else 0.32f), rowShape)
                    .clickable { onSelectSubtopic(subtopicName) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("mat_subtopic_row_$subtopicName"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subtopicName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$count çıkmış soru (2018–2026)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Aç",
                    tint = group.neonColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private fun resolveExamTactic(question: PastExamQuestion, tagPrefix: String): String {
    if (question.tactic.isNotBlank()) return question.tactic
    val topicLower = question.topic.lowercase()
    return when (tagPrefix) {
        "turkce" -> when {
            topicLower.contains("paragraf") -> "Önce soru kökünü oku; 'değinilmemiştir / ulaşılamaz' köklerinde şıklardaki anahtar kelimeleri parçada hızlıca tarayarak ele."
            topicLower.contains("sözcük") || topicLower.contains("cümle") -> "Sözcüğün cümle içi bağlamına bak; mecaz/terim anlam ile neden-sonuç veya amaç-sonuç ilişkisini net ayır."
            topicLower.contains("yazım") || topicLower.contains("noktalama") -> "Birleşik sözcüklerde anlam kaybı, büyük harf kullanımı ve noktalı virgül/iki nokta ayrımını kontrol et."
            topicLower.contains("ses") -> "Sözcüğün kökünü ve aldığı ekleri ayır: ünlü düşmesi, ünsüz benzeşmesi ve yumuşamayı kök sınırında ara."
            else -> "Dil bilgisi sorularında önce yüklemi bul, sonra eklerin yapım mı çekim mi olduğunu cümledeki görevine göre belirle."
        }
        "mat" -> when {
            topicLower.contains("problem") -> "Verilenleri tek değişkene indirgemeye çalış; oran-orantı veya tablo kurarak denklemi en sade hâlde yaz."
            topicLower.contains("geometri") || topicLower.contains("üçgen") || topicLower.contains("çokgen") || topicLower.contains("çember") || topicLower.contains("katı") -> "Verilen tüm eşit kenar ve açıları şeklin üzerine işle; dik üçgen, benzerlik veya alan parçalama fırsatını ara."
            topicLower.contains("fonksiyon") || topicLower.contains("polinom") -> "Grafik veya kuralda x = 0 ve f(x) = 0 kritik noktalarını yerine koyarak şıkları saniyeler içinde ele."
            topicLower.contains("olasılık") || topicLower.contains("sayma") -> "İstenen durum / tüm durum oranını yazarken olayların bağımsız mı yoksa sıralamalı mı olduğunu netleştir."
            else -> "TYT Matematik'te şıklardan değer deneme veya en küçük/en büyük sınır değerlerini test etme en hızlı kontrol yöntemidir."
        }
        "fizik" -> when {
            topicLower.contains("optik") || topicLower.contains("ayna") || topicLower.contains("mercek") -> "Işının az yoğun-çok yoğun ortam geçişini ve asal eksene paralel/odaktan gelen özel ışınları çizerek doğrula."
            topicLower.contains("elektrik") || topicLower.contains("devre") -> "Aynı harflendirme yöntemiyle seri-paralel dirençleri ayır; V = I·R bağıntısını her kolda kontrol et."
            topicLower.contains("basınç") || topicLower.contains("kaldırma") -> "Yüzen ve askıda kalan cisimlerde Fk = G, batan cisimlerde Fk < G kuralını hemen uygula."
            topicLower.contains("ısı") || topicLower.contains("sıcaklık") -> "Hâl değişimi sırasında sıcaklığın sabit kaldığını, Q = m·c·ΔT grafiğindeki düz bölgelerden takip et."
            else -> "Fizik sorularında birim dönüşümü (SI), yön (vektörel/skaler) ve grafik eğimi/alanı en çok net kazandıran noktalardır."
        }
        "kimya" -> when {
            topicLower.contains("atom") || topicLower.contains("periyodik") -> "Periyodik tabloda sağa ve yukarı gidildikçe iyonlaşma enerjisi ve elektronegatifliğin arttığını, atom yarıçapının azaldığını hatırla."
            topicLower.contains("etkileşim") -> "Güçlü (iyonik, kovalent, metalik) ve zayıf (hidrojen bağı, dipol-dipol, London) bağları molekül polarlığına göre ayır."
            topicLower.contains("asit") || topicLower.contains("baz") -> "pH < 7 asit, pH > 7 baz; aktif metaller asitlerle H₂ gazı çıkarır, amfoter metaller kuvvetli bazla da tepkimeye girer."
            topicLower.contains("karışım") -> "Homojen/heterojen ayrımında tanecik boyutu ve faz sayısına bak; ayırma yöntemini fiziksel özellik farkıyla eşleştir."
            else -> "Kimya sorularında mol-kütle oranlarını ve katman elektron dizilimini hızlıca kenara yazarak işlem hatasını sıfırla."
        }
        "biyoloji" -> when {
            topicLower.contains("kalıtım") -> "Soy ağacında sağlıklı anne-babadan hasta çocuk doğuyorsa özellik kesinlikle çekiniktir; X'e bağlı ve otozomal ihtimalleri tek tek ele."
            topicLower.contains("hücre") -> "Prokaryot-ökaryot ve bitki-hayvan hücresi farklarını (hücre çeperi, plastit, sentrozom, ribozom) hızla karşılaştır."
            topicLower.contains("mitoz") || topicLower.contains("mayoz") -> "Krossing-over, homolog kromozom ayrılması ve kromozom sayısının yarıya inmesi yalnızca mayoz bölünmeye özgüdür."
            topicLower.contains("ekoloji") || topicLower.contains("ekosistem") -> "Besin piramidinde yukarı çıkıldıkça aktarılan enerji azalır, biyolojik birikim (zehirli madde) ise artar."
            else -> "Biyoloji sorularında 'tüm canlılarda ortak' ile 'yalnızca ökaryot/bitki' ayrımına ve enzim-substrat grafiklerine dikkat et."
        }
        "cografya" -> when {
            topicLower.contains("iklim") || topicLower.contains("atmosfer") -> "İklim grafiğinde yazlar sıcak-kurak, kışlar ılık-yağışlıysa Akdeniz; her mevsim yağışlı ve 25°C üstüyse Ekvatoral iklimdir."
            topicLower.contains("nüfus") || topicLower.contains("göç") -> "Nüfus piramidinin tabanı daralıyorsa doğum oranı düşüyor, tavanı genişliyorsa ortalama yaşam süresi ve gelişmişlik artıyordur."
            topicLower.contains("harita") -> "İzohips çizgilerinin sıklaştığı yerde eğim artar; akarsu vadilerinde çizgiler yükseltinin arttığı yöne doğru 'V' çizer."
            topicLower.contains("afet") -> "Deprem, volkanizma ve sıcak su kaynakları levha sınırlarıyla (Pasifik Ateş Çemberi ve Alp-Himalaya kuşağı) örtüşür."
            else -> "Coğrafya harita sorularında Ekvator çizgisini ve Türkiye'nin kuzey-güney/doğu-batı konum etkisini önce kafanda işaretle."
        }
        "felsefe" -> when {
            topicLower.contains("bilgi") -> "Akıl (rasyonalizm), deney (empirizm), sezgi (entüisyonizm) ve yarar (pragmatizm) anahtarlarını parçadaki filozof görüşüyle eşleştir."
            topicLower.contains("varlık") -> "Varlığı maddeye indirgeyen materyalizm, düşünceye dayandıran idealizm ve ikisini birleştiren düalizm ayrımını yakala."
            topicLower.contains("ahlak") -> "Ödev ahlakı (Kant), faydacılık (Bentham/Mill) ve erdem etiği (Sokrates/Aristoteles) ipuçlarına odaklan."
            else -> "TYT Felsefe sorularında dışarıdan ezber ekleme; metindeki akıl yürütmeye ve yazarın savunduğu temel kavrama sıkıca bağlı kal."
        }
        "din" -> when {
            topicLower.contains("bilgi") -> "İslam'da bilgi kaynakları üçtür: selim akıl, salim duyular ve sadık haber. Parçadaki örneği bu üç kavramdan biriyle eşleştir."
            topicLower.contains("iman") -> "Tahkiki iman (delile dayalı), taklidi iman ve kalp ile tasdik ayrımına dikkat et; ayetteki ana fiili yakala."
            topicLower.contains("ibadet") -> "İbadet sorularında niyet, ihlas ve toplumsal dayanışma vurgusunu ayet veya hadis metniyle doğrudan eşleştir."
            topicLower.contains("ahlak") -> "Olumlu/olumsuz kavramları (tevazu, ihsan, takva, riya, haset, gıybet) metindeki davranış örneğiyle birebir bağla."
            else -> "ÖSYM Din Kültürü sorularında metnin dışına çıkmadan doğrudan ayet/hadis içindeki anahtar kavramı bul."
        }
        "tarih" -> when {
            topicLower.contains("türk dünyası") -> "İslamiyet öncesi Türk sorularında bozkır yaşamı, töre, kut anlayışı ve teşkilatçılık anahtarlarına odaklan."
            topicLower.contains("türk islam") || topicLower.contains("selçuklu") -> "Siyasi-ekonomik kazanım ile dini meşruiyet (hutbe, sikke, sultan ünvanı) arasındaki ayrımı metne göre kontrol et."
            topicLower.contains("osmanlı") -> "Verilen tarih ve metin dışındaki sonraki dönem olaylarını (ör. Rumeli'ye geçiş, ittifak) kesinlikle ele."
            topicLower.contains("mücadele") || topicLower.contains("inkılab") -> "Kronoloji (Mondros → İzmir → Havza → Amasya → Kongreler → TBMM → Mudanya → Lozan) TYT Tarih'te en kritik eleme silahıdır."
            else -> "Tarih sorularında 'Yalnız bu bilgiye göre' veya 'söylenemez' kalıplarında metin dışı bilgi eklememeye dikkat et."
        }
        else -> "Parçadaki temel kavramı belirle; kesinlik veya metin dışı genelleme içeren çeldiricileri ele."
    }
}

@Composable
private fun SubjectCikmisSorularScreen(
    subjectLabel: String,
    questions: List<PastExamQuestion>,
    availableYears: List<Int>,
    tagPrefix: String,
    palette: SubjectQuizPalette,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    // Keep bottom nav hidden inside the active single-question deck so bottom skip/next controls never overlap
    LaunchedEffect(Unit) {
        onAtBottomChanged(false)
    }

    val scope = rememberCoroutineScope()
    var selectedYear by remember(tagPrefix) { mutableStateOf<Int?>(null) }
    var currentIndex by remember(tagPrefix) { mutableIntStateOf(0) }
    var slideDirection by remember(tagPrefix) { mutableIntStateOf(1) }
    var autoAdvanceEnabled by remember(tagPrefix) { mutableStateOf(true) }
    var revealCurrentAnswer by remember(tagPrefix) { mutableStateOf(false) }
    var showTacticCard by remember(tagPrefix) { mutableStateOf(false) }
    var showSummary by remember(tagPrefix) { mutableStateOf(false) }
    var autoAdvanceJob by remember { mutableStateOf<Job?>(null) }
    val selectedAnswers = remember(tagPrefix) { mutableStateMapOf<Int, Int>() }

    val filteredQuestions = remember(selectedYear, questions) {
        if (selectedYear == null) questions else questions.filter { it.year == selectedYear }
    }

    // Clamp index when year filter changes
    LaunchedEffect(selectedYear, filteredQuestions.size) {
        autoAdvanceJob?.cancel()
        currentIndex = 0
        showSummary = false
        revealCurrentAnswer = false
        showTacticCard = false
    }

    val safeIndex = currentIndex.coerceIn(0, (filteredQuestions.size - 1).coerceAtLeast(0))
    val currentQuestion = filteredQuestions.getOrNull(safeIndex)

    val correctCount = filteredQuestions.count { q -> selectedAnswers[q.number] == q.correctIndex }
    val wrongCount = filteredQuestions.count { q ->
        val picked = selectedAnswers[q.number]
        picked != null && picked != q.correctIndex
    }
    val remainingCount = (filteredQuestions.size - correctCount - wrongCount).coerceAtLeast(0)

    val numberStripState = rememberLazyListState()
    LaunchedEffect(safeIndex, selectedYear) {
        if (filteredQuestions.isNotEmpty()) {
            numberStripState.animateScrollToItem((safeIndex - 2).coerceAtLeast(0))
        }
    }

    fun jumpToIndex(targetIdx: Int) {
        autoAdvanceJob?.cancel()
        if (filteredQuestions.isEmpty()) return
        val clamped = targetIdx.coerceIn(0, filteredQuestions.lastIndex)
        slideDirection = if (clamped >= safeIndex) 1 else -1
        currentIndex = clamped
        showSummary = false
        revealCurrentAnswer = false
        showTacticCard = false
    }

    fun goNextOrFinish() {
        autoAdvanceJob?.cancel()
        if (filteredQuestions.isEmpty()) return
        if (safeIndex < filteredQuestions.lastIndex) {
            slideDirection = 1
            currentIndex = safeIndex + 1
            revealCurrentAnswer = false
            showTacticCard = false
        } else {
            showSummary = true
        }
    }

    fun skipQuestion() {
        autoAdvanceJob?.cancel()
        if (filteredQuestions.isEmpty()) return
        val nextUnanswered = ((safeIndex + 1)..filteredQuestions.lastIndex)
            .firstOrNull { selectedAnswers[filteredQuestions[it].number] == null }
        if (nextUnanswered != null) {
            jumpToIndex(nextUnanswered)
        } else {
            goNextOrFinish()
        }
    }

    fun handleSelectOption(question: PastExamQuestion, optionIdx: Int) {
        selectedAnswers[question.number] = optionIdx
        showTacticCard = true
        autoAdvanceJob?.cancel()
        if (autoAdvanceEnabled) {
            autoAdvanceJob = scope.launch {
                delay(1150L)
                goNextOrFinish()
            }
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = if (filteredQuestions.isEmpty()) 0f else (safeIndex + 1f) / filteredQuestions.size.toFloat(),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "quiz_progress_bar"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("${tagPrefix}_cikmis_sorular_screen"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1) Vivid Custom-Canvas Illustrated Subject Hero Header
        VividQuizHeroHeader(
            subjectLabel = subjectLabel,
            currentDisplayNumber = if (filteredQuestions.isEmpty()) 0 else safeIndex + 1,
            totalCount = filteredQuestions.size,
            correctCount = correctCount,
            wrongCount = wrongCount,
            remainingCount = remainingCount,
            progressFraction = progressFraction,
            autoAdvanceEnabled = autoAdvanceEnabled,
            revealAnswer = revealCurrentAnswer,
            palette = palette,
            tagPrefix = tagPrefix,
            onBack = onBack,
            onToggleAutoAdvance = { autoAdvanceEnabled = !autoAdvanceEnabled },
            onToggleReveal = { revealCurrentAnswer = !revealCurrentAnswer },
            onReset = {
                autoAdvanceJob?.cancel()
                selectedAnswers.clear()
                currentIndex = 0
                showSummary = false
                revealCurrentAnswer = false
                showTacticCard = false
            }
        )

        // 2) Compact Year Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedYear == null,
                    onClick = { selectedYear = null },
                    label = { Text("Tümü (${questions.size})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.gradientStart,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedYear == null,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        selectedBorderColor = palette.gradientStart
                    ),
                    modifier = Modifier.testTag("${tagPrefix}_year_chip_all")
                )
            }
            items(availableYears, key = { it }) { year ->
                val count = remember(year, questions) { questions.count { it.year == year } }
                if (count > 0) {
                    FilterChip(
                        selected = selectedYear == year,
                        onClick = { selectedYear = year },
                        label = { Text("$year ($count)", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.gradientStart,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedYear == year,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = palette.gradientStart
                        ),
                        modifier = Modifier.testTag("${tagPrefix}_year_chip_$year")
                    )
                }
            }
        }

        // 3) Interactive Color-Coded Question Jump Strip (tap any number to jump immediately)
        if (filteredQuestions.isNotEmpty() && !showSummary) {
            LazyRow(
                state = numberStripState,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(filteredQuestions, key = { _, q -> q.number }) { idx, q ->
                    val picked = selectedAnswers[q.number]
                    val isCurrent = idx == safeIndex
                    val pillBg = when {
                        isCurrent -> palette.gradientStart
                        picked == null -> MaterialTheme.colorScheme.surface
                        picked == q.correctIndex -> BlockGreen
                        else -> BlockCrimson
                    }
                    val pillTextColor = when {
                        isCurrent || picked != null -> Color.White
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    val pillBorder = when {
                        isCurrent -> palette.accent
                        picked != null -> pillBg
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(pillBg)
                            .border(if (isCurrent) 2.dp else 1.dp, pillBorder, CircleShape)
                            .clickable { jumpToIndex(idx) }
                            .testTag("${tagPrefix}_jump_q_${q.number}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = q.number.toString(),
                            fontSize = 12.sp,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = pillTextColor
                        )
                    }
                }
            }
        }

        // 4) Single-Question Animated Deck OR Vivid Completion Summary (NO endless list scroll!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (showSummary || currentQuestion == null) {
                QuizCompletionSummaryCard(
                    subjectLabel = subjectLabel,
                    total = filteredQuestions.size,
                    correct = correctCount,
                    wrong = wrongCount,
                    blank = remainingCount,
                    palette = palette,
                    onReviewQuestions = {
                        showSummary = false
                        currentIndex = 0
                    },
                    onRestart = {
                        selectedAnswers.clear()
                        currentIndex = 0
                        showSummary = false
                        revealCurrentAnswer = false
                        showTacticCard = false
                    }
                )
            } else {
                AnimatedContent(
                    targetState = currentQuestion,
                    transitionSpec = {
                        val enterOffset = if (slideDirection >= 0) 1 else -1
                        (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { enterOffset * it / 3 } +
                            fadeIn(tween(220)))
                            .togetherWith(
                                slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { -enterOffset * it / 4 } +
                                    fadeOut(tween(150))
                            )
                    },
                    label = "single_question_deck_transition",
                    modifier = Modifier.fillMaxSize()
                ) { question ->
                    val tacticText = remember(question.number, tagPrefix) {
                        resolveExamTactic(question, tagPrefix)
                    }
                    SingleQuestionStageCard(
                        question = question,
                        tagPrefix = tagPrefix,
                        palette = palette,
                        tacticText = tacticText,
                        selectedIndex = selectedAnswers[question.number],
                        revealAnswer = revealCurrentAnswer,
                        tacticExpanded = showTacticCard || selectedAnswers[question.number] != null || revealCurrentAnswer,
                        onToggleTactic = { showTacticCard = !showTacticCard },
                        onSelectOption = { idx -> handleSelectOption(question, idx) }
                    )
                }
            }
        }

        // 5) Pinned Bottom Skip & Stepper Controls (Önceki · Atla · Sonraki)
        if (!showSummary && filteredQuestions.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { jumpToIndex(safeIndex - 1) },
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${tagPrefix}_prev_question_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Önceki soru",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Önceki", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                // Prominent Skip ("Atla") button in the center
                OutlinedButton(
                    onClick = { skipQuestion() },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("${tagPrefix}_skip_question_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Soruyu atla",
                        tint = palette.accent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Atla",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Vivid Next / Finish primary button
                Button(
                    onClick = { goNextOrFinish() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gradientStart,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(48.dp)
                        .testTag("${tagPrefix}_next_question_btn")
                ) {
                    Text(
                        text = if (safeIndex == filteredQuestions.lastIndex) "Sonucu Gör" else "Sonraki",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Sonraki soru",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VividQuizHeroHeader(
    subjectLabel: String,
    currentDisplayNumber: Int,
    totalCount: Int,
    correctCount: Int,
    wrongCount: Int,
    remainingCount: Int,
    progressFraction: Float,
    autoAdvanceEnabled: Boolean,
    revealAnswer: Boolean,
    palette: SubjectQuizPalette,
    tagPrefix: String,
    onBack: () -> Unit,
    onToggleAutoAdvance: () -> Unit,
    onToggleReveal: () -> Unit,
    onReset: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.gradientStart, palette.gradientEnd)
                )
            )
    ) {
        // Custom Canvas decorative studio artwork tailored per subject
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            when (palette.artworkStyle) {
                2 -> {
                    // Felsefe: glowing orbital rings + thought constellation nodes
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = h * 0.95f,
                        center = Offset(w * 0.90f, h * 0.15f),
                        style = Stroke(width = 2.5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = h * 0.60f,
                        center = Offset(w * 0.90f, h * 0.15f),
                        style = Stroke(width = 2f)
                    )
                    val pts = listOf(
                        Offset(w * 0.72f, h * 0.22f),
                        Offset(w * 0.84f, h * 0.55f),
                        Offset(w * 0.94f, h * 0.34f),
                        Offset(w * 0.64f, h * 0.74f)
                    )
                    for (i in 0 until pts.lastIndex) {
                        drawLine(Color.White.copy(alpha = 0.16f), pts[i], pts[i + 1], strokeWidth = 1.8f)
                    }
                    pts.forEach { pt ->
                        drawCircle(Color.White.copy(alpha = 0.32f), radius = 4.5f, center = pt)
                    }
                }
                0 -> {
                    // Din Kültürü: luminous geometric star rays
                    val cx = w * 0.88f
                    val cy = h * 0.35f
                    for (deg in 0 until 360 step 45) {
                        val rad = Math.toRadians(deg.toDouble())
                        val rOut = h * 0.78f
                        drawLine(
                            color = Color.White.copy(alpha = 0.13f),
                            start = Offset(cx, cy),
                            end = Offset(cx + (cos(rad) * rOut).toFloat(), cy + (sin(rad) * rOut).toFloat()),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(Color.White.copy(alpha = 0.10f), radius = h * 0.52f, center = Offset(cx, cy))
                }
                3 -> {
                    // Türkçe / Biyoloji: flowing organic studio arcs
                    for (i in 0..3) {
                        val radius = h * (0.45f + i * 0.22f)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.11f - i * 0.018f),
                            radius = radius,
                            center = Offset(w * 0.96f, h * 0.50f),
                            style = Stroke(width = 2.2f)
                        )
                    }
                    drawCircle(Color.White.copy(alpha = 0.22f), radius = 5f, center = Offset(w * 0.78f, h * 0.28f))
                    drawCircle(Color.White.copy(alpha = 0.26f), radius = 4f, center = Offset(w * 0.85f, h * 0.68f))
                }
                4 -> {
                    // Matematik / Kimya: crisp geometric studio grid & vertex accents
                    val step = 22.dp.toPx()
                    var x = w * 0.58f
                    while (x < w) {
                        drawLine(Color.White.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, h), strokeWidth = 1.2f)
                        x += step
                    }
                    var y = 14.dp.toPx()
                    while (y < h) {
                        drawLine(Color.White.copy(alpha = 0.08f), Offset(w * 0.56f, y), Offset(w, y), strokeWidth = 1.2f)
                        y += step
                    }
                    drawCircle(Color.White.copy(alpha = 0.18f), radius = h * 0.42f, center = Offset(w * 0.90f, h * 0.24f), style = Stroke(2.4f))
                }
                else -> {
                    // Tarih / Coğrafya: layered compass & meridian arcs
                    drawCircle(
                        color = Color.White.copy(alpha = 0.11f),
                        radius = h * 0.85f,
                        center = Offset(w * 0.92f, h * 0.85f),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.15f),
                        radius = h * 0.45f,
                        center = Offset(w * 0.92f, h * 0.85f),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${tagPrefix}_cikmis_back_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$subjectLabel · Çıkmış Sorular",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Soru $currentDisplayNumber / $totalCount · 2018–2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f),
                        fontFamily = JetBrainsMonoFamily
                    )
                }

                // Auto-advance toggle icon button (48dp touch target)
                IconButton(
                    onClick = onToggleAutoAdvance,
                    modifier = Modifier.testTag("${tagPrefix}_auto_advance_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = if (autoAdvanceEnabled) "Otomatik geçiş açık" else "Otomatik geçiş kapalı",
                        tint = if (autoAdvanceEnabled) Color(0xFFFDE047) else Color.White.copy(alpha = 0.45f)
                    )
                }
                IconButton(
                    onClick = onToggleReveal,
                    modifier = Modifier.testTag("${tagPrefix}_reveal_answers_toggle")
                ) {
                    Icon(
                        imageVector = if (revealAnswer) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (revealAnswer) "Cevabı Gizle" else "Cevabı Göster",
                        tint = Color.White
                    )
                }
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("${tagPrefix}_reset_answers_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Sıfırla",
                        tint = Color.White
                    )
                }
            }

            // Vivid compact score + Auto-advance badge row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroMiniStat(label = "D", value = correctCount, bg = Color(0xFF16A34A))
                    HeroMiniStat(label = "Y", value = wrongCount, bg = Color(0xFFDC2626))
                    HeroMiniStat(label = "K", value = remainingCount, bg = Color.White.copy(alpha = 0.22f))
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (autoAdvanceEnabled) Color(0xFFFDE047).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (autoAdvanceEnabled) "Oto Geçiş Açık" else "Oto Geçiş Kapalı",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (autoAdvanceEnabled) Color(0xFFFEF08A) else Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // Smooth luminous progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.White)
                )
            }
        }
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    value: Int,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = "$label: $value",
            fontSize = 11.sp,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SingleQuestionStageCard(
    question: PastExamQuestion,
    tagPrefix: String,
    palette: SubjectQuizPalette,
    tacticText: String,
    selectedIndex: Int?,
    revealAnswer: Boolean,
    tacticExpanded: Boolean,
    onToggleTactic: () -> Unit,
    onSelectOption: (Int) -> Unit
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardShape = RoundedCornerShape(22.dp)
    val showFeedback = selectedIndex != null || revealAnswer
    val hasAssetVisual = !question.assetImagePath.isNullOrBlank()
    val hasLetterOnlyOptions = question.options.size == 5 &&
        question.options.zip(OPTION_LETTERS).all { (opt, letter) -> opt.trim().equals(letter, ignoreCase = true) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .shadow(8.dp, cardShape)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.2.dp, palette.accent.copy(alpha = 0.35f), cardShape)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("${tagPrefix}_question_card_${question.number}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Question number + topic + year badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.gradientStart
                ) {
                    Text(
                        text = "Soru ${question.number}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = question.subtopic.ifBlank { question.topic },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.gradientEnd.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "${question.year} TYT",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.gradientEnd,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // 1) Custom Compose Canvas vector diagram (Matematik / Fizik / Kimya / Biyoloji) OR map/climate visual (Coğrafya / Tarih / Din)
        val diagramType = question.diagramType
        if (!diagramType.isNullOrBlank()) {
            PastQuestionVectorDiagram(
                diagramType = diagramType,
                caption = question.diagramCaption,
                accentColor = palette.accent
            )
        } else if (hasAssetVisual) {
            var showFullImage by remember(question.assetImagePath) { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .clickable { showFullImage = true }
                    .padding(4.dp)
                    .testTag("${tagPrefix}_q${question.number}_hd_image")
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(question.assetImagePath)
                        .size(coil.size.Size.ORIGINAL)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Soru ${question.number} görseli",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.58f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ZoomIn,
                            contentDescription = "Büyüt",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Büyüt",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
            if (showFullImage) {
                Dialog(
                    onDismissRequest = { showFullImage = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.92f))
                            .clickable { showFullImage = false }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(question.assetImagePath)
                                    .size(coil.size.Size.ORIGINAL)
                                    .build(),
                                contentDescription = "Büyütülmüş soru ${question.number}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(
                            onClick = { showFullImage = false },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 12.dp, end = 4.dp)
                                .size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Kapat",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else if (question.imageRes != null) {
            Image(
                painter = painterResource(id = question.imageRes),
                contentDescription = "Soru ${question.number} görseli",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            )
        }

        // 2) Native Crisp Question Stem whenever present (adapts cleanly to pure Dark & pure Light theme!)
        if (question.stem.isNotBlank()) {
            Text(
                text = question.stem,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
        }

        // 3) Options: Letter-only pills if options are embedded inside a visual graph/table card; full native text option cards otherwise!
        if (hasLetterOnlyOptions) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OPTION_LETTERS.forEachIndexed { idx, letter ->
                    val isSelected = selectedIndex == idx
                    val isCorrect = idx == question.correctIndex

                    val containerColor = when {
                        showFeedback && isCorrect -> BlockGreen
                        showFeedback && isSelected && !isCorrect -> BlockCrimson
                        else -> palette.gradientStart.copy(alpha = if (isDark) 0.20f else 0.10f)
                    }
                    val borderColor = when {
                        showFeedback && isCorrect -> BlockGreen
                        showFeedback && isSelected && !isCorrect -> BlockCrimson
                        else -> palette.accent.copy(alpha = 0.45f)
                    }
                    val contentColor = when {
                        showFeedback && (isCorrect || isSelected) -> Color.White
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(containerColor)
                            .border(
                                width = if (showFeedback && (isCorrect || isSelected)) 1.6.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectOption(idx) }
                            .testTag("${tagPrefix}_q${question.number}_opt_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = contentColor
                            )
                            if (showFeedback && isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Doğru cevap",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (showFeedback && isSelected && !isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Yanlış seçim",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Colorful Interactive Native Text A–E Option Cards
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { idx, optionText ->
                    val isSelected = selectedIndex == idx
                    val isCorrect = idx == question.correctIndex

                    val containerColor = when {
                        showFeedback && isCorrect -> BlockGreen.copy(alpha = 0.18f)
                        showFeedback && isSelected && !isCorrect -> BlockCrimson.copy(alpha = 0.18f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        showFeedback && isCorrect -> BlockGreen
                        showFeedback && isSelected && !isCorrect -> BlockCrimson
                        else -> palette.accent.copy(alpha = 0.28f)
                    }
                    val badgeBg = when {
                        showFeedback && isCorrect -> BlockGreen
                        showFeedback && isSelected && !isCorrect -> BlockCrimson
                        else -> palette.gradientStart.copy(alpha = if (isDark) 0.30f else 0.14f)
                    }
                    val badgeFg = when {
                        showFeedback && (isCorrect || isSelected) -> Color.White
                        else -> if (isDark) Color.White else palette.gradientStart
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(containerColor)
                            .border(
                                width = if (showFeedback && (isCorrect || isSelected)) 1.6.dp else 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectOption(idx) }
                            .padding(horizontal = 12.dp, vertical = 11.dp)
                            .testTag("${tagPrefix}_q${question.number}_opt_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(badgeBg)
                                .border(1.dp, borderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = OPTION_LETTERS.getOrElse(idx) { "" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeFg
                            )
                        }
                        Spacer(modifier = Modifier.width(11.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (showFeedback && isCorrect) FontWeight.Bold else FontWeight.Normal,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (showFeedback && isCorrect) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Doğru cevap",
                                tint = BlockGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (showFeedback && isSelected && !isCorrect) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Yanlış seçim",
                                tint = BlockCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Colorful "TYT Çözüm Taktiği" button + animated glowing insight card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isDark) palette.tacticBgDark else palette.tacticBgLight)
                .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleTactic)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("${tagPrefix}_tactic_toggle_${question.number}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = "Çözüm Taktiği",
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (tacticExpanded) "TYT Çözüm Taktiği" else "Çözüm Taktiğini Gör",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.accent
                )
                AnimatedVisibility(
                    visible = tacticExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Text(
                        text = tacticText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = palette.gradientEnd,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuizCompletionSummaryCard(
    subjectLabel: String,
    total: Int,
    correct: Int,
    wrong: Int,
    blank: Int,
    palette: SubjectQuizPalette,
    onReviewQuestions: () -> Unit,
    onRestart: () -> Unit
) {
    val accuracy = if (total > 0) (correct * 100) / total else 0
    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(10.dp, cardShape)
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.gradientStart, palette.gradientEnd)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Test tamamlandı",
                    tint = Color(0xFFFDE047),
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = "$subjectLabel Tamamlandı!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "%$accuracy Başarı",
                style = MaterialTheme.typography.displaySmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFEF08A)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroMiniStat(label = "Doğru", value = correct, bg = Color(0xFF16A34A))
                HeroMiniStat(label = "Yanlış", value = wrong, bg = Color(0xFFDC2626))
                HeroMiniStat(label = "Boş", value = blank, bg = Color.White.copy(alpha = 0.22f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onReviewQuestions,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Sorulara Dön", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onRestart,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = palette.gradientStart
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Tekrar Çöz", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
