package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.StudyBlock
import com.example.data.StudyCatalog
import com.example.ui.components.ReportBottomScrollState
import com.example.ui.formatDotDate
import com.example.ui.formatTurkishLongDate
import com.example.ui.parseIsoToCalendar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.YilmazInk
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ProgramScreen(
    selectedDateKey: String,
    completedTaskIds: Set<String>,
    onShiftDate: (Int) -> Unit,
    onSelectDateKey: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    var dateMenuExpanded by remember { mutableStateOf(false) }

    val quickDateOptions = remember(selectedDateKey) {
        val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (-3..3).map { offset ->
            val cal = parseIsoToCalendar(selectedDateKey)
            cal.add(Calendar.DAY_OF_YEAR, offset)
            iso.format(cal.time)
        }
    }
    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            // Direct Date Switcher (no "Günlük programım" header)
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onShiftDate(-1) },
                        modifier = Modifier.testTag("program_prev_day")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Önceki gün"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { dateMenuExpanded = true }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatDotDate(selectedDateKey),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Tarih seç",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { onShiftDate(1) },
                        modifier = Modifier.testTag("program_next_day")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Sonraki gün"
                        )
                    }
                }

                DropdownMenu(
                    expanded = dateMenuExpanded,
                    onDismissRequest = { dateMenuExpanded = false }
                ) {
                    quickDateOptions.forEach { key ->
                        DropdownMenuItem(
                            text = {
                                Text("${formatDotDate(key)} · ${formatTurkishLongDate(key)}")
                            },
                            onClick = {
                                onSelectDateKey(key)
                                dateMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        items(StudyCatalog.dailyBlocks, key = { it.id }) { block ->
            StudyBlockCard(
                block = block,
                completedTaskIds = completedTaskIds,
                onToggleTask = onToggleTask
            )
        }
    }
}

@Composable
private fun StudyBlockCard(
    block: StudyBlock,
    completedTaskIds: Set<String>,
    onToggleTask: (String) -> Unit
) {
    var showGuidelines by remember { mutableStateOf(false) }
    val headerTextColor = if (block.darkHeaderText) YilmazInk else Color.White
    val doneInBlock = block.tasks.count { completedTaskIds.contains(it.id) }
    val blockShape = RoundedCornerShape(20.dp)
    val neonAccent = block.headerColor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = blockShape,
                ambientColor = neonAccent.copy(alpha = 0.45f),
                spotColor = neonAccent.copy(alpha = 0.55f)
            )
            .clip(blockShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.15.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        neonAccent.copy(alpha = 0.85f),
                        neonAccent.copy(alpha = 0.32f),
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ),
                shape = blockShape
            )
    ) {
        // Colored Block Header with subtle luminous neon glow & inner accent hairline
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            neonAccent,
                            neonAccent.copy(alpha = 0.88f)
                        )
                    )
                )
                .drawBehind {
                    // Subtle luminous top neon sheen + bottom hairline
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.52f),
                                Color.Transparent
                            )
                        ),
                        start = Offset(24.dp.toPx(), 2.dp.toPx()),
                        end = Offset(size.width - 24.dp.toPx(), 2.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                neonAccent.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.45f),
                                neonAccent.copy(alpha = 0.25f)
                            )
                        ),
                        start = Offset(0f, size.height - 1.dp.toPx()),
                        end = Offset(size.width, size.height - 1.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx()
                    )
                }
                .clickable { showGuidelines = !showGuidelines }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = headerTextColor
                )
                Text(
                    text = block.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = headerTextColor.copy(alpha = 0.88f)
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = headerTextColor.copy(alpha = 0.16f),
                modifier = Modifier.border(
                    width = 0.8.dp,
                    color = headerTextColor.copy(alpha = 0.30f),
                    shape = RoundedCornerShape(10.dp)
                )
            ) {
                Text(
                    text = "$doneInBlock/${block.tasks.size}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = headerTextColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            block.tasks.forEach { task ->
                val checked = completedTaskIds.contains(task.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleTask(task.id) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("plan_task_${task.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (checked) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .border(
                                width = 1.6.dp,
                                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (checked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Tamamlandı",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = task.timeRange,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(96.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = task.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = showGuidelines) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Bu blokta ne yapılacak?",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    block.guidelines.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
