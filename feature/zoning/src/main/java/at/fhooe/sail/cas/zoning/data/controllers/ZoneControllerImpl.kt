package at.fhooe.sail.cas.zoning.data.controllers

import at.fhooe.sail.cas.core.domain.controllers.ZoneController
import at.fhooe.sail.cas.core.domain.entities.HexCell
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


class ZoneControllerImpl : ZoneController {

    private val _claims = MutableStateFlow<List<HexCell>>(emptyList())
    override val claims: StateFlow<List<HexCell>> = _claims.asStateFlow()

    override fun setClaims(cells: List<HexCell>) {
        _claims.value = cells
    }

    override fun upsert(cells: List<HexCell>) {
        _claims.update { current ->
            val byId = current.associateBy { it.id }.toMutableMap()
            cells.forEach { byId[it.id] = it }
            byId.values.toList()
        }
    }

    override fun remove(cellIds: List<String>) {
        val ids = cellIds.toHashSet()
        _claims.update { current -> current.filterNot { it.id in ids } }
    }
}
