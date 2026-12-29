package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Subject
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyCatalog
import com.example.data.TrialExam
import com.example.ui.StopwatchUiState
import com.example.ui.components.BranchNeonPalette
import com.example.ui.components.NeonBranchChip
import com.example.ui.components.ReportBottomScrollState
import com.example.ui.components.subtleNeonSpotlight
import com.example.ui.formatDotDate
import com.example.ui.theme.BlockBlue
import com.example.ui.theme.BlockCrimson
import com.example.ui.theme.BlockGreen
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

val EXAM_FILTER_TABS = listOf("Genel", "Türkçe", "Matematik", "Sosyal", "Fen")

fun topicsForExamType(examType: String): List<String> {
    fun subjectTopics(id: String): List<String> =
        StudyCatalog.subjects.firstOrNull { it.id == id }?.topics ?: emptyList()

    return when (examType) {
        "Türkçe" -> subjectTopics("turkce")
        "Matematik" -> listOf(
            "Temel Kavramlar", "Sayı Basamakları", "Bölme - Bölünebilme", "EBOB - EKOK",
            "Rasyonel Sayılar", "Basit Eşitsizlikler", "Mutlak Değer", "Üslü Sayılar",
            "Köklü Sayılar", "Çarpanlara Ayırma", "Oran - Orantı", "Denklem Çözme",
            "Sayı - Kesir Problemleri", "Yaş Problemleri", "Hareket Problemleri",
            "Yüzde - Kâr - Zarar", "Karışım - İşçi Problemleri", "Grafik Problemleri",
            "Kümeler", "Fonksiyonlar", "Polinomlar", "Permütasyon - Kombinasyon - Olasılık",
            "Üçgenler", "Çokgenler - Dörtgenler", "Katı Cisimler"
        )
        "Sosyal" -> listOf(
            "Tarih · İlk Türk Devletleri", "Tarih · Türk-İslam ve Selçuklu",
            "Tarih · Osmanlı Siyaset & Kültür", "Tarih · Millî Mücadele & İnkılap",
            "Coğrafya · Harita & Konum", "Coğrafya · İklim & Doğa",
            "Coğrafya · İç-Dış Kuvvetler", "Coğrafya · Nüfus, Göç & Afetler",
            "Felsefe · Bilgi & Varlık", "Felsefe · Ahlak, Sanat, Bilim",
            "Din · Bilgi, İnanç & İbadet", "Din · Ahlak & İslam Düşüncesi"
        )
        "Fen" -> listOf(
            "Fizik · Madde & Hareket", "Fizik · İş, Enerji & Isı",
            "Fizik · Basınç & Kaldırma", "Fizik · Elektrik & Manyetizma",
            "Fizik · Dalgalar & Optik",
            "Kimya · Atom & Periyodik Sistem", "Kimya · Etkileşimler & Haller",
            "Kimya · Mol & Hesaplamalar", "Kimya · Karışımlar & Asit-Baz",
            "Biyoloji · Hücre & Organeller", "Biyoloji · Sınıflandırma & Bölünme",
            "Biyoloji · Kalıtım & Ekoloji"
        )
        else -> listOf(
            "Türkçe · Paragraf", "Türkçe · Dil Bilgisi", "Türkçe · Yazım & Noktalama",
            "Mat · İlk 12 Konu", "Mat · Problemler", "Mat · Fonksiyon & Olasılık",
            "Mat · Üçgenler & Çokgenler",
            "Sosyal · Tarih", "Sosyal · Coğrafya", "Sosyal · Felsefe", "Sosyal · Din Kültürü",
            "Fen · Fizik", "Fen · Kimya", "Fen · Biyoloji"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalizScreen(
    stopwatchState: StopwatchUiState,
    smartNotesCount: Int,
    trialExams: List<TrialExam>,
    onOpenStopwatch: () -> Unit,
    onOpenSmartNotebook: () -> Unit,
    onOpenAddExam: (initialExamType: String) -> Unit,
    onUpdateExamWeakTopics: (examId: String, weakTopics: List<String>) -> Unit,
    onDeleteExam: (String) -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf("Genel") }
    val expandedWeakPickerIds = remember { mutableStateMapOf<String, Boolean>() }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val filteredExams = remember(trialExams, selectedFilter) {
        trialExams
            .filter { it.resolvedExamType == selectedFilter }
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
    }
    val latestExam = filteredExams.firstOrNull()
    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Two high-contrast quick-tool cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val toolShape = RoundedCornerShape(22.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .shadow(10.dp, toolShape)
                        .clip(toolShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.2.dp, MaterialTheme.colorScheme.outlineVariant, toolShape)
                        .clickable(onClick = onOpenStopwatch)
                        .padding(18.dp)
                        .testTag("analiz_kronometre_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = "Kronometre",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                            if (stopwatchState.running || stopwatchState.elapsedSeconds > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (stopwatchState.running) BlockGreen else BlockBlue
                                ) {
                                    Text(
                                        text = formatTimerShort(stopwatchState.elapsedSeconds),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Kronometre",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .shadow(10.dp, toolShape)
                        .clip(toolShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.2.dp, MaterialTheme.colorScheme.outlineVariant, toolShape)
                        .clickable(onClick = onOpenSmartNotebook)
                        .padding(18.dp)
                        .testTag("analiz_akilli_defter_card")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Subject,
                                contentDescription = "Akıllı defter",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                            if (smartNotesCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "$smartNotesCount not",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Akıllı defter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Deneme analizi header + subtle aesthetic neon branch filter chips (separate per exam type!)
        item {
            Column {
                Text(
                    text = "Deneme analizi",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EXAM_FILTER_TABS) { tab ->
                        NeonBranchChip(
                            label = tab,
                            neonColor = BranchNeonPalette.forBranchKey(tab),
                            selected = tab == selectedFilter,
                            onClick = { selectedFilter = tab },
                            testTag = "exam_filter_$tab"
                        )
                    }
                }
            }
        }

        // Hero section tailored to the selected exam type (Genel / Türkçe / Matematik / Sosyal / Fen)
        item {
            val activeAccent = BranchNeonPalette.forBranchKey(selectedFilter)
            val addLabel = if (selectedFilter == "Genel") {
                "Genel Deneme Ekle"
            } else {
                "$selectedFilter Denemesi Ekle"
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("exam_hero_card")
            ) {
                Text(
                    text = if (selectedFilter == "Genel") "Genel TYT · Son deneme" else "$selectedFilter Denemesi · Son sonuç",
                    style = MaterialTheme.typography.bodyMedium,
                    color = activeAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (latestExam == null) {
                    Text(
                        text = if (selectedFilter == "Genel") {
                            "İlk genel denemeni ekle"
                        } else {
                            "İlk $selectedFilter denemeni ekle"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    val score = examScoreForFilter(latestExam, selectedFilter)
                    val maxScore = maxScoreForFilter(selectedFilter)
                    Text(
                        text = String.format(Locale.US, "%.2f Net", score),
                        fontSize = 36.sp,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${latestExam.title} · ${formatDotDate(latestExam.dateKey)} (/$maxScore)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onOpenAddExam(selectedFilter) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("add_exam_button")
                ) {
                    Text(
                        text = addLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (filteredExams.isNotEmpty()) {
            item {
                Text(
                    text = if (selectedFilter == "Genel") {
                        "Genel Denemeler (${filteredExams.size})"
                    } else {
                        "$selectedFilter Denemeleri (${filteredExams.size})"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(filteredExams, key = { it.id }) { exam ->
                val type = exam.resolvedExamType
                val filteredScore = examScoreForFilter(exam, type)
                val examColor = BranchNeonPalette.forBranchKey(type)
                val examShape = RoundedCornerShape(18.dp)
                val availableTopics = remember(type) { topicsForExamType(type) }
                val isPickerExpanded = expandedWeakPickerIds[exam.id] ?: false

                val cardBgBrush = if (isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            examColor.copy(alpha = 0.24f),
                            examColor.copy(alpha = 0.11f),
                            Color(0xFF0A0B0F)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            examColor.copy(alpha = 0.18f),
                            examColor.copy(alpha = 0.08f),
                            Color(0xFFFAFAFC)
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = examShape,
                            ambientColor = examColor.copy(alpha = 0.35f),
                            spotColor = examColor.copy(alpha = 0.45f)
                        )
                        .clip(examShape)
                        .background(cardBgBrush)
                        .subtleNeonSpotlight(neonColor = examColor, intensity = 1.05f)
                        .border(
                            width = 1.15.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    examColor.copy(alpha = 0.80f),
                                    examColor.copy(alpha = 0.28f)
                                )
                            ),
                            shape = examShape
                        )
                        .padding(16.dp)
                        .testTag("exam_card_${exam.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = examColor.copy(alpha = if (isDark) 0.28f else 0.18f)
                                ) {
                                    Text(
                                        text = if (type == "Genel") "Genel TYT" else "$type Denemesi",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) Color.White else Color(0xFF09090B),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = formatDotDate(exam.dateKey),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = exam.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%.2f net", filteredScore),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { onDeleteExam(exam.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Denemeyi sil",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (type == "Genel") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniNetBadge("TR", exam.turkceNet, BranchNeonPalette.Turkce)
                            MiniNetBadge("MAT", exam.matNet, BranchNeonPalette.Matematik)
                            MiniNetBadge("SOS", exam.sosyalNet, BranchNeonPalette.Sosyal)
                            MiniNetBadge("FEN", exam.fenNet, BranchNeonPalette.Fen)
                        }
                    } else {
                        val (d, y, maxQ) = when (type) {
                            "Türkçe" -> Triple(exam.turkceCorrect, exam.turkceWrong, 40)
                            "Matematik" -> Triple(exam.matCorrect, exam.matWrong, 40)
                            "Sosyal" -> Triple(exam.sosyalCorrect, exam.sosyalWrong, 20)
                            else -> Triple(exam.fenCorrect, exam.fenWrong, 20)
                        }
                        val bos = (maxQ - d - y).coerceAtLeast(0)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniCountBadge("D: $d", BlockGreen)
                            MiniCountBadge("Y: $y", BlockCrimson)
                            MiniCountBadge("B: $bos", examColor)
                        }
                    }

                    // Marked weak topics summary + expandable interactive topic checklist right underneath!
                    Spacer(modifier = Modifier.height(12.dp))

                    if (exam.weakTopics.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = BlockCrimson,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Eksik Konular (${exam.weakTopics.size})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            exam.weakTopics.forEach { topic ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BlockCrimson.copy(alpha = if (isDark) 0.24f else 0.14f),
                                    modifier = Modifier.border(
                                        width = 0.85.dp,
                                        color = BlockCrimson.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                ) {
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Toggle button to mark/edit weak topics directly under the exam
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.55f else 0.72f))
                            .border(
                                width = 0.9.dp,
                                color = examColor.copy(alpha = 0.42f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                expandedWeakPickerIds[exam.id] = !isPickerExpanded
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("toggle_weak_topics_${exam.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (exam.weakTopics.isEmpty()) {
                                "Eksik konuları işaretle"
                            } else {
                                "Eksik konuları düzenle"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = if (isPickerExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isPickerExpanded) "Daralt" else "Genişlet",
                            tint = examColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = isPickerExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            availableTopics.forEach { topic ->
                                val isWeak = exam.weakTopics.contains(topic)
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isWeak) {
                                                BlockCrimson.copy(alpha = if (isDark) 0.30f else 0.16f)
                                            } else {
                                                MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.60f else 0.85f)
                                            }
                                        )
                                        .border(
                                            width = if (isWeak) 1.15.dp else 0.8.dp,
                                            color = if (isWeak) BlockCrimson else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            val updated = if (isWeak) {
                                                exam.weakTopics - topic
                                            } else {
                                                exam.weakTopics + topic
                                            }
                                            onUpdateExamWeakTopics(exam.id, updated)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isWeak) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Eksik işaretlendi",
                                            tint = BlockCrimson,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isWeak) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniNetBadge(label: String, net: Double, neonColor: Color) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = neonColor.copy(alpha = if (isDark) 0.18f else 0.14f),
        modifier = Modifier.border(
            width = 0.85.dp,
            color = neonColor.copy(alpha = if (isDark) 0.55f else 0.45f),
            shape = RoundedCornerShape(10.dp)
        )
    ) {
        Text(
            text = String.format(Locale.US, "%s %.2f", label, net),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MiniCountBadge(text: String, accent: Color) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = if (isDark) 0.20f else 0.14f),
        modifier = Modifier.border(
            width = 0.85.dp,
            color = accent.copy(alpha = if (isDark) 0.58f else 0.45f),
            shape = RoundedCornerShape(10.dp)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

private fun examScoreForFilter(exam: TrialExam, filter: String): Double = when (filter) {
    "Türkçe" -> exam.turkceNet
    "Matematik" -> exam.matNet
    "Sosyal" -> exam.sosyalNet
    "Fen" -> exam.fenNet
    else -> exam.totalNet
}

private fun maxScoreForFilter(filter: String): Int = when (filter) {
    "Türkçe", "Matematik" -> 40
    "Sosyal", "Fen" -> 20
    else -> 120
}

fun formatTimerShort(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
