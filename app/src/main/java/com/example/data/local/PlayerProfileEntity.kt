package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: String = "local-profile",
    val displayName: String = "Explorer",
    val xp: Int = 0,
    val coins: Int = 250,
    val tickets: Int = 3,
    val hearts: Int = 5,
    val streak: Int = 1,
    val ownedCharacterIdsJson: String = "[\"cody\"]",
    val equippedCharacterId: String = "cody",
    val completedLessonsJson: String = "[]",
    val lessonStarsJson: String = "{}",
    val pullsSinceEpic: Int = 0,
    val pullsSinceLegendary: Int = 0,
    val totalPulls: Int = 0,
    val seenRaritiesJson: String = "[]",
    val soundOn: Boolean = true,
    val lastActiveDate: String = "",
    val lastLessonDate: String = "",
    val questsJson: String = "{}"
)
