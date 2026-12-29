package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.CampTrackGroup
import com.example.data.CampVideoItem
import com.example.data.StudyCatalog
import com.example.data.TeacherCampCategory
import com.example.data.TeacherProfile
import com.example.data.YouTubeCatalogService
import com.example.ui.components.CompactBackIconButton
import com.example.ui.components.ReportBottomScrollState

@Composable
fun TeacherCampCategoriesScreen(
    teacher: TeacherProfile,
    onSelectCategory: (TeacherCampCategory) -> Unit,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val categories = remember(teacher.id) {
        StudyCatalog.campCategoriesForTeacher(teacher)
    }
    val categoryRows = remember(categories) { categories.chunked(2) }
    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("teacher_categories_screen")
    ) {
        // Header with Back button
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompactBackIconButton(
                    onClick = onBack,
                    testTag = "teacher_categories_back_button"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = teacher.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${teacher.subjectName} · Kamp Seçimi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Clean Unobstructed Teacher Portrait Banner (no text overlay on face)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .shadow(14.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = teacher.imageRes),
                    contentDescription = teacher.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        item {
            Text(
                text = when (teacher.trackGroup) {
                    CampTrackGroup.MATEMATIK -> "Kamp Bölümleri"
                    CampTrackGroup.TURKCE -> "Dil Bilgisi ve Paragraf"
                    CampTrackGroup.FEN_SOSYAL -> "Kamp Bölümleri"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Clean, lighter, teacher-free category boxes with ONLY the category title (no topic list underneath)
        items(categoryRows) { rowItems ->
            if (rowItems.size == 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { category ->
                        CleanLightCategoryBox(
                            category = category,
                            isWideFullRow = false,
                            onClick = { onSelectCategory(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                val category = rowItems.first()
                CleanLightCategoryBox(
                    category = category,
                    isWideFullRow = true,
                    onClick = { onSelectCategory(category) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Clean, lighter-toned camp category box (no teacher photo, ONLY the category title).
 */
@Composable
private fun CleanLightCategoryBox(
    category: TeacherCampCategory,
    isWideFullRow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val cardHeight = if (isWideFullRow) 104.dp else 118.dp
    val isDarkBg = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val boxBrush = if (isDarkBg) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF1E232F), Color(0xFF2B3242))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFF3F5F9), Color(0xFFE7ECF4))
        )
    }
    val borderColor = if (isDarkBg) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.14f)
    val titleColor = if (isDarkBg) Color.White else Color.Black
    val iconCircleBg = if (isDarkBg) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "category_card_scale_${category.id}"
    )

    Row(
        modifier = modifier
            .height(cardHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(8.dp, shape)
            .clip(shape)
            .background(boxBrush)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("camp_category_box_${category.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = category.title,
            style = if (isWideFullRow) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            fontSize = if (isWideFullRow) 20.sp else 17.sp,
            color = titleColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Aç",
                tint = titleColor,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun CampVideoListScreen(
    teacher: TeacherProfile,
    category: TeacherCampCategory,
    onBack: () -> Unit,
    onAtBottomChanged: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var videos by remember(teacher.id, category.id) { mutableStateOf<List<CampVideoItem>>(emptyList()) }
    var isLoading by remember(teacher.id, category.id) { mutableStateOf(true) }

    LaunchedEffect(teacher.id, category.id) {
        isLoading = true
        val fetched = YouTubeCatalogService.fetchCampVideos(
            teacher = teacher,
            category = category,
            forceRefresh = false
        )
        videos = fetched
        isLoading = false
    }

    fun openVideoDirectlyInYouTube(video: CampVideoItem) {
        val videoId = video.youtubeVideoId?.trim().orEmpty()
        if (videoId.isNotEmpty()) {
            // 1) Open directly inside YouTube app on the exact video in landscape fullscreen
            val appDeepLink = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$videoId")).apply {
                setPackage("com.google.android.youtube")
                putExtra("force_fullscreen", true)
                putExtra("autoplay", true)
                putExtra("finish_on_ended", true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val openedInApp = runCatching {
                context.startActivity(appDeepLink)
            }.isSuccess
            if (openedInApp) return

            // 2) Short youtu.be link targeted to YouTube app with fullscreen request
            val shortLinkApp = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtu.be/$videoId")).apply {
                setPackage("com.google.android.youtube")
                putExtra("force_fullscreen", true)
                putExtra("autoplay", true)
                putExtra("finish_on_ended", true)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val openedShort = runCatching {
                context.startActivity(shortLinkApp)
            }.isSuccess
            if (openedShort) return

            // 3) Universal fallback
            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId")).apply {
                        putExtra("force_fullscreen", true)
                        putExtra("autoplay", true)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
            return
        }

        val fallbackUrl = when {
            !video.playlistId.isNullOrBlank() ->
                "https://www.youtube.com/playlist?list=${video.playlistId}"
            else ->
                "https://www.youtube.com/results?search_query=${Uri.encode(video.searchQuery)}"
        }
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    val videoRows = remember(videos) { videos.chunked(2) }
    val listState = rememberLazyListState()
    ReportBottomScrollState(listState = listState, onAtBottomChanged = onAtBottomChanged)

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("camp_video_list_screen")
    ) {
        // Clean Header (Back button + Title ONLY, no refresh button on the right)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompactBackIconButton(
                    onClick = onBack,
                    testTag = "camp_videos_back_button"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLoading && videos.isEmpty()) {
                            teacher.name
                        } else {
                            "${teacher.name} · ${videos.size} video"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (isLoading && videos.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "YouTube kamp videoları yükleniyor...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2-Column Side-by-Side Real YouTube Thumbnail Video Grid
        items(videoRows) { rowVideos ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowVideos.forEach { video ->
                    CompactYouTubeCoverCard(
                        teacher = teacher,
                        video = video,
                        onClick = { openVideoDirectlyInYouTube(video) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowVideos.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CompactYouTubeCoverCard(
    teacher: TeacherProfile,
    video: CampVideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "video_card_scale_${video.id}"
    )

    val youtubeThumbUrl = video.thumbnailUrl
        ?: video.youtubeVideoId?.takeIf { it.isNotBlank() }?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(8.dp, shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("camp_video_card_${video.id}")
    ) {
        // 16:9 Official YouTube Cover Thumbnail in original natural colors
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            if (!youtubeThumbUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(youtubeThumbUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(id = teacher.imageRes),
                    error = painterResource(id = teacher.imageRes),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = teacher.imageRes),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Center Play Pill
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
                    .border(1.2.dp, Color.White.copy(alpha = 0.90f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "YouTube'da Aç",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Bottom-right duration badge
            if (video.durationLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color.Black.copy(alpha = 0.84f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = video.durationLabel,
                        fontSize = 10.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Clean Topic Title Only (+ sequential number if topic has multiple videos)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
