package at.fhooe.sail.cas.core.domain.entities

data class QuotaProgress(
    val current: Int,
    val target: Int,
)

data class CityStats(
    val totalScore: Int,
    val highestScore: Int,
    val quotas: Map<ZoneType, QuotaProgress>,
    val averageEfficiency: Int,
    val zones: List<ZoneSummary>,
    val cityTips: List<String>,
    val vitality: CityVitality,
) {
    companion object {
        val EMPTY = CityStats(
            totalScore = 0,
            highestScore = 0,
            quotas = emptyMap(),
            averageEfficiency = 0,
            zones = emptyList(),
            cityTips = emptyList(),
            vitality = CityVitality.EMPTY,
        )
    }
}
