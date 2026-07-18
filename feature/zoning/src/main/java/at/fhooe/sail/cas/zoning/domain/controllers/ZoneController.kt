package at.fhooe.sail.cas.zoning.domain.controllers

import at.fhooe.sail.cas.zoning.domain.entities.HexCell
import kotlinx.coroutines.flow.StateFlow


interface ZoneController {
    val claims: StateFlow<List<HexCell>>
    fun setClaims(cells: List<HexCell>)
    fun upsert(cells: List<HexCell>)
}
