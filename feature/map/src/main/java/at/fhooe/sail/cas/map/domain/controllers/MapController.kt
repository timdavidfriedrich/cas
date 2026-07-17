package at.fhooe.sail.cas.map.domain.controllers

import kotlinx.coroutines.flow.StateFlow

interface MapController {
    val colorMode: StateFlow<String>
    fun setColorMode(mode: String)
}
