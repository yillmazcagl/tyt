package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.SmartNote
import com.example.data.StudyCatalog
import com.example.notifications.StudyReminderManager
import com.example.ui.StopwatchMode
import com.example.ui.StopwatchUiState
import com.example.ui.components.BranchNeonPalette
import com.example.ui.components.NeonBranchChip
import com.example.ui.components.subtleNeonSpotlight
import com.example.ui.theme.BlockBlue
import com.example.ui.theme.BlockCrimson
import com.example.ui.theme.BlockGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.YilmazInk
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StopwatchDialog(
    state: StopwatchUiState,
    onDismiss: () -> Unit,
    onSelectSubject: (String) -> Unit,
    onSelectMode: (StopwatchMode) -> Unit,
    onToggleRunning: () -> Unit,
    onRecordLap: () -> Unit,
    onReset: () -> Unit,
    onSaveSession: (note: String?) -> Unit,
    onQuickAddMinutes: (subject: String, minutes: Int) -> Unit
) {
    var noteText by remember { mutableStateOf("") }
    val subjects = remember { listOf("Genel", "Matematik", "Türkçe", "Sosyal", "Fen") }
    val normalizedSelectedSubject = remember(state.selectedSubject) {
        when (state.selectedSubject.lowercase()) {
            "tarih", "coğrafya", "cografya", "felsefe", "din", "din kültürü", "sosyal" -> "Sosyal"
            "fizik", "kimya", "biyoloji", "fen" -> "Fen"
            "türkçe", "turkce" -> "Türkçe"
            "matematik", "geometri" -> "Matematik"
            else -> "Genel"
        }
    }
    val selectedSubjectNeon = BranchNeonPalette.forBranchKey(normalizedSelectedSubject)

    val targetMillis = state.mode.targetSeconds * 1000L
    val displayMillis = if (targetMillis > 0L) {
        (targetMillis - state.elapsedMillis).coerceAtLeast(0L)
    } else {
        state.elapsedMillis
    }
    val mainDigits = formatMainTimeDigits(displayMillis)
    val centisecondsDigits = formatCentiseconds(displayMillis)
    val accentColor = when {
        targetMillis > 0L && state.elapsedMillis >= targetMillis -> BlockGreen
        state.running -> selectedSubjectNeon
        else -> selectedSubjectNeon
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kronometre",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = state.mode.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode Switcher Pills: Serbest / 25 dk / 50 dk / 165 dk
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StopwatchMode.entries.forEach { mode ->
                        val active = state.mode == mode
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(if (active) 6.dp else 0.dp, shape)
                                .clip(shape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onSelectMode(mode) }
                                .padding(vertical = 9.dp)
                                .testTag("stopwatch_mode_${mode.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Colorful Neon Subject Chips (Unified Sosyal & Fen + subtle colored spotlight shimmer)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(subjects, key = { it }) { subj ->
                        NeonBranchChip(
                            label = subj,
                            neonColor = BranchNeonPalette.forBranchKey(subj),
                            selected = normalizedSelectedSubject == subj,
                            onClick = { onSelectSubject(subj) },
                            testTag = "stopwatch_subject_$subj"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Clean Minimal Digital Readout with Centiseconds (Salise) & subtle subject neon accent
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .subtleNeonSpotlight(neonColor = selectedSubjectNeon, intensity = 0.85f)
                        .border(1.2.dp, selectedSubjectNeon.copy(alpha = 0.50f), RoundedCornerShape(22.dp))
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.running) BlockGreen
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                        )
                        Text(
                            text = state.selectedSubject.uppercase(Locale("tr", "TR")),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = mainDigits,
                            fontSize = if (mainDigits.length > 5) 40.sp else 52.sp,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = ".$centisecondsDigits",
                            fontSize = if (mainDigits.length > 5) 26.sp else 32.sp,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (targetMillis > 0L) {
                            "Geçen: ${formatMillisWithCentiseconds(state.elapsedMillis)}"
                        } else {
                            if (state.running) "Çalışma sürüyor" else "Hazır"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Primary Controls: Başlat/Duraklat + Tur (Lap) + Sıfırla
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleRunning,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.running) Color(0xFFD97706) else BlockBlue
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(52.dp)
                            .shadow(6.dp, RoundedCornerShape(14.dp))
                            .testTag("stopwatch_start_pause")
                    ) {
                        Icon(
                            imageVector = if (state.running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.running) "Duraklat" else "Başlat",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onRecordLap,
                        enabled = state.elapsedMillis > 0L,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(52.dp)
                            .testTag("stopwatch_lap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = "Tur",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tur", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onReset,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("stopwatch_reset")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Sıfırla")
                    }
                }

                // Recorded Laps with Centiseconds
                if (state.laps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Tur Kayıtları (${state.laps.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        state.laps.take(5).forEach { lap ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tur #${lap.index}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "+${formatMillisWithCentiseconds(lap.splitMillis)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = BlockBlue,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = formatMillisWithCentiseconds(lap.totalMillis),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(300) },
                    label = { Text("Kısa oturum notu (isteğe bağlı)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        onSaveSession(noteText.ifBlank { null })
                        noteText = ""
                    },
                    enabled = state.elapsedSeconds > 0 && !state.saving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BlockGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("stopwatch_save")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Oturumu Haftalık Analize Kaydet", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Hızlı süre ekle (${state.selectedSubject})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(25, 45, 60).forEach { mins ->
                        OutlinedButton(
                            onClick = { onQuickAddMinutes(state.selectedSubject, mins) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+$mins dk")
                        }
                    }
                }
            }
        }
    }
}

private fun formatMainTimeDigits(totalMillis: Long): String {
    val safeSec = (totalMillis.coerceAtLeast(0L) / 1000L).toInt()
    val hours = safeSec / 3600
    val minutes = (safeSec % 3600) / 60
    val seconds = safeSec % 60
    return if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

private fun formatCentiseconds(totalMillis: Long): String {
    val cs = ((totalMillis.coerceAtLeast(0L) % 1000L) / 10L).toInt()
    return String.format(Locale.US, "%02d", cs)
}

private fun formatMillisWithCentiseconds(totalMillis: Long): String {
    return "${formatMainTimeDigits(totalMillis)}.${formatCentiseconds(totalMillis)}"
}

@Composable
fun StudyReminderDialog(
    onDismiss: () -> Unit,
    onRemindersChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var remindersEnabled by remember { mutableStateOf(StudyReminderManager.isEnabled(context)) }
    var statusFeedback by remember { mutableStateOf<String?>(null) }

    val hasNotificationPermission: () -> Boolean = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    var pendingActionAfterGrant by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingActionAfterGrant?.invoke()
            pendingActionAfterGrant = null
        } else {
            remindersEnabled = false
            StudyReminderManager.setRemindersEnabled(context, false)
            onRemindersChanged(false)
            statusFeedback = "Bildirim izni verilmedi. Telefon ayarlarından Yılmaz TYT bildirimlerini açabilirsin."
            pendingActionAfterGrant = null
        }
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (hasNotificationPermission()) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingActionAfterGrant = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BlockBlue.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = BlockBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Çalışma Bildirimleri",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Günlük 4 blok otomatik hatırlatıcı",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                    }
                }

                // Master Toggle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Günlük Hatırlatıcılar",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (remindersEnabled) "Her gün 4 blok saatinde bildirim açık" else "Kapalı · Açmak için dokun",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled) {
                                runWithNotificationPermission {
                                    remindersEnabled = true
                                    StudyReminderManager.setRemindersEnabled(context, true)
                                    onRemindersChanged(true)
                                    statusFeedback = "Günlük 4 blok bildirimi aktif edildi!"
                                }
                            } else {
                                remindersEnabled = false
                                StudyReminderManager.setRemindersEnabled(context, false)
                                onRemindersChanged(false)
                                statusFeedback = "Günlük hatırlatıcılar kapatıldı."
                            }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = BlockBlue),
                        modifier = Modifier.testTag("reminders_toggle_switch")
                    )
                }

                // 4 Block Reminder Times
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyReminderManager.dailySlots.forEach { slot ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = BlockBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = slot.timeLabel,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = BlockBlue,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = slot.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (statusFeedback != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BlockGreen.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = BlockGreen,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        runWithNotificationPermission {
                            val sent = StudyReminderManager.sendTestNotification(context)
                            statusFeedback = if (sent) {
                                "Test bildirimi gönderildi! Bildirim çubuğunu kontrol et."
                            } else {
                                "Bildirim gönderilemedi. Lütfen bildirim iznini kontrol et."
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("send_test_notification_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Şimdi Test Bildirimi Gönder", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AppSettingsDialog(
    isDarkTheme: Boolean,
    remindersEnabled: Boolean,
    onSelectDarkTheme: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
                .testTag("app_settings_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Ayarlar",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Section 1: Theme Switch (Net Siyah / Net Beyaz)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tema (Siyah / Beyaz)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val darkCardShape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(darkCardShape)
                                .background(Color(0xFF000000))
                                .border(
                                    width = if (isDarkTheme) 2.2.dp else 1.dp,
                                    color = if (isDarkTheme) Color.White else Color(0xFF3A3A40),
                                    shape = darkCardShape
                                )
                                .clickable { onSelectDarkTheme(true) }
                                .padding(vertical = 16.dp, horizontal = 12.dp)
                                .testTag("settings_theme_dark"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = "Karanlık Mod",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Karanlık Mod",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Net Siyah",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }

                        val lightCardShape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(lightCardShape)
                                .background(Color(0xFFFFFFFF))
                                .border(
                                    width = if (!isDarkTheme) 2.2.dp else 1.dp,
                                    color = if (!isDarkTheme) Color.Black else Color(0xFFD0D0D8),
                                    shape = lightCardShape
                                )
                                .clickable { onSelectDarkTheme(false) }
                                .padding(vertical = 16.dp, horizontal = 12.dp)
                                .testTag("settings_theme_light"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LightMode,
                                contentDescription = "Gündüz Modu",
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Gündüz Modu",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = "Net Beyaz",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black.copy(alpha = 0.70f)
                            )
                        }
                    }
                }

                // Section 2: Notifications
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Bildirimler",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenNotifications)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_open_notifications"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Çalışma Bildirimleri",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (remindersEnabled) "Açık · Saatleri düzenle" else "Kapalı · Açmak için dokun",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = if (remindersEnabled) "Açık" else "Kapalı",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartNotebookDialog(
    notes: List<SmartNote>,
    onDismiss: () -> Unit,
    onAddNote: (title: String, subject: String, content: String) -> Unit,
    onTogglePin: (SmartNote) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var showComposer by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Matematik") }
    var filterSubject by remember { mutableStateOf("Tümü") }
    var content by remember { mutableStateOf("") }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val notebookSubjects = remember {
        listOf("Genel") + StudyCatalog.subjects
            .filter { it.id != "geometri" }
            .map { it.name }
    }

    val sortedNotes = remember(notes, filterSubject) {
        notes
            .filter { filterSubject == "Tümü" || it.subject == filterSubject }
            .sortedWith(
                compareByDescending<SmartNote> { it.pinned }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Akıllı defter",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Formüller, kritik konular ve yanlış soru notları",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Neon subject strip with exact user colors & subtle colored spotlight shimmer (Geometri removed)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!showComposer) {
                        item(key = "filter_all") {
                            NeonBranchChip(
                                label = "Tümü",
                                neonColor = BranchNeonPalette.Genel,
                                selected = filterSubject == "Tümü",
                                onClick = { filterSubject = "Tümü" },
                                testTag = "smart_note_filter_all"
                            )
                        }
                    }
                    items(notebookSubjects, key = { it }) { s ->
                        val activeSelection = if (showComposer) subject == s else filterSubject == s
                        NeonBranchChip(
                            label = s,
                            neonColor = BranchNeonPalette.forSmartNotebookSubject(s),
                            selected = activeSelection,
                            onClick = {
                                if (showComposer) {
                                    subject = s
                                } else {
                                    filterSubject = s
                                }
                            },
                            testTag = "smart_note_subject_$s"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (showComposer) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(120) },
                        label = { Text("Not başlığı") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it.take(5000) },
                        label = { Text("Not içeriği veya çözüm ipucu") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showComposer = false }) { Text("Vazgeç") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (title.isNotBlank() && content.isNotBlank()) {
                                    onAddNote(title, subject, content)
                                    title = ""
                                    content = ""
                                    showComposer = false
                                }
                            },
                            enabled = title.isNotBlank() && content.isNotBlank(),
                            modifier = Modifier.testTag("save_smart_note_button")
                        ) {
                            Text("Kaydet")
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            if (filterSubject != "Tümü") subject = filterSubject
                            showComposer = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_smart_note_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Yeni Not Ekle")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (sortedNotes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (filterSubject == "Tümü") {
                                "Henüz kayıtlı not yok. Yanlış yaptığın soruları veya formülleri buraya ekle."
                            } else {
                                "$filterSubject için henüz not eklenmedi."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.heightIn(max = 340.dp)
                    ) {
                        items(sortedNotes, key = { it.id }) { note ->
                            val noteNeon = BranchNeonPalette.forSmartNotebookSubject(note.subject)
                            val cardShape = RoundedCornerShape(16.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(4.dp, cardShape)
                                    .clip(cardShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                noteNeon.copy(alpha = if (isDark) 0.16f else 0.10f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    )
                                    .subtleNeonSpotlight(neonColor = noteNeon, intensity = 0.75f)
                                    .border(
                                        width = if (note.pinned) 1.35.dp else 1.dp,
                                        color = noteNeon.copy(alpha = if (note.pinned) 0.85f else 0.42f),
                                        shape = cardShape
                                    )
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = noteNeon.copy(alpha = if (isDark) 0.26f else 0.16f)
                                        ) {
                                            Text(
                                                text = note.subject,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isDark) Color.White else Color(0xFF09090B),
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onTogglePin(note) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.PushPin,
                                                contentDescription = "Sabitle",
                                                tint = if (note.pinned) noteNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteNote(note.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Sil",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddTrialExamDialog(
    initialExamType: String = "Genel",
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        examType: String,
        weakTopics: List<String>,
        trD: Int, trY: Int,
        matD: Int, matY: Int,
        sosD: Int, sosY: Int,
        fenD: Int, fenY: Int
    ) -> Unit
) {
    fun defaultTitleFor(type: String): String = when (type) {
        "Türkçe" -> "Türkçe Denemesi"
        "Matematik" -> "Matematik Denemesi"
        "Sosyal" -> "Sosyal Denemesi"
        "Fen" -> "Fen Denemesi"
        else -> "Genel TYT Deneme"
    }

    var selectedType by remember(initialExamType) {
        mutableStateOf(if (EXAM_FILTER_TABS.contains(initialExamType)) initialExamType else "Genel")
    }
    var title by remember(initialExamType) { mutableStateOf(defaultTitleFor(selectedType)) }
    var userEditedTitle by remember { mutableStateOf(false) }
    var trD by remember { mutableStateOf("") }
    var trY by remember { mutableStateOf("") }
    var matD by remember { mutableStateOf("") }
    var matY by remember { mutableStateOf("") }
    var sosD by remember { mutableStateOf("") }
    var sosY by remember { mutableStateOf("") }
    var fenD by remember { mutableStateOf("") }
    var fenY by remember { mutableStateOf("") }
    val selectedWeakTopics = remember { mutableStateListOf<String>() }
    var validationError by remember { mutableStateOf<String?>(null) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val typeAccent = BranchNeonPalette.forBranchKey(selectedType)
    val availableTopics = remember(selectedType) { topicsForExamType(selectedType) }

    val trDv = if (selectedType == "Genel" || selectedType == "Türkçe") trD.toIntOrNull() ?: 0 else 0
    val trYv = if (selectedType == "Genel" || selectedType == "Türkçe") trY.toIntOrNull() ?: 0 else 0
    val matDv = if (selectedType == "Genel" || selectedType == "Matematik") matD.toIntOrNull() ?: 0 else 0
    val matYv = if (selectedType == "Genel" || selectedType == "Matematik") matY.toIntOrNull() ?: 0 else 0
    val sosDv = if (selectedType == "Genel" || selectedType == "Sosyal") sosD.toIntOrNull() ?: 0 else 0
    val sosYv = if (selectedType == "Genel" || selectedType == "Sosyal") sosY.toIntOrNull() ?: 0 else 0
    val fenDv = if (selectedType == "Genel" || selectedType == "Fen") fenD.toIntOrNull() ?: 0 else 0
    val fenYv = if (selectedType == "Genel" || selectedType == "Fen") fenY.toIntOrNull() ?: 0 else 0
    val previewNet = (trDv - trYv * 0.25) + (matDv - matYv * 0.25) + (sosDv - sosYv * 0.25) + (fenDv - fenYv * 0.25)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Deneme ekle",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Deneme türü",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(EXAM_FILTER_TABS) { type ->
                        NeonBranchChip(
                            label = type,
                            neonColor = BranchNeonPalette.forBranchKey(type),
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                selectedWeakTopics.clear()
                                if (!userEditedTitle) {
                                    title = defaultTitleFor(type)
                                }
                            },
                            testTag = "add_exam_type_$type"
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        userEditedTitle = true
                        title = it.take(100)
                    },
                    label = { Text("Deneme adı (ör. 3D $selectedType #1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedType == "Genel" || selectedType == "Türkçe") {
                    ExamRowInput("Türkçe (40)", trD, { trD = it }, trY, { trY = it })
                }
                if (selectedType == "Genel" || selectedType == "Matematik") {
                    ExamRowInput("Matematik (40)", matD, { matD = it }, matY, { matY = it })
                }
                if (selectedType == "Genel" || selectedType == "Sosyal") {
                    ExamRowInput("Sosyal (20)", sosD, { sosD = it }, sosY, { sosY = it })
                }
                if (selectedType == "Genel" || selectedType == "Fen") {
                    ExamRowInput("Fen (20)", fenD, { fenD = it }, fenY, { fenY = it })
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = typeAccent.copy(alpha = if (isDark) 0.18f else 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.9.dp, typeAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedType == "Genel") "Tahmini Toplam Net" else "$selectedType Neti",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = String.format(Locale.US, "%.2f", previewNet),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = typeAccent
                        )
                    }
                }

                // Weak topics selector right below exam inputs!
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Eksik Konular (İşaretle · ${selectedWeakTopics.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    availableTopics.forEach { topic ->
                        val picked = selectedWeakTopics.contains(topic)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (picked) {
                                        BlockCrimson.copy(alpha = if (isDark) 0.30f else 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = if (picked) 1.15.dp else 0.8.dp,
                                    color = if (picked) BlockCrimson else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (picked) {
                                        selectedWeakTopics.remove(topic)
                                    } else if (selectedWeakTopics.size < 40) {
                                        selectedWeakTopics.add(topic)
                                    }
                                }
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (picked) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Eksik seçildi",
                                    tint = BlockCrimson,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim().ifEmpty { defaultTitleFor(selectedType) }
                    when {
                        trDv + trYv > 40 -> validationError = "Türkçe toplamı 40'ı geçemez."
                        matDv + matYv > 40 -> validationError = "Matematik toplamı 40'ı geçemez."
                        sosDv + sosYv > 20 -> validationError = "Sosyal toplamı 20'yi geçemez."
                        fenDv + fenYv > 20 -> validationError = "Fen toplamı 20'yi geçemez."
                        else -> {
                            validationError = null
                            onSave(
                                cleanTitle,
                                selectedType,
                                selectedWeakTopics.toList(),
                                trDv, trYv,
                                matDv, matYv,
                                sosDv, sosYv,
                                fenDv, fenYv
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("confirm_add_exam_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}

@Composable
private fun ExamRowInput(
    label: String,
    correct: String,
    onCorrectChange: (String) -> Unit,
    wrong: String,
    onWrongChange: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = correct,
                onValueChange = { onCorrectChange(it.filter { c -> c.isDigit() }.take(2)) },
                label = { Text("Doğru") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = wrong,
                onValueChange = { onWrongChange(it.filter { c -> c.isDigit() }.take(2)) },
                label = { Text("Yanlış") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
