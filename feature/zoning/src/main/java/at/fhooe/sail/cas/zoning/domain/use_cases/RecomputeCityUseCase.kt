package at.fhooe.sail.cas.zoning.domain.use_cases

import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.core.domain.controllers.ZoneController
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.repositories.HighScoreRepository
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository
import at.fhooe.sail.cas.core.domain.repositories.ZoneRepository
import at.fhooe.sail.cas.zoning.domain.scoring.CityScoringEngine

class RecomputeCityUseCase(
    private val cityScoringEngine: CityScoringEngine,
    private val zoneRepository: ZoneRepository,
    private val poiRepository: PoiRepository,
    private val highScoreRepository: HighScoreRepository,
    private val zoneController: ZoneController,
    private val cityStatsController: CityStatsController,
) {
    private var previousZoneIds: Map<String, String> = emptyMap()

    operator fun invoke(): List<HexCell> {
        val claims = zoneRepository.loadClaims()
        val result = cityScoringEngine.score(claims, poiRepository.fetchPois(), previousZoneIds)
        previousZoneIds = result.scoredCells
            .mapNotNull { cell -> cell.zoneId?.let { cell.id to it } }
            .toMap()

        val highestScore = maxOf(highScoreRepository.getHighestScore(), result.stats.totalScore)
        if (highestScore > highScoreRepository.getHighestScore()) {
            highScoreRepository.updateHighestScore(highestScore)
        }

        zoneController.setClaims(result.scoredCells)
        cityStatsController.set(result.stats.copy(highestScore = highestScore))
        return result.scoredCells
    }
}
