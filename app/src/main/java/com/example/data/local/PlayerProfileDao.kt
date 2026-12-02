package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = :id LIMIT 1")
    fun observeProfile(id: String = "local-profile"): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = :id LIMIT 1")
    suspend fun getProfile(id: String = "local-profile"): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}
