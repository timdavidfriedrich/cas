package at.fhooe.sail.cas.core.domain.entities

data class HexClaim(
    val cellId: String,
    val zoneType: ZoneType,
    val value: Int,
)
