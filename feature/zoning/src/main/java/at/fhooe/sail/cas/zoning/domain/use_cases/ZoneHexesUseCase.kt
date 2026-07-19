package at.fhooe.sail.cas.zoning.domain.use_cases

import android.util.Log
import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.command.ZoneCommand
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.ProgressionLadder
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.domain.repositories.ProgressionRepository
import at.fhooe.sail.cas.core.domain.repositories.ZoneRepository

private const val TAG = "ZoneHexesUseCase"

private const val PLACEHOLDER_VALUE = 0

class ZoneHexesUseCase(
    private val zoneRepository: ZoneRepository,
    private val progressionRepository: ProgressionRepository,
    private val recomputeCity: RecomputeCityUseCase,
) {
    operator fun invoke(cellIds: List<String>, zoneType: ZoneType): List<HexCell> {
        if (cellIds.isEmpty()) return emptyList()

        val command = "zone ${cellIds.joinToString(" , ")} as ${zoneType.dslToken}"
        Log.i(TAG, "generated DSL command: $command")

        val zoneCommand = MinCasGrammarParserWrapper
            .evaluateExpression(command)
            ?.calculate() as? ZoneCommand
        if (zoneCommand == null) {
            Log.e(TAG, "failed to parse generated zone command: $command")
            return emptyList()
        }
        val resolvedZone = ZoneType.fromDslToken(zoneCommand.zoneType) ?: zoneType

        val existingCells = zoneRepository.loadClaims().map { it.cellId }.toHashSet()
        val allowanceCap = ProgressionLadder.capForTier(progressionRepository.getTier())
        var remainingSlots = allowanceCap - existingCells.size

        zoneCommand.cells.forEach { cellId ->
            val isNewCell = cellId !in existingCells
            if (isNewCell && remainingSlots <= 0) return@forEach
            if (isNewCell) remainingSlots--
            zoneRepository.saveClaim(cellId, resolvedZone, PLACEHOLDER_VALUE)
        }
        return recomputeCity()
    }
}
