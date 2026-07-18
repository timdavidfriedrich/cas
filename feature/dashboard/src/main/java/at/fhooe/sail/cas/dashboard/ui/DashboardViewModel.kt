package at.fhooe.sail.cas.dashboard.ui

import androidx.lifecycle.ViewModel
import at.fhooe.sail.cas.core.domain.controllers.CityNavigationController
import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.core.domain.entities.CityStats
import kotlinx.coroutines.flow.StateFlow

class DashboardViewModel(
    cityStatsController: CityStatsController,
    private val cityNavigationController: CityNavigationController,
) : ViewModel() {
    val cityStats: StateFlow<CityStats> = cityStatsController.stats

    fun focusZone(zoneId: String) {
        cityNavigationController.requestFocus(zoneId)
    }
}
