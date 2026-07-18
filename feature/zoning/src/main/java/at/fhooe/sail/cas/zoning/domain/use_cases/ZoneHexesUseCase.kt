package at.fhooe.sail.cas.zoning.domain.use_cases

import android.util.Log
import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.command.ZoneCommand
import at.fhooe.sail.cas.zoning.domain.controllers.ZoneController
import at.fhooe.sail.cas.zoning.domain.entities.HexCell
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType
import at.fhooe.sail.cas.zoning.domain.extensions.toZoningCoordinate
import at.fhooe.sail.cas.zoning.domain.repositories.ZoneRepository
import com.uber.h3core.H3Core


private const val TAG = "ZoneHexesUseCase"

class ZoneHexesUseCase(
    private val h3: H3Core,
    private val zoneRepository: ZoneRepository,
    private val scoreZone: ScoreZoneUseCase,
    private val zoneController: ZoneController,
) {
    operator fun invoke(cellIds: List<String>, zoneType: ZoneType): List<HexCell> {
        if (cellIds.isEmpty()) return emptyList()

        val dsl = "zone ${cellIds.joinToString(" , ")} as ${zoneType.dslToken}"
        Log.i(TAG, "generated DSL command: $dsl")

        val command = MinCasGrammarParserWrapper
            .evaluateExpression(dsl)
            ?.calculate() as? ZoneCommand
        if (command == null) {
            Log.e(TAG, "failed to parse generated zone command: $dsl")
            return emptyList()
        }
        val resolvedZone = ZoneType.fromDslToken(command.zoneType) ?: zoneType

        val updated = command.cells.map { id ->
            val value = scoreZone(id, resolvedZone)
            zoneRepository.saveClaim(id, resolvedZone, value)
            HexCell(
                id = id,
                boundary = h3.cellToBoundary(h3.stringToH3(id)).map {
                    it.toZoningCoordinate()
                },
                zoneType = resolvedZone,
                value = value,
            )
        }
        zoneController.upsert(updated)
        return updated
    }
}
