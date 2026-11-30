package com.jotamarks.ecoacessmanaus.ui.accessibility

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import com.jotamarks.ecoacessmanaus.domain.model.ColorBlindnessType

/**
 * Matrizes científicas Machado / Brettel idênticas às usadas no módulo Web (ColorBlindFilter.tsx),
 * aplicadas nativamente via Android Hardware Canvas ColorMatrix.
 */
object ColorBlindColorMatrices {

    fun matrixFor(type: ColorBlindnessType): ColorMatrix? = when (type) {
        ColorBlindnessType.PROTANOPIA -> ColorMatrix(
            floatArrayOf(
                0.56667f, 0.43333f, 0.00000f, 0f, 0f,
                0.55833f, 0.44167f, 0.00000f, 0f, 0f,
                0.00000f, 0.24167f, 0.75833f, 0f, 0f,
                0f,       0f,       0f,       1f, 0f
            )
        )
        ColorBlindnessType.DEUTERANOPIA -> ColorMatrix(
            floatArrayOf(
                0.625f, 0.375f, 0.000f, 0f, 0f,
                0.700f, 0.300f, 0.000f, 0f, 0f,
                0.000f, 0.300f, 0.700f, 0f, 0f,
                0f,     0f,     0f,     1f, 0f
            )
        )
        ColorBlindnessType.TRITANOPIA -> ColorMatrix(
            floatArrayOf(
                0.95000f, 0.05000f, 0.00000f, 0f, 0f,
                0.00000f, 0.43333f, 0.56667f, 0f, 0f,
                0.00000f, 0.47500f, 0.52500f, 0f, 0f,
                0f,       0f,       0f,       1f, 0f
            )
        )
        ColorBlindnessType.ACHROMATOPSIA -> ColorMatrix(
            floatArrayOf(
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0.299f, 0.587f, 0.114f, 0f, 0f,
                0f,     0f,     0f,     1f, 0f
            )
        )
        ColorBlindnessType.NONE, ColorBlindnessType.UNKNOWN -> null
    }
}

fun Modifier.applyColorBlindFilter(
    type: ColorBlindnessType,
    enabled: Boolean
): Modifier {
    if (!enabled) return this
    val matrix = ColorBlindColorMatrices.matrixFor(type) ?: return this
    val paint = Paint().apply {
        colorFilter = ColorFilter.colorMatrix(matrix)
    }
    return this.drawWithContent {
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
            drawContent()
            canvas.restore()
        }
    }
}
