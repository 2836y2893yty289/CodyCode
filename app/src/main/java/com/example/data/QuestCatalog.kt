package com.example.data

import com.example.model.DailyQuestBucket
import com.example.model.QuestDefinition
import com.example.model.QuestReward
import com.example.model.QuestsState
import com.example.model.WeeklyQuestBucket
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

object QuestCatalog {
    val QUEST_ZONE: ZoneId = ZoneId.of("Asia/Jerusalem")

    val DAILY_QUESTS = listOf(
        QuestDefinition("d-lesson", "Finish a lesson", "lessons", 1, QuestReward(coins = 40), isDaily = true),
        QuestDefinition("d-xp", "Earn 150 XP", "xp", 150, QuestReward(coins = 50), isDaily = true),
        QuestDefinition("d-perfect", "Get 3 stars on a lesson", "perfect", 1, QuestReward(coins = 60), isDaily = true)
    )

    val WEEKLY_QUESTS = listOf(
        QuestDefinition("w-lessons", "Finish 5 lessons", "lessons", 5, QuestReward(coins = 150), isDaily = false),
        QuestDefinition("w-xp", "Earn 800 XP", "xp", 800, QuestReward(coins = 150), isDaily = false),
        QuestDefinition("w-pulls", "Summon 2 characters", "pulls", 2, QuestReward(tickets = 1), isDaily = false)
    )

    val ALL_QUESTS = DAILY_QUESTS + WEEKLY_QUESTS

    fun questDayKey(now: ZonedDateTime = ZonedDateTime.now(QUEST_ZONE)): String {
        return now.toLocalDate().toString()
    }

    fun yesterdayKey(now: ZonedDateTime = ZonedDateTime.now(QUEST_ZONE)): String {
        return now.toLocalDate().minusDays(1).toString()
    }

    fun weekKey(now: ZonedDateTime = ZonedDateTime.now(QUEST_ZONE)): String {
        val monday: LocalDate = now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return monday.toString()
    }

    fun freshQuests(q: QuestsState?): QuestsState {
        val day = questDayKey()
        val week = weekKey()
        val d = if (q?.day == day) q.daily else DailyQuestBucket()
        val w = if (q?.week == week) q.weekly else WeeklyQuestBucket()
        return QuestsState(day = day, week = week, daily = d, weekly = w)
    }

    fun bumpQuests(
        q: QuestsState?,
        lessons: Int = 0,
        xp: Int = 0,
        perfect: Int = 0,
        pulls: Int = 0
    ): QuestsState {
        val x = freshQuests(q)
        return x.copy(
            daily = x.daily.copy(
                lessons = x.daily.lessons + lessons,
                xp = x.daily.xp + xp,
                perfect = x.daily.perfect + perfect
            ),
            weekly = x.weekly.copy(
                lessons = x.weekly.lessons + lessons,
                xp = x.weekly.xp + xp,
                pulls = x.weekly.pulls + pulls
            )
        )
    }
}
