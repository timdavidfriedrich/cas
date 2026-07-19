package at.fhooe.sail.cas.core.domain.entities

data class HexCell(
    val id: String,
    val boundary: List<ZoningCoordinate>,
    val zoneType: ZoneType? = null,
    val value: Int = 0,
    val breakdown: ScoreBreakdown? = null,
    val zoneId: String? = null,
    val isZoneCenter: Boolean = false,
    val landCover: LandCover? = null,
)
