package com.example.data

import com.example.data.local.PlayerProfileDao
import com.example.data.local.PlayerProfileEntity
import com.example.model.CodyCharacter
import com.example.model.IgniteResult
import com.example.model.LessonCompleteResult
import com.example.model.LessonRewards
import com.example.model.LevelProgress
import com.example.model.LevelUpInfo
import com.example.model.PlayerProfile
import com.example.model.QuestsState
import com.example.model.Rarity
import com.example.model.SummonResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

class GameRepository(private val dao: PlayerProfileDao) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    companion object {
        const val MAX_HEARTS = 5

        fun xpForLevel(level: Int): Int = 120 + (level - 1) * 80

        fun levelProgress(xp: Int): LevelProgress {
            var level = 1
            var remaining = xp.coerceAtLeast(0)
            while (remaining >= xpForLevel(level) && level < 99) {
                remaining -= xpForLevel(level)
                level += 1
            }
            val need = xpForLevel(level)
            val pct = min(100, ((remaining.toDouble() / need.toDouble()) * 100.0).roundToInt())
            return LevelProgress(level = level, into = remaining, need = need, pct = pct)
        }
    }

    val profileFlow: Flow<PlayerProfile?> = dao.observeProfile().map { it?.toDomain() }

    suspend fun ensureInitialized(): PlayerProfile {
        val existing = dao.getProfile()
        if (existing != null) return existing.toDomain()
        val initial = PlayerProfile()
        dao.upsertProfile(initial.toEntity())
        return initial
    }

    private suspend fun save(profile: PlayerProfile): PlayerProfile {
        dao.upsertProfile(profile.toEntity())
        return profile
    }

    suspend fun igniteStreak(): IgniteResult {
        val profile = ensureInitialized()
        val today = QuestCatalog.questDayKey()
        if (profile.lastActiveDate == today) {
            return IgniteResult(
                ignited = false,
                streak = profile.streak,
                ticketsAwarded = 0,
                bonusTickets = 0,
                profile = profile
            )
        }

        val streak = if (profile.lastActiveDate == QuestCatalog.yesterdayKey()) profile.streak + 1 else 1
        val bonus = if (streak % 7 == 0) 1 else 0
        val updated = save(
            profile.copy(
                lastActiveDate = today,
                streak = streak,
                tickets = min(99, profile.tickets + 1 + bonus),
                hearts = MAX_HEARTS
            )
        )
        return IgniteResult(
            ignited = true,
            streak = streak,
            ticketsAwarded = 1 + bonus,
            bonusTickets = bonus,
            profile = updated
        )
    }

    suspend fun summonCharacter(): Result<SummonResult> {
        val profile = ensureInitialized()
        if (profile.tickets < 1) {
            return Result.failure(IllegalStateException("You need a summon ticket — ignite your streak or finish a lesson to earn one."))
        }

        val owned = profile.ownedCharacterIds.toSet()
        val tier = rollTier(profile)
        val character = pickUnowned(tier, owned)
        val totalPulls = profile.totalPulls + 1

        if (character == null) {
            val updated = save(
                profile.copy(
                    totalPulls = totalPulls,
                    coins = profile.coins + 150
                )
            )
            return Result.success(
                SummonResult(character = null, tier = tier, profile = updated, vaultComplete = true)
            )
        }

        val charRank = CharacterCatalog.RARITY_ORDER.indexOf(character.rarity)
        val epicRank = CharacterCatalog.RARITY_ORDER.indexOf(Rarity.EPIC)
        val legRank = CharacterCatalog.RARITY_ORDER.indexOf(Rarity.LEGENDARY)

        val updated = save(
            profile.copy(
                tickets = profile.tickets - 1,
                ownedCharacterIds = profile.ownedCharacterIds + character.id,
                quests = QuestCatalog.bumpQuests(profile.quests, pulls = 1),
                totalPulls = totalPulls,
                pullsSinceEpic = if (charRank >= epicRank) 0 else profile.pullsSinceEpic + 1,
                pullsSinceLegendary = if (charRank >= legRank) 0 else profile.pullsSinceLegendary + 1
            )
        )
        return Result.success(
            SummonResult(character = character, tier = character.rarity, profile = updated, vaultComplete = false)
        )
    }

    private fun rollTier(profile: PlayerProfile): Rarity {
        val epicDue = profile.pullsSinceEpic + 1 >= CharacterCatalog.PITY_EPIC
        val legendaryDue = profile.pullsSinceLegendary + 1 >= CharacterCatalog.PITY_LEGENDARY

        val roll = Random.nextDouble() * 100.0
        var acc = 0.0
        var tier = Rarity.COMMON
        for (key in CharacterCatalog.RARITY_ORDER) {
            acc += CharacterCatalog.rarityMeta(key).odds
            if (roll < acc) {
                tier = key
                break
            }
        }

        val order = CharacterCatalog.RARITY_ORDER
        if (legendaryDue && order.indexOf(tier) < order.indexOf(Rarity.LEGENDARY)) return Rarity.LEGENDARY
        if (epicDue && order.indexOf(tier) < order.indexOf(Rarity.EPIC)) return Rarity.EPIC
        return tier
    }

    private fun pickUnowned(tier: Rarity, owned: Set<String>): CodyCharacter? {
        val order = CharacterCatalog.RARITY_ORDER
        val start = order.indexOf(tier)
        for (i in start downTo 0) {
            val pool = CharacterCatalog.CHARACTERS.filter { it.rarity == order[i] && it.id !in owned }
            if (pool.isNotEmpty()) return pool.random()
        }
        for (i in (start + 1) until order.size) {
            val pool = CharacterCatalog.CHARACTERS.filter { it.rarity == order[i] && it.id !in owned }
            if (pool.isNotEmpty()) return pool.random()
        }
        return null
    }

    suspend fun startLesson(): Pair<Boolean, PlayerProfile> {
        val profile = ensureInitialized()
        if (profile.hearts < 1) return false to profile
        val updated = save(profile.copy(hearts = profile.hearts - 1))
        return true to updated
    }

    suspend fun completeLesson(lessonId: String, stars: Int): LessonCompleteResult {
        val lesson = CurriculumCatalog.lessonById(lessonId)
            ?: throw IllegalArgumentException("Unknown lesson: $lessonId")

        val profile = ensureInitialized()
        val clampedStars = stars.coerceIn(0, 3)
        val firstTime = lesson.id !in profile.completedLessons

        val xpGain = 60 + clampedStars * 15 + if (firstTime) 20 else 5
        val coinGain = 40 + clampedStars * 10

        val chapter = CurriculumCatalog.CHAPTERS.firstOrNull { it.id == lesson.chapterId }
        val chapterIds = chapter?.lessons?.map { it.id }.orEmpty()
        val finishedBefore = chapterIds.count { it in profile.completedLessons }
        val chapterJustCompleted = firstTime && chapter != null && finishedBefore == chapterIds.size - 1
        val ticketGain = if (chapterJustCompleted) 2 else 0

        val levelBefore = levelProgress(profile.xp).level
        val levelAfter = levelProgress(profile.xp + xpGain).level
        val levelBonus = if (levelAfter > levelBefore) 30 * levelAfter else 0

        val nextStars = profile.lessonStars.toMutableMap()
        nextStars[lesson.id] = maxOf(nextStars[lesson.id] ?: 0, clampedStars)

        val updated = save(
            profile.copy(
                xp = profile.xp + xpGain,
                coins = profile.coins + coinGain + levelBonus,
                tickets = min(99, profile.tickets + ticketGain),
                completedLessons = if (firstTime) profile.completedLessons + lesson.id else profile.completedLessons,
                lessonStars = nextStars,
                lastLessonDate = QuestCatalog.questDayKey(),
                quests = QuestCatalog.bumpQuests(
                    profile.quests,
                    lessons = 1,
                    xp = xpGain,
                    perfect = if (clampedStars == 3) 1 else 0
                )
            )
        )

        return LessonCompleteResult(
            profile = updated,
            rewards = LessonRewards(
                xp = xpGain,
                coins = coinGain,
                tickets = ticketGain,
                levelUp = if (levelAfter > levelBefore) LevelUpInfo(levelBefore, levelAfter, levelBonus) else null
            ),
            firstTime = firstTime,
            chapterCompleted = if (chapterJustCompleted) chapter?.title else null
        )
    }

    suspend fun equipCharacter(characterId: String): Result<PlayerProfile> {
        val profile = ensureInitialized()
        if (characterId !in profile.ownedCharacterIds) {
            return Result.failure(IllegalStateException("You have not discovered that character yet"))
        }
        return Result.success(save(profile.copy(equippedCharacterId = characterId)))
    }

    suspend fun buyHeart(): Result<PlayerProfile> {
        val profile = ensureInitialized()
        if (profile.hearts >= MAX_HEARTS) {
            return Result.failure(IllegalStateException("Your hearts are already full"))
        }
        if (profile.coins < 40) {
            return Result.failure(IllegalStateException("Not enough coins"))
        }
        return Result.success(
            save(profile.copy(hearts = min(MAX_HEARTS, profile.hearts + 1), coins = profile.coins - 40))
        )
    }

    suspend fun updateSettings(displayName: String? = null, soundOn: Boolean? = null): PlayerProfile {
        val profile = ensureInitialized()
        val cleanName = displayName?.trim()?.take(24)?.takeIf { it.isNotEmpty() }
        return save(
            profile.copy(
                displayName = cleanName ?: profile.displayName,
                soundOn = soundOn ?: profile.soundOn
            )
        )
    }

    suspend fun markRaritySeen(rarity: Rarity): PlayerProfile {
        val profile = ensureInitialized()
        if (rarity.key in profile.seenRarities) return profile
        return save(profile.copy(seenRarities = profile.seenRarities + rarity.key))
    }

    suspend fun claimQuest(questId: String): Result<Pair<PlayerProfile, com.example.model.QuestReward>> {
        val profile = ensureInitialized()
        val quest = QuestCatalog.ALL_QUESTS.firstOrNull { it.id == questId }
            ?: return Result.failure(IllegalArgumentException("Unknown quest"))

        val quests = QuestCatalog.freshQuests(profile.quests)
        val currentValue = if (quest.isDaily) quests.daily.valueFor(quest.stat) else quests.weekly.valueFor(quest.stat)
        val claimedList = if (quest.isDaily) quests.daily.claimed else quests.weekly.claimed

        if (currentValue < quest.goal) {
            return Result.failure(IllegalStateException("This quest is not finished yet"))
        }
        if (quest.id in claimedList) {
            return Result.failure(IllegalStateException("Already claimed"))
        }

        val updatedQuests = if (quest.isDaily) {
            quests.copy(daily = quests.daily.copy(claimed = quests.daily.claimed + quest.id))
        } else {
            quests.copy(weekly = quests.weekly.copy(claimed = quests.weekly.claimed + quest.id))
        }

        val updatedProfile = save(
            profile.copy(
                quests = updatedQuests,
                coins = profile.coins + quest.reward.coins,
                tickets = min(99, profile.tickets + quest.reward.tickets)
            )
        )
        return Result.success(updatedProfile to quest.reward)
    }

    private fun PlayerProfileEntity.toDomain(): PlayerProfile {
        val owned = runCatching { json.decodeFromString<List<String>>(ownedCharacterIdsJson) }
            .getOrDefault(listOf("cody"))
        val completed = runCatching { json.decodeFromString<List<String>>(completedLessonsJson) }
            .getOrDefault(emptyList())
        val stars = runCatching { json.decodeFromString<Map<String, Int>>(lessonStarsJson) }
            .getOrDefault(emptyMap())
        val seen = runCatching { json.decodeFromString<List<String>>(seenRaritiesJson) }
            .getOrDefault(emptyList())
        val quests = runCatching { json.decodeFromString<QuestsState>(questsJson) }
            .getOrDefault(QuestsState())

        return PlayerProfile(
            id = id,
            displayName = displayName,
            xp = xp,
            coins = coins,
            tickets = tickets,
            hearts = hearts,
            streak = streak,
            ownedCharacterIds = owned,
            equippedCharacterId = equippedCharacterId,
            completedLessons = completed,
            lessonStars = stars,
            pullsSinceEpic = pullsSinceEpic,
            pullsSinceLegendary = pullsSinceLegendary,
            totalPulls = totalPulls,
            seenRarities = seen,
            soundOn = soundOn,
            lastActiveDate = lastActiveDate,
            lastLessonDate = lastLessonDate,
            quests = quests
        )
    }

    private fun PlayerProfile.toEntity(): PlayerProfileEntity = PlayerProfileEntity(
        id = id,
        displayName = displayName,
        xp = xp,
        coins = coins,
        tickets = tickets,
        hearts = hearts,
        streak = streak,
        ownedCharacterIdsJson = json.encodeToString(ownedCharacterIds),
        equippedCharacterId = equippedCharacterId,
        completedLessonsJson = json.encodeToString(completedLessons),
        lessonStarsJson = json.encodeToString(lessonStars),
        pullsSinceEpic = pullsSinceEpic,
        pullsSinceLegendary = pullsSinceLegendary,
        totalPulls = totalPulls,
        seenRaritiesJson = json.encodeToString(seenRarities),
        soundOn = soundOn,
        lastActiveDate = lastActiveDate,
        lastLessonDate = lastLessonDate,
        questsJson = json.encodeToString(quests)
    )
}
