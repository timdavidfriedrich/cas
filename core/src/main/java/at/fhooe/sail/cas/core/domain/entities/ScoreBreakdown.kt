package at.fhooe.sail.cas.core.domain.entities

data class ScoreLine(
    val kind: String,
    val label: String,
    val points: Int,
)

data class ScoreBreakdown(
    val total: Int,
    val lines: List<ScoreLine>,
)
