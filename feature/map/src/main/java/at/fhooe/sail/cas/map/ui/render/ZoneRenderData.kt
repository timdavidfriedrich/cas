package at.fhooe.sail.cas.map.ui.render

import android.graphics.Path
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType


data class ClaimHexRender(
    val worldPath: Path,
    val zoneType: ZoneType,
    val value: Int,
)
