package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StreakCatalog
import com.example.engine.SoundPlayer
import com.example.model.IgniteResult
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun IgnitionRitual(
    streak: Int,
    canIgnite: Boolean,
    onIgnite: suspend () -> IgniteResult,
    modifier: Modifier = Modifier
) {
    val tier = StreakCatalog.flameTier(streak)
    val nextTier = StreakCatalog.nextFlameTier(streak)
    val scope = rememberCoroutineScope()
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var busy by remember { mutableStateOf(false) }
    var rewardBanner by remember { mutableStateOf<String?>(null) }

    fun triggerIgnite() {
        if (busy || !canIgnite) return
        busy = true
        scope.launch {
            try {
                val res = onIgnite()
                SoundPlayer.playCorrect()
                rewardBanner = "+${res.ticketsAwarded} ticket${if (res.ticketsAwarded == 1) "" else "s"} · hearts refilled"
                delay(3200)
                rewardBanner = null
            } finally {
                busy = false
                dragFraction = 0f
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xEB14102E), Color(0xF50A081A))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp))
    ) {
        // Soft ambient glow behind flame
        Box(
            modifier = Modifier
                .size(180.dp)
                .background(Brush.radialGradient(listOf(tier.glow.copy(alpha = 0.35f), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                InfernoFlame(streak = streak, size = 84.dp)
                Column {
                    Text(
                        text = "INFERNO STREAK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = Color.White.copy(alpha = 0.45f)
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$streak",
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "days",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Text(
                        text = tier.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = tier.mid
                    )
                }
            }

            if (canIgnite) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Swipe the core to ignite today's streak.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.68f)
                    )
                    val density = LocalDensity.current
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .testTag("ignite_streak_slider")
                            .semantics { contentDescription = "Swipe to ignite today's streak" }
                    ) {
                        val knobSize = 44.dp
                        val horizontalPadding = 6.dp
                        val travelPx = with(density) { (maxWidth - knobSize - horizontalPadding * 2).toPx() }.coerceAtLeast(1f)

                        // Fill progress
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (0.14f + dragFraction * 0.86f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(Brush.horizontalGradient(listOf(tier.edge.copy(alpha = 0.65f), tier.mid.copy(alpha = 0.65f))))
                        )

                        Text(
                            text = if (busy) "IGNITING..." else "SWIPE TO IGNITE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.2.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.align(Alignment.Center)
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = horizontalPadding)
                                .offset { IntOffset((dragFraction * travelPx).roundToInt(), 0) }
                                .size(knobSize)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(tier.core, tier.mid)))
                                .pointerInput(canIgnite, busy) {
                                    detectHorizontalDragGestures(
                                        onDragEnd = {
                                            if (dragFraction > 0.55f) triggerIgnite()
                                            else dragFraction = 0f
                                        },
                                        onDragCancel = { dragFraction = 0f },
                                        onHorizontalDrag = { _, dragAmount ->
                                            if (!busy) {
                                                val next = (dragFraction + dragAmount / travelPx).coerceIn(0f, 1f)
                                                dragFraction = next
                                                if (next >= 0.9f) triggerIgnite()
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = tier.edge,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MintSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Ignited today — the flame holds until tomorrow.",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                    if (nextTier != null) {
                        val left = nextTier.minDays - streak
                        Text(
                            text = "$left more day${if (left == 1) "" else "s"} to reach ${nextTier.label}",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = rewardBanner != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xF00B1428),
                border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFA5F3FC),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = rewardBanner.orEmpty(),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFA5F3FC)
                    )
                }
            }
        }
    }
}
