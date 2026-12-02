package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.CurriculumCatalog
import com.example.data.GameRepository
import com.example.model.CodyCharacter
import com.example.model.CodyMood
import com.example.model.IgniteResult
import com.example.model.Lesson
import com.example.model.PlayerProfile
import com.example.ui.components.CodyAvatar
import com.example.ui.components.IgnitionRitual
import com.example.ui.components.RarityBadge
import com.example.ui.components.WorldBackdrop
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CodeText
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun HomeScreen(
    profile: PlayerProfile,
    canIgnite: Boolean,
    onIgnite: suspend () -> IgniteResult,
    onOpenLesson: (String) -> Unit,
    onOpenAdventure: () -> Unit,
    onOpenSummon: () -> Unit,
    onOpenCollection: () -> Unit
) {
    val completed = profile.completedLessons
    val nextLesson = CurriculumCatalog.nextLessonFor(completed)
    val owned = profile.ownedCharacterIds
    val latest = owned.takeLast(4).reversed()
    val hero = CharacterCatalog.characterById(profile.equippedCharacterId)
    val progress = GameRepository.levelProgress(profile.xp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                HomeHeroCard(
                    profile = profile,
                    hero = hero,
                    nextLesson = nextLesson,
                    level = progress.level,
                    intoXp = progress.into,
                    needXp = progress.need,
                    pct = progress.pct,
                    onContinue = {
                        if (nextLesson != null) onOpenLesson(nextLesson.id) else onOpenAdventure()
                    },
                    onSummon = onOpenSummon
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                IgnitionRitual(
                    streak = profile.streak,
                    canIgnite = canIgnite,
                    onIgnite = onIgnite
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                NextLessonCard(
                    lesson = nextLesson,
                    completedCount = completed.size,
                    onStartLesson = onOpenLesson,
                    onOpenAdventure = onOpenAdventure
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                CollectionSummaryCard(
                    ownedIds = owned,
                    onOpenCollection = onOpenCollection
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                RecentDiscoveriesCard(
                    latestIds = latest,
                    onOpenCollection = onOpenCollection
                )
            }
        }

        item {
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                CodyTipCard(
                    hero = hero,
                    nextLesson = nextLesson
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LevelRing(level: Int, pct: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(92.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawArc(
                color = Color.White.copy(alpha = 0.12f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke)
            )
            drawArc(
                brush = Brush.linearGradient(listOf(PrimaryBlue, AccentCyan, FlameOrange)),
                startAngle = -90f,
                sweepAngle = (360f * pct) / 100f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LEVEL",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
                color = Color.White.copy(alpha = 0.45f)
            )
            Text(
                text = "$level",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun HomeHeroCard(
    profile: PlayerProfile,
    hero: CodyCharacter,
    nextLesson: Lesson?,
    level: Int,
    intoXp: Int,
    needXp: Int,
    pct: Int,
    onContinue: () -> Unit,
    onSummon: () -> Unit
) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF142147), Color(0xFF0A1026))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFFF9A3C),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${profile.streak}-DAY STREAK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                LevelRing(level = level, pct = pct)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back,\n${profile.displayName}",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (nextLesson != null) {
                            "Next up: ${nextLesson.title} in ${nextLesson.chapterTitle}. One lesson, real Python."
                        } else {
                            "Your adventure is complete — every lesson mastered. Time to collect them all."
                        },
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = Color.White.copy(alpha = 0.68f)
                    )
                }
                Spacer(Modifier.width(12.dp))
                CodyAvatar(
                    character = hero,
                    size = 118.dp,
                    mood = CodyMood.HAPPY,
                    aura = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF160F38)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("home_continue_quest")
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (nextLesson != null) "Continue quest" else "Open adventure",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                }

                OutlinedButton(
                    onClick = onSummon,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White.copy(alpha = 0.08f),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("home_summon_cta")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFA5F3FC), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Summon · ${profile.tickets}",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (pct / 100f).coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(PrimaryBlue, AccentCyan, FlameOrange)))
                    )
                }
                Text(
                    text = "$intoXp / $needXp XP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun NextLessonCard(
    lesson: Lesson?,
    completedCount: Int,
    onStartLesson: (String) -> Unit,
    onOpenAdventure: () -> Unit
) {
    if (lesson == null) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ADVENTURE", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp, color = Color.White.copy(alpha = 0.45f))
                Text("Every world conquered", fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Revisit any chapter to sharpen your skills.", fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.6f))
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAdventure)
                        .padding(vertical = 4.dp)
                ) {
                    Text("Open the map", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
                }
            }
        }
        return
    }

    WorldBackdrop(world = lesson.world, cornerRadius = 26.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHAPTER ${lesson.chapterNumber} · ${lesson.chapterTitle.uppercase()}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.6.sp,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lesson.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = lesson.summary,
                        fontSize = 13.5.sp,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Text(
                        text = "$completedCount/${CurriculumCatalog.TOTAL_LESSONS}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    lesson.code.split("\n").take(3).forEachIndexed { idx, line ->
                        Row {
                            Text(
                                text = "${idx + 1} ",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.28f)
                            )
                            Text(
                                text = line,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = CodeText
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onStartLesson(lesson.id) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF160F38)),
                modifier = Modifier.testTag("home_start_lesson")
            ) {
                Text("Start lesson", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun CollectionSummaryCard(
    ownedIds: List<String>,
    onOpenCollection: () -> Unit
) {
    val ownedSet = ownedIds.toSet()
    val pct = ((ownedSet.size.toDouble() / CharacterCatalog.TOTAL_CHARACTERS) * 100).toInt()

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CODY COLLECTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = Color.White.copy(alpha = 0.45f))
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("${ownedSet.size}", fontFamily = SpaceGroteskFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(" / ${CharacterCatalog.TOTAL_CHARACTERS}", fontFamily = SpaceGroteskFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.35f))
                    }
                    Text("$pct% discovered — no duplicates, ever.", fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    if (ownedIds.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White.copy(alpha = 0.35f), modifier = Modifier.size(16.dp))
                            }
                        }
                    } else {
                        ownedIds.takeLast(3).forEach { id ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CodyAvatar(character = CharacterCatalog.characterById(id), size = 40.dp, floatAnim = false)
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterCatalog.RARITY_LIST.forEach { meta ->
                    val count = ownedIds.count { CharacterCatalog.characterById(it).rarity == meta.rarity }
                    val total = CharacterCatalog.charactersByRarity(meta.rarity).size.coerceAtLeast(1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = meta.label.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = meta.color,
                            modifier = Modifier.width(74.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = (count.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(meta.color)
                            )
                        }
                        Text(
                            text = "$count/$total",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.48f),
                            modifier = Modifier.width(34.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCollection)
                    .padding(vertical = 4.dp)
            ) {
                Text("Open album", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun RecentDiscoveriesCard(
    latestIds: List<String>,
    onOpenCollection: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent discoveries", fontFamily = SpaceGroteskFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = "View album",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenCollection)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            if (latestIds.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White.copy(alpha = 0.3f))
                        Spacer(Modifier.height(6.dp))
                        Text("No characters yet — your first summon is waiting.", fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.55f))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    latestIds.forEach { id ->
                        val c = CharacterCatalog.characterById(id)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenCollection)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CodyAvatar(character = c, size = 64.dp, mood = CodyMood.HAPPY)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = c.name,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = c.trait.uppercase(),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp,
                                    color = c.glowColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodyTipCard(hero: CodyCharacter, nextLesson: Lesson?) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF140D33),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CodyAvatar(character = hero, size = 68.dp, mood = CodyMood.EXCITED)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(hero.name, fontFamily = SpaceGroteskFontFamily, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    RarityBadge(rarity = hero.rarity, showStars = false)
                }
                Text(
                    text = "“${nextLesson?.concept ?: "You finished the whole quest. Try a legendary summon — the odds are real."}”",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}
