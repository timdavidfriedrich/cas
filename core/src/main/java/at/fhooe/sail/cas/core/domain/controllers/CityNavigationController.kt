package at.fhooe.sail.cas.core.domain.controllers

import kotlinx.coroutines.flow.StateFlow

interface CityNavigationController {
    val focusedZoneId: StateFlow<String?>
    fun requestFocus(zoneId: String)
    fun consumeFocus()
}
