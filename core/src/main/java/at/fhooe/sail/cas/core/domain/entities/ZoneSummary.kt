package at.fhooe.sail.cas.core.domain.entities

data class ZoneSummary(
    val zoneId: String,
    val zoneType: ZoneType,
    val hexCount: Int,
    val totalScore: Int,
    val breakdown: List<ScoreLine>,
    val tips: List<String>,
    val warnings: List<String>,
    val centerCellId: String,
)
