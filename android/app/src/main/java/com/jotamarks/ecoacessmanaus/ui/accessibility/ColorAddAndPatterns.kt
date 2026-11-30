package com.jotamarks.ecoacessmanaus.ui.accessibility

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jotamarks.ecoacessmanaus.domain.model.WasteCategory
import com.jotamarks.ecoacessmanaus.domain.rules.BusinessRules
import kotlin.math.sin

fun wasteCategoryColor(category: WasteCategory): Color = when (category) {
    WasteCategory.PLASTIC -> Color(0xFFDC2626)
    WasteCategory.PAPER -> Color(0xFF2563EB)
    WasteCategory.GLASS -> Color(0xFF059669)
    WasteCategory.METAL -> Color(0xFFD97706)
    WasteCategory.ORGANIC -> Color(0xFF92400E)
    WasteCategory.ELECTRONIC -> Color(0xFF0D9488)
    WasteCategory.HAZARDOUS -> Color(0xFF7C3AED)
}

/**
 * Desenho vetorial nativo dos símbolos ColorADD em Jetpack Compose Canvas.
 */
@Composable
fun ColorAddSymbolCanvas(
    category: WasteCategory,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val bgColor = wasteCategoryColor(category)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.5.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = 3.2f, cap = StrokeCap.Round)

            when (category) {
                WasteCategory.PLASTIC -> {
                    // Slash diagonal (/)
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.2f, h * 0.85f),
                        end = Offset(w * 0.8f, h * 0.15f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                WasteCategory.PAPER -> {
                    // Triângulo para baixo (▼)
                    val path = Path().apply {
                        moveTo(w * 0.15f, h * 0.2f)
                        lineTo(w * 0.85f, h * 0.2f)
                        lineTo(w * 0.5f, h * 0.85f)
                        close()
                    }
                    drawPath(path, Color.White)
                }
                WasteCategory.METAL -> {
                    // Triângulo para cima (▲)
                    val path = Path().apply {
                        moveTo(w * 0.5f, h * 0.15f)
                        lineTo(w * 0.85f, h * 0.82f)
                        lineTo(w * 0.15f, h * 0.82f)
                        close()
                    }
                    drawPath(path, Color.White)
                }
                WasteCategory.GLASS -> {
                    // Ampulheta (▲▼)
                    val topTri = Path().apply {
                        moveTo(w * 0.2f, h * 0.15f)
                        lineTo(w * 0.8f, h * 0.15f)
                        lineTo(w * 0.5f, h * 0.5f)
                        close()
                    }
                    val bottomTri = Path().apply {
                        moveTo(w * 0.5f, h * 0.5f)
                        lineTo(w * 0.8f, h * 0.85f)
                        lineTo(w * 0.2f, h * 0.85f)
                        close()
                    }
                    drawPath(topTri, Color.White)
                    drawPath(bottomTri, Color.White)
                }
                WasteCategory.ORGANIC -> {
                    // Composto Marrom (/ + triângulo)
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.15f, h * 0.82f),
                        end = Offset(w * 0.45f, h * 0.18f),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    val path = Path().apply {
                        moveTo(w * 0.65f, h * 0.2f)
                        lineTo(w * 0.9f, h * 0.78f)
                        lineTo(w * 0.42f, h * 0.78f)
                        close()
                    }
                    drawPath(path, Color.White)
                }
                WasteCategory.ELECTRONIC -> {
                    // Circuito integrado
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.22f, h * 0.22f),
                        size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.56f),
                        style = stroke
                    )
                    drawCircle(Color.White, radius = w * 0.1f, center = Offset(w * 0.5f, h * 0.5f))
                }
                WasteCategory.HAZARDOUS -> {
                    // Alerta triangular (!)
                    val path = Path().apply {
                        moveTo(w * 0.5f, h * 0.12f)
                        lineTo(w * 0.9f, h * 0.86f)
                        lineTo(w * 0.1f, h * 0.86f)
                        close()
                    }
                    drawPath(path, Color.White, style = stroke)
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.5f, h * 0.36f),
                        end = Offset(w * 0.5f, h * 0.62f),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White, radius = 2.4f, center = Offset(w * 0.5f, h * 0.75f))
                }
            }
        }
    }
}

/**
 * Badge com padrão tátil hachurado (nunca depende apenas de cor).
 */
@Composable
fun TactilePatternBadge(
    categoryApi: String,
    showColorAdd: Boolean = true,
    showPattern: Boolean = true,
    modifier: Modifier = Modifier
) {
    val cat = WasteCategory.fromApi(categoryApi)
    val info = BusinessRules.getCategoryInfo(categoryApi)
    val baseColor = wasteCategoryColor(cat)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(baseColor.copy(alpha = 0.18f))
            .border(1.5.dp, baseColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showColorAdd) {
            ColorAddSymbolCanvas(category = cat, size = 34.dp)
        }

        if (showPattern) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(baseColor.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    when (cat) {
                        WasteCategory.PLASTIC -> {
                            // Listras diagonais 45°
                            var x = -h
                            while (x < w + h) {
                                drawLine(
                                    Color.White.copy(alpha = 0.85f),
                                    Offset(x, h),
                                    Offset(x + h, 0f),
                                    strokeWidth = 2.6f
                                )
                                x += 9f
                            }
                        }
                        WasteCategory.PAPER -> {
                            // Listras horizontais
                            var y = 6f
                            while (y < h) {
                                drawLine(
                                    Color.White.copy(alpha = 0.85f),
                                    Offset(0f, y),
                                    Offset(w, y),
                                    strokeWidth = 2.6f
                                )
                                y += 8f
                            }
                        }
                        WasteCategory.METAL -> {
                            // Pontilhado denso
                            var x = 6f
                            while (x < w) {
                                var y = 6f
                                while (y < h) {
                                    drawCircle(Color.White.copy(alpha = 0.9f), 2.2f, Offset(x, y))
                                    y += 9f
                                }
                                x += 9f
                            }
                        }
                        WasteCategory.GLASS -> {
                            // Grade de losangos
                            var x = -h
                            while (x < w + h) {
                                drawLine(Color.White.copy(alpha = 0.8f), Offset(x, 0f), Offset(x + h, h), 2f)
                                drawLine(Color.White.copy(alpha = 0.8f), Offset(x, h), Offset(x + h, 0f), 2f)
                                x += 12f
                            }
                        }
                        WasteCategory.ORGANIC -> {
                            // Ondas sinusoidais
                            for (row in 1..3) {
                                val baseY = h * (row / 4f)
                                val path = Path()
                                var px = 0f
                                path.moveTo(0f, baseY)
                                while (px <= w) {
                                    val py = baseY + sin((px / w) * 12f) * 4f
                                    path.lineTo(px, py)
                                    px += 3f
                                }
                                drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(2.4f))
                            }
                        }
                        WasteCategory.ELECTRONIC -> {
                            // Malha ortogonal
                            var g = 8f
                            while (g < w) {
                                drawLine(Color.White.copy(alpha = 0.7f), Offset(g, 0f), Offset(g, h), 1.8f)
                                drawLine(Color.White.copy(alpha = 0.7f), Offset(0f, g), Offset(w, g), 1.8f)
                                g += 10f
                            }
                        }
                        WasteCategory.HAZARDOUS -> {
                            // Hachura dupla forte
                            var x = -h
                            while (x < w + h) {
                                drawLine(Color.White, Offset(x, 0f), Offset(x + h, h), 2.8f)
                                drawLine(Color.White, Offset(x, h), Offset(x + h, 0f), 2.8f)
                                x += 10f
                            }
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = info.name.uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
            Text(
                text = "${info.colorAddSymbol} · ${info.patternDescription}",
                color = Color(0xFFD6D3D1),
                fontSize = 10.sp,
                lineHeight = 13.sp
            )
        }
    }
}
