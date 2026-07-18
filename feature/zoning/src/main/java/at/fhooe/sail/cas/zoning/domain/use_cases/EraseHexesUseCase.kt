package at.fhooe.sail.cas.zoning.domain.use_cases

import at.fhooe.sail.cas.core.domain.controllers.ZoneController
import at.fhooe.sail.cas.core.domain.repositories.ZoneRepository

class EraseHexesUseCase(
    private val zoneRepository: ZoneRepository,
    private val zoneController: ZoneController,
) {
    operator fun invoke(cellIds: List<String>) {
        if (cellIds.isEmpty()) return
        cellIds.forEach { zoneRepository.deleteClaim(it) }
        zoneController.remove(cellIds)
    }
}
