package at.fhooe.sail.cas.zoning.data.controllers

import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.core.domain.entities.CityStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CityStatsControllerImpl : CityStatsController {

    private val mutableStats = MutableStateFlow(CityStats.EMPTY)
    override val stats: StateFlow<CityStats> = mutableStats.asStateFlow()

    override fun set(stats: CityStats) {
        mutableStats.value = stats
    }
}
