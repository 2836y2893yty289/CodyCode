package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CharacterCatalog
import com.example.engine.SoundPlayer
import com.example.model.CodyCharacter
import com.example.model.CodyMood
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.SummonResult
import com.example.ui.components.CodyAvatar
import com.example.ui.components.RarityBadge
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.EpicPurple
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SummonScreen(
    profile: PlayerProfile,
    onSummon: suspend () -> Result<SummonResult>,
    onMarkRaritySeen: suspend (Rarity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var activeResult by remember { mutableStateOf<SummonResult?>(null) }
    var notice by remember { mutableStateOf("") }

    fun pull() {
        if (busy || profile.tickets < 1) return
        busy = true
        notice = ""
        scope.launch {
            try {
                onSummon().onSuccess { res ->
                    if (res.vaultComplete) {
                        notice = "Every character is already in your album — the gate refunded you with 150 coins."
                    } else {
                        activeResult = res
                    }
                }.onFailure { err ->
                    notice = err.message ?: "The gate is busy. Try again in a moment."
                }
            } finally {
                busy = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(13.dp))
                        Text("CODY COLLECTION", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Summon a character", fontFamily = SpaceGroteskFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${profile.ownedCharacterIds.size} of ${CharacterCatalog.TOTAL_CHARACTERS} discovered. Six rarity tiers, real published odds, and a guarantee that protects a long streak of bad luck.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        if (notice.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = FlameOrange.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.35f)),
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()
                ) {
                    Text(
                        text = notice,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFFD2A8),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                SummonMachineCard(
                    tickets = profile.tickets,
                    busy = busy,
                    onPull = ::pull
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                OddsPanelCard(profile = profile)
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    val reveal = activeResult
    if (reveal != null && reveal.character != null) {
        val seen = reveal.tier.key in profile.seenRarities
        RevealSequenceDialog(
            character = reveal.character,
            rarity = reveal.tier,
            canSkip = seen,
            onDone = {
                val tier = reveal.tier
                activeResult = null
                if (tier.key !in profile.seenRarities) {
                    scope.launch { onMarkRaritySeen(tier) }
                }
            }
        )
    }
}

@Composable
private fun SummonMachineCard(
    tickets: Int,
    busy: Boolean,
    onPull: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "portal")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "outerRing"
    )
    val innerAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "innerRing"
    )
    val cosmic = remember { CharacterCatalog.characterById("cosmic") }
    val disabled = busy || tickets < 1

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = Color(0xFF080D1E),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        brush = Brush.radialGradient(listOf(PrimaryBlue.copy(alpha = 0.25f), Color.Transparent)),
                        radius = size.minDimension * 0.5f,
                        center = center
                    )
                    drawCircle(
                        color = AccentCyan.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.48f,
                        center = center,
                        style = Stroke(1.5.dp.toPx())
                    )
                    rotate(outerAngle, pivot = center) {
                        drawCircle(
                            color = AccentCyan.copy(alpha = 0.35f),
                            radius = size.minDimension * 0.41f,
                            center = center,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                            )
                        )
                    }
                    rotate(innerAngle, pivot = center) {
                        drawCircle(
                            color = PrimaryBlue.copy(alpha = 0.5f),
                            radius = size.minDimension * 0.33f,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                CodyAvatar(
                    character = cosmic,
                    size = 132.dp,
                    mood = if (busy) CodyMood.SURPRISED else CodyMood.EXCITED,
                    aura = true
                )
            }

            Spacer(Modifier.height(6.dp))
            Text("The Cody Gate", fontFamily = SpaceGroteskFontFamily, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "One ticket opens the gate. Every pull is a character you do not own yet — never a duplicate.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color.White.copy(alpha = 0.58f),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onPull,
                enabled = !disabled,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = Color(0xFF04101F),
                    disabledContainerColor = Color.White.copy(alpha = 0.1f),
                    disabledContentColor = Color.White.copy(alpha = 0.4f)
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                modifier = Modifier.testTag("summon_pull_button")
            ) {
                Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (busy) "Opening the gate..." else "Summon character · $tickets left",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (tickets < 1 && !busy) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "No tickets — complete a lesson or come back tomorrow.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = FlameOrange
                )
            }
        }
    }
}

@Composable
private fun OddsPanelCard(profile: PlayerProfile) {
    val owned = profile.ownedCharacterIds.toSet()
    val epicLeft = (CharacterCatalog.PITY_EPIC - profile.pullsSinceEpic).coerceAtLeast(0)
    val legendLeft = (CharacterCatalog.PITY_LEGENDARY - profile.pullsSinceLegendary).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Real odds", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("TRANSPARENT", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Color.White.copy(alpha = 0.4f))
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CharacterCatalog.RARITY_LIST.forEach { meta ->
                    val allOfRarity = CharacterCatalog.charactersByRarity(meta.rarity)
                    val ownedCount = allOfRarity.count { it.id in owned }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(meta.label.uppercase(), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = meta.color, modifier = Modifier.width(82.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = (meta.odds / 50.0).toFloat().coerceIn(0.02f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(meta.color.copy(alpha = 0.85f))
                            )
                        }
                        Text("${meta.odds}%", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.72f), modifier = Modifier.width(42.dp), textAlign = TextAlign.End)
                        Text("$ownedCount/${allOfRarity.size}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f), modifier = Modifier.width(36.dp), textAlign = TextAlign.End)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PityRow("Epic or better guarantee", epicLeft, CharacterCatalog.PITY_EPIC, EpicPurple)
                PityRow("Legendary or better guarantee", legendLeft, CharacterCatalog.PITY_LEGENDARY, GoldCoin)
            }

            Text(
                text = "Odds are per pull. If a tier is fully collected, the pull lands on the nearest tier you are still missing — a duplicate is never awarded.",
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
private fun PityRow(label: String, left: Int, total: Int, barColor: Color) {
    val pct = ((total - left).toFloat() / total.toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.65f))
            Text("$left pulls", fontSize = 12.sp, color = Color.White.copy(alpha = 0.45f))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = pct)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun RevealSequenceDialog(
    character: CodyCharacter,
    rarity: Rarity,
    canSkip: Boolean,
    onDone: () -> Unit
) {
    val meta = CharacterCatalog.rarityMeta(rarity)
    val cfg = meta.reveal
    var phase by remember(character.id) { mutableStateOf("charge") }
    var colored by remember(character.id) { mutableStateOf(false) }
    var finished by remember(character.id) { mutableStateOf(false) }

    val burstProgress = remember(character.id) { Animatable(0f) }
    val flashAlpha = remember(character.id) { Animatable(0f) }

    LaunchedEffect(character.id) {
        delay(cfg.chargeMs)
        phase = "burst"
        launch {
            flashAlpha.snapTo(0.85f)
            flashAlpha.animateTo(0f, tween(350))
        }
        launch {
            burstProgress.animateTo(1f, tween(cfg.burstMs.toInt() + 400, easing = FastOutSlowInEasing))
        }
        delay(cfg.burstMs)
        phase = "reveal"
        SoundPlayer.playReveal(cfg.sound)
        delay(320)
        colored = true
        delay(cfg.holdMs)
        finished = true
    }

    val transition = rememberInfiniteTransition(label = "revealRays")
    val rayAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "rays"
    )

    Dialog(
        onDismissRequest = { if (finished) onDone() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = finished, dismissOnClickOutside = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(meta.color.copy(alpha = 0.28f), Color(0xF705060F), Color(0xFF02030A)),
                        radius = 1200f
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.44f)
                // Ambient rings
                for (i in 0 until 3) {
                    drawCircle(
                        color = meta.color.copy(alpha = 0.25f),
                        radius = (130f + i * 48f) * density,
                        center = center,
                        style = Stroke(1.5.dp.toPx())
                    )
                }

                // Rays for Legendary / Mythic
                if (rarity == Rarity.LEGENDARY || rarity == Rarity.MYTHIC) {
                    rotate(rayAngle, pivot = center) {
                        for (r in 0 until 12) {
                            val angleRad = (r * 30.0) * Math.PI / 180.0
                            val end = Offset(
                                center.x + (cos(angleRad) * size.maxDimension).toFloat(),
                                center.y + (sin(angleRad) * size.maxDimension).toFloat()
                            )
                            drawLine(
                                color = meta.color.copy(alpha = 0.14f),
                                start = center,
                                end = end,
                                strokeWidth = 14.dp.toPx()
                            )
                        }
                    }
                }

                // Burst sparks
                if (phase != "charge") {
                    for (i in 0 until cfg.particles) {
                        val angle = (i.toFloat() / cfg.particles.toFloat()) * 6.283f
                        val dist = (110f + ((i * 37) % 160)) * burstProgress.value * density
                        val px = center.x + cos(angle) * dist
                        val py = center.y + sin(angle) * dist
                        drawCircle(
                            color = meta.color.copy(alpha = (1f - burstProgress.value * 0.7f).coerceIn(0f, 1f)),
                            radius = (2f + (i % 3)) * density,
                            center = Offset(px, py)
                        )
                    }
                }

                if (flashAlpha.value > 0f) {
                    drawRect(color = Color.White.copy(alpha = flashAlpha.value))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(16.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val shakePx = if (phase == "burst" && cfg.shake > 0.4f) 6 else 0
                    Box(modifier = Modifier.offset { IntOffset(shakePx, 0) }) {
                        CodyAvatar(
                            character = character,
                            size = 200.dp,
                            mood = if (colored) CodyMood.EXCITED else CodyMood.SURPRISED,
                            aura = colored,
                            silhouette = !colored
                        )
                    }

                    AnimatedVisibility(
                        visible = colored,
                        enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { 28 }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Text("NEW DISCOVERY", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp, color = Color.White.copy(alpha = 0.5f))
                            Text(character.name, fontFamily = SpaceGroteskFontFamily, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                RarityBadge(rarity = rarity, large = true)
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                ) {
                                    Text(
                                        text = character.trait,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Text(
                                text = "“${character.line}”",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.68f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 300.dp)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (finished) {
                        Button(
                            onClick = onDone,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B1428)),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("reveal_add_to_collection")
                        ) {
                            Text("Add to collection", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else if (canSkip) {
                        OutlinedButton(
                            onClick = {
                                phase = "reveal"
                                colored = true
                                finished = true
                            },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.75f))
                        ) {
                            Icon(Icons.Filled.FastForward, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Skip animation", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
