package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.data.QuestCatalog
import com.example.data.local.AppDatabase
import com.example.engine.SoundPlayer
import com.example.model.IgniteResult
import com.example.model.LessonCompleteResult
import com.example.model.PlayerProfile
import com.example.model.Rarity
import com.example.model.SummonResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameUiState(
    val profile: PlayerProfile? = null,
    val isLoading: Boolean = true,
    val canIgnite: Boolean = false,
    val ownedSet: Set<String> = emptySet()
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(AppDatabase.getInstance(application).playerProfileDao())

    val uiState: StateFlow<GameUiState> = repository.profileFlow
        .map { profile ->
            if (profile != null) {
                SoundPlayer.enabled = profile.soundOn
            }
            GameUiState(
                profile = profile,
                isLoading = profile == null,
                canIgnite = profile != null && profile.lastActiveDate != QuestCatalog.questDayKey(),
                ownedSet = profile?.ownedCharacterIds?.toSet().orEmpty()
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GameUiState()
        )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    suspend fun igniteStreak(): IgniteResult = repository.igniteStreak()

    suspend fun summonCharacter(): Result<SummonResult> = repository.summonCharacter()

    suspend fun markRaritySeen(rarity: Rarity) {
        repository.markRaritySeen(rarity)
    }

    suspend fun startLesson(): Pair<Boolean, PlayerProfile> = repository.startLesson()

    suspend fun completeLesson(lessonId: String, stars: Int): LessonCompleteResult {
        val result = repository.completeLesson(lessonId, stars)
        if (result.rewards.levelUp != null) {
            SoundPlayer.playLevelUp()
        }
        return result
    }

    fun equipCharacter(characterId: String) {
        viewModelScope.launch {
            repository.equipCharacter(characterId).onFailure { err ->
                _toastMessage.value = err.message ?: "Could not equip character"
            }
        }
    }

    fun buyHeart(onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.buyHeart().onFailure { err ->
                val msg = err.message ?: "Could not buy a heart"
                onError(msg)
                _toastMessage.value = msg
            }
        }
    }

    fun updateDisplayName(name: String, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            val clean = name.trim()
            if (clean.isEmpty()) return@launch
            repository.updateSettings(displayName = clean)
            onDone("Name saved.")
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val current = uiState.value.profile?.soundOn ?: true
            repository.updateSettings(soundOn = !current)
        }
    }

    fun claimQuest(questId: String) {
        viewModelScope.launch {
            repository.claimQuest(questId).onSuccess { (_, reward) ->
                val parts = listOfNotNull(
                    reward.coins.takeIf { it > 0 }?.let { "$it coins" },
                    reward.tickets.takeIf { it > 0 }?.let { "$it ticket" }
                )
                SoundPlayer.playCorrect()
                _toastMessage.value = "Reward claimed: ${parts.joinToString(" + ")}"
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "Could not claim this reward"
            }
        }
    }
}
