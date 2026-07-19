package at.fhooe.sail.cas.core.domain.entities

data class CityStats(
    val totalScore: Int,
    val highestScore: Int,
    val averageEfficiency: Int,
    val zones: List<ZoneSummary>,
    val cityTips: List<String>,
    val vitality: CityVitality,
    val progression: Progression,
) {
    companion object {
        val EMPTY = CityStats(
            totalScore = 0,
            highestScore = 0,
            averageEfficiency = 0,
            zones = emptyList(),
            cityTips = emptyList(),
            vitality = CityVitality.EMPTY,
            progression = Progression.EMPTY,
        )
    }
}
