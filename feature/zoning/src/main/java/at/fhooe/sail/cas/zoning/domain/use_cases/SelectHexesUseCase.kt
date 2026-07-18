package at.fhooe.sail.cas.zoning.domain.use_cases

import at.fhooe.sail.cas.zoning.domain.constants.H3_RESOLUTION
import at.fhooe.sail.cas.zoning.domain.entities.HexCell
import at.fhooe.sail.cas.zoning.domain.entities.ZoningCoordinate
import at.fhooe.sail.cas.zoning.domain.extensions.toZoningCoordinate
import com.uber.h3core.H3Core

class SelectHexesUseCase(
    private val h3: H3Core,
) {
    operator fun invoke(points: List<ZoningCoordinate>): List<HexCell> {
        if (points.isEmpty()) return emptyList()
        val cellIds = points
            .map { h3.latLngToCell(it.latitude, it.longitude, H3_RESOLUTION) }
            .toSet()
        return cellIds.map { cell ->
            HexCell(
                id = h3.h3ToString(cell),
                boundary = h3.cellToBoundary(cell).map { it.toZoningCoordinate() },
            )
        }
    }
}
