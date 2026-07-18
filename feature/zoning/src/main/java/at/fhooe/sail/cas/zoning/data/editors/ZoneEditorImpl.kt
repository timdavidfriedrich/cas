package at.fhooe.sail.cas.zoning.data.editors

import at.fhooe.sail.cas.core.domain.editors.ZoneEditor
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.domain.entities.ZoningCoordinate
import at.fhooe.sail.cas.zoning.domain.use_cases.EraseHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.RecomputeCityUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.SelectHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ViewportHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ZoneHexesUseCase

class ZoneEditorImpl(
    private val selectHexesUseCase: SelectHexesUseCase,
    private val zoneHexesUseCase: ZoneHexesUseCase,
    private val eraseHexesUseCase: EraseHexesUseCase,
    private val viewportHexesUseCase: ViewportHexesUseCase,
    private val recomputeCityUseCase: RecomputeCityUseCase,
) : ZoneEditor {

    override fun selectHexes(points: List<ZoningCoordinate>): List<HexCell> =
        selectHexesUseCase(points)

    override fun zone(cellIds: List<String>, zoneType: ZoneType): List<HexCell> =
        zoneHexesUseCase(cellIds, zoneType)

    override fun erase(cellIds: List<String>) =
        eraseHexesUseCase(cellIds)

    override fun viewportHexes(south: Double, west: Double, north: Double, east: Double): List<HexCell> =
        viewportHexesUseCase(south, west, north, east)

    override fun loadClaims(): List<HexCell> =
        recomputeCityUseCase()
}
