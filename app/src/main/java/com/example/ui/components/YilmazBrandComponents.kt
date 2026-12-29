package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExamResourceCard
import com.example.data.SubjectArtwork
import com.example.ui.theme.BlockCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object BranchNeonPalette {
    val Matematik = Color(0xFF2563EB)   // Lacivert / Royal Navy Neon
    val MatematikDeep = Color(0xFF1E3A8A)
    val Turkce = Color(0xFFA855F7)      // Mor Neon
    val Sosyal = Color(0xFFFACC15)      // Sarı Neon
    val Fen = Color(0xFF38BDF8)         // Mavi / Cyan Neon
    val Genel = Color(0xFF94A3B8)       // Metalik Gümüş

    // Akıllı Defter custom per-subject neon colors
    val NoteTurkce = Color(0xFFEF4444)      // Kırmızı
    val NoteMatematik = Color(0xFFA855F7)   // Mor
    val NoteFizik = Color(0xFFEC4899)       // Pembe
    val NoteKimya = Color(0xFFFACC15)       // Sarı
    val NoteBiyoloji = Color(0xFF38BDF8)    // Mavi
    val NoteTarih = Color(0xFFC2783C)       // Kahverengi
    val NoteCografya = Color(0xFF0EA5E9)    // Mavi
    val NoteFelsefe = Color(0xFFF43F5E)     // Kırmızı
    val NoteDin = Color(0xFF22C55E)         // Yeşil

    fun forBranchKey(key: String): Color = when (key.lowercase()) {
        "mat", "matematik", "geometri" -> Matematik
        "turkce", "türkçe", "tr" -> Turkce
        "sosyal", "sos", "tarih", "cografya", "coğrafya", "felsefe", "din" -> Sosyal
        "fen", "fizik", "kimya", "biyoloji" -> Fen
        else -> Genel
    }

    fun forSmartNotebookSubject(name: String): Color {
        val lower = name.lowercase()
        return when {
            lower.contains("türkçe") || lower.contains("turkce") -> NoteTurkce
            lower.contains("mat") -> NoteMatematik
            lower.contains("fizik") -> NoteFizik
            lower.contains("kimya") -> NoteKimya
            lower.contains("biyoloji") -> NoteBiyoloji
            lower.contains("tarih") -> NoteTarih
            lower.contains("coğrafya") || lower.contains("cografya") -> NoteCografya
            lower.contains("felsefe") -> NoteFelsefe
            lower.contains("din") -> NoteDin
            else -> Genel
        }
    }

    fun forNavTab(tab: MainTab): Color = when (tab) {
        MainTab.DERSLER -> Color(0xFFA855F7)   // Mor (Ana imza rengi)
        MainTab.PROGRAM -> Color(0xFFEC4899)   // Neon Pembe-Mor
        MainTab.ANALIZ -> Color(0xFF8B5CF6)    // Elektrik İndigo-Mor
        MainTab.OSYM -> Color(0xFFF59E0B)      // Altın Amber
        MainTab.HAFTALIK -> Color(0xFF10B981)  // Zümrüt Yeşil
    }
}

/**
 * Adds a silky, ultra-subtle sweeping colored spotlight glow ("hafif renkli ışıldak")
 * behind subject chips and exam cards.
 */
@Composable
fun Modifier.subtleNeonSpotlight(
    neonColor: Color,
    intensity: Float = 1f
): Modifier {
    val infinite = rememberInfiniteTransition(label = "neon_spotlight_transition")
    val sweepX by infinite.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_spotlight_x"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_spotlight_pulse"
    )
    return this.drawBehind {
        val cx = size.width * sweepX
        val cy = size.height * 0.42f
        val radius = maxOf(size.width, size.height) * 0.62f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    neonColor.copy(alpha = (0.16f * intensity * pulse).coerceIn(0f, 0.36f)),
                    neonColor.copy(alpha = (0.05f * intensity * pulse).coerceIn(0f, 0.16f)),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius
            ),
            radius = radius,
            center = Offset(cx, cy)
        )
    }
}

/**
 * Refined, compact back button: keeps full 48.dp touch target for accessibility
 * while displaying a sleek 36.dp circle and 18.dp arrow icon.
 */
@Composable
fun CompactBackIconButton(
    onClick: () -> Unit,
    testTag: String,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val circleBg = if (darkSurface) Color(0xFF101116) else MaterialTheme.colorScheme.surface
    val borderColor = if (darkSurface) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outlineVariant
    val iconTint = if (darkSurface) Color.White else MaterialTheme.colorScheme.onSurface

    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .shadow(4.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(CircleShape)
                .background(circleBg)
                .border(1.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Geri",
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Sleek branch filter pill with subtle aesthetic inner neon hairline & ambient glow.
 */
@Composable
fun NeonBranchChip(
    label: String,
    neonColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val chipShape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "neon_chip_scale_$label"
    )
    val infinite = rememberInfiniteTransition(label = "chip_spotlight_$label")
    val spotX by infinite.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.84f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chip_spot_x_$label"
    )
    val spotPulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chip_spot_pulse_$label"
    )
    val baseBg = when {
        selected && isDark -> neonColor.copy(alpha = 0.20f)
        selected && !isDark -> neonColor.copy(alpha = 0.14f)
        isDark -> Color(0xFF0A0B0F)
        else -> Color(0xFFF8FAFC)
    }
    val textColor = when {
        selected && isDark -> Color.White
        selected && !isDark -> Color(0xFF09090B)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val outerBorderAlpha = if (selected) 0.88f else if (isDark) 0.36f else 0.44f
    val innerGlowAlpha = if (selected) 0.76f else if (isDark) 0.36f else 0.40f

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(chipShape)
            .background(baseBg)
            .drawBehind {
                // Silky subtle moving colored spotlight ("hafif renkli ışıldak") behind label
                val lightCenter = Offset(size.width * spotX, size.height * 0.48f)
                val lightRadius = size.width * 0.68f
                val peakAlpha = (if (selected) 0.30f else 0.14f) * spotPulse
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            neonColor.copy(alpha = peakAlpha.coerceIn(0f, 0.40f)),
                            neonColor.copy(alpha = (peakAlpha * 0.32f).coerceIn(0f, 0.18f)),
                            Color.Transparent
                        ),
                        center = lightCenter,
                        radius = lightRadius
                    ),
                    radius = lightRadius,
                    center = lightCenter
                )
                // Crisp outer border
                val corner = 16.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            neonColor.copy(alpha = outerBorderAlpha),
                            neonColor.copy(alpha = outerBorderAlpha * 0.45f),
                            neonColor.copy(alpha = outerBorderAlpha)
                        )
                    ),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = if (selected) 1.35.dp.toPx() else 0.9.dp.toPx())
                )
                // Aesthetic subtle inner neon hairline inset inside the chip
                val inset = 3.dp.toPx()
                val innerCorner = 13.dp.toPx()
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            neonColor.copy(alpha = innerGlowAlpha),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f),
                    cornerRadius = CornerRadius(innerCorner, innerCorner),
                    style = Stroke(width = 0.85.dp.toPx())
                )
                // Subtle bottom luminous neon accent line
                val lineInset = 12.dp.toPx()
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            neonColor.copy(alpha = if (selected) 0.95f else 0.52f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(lineInset, size.height - 2.2.dp.toPx()),
                    end = Offset(size.width - lineInset, size.height - 2.2.dp.toPx()),
                    strokeWidth = if (selected) 1.7.dp.toPx() else 1.1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = textColor
        )
    }
}

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DERSLER("Dersler", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_dersler"),
    PROGRAM("Program", Icons.Rounded.CalendarToday, Icons.Outlined.CalendarToday, "nav_program"),
    ANALIZ("Analiz", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_analiz"),
    OSYM("ÖSYM", Icons.Rounded.AccountBalance, Icons.Outlined.AccountBalance, "nav_osym"),
    HAFTALIK("Haftalık", Icons.Rounded.Leaderboard, Icons.Outlined.Leaderboard, "nav_haftalik");

    companion object {
        val bottomTabs: List<MainTab> = entries.toList()
    }
}

@Composable
fun ReportBottomScrollState(
    listState: LazyListState,
    onAtBottomChanged: (Boolean) -> Unit
) {
    val isAtBottom by remember(listState) {
        derivedStateOf {
            listState.layoutInfo.totalItemsCount == 0 || !listState.canScrollForward
        }
    }
    LaunchedEffect(listState, isAtBottom) {
        onAtBottomChanged(isAtBottom)
    }
}

@Composable
fun ReportBottomGridScrollState(
    gridState: LazyGridState,
    onAtBottomChanged: (Boolean) -> Unit
) {
    val isAtBottom by remember(gridState) {
        derivedStateOf {
            gridState.layoutInfo.totalItemsCount == 0 || !gridState.canScrollForward
        }
    }
    LaunchedEffect(gridState, isAtBottom) {
        onAtBottomChanged(isAtBottom)
    }
}

@Composable
fun YilmazTopBar(
    onOpenMenu: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.onBackground
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .statusBarsPadding()
            .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onOpenMenu,
            modifier = Modifier.testTag("top_menu_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = "Menü",
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

/**
 * Ultra-polished transparent floating icon-only bottom navigation bar:
 * - Compact unselected icons (0.80f) pop expressively larger (1.34f) on tap with spring physics
 * - Dynamic per-icon neon color (Mor on Dersler, shifting smoothly per icon)
 * - Soft breathing ambient halo + expanding color-matched luminous capsule indicator
 */
@Composable
fun YilmazBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    forceLightIcons: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = forceLightIcons || MaterialTheme.colorScheme.background.luminance() < 0.5f
    val inactiveColor = if (forceLightIcons) {
        Color.White.copy(alpha = 0.42f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.56f)
    }
    val navPulseTransition = rememberInfiniteTransition(label = "bottom_nav_aura_pulse")
    val auraPulse by navPulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bottom_nav_aura_scale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        MainTab.bottomTabs.forEach { tab ->
            val selected = tab == selectedTab
            val tabNeon = BranchNeonPalette.forNavTab(tab)
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            // Dramatic small-to-large pop: compact 0.80f unselected -> bold 1.34f selected!
            val iconScale by animateFloatAsState(
                targetValue = when {
                    isPressed -> 0.72f
                    selected -> 1.34f
                    else -> 0.80f
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "bottom_icon_scale_${tab.name}"
            )
            val iconLiftPx by animateFloatAsState(
                targetValue = if (selected) -10f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "bottom_icon_lift_${tab.name}"
            )
            val glowAlpha by animateFloatAsState(
                targetValue = if (selected) 0.38f else 0f,
                animationSpec = tween(280),
                label = "bottom_icon_glow_${tab.name}"
            )
            val indicatorWidth by animateDpAsState(
                targetValue = if (selected) 24.dp else 0.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "bottom_indicator_width_${tab.name}"
            )
            val activeIconTarget = if (isDark) Color.White else tabNeon
            val iconTint by animateColorAsState(
                targetValue = if (selected) activeIconTarget else inactiveColor,
                animationSpec = tween(240),
                label = "bottom_icon_tint_${tab.name}"
            )
            val barColor by animateColorAsState(
                targetValue = tabNeon,
                animationSpec = tween(280),
                label = "bottom_bar_color_${tab.name}"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelectTab(tab) }
                    )
                    .testTag(tab.testTag),
                contentAlignment = Alignment.Center
            ) {
                if (glowAlpha > 0.01f) {
                    Canvas(modifier = Modifier.size(48.dp)) {
                        val r = size.minDimension * 0.56f * auraPulse
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    barColor.copy(alpha = glowAlpha),
                                    barColor.copy(alpha = glowAlpha * 0.32f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height * 0.44f),
                                radius = r
                            ),
                            radius = r,
                            center = Offset(size.width / 2f, size.height * 0.44f)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                                translationY = iconLiftPx
                            }
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .height(3.5.dp)
                            .width(indicatorWidth)
                            .shadow(
                                elevation = if (selected) 8.dp else 0.dp,
                                shape = RoundedCornerShape(50),
                                ambientColor = barColor,
                                spotColor = barColor
                            )
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        barColor.copy(alpha = 0.72f),
                                        if (isDark) Color.White.copy(alpha = 0.92f) else barColor,
                                        barColor.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun YilmazNavRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = Color.Transparent
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        MainTab.bottomTabs.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = Color.Transparent,
                    selectedIconColor = MaterialTheme.colorScheme.onBackground,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                alwaysShowLabel = false,
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}

@Composable
fun SubjectCanvasArtwork(
    artwork: SubjectArtwork,
    modifier: Modifier = Modifier
) {
    val strokePrimary = MaterialTheme.colorScheme.onSurface
    val accentRed = BlockCrimson

    Canvas(modifier = modifier.size(56.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val thin = 2.dp.toPx()

        when (artwork) {
            SubjectArtwork.MATH -> {
                drawLine(strokePrimary, Offset(cx, h * 0.1f), Offset(cx, h * 0.9f), strokeWidth = thin)
                drawLine(strokePrimary, Offset(w * 0.1f, cy), Offset(w * 0.9f, cy), strokeWidth = thin)
                val path = Path().apply {
                    moveTo(w * 0.16f, h * 0.82f)
                    cubicTo(w * 0.36f, h * 0.25f, w * 0.62f, h * 0.22f, w * 0.86f, h * 0.72f)
                }
                drawPath(path, accentRed, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
            }

            SubjectArtwork.TURKISH -> {
                val book = Path().apply {
                    moveTo(w * 0.14f, h * 0.42f)
                    lineTo(cx, h * 0.50f)
                    lineTo(w * 0.86f, h * 0.42f)
                    lineTo(w * 0.86f, h * 0.80f)
                    lineTo(cx, h * 0.88f)
                    lineTo(w * 0.14f, h * 0.80f)
                    close()
                }
                drawPath(book, strokePrimary, style = Stroke(width = thin))
                drawLine(strokePrimary, Offset(cx, h * 0.50f), Offset(cx, h * 0.88f), strokeWidth = thin)
                val feather = Path().apply {
                    moveTo(cx, h * 0.48f)
                    quadraticTo(w * 0.65f, h * 0.14f, w * 0.80f, h * 0.12f)
                    quadraticTo(w * 0.78f, h * 0.36f, cx, h * 0.48f)
                }
                drawPath(feather, accentRed, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            }

            SubjectArtwork.PHYSICS -> {
                val ovalW = w * 0.82f
                val ovalH = h * 0.34f
                listOf(0f, 60f, 120f).forEach { angle ->
                    rotate(angle, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = strokePrimary,
                            topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
                            size = Size(ovalW, ovalH),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                }
                drawCircle(accentRed, radius = 4.2.dp.toPx(), center = Offset(cx, cy))
                drawCircle(accentRed, radius = 2.4.dp.toPx(), center = Offset(w * 0.82f, cy))
                drawCircle(accentRed, radius = 2.4.dp.toPx(), center = Offset(w * 0.28f, h * 0.24f))
            }

            SubjectArtwork.CHEMISTRY -> {
                val r = w * 0.27f
                val hex = Path()
                val pts = (0 until 6).map { i ->
                    val rad = (i * 60.0 - 30.0) * PI / 180.0
                    Offset(cx + (r * cos(rad)).toFloat(), cy + (r * sin(rad)).toFloat())
                }
                pts.forEachIndexed { idx, pt ->
                    if (idx == 0) hex.moveTo(pt.x, pt.y) else hex.lineTo(pt.x, pt.y)
                    val outer = Offset(
                        cx + (r * 1.48f * cos((idx * 60.0 - 30.0) * PI / 180.0)).toFloat(),
                        cy + (r * 1.48f * sin((idx * 60.0 - 30.0) * PI / 180.0)).toFloat()
                    )
                    drawLine(strokePrimary, pt, outer, strokeWidth = 1.6.dp.toPx())
                    drawCircle(accentRed, radius = 2.4.dp.toPx(), center = outer)
                }
                hex.close()
                drawPath(hex, strokePrimary, style = Stroke(width = thin))
                pts.forEach { drawCircle(accentRed, radius = 3.dp.toPx(), center = it) }
            }

            SubjectArtwork.BIOLOGY -> {
                val p1 = Path()
                val p2 = Path()
                val steps = 20
                for (i in 0..steps) {
                    val t = i / steps.toFloat()
                    val y = h * (0.14f + t * 0.72f)
                    val dx = sin(t * 2f * PI.toFloat()) * w * 0.24f
                    if (i == 0) {
                        p1.moveTo(cx + dx, y)
                        p2.moveTo(cx - dx, y)
                    } else {
                        p1.lineTo(cx + dx, y)
                        p2.lineTo(cx - dx, y)
                    }
                    if (i % 4 == 2) {
                        drawLine(accentRed, Offset(cx - dx, y), Offset(cx + dx, y), strokeWidth = 2.dp.toPx())
                    }
                }
                drawPath(p1, strokePrimary, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
                drawPath(p2, strokePrimary, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            }

            SubjectArtwork.GEOMETRY -> {
                val tri = Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.82f)
                    lineTo(w * 0.16f, h * 0.82f)
                    close()
                }
                drawPath(tri, strokePrimary, style = Stroke(width = thin))
                drawArc(
                    color = accentRed,
                    startAngle = 225f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(cx - 12.dp.toPx(), h * 0.14f - 6.dp.toPx()),
                    size = Size(24.dp.toPx(), 24.dp.toPx()),
                    style = Stroke(width = 2.2.dp.toPx())
                )
            }

            SubjectArtwork.HISTORY -> {
                drawRoundRect(
                    color = strokePrimary,
                    topLeft = Offset(w * 0.22f, h * 0.18f),
                    size = Size(w * 0.56f, h * 0.64f),
                    style = Stroke(width = thin)
                )
                drawLine(strokePrimary, Offset(w * 0.32f, h * 0.36f), Offset(w * 0.68f, h * 0.36f), strokeWidth = 1.6.dp.toPx())
                drawLine(strokePrimary, Offset(w * 0.32f, h * 0.50f), Offset(w * 0.68f, h * 0.50f), strokeWidth = 1.6.dp.toPx())
                drawCircle(accentRed, radius = 6.dp.toPx(), center = Offset(w * 0.62f, h * 0.68f))
            }

            SubjectArtwork.GEOGRAPHY -> {
                drawCircle(strokePrimary, radius = w * 0.34f, center = Offset(cx, cy), style = Stroke(width = thin))
                drawOval(
                    color = strokePrimary,
                    topLeft = Offset(cx - w * 0.17f, cy - w * 0.34f),
                    size = Size(w * 0.34f, w * 0.68f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawLine(accentRed, Offset(cx - w * 0.34f, cy), Offset(cx + w * 0.34f, cy), strokeWidth = 2.dp.toPx())
            }

            SubjectArtwork.PHILOSOPHY -> {
                drawLine(strokePrimary, Offset(w * 0.24f, h * 0.26f), Offset(w * 0.76f, h * 0.26f), strokeWidth = 2.2.dp.toPx())
                drawLine(strokePrimary, Offset(w * 0.24f, h * 0.82f), Offset(w * 0.76f, h * 0.82f), strokeWidth = 2.2.dp.toPx())
                listOf(0.36f, 0.50f, 0.64f).forEach { f ->
                    drawLine(strokePrimary, Offset(w * f, h * 0.26f), Offset(w * f, h * 0.82f), strokeWidth = 1.8.dp.toPx())
                }
                drawCircle(accentRed, radius = 4.5.dp.toPx(), center = Offset(cx, h * 0.14f))
            }

            SubjectArtwork.RELIGION -> {
                drawArc(
                    color = strokePrimary,
                    startAngle = 40f,
                    sweepAngle = 280f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.28f, cy - w * 0.28f),
                    size = Size(w * 0.56f, w * 0.56f),
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(accentRed, radius = 4.dp.toPx(), center = Offset(cx + w * 0.20f, cy))
            }
        }
    }
}

/**
 * Sleek dark obsidian metallic ÖSYM card (never white).
 */
@Composable
fun OsymMetallicCard(
    resource: ExamResourceCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val metallicBlue = Color(0xFF60A5FA)
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .shadow(12.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF060709),
                        Color(0xFF0C0D11),
                        Color(0xFF13151C)
                    )
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        metallicBlue.copy(alpha = 0.36f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("osym_card_${resource.id}")
            .padding(14.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        metallicBlue.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.24f, size.height * 0.52f),
                    radius = size.height * 0.85f
                ),
                center = Offset(size.width * 0.24f, size.height * 0.52f),
                radius = size.height * 0.85f
            )
            val radius = size.height * 0.35f
            val center = Offset(size.width * 0.24f, size.height * 0.54f)
            drawArc(
                color = metallicBlue.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 245f,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f)
            )
            drawArc(
                color = Color.White.copy(alpha = 0.85f),
                startAngle = 0f,
                sweepAngle = 245f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 2.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "ÖSYM",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.68f),
                letterSpacing = 0.8.sp
            )
            Text(
                text = resource.shortCode,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = "5 Yıl · PDF",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Sleek dark obsidian metallic MEB card (never white).
 */
@Composable
fun MebMetallicCard(
    resource: ExamResourceCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val metallicBlue = Color(0xFF60A5FA)
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.06f)
            .shadow(12.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF060709),
                        Color(0xFF0C0D11),
                        Color(0xFF13151C)
                    )
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        metallicBlue.copy(alpha = 0.34f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("meb_card_${resource.id}")
            .padding(14.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        metallicBlue.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.minDimension * 0.68f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.minDimension * 0.68f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.65f),
                start = Offset(size.width * 0.28f, 4.dp.toPx()),
                end = Offset(size.width * 0.72f, 4.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = resource.shortCode,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = "5 Yıllık Arşiv",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
