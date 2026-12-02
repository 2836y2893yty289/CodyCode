package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumCatalog
import com.example.model.ChapterProgress
import com.example.model.Lesson
import com.example.model.PlayerProfile
import com.example.model.WorldType
import com.example.ui.components.WorldBackdrop
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.roundToInt

private data class WorldVisual(val accent: Color, val icon: ImageVector)

private fun worldVisual(world: WorldType): WorldVisual = when (world) {
    WorldType.ELECTRIC -> WorldVisual(Color(0xFF67E8F9), Icons.Filled.Bolt)
    WorldType.FIRE -> WorldVisual(FlameOrange, Icons.Filled.LocalFireDepartment)
    WorldType.ICE -> WorldVisual(Color(0xFF7DD3FC), Icons.Filled.AcUnit)
    WorldType.NATURE -> WorldVisual(Color(0xFF6FE39A), Icons.Filled.Eco)
    WorldType.SPACE -> WorldVisual(Color(0xFFC084FC), Icons.Filled.RocketLaunch)
    WorldType.VOID -> WorldVisual(AccentCyan, Icons.Filled.Code)
}

@Composable
fun AdventureScreen(
    profile: PlayerProfile,
    onOpenLesson: (String) -> Unit
) {
    val completed = profile.completedLessons
    val chapters = CurriculumCatalog.chapterProgress(completed)
    val nextLesson = CurriculumCatalog.nextLessonFor(completed)
    val stars = profile.lessonStars
    val totalStars = stars.values.sum()
    val pct = (completed.size.toFloat() / CurriculumCatalog.TOTAL_LESSONS.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                ) {
                    Text(
                        text = "> ADVENTURE_MODE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.8.sp,
                        color = AccentCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "The Python Trail",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${completed.size} of ${CurriculumCatalog.TOTAL_LESSONS} lessons · $totalStars stars earned",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.58f)
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = pct)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(PrimaryBlue, AccentCyan)))
                    )
                }
            }
        }

        itemsIndexed(chapters, key = { _, cp -> cp.chapter.id }) { idx, cp ->
            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth()) {
                ChapterCard(
                    cp = cp,
                    unlocked = cp.finished > 0 || nextLesson?.chapterId == cp.chapter.id,
                    nextId = nextLesson?.id,
                    stars = stars,
                    completed = completed,
                    isLast = idx == chapters.lastIndex,
                    onOpenLesson = onOpenLesson
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ChapterCard(
    cp: ChapterProgress,
    unlocked: Boolean,
    nextId: String?,
    stars: Map<String, Int>,
    completed: List<String>,
    isLast: Boolean,
    onOpenLesson: (String) -> Unit
) {
    val chapter = cp.chapter
    val visual = worldVisual(chapter.world)
    val accent = visual.accent
    val worldLabel = "world_${chapter.number.toString().padStart(2, '0')}"

    WorldBackdrop(world = chapter.world, cornerRadius = 28.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$worldLabel · ${if (cp.complete) "cleared" else if (unlocked) "active" else "locked"}".uppercase(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp,
                        color = accent.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = chapter.title,
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = chapter.tagline,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.58f)
                    )
                }

                if (unlocked) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${cp.finished}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "/${cp.total}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.35f)
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                chapter.lessons.forEachIndexed { i, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (i < cp.finished) accent else Color.White.copy(alpha = 0.12f))
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(modifier = Modifier.alpha(if (unlocked) 1f else 0.55f)) {
                AdventurePath(
                    lessons = chapter.lessons,
                    completed = completed,
                    nextId = nextId,
                    stars = stars,
                    accent = accent,
                    icon = visual.icon,
                    seed = chapter.number,
                    onOpenLesson = onOpenLesson
                )
            }

            if (cp.complete) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isLast) "PYTHON_MASTERY ACHIEVED" else "WORLD_CLEARED · NEXT WORLD UNLOCKED",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

private val PATH_PATTERN = listOf(0.50f, 0.72f, 0.30f, 0.68f, 0.28f)
private val GLYPHS = listOf("{ }", "def", "[ ]", "()", "print()", "==", "#", "for", "if")

@Composable
private fun AdventurePath(
    lessons: List<Lesson>,
    completed: List<String>,
    nextId: String?,
    stars: Map<String, Int>,
    accent: Color,
    icon: ImageVector,
    seed: Int,
    onOpenLesson: (String) -> Unit
) {
    val stepDp = 122.dp
    val totalHeight = stepDp * (lessons.size - 1) + 108.dp
    val mirror = seed % 2 == 1
    val density = LocalDensity.current

    val nextIndex = lessons.indexOfFirst { it.id == nextId }
    val allDone = lessons.all { it.id in completed }
    val traveledEnd = when {
        nextIndex >= 0 -> nextIndex
        allDone -> lessons.lastIndex
        else -> -1
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val stepPx = with(density) { stepDp.toPx() }
        val topPx = with(density) { 48.dp.toPx() }

        val nodePoints = lessons.mapIndexed { i, lesson ->
            val rawX = PATH_PATTERN[i % PATH_PATTERN.size]
            val xFrac = if (mirror) 1f - rawX else rawX
            Triple(lesson, xFrac * widthPx, topPx + i * stepPx)
        }

        // Floating code glyphs
        for (i in 0 until 3) {
            val glyph = GLYPHS[(seed + i) % GLYPHS.size]
            val xFrac = listOf(0.10f, 0.82f, 0.14f)[i]
            val yDp = 24.dp + stepDp * i * 0.85f
            Text(
                text = glyph,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.offset(x = maxWidth * xFrac, y = yDp)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            fun buildCurve(count: Int): Path {
                val p = Path()
                if (count <= 0) return p
                p.moveTo(nodePoints[0].second, nodePoints[0].third)
                for (i in 1 until count) {
                    val ax = nodePoints[i - 1].second
                    val ay = nodePoints[i - 1].third
                    val bx = nodePoints[i].second
                    val by = nodePoints[i].third
                    val midY = (ay + by) / 2f
                    p.cubicTo(ax, midY, bx, midY, bx, by)
                }
                return p
            }

            drawPath(
                path = buildCurve(nodePoints.size),
                color = Color.White.copy(alpha = 0.14f),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
            if (traveledEnd >= 1) {
                drawPath(
                    path = buildCurve(traveledEnd + 1),
                    color = accent.copy(alpha = 0.85f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        nodePoints.forEachIndexed { i, (lesson, cx, cy) ->
            val state = when {
                lesson.id in completed -> "done"
                lesson.id == nextId -> "current"
                else -> "locked"
            }
            val nodeSize = if (state == "current") 74.dp else 62.dp
            val halfPx = with(density) { (nodeSize / 2).toPx() }
            LessonNodeItem(
                lesson = lesson,
                index = i,
                state = state,
                stars = stars[lesson.id] ?: 0,
                accent = accent,
                icon = icon,
                onClick = { if (state != "locked") onOpenLesson(lesson.id) },
                modifier = Modifier.offset {
                    IntOffset((cx - halfPx).roundToInt(), (cy - halfPx).roundToInt())
                }
            )
        }
    }
}

@Composable
private fun LessonNodeItem(
    lesson: Lesson,
    index: Int,
    state: String,
    stars: Int,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val current = state == "current"
    val done = state == "done"
    val locked = state == "locked"
    val size = if (current) 74.dp else 62.dp

    val transition = rememberInfiniteTransition(label = "nodePulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .testTag("lesson_node_${lesson.id}"),
            contentAlignment = Alignment.Center
        ) {
            if (current) {
                Box(
                    modifier = Modifier
                        .size(size + 18.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(accent.copy(alpha = pulseAlpha), Color.Transparent)))
                )
            }

            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(
                        if (done) Brush.linearGradient(listOf(accent, accent.copy(alpha = 0.65f)))
                        else Brush.linearGradient(listOf(Color(0xF5121A2E), Color(0xFA060914)))
                    )
                    .border(
                        width = 2.dp,
                        color = when {
                            done -> Color.White.copy(alpha = 0.55f)
                            current -> accent
                            else -> Color.White.copy(alpha = 0.14f)
                        },
                        shape = CircleShape
                    )
                    .clickable(enabled = !locked, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        done -> Color(0xFF04101F)
                        locked -> Color.White.copy(alpha = 0.3f)
                        else -> Color.White
                    }
                )
            }

            // World icon badge bottom-right
            Surface(
                shape = CircleShape,
                color = Color(0xFF080D1A),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (locked) Color.White.copy(alpha = 0.35f) else accent,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Done / Lock badge top-right
            if (done || locked) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF080D1A),
                    border = BorderStroke(1.dp, if (done) accent else Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (done) Icons.Filled.Check else Icons.Filled.Lock,
                            contentDescription = if (done) "Completed" else "Locked",
                            tint = if (done) accent else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        if (done && stars > 0) {
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { s ->
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (stars > s) GoldCoin else Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        if (current) {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.clickable(onClick = onClick)
            ) {
                Text(
                    text = "> start_lesson",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}
