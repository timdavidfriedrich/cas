package at.fhooe.sail.cas.map.data.controllers

import at.fhooe.sail.cas.map.domain.controllers.MapController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val DEFAULT_COLOR_MODE = "Day"

class MapControllerImpl : MapController {

    private val _colorMode = MutableStateFlow(DEFAULT_COLOR_MODE)
    override val colorMode: StateFlow<String> = _colorMode.asStateFlow()

    override fun setColorMode(mode: String) {
        _colorMode.value = mode
    }
}
