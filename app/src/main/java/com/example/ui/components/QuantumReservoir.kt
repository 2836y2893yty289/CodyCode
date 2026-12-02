package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PrimaryBlue

@Composable
fun QuantumReservoir(
    pct: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val fillTarget = (pct.coerceIn(0, 100) / 100f)
    val animatedFill by animateFloatAsState(
        targetValue = fillTarget,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "reservoirFill"
    )

    val transition = rememberInfiniteTransition(label = "liquidFlow")
    val shimmerShift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    val bubblePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbles"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = label.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.75f)
            )
        }

        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .height(16.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val fillWidth = size.width * animatedFill
                if (fillWidth > 0f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(PrimaryBlue, AccentCyan, MintSuccess),
                            endX = fillWidth.coerceAtLeast(1f)
                        ),
                        size = androidx.compose.ui.geometry.Size(fillWidth, size.height)
                    )
                    // Liquid shimmer bands
                    val stripeSpacing = 22f * density
                    var x = -stripeSpacing + shimmerShift * stripeSpacing
                    while (x < fillWidth) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.35f),
                            start = Offset(x.coerceIn(0f, fillWidth), size.height),
                            end = Offset((x + 8f * density).coerceIn(0f, fillWidth), 0f),
                            strokeWidth = 3f * density
                        )
                        x += stripeSpacing
                    }
                    // Rising micro-bubbles
                    for (i in 0 until 4) {
                        val bx = fillWidth * (0.15f + i * 0.22f)
                        val bp = (bubblePhase + i * 0.27f) % 1f
                        val by = size.height * (1f - bp)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f * (1f - bp)),
                            radius = 1.6f * density,
                            center = Offset(bx, by)
                        )
                    }
                }
            }
        }
    }
}
