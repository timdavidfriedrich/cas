package at.fhooe.sail.cas.zoning.domain.scoring

import android.util.Log
import at.fhooe.sail.android.dsl_parser.MinCasGrammarParserWrapper
import at.fhooe.sail.android.dsl_parser.tree.TreeNode
import at.fhooe.sail.android.dsl_parser.tree.context.ContextAdjacency
import at.fhooe.sail.android.dsl_parser.tree.context.ContextContainedCategories
import at.fhooe.sail.android.dsl_parser.tree.context.ContextZoneType
import at.fhooe.sail.android.dsl_parser.tree.value.ScoreContribution
import at.fhooe.sail.cas.core.domain.entities.CityStats
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.HexClaim
import at.fhooe.sail.cas.core.domain.entities.Poi
import at.fhooe.sail.cas.core.domain.entities.Progression
import at.fhooe.sail.cas.core.domain.entities.ScoreBreakdown
import at.fhooe.sail.cas.core.domain.entities.ScoreLine
import at.fhooe.sail.cas.core.domain.entities.ZoneSummary
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.domain.repositories.LandGeometryOracle
import at.fhooe.sail.cas.core.domain.scoring.ScoringConstants
import at.fhooe.sail.cas.zoning.data.data_sources.ZoneValueRulesDataSource
import at.fhooe.sail.cas.zoning.domain.constants.H3_RESOLUTION
import at.fhooe.sail.cas.zoning.domain.extensions.toZoningCoordinate
import at.fhooe.sail.cas.zoning.domain.landcover.LandCoverCalculator
import at.fhooe.sail.cas.zoning.domain.vitality.VitalityCalculator
import com.uber.h3core.H3Core
import kotlin.math.roundToInt

private const val TAG = "CityScoringEngine"

private const val REFERENCE_SCORE = 60

private const val KIND_TERRAIN = "TERRAIN"
private const val KIND_ROAD = "ROAD"
private const val KIND_CATCHMENT = "CATCHMENT"

private const val NATURAL_THRESHOLD = 0.5f
private const val WATERFRONT_SELF_MAX = 0.3f
private const val WATERFRONT_NEIGHBOUR_MIN = 0.5f

private val KIND_LABELS = linkedMapOf(
    ScoreContribution.KIND_BASE to "Base value",
    ScoreContribution.KIND_ANCHOR to "POI anchors",
    ScoreContribution.KIND_DIVERSITY to "Diversity",
    ScoreContribution.KIND_SPRAWL to "Sprawl",
    KIND_TERRAIN to "Land",
    KIND_ROAD to "Roads",
    KIND_CATCHMENT to "Nearby anchors",
)

data class CityScoreResult(
    val scoredCells: List<HexCell>,
    val stats: CityStats,
)

class CityScoringEngine(
    private val h3: H3Core,
    private val valueRulesDataSource: ZoneValueRulesDataSource,
    private val landGeometryOracle: LandGeometryOracle,
) {
    private val vitalityCalculator = VitalityCalculator()
    private val landCoverCalculator = LandCoverCalculator(h3, landGeometryOracle)
    private val scoreLock = Any()

    private val compiledRules: List<TreeNode> by lazy {
        valueRulesDataSource.load().mapNotNull { rule ->
            MinCasGrammarParserWrapper.evaluateExpression(rule).also {
                if (it == null) Log.e(TAG, "failed to parse scoring rule: '$rule'")
            }
        }
    }

    fun score(
        claims: List<HexClaim>,
        pointsOfInterest: List<Poi>,
        previousZoneIds: Map<String, String>,
    ): CityScoreResult = synchronized(scoreLock) {
        scoreInternal(claims, pointsOfInterest, previousZoneIds)
    }

    private fun scoreInternal(
        claims: List<HexClaim>,
        pointsOfInterest: List<Poi>,
        previousZoneIds: Map<String, String>,
    ): CityScoreResult {
        val zoneByCell: Map<Long, ZoneType> =
            claims.associate { h3.stringToH3(it.cellId) to it.zoneType }

        val containedCategoriesByCell: Map<Long, Set<String>> = pointsOfInterest
            .groupBy(
                keySelector = { pointOfInterest ->
                    val coordinate = pointOfInterest.toZoningCoordinate()
                    h3.latLngToCell(coordinate.latitude, coordinate.longitude, H3_RESOLUTION)
                },
                valueTransform = { it.category.dslToken },
            )
            .mapValues { entry -> entry.value.toHashSet() }

        val scoredCells = claims.map { claim ->
            val cell = h3.stringToH3(claim.cellId)
            val zoneType = claim.zoneType
            val containedCategories = containedCategoriesByCell[cell] ?: emptySet()

            var sameNeighbourCount = 0
            var differentNeighbourCount = 0
            var neighbourWaterMax = 0f
            h3.gridDisk(cell, 1).forEach { neighbour ->
                if (neighbour != cell) {
                    val neighbourZone = zoneByCell[neighbour]
                    if (neighbourZone != null) {
                        if (neighbourZone == zoneType) sameNeighbourCount++ else differentNeighbourCount++
                    }
                    neighbourWaterMax = maxOf(neighbourWaterMax, landCoverCalculator.forCell(neighbour).waterFraction)
                }
            }

            val context = arrayOf(
                ContextZoneType(zoneType.dslToken),
                ContextContainedCategories(containedCategories),
                ContextAdjacency(sameNeighbourCount, differentNeighbourCount),
            )

            val lines = mutableListOf<ScoreLine>()
            var total = 0
            compiledRules.forEach { rule ->
                try {
                    rule.clear()
                    rule.setVariableParameters(context)
                    (rule.calculate() as? ScoreContribution)?.let { contribution ->
                        if (contribution.points != 0) {
                            total += contribution.points
                            lines.add(ScoreLine(contribution.kind, contribution.label, contribution.points))
                        }
                    }
                } catch (exception: Exception) {
                    Log.e(TAG, "scoring rule evaluation failed", exception)
                }
            }

            val landCover = landCoverCalculator.forCell(cell)
            val natural = (landCover.waterFraction + landCover.forestFraction).coerceAtMost(1f)
            val nearWater = neighbourWaterMax > WATERFRONT_NEIGHBOUR_MIN
            val (terrainPoints, terrainLabel) = if (zoneType == ZoneType.RESIDENTIAL) {
                val coverage = maxOf(natural, if (nearWater) 0.5f else 0f)
                (coverage * ScoringConstants.NATURAL_BONUS_MAX).roundToInt() to "Green surroundings"
            } else {
                when {
                    natural > NATURAL_THRESHOLD -> {
                        val scaled = (natural - NATURAL_THRESHOLD) / (1f - NATURAL_THRESHOLD)
                        -(scaled * ScoringConstants.NATURAL_PENALTY_MAX).roundToInt() to "On water/forest"
                    }
                    landCover.waterFraction < WATERFRONT_SELF_MAX && nearWater ->
                        ScoringConstants.WATERFRONT_BONUS to "Waterfront"
                    else -> 0 to ""
                }
            }
            if (terrainPoints != 0) {
                total += terrainPoints
                lines.add(ScoreLine(KIND_TERRAIN, terrainLabel, terrainPoints))
            }

            val roadPoints = (landCover.roadProximity * ScoringConstants.ROAD_BONUS).roundToInt()
            if (roadPoints != 0) {
                total += roadPoints
                lines.add(ScoreLine(KIND_ROAD, "Road access", roadPoints))
            }

            HexCell(
                id = claim.cellId,
                boundary = h3.cellToBoundary(cell).map { it.toZoningCoordinate() },
                zoneType = zoneType,
                value = total,
                breakdown = ScoreBreakdown(total = total, lines = lines),
                landCover = landCover,
            )
        }

        val zonedCells = assignZoneIds(scoredCells, previousZoneIds)
        val servedCells = applyCatchment(zonedCells)
        return CityScoreResult(scoredCells = servedCells, stats = computeStats(servedCells))
    }

    private fun applyCatchment(cells: List<HexCell>): List<HexCell> {
        if (cells.isEmpty()) return cells

        val indexById = cells.associate { it.id to h3.stringToH3(it.id) }
        val idByIndex = indexById.entries.associate { (id, index) -> index to id }
        val zoneIdById = cells.associate { it.id to it.zoneId }

        val bonusById = HashMap<String, Int>()
        cells.forEach { anchor ->
            val anchorZoneId = anchor.zoneId ?: return@forEach
            val isAnchor = anchor.breakdown?.lines?.any {
                it.kind == ScoreContribution.KIND_ANCHOR && it.points > 0
            } == true
            if (!isAnchor) return@forEach

            val rings = h3.gridDiskDistances(indexById.getValue(anchor.id), ScoringConstants.CATCHMENT_RINGS)
            for (ring in 1..ScoringConstants.CATCHMENT_RINGS) {
                val bonus = catchmentBonus(ring)
                if (bonus == 0) continue
                rings.getOrNull(ring)?.forEach { neighbourIndex ->
                    val neighbourId = idByIndex[neighbourIndex] ?: return@forEach
                    if (zoneIdById[neighbourId] == anchorZoneId) {
                        bonusById[neighbourId] = maxOf(bonusById[neighbourId] ?: 0, bonus)
                    }
                }
            }
        }

        if (bonusById.isEmpty()) return cells
        return cells.map { cell ->
            val bonus = bonusById[cell.id] ?: return@map cell
            val newTotal = cell.value + bonus
            val lines = cell.breakdown?.lines.orEmpty() + ScoreLine(KIND_CATCHMENT, "Nearby anchor", bonus)
            cell.copy(value = newTotal, breakdown = ScoreBreakdown(total = newTotal, lines = lines))
        }
    }

    private fun catchmentBonus(ring: Int): Int = when (ring) {
        1 -> ScoringConstants.CATCHMENT_RING_1
        2 -> ScoringConstants.CATCHMENT_RING_2
        else -> 0
    }

    private fun assignZoneIds(
        cells: List<HexCell>,
        previousZoneIds: Map<String, String>,
    ): List<HexCell> {
        if (cells.isEmpty()) return cells

        val indexByCellId = cells.associate { it.id to h3.stringToH3(it.id) }
        val cellIdByIndex = indexByCellId.entries.associate { (cellId, index) -> index to cellId }
        val zoneByCellId = cells.associate { it.id to it.zoneType }

        val connectedComponents = mutableListOf<List<String>>()
        val visited = HashSet<String>()
        cells.forEach { cell ->
            if (cell.id in visited) return@forEach
            val zoneType = cell.zoneType
            val component = mutableListOf<String>()
            val stack = ArrayDeque<String>()
            stack.addLast(cell.id)
            visited.add(cell.id)
            while (stack.isNotEmpty()) {
                val currentCellId = stack.removeLast()
                component.add(currentCellId)
                val currentIndex = indexByCellId.getValue(currentCellId)
                h3.gridDisk(currentIndex, 1).forEach { neighbourIndex ->
                    if (neighbourIndex != currentIndex) {
                        val neighbourCellId = cellIdByIndex[neighbourIndex]
                        if (neighbourCellId != null &&
                            neighbourCellId !in visited &&
                            zoneByCellId[neighbourCellId] == zoneType
                        ) {
                            visited.add(neighbourCellId)
                            stack.addLast(neighbourCellId)
                        }
                    }
                }
            }
            connectedComponents.add(component)
        }

        val maximumNumberByPrefix = HashMap<String, Int>()
        previousZoneIds.values.forEach { identifier ->
            val prefix = identifier.substringBefore('-')
            val number = identifier.substringAfter('-', "").toIntOrNull()
            if (number != null) {
                maximumNumberByPrefix[prefix] = maxOf(maximumNumberByPrefix[prefix] ?: 0, number)
            }
        }

        val orderedComponents = connectedComponents.sortedWith(
            compareByDescending<List<String>> { it.size }.thenBy { it.min() }
        )
        val usedZoneIds = HashSet<String>()
        val zoneIdByCellId = HashMap<String, String>()
        val centreCellIds = HashSet<String>()

        orderedComponents.forEach { component ->
            val zoneType = zoneByCellId.getValue(component.first())
            val prefix = zoneType?.dslToken?.first()?.toString() ?: "Z"

            val preferredZoneId = component
                .mapNotNull { previousZoneIds[it] }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedWith(
                    compareByDescending<Map.Entry<String, Int>> { it.value }
                        .thenBy { it.key.substringAfter('-', "").toIntOrNull() ?: Int.MAX_VALUE }
                )
                .firstOrNull()
                ?.key

            val zoneId = if (preferredZoneId != null && preferredZoneId !in usedZoneIds) {
                preferredZoneId
            } else {
                val nextNumber = (maximumNumberByPrefix[prefix] ?: 0) + 1
                "$prefix-$nextNumber"
            }
            usedZoneIds.add(zoneId)
            zoneId.substringAfter('-', "").toIntOrNull()?.let { number ->
                maximumNumberByPrefix[prefix] = maxOf(maximumNumberByPrefix[prefix] ?: 0, number)
            }
            component.forEach { zoneIdByCellId[it] = zoneId }
            centreCellIds.add(centreCellId(component, cells))
        }

        return cells.map { cell ->
            cell.copy(
                zoneId = zoneIdByCellId[cell.id],
                isZoneCenter = cell.id in centreCellIds,
            )
        }
    }

    private fun centreCellId(component: List<String>, cells: List<HexCell>): String {
        val cellById = cells.associateBy { it.id }
        fun centroid(cellId: String): Pair<Double, Double> {
            val boundary = cellById.getValue(cellId).boundary
            return boundary.map { it.latitude }.average() to boundary.map { it.longitude }.average()
        }
        val centroids = component.associateWith { centroid(it) }
        val clusterLatitude = centroids.values.map { it.first }.average()
        val clusterLongitude = centroids.values.map { it.second }.average()
        return component.minByOrNull { cellId ->
            val (latitude, longitude) = centroids.getValue(cellId)
            val latitudeDelta = latitude - clusterLatitude
            val longitudeDelta = longitude - clusterLongitude
            latitudeDelta * latitudeDelta + longitudeDelta * longitudeDelta
        } ?: component.first()
    }

    private fun computeStats(scoredCells: List<HexCell>): CityStats {
        val totalScore = scoredCells.sumOf { it.value }

        val averageEfficiency = if (scoredCells.isEmpty()) {
            0
        } else {
            val averageScore = totalScore.toDouble() / scoredCells.size
            (averageScore / REFERENCE_SCORE * 100).toInt().coerceIn(0, 100)
        }

        return CityStats(
            totalScore = totalScore,
            highestScore = 0,
            averageEfficiency = averageEfficiency,
            zones = buildZoneSummaries(scoredCells),
            cityTips = emptyList(),
            vitality = vitalityCalculator.compute(scoredCells),
            progression = Progression.EMPTY,
        )
    }

    private fun buildZoneSummaries(scoredCells: List<HexCell>): List<ZoneSummary> {
        return scoredCells
            .filter { it.zoneId != null && it.zoneType != null }
            .groupBy { it.zoneId!! }
            .map { (zoneId, cells) ->
                val zoneType = cells.first().zoneType!!
                val allLines = cells.flatMap { it.breakdown?.lines.orEmpty() }
                val pointsByKind = allLines.groupBy { it.kind }.mapValues { entry -> entry.value.sumOf { it.points } }

                val breakdown = KIND_LABELS.mapNotNull { (kind, label) ->
                    val points = pointsByKind[kind] ?: 0
                    if (points != 0) ScoreLine(kind, label, points) else null
                }

                val sprawlPoints = pointsByKind[ScoreContribution.KIND_SPRAWL] ?: 0
                val diversityPoints = pointsByKind[ScoreContribution.KIND_DIVERSITY] ?: 0
                val anchorPoints = pointsByKind[ScoreContribution.KIND_ANCHOR] ?: 0

                val warnings = buildList {
                    if (sprawlPoints < 0) add("Over-sprawled, losing ${-sprawlPoints} pts. Break it up.")
                }
                val tips = buildList {
                    if (diversityPoints == 0) add("Border a different zone type for a diversity bonus.")
                    if (anchorPoints == 0) add("Build on a matching POI for a +30 anchor bonus.")
                }

                ZoneSummary(
                    zoneId = zoneId,
                    zoneType = zoneType,
                    hexCount = cells.size,
                    totalScore = cells.sumOf { it.value },
                    breakdown = breakdown,
                    tips = tips,
                    warnings = warnings,
                    centerCellId = (cells.firstOrNull { it.isZoneCenter } ?: cells.first()).id,
                )
            }
            .sortedWith(
                compareBy({ it.zoneType.ordinal }, { it.zoneId.substringAfter('-', "").toIntOrNull() ?: 0 })
            )
    }
}
