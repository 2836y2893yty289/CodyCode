package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WorldType
import kotlin.math.sin

data class WorldTheme(
    val name: String,
    val auraA: Color,
    val auraB: Color,
    val base: Color,
    val particle: Color,
    val count: Int,
    val hasBolt: Boolean = false
)

fun worldTheme(world: WorldType): WorldTheme = when (world) {
    WorldType.ELECTRIC -> WorldTheme("Electric World", Color(0x8C7C5CFF), Color(0x6B40C4FF), Color(0xFF0A0724), Color(0xFF9FE8FF), 22, hasBolt = true)
    WorldType.FIRE -> WorldTheme("Fire World", Color(0x8CFF5E3A), Color(0x66FF4078), Color(0xFF1A0610), Color(0xFFFFB27A), 26)
    WorldType.ICE -> WorldTheme("Ice World", Color(0x805AC8FF), Color(0x59B4FFFF), Color(0xFF04101F), Color(0xFFD6F7FF), 30)
    WorldType.NATURE -> WorldTheme("Nature World", Color(0x7350DC8C), Color(0x47DCFF8C), Color(0xFF05150F), Color(0xFF9BFFB8), 22)
    WorldType.SPACE -> WorldTheme("Space World", Color(0x80965AFF), Color(0x52FF6EDC), Color(0xFF05030F), Color(0xFFFFFFFF), 34)
    WorldType.VOID -> WorldTheme("Cody's Lab", Color(0x737C5CFF), Color(0x47FF4FA3), Color(0xFF080518), Color(0xFFC9B8FF), 18)
}

@Composable
fun WorldBackdrop(
    world: WorldType,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    showName: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = worldTheme(world)
    val transition = rememberInfiniteTransition(label = "worldParticles")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(theme.base, Color(0xFF05030F))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            // Top-left & bottom-right world auras
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.auraA, Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.12f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.auraB, Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.92f),
                    radius = size.maxDimension * 0.6f
                ),
                radius = size.maxDimension * 0.6f,
                center = Offset(size.width * 0.9f, size.height * 0.92f)
            )

            // Particles by world type
            for (i in 0 until theme.count) {
                val seedX = ((i * 37) % 100) / 100f
                val speedOffset = ((i * 19) % 100) / 100f
                val p = (phase + speedOffset) % 1f
                val radius = (1.5f + ((i * 13) % 4)) * density

                when (world) {
                    WorldType.FIRE -> {
                        val y = size.height * (1f - p)
                        val x = size.width * seedX + sin(p * 6.28f + i) * 10f
                        val alpha = (1f - p).coerceIn(0f, 0.9f)
                        drawCircle(theme.particle.copy(alpha = alpha), radius = radius * (1f - p * 0.5f), center = Offset(x, y))
                    }
                    WorldType.ICE -> {
                        val y = size.height * p
                        val x = size.width * seedX + sin(p * 6.28f + i) * 16f
                        val alpha = (0.85f * (1f - p * 0.4f)).coerceIn(0f, 0.9f)
                        drawCircle(theme.particle.copy(alpha = alpha), radius = radius, center = Offset(x, y))
                    }
                    WorldType.NATURE -> {
                        val y = size.height * p
                        val x = (size.width * seedX - p * 40f + size.width) % size.width
                        val alpha = 0.75f * sin(p * 3.1415f).coerceIn(0f, 1f)
                        drawOval(
                            theme.particle.copy(alpha = alpha),
                            topLeft = Offset(x, y),
                            size = androidx.compose.ui.geometry.Size(radius * 2.4f, radius * 1.4f)
                        )
                    }
                    else -> {
                        val y = size.height * (((i * 29) % 100) / 100f)
                        val twinkle = (0.2f + 0.8f * ((sin((phase + i * 0.17f) * 6.283f) + 1f) / 2f))
                        drawCircle(
                            theme.particle.copy(alpha = twinkle),
                            radius = radius * (0.7f + 0.5f * twinkle),
                            center = Offset(size.width * seedX, y)
                        )
                    }
                }
            }

            // Occasional lightning shimmer for electric world
            if (theme.hasBolt && phase > 0.88f && phase < 0.93f) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color(0x45BEE6FF), Color.Transparent),
                        start = Offset(size.width * 0.3f, 0f),
                        end = Offset(size.width * 0.7f, size.height)
                    )
                )
            }
        }

        Column {
            if (showName) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp)
                ) {
                    Text(
                        text = theme.name.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        content()
    }
}
