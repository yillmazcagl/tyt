package com.example.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamResourceCard
import com.example.data.PastExamYearItem
import com.example.data.StudyCatalog
import com.example.ui.components.CompactBackIconButton
import com.example.ui.components.MebMetallicCard
import com.example.ui.components.OsymMetallicCard
import com.example.ui.components.ReportBottomScrollState

// Pure App Black Palette for ÖSYM / KPSS / MEB (matches app dark canvas)
private val OsymObsidianTop = Color(0xFF000000)
private val OsymObsidianMid = Color(0xFF000000)
private val OsymObsidianBottom = Color(0xFF030305)
private val OsymAccent = Color(0xFF60A5FA)
private val OsymHeading = Color(0xFFFFFFFF)
private val OsymSubtitle = Color(0xFFA1A1AA)
private val OsymBorder = Color(0xFF23252C)

@Composable
fun OsymScreen(
    onStartExamTimer: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    var selectedResource by remember { mutableStateOf<ExamResourceCard?>(null) }

    val activeResource = selectedResource
    if (activeResource != null) {
        PastFiveYearsArchiveScreen(
            resource = activeResource,
            onStartExamTimer = onStartExamTimer,
            onBack = { selectedResource = null },
            onAtBottomChanged = onAtBottomChanged
        )
        return
    }

    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(OsymObsidianTop, OsymObsidianMid, OsymObsidianBottom)
                )
            )
            .testTag("osym_obsidian_screen")
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Column {
                    Text(
                        text = "ÖSYM",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OsymHeading
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Son 5 yılın (2025–2021) çıkmış sınav PDF'leri ve denemeleri",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OsymSubtitle
                    )
                }
            }

            // 2x2 Dark Obsidian Metallic ÖSYM Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudyCatalog.osymResources.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { card ->
                                OsymMetallicCard(
                                    resource = card,
                                    onClick = { selectedResource = card },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Column {
                    Text(
                        text = "MEB kaynakları",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OsymHeading
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "MEB denemeleri, tarama testleri ve resmi PDF kaynakları",
                        style = MaterialTheme.typography.bodySmall,
                        color = OsymSubtitle
                    )
                }
            }

            // 2x2 Dark Obsidian Metallic MEB Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudyCatalog.mebResources.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { card ->
                                MebMetallicCard(
                                    resource = card,
                                    onClick = { selectedResource = card },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PastFiveYearsArchiveScreen(
    resource: ExamResourceCard,
    onStartExamTimer: () -> Unit,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val pastYears = remember(resource.id) {
        StudyCatalog.pastFiveYearsForResource(resource)
    }
    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(OsymObsidianTop, OsymObsidianMid, OsymObsidianBottom)
                )
            )
            .testTag("osym_five_years_screen_${resource.id}")
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Top bar with Back button
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompactBackIconButton(
                        onClick = onBack,
                        testTag = "osym_archive_back_button",
                        darkSurface = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = resource.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = OsymHeading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Son 5 Yılın Denemeleri (2025 – 2021)",
                            style = MaterialTheme.typography.bodySmall,
                            color = OsymAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Dark metallic summary banner
            item {
                val bannerShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, bannerShape, ambientColor = Color.Black, spotColor = Color.Black)
                        .clip(bannerShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF08090C), Color(0xFF101116))
                            )
                        )
                        .border(1.dp, OsymBorder, bannerShape)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = resource.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OsymHeading
                        )
                        Text(
                            text = "PDF İndir butonuna dokunarak kitapçığı telefonunun İndirilenler klasörüne kaydedebilirsin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OsymSubtitle
                        )
                    }
                }
            }

            // 5 Yearly Exam Cards (2025 -> 2021)
            items(pastYears, key = { it.id }) { examYear ->
                ObsidianPastExamYearCard(
                    exam = examYear,
                    onDownloadPdf = { downloadOrOpenExamPdf(context, examYear) },
                    onOpenOfficial = { openUrlInBrowser(context, examYear.pdfUrl ?: examYear.officialUrl) },
                    onStartExamTimer = onStartExamTimer
                )
            }
        }
    }
}

@Composable
private fun ObsidianPastExamYearCard(
    exam: PastExamYearItem,
    onDownloadPdf: () -> Unit,
    onOpenOfficial: () -> Unit,
    onStartExamTimer: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val hasDirectPdf = !exam.pdfUrl.isNullOrBlank()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF07080A),
                        Color(0xFF0D0E12),
                        Color(0xFF13151B)
                    )
                )
            )
            .border(1.1.dp, OsymBorder, shape)
            .clickable(onClick = onDownloadPdf)
            .padding(16.dp)
            .testTag("past_exam_card_${exam.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = exam.yearLabel,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exam.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OsymHeading
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = exam.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OsymSubtitle
                )
            }

            IconButton(
                onClick = onOpenOfficial
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Tarayıcıda Aç",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.08f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = OsymAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = exam.metaBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = OsymHeading,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onDownloadPdf,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("download_pdf_${exam.id}")
            ) {
                Icon(
                    imageVector = if (hasDirectPdf) Icons.Rounded.Download else Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasDirectPdf) "PDF İndir" else "PDF Arşivi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onStartExamTimer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.35f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("timer_exam_${exam.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Süre Tut (165)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun downloadOrOpenExamPdf(context: Context, exam: PastExamYearItem) {
    val directPdf = exam.pdfUrl
    if (!directPdf.isNullOrBlank()) {
        val started = runCatching {
            val fileName = exam.pdfFileName ?: "${exam.id}.pdf"
            val request = DownloadManager.Request(Uri.parse(directPdf))
                .setTitle(exam.title)
                .setDescription("ÖSYM Resmi Soru Kitapçığı (PDF)")
                .setMimeType("application/pdf")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            true
        }.getOrDefault(false)

        if (started) {
            Toast.makeText(
                context,
                "${exam.yearLabel} PDF indiriliyor (İndirilenler klasörü)...",
                Toast.LENGTH_LONG
            ).show()
            return
        }
    }
    openUrlInBrowser(context, directPdf ?: exam.officialUrl)
}

private fun openUrlInBrowser(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
