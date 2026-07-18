package at.fhooe.sail.cas.zoning.domain.use_cases

import android.util.Log
import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.TreeNode
import at.fhooe.sail.android.dsl_parser.tree.context.ContextNearbyCategories
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType
import at.fhooe.sail.cas.poi.domain.repositories.PoiRepository
import at.fhooe.sail.cas.zoning.data.data_sources.ZoneValueRulesDataSource
import at.fhooe.sail.cas.zoning.domain.constants.H3_RESOLUTION
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType
import at.fhooe.sail.cas.zoning.domain.extensions.toZoningCoordinate
import com.uber.h3core.H3Core

private const val TAG = "ScoreZoneUseCase"

private const val BASE_ZONE_VALUE: Int = 50

class ScoreZoneUseCase(
    private val h3: H3Core,
    private val poiRepository: PoiRepository,
    private val valueRulesDataSource: ZoneValueRulesDataSource,
) {
    private val compiledRules: List<TreeNode> by lazy {
        valueRulesDataSource.load().mapNotNull { rule ->
            MinCasGrammarParserWrapper.evaluateExpression(rule).also {
                if (it == null) Log.e(TAG, "failed to parse value rule: '$rule'")
            }
        }
    }

    operator fun invoke(cellId: String, zoneType: ZoneType): Int {
        val cell = h3.stringToH3(cellId)
        val neighbourhood = h3.gridDisk(cell, 1).toHashSet() // centre + 6 neighbours

        val nearbyCategories: Set<String> = poiRepository.fetchPois()
            .filter { poi ->
                val coordinate = poi.toZoningCoordinate()
                neighbourhood.contains(
                    h3.latLngToCell(
                        coordinate.latitude,
                        coordinate.longitude,
                        H3_RESOLUTION,
                    )
                )
            }
            .map { it.category.dslToken }
            .toHashSet()

        val context = arrayOf(
            ContextZoneType(zoneType.dslToken),
            ContextNearbyCategories(nearbyCategories),
        )

        var value = BASE_ZONE_VALUE
        compiledRules.forEach { rule ->
            try {
                rule.clear()
                rule.setVariableParameters(context)
                (rule.calculate() as? Int)?.let { value += it }
            } catch (e: Exception) {
                Log.e(TAG, "value rule evaluation failed", e)
            }
        }
        return value
    }
}
