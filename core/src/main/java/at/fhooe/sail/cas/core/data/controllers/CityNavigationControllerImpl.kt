package at.fhooe.sail.cas.core.data.controllers

import at.fhooe.sail.cas.core.domain.controllers.CityNavigationController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CityNavigationControllerImpl : CityNavigationController {

    private val mutableFocusedZoneId = MutableStateFlow<String?>(null)
    override val focusedZoneId: StateFlow<String?> = mutableFocusedZoneId.asStateFlow()

    override fun requestFocus(zoneId: String) {
        mutableFocusedZoneId.value = zoneId
    }

    override fun consumeFocus() {
        mutableFocusedZoneId.value = null
    }
}
