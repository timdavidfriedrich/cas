package at.fhooe.sail.cas.core.domain.editors

import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.domain.entities.ZoningCoordinate

interface ZoneEditor {
    fun selectHexes(points: List<ZoningCoordinate>): List<HexCell>
    fun zone(cellIds: List<String>, zoneType: ZoneType): List<HexCell>
    fun erase(cellIds: List<String>)
    fun viewportHexes(south: Double, west: Double, north: Double, east: Double): List<HexCell>
    fun loadClaims(): List<HexCell>
}
