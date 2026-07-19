package at.fhooe.sail.cas.core.domain.entities

data class HourlyVitality(
    val hour: Int,
    val byZoneType: Map<ZoneType, Float>,
) {
    val total: Float get() = byZoneType.values.sum()
}

data class CityVitality(
    val dailyVitalityPercent: Int,
    val referenceLevel: Float,
    val hourly: List<HourlyVitality>,
) {
    companion object {
        val EMPTY = CityVitality(
            dailyVitalityPercent = 0,
            referenceLevel = 0f,
            hourly = (0 until 24).map { HourlyVitality(it, emptyMap()) },
        )
    }
}
