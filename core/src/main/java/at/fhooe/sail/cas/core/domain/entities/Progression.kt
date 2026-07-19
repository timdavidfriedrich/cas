package at.fhooe.sail.cas.core.domain.entities

data class TierRequirement(
    val scoreThreshold: Int,
    val vitalityThreshold: Int,
    val allowanceCap: Int,
)

data class Progression(
    val tier: Int,
    val allowanceCap: Int,
    val zonedCount: Int,
    val nextRequirement: TierRequirement?,
) {
    companion object {
        val EMPTY = Progression(
            tier = 0,
            allowanceCap = ProgressionLadder.tiers.first().allowanceCap,
            zonedCount = 0,
            nextRequirement = ProgressionLadder.tiers.getOrNull(1),
        )
    }
}

object ProgressionLadder {
    val tiers = listOf(
        TierRequirement(scoreThreshold = 0, vitalityThreshold = 0, allowanceCap = 3),
        TierRequirement(scoreThreshold = 40, vitalityThreshold = 25, allowanceCap = 10),
        TierRequirement(scoreThreshold = 120, vitalityThreshold = 35, allowanceCap = 25),
        TierRequirement(scoreThreshold = 300, vitalityThreshold = 45, allowanceCap = 50),
        TierRequirement(scoreThreshold = 550, vitalityThreshold = 52, allowanceCap = 75),
        TierRequirement(scoreThreshold = 850, vitalityThreshold = 58, allowanceCap = 100),
        TierRequirement(scoreThreshold = 1300, vitalityThreshold = 62, allowanceCap = 150),
        TierRequirement(scoreThreshold = 1900, vitalityThreshold = 65, allowanceCap = 200),
        TierRequirement(scoreThreshold = 2600, vitalityThreshold = 68, allowanceCap = 250),
        TierRequirement(scoreThreshold = 3400, vitalityThreshold = 70, allowanceCap = 300),
    )

    fun tierFor(score: Int, vitalityPercent: Int): Int {
        var reached = 0
        tiers.forEachIndexed { index, requirement ->
            if (score >= requirement.scoreThreshold && vitalityPercent >= requirement.vitalityThreshold) {
                reached = index
            }
        }
        return reached
    }

    fun capForTier(tier: Int): Int = tiers.getOrNull(tier)?.allowanceCap ?: tiers.last().allowanceCap
}
