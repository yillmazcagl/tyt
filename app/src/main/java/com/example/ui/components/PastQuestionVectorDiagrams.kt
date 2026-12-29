package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Compose Canvas vector diagram renderer for Matematik, Fizik, Kimya, and Biyoloji
 * past exam questions — replaces blurry PDF crops with sharp, theme-aware vector drawings.
 */
@Composable
fun PastQuestionVectorDiagram(
    diagramType: String,
    caption: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val containerShape = RoundedCornerShape(16.dp)
    val bgBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF06070B),
                accentColor.copy(alpha = 0.10f),
                Color(0xFF0A0D14)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFF8FAFF),
                accentColor.copy(alpha = 0.08f),
                Color(0xFFF1F5F9)
            )
        )
    }
    val inkColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0F172A)
    val mutedGrid = if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.06f)
    val secondaryColor = when {
        diagramType.startsWith("math_") -> Color(0xFF38BDF8)
        diagramType.startsWith("phys_") -> Color(0xFFF59E0B)
        diagramType.startsWith("chem_") -> Color(0xFFA855F7)
        else -> Color(0xFF22C55E)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(bgBrush)
            .border(1.dp, accentColor.copy(alpha = if (isDark) 0.42f else 0.35f), containerShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = if (isDark) 0.22f else 0.14f)
            ) {
                Text(
                    text = diagramTitleFor(diagramType),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) accentColor else accentColor.copy(alpha = 0.95f),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (caption.isNotBlank()) {
                Text(
                    text = caption,
                    fontSize = 11.sp,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = inkColor.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) Color(0xFF030407) else Color.White)
                .border(0.75.dp, mutedGrid, RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                // Subtle engineering blueprint grid
                val step = 18.dp.toPx()
                var gx = step
                while (gx < size.width) {
                    drawLine(mutedGrid, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += step
                }
                var gy = step
                while (gy < size.height) {
                    drawLine(mutedGrid, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    gy += step
                }

                when (diagramType) {
                    "math_triangle" -> drawTriangleDiagram(inkColor, accentColor, secondaryColor)
                    "math_circle" -> drawCircleDiagram(inkColor, accentColor, secondaryColor)
                    "math_quad" -> drawQuadDiagram(inkColor, accentColor, secondaryColor)
                    "math_3d" -> drawPrism3DDiagram(inkColor, accentColor, secondaryColor)
                    "math_graph" -> drawCoordinateGraph(inkColor, accentColor, secondaryColor)
                    "math_venn" -> drawVennDiagram(inkColor, accentColor, secondaryColor)
                    "math_numberline" -> drawNumberLineDiagram(inkColor, accentColor, secondaryColor)
                    "math_table" -> drawTableMatrixDiagram(inkColor, accentColor, secondaryColor)
                    "math_fraction_model" -> drawFractionModelDiagram(inkColor, accentColor, secondaryColor)
                    "phys_circuit" -> drawCircuitDiagram(inkColor, accentColor, secondaryColor)
                    "phys_optics" -> drawOpticsDiagram(inkColor, accentColor, secondaryColor)
                    "phys_wave" -> drawWaveDiagram(inkColor, accentColor, secondaryColor)
                    "phys_beaker" -> drawPhysicsBeakerDiagram(inkColor, accentColor, secondaryColor)
                    "phys_thermo" -> drawThermoDiagram(inkColor, accentColor, secondaryColor)
                    "phys_motion" -> drawMotionDiagram(inkColor, accentColor, secondaryColor)
                    "chem_hazard" -> drawHazardDiagram(inkColor, accentColor, secondaryColor)
                    "chem_periodic" -> drawPeriodicDiagram(inkColor, accentColor, secondaryColor)
                    "chem_atom" -> drawAtomDiagram(inkColor, accentColor, secondaryColor)
                    "chem_ph" -> drawPhScaleDiagram(inkColor, accentColor)
                    "chem_beaker" -> drawChemFlaskDiagram(inkColor, accentColor, secondaryColor)
                    "bio_pedigree" -> drawPedigreeDiagram(inkColor, accentColor, secondaryColor)
                    "bio_cell" -> drawCellDiagram(inkColor, accentColor, secondaryColor)
                    "bio_division" -> drawDivisionDiagram(inkColor, accentColor, secondaryColor)
                    "bio_pyramid" -> drawPyramidDiagram(inkColor, accentColor, secondaryColor)
                    "bio_graph" -> drawBioBellGraph(inkColor, accentColor, secondaryColor)
                    else -> drawFractionModelDiagram(inkColor, accentColor, secondaryColor)
                }
            }
        }
    }
}

private fun diagramTitleFor(type: String): String = when (type) {
    "math_triangle" -> "Üçgen Çizimi"
    "math_circle" -> "Çember & Daire"
    "math_quad" -> "Çokgen & Dörtgen"
    "math_3d" -> "Katı Cisim"
    "math_graph" -> "Grafik Modeli"
    "math_venn" -> "Venn Şeması"
    "math_numberline" -> "Sayı Doğrusu"
    "math_table" -> "Sayısal Tablo"
    "math_fraction_model" -> "Şekil Modeli"
    "phys_circuit" -> "Elektrik Devresi"
    "phys_optics" -> "Optik Işın Şeması"
    "phys_wave" -> "Dalga Profili"
    "phys_beaker" -> "Sıvı & Kaldırma"
    "phys_thermo" -> "Isı & Sıcaklık"
    "phys_motion" -> "Kuvvet & Hareket"
    "chem_hazard" -> "Güvenlik Sembolü"
    "chem_periodic" -> "Periyodik Tablo"
    "chem_atom" -> "Atom & Bağ Modeli"
    "chem_ph" -> "pH Ölçeği"
    "chem_beaker" -> "Karışım Düzeneği"
    "bio_pedigree" -> "Kalıtım Soy Ağacı"
    "bio_cell" -> "Hücre Yapısı"
    "bio_division" -> "Hücre Bölünmesi"
    "bio_pyramid" -> "Besin Piramidi"
    "bio_graph" -> "Tepkime Grafiği"
    else -> "Soru Şeması"
}

private fun DrawScope.drawTriangleDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val a = Offset(w * 0.42f, h * 0.16f)
    val b = Offset(w * 0.18f, h * 0.84f)
    val c = Offset(w * 0.82f, h * 0.84f)
    val foot = Offset(a.x, b.y)

    val tri = Path().apply {
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
    }
    drawPath(tri, accent.copy(alpha = 0.14f))
    drawPath(tri, ink, style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round))

    // Altitude dashed line + right-angle square
    drawLine(
        color = sec,
        start = a,
        end = foot,
        strokeWidth = 1.8.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
    )
    val sq = 10.dp.toPx()
    drawRect(
        color = sec,
        topLeft = Offset(foot.x, foot.y - sq),
        size = Size(sq, sq),
        style = Stroke(width = 1.5.dp.toPx())
    )
    // Angle arc at B
    drawArc(
        color = accent,
        startAngle = -54f,
        sweepAngle = 54f,
        useCenter = false,
        topLeft = Offset(b.x - 20.dp.toPx(), b.y - 20.dp.toPx()),
        size = Size(40.dp.toPx(), 40.dp.toPx()),
        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
    )
    listOf(a, b, c, foot).forEach { pt ->
        drawCircle(accent, radius = 4.2.dp.toPx(), center = pt)
    }
}

private fun DrawScope.drawCircleDiagram(ink: Color, accent: Color, sec: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r = size.height * 0.38f

    drawArc(
        color = accent.copy(alpha = 0.22f),
        startAngle = -45f,
        sweepAngle = 110f,
        useCenter = true,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2, r * 2)
    )
    drawCircle(ink, radius = r, center = Offset(cx, cy), style = Stroke(2.4.dp.toPx()))
    // Radius lines + chord + tangent
    val p1 = Offset(cx + r * cos(-0.785f), cy + r * sin(-0.785f))
    val p2 = Offset(cx + r * cos(1.13f), cy + r * sin(1.13f))
    drawLine(accent, Offset(cx, cy), p1, strokeWidth = 2.dp.toPx())
    drawLine(accent, Offset(cx, cy), p2, strokeWidth = 2.dp.toPx())
    drawLine(sec, p1, p2, strokeWidth = 2.dp.toPx())
    // Tangent line on left
    drawLine(sec.copy(alpha = 0.75f), Offset(cx - r, cy - r * 0.9f), Offset(cx - r, cy + r * 0.9f), strokeWidth = 1.8.dp.toPx())
    drawCircle(accent, radius = 4.dp.toPx(), center = Offset(cx, cy))
    drawCircle(sec, radius = 3.5.dp.toPx(), center = p1)
    drawCircle(sec, radius = 3.5.dp.toPx(), center = p2)
}

private fun DrawScope.drawQuadDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val p1 = Offset(w * 0.24f, h * 0.20f)
    val p2 = Offset(w * 0.76f, h * 0.20f)
    val p3 = Offset(w * 0.84f, h * 0.82f)
    val p4 = Offset(w * 0.16f, h * 0.82f)
    val quad = Path().apply {
        moveTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); lineTo(p4.x, p4.y); close()
    }
    drawPath(quad, accent.copy(alpha = 0.14f))
    drawPath(quad, ink, style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round))
    // Diagonal + height
    drawLine(accent, p1, p3, strokeWidth = 1.9.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f)))
    drawLine(sec, p2, Offset(p2.x, p3.y), strokeWidth = 1.8.dp.toPx())
    listOf(p1, p2, p3, p4).forEach { drawCircle(accent, radius = 4.dp.toPx(), center = it) }
}

private fun DrawScope.drawPrism3DDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val dx = w * 0.14f
    val dy = -h * 0.18f
    val f1 = Offset(w * 0.28f, h * 0.34f)
    val f2 = Offset(w * 0.62f, h * 0.34f)
    val f3 = Offset(w * 0.62f, h * 0.84f)
    val f4 = Offset(w * 0.28f, h * 0.84f)
    val b1 = Offset(f1.x + dx, f1.y + dy)
    val b2 = Offset(f2.x + dx, f2.y + dy)
    val b3 = Offset(f3.x + dx, f3.y + dy)
    val b4 = Offset(f4.x + dx, f4.y + dy)

    // Shaded top & right faces
    val topFace = Path().apply { moveTo(f1.x, f1.y); lineTo(b1.x, b1.y); lineTo(b2.x, b2.y); lineTo(f2.x, f2.y); close() }
    val rightFace = Path().apply { moveTo(f2.x, f2.y); lineTo(b2.x, b2.y); lineTo(b3.x, b3.y); lineTo(f3.x, f3.y); close() }
    drawPath(topFace, accent.copy(alpha = 0.24f))
    drawPath(rightFace, sec.copy(alpha = 0.16f))

    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
    drawLine(ink.copy(alpha = 0.45f), b1, b4, strokeWidth = 1.5.dp.toPx(), pathEffect = dash)
    drawLine(ink.copy(alpha = 0.45f), b4, b3, strokeWidth = 1.5.dp.toPx(), pathEffect = dash)
    drawLine(ink.copy(alpha = 0.45f), f4, b4, strokeWidth = 1.5.dp.toPx(), pathEffect = dash)

    val front = Path().apply { moveTo(f1.x, f1.y); lineTo(f2.x, f2.y); lineTo(f3.x, f3.y); lineTo(f4.x, f4.y); close() }
    drawPath(front, ink, style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
    drawLine(ink, f1, b1, strokeWidth = 2.dp.toPx())
    drawLine(ink, f2, b2, strokeWidth = 2.dp.toPx())
    drawLine(ink, f3, b3, strokeWidth = 2.dp.toPx())
    drawLine(ink, b1, b2, strokeWidth = 2.dp.toPx())
    drawLine(ink, b2, b3, strokeWidth = 2.dp.toPx())
}

private fun DrawScope.drawCoordinateGraph(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val ox = w * 0.22f
    val oy = h * 0.78f
    drawLine(ink.copy(alpha = 0.75f), Offset(ox, h * 0.12f), Offset(ox, h * 0.90f), strokeWidth = 1.8.dp.toPx())
    drawLine(ink.copy(alpha = 0.75f), Offset(w * 0.10f, oy), Offset(w * 0.90f, oy), strokeWidth = 1.8.dp.toPx())

    val curve = Path().apply {
        moveTo(w * 0.16f, h * 0.66f)
        cubicTo(w * 0.34f, h * 0.18f, w * 0.56f, h * 0.82f, w * 0.84f, h * 0.24f)
    }
    drawPath(curve, accent, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
    drawCircle(sec, radius = 4.2.dp.toPx(), center = Offset(w * 0.34f, h * 0.41f))
    drawCircle(sec, radius = 4.2.dp.toPx(), center = Offset(w * 0.68f, h * 0.52f))
    drawCircle(accent, radius = 4.2.dp.toPx(), center = Offset(ox, oy))
}

private fun DrawScope.drawVennDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val r = h * 0.34f
    val c1 = Offset(w * 0.40f, h * 0.52f)
    val c2 = Offset(w * 0.60f, h * 0.52f)
    drawCircle(accent.copy(alpha = 0.22f), radius = r, center = c1)
    drawCircle(sec.copy(alpha = 0.22f), radius = r, center = c2)
    drawCircle(accent, radius = r, center = c1, style = Stroke(2.2.dp.toPx()))
    drawCircle(sec, radius = r, center = c2, style = Stroke(2.2.dp.toPx()))
    drawRoundRect(
        color = ink.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.14f, h * 0.12f),
        size = Size(w * 0.72f, h * 0.76f),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        style = Stroke(1.4.dp.toPx())
    )
}

private fun DrawScope.drawNumberLineDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val cy = size.height * 0.54f
    drawLine(ink, Offset(w * 0.10f, cy), Offset(w * 0.90f, cy), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
    // Highlighted interval
    drawLine(accent, Offset(w * 0.32f, cy), Offset(w * 0.70f, cy), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
    for (i in 0..6) {
        val tx = w * (0.14f + i * 0.12f)
        drawLine(ink.copy(alpha = 0.75f), Offset(tx, cy - 7.dp.toPx()), Offset(tx, cy + 7.dp.toPx()), strokeWidth = 1.6.dp.toPx())
    }
    drawCircle(accent, radius = 5.5.dp.toPx(), center = Offset(w * 0.32f, cy))
    drawCircle(sec, radius = 5.5.dp.toPx(), center = Offset(w * 0.70f, cy))
}

private fun DrawScope.drawTableMatrixDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val left = w * 0.18f
    val top = h * 0.16f
    val cellW = (w * 0.64f) / 4f
    val cellH = (h * 0.68f) / 3f
    // Highlight header row and diagonal cells
    drawRoundRect(
        color = accent.copy(alpha = 0.20f),
        topLeft = Offset(left, top),
        size = Size(cellW * 4f, cellH),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawRect(sec.copy(alpha = 0.22f), topLeft = Offset(left + cellW, top + cellH), size = Size(cellW, cellH))
    drawRect(accent.copy(alpha = 0.22f), topLeft = Offset(left + cellW * 2, top + cellH * 2), size = Size(cellW, cellH))
    for (r in 0..3) {
        val y = top + r * cellH
        drawLine(ink.copy(alpha = 0.7f), Offset(left, y), Offset(left + cellW * 4f, y), strokeWidth = 1.6.dp.toPx())
    }
    for (c in 0..4) {
        val x = left + c * cellW
        drawLine(ink.copy(alpha = 0.7f), Offset(x, top), Offset(x, top + cellH * 3f), strokeWidth = 1.6.dp.toPx())
    }
}

private fun DrawScope.drawFractionModelDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    // Left: segmented pie, Right: proportional bar
    val r = h * 0.33f
    val cx = w * 0.30f
    val cy = h * 0.52f
    drawArc(accent.copy(alpha = 0.36f), -90f, 90f, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
    drawArc(sec.copy(alpha = 0.26f), 0f, 90f, true, Offset(cx - r, cy - r), Size(r * 2, r * 2))
    drawCircle(ink, radius = r, center = Offset(cx, cy), style = Stroke(2.2.dp.toPx()))
    drawLine(ink, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1.6.dp.toPx())
    drawLine(ink, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1.6.dp.toPx())

    val bx = w * 0.54f
    val bw = w * 0.34f
    val bh = h * 0.24f
    val by = cy - bh / 2f
    val seg = bw / 4f
    drawRect(accent.copy(alpha = 0.32f), Offset(bx, by), Size(seg * 2f, bh))
    drawRect(sec.copy(alpha = 0.24f), Offset(bx + seg * 2f, by), Size(seg, bh))
    drawRoundRect(ink, Offset(bx, by), Size(bw, bh), CornerRadius(6.dp.toPx(), 6.dp.toPx()), style = Stroke(2.dp.toPx()))
    for (i in 1..3) {
        drawLine(ink, Offset(bx + seg * i, by), Offset(bx + seg * i, by + bh), strokeWidth = 1.6.dp.toPx())
    }
}

private fun DrawScope.drawCircuitDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val left = w * 0.18f
    val right = w * 0.82f
    val top = h * 0.24f
    val bottom = h * 0.78f

    // Loop wires
    drawLine(ink, Offset(left, top), Offset(w * 0.36f, top), strokeWidth = 2.dp.toPx())
    drawLine(ink, Offset(w * 0.64f, top), Offset(right, top), strokeWidth = 2.dp.toPx())
    drawLine(ink, Offset(left, top), Offset(left, bottom), strokeWidth = 2.dp.toPx())
    drawLine(ink, Offset(right, top), Offset(right, bottom), strokeWidth = 2.dp.toPx())
    drawLine(ink, Offset(left, bottom), Offset(w * 0.46f, bottom), strokeWidth = 2.dp.toPx())
    drawLine(ink, Offset(w * 0.54f, bottom), Offset(right, bottom), strokeWidth = 2.dp.toPx())

    // Top zigzag resistor
    val res = Path().apply {
        moveTo(w * 0.36f, top)
        val seg = (w * 0.28f) / 6f
        for (i in 1..5) {
            lineTo(w * 0.36f + seg * i, if (i % 2 == 1) top - 9.dp.toPx() else top + 9.dp.toPx())
        }
        lineTo(w * 0.64f, top)
    }
    drawPath(res, accent, style = Stroke(2.4.dp.toPx(), join = StrokeJoin.Round))

    // Battery plates at bottom
    drawLine(sec, Offset(w * 0.46f, bottom - 12.dp.toPx()), Offset(w * 0.46f, bottom + 12.dp.toPx()), strokeWidth = 2.8.dp.toPx())
    drawLine(ink, Offset(w * 0.54f, bottom - 6.dp.toPx()), Offset(w * 0.54f, bottom + 6.dp.toPx()), strokeWidth = 3.4.dp.toPx())

    // Lamp node on right wire
    val lampCenter = Offset(right, (top + bottom) / 2f)
    drawCircle(sec.copy(alpha = 0.25f), radius = 12.dp.toPx(), center = lampCenter)
    drawCircle(sec, radius = 12.dp.toPx(), center = lampCenter, style = Stroke(2.dp.toPx()))
    drawLine(sec, Offset(lampCenter.x - 6.dp.toPx(), lampCenter.y - 6.dp.toPx()), Offset(lampCenter.x + 6.dp.toPx(), lampCenter.y + 6.dp.toPx()), strokeWidth = 1.8.dp.toPx())
    drawLine(sec, Offset(lampCenter.x + 6.dp.toPx(), lampCenter.y - 6.dp.toPx()), Offset(lampCenter.x - 6.dp.toPx(), lampCenter.y + 6.dp.toPx()), strokeWidth = 1.8.dp.toPx())
}

private fun DrawScope.drawOpticsDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val cy = h * 0.54f
    val lensX = w * 0.52f
    // Principal optical axis
    drawLine(ink.copy(alpha = 0.55f), Offset(w * 0.08f, cy), Offset(w * 0.92f, cy), strokeWidth = 1.4.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    // Convex lens vertical body
    drawOval(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(lensX - 9.dp.toPx(), h * 0.14f),
        size = Size(18.dp.toPx(), h * 0.78f)
    )
    drawOval(
        color = accent,
        topLeft = Offset(lensX - 9.dp.toPx(), h * 0.14f),
        size = Size(18.dp.toPx(), h * 0.78f),
        style = Stroke(2.dp.toPx())
    )
    // Incident parallel ray + refracted ray through focus F
    val rayY = h * 0.30f
    val focus = Offset(w * 0.76f, cy)
    drawLine(sec, Offset(w * 0.14f, rayY), Offset(lensX, rayY), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(sec, Offset(lensX, rayY), Offset(w * 0.88f, h * 0.68f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawCircle(accent, radius = 4.dp.toPx(), center = focus)
    drawCircle(accent, radius = 4.dp.toPx(), center = Offset(w * 0.28f, cy))
}

private fun DrawScope.drawWaveDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val cy = h * 0.52f
    drawLine(ink.copy(alpha = 0.55f), Offset(w * 0.08f, cy), Offset(w * 0.92f, cy), strokeWidth = 1.5.dp.toPx())
    val wave = Path()
    val steps = 60
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val x = w * (0.10f + t * 0.80f)
        val y = cy - sin(t * 4f * PI.toFloat()) * h * 0.30f
        if (i == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
    }
    drawPath(wave, accent, style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))
    // Amplitude vertical indicator
    val crestX = w * 0.20f
    drawLine(sec, Offset(crestX, cy), Offset(crestX, cy - h * 0.30f), strokeWidth = 2.dp.toPx())
    drawCircle(sec, radius = 3.5.dp.toPx(), center = Offset(crestX, cy - h * 0.30f))
}

private fun DrawScope.drawPhysicsBeakerDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val left = w * 0.30f
    val right = w * 0.70f
    val top = h * 0.18f
    val bottom = h * 0.86f
    val liqTop = h * 0.42f

    // Liquid body
    drawRect(accent.copy(alpha = 0.24f), Offset(left, liqTop), Size(right - left, bottom - liqTop))
    drawLine(accent, Offset(left, liqTop), Offset(right, liqTop), strokeWidth = 2.dp.toPx())
    // Beaker U-wall
    val wall = Path().apply { moveTo(left, top); lineTo(left, bottom); lineTo(right, bottom); lineTo(right, top) }
    drawPath(wall, ink, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Floating block + upward buoyancy arrow
    val bx = w * 0.43f
    val bw = w * 0.14f
    val bh = h * 0.22f
    drawRoundRect(sec.copy(alpha = 0.35f), Offset(bx, liqTop - bh * 0.35f), Size(bw, bh), CornerRadius(4.dp.toPx(), 4.dp.toPx()))
    drawRoundRect(sec, Offset(bx, liqTop - bh * 0.35f), Size(bw, bh), CornerRadius(4.dp.toPx(), 4.dp.toPx()), style = Stroke(2.dp.toPx()))
    drawLine(sec, Offset(w * 0.50f, liqTop - bh * 0.45f), Offset(w * 0.50f, h * 0.14f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawThermoDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    // Left thermometer
    val tx = w * 0.24f
    drawRoundRect(ink, Offset(tx - 6.dp.toPx(), h * 0.16f), Size(12.dp.toPx(), h * 0.56f), CornerRadius(6.dp.toPx(), 6.dp.toPx()), style = Stroke(2.dp.toPx()))
    drawCircle(sec, radius = 11.dp.toPx(), center = Offset(tx, h * 0.76f))
    drawLine(sec, Offset(tx, h * 0.74f), Offset(tx, h * 0.34f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
    // Right phase-change heating curve
    val gx = w * 0.44f
    drawLine(ink.copy(alpha = 0.7f), Offset(gx, h * 0.18f), Offset(gx, h * 0.82f), strokeWidth = 1.6.dp.toPx())
    drawLine(ink.copy(alpha = 0.7f), Offset(gx, h * 0.82f), Offset(w * 0.88f, h * 0.82f), strokeWidth = 1.6.dp.toPx())
    val curve = Path().apply {
        moveTo(gx, h * 0.74f)
        lineTo(w * 0.56f, h * 0.52f)
        lineTo(w * 0.70f, h * 0.52f)
        lineTo(w * 0.84f, h * 0.24f)
    }
    drawPath(curve, accent, style = Stroke(2.6.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
}

private fun DrawScope.drawMotionDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.78f
    drawLine(ink, Offset(w * 0.10f, groundY), Offset(w * 0.90f, groundY), strokeWidth = 2.2.dp.toPx())
    val bx = w * 0.34f
    val bw = w * 0.22f
    val bh = h * 0.30f
    drawRoundRect(accent.copy(alpha = 0.25f), Offset(bx, groundY - bh), Size(bw, bh), CornerRadius(6.dp.toPx(), 6.dp.toPx()))
    drawRoundRect(accent, Offset(bx, groundY - bh), Size(bw, bh), CornerRadius(6.dp.toPx(), 6.dp.toPx()), style = Stroke(2.2.dp.toPx()))
    // Force vector arrow to right
    val arrowY = groundY - bh / 2f
    drawLine(sec, Offset(bx + bw, arrowY), Offset(w * 0.80f, arrowY), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(sec, Offset(w * 0.74f, arrowY - 7.dp.toPx()), Offset(w * 0.80f, arrowY), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(sec, Offset(w * 0.74f, arrowY + 7.dp.toPx()), Offset(w * 0.80f, arrowY), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawHazardDiagram(ink: Color, accent: Color, sec: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val d = size.height * 0.36f
    val diamond = Path().apply {
        moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close()
    }
    drawPath(diamond, Color(0xFFEF4444).copy(alpha = 0.16f))
    drawPath(diamond, Color(0xFFEF4444), style = Stroke(3.dp.toPx(), join = StrokeJoin.Round))
    // Exclamation / hazard mark inside
    drawLine(ink, Offset(cx, cy - d * 0.42f), Offset(cx, cy + d * 0.12f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
    drawCircle(sec, radius = 3.5.dp.toPx(), center = Offset(cx, cy + d * 0.36f))
}

private fun DrawScope.drawPeriodicDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val cols = 9
    val rows = 4
    val cellW = (w * 0.76f) / cols
    val cellH = (h * 0.72f) / rows
    val startX = w * 0.12f
    val startY = h * 0.14f
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if (r == 0 && c in 1..7) continue
            if (r == 1 && c in 2..5) continue
            val isAccent = (r == 1 && c == 6) || (r == 2 && c == 1) || (r == 0 && c == 0)
            val rectPos = Offset(startX + c * cellW + 2f, startY + r * cellH + 2f)
            val rectSize = Size(cellW - 4f, cellH - 4f)
            if (isAccent) {
                drawRoundRect(accent.copy(alpha = 0.42f), rectPos, rectSize, CornerRadius(3.dp.toPx(), 3.dp.toPx()))
                drawRoundRect(sec, rectPos, rectSize, CornerRadius(3.dp.toPx(), 3.dp.toPx()), style = Stroke(1.6.dp.toPx()))
            } else {
                drawRoundRect(ink.copy(alpha = 0.35f), rectPos, rectSize, CornerRadius(3.dp.toPx(), 3.dp.toPx()), style = Stroke(1.dp.toPx()))
            }
        }
    }
}

private fun DrawScope.drawAtomDiagram(ink: Color, accent: Color, sec: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val r1 = size.height * 0.18f
    val r2 = size.height * 0.30f
    val r3 = size.height * 0.42f
    drawCircle(accent.copy(alpha = 0.35f), radius = 10.dp.toPx(), center = Offset(cx, cy))
    drawCircle(accent, radius = 6.dp.toPx(), center = Offset(cx, cy))
    listOf(r1, r2, r3).forEachIndexed { idx, r ->
        drawCircle(ink.copy(alpha = 0.55f), radius = r, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
        val angle = idx * 1.4f + 0.5f
        drawCircle(sec, radius = 4.dp.toPx(), center = Offset(cx + r * cos(angle), cy + r * sin(angle)))
        drawCircle(sec, radius = 4.dp.toPx(), center = Offset(cx - r * cos(angle), cy - r * sin(angle)))
    }
}

private fun DrawScope.drawPhScaleDiagram(ink: Color, accent: Color) {
    val w = size.width
    val h = size.height
    val left = w * 0.10f
    val barW = w * 0.80f
    val barY = h * 0.46f
    val barH = 18.dp.toPx()
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF22C55E), Color(0xFF0EA5E9), Color(0xFF7C3AED))
        ),
        topLeft = Offset(left, barY),
        size = Size(barW, barH),
        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
    )
    // Neutral pH 7 marker
    val midX = left + barW / 2f
    drawLine(ink, Offset(midX, barY - 12.dp.toPx()), Offset(midX, barY + barH + 10.dp.toPx()), strokeWidth = 2.dp.toPx())
    drawCircle(accent, radius = 5.dp.toPx(), center = Offset(midX, barY - 14.dp.toPx()))
}

private fun DrawScope.drawChemFlaskDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val flask = Path().apply {
        moveTo(cx - 12.dp.toPx(), h * 0.14f)
        lineTo(cx - 12.dp.toPx(), h * 0.36f)
        lineTo(cx - 42.dp.toPx(), h * 0.84f)
        lineTo(cx + 42.dp.toPx(), h * 0.84f)
        lineTo(cx + 12.dp.toPx(), h * 0.36f)
        lineTo(cx + 12.dp.toPx(), h * 0.14f)
    }
    val liq = Path().apply {
        moveTo(cx - 27.dp.toPx(), h * 0.60f)
        lineTo(cx - 41.dp.toPx(), h * 0.84f)
        lineTo(cx + 41.dp.toPx(), h * 0.84f)
        lineTo(cx + 27.dp.toPx(), h * 0.60f)
        close()
    }
    drawPath(liq, accent.copy(alpha = 0.28f))
    drawPath(flask, ink, style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
    drawCircle(sec, radius = 3.5.dp.toPx(), center = Offset(cx - 8.dp.toPx(), h * 0.72f))
    drawCircle(sec, radius = 2.8.dp.toPx(), center = Offset(cx + 10.dp.toPx(), h * 0.67f))
    drawCircle(accent, radius = 3.dp.toPx(), center = Offset(cx + 2.dp.toPx(), h * 0.48f))
}

private fun DrawScope.drawPedigreeDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val r = 10.dp.toPx()
    val p1 = Offset(w * 0.36f, h * 0.26f)
    val p2 = Offset(w * 0.64f, h * 0.26f)
    val midX = w * 0.50f
    val barY = h * 0.54f
    val c1 = Offset(w * 0.28f, h * 0.76f)
    val c2 = Offset(w * 0.50f, h * 0.76f)
    val c3 = Offset(w * 0.72f, h * 0.76f)

    // Pedigree connector lines
    drawLine(ink, Offset(p1.x + r, p1.y), Offset(p2.x - r, p2.y), strokeWidth = 1.8.dp.toPx())
    drawLine(ink, Offset(midX, p1.y), Offset(midX, barY), strokeWidth = 1.8.dp.toPx())
    drawLine(ink, Offset(c1.x, barY), Offset(c3.x, barY), strokeWidth = 1.8.dp.toPx())
    listOf(c1, c2, c3).forEach { ch ->
        drawLine(ink, Offset(ch.x, barY), Offset(ch.x, ch.y - r), strokeWidth = 1.8.dp.toPx())
    }
    // Parents: male square + female circle
    drawRect(ink, Offset(p1.x - r, p1.y - r), Size(r * 2, r * 2), style = Stroke(2.dp.toPx()))
    drawCircle(accent.copy(alpha = 0.45f), r, p2)
    drawCircle(accent, r, p2, style = Stroke(2.dp.toPx()))
    // Offspring
    drawCircle(ink, r, c1, style = Stroke(2.dp.toPx()))
    drawRect(sec.copy(alpha = 0.55f), Offset(c2.x - r, c2.y - r), Size(r * 2, r * 2))
    drawRect(sec, Offset(c2.x - r, c2.y - r), Size(r * 2, r * 2), style = Stroke(2.dp.toPx()))
    drawCircle(ink, r, c3, style = Stroke(2.dp.toPx()))
}

private fun DrawScope.drawCellDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    drawOval(accent.copy(alpha = 0.14f), Offset(w * 0.16f, h * 0.14f), Size(w * 0.68f, h * 0.72f))
    drawOval(ink, Offset(w * 0.16f, h * 0.14f), Size(w * 0.68f, h * 0.72f), style = Stroke(2.4.dp.toPx()))
    // Nucleus
    drawCircle(sec.copy(alpha = 0.30f), radius = h * 0.18f, center = Offset(w * 0.46f, h * 0.48f))
    drawCircle(sec, radius = h * 0.18f, center = Offset(w * 0.46f, h * 0.48f), style = Stroke(2.dp.toPx()))
    drawCircle(sec, radius = 5.dp.toPx(), center = Offset(w * 0.46f, h * 0.48f))
    // Mitochondrion
    drawOval(accent, Offset(w * 0.62f, h * 0.34f), Size(w * 0.14f, h * 0.16f), style = Stroke(1.8.dp.toPx()))
    drawOval(accent.copy(alpha = 0.5f), Offset(w * 0.24f, h * 0.52f), Size(w * 0.12f, h * 0.14f), style = Stroke(1.8.dp.toPx()))
}

private fun DrawScope.drawDivisionDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val cy = h * 0.52f
    val leftPole = Offset(w * 0.18f, cy)
    val rightPole = Offset(w * 0.82f, cy)
    drawOval(ink.copy(alpha = 0.7f), Offset(w * 0.12f, h * 0.14f), Size(w * 0.76f, h * 0.76f), style = Stroke(2.dp.toPx()))
    // Spindle fibers + equatorial chromosomes
    listOf(h * 0.32f, cy, h * 0.72f).forEach { y ->
        drawLine(ink.copy(alpha = 0.35f), leftPole, Offset(w * 0.50f, y), strokeWidth = 1.2.dp.toPx())
        drawLine(ink.copy(alpha = 0.35f), rightPole, Offset(w * 0.50f, y), strokeWidth = 1.2.dp.toPx())
        // X-shaped chromosome at equator
        drawLine(accent, Offset(w * 0.47f, y - 6.dp.toPx()), Offset(w * 0.53f, y + 6.dp.toPx()), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(sec, Offset(w * 0.53f, y - 6.dp.toPx()), Offset(w * 0.47f, y + 6.dp.toPx()), strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
    }
    drawCircle(sec, radius = 4.dp.toPx(), center = leftPole)
    drawCircle(sec, radius = 4.dp.toPx(), center = rightPole)
}

private fun DrawScope.drawPyramidDiagram(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val topY = h * 0.14f
    val botY = h * 0.86f
    val halfBase = w * 0.34f
    val pyr = Path().apply {
        moveTo(cx, topY); lineTo(cx + halfBase, botY); lineTo(cx - halfBase, botY); close()
    }
    drawPath(pyr, accent.copy(alpha = 0.18f))
    drawPath(pyr, ink, style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round))
    for (lvl in 1..3) {
        val frac = lvl / 4f
        val y = topY + (botY - topY) * frac
        val hw = halfBase * frac
        drawLine(ink, Offset(cx - hw, y), Offset(cx + hw, y), strokeWidth = 1.8.dp.toPx())
    }
    // Energy flow upward arrow on right
    drawLine(sec, Offset(w * 0.88f, botY), Offset(w * 0.88f, topY + 6.dp.toPx()), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(sec, Offset(w * 0.85f, topY + 14.dp.toPx()), Offset(w * 0.88f, topY + 6.dp.toPx()), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
    drawLine(sec, Offset(w * 0.91f, topY + 14.dp.toPx()), Offset(w * 0.88f, topY + 6.dp.toPx()), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawBioBellGraph(ink: Color, accent: Color, sec: Color) {
    val w = size.width
    val h = size.height
    val ox = w * 0.16f
    val oy = h * 0.82f
    drawLine(ink, Offset(ox, h * 0.14f), Offset(ox, oy), strokeWidth = 1.8.dp.toPx())
    drawLine(ink, Offset(ox, oy), Offset(w * 0.88f, oy), strokeWidth = 1.8.dp.toPx())
    val bell = Path().apply {
        moveTo(w * 0.20f, oy)
        cubicTo(w * 0.36f, oy, w * 0.42f, h * 0.18f, w * 0.54f, h * 0.18f)
        cubicTo(w * 0.66f, h * 0.18f, w * 0.72f, oy, w * 0.84f, oy)
    }
    drawPath(bell, accent, style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))
    drawLine(sec, Offset(w * 0.54f, h * 0.18f), Offset(w * 0.54f, oy), strokeWidth = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawCircle(sec, radius = 4.2.dp.toPx(), center = Offset(w * 0.54f, h * 0.18f))
}
