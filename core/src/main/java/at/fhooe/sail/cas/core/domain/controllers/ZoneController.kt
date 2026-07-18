package at.fhooe.sail.cas.core.domain.controllers

import at.fhooe.sail.cas.core.domain.entities.HexCell
import kotlinx.coroutines.flow.StateFlow

interface ZoneController {
    val claims: StateFlow<List<HexCell>>
    fun setClaims(cells: List<HexCell>)
    fun upsert(cells: List<HexCell>)
    fun remove(cellIds: List<String>)
}
