package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.CharacterAccessory
import com.example.model.CodyCharacter
import com.example.model.CodyMood

/**
 * Custom Canvas renderer for Cody — 1 silhouette, 50 identities, 11 accessories, 6 moods.
 * Supports floating, blinking, antenna pulse, rotating orbit, aura glow, and dark silhouette mode.
 */
@Composable
fun CodyAvatar(
    character: CodyCharacter,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    mood: CodyMood = CodyMood.HAPPY,
    aura: Boolean = false,
    floatAnim: Boolean = true,
    silhouette: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "codyAvatar")

    val floatOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (floatAnim) -7f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    val blinkScaleY by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 5500
                1f at 0
                1f at 5000
                0.1f at 5250
                1f at 5500
            }
        ),
        label = "blink"
    )

    val antennaPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "antenna"
    )

    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    val auraScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = if (silhouette) "Locked Cody silhouette" else character.name }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.minDimension / 200f
            val bodyBrush = if (silhouette) {
                Brush.linearGradient(listOf(Color(0xFF0A0D18), Color(0xFF04060D)))
            } else {
                Brush.linearGradient(
                    colors = listOf(character.colorA, character.colorB),
                    start = Offset(20f * s, 0f),
                    end = Offset(180f * s, 200f * s)
                )
            }
            val glow = if (silhouette) character.glowColor.copy(alpha = 0.35f) else character.glowColor

            if (aura && !silhouette) {
                scale(auraScale, pivot = Offset(100f * s, 105f * s)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                character.glowColor.copy(alpha = 0.42f),
                                character.glowColor.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(100f * s, 105f * s),
                            radius = 105f * s
                        ),
                        radius = 105f * s,
                        center = Offset(100f * s, 105f * s)
                    )
                }
            }

            // Ground shadow
            drawOval(
                color = Color(0x730A0620),
                topLeft = Offset(58f * s, 178f * s),
                size = Size(84f * s, 16f * s)
            )

            translate(top = floatOffset * s) {
                drawAccessory(character.accessory, glow, s, orbitAngle, silhouette)

                // Ears
                val leftEar = Path().apply {
                    moveTo(48f * s, 76f * s)
                    cubicTo(30f * s, 68f * s, 30f * s, 44f * s, 46f * s, 42f * s)
                    cubicTo(60f * s, 42f * s, 64f * s, 60f * s, 60f * s, 74f * s)
                    close()
                }
                drawPath(leftEar, brush = bodyBrush, alpha = 0.95f)

                val rightEar = Path().apply {
                    moveTo(152f * s, 76f * s)
                    cubicTo(170f * s, 68f * s, 170f * s, 44f * s, 154f * s, 42f * s)
                    cubicTo(140f * s, 42f * s, 136f * s, 60f * s, 140f * s, 74f * s)
                    close()
                }
                drawPath(rightEar, brush = bodyBrush, alpha = 0.95f)

                // Head
                drawRoundRect(
                    brush = bodyBrush,
                    topLeft = Offset(42f * s, 40f * s),
                    size = Size(116f * s, 106f * s),
                    cornerRadius = CornerRadius(50f * s, 50f * s)
                )
                drawRoundRect(
                    color = if (silhouette) character.glowColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.32f),
                    topLeft = Offset(42f * s, 40f * s),
                    size = Size(116f * s, 106f * s),
                    cornerRadius = CornerRadius(50f * s, 50f * s),
                    style = Stroke(width = 2f * s)
                )

                if (!silhouette) {
                    // Shine highlight
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
                            center = Offset(82f * s, 58f * s),
                            radius = 28f * s
                        ),
                        topLeft = Offset(56f * s, 48f * s),
                        size = Size(52f * s, 20f * s)
                    )
                }

                // Visor face
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF16203D), Color(0xFF070B1C)),
                        startY = 62f * s,
                        endY = 122f * s
                    ),
                    topLeft = Offset(58f * s, 62f * s),
                    size = Size(84f * s, 60f * s),
                    cornerRadius = CornerRadius(28f * s, 28f * s)
                )

                if (!silhouette) {
                    // Blinking eyes
                    scale(scaleX = 1f, scaleY = blinkScaleY, pivot = Offset(100f * s, 89f * s)) {
                        drawOval(
                            color = glow,
                            topLeft = Offset(74f * s, 78.5f * s),
                            size = Size(16f * s, 21f * s)
                        )
                        drawOval(
                            color = glow,
                            topLeft = Offset(110f * s, 78.5f * s),
                            size = Size(16f * s, 21f * s)
                        )
                        drawCircle(color = Color.White, radius = 2.6f * s, center = Offset(84.5f * s, 85.5f * s))
                        drawCircle(color = Color.White, radius = 2.6f * s, center = Offset(120.5f * s, 85.5f * s))
                    }

                    // Mouth by mood
                    drawMouth(mood, glow, s)

                    // Cheek blush
                    drawOval(
                        color = Color(0x52FF7AB8),
                        topLeft = Offset(59f * s, 100f * s),
                        size = Size(14f * s, 8f * s)
                    )
                    drawOval(
                        color = Color(0x52FF7AB8),
                        topLeft = Offset(127f * s, 100f * s),
                        size = Size(14f * s, 8f * s)
                    )
                }

                // Body & hands
                drawRoundRect(
                    brush = bodyBrush,
                    topLeft = Offset(76f * s, 140f * s),
                    size = Size(48f * s, 32f * s),
                    cornerRadius = CornerRadius(16f * s, 16f * s)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = if (silhouette) 0.1f else 0.22f),
                    topLeft = Offset(76f * s, 140f * s),
                    size = Size(48f * s, 32f * s),
                    cornerRadius = CornerRadius(16f * s, 16f * s),
                    style = Stroke(width = 1.6f * s)
                )
                if (!silhouette) {
                    drawCircle(color = glow, radius = 7f * s, center = Offset(100f * s, 156f * s))
                }
                drawCircle(brush = bodyBrush, radius = 9.5f * s, center = Offset(60f * s, 150f * s))
                drawCircle(brush = bodyBrush, radius = 9.5f * s, center = Offset(140f * s, 150f * s))

                // Antenna
                drawLine(
                    color = glow.copy(alpha = 0.85f),
                    start = Offset(100f * s, 40f * s),
                    end = Offset(100f * s, 24f * s),
                    strokeWidth = 3f * s,
                    cap = StrokeCap.Round
                )
                scale(antennaPulse, pivot = Offset(100f * s, 18f * s)) {
                    drawCircle(color = glow, radius = 7f * s, center = Offset(100f * s, 18f * s))
                }
            }
        }
    }
}

private fun DrawScope.drawMouth(mood: CodyMood, glow: Color, s: Float) {
    when (mood) {
        CodyMood.HAPPY -> {
            val p = Path().apply {
                moveTo(84f * s, 104f * s)
                quadraticTo(100f * s, 115f * s, 116f * s, 104f * s)
            }
            drawPath(p, color = glow, style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
        }
        CodyMood.PROUD -> {
            val p = Path().apply {
                moveTo(84f * s, 103f * s)
                quadraticTo(100f * s, 118f * s, 116f * s, 101f * s)
            }
            drawPath(p, color = glow, style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
        }
        CodyMood.THINKING -> {
            val p = Path().apply {
                moveTo(88f * s, 108f * s)
                quadraticTo(100f * s, 101f * s, 114f * s, 106f * s)
            }
            drawPath(p, color = glow, style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
        }
        CodyMood.ENCOURAGING -> {
            val p = Path().apply {
                moveTo(85f * s, 106f * s)
                quadraticTo(100f * s, 113f * s, 115f * s, 104f * s)
            }
            drawPath(p, color = glow, style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
        }
        CodyMood.EXCITED -> {
            val p = Path().apply {
                moveTo(86f * s, 101f * s)
                quadraticTo(100f * s, 96f * s, 114f * s, 101f * s)
                quadraticTo(116f * s, 116f * s, 100f * s, 116f * s)
                quadraticTo(84f * s, 116f * s, 86f * s, 101f * s)
                close()
            }
            drawPath(p, color = glow)
        }
        CodyMood.SURPRISED -> {
            drawOval(
                color = glow,
                topLeft = Offset(93f * s, 100f * s),
                size = Size(14f * s, 15f * s)
            )
        }
    }
}

private fun DrawScope.drawAccessory(
    kind: CharacterAccessory,
    glow: Color,
    s: Float,
    orbitAngle: Float,
    silhouette: Boolean
) {
    val alphaMul = if (silhouette) 0.45f else 1f
    when (kind) {
        CharacterAccessory.CROWN -> {
            val p = Path().apply {
                moveTo(68f * s, 42f * s)
                lineTo(76f * s, 16f * s)
                lineTo(100f * s, 30f * s)
                lineTo(124f * s, 16f * s)
                lineTo(132f * s, 42f * s)
                close()
            }
            drawPath(p, color = Color(0xFFFFD75E), alpha = alphaMul)
            drawPath(p, color = Color(0xFFB57A00), style = Stroke(width = 2.5f * s, join = StrokeJoin.Round), alpha = alphaMul)
            drawCircle(color = Color(0xFFFF4FA3), radius = 4f * s, center = Offset(100f * s, 28f * s), alpha = alphaMul)
        }
        CharacterAccessory.HALO -> {
            drawOval(
                color = glow.copy(alpha = 0.92f * alphaMul),
                topLeft = Offset(70f * s, 8.5f * s),
                size = Size(60f * s, 15f * s),
                style = Stroke(width = 3.2f * s)
            )
        }
        CharacterAccessory.HORNS -> {
            val left = Path().apply {
                moveTo(62f * s, 50f * s)
                cubicTo(54f * s, 30f * s, 66f * s, 16f * s, 78f * s, 24f * s)
                cubicTo(71f * s, 33f * s, 73f * s, 43f * s, 77f * s, 51f * s)
                close()
            }
            val right = Path().apply {
                moveTo(138f * s, 50f * s)
                cubicTo(146f * s, 30f * s, 134f * s, 16f * s, 122f * s, 24f * s)
                cubicTo(129f * s, 33f * s, 127f * s, 43f * s, 123f * s, 51f * s)
                close()
            }
            drawPath(left, color = Color(0xFFFF7A8A), alpha = alphaMul)
            drawPath(right, color = Color(0xFFFF7A8A), alpha = alphaMul)
        }
        CharacterAccessory.HEADPHONES -> {
            val band = Path().apply {
                moveTo(44f * s, 90f * s)
                cubicTo(38f * s, 46f * s, 74f * s, 28f * s, 100f * s, 28f * s)
                cubicTo(126f * s, 28f * s, 162f * s, 46f * s, 156f * s, 90f * s)
            }
            drawPath(band, color = Color(0xFF2A2E55), style = Stroke(width = 10f * s, cap = StrokeCap.Round), alpha = alphaMul)
            drawRoundRect(Color(0xFF3A3F73), Offset(32f * s, 78f * s), Size(22f * s, 40f * s), CornerRadius(11f * s, 11f * s), alpha = alphaMul)
            drawRoundRect(Color(0xFF3A3F73), Offset(146f * s, 78f * s), Size(22f * s, 40f * s), CornerRadius(11f * s, 11f * s), alpha = alphaMul)
        }
        CharacterAccessory.VISOR -> {
            drawRoundRect(glow.copy(alpha = 0.22f * alphaMul), Offset(52f * s, 70f * s), Size(96f * s, 15f * s), CornerRadius(7.5f * s, 7.5f * s))
            drawRoundRect(glow.copy(alpha = 0.9f * alphaMul), Offset(52f * s, 70f * s), Size(96f * s, 3f * s), CornerRadius(1.5f * s, 1.5f * s))
        }
        CharacterAccessory.HOOD -> {
            val hood = Path().apply {
                moveTo(38f * s, 98f * s)
                cubicTo(32f * s, 44f * s, 64f * s, 20f * s, 100f * s, 20f * s)
                cubicTo(136f * s, 20f * s, 168f * s, 44f * s, 162f * s, 98f * s)
                cubicTo(150f * s, 70f * s, 128f * s, 57f * s, 100f * s, 57f * s)
                cubicTo(72f * s, 57f * s, 50f * s, 70f * s, 38f * s, 98f * s)
                close()
            }
            drawPath(hood, color = Color(0xE61C1A3B), alpha = alphaMul)
        }
        CharacterAccessory.WINGS -> {
            val lw = Path().apply {
                moveTo(46f * s, 94f * s)
                cubicTo(8f * s, 78f * s, 4f * s, 44f * s, 30f * s, 38f * s)
                cubicTo(24f * s, 58f * s, 44f * s, 66f * s, 54f * s, 80f * s)
                close()
            }
            val rw = Path().apply {
                moveTo(154f * s, 94f * s)
                cubicTo(192f * s, 78f * s, 196f * s, 44f * s, 170f * s, 38f * s)
                cubicTo(176f * s, 58f * s, 156f * s, 66f * s, 146f * s, 80f * s)
                close()
            }
            drawPath(lw, color = glow.copy(alpha = 0.6f * alphaMul))
            drawPath(rw, color = glow.copy(alpha = 0.6f * alphaMul))
        }
        CharacterAccessory.ORBIT -> {
            rotate(degrees = orbitAngle, pivot = Offset(100f * s, 100f * s)) {
                drawOval(
                    color = glow.copy(alpha = 0.45f * alphaMul),
                    topLeft = Offset(16f * s, 66f * s),
                    size = Size(168f * s, 68f * s),
                    style = Stroke(width = 1.8f * s)
                )
                drawCircle(color = glow, radius = 5f * s, center = Offset(184f * s, 100f * s), alpha = alphaMul)
                drawCircle(color = glow.copy(alpha = 0.8f * alphaMul), radius = 3.5f * s, center = Offset(16f * s, 100f * s))
            }
        }
        CharacterAccessory.SCARF -> {
            val wrap = Path().apply {
                moveTo(64f * s, 136f * s)
                cubicTo(84f * s, 150f * s, 116f * s, 150f * s, 136f * s, 136f * s)
                lineTo(140f * s, 152f * s)
                cubicTo(116f * s, 166f * s, 84f * s, 166f * s, 60f * s, 152f * s)
                close()
            }
            val tail = Path().apply {
                moveTo(128f * s, 152f * s)
                lineTo(142f * s, 176f * s)
                lineTo(130f * s, 180f * s)
                lineTo(120f * s, 158f * s)
                close()
            }
            drawPath(wrap, color = Color(0xFFFF5F8F), alpha = alphaMul)
            drawPath(tail, color = Color(0xFFFF7BA5), alpha = alphaMul)
        }
        CharacterAccessory.SPROUT -> {
            val l = Path().apply {
                moveTo(100f * s, 44f * s)
                cubicTo(100f * s, 30f * s, 93f * s, 21f * s, 82f * s, 17f * s)
                cubicTo(82f * s, 32f * s, 89f * s, 40f * s, 100f * s, 44f * s)
                close()
            }
            val r = Path().apply {
                moveTo(100f * s, 44f * s)
                cubicTo(100f * s, 32f * s, 107f * s, 23f * s, 118f * s, 20f * s)
                cubicTo(116f * s, 33f * s, 109f * s, 40f * s, 100f * s, 44f * s)
                close()
            }
            drawPath(l, color = Color(0xFF6FE39A), alpha = alphaMul)
            drawPath(r, color = Color(0xFF43C97A), alpha = alphaMul)
        }
        CharacterAccessory.ANTENNA -> Unit
    }
}
