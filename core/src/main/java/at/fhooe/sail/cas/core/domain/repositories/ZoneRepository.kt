package at.fhooe.sail.cas.core.domain.repositories

import at.fhooe.sail.cas.core.domain.entities.HexClaim
import at.fhooe.sail.cas.core.domain.entities.ZoneType

interface ZoneRepository {
    fun loadClaims(): List<HexClaim>
    fun saveClaim(cellId: String, zoneType: ZoneType, value: Int)
    fun deleteClaim(cellId: String)
}
