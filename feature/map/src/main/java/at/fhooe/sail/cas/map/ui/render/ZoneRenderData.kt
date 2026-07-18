package at.fhooe.sail.cas.map.ui.render

import android.graphics.Path
import at.fhooe.sail.cas.core.domain.entities.ZoneType

data class ClaimHexRender(
    val cellId: String,
    val worldPath: Path,
    val zoneType: ZoneType,
    val value: Int,
    val zoneId: String?,
    val label: String?,
)

data class PendingHexRender(
    val worldPath: Path,
    val zoneType: ZoneType?,
)
