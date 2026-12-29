package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyProgress
import com.example.data.StudySession
import com.example.data.TrialExam
import com.example.ui.components.ReportBottomScrollState
import com.example.ui.getWeekInfo
import com.example.ui.theme.BlockBlue
import com.example.ui.theme.JetBrainsMonoFamily

private val WEEKDAY_SHORT_LABELS = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

@Composable
fun HaftalikScreen(
    weekOffset: Int,
    dailyProgressList: List<DailyProgress>,
    studySessions: List<StudySession>,
    trialExams: List<TrialExam>,
    onShiftWeek: (Int) -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    val weekInfo = remember(weekOffset) { getWeekInfo(weekOffset) }
    val weekKeySet = remember(weekInfo) { weekInfo.dateKeys.toSet() }

    val minutesByDay = remember(weekInfo, studySessions) {
        weekInfo.dateKeys.map { key ->
            studySessions.filter { it.dateKey == key }.sumOf { it.durationMinutes }
        }
    }
    val totalMinutes = minutesByDay.sum()
    val totalCompletedTasks = remember(weekKeySet, dailyProgressList) {
        dailyProgressList.filter { it.dateKey in weekKeySet || it.id in weekKeySet }
            .sumOf { it.completedCount }
    }
    val totalExamsThisWeek = remember(weekKeySet, trialExams) {
        trialExams.count { it.dateKey in weekKeySet }
    }
    val maxDayMinutes = (minutesByDay.maxOrNull() ?: 0).coerceAtLeast(60)
    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "Haftalık analiz",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "‹ Önceki",
                        style = MaterialTheme.typography.bodyLarge,
                        textDecoration = TextDecoration.Underline,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onShiftWeek(-1) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("weekly_prev_button")
                    )

                    Text(
                        text = weekInfo.rangeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (weekOffset < 0) {
                        Text(
                            text = "Sonraki ›",
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = TextDecoration.Underline,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onShiftWeek(1) }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                .testTag("weekly_next_button")
                        )
                    } else {
                        Spacer(modifier = Modifier.width(60.dp))
                    }
                }
            }
        }

        // 3 elevated stat cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WeeklyStatBox(
                    value = totalMinutes.toString(),
                    label = "Çalışma dk",
                    modifier = Modifier.weight(1f)
                )
                WeeklyStatBox(
                    value = totalCompletedTasks.toString(),
                    label = "Görev",
                    modifier = Modifier.weight(1f)
                )
                WeeklyStatBox(
                    value = totalExamsThisWeek.toString(),
                    label = "Deneme",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Günlük çalışma 7-day bar chart inside elevated card
        item {
            val chartShape = RoundedCornerShape(22.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, chartShape)
                    .clip(chartShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, chartShape)
                    .padding(18.dp)
            ) {
                Text(
                    text = "Günlük çalışma",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    WEEKDAY_SHORT_LABELS.forEachIndexed { idx, dayLabel ->
                        val mins = minutesByDay.getOrElse(idx) { 0 }
                        val fillRatio = (mins.toFloat() / maxDayMinutes.toFloat()).coerceIn(0f, 1f)

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = mins.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (mins > 0) BlockBlue else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (mins > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(fillRatio.coerceAtLeast(0.08f))
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(BlockBlue)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Süreler kaydedilen kronometre oturumlarından otomatik hesaplanır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WeeklyStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val boxShape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .shadow(8.dp, boxShape)
            .clip(boxShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, boxShape)
            .padding(vertical = 20.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 30.sp,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
