package com.example.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class Rarity(val key: String) {
    COMMON("common"),
    SPECIAL("special"),
    RARE("rare"),
    EPIC("epic"),
    LEGENDARY("legendary"),
    MYTHIC("mythic");

    companion object {
        fun fromKey(key: String): Rarity = entries.firstOrNull { it.key == key } ?: COMMON
    }
}

enum class RevealSoundKind { SOFT, BRIGHT, EPIC, LEGENDARY, MYTHIC }

data class RevealConfig(
    val chargeMs: Long,
    val burstMs: Long,
    val holdMs: Long,
    val shake: Float,
    val particles: Int,
    val sound: RevealSoundKind
)

data class RarityMeta(
    val rarity: Rarity,
    val label: String,
    val odds: Double,
    val color: Color,
    val edgeColor: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val stars: Int,
    val reveal: RevealConfig
)

enum class CharacterAccessory {
    ANTENNA, SPROUT, SCARF, HEADPHONES, HALO, ORBIT, VISOR, HORNS, CROWN, HOOD, WINGS
}

enum class CodyMood {
    HAPPY, EXCITED, PROUD, THINKING, SURPRISED, ENCOURAGING
}

data class CodyCharacter(
    val id: String,
    val name: String,
    val rarity: Rarity,
    val colorA: Color,
    val colorB: Color,
    val glowColor: Color,
    val accessory: CharacterAccessory,
    val trait: String,
    val line: String
)

enum class WorldType(val key: String) {
    ELECTRIC("electric"),
    FIRE("fire"),
    ICE("ice"),
    NATURE("nature"),
    SPACE("space"),
    VOID("void");

    companion object {
        fun fromKey(key: String): WorldType = entries.firstOrNull { it.key == key } ?: VOID
    }
}

data class LessonQuestion(
    val prompt: String,
    val code: String? = null,
    val options: List<String>,
    val answerIndex: Int,
    val explain: String
)

data class CodeChallenge(
    val task: String,
    val starter: String,
    val expected: String,
    val hint: String
)

data class Lesson(
    val id: String,
    val chapterId: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val world: WorldType,
    val title: String,
    val summary: String,
    val concept: String,
    val code: String,
    val output: String,
    val questions: List<LessonQuestion>,
    val challenge: CodeChallenge
)

data class Chapter(
    val id: String,
    val number: Int,
    val title: String,
    val world: WorldType,
    val tagline: String,
    val lessons: List<Lesson>
)

data class ChapterProgress(
    val chapter: Chapter,
    val finished: Int,
    val total: Int,
    val complete: Boolean
)

data class FlameTier(
    val minDays: Int,
    val key: String,
    val label: String,
    val core: Color,
    val mid: Color,
    val edge: Color,
    val glow: Color,
    val distort: Float
)

data class QuestReward(
    val coins: Int = 0,
    val tickets: Int = 0
)

data class QuestDefinition(
    val id: String,
    val title: String,
    val stat: String,
    val goal: Int,
    val reward: QuestReward,
    val isDaily: Boolean
)

@Serializable
data class DailyQuestBucket(
    val lessons: Int = 0,
    val xp: Int = 0,
    val perfect: Int = 0,
    val claimed: List<String> = emptyList()
) {
    fun valueFor(stat: String): Int = when (stat) {
        "lessons" -> lessons
        "xp" -> xp
        "perfect" -> perfect
        else -> 0
    }
}

@Serializable
data class WeeklyQuestBucket(
    val lessons: Int = 0,
    val xp: Int = 0,
    val pulls: Int = 0,
    val claimed: List<String> = emptyList()
) {
    fun valueFor(stat: String): Int = when (stat) {
        "lessons" -> lessons
        "xp" -> xp
        "pulls" -> pulls
        else -> 0
    }
}

@Serializable
data class QuestsState(
    val day: String = "",
    val week: String = "",
    val daily: DailyQuestBucket = DailyQuestBucket(),
    val weekly: WeeklyQuestBucket = WeeklyQuestBucket()
)

data class PlayerProfile(
    val id: String = "local-profile",
    val displayName: String = "Explorer",
    val xp: Int = 0,
    val coins: Int = 250,
    val tickets: Int = 3,
    val hearts: Int = 5,
    val streak: Int = 1,
    val ownedCharacterIds: List<String> = listOf("cody"),
    val equippedCharacterId: String = "cody",
    val completedLessons: List<String> = emptyList(),
    val lessonStars: Map<String, Int> = emptyMap(),
    val pullsSinceEpic: Int = 0,
    val pullsSinceLegendary: Int = 0,
    val totalPulls: Int = 0,
    val seenRarities: List<String> = emptyList(),
    val soundOn: Boolean = true,
    val lastActiveDate: String = "",
    val lastLessonDate: String = "",
    val quests: QuestsState = QuestsState()
)

data class LevelProgress(
    val level: Int,
    val into: Int,
    val need: Int,
    val pct: Int
)

data class LevelUpInfo(
    val from: Int,
    val to: Int,
    val bonusCoins: Int
)

data class LessonRewards(
    val xp: Int,
    val coins: Int,
    val tickets: Int,
    val levelUp: LevelUpInfo? = null
)

data class LessonCompleteResult(
    val profile: PlayerProfile,
    val rewards: LessonRewards,
    val firstTime: Boolean,
    val chapterCompleted: String? = null
)

data class IgniteResult(
    val ignited: Boolean,
    val streak: Int,
    val ticketsAwarded: Int,
    val bonusTickets: Int,
    val profile: PlayerProfile
)

data class SummonResult(
    val character: CodyCharacter?,
    val tier: Rarity,
    val profile: PlayerProfile,
    val vaultComplete: Boolean
)
