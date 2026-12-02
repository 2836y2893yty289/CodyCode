package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CodyColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    secondary = SurfaceNavy,
    onSecondary = TextPrimary,
    tertiary = AccentCyan,
    onTertiary = DeepSpaceBg,
    background = DeepSpaceBg,
    onBackground = TextPrimary,
    surface = SurfaceNavy,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF17223B),
    onSurfaceVariant = TextSecondary,
    error = HeartPink,
    onError = Color.White,
    outline = SurfaceGlassBorder
)

val CodyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CodyQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CodyColorScheme,
        typography = CodyTypography,
        shapes = CodyShapes,
        content = content
    )
}
