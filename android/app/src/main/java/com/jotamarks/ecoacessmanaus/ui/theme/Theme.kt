package com.jotamarks.ecoacessmanaus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jotamarks.ecoacessmanaus.domain.model.ContrastMode
import com.jotamarks.ecoacessmanaus.domain.model.FontSizeOption

val EmeraldPrimary = Color(0xFF10B981)
val EmeraldContainer = Color(0xFF064E3B)
val Stone950 = Color(0xFF0C0A09)
val Stone900 = Color(0xFF1C1917)
val Stone800 = Color(0xFF292524)
val Stone300 = Color(0xFFD6D3D1)
val AmberAccent = Color(0xFFF59E0B)

private val NormalDarkScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF052E16),
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = AmberAccent,
    onSecondary = Color.Black,
    background = Stone950,
    onBackground = Color(0xFFF5F5F4),
    surface = Stone900,
    onSurface = Color(0xFFF5F5F4),
    surfaceVariant = Stone800,
    onSurfaceVariant = Stone300,
    outline = Color(0xFF44403C)
)

private val HighContrastDarkScheme = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0A0A0A),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF171717),
    onSurfaceVariant = Color.White,
    outline = Color.White
)

private val YellowBlackScheme = darkColorScheme(
    primary = Color(0xFFFDE047),
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color(0xFFFDE047),
    surface = Color(0xFF09090B),
    onSurface = Color(0xFFFDE047),
    surfaceVariant = Color(0xFF18181B),
    onSurfaceVariant = Color(0xFFFEF08A),
    outline = Color(0xFFFACC15)
)

private val HighContrastLightScheme = lightColorScheme(
    primary = Color(0xFF047857),
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF5F5F4),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE7E5E4),
    onSurfaceVariant = Color.Black,
    outline = Color.Black
)

@Composable
fun EcoAcessTheme(
    contrastMode: ContrastMode = ContrastMode.NORMAL,
    fontSize: FontSizeOption = FontSizeOption.NORMAL,
    content: @Composable () -> Unit
) {
    val colorScheme = when (contrastMode) {
        ContrastMode.NORMAL -> NormalDarkScheme
        ContrastMode.HIGH_CONTRAST_DARK -> HighContrastDarkScheme
        ContrastMode.HIGH_CONTRAST_LIGHT -> HighContrastLightScheme
        ContrastMode.YELLOW_BLACK -> YellowBlackScheme
    }

    val scale = fontSize.scaleMultiplier
    val typography = Typography(
        headlineMedium = TextStyle(fontSize = (24 * scale).sp, fontWeight = FontWeight.Black),
        titleLarge = TextStyle(fontSize = (20 * scale).sp, fontWeight = FontWeight.ExtraBold),
        titleMedium = TextStyle(fontSize = (16 * scale).sp, fontWeight = FontWeight.Bold),
        bodyLarge = TextStyle(fontSize = (15 * scale).sp),
        bodyMedium = TextStyle(fontSize = (13.5f * scale).sp),
        bodySmall = TextStyle(fontSize = (12 * scale).sp),
        labelLarge = TextStyle(fontSize = (13 * scale).sp, fontWeight = FontWeight.Bold),
        labelSmall = TextStyle(fontSize = (11 * scale).sp, fontWeight = FontWeight.SemiBold)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
