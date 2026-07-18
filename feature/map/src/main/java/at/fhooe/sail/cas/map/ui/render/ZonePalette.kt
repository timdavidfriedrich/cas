package at.fhooe.sail.cas.map.ui.render

import androidx.compose.ui.graphics.Color
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType

object ZonePalette {

    fun rgb(zoneType: ZoneType): Triple<Int, Int, Int> = when (zoneType) {
        ZoneType.RESIDENTIAL -> Triple(76, 175, 80)
        ZoneType.COMMERCIAL -> Triple(33, 150, 243)
        ZoneType.INDUSTRIAL -> Triple(255, 152, 0)
    }

    fun color(zoneType: ZoneType): Color {
        val (red, green, blue) = rgb(zoneType)
        return Color(red = red, green = green, blue = blue)
    }
}
