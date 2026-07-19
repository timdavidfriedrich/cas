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
        TierRequirement(scoreThreshold = 0, vitalityThreshold = 0, allowanceCap = 15),
        TierRequirement(scoreThreshold = 100, vitalityThreshold = 40, allowanceCap = 30),
        TierRequirement(scoreThreshold = 250, vitalityThreshold = 55, allowanceCap = 55),
        TierRequirement(scoreThreshold = 500, vitalityThreshold = 65, allowanceCap = 90),
        TierRequirement(scoreThreshold = 900, vitalityThreshold = 70, allowanceCap = 140),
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
