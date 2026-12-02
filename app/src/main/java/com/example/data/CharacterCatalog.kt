package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.CharacterAccessory
import com.example.model.CodyCharacter
import com.example.model.Rarity
import com.example.model.RarityMeta
import com.example.model.RevealConfig
import com.example.model.RevealSoundKind

object CharacterCatalog {
    const val PITY_EPIC = 10
    const val PITY_LEGENDARY = 30

    val RARITY_ORDER = listOf(
        Rarity.COMMON,
        Rarity.SPECIAL,
        Rarity.RARE,
        Rarity.EPIC,
        Rarity.LEGENDARY,
        Rarity.MYTHIC
    )

    val RARITIES: Map<Rarity, RarityMeta> = mapOf(
        Rarity.COMMON to RarityMeta(
            rarity = Rarity.COMMON,
            label = "Common",
            odds = 50.0,
            color = Color(0xFF9FB0D4),
            edgeColor = Color(0x8C9FB0D4),
            gradientStart = Color(0xFF3B4664),
            gradientEnd = Color(0xFF1B2338),
            stars = 1,
            reveal = RevealConfig(500L, 380L, 800L, 0f, 14, RevealSoundKind.SOFT)
        ),
        Rarity.SPECIAL to RarityMeta(
            rarity = Rarity.SPECIAL,
            label = "Special",
            odds = 25.0,
            color = Color(0xFF5BD6FF),
            edgeColor = Color(0x995BD6FF),
            gradientStart = Color(0xFF0D5B7A),
            gradientEnd = Color(0xFF0B2C4A),
            stars = 2,
            reveal = RevealConfig(650L, 450L, 950L, 0.2f, 22, RevealSoundKind.BRIGHT)
        ),
        Rarity.RARE to RarityMeta(
            rarity = Rarity.RARE,
            label = "Rare",
            odds = 15.0,
            color = Color(0xFF7C8CFF),
            edgeColor = Color(0xA67C8CFF),
            gradientStart = Color(0xFF2C3489),
            gradientEnd = Color(0xFF141A49),
            stars = 3,
            reveal = RevealConfig(800L, 520L, 1100L, 0.35f, 30, RevealSoundKind.BRIGHT)
        ),
        Rarity.EPIC to RarityMeta(
            rarity = Rarity.EPIC,
            label = "Epic",
            odds = 7.0,
            color = Color(0xFFC86BFF),
            edgeColor = Color(0xB3C86BFF),
            gradientStart = Color(0xFF5B1E8F),
            gradientEnd = Color(0xFF26104A),
            stars = 4,
            reveal = RevealConfig(1000L, 620L, 1250L, 0.5f, 40, RevealSoundKind.EPIC)
        ),
        Rarity.LEGENDARY to RarityMeta(
            rarity = Rarity.LEGENDARY,
            label = "Legendary",
            odds = 2.5,
            color = Color(0xFFFFB33E),
            edgeColor = Color(0xBFFFB33E),
            gradientStart = Color(0xFF8A4A06),
            gradientEnd = Color(0xFF3A1C05),
            stars = 5,
            reveal = RevealConfig(1250L, 760L, 1500L, 0.7f, 56, RevealSoundKind.LEGENDARY)
        ),
        Rarity.MYTHIC to RarityMeta(
            rarity = Rarity.MYTHIC,
            label = "Mythic",
            odds = 0.5,
            color = Color(0xFFFF4FA3),
            edgeColor = Color(0xD9FF4FA3),
            gradientStart = Color(0xFFFF4FA3),
            gradientEnd = Color(0xFF5BF0C8),
            stars = 6,
            reveal = RevealConfig(1600L, 1000L, 1900L, 1.0f, 78, RevealSoundKind.MYTHIC)
        )
    )

    val RARITY_LIST: List<RarityMeta> = RARITY_ORDER.map { RARITIES.getValue(it) }

    fun rarityMeta(rarity: Rarity): RarityMeta = RARITIES[rarity] ?: RARITIES.getValue(Rarity.COMMON)

    val CHARACTERS: List<CodyCharacter> = listOf(
        // Common (12)
        CodyCharacter("cody", "Cody", Rarity.COMMON, Color(0xFF58E6D0), Color(0xFF1FA8C9), Color(0xFF9DFFE9), CharacterAccessory.ANTENNA, "Curious", "Every great coder starts with one small print()."),
        CodyCharacter("mint", "Mint Cody", Rarity.COMMON, Color(0xFF66E5C2), Color(0xFF159B92), Color(0xFFC9FFF1), CharacterAccessory.SPROUT, "Fresh", "Clean code smells like mint."),
        CodyCharacter("peach", "Peach Cody", Rarity.COMMON, Color(0xFFFFBF9F), Color(0xFFEF806F), Color(0xFFFFE3D4), CharacterAccessory.SCARF, "Warm", "Soft colours, sharp logic."),
        CodyCharacter("lemon", "Lemon Cody", Rarity.COMMON, Color(0xFFFFF08A), Color(0xFFE8B52C), Color(0xFFFFFBD0), CharacterAccessory.ANTENNA, "Zesty", "Squeeze the bug, keep the juice."),
        CodyCharacter("sky", "Sky Cody", Rarity.COMMON, Color(0xFF9DE5FF), Color(0xFF4D9DE0), Color(0xFFE0F8FF), CharacterAccessory.HEADPHONES, "Daydreamer", "Loop like a cloud: light and endless."),
        CodyCharacter("berry", "Berry Cody", Rarity.COMMON, Color(0xFFFF9FC7), Color(0xFFCF4C91), Color(0xFFFFD9E8), CharacterAccessory.SPROUT, "Sweet", "Sweet syntax, no sugar crash."),
        CodyCharacter("leaf", "Leaf Cody", Rarity.COMMON, Color(0xFFA7EC91), Color(0xFF3A9C58), Color(0xFFDCFFD2), CharacterAccessory.SPROUT, "Patient", "Grow one function at a time."),
        CodyCharacter("lilac", "Lilac Cody", Rarity.COMMON, Color(0xFFC6A8FF), Color(0xFF8055CC), Color(0xFFECDCFF), CharacterAccessory.HALO, "Calm", "Breathe. Then debug."),
        CodyCharacter("coral", "Coral Cody", Rarity.COMMON, Color(0xFFFF9F8D), Color(0xFFDF594F), Color(0xFFFFDCD4), CharacterAccessory.SCARF, "Bold", "Reef-deep recursion, no fear."),
        CodyCharacter("ocean", "Ocean Cody", Rarity.COMMON, Color(0xFF67D5E7), Color(0xFF246FBA), Color(0xFFD4F7FF), CharacterAccessory.HEADPHONES, "Steady", "Waves repeat. So do good loops."),
        CodyCharacter("sand", "Sand Cody", Rarity.COMMON, Color(0xFFEAC28D), Color(0xFFAA7141), Color(0xFFFFE9C7), CharacterAccessory.ANTENNA, "Grounded", "Build castles, then refactor them."),
        CodyCharacter("cloud", "Cloud Cody", Rarity.COMMON, Color(0xFFE8F5FF), Color(0xFF9AB6D8), Color(0xFFFFFFFF), CharacterAccessory.HALO, "Gentle", "Float above the stack trace."),

        // Special (10)
        CodyCharacter("comet", "Comet Cody", Rarity.SPECIAL, Color(0xFF8BDFFF), Color(0xFF426FE0), Color(0xFFD6F2FF), CharacterAccessory.ORBIT, "Fast", "One pass, one perfect line."),
        CodyCharacter("bubble", "Bubble Cody", Rarity.SPECIAL, Color(0xFFFF9BD7), Color(0xFFA44FE5), Color(0xFFFFD6F5), CharacterAccessory.HALO, "Playful", "Pop the bug before it pops you."),
        CodyCharacter("neon", "Neon Cody", Rarity.SPECIAL, Color(0xFF87FFDC), Color(0xFF16B79A), Color(0xFFC6FFF2), CharacterAccessory.VISOR, "Electric", "Turn the lights on in the code."),
        CodyCharacter("lava", "Lava Cody", Rarity.SPECIAL, Color(0xFFFF9B63), Color(0xFFC93339), Color(0xFFFFD3B0), CharacterAccessory.HORNS, "Fierce", "Hot takes only, cold logic."),
        CodyCharacter("glacier", "Glacier Cody", Rarity.SPECIAL, Color(0xFFC4F5FF), Color(0xFF4C9ED1), Color(0xFFECFCFF), CharacterAccessory.CROWN, "Composed", "Freeze the frame, find the flaw."),
        CodyCharacter("sunset", "Sunset Cody", Rarity.SPECIAL, Color(0xFFFFC27A), Color(0xFFEC5B84), Color(0xFFFFE6C2), CharacterAccessory.SCARF, "Warm-hearted", "Golden hour is prime coding hour."),
        CodyCharacter("toxic", "Toxic Cody", Rarity.SPECIAL, Color(0xFFC9FF76), Color(0xFF56A832), Color(0xFFEAFFC4), CharacterAccessory.VISOR, "Mischievous", "A little acid makes tests pass."),
        CodyCharacter("plasma", "Plasma Cody", Rarity.SPECIAL, Color(0xFFD2A0FF), Color(0xFF743ED0), Color(0xFFECD6FF), CharacterAccessory.ORBIT, "Restless", "Charge the loop, release the result."),
        CodyCharacter("aqua", "Aqua Cody", Rarity.SPECIAL, Color(0xFF7FF5EC), Color(0xFF278BB9), Color(0xFFD4FFFB), CharacterAccessory.SPROUT, "Fluid", "Flow through the edge cases."),
        CodyCharacter("candy", "Candy Cody", Rarity.SPECIAL, Color(0xFFFFACD0), Color(0xFFD75B9A), Color(0xFFFFDCEA), CharacterAccessory.HEADPHONES, "Bubbly", "Sugar for the brain, structure for the code."),

        // Rare (9)
        CodyCharacter("cyber", "Cyber Cody", Rarity.RARE, Color(0xFF8D6BFF), Color(0xFF3B2FD1), Color(0xFFC6B8FF), CharacterAccessory.VISOR, "Analytical", "I see the matrix in every loop."),
        CodyCharacter("circuit", "Circuit Cody", Rarity.RARE, Color(0xFF7CF1ED), Color(0xFF2477A8), Color(0xFFC9FFFD), CharacterAccessory.VISOR, "Precise", "Every trace leads somewhere."),
        CodyCharacter("shadow", "Shadow Cody", Rarity.RARE, Color(0xFF9290C8), Color(0xFF28254D), Color(0xFFC3C0FF), CharacterAccessory.HOOD, "Quiet", "Bugs hide in the dark. So do I."),
        CodyCharacter("aurora", "Aurora Cody", Rarity.RARE, Color(0xFF9BFFCF), Color(0xFF5269C9), Color(0xFFD8FFE9), CharacterAccessory.HALO, "Serene", "Light follows the right algorithm."),
        CodyCharacter("storm", "Storm Cody", Rarity.RARE, Color(0xFFB4C7E8), Color(0xFF4A587E), Color(0xFFE3EDFF), CharacterAccessory.WINGS, "Forceful", "One thunderclap, one refactor."),
        CodyCharacter("ember", "Ember Cody", Rarity.RARE, Color(0xFFFF9D72), Color(0xFF8E263A), Color(0xFFFFD0B8), CharacterAccessory.HORNS, "Determined", "Small sparks start big engines."),
        CodyCharacter("prism", "Prism Cody", Rarity.RARE, Color(0xFFF6A9FF), Color(0xFF6B61D8), Color(0xFFFBD8FF), CharacterAccessory.CROWN, "Inventive", "One input, a thousand colours."),
        CodyCharacter("forest", "Forest Cody", Rarity.RARE, Color(0xFF8BD18E), Color(0xFF1E6948), Color(0xFFD6FFD9), CharacterAccessory.SPROUT, "Rooted", "Deep roots, deep recursion."),
        CodyCharacter("frost", "Frost Cody", Rarity.RARE, Color(0xFFB7F2FF), Color(0xFF5D93D8), Color(0xFFE6FBFF), CharacterAccessory.CROWN, "Sharp", "Cool head, crisp output."),

        // Epic (8)
        CodyCharacter("ruby", "Ruby Cody", Rarity.EPIC, Color(0xFFFF6B81), Color(0xFFB3123A), Color(0xFFFFC2CB), CharacterAccessory.HORNS, "Fearless", "Cut through the noise."),
        CodyCharacter("golden", "Golden Cody", Rarity.EPIC, Color(0xFFFFD54A), Color(0xFFE08A00), Color(0xFFFFF2B8), CharacterAccessory.CROWN, "Triumphant", "Standards so high they shine."),
        CodyCharacter("samurai", "Samurai Cody", Rarity.EPIC, Color(0xFFFF7C88), Color(0xFF771D43), Color(0xFFFFC0C8), CharacterAccessory.HOOD, "Disciplined", "One clean cut beats ten hacks."),
        CodyCharacter("wizard", "Wizard Cody", Rarity.EPIC, Color(0xFFB99BFF), Color(0xFF5738A8), Color(0xFFE0D2FF), CharacterAccessory.HOOD, "Wise", "A spell is just a well-named function."),
        CodyCharacter("astronaut", "Astronaut Cody", Rarity.EPIC, Color(0xFFD9E7FF), Color(0xFF637B9F), Color(0xFFF0F6FF), CharacterAccessory.VISOR, "Explorer", "Gravity is optional. Bugs are not."),
        CodyCharacter("dragon", "Dragon Cody", Rarity.EPIC, Color(0xFFA9E777), Color(0xFF28724D), Color(0xFFD9FFBE), CharacterAccessory.WINGS, "Powerful", "Breathe fire on the stack trace."),
        CodyCharacter("cyberpunk", "Cyberpunk Cody", Rarity.EPIC, Color(0xFFFF7DD2), Color(0xFF492D9F), Color(0xFFFFC4EA), CharacterAccessory.VISOR, "Rebellious", "Neon in, logic out."),
        CodyCharacter("phoenix", "Phoenix Cody", Rarity.EPIC, Color(0xFFFFC36E), Color(0xFFC64B37), Color(0xFFFFE0B3), CharacterAccessory.WINGS, "Resilient", "Rise from every failed build."),

        // Legendary (7)
        CodyCharacter("diamond", "Diamond Cody", Rarity.LEGENDARY, Color(0xFFC7F7FF), Color(0xFF7AA8FF), Color(0xFFFFFFFF), CharacterAccessory.CROWN, "Flawless", "Pressure made me perfect."),
        CodyCharacter("royal", "Royal Cody", Rarity.LEGENDARY, Color(0xFFF4DC92), Color(0xFF8B4CBA), Color(0xFFFFF3C9), CharacterAccessory.CROWN, "Noble", "Elegance is efficient code."),
        CodyCharacter("nebula", "Nebula Cody", Rarity.LEGENDARY, Color(0xFFD3A2FF), Color(0xFF30296F), Color(0xFFEED4FF), CharacterAccessory.ORBIT, "Vast", "Born between two stars."),
        CodyCharacter("titan", "Titan Cody", Rarity.LEGENDARY, Color(0xFF9DB9D9), Color(0xFF3B4F70), Color(0xFFDCEBFF), CharacterAccessory.HORNS, "Unshaken", "Systems bend. I do not."),
        CodyCharacter("king", "King Cody", Rarity.LEGENDARY, Color(0xFFFFE38A), Color(0xFFA66A18), Color(0xFFFFF0BD), CharacterAccessory.CROWN, "Regal", "Rule number one: read the error."),
        CodyCharacter("rainbow", "Rainbow Cody", Rarity.LEGENDARY, Color(0xFFFFF1A8), Color(0xFFD45C9D), Color(0xFFFFFBE0), CharacterAccessory.ORBIT, "Joyful", "Every colour is a valid output."),
        CodyCharacter("diamondx", "Diamond Nova", Rarity.LEGENDARY, Color(0xFFD6FFFF), Color(0xFF5494D6), Color(0xFFFFFFFF), CharacterAccessory.WINGS, "Radiant", "A star that learned to compile."),

        // Mythic (4)
        CodyCharacter("cosmic", "Cosmic Cody", Rarity.MYTHIC, Color(0xFFE0B4FF), Color(0xFF4532A4), Color(0xFFF4DCFF), CharacterAccessory.ORBIT, "Infinite", "The universe is one long loop."),
        CodyCharacter("timekeeper", "Timekeeper Cody", Rarity.MYTHIC, Color(0xFFFFF1AB), Color(0xFFB46B2F), Color(0xFFFFF8D6), CharacterAccessory.HALO, "Timeless", "I already know how this run ends."),
        CodyCharacter("infinity", "Infinity Cody", Rarity.MYTHIC, Color(0xFFC4FBFF), Color(0xFF5A59C9), Color(0xFFE6FEFF), CharacterAccessory.ORBIT, "Boundless", "No beginning. No stack overflow."),
        CodyCharacter("singularity", "Singularity Cody", Rarity.MYTHIC, Color(0xFFF4BBFF), Color(0xFF522568), Color(0xFFFFD9FF), CharacterAccessory.WINGS, "Transcendent", "I compiled before the compiler existed.")
    )

    val TOTAL_CHARACTERS = CHARACTERS.size
    private val CHARACTER_MAP = CHARACTERS.associateBy { it.id }

    fun characterById(id: String): CodyCharacter = CHARACTER_MAP[id] ?: CHARACTER_MAP.getValue("cody")

    fun charactersByRarity(rarity: Rarity): List<CodyCharacter> = CHARACTERS.filter { it.rarity == rarity }
}
