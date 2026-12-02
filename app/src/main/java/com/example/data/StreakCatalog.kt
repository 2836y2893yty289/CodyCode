package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.FlameTier

object StreakCatalog {
    val FLAME_TIERS = listOf(
        FlameTier(0, "frost", "Frost Ember", Color(0xFFE8FAFF), Color(0xFF7DD3FC), Color(0xFF1D4ED8), Color(0x807DD3FC), 2f),
        FlameTier(3, "ember", "Blue Ember", Color(0xFFD6F4FF), Color(0xFF38BDF8), Color(0xFF1E40AF), Color(0x8C38BDF8), 4f),
        FlameTier(7, "blaze", "Solar Blaze", Color(0xFFFFF3DC), Color(0xFFFB923C), Color(0xFFB42318), Color(0x8CFB923C), 6f),
        FlameTier(14, "plasma", "Plasma Surge", Color(0xFFFFE6FB), Color(0xFFF472B6), Color(0xFF7E22CE), Color(0x99F472B6), 8f),
        FlameTier(21, "radioactive", "Radioactive Core", Color(0xFFF5E9FF), Color(0xFFA855F7), Color(0xFF4C1D95), Color(0xB3A855F7), 11f)
    )

    fun flameTier(streak: Int): FlameTier {
        var tier = FLAME_TIERS.first()
        for (t in FLAME_TIERS) {
            if (streak >= t.minDays) tier = t
        }
        return tier
    }

    fun nextFlameTier(streak: Int): FlameTier? {
        return FLAME_TIERS.firstOrNull { it.minDays > streak }
    }
}
