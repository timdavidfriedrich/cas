package at.fhooe.sail.cas.zoning.domain.entities


data class HexCell(
    val id: String,
    val boundary: List<ZoningCoordinate>,
    val zoneType: ZoneType? = null,
    val value: Int = 0,
)
