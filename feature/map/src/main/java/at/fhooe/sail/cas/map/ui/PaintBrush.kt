package at.fhooe.sail.cas.map.ui

import at.fhooe.sail.cas.core.domain.entities.ZoneType

sealed interface PaintBrush {
    data class Zone(val zoneType: ZoneType) : PaintBrush
    data object Erase : PaintBrush
}
