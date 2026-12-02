package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterCatalog
import com.example.data.CurriculumCatalog
import com.example.data.GameRepository
import com.example.engine.ComboEngine
import com.example.engine.ComboState
import com.example.engine.PythonInterpreter
import com.example.engine.SoundPlayer
import com.example.model.CodyCharacter
import com.example.model.CodyMood
import com.example.model.Lesson
import com.example.model.LessonCompleteResult
import com.example.model.LessonQuestion
import com.example.model.PlayerProfile
import com.example.ui.components.CodyAvatar
import com.example.ui.components.QuantumReservoir
import com.example.ui.components.WorldBackdrop
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.CodeEditorBg
import com.example.ui.theme.CodeEditorText
import com.example.ui.theme.CodeText
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.HeartPink
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class LessonStage { INTRO, QUIZ, CODE, COMPLETE }

@Composable
fun LessonScreen(
    lessonId: String,
    profile: PlayerProfile,
    onStartLesson: suspend () -> Pair<Boolean, PlayerProfile>,
    onCompleteLesson: suspend (String, Int) -> LessonCompleteResult,
    onBackToTrail: () -> Unit,
    onOpenProfile: () -> Unit
) {
    BackHandler { onBackToTrail() }

    val lesson = CurriculumCatalog.lessonById(lessonId)
    if (lesson == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("That lesson isn't on the map", fontFamily = SpaceGroteskFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onBackToTrail, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B1428))) {
                        Text("Back to the trail", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    var stage by remember(lessonId) { mutableStateOf(LessonStage.INTRO) }
    var wrongCount by remember(lessonId) { mutableIntStateOf(0) }
    var starting by remember(lessonId) { mutableStateOf(false) }
    var noHearts by remember(lessonId) { mutableStateOf(false) }
    var errorMsg by remember(lessonId) { mutableStateOf("") }
    var result by remember(lessonId) { mutableStateOf<LessonCompleteResult?>(null) }

    val scope = rememberCoroutineScope()
    val progress = GameRepository.levelProgress(profile.xp)
    val hero = CharacterCatalog.characterById(profile.equippedCharacterId)

    fun beginLesson() {
        if (starting) return
        starting = true
        errorMsg = ""
        scope.launch {
            try {
                val (ok, _) = onStartLesson()
                if (!ok) {
                    noHearts = true
                } else {
                    stage = LessonStage.QUIZ
                }
            } catch (err: Throwable) {
                errorMsg = err.message ?: "Could not start this lesson right now."
            } finally {
                starting = false
            }
        }
    }

    fun finishLesson(codeAttempts: Int) {
        val stars = (3 - (wrongCount + codeAttempts).coerceAtMost(2)).coerceAtLeast(1)
        scope.launch {
            try {
                result = onCompleteLesson(lesson.id, stars)
                stage = LessonStage.COMPLETE
            } catch (err: Throwable) {
                errorMsg = err.message ?: "Could not save this lesson. Try again."
            }
        }
    }

    WorldBackdrop(
        world = lesson.world,
        cornerRadius = 0.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onBackToTrail)
                        .testTag("lesson_back_trail")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Trail", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                        Text("Trail", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.75f))
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Hearts", tint = HeartPink, modifier = Modifier.size(15.dp))
                        Text("${profile.hearts}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "CHAPTER ${lesson.chapterNumber} · ${lesson.chapterTitle.uppercase()}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.2.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = lesson.title,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth()) {
                QuantumReservoir(
                    pct = progress.pct,
                    label = "Level ${progress.level} reservoir",
                    value = "${progress.into} / ${progress.need} XP"
                )
            }

            Spacer(Modifier.height(20.dp))

            Box(modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth()) {
                when (stage) {
                    LessonStage.INTRO -> LessonIntroStage(
                        lesson = lesson,
                        starting = starting,
                        noHearts = noHearts,
                        errorMsg = errorMsg,
                        onBegin = ::beginLesson,
                        onOpenProfile = onOpenProfile
                    )
                    LessonStage.QUIZ -> QuizStage(
                        questions = lesson.questions,
                        onDone = { wrongs ->
                            wrongCount = wrongs
                            stage = LessonStage.CODE
                        }
                    )
                    LessonStage.CODE -> CodeLabStage(
                        lesson = lesson,
                        hero = hero,
                        onDone = { attempts -> finishLesson(attempts) }
                    )
                    LessonStage.COMPLETE -> LessonCompleteStage(
                        lesson = lesson,
                        stars = (3 - wrongCount.coerceAtMost(2)).coerceAtLeast(1),
                        result = result,
                        hero = hero,
                        onContinue = onBackToTrail
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LessonIntroStage(
    lesson: Lesson,
    starting: Boolean,
    noHearts: Boolean,
    errorMsg: String,
    onBegin: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(lesson.concept, fontSize = 14.sp, lineHeight = 20.sp, color = Color.White.copy(alpha = 0.78f))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = lesson.code,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = CodeText,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("OUTPUT", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, letterSpacing = 1.6.sp, color = Color.White.copy(alpha = 0.4f))
                    Text(
                        text = lesson.output.replace("\n", " ⏎ "),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }

            if (noHearts) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HeartPink.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, HeartPink.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "You're out of hearts. They refill every day — or refill one now for 40 coins.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFD3DB)
                        )
                        Text(
                            "Open Cody's profile",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.clickable(onClick = onOpenProfile)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onBegin,
                    enabled = !starting,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B1428)),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("lesson_start_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (starting) "Opening..." else "Start lesson · 1 heart", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (errorMsg.isNotEmpty()) {
                Text(errorMsg, fontSize = 12.5.sp, color = Color(0xFFFF8FA3))
            }
        }
    }
}

@Composable
private fun QuizStage(
    questions: List<LessonQuestion>,
    onDone: (Int) -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var wrong by remember { mutableIntStateOf(0) }

    val q = questions[index]
    val answered = selected != null
    val correct = answered && selected == q.answerIndex

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            questions.forEachIndexed { i, _ ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                i < index -> MintSuccess
                                i == index -> AccentCyan.copy(alpha = 0.55f)
                                else -> Color.White.copy(alpha = 0.1f)
                            }
                        )
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "CHECK ${index + 1} OF ${questions.size}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    color = Color.White.copy(alpha = 0.45f)
                )
                Text(
                    text = q.prompt,
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (q.code != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = q.code,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = CodeText,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    q.options.forEachIndexed { i, option ->
                        val isAnswer = answered && i == q.answerIndex
                        val isWrongPick = answered && i == selected && i != q.answerIndex
                        val borderColor = when {
                            isAnswer -> MintSuccess.copy(alpha = 0.65f)
                            isWrongPick -> HeartPink.copy(alpha = 0.55f)
                            else -> Color.White.copy(alpha = 0.12f)
                        }
                        val bgColor = when {
                            isAnswer -> MintSuccess.copy(alpha = 0.12f)
                            isWrongPick -> HeartPink.copy(alpha = 0.1f)
                            else -> Color.White.copy(alpha = 0.04f)
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !answered) {
                                    selected = i
                                    if (i == q.answerIndex) {
                                        SoundPlayer.playCorrect()
                                    } else {
                                        SoundPlayer.playWrong()
                                        wrong += 1
                                    }
                                }
                                .testTag("quiz_option_$i")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.08f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A' + i).toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                    Text(
                                        text = option,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                                if (isAnswer) Icon(Icons.Filled.Check, contentDescription = "Correct", tint = MintSuccess, modifier = Modifier.size(18.dp))
                                if (isWrongPick) Icon(Icons.Filled.Close, contentDescription = "Wrong", tint = HeartPink, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = answered) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (correct) MintSuccess.copy(alpha = 0.09f) else FlameOrange.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, if (correct) MintSuccess.copy(alpha = 0.35f) else FlameOrange.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (correct) "CORRECT" else "ALMOST",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp,
                                color = if (correct) MintSuccess else FlameOrange
                            )
                            Text(q.explain, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.78f))
                            Button(
                                onClick = {
                                    if (index + 1 < questions.size) {
                                        index += 1
                                        selected = null
                                    } else {
                                        onDone(wrong)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B1428)),
                                modifier = Modifier.testTag("quiz_next_button")
                            ) {
                                Text(
                                    text = if (index + 1 < questions.size) "Next check" else "To the code lab",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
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
private fun CodeLabStage(
    lesson: Lesson,
    hero: CodyCharacter,
    onDone: (Int) -> Unit
) {
    val challenge = lesson.challenge
    val engine = remember { ComboEngine() }
    var comboState by remember { mutableStateOf(ComboState()) }
    var codeValue by remember(lesson.id) { mutableStateOf(TextFieldValue(challenge.starter, TextRange(challenge.starter.length))) }
    var output by remember(lesson.id) { mutableStateOf("") }
    var error by remember(lesson.id) { mutableStateOf("") }
    var feedback by remember(lesson.id) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var attempts by remember(lesson.id) { mutableIntStateOf(0) }
    var showHint by remember(lesson.id) { mutableStateOf(false) }
    var passed by remember(lesson.id) { mutableStateOf(false) }

    val flipRotation = remember { Animatable(0f) }
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(comboState.flip) {
        if (comboState.flip > 0) {
            flipRotation.snapTo(0f)
            flipRotation.animateTo(360f, tween(520, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(comboState.flash) {
        if (comboState.flash > 0) {
            flashAlpha.snapTo(0.45f)
            flashAlpha.animateTo(0f, tween(350))
        }
    }
    LaunchedEffect(comboState.shake) {
        if (comboState.shake) {
            delay(480)
            comboState = engine.clearShake(comboState)
        }
    }

    fun insertSnippet(snippet: String) {
        val text = codeValue.text
        val start = codeValue.selection.start.coerceIn(0, text.length)
        val end = codeValue.selection.end.coerceIn(0, text.length)
        val updated = text.substring(0, start) + snippet + text.substring(end)
        val cursor = start + snippet.length
        comboState = engine.onCodeChange(comboState, updated, text)
        codeValue = TextFieldValue(updated, TextRange(cursor))
    }

    val heat = (comboState.energy / 100f).coerceIn(0f, 1f)
    val shakeOffset = if (comboState.shake) 4 else 0

    Column(
        modifier = Modifier.offset { IntOffset(shakeOffset, 0) },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CODE LAB", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp, color = AccentCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = challenge.task,
                            fontFamily = SpaceGroteskFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.graphicsLayer { rotationY = flipRotation.value }) {
                            CodyAvatar(
                                character = hero,
                                size = 50.dp,
                                mood = if (comboState.combo > 8) CodyMood.EXCITED else CodyMood.HAPPY
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                        ) {
                            Text(
                                text = "PYTHON 3",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Code Editor Container with EnergyFX
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CodeEditorBg,
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.15f + heat * 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.dp, Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("main.py", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = Color.White.copy(alpha = 0.4f))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (comboState.combo > 3) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = "COMBO x${comboState.combo}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentCyan
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            codeValue = TextFieldValue(challenge.starter, TextRange(challenge.starter.length))
                                            output = ""
                                            error = ""
                                            feedback = null
                                            passed = false
                                        }
                                        .padding(4.dp)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Reset code", tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(13.dp))
                                    Text("Reset", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.45f))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.02f))
                        ) {
                            // Energy flash & beams Canvas
                            Canvas(modifier = Modifier.matchParentSize()) {
                                if (flashAlpha.value > 0f) {
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            listOf(Color.Transparent, AccentCyan.copy(alpha = flashAlpha.value), PrimaryBlue.copy(alpha = flashAlpha.value * 0.6f), Color.Transparent)
                                        )
                                    )
                                }
                                comboState.beams.forEach { beam ->
                                    val y = size.height * beam.yPercent
                                    drawLine(
                                        brush = Brush.horizontalGradient(listOf(Color.Transparent, AccentCyan, PrimaryBlue, Color.Transparent)),
                                        start = Offset(0f, y),
                                        end = Offset(size.width * 0.7f, y),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                }
                            }

                            BasicTextField(
                                value = codeValue,
                                onValueChange = { next ->
                                    comboState = engine.onCodeChange(comboState, next.text, codeValue.text)
                                    codeValue = next
                                },
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = CodeEditorText
                                ),
                                cursorBrush = SolidColor(AccentCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                                    .height(145.dp)
                                    .testTag("python_code_editor"),
                                decorationBox = { innerTextField ->
                                    if (codeValue.text.isEmpty()) {
                                        Text(
                                            text = "# Write your Python here",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.5.sp,
                                            color = Color.White.copy(alpha = 0.22f)
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }

                        // Mobile quick-insert helper bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Tab" to "    ",
                                "print()" to "print()",
                                "if :" to "if :",
                                "for" to "for i in range():",
                                "()" to "()",
                                "\"\"" to "\"\"",
                                "[]" to "[]",
                                ":" to ":"
                            ).forEach { (label, snippet) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.08f),
                                    modifier = Modifier.clickable { insertSnippet(snippet) }
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = AccentCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val res = PythonInterpreter.runPython(codeValue.text)
                            output = res.output
                            error = res.error.orEmpty()
                            feedback = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.06f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("run_code_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Run", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val res = PythonInterpreter.checkPython(codeValue.text, challenge.expected)
                            output = res.output
                            error = res.error.orEmpty()
                            if (res.passed) {
                                passed = true
                                SoundPlayer.playCorrect()
                                comboState = engine.celebrate(comboState)
                                feedback = true to "That's it — the program does exactly what was asked."
                            } else {
                                attempts += 1
                                SoundPlayer.playWrong()
                                feedback = false to if (res.error != null) {
                                    "Python hit an error — read the message, fix the line, and run again."
                                } else {
                                    "The code runs, but the output isn't quite right yet. Compare it with the goal."
                                }
                            }
                        },
                        enabled = !passed,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (passed) MintSuccess.copy(alpha = 0.22f) else AccentCyan,
                            contentColor = if (passed) MintSuccess else Color(0xFF04101F)
                        ),
                        modifier = Modifier.weight(1f).testTag("check_solution_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (passed) "Solved" else "Check solution", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showHint = !showHint },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = "Hint", modifier = Modifier.size(16.dp))
                    }
                }

                AnimatedVisibility(visible = showHint) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FlameOrange.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = challenge.hint,
                            fontSize = 12.5.sp,
                            color = Color(0xFFFFD2A8),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // CRT Output Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("OUTPUT", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, letterSpacing = 1.5.sp, color = Color.White.copy(alpha = 0.4f))
                            Text(
                                text = "expected: ${challenge.expected.replace("\n", " ⏎ ")}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.3f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.02f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = when {
                                    error.isNotEmpty() -> error
                                    output.isNotEmpty() -> output
                                    else -> "Run your code to see the output."
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.5.sp,
                                color = when {
                                    error.isNotEmpty() -> Color(0xFFFF8FA3)
                                    output.isNotEmpty() -> Color.White.copy(alpha = 0.85f)
                                    else -> Color.White.copy(alpha = 0.28f)
                                }
                            )
                        }
                    }
                }

                feedback?.let { (ok, msg) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (ok) MintSuccess.copy(alpha = 0.1f) else HeartPink.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, if (ok) MintSuccess.copy(alpha = 0.35f) else HeartPink.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            fontSize = 13.sp,
                            color = if (ok) Color(0xFFB9FFE9) else Color(0xFFFFD3DB),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (passed) {
                    Button(
                        onClick = { onDone(attempts) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B1428)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("finish_lesson_button")
                    ) {
                        Text("Finish lesson", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text(
            text = "This sandbox runs a safe Python subset — print, variables, conditions, loops, lists and functions.",
            fontSize = 11.5.sp,
            color = Color.White.copy(alpha = 0.35f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LessonCompleteStage(
    lesson: Lesson,
    stars: Int,
    result: LessonCompleteResult?,
    hero: CodyCharacter,
    onContinue: () -> Unit
) {
    val rewards = result?.rewards
    val confettiAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (stars >= 2) confettiAnim.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (stars >= 2 && confettiAnim.value < 1f) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val colors = listOf(AccentCyan, PrimaryBlue, FlameOrange, Color.White)
                for (i in 0 until 24) {
                    val angle = (i / 24f) * 6.283f
                    val dist = confettiAnim.value * size.minDimension * 0.55f
                    val cx = size.width / 2f + cos(angle) * dist
                    val cy = size.height * 0.35f + sin(angle) * dist + confettiAnim.value * 90f
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = 1f - confettiAnim.value),
                        radius = 5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color(0xE6080D1E),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CodyAvatar(character = hero, size = 140.dp, mood = CodyMood.PROUD, aura = true)
                Text("LESSON COMPLETE", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.2.sp, color = MintSuccess)
                Text(lesson.title, fontFamily = SpaceGroteskFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { i ->
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (stars > i) GoldCoin else Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RewardStatTile(Icons.Filled.Bolt, "XP", "+${rewards?.xp ?: 0}", AccentCyan, Modifier.weight(1f))
                    RewardStatTile(Icons.Filled.MonetizationOn, "COINS", "+${rewards?.coins ?: 0}", GoldCoin, Modifier.weight(1f))
                    RewardStatTile(Icons.Filled.ConfirmationNumber, "TICKETS", "+${rewards?.tickets ?: 0}", FlameOrange, Modifier.weight(1f))
                }

                rewards?.levelUp?.let { lvl ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AccentCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Level up! ${lvl.from} → ${lvl.to}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA5F3FC))
                            Text("+${lvl.bonusCoins} bonus coins", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    }
                }

                result?.chapterCompleted?.let { title ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GoldCoin.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Chapter complete — $title", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFE1A6))
                            Text("Bonus tickets are already in your balance.", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B1428)),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("lesson_complete_continue")
                ) {
                    Text("Back to the trail", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RewardStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.04f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, fontFamily = SpaceGroteskFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = Color.White.copy(alpha = 0.4f))
        }
    }
}
