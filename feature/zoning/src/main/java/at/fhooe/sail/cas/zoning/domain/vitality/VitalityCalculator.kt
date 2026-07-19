package at.fhooe.sail.cas.zoning.domain.vitality

import at.fhooe.sail.cas.core.domain.entities.CityVitality
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.HourlyVitality
import at.fhooe.sail.cas.core.domain.entities.ZoneType

private const val LIVELY_FRACTION = 0.4f

class VitalityCalculator {

    fun compute(scoredCells: List<HexCell>): CityVitality {
        val potentialByType: Map<ZoneType, Float> = ZoneType.entries.associateWith { zoneType ->
            scoredCells
                .filter { it.zoneType == zoneType }
                .sumOf { it.value }
                .coerceAtLeast(0)
                .toFloat()
        }

        val totalPotential = potentialByType.values.sum()
        val referenceLevel = totalPotential * LIVELY_FRACTION

        val hourly = (0 until 24).map { hour ->
            val bands = potentialByType
                .mapValues { (zoneType, potential) -> potential * ActivityProfiles.activity(zoneType, hour) }
                .filterValues { it > 0f }
            HourlyVitality(hour = hour, byZoneType = bands)
        }

        val dailyVitalityPercent = if (referenceLevel <= 0f) {
            0
        } else {
            val meanAliveness = hourly
                .map { (it.total / referenceLevel).coerceAtMost(1f) }
                .average()
            (meanAliveness * 100).toInt().coerceIn(0, 100)
        }

        return CityVitality(
            dailyVitalityPercent = dailyVitalityPercent,
            referenceLevel = referenceLevel,
            hourly = hourly,
        )
    }
}
