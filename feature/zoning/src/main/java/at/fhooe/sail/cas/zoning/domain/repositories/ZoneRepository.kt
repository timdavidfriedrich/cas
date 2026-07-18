package at.fhooe.sail.cas.zoning.domain.repositories

import at.fhooe.sail.cas.zoning.domain.entities.HexClaim
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType


interface ZoneRepository {
    fun loadClaims(): List<HexClaim>
    fun saveClaim(cellId: String, zoneType: ZoneType, value: Int)
}
