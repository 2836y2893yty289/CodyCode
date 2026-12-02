package com.example.engine

data class ComboBeam(
    val id: Long,
    val yPercent: Float
)

data class ComboState(
    val combo: Int = 0,
    val energy: Int = 0,
    val flash: Int = 0,
    val burst: Int = 0,
    val flip: Int = 0,
    val shake: Boolean = false,
    val beams: List<ComboBeam> = emptyList()
)

class ComboEngine {
    private val validChar = Regex("""[A-Za-z0-9_()\[\]{}:,.+\-*/%=<>!"'#\s]""")
    private var lastAtMs = 0L

    fun onCodeChange(current: ComboState, next: String, prev: String): ComboState {
        val now = System.currentTimeMillis()
        if (next.length <= prev.length) {
            return current.copy(combo = 0, energy = (current.energy - 3).coerceAtLeast(0))
        }

        val added = next.getOrNull(prev.length) ?: next.lastOrNull() ?: ' '
        if (!validChar.matches(added.toString())) {
            return current.copy(combo = 0, energy = (current.energy - 2).coerceAtLeast(0))
        }

        val chain = if (now - lastAtMs < 1000L) current.combo + 1 else 1
        lastAtMs = now

        val nextEnergy = (current.energy + 2 + minOf(5, chain / 4)).coerceAtMost(100)
        val hitBeam = chain % 5 == 0
        val hitFlip = chain % 12 == 0

        val nextBeams = if (hitBeam) {
            (current.beams.takeLast(3) + ComboBeam(id = now + chain, yPercent = (14 + ((chain * 13) % 66)) / 100f))
        } else {
            current.beams
        }

        return current.copy(
            combo = chain,
            energy = nextEnergy,
            flash = if (hitBeam) current.flash + 1 else current.flash,
            beams = nextBeams,
            flip = if (hitFlip) current.flip + 1 else current.flip
        )
    }

    fun celebrate(current: ComboState): ComboState = current.copy(
        burst = current.burst + 1,
        flash = current.flash + 1,
        flip = current.flip + 1,
        energy = 100,
        shake = true
    )

    fun clearShake(current: ComboState): ComboState = current.copy(shake = false)
}
