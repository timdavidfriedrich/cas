package at.fhooe.sail.cas.core.domain.controllers

import at.fhooe.sail.cas.core.domain.entities.CityStats
import kotlinx.coroutines.flow.StateFlow

interface CityStatsController {
    val stats: StateFlow<CityStats>
    fun set(stats: CityStats)
}
