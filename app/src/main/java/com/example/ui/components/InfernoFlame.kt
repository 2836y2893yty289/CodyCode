package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.StreakCatalog
import kotlin.math.sin

@Composable
fun InfernoFlame(
    streak: Int,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp
) {
    val tier = StreakCatalog.flameTier(streak)
    val transition = rememberInfiniteTransition(label = "flame")
    val flicker by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flicker"
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${tier.label} streak flame" }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.minDimension / 110f
            val sway = sin(flicker) * (tier.distort * 0.45f) * s
            val pulse = 1f + sin(flicker * 2f) * 0.04f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tier.glow, Color.Transparent),
                    center = Offset(55f * s, 66f * s),
                    radius = 52f * s
                ),
                radius = 52f * s,
                center = Offset(55f * s, 66f * s)
            )

            scale(scaleX = 1f, scaleY = pulse, pivot = Offset(55f * s, 102f * s)) {
                val outer = Path().apply {
                    moveTo(55f * s + sway, 8f * s)
                    cubicTo(65f * s, 26f * s, 61f * s, 34f * s, 69f * s, 42f * s)
                    cubicTo(78f * s, 51f * s, 85f * s, 58f * s, 85f * s, 74f * s)
                    cubicTo(85f * s, 94f * s, 71f * s, 106f * s, 55f * s, 106f * s)
                    cubicTo(39f * s, 106f * s, 25f * s, 94f * s, 25f * s, 74f * s)
                    cubicTo(25f * s, 62f * s, 30f * s, 56f * s, 36f * s, 50f * s)
                    cubicTo(43f * s, 43f * s, 48f * s, 38f * s, 48f * s, 26f * s)
                    cubicTo(48f * s, 20f * s, 46f * s, 14f * s, 55f * s + sway, 8f * s)
                    close()
                }
                drawPath(
                    path = outer,
                    brush = Brush.verticalGradient(
                        colors = listOf(tier.core, tier.mid, tier.edge),
                        startY = 8f * s,
                        endY = 106f * s
                    ),
                    alpha = 0.96f
                )

                val inner = Path().apply {
                    moveTo(55f * s - sway * 0.6f, 40f * s)
                    cubicTo(60f * s, 49f * s, 58f * s, 54f * s, 63f * s, 59f * s)
                    cubicTo(67f * s, 63f * s, 71f * s, 67f * s, 71f * s, 75f * s)
                    cubicTo(71f * s, 86f * s, 64f * s, 94f * s, 55f * s, 94f * s)
                    cubicTo(46f * s, 94f * s, 39f * s, 86f * s, 39f * s, 75f * s)
                    cubicTo(39f * s, 68f * s, 42f * s, 64f * s, 46f * s, 60f * s)
                    cubicTo(50f * s, 56f * s, 54f * s, 52f * s, 55f * s - sway * 0.6f, 40f * s)
                    close()
                }
                drawPath(path = inner, color = tier.core, alpha = 0.85f)
            }
        }
    }
}
