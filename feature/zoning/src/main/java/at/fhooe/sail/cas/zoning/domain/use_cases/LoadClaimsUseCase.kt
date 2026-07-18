package at.fhooe.sail.cas.zoning.domain.use_cases

import at.fhooe.sail.cas.zoning.domain.controllers.ZoneController
import at.fhooe.sail.cas.zoning.domain.entities.HexCell
import at.fhooe.sail.cas.zoning.domain.extensions.toZoningCoordinate
import at.fhooe.sail.cas.zoning.domain.repositories.ZoneRepository
import com.uber.h3core.H3Core


class LoadClaimsUseCase(
    private val h3: H3Core,
    private val zoneRepository: ZoneRepository,
    private val zoneController: ZoneController,
) {
    operator fun invoke(): List<HexCell> {
        val cells = zoneRepository.loadClaims().map { claim ->
            HexCell(
                id = claim.cellId,
                boundary = h3.cellToBoundary(h3.stringToH3(claim.cellId)).map {
                    it.toZoningCoordinate()
                },
                zoneType = claim.zoneType,
                value = claim.value,
            )
        }
        zoneController.setClaims(cells)
        return cells
    }
}
