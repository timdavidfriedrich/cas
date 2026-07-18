package at.fhooe.sail.cas.map.ui.render

import android.graphics.Color
import android.graphics.Paint
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import kotlin.math.max
import kotlin.math.min

class ZonePresentationSchema {

    fun gridPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.argb(60, 120, 120, 120)
    }

    fun pendingFillPaint(zoneType: ZoneType?): Paint {
        val (red, green, blue) = pendingRgb(zoneType)
        val alpha = if (zoneType == null) 150 else 70
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(alpha, red, green, blue)
        }
    }

    fun pendingStrokePaint(zoneType: ZoneType?): Paint {
        val (red, green, blue) = pendingRgb(zoneType)
        val alpha = if (zoneType == null) 235 else 150
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 12f
            color = Color.argb(alpha, red, green, blue)
        }
    }

    fun claimFillPaint(zoneType: ZoneType, value: Int): Paint {
        val (red, green, blue) = ZonePalette.rgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(valueToAlpha(value), red, green, blue)
        }
    }

    fun claimStrokePaint(zoneType: ZoneType): Paint {
        val (red, green, blue) = ZonePalette.rgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = Color.argb(220, red, green, blue)
        }
    }

    private fun pendingRgb(zoneType: ZoneType?): Triple<Int, Int, Int> =
        zoneType?.let { ZonePalette.rgb(it) } ?: Triple(255, 255, 255)

    private fun valueToAlpha(value: Int): Int {
        val clamped = min(100, max(0, value))
        return 60 + (clamped * (220 - 60) / 100)
    }
}
