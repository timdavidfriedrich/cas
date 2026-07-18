package at.fhooe.sail.cas.map.ui.render

import android.graphics.Color
import android.graphics.Paint
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType
import kotlin.math.max
import kotlin.math.min

private const val PENDING_FALLBACK_RED = 33
private const val PENDING_FALLBACK_GREEN = 150
private const val PENDING_FALLBACK_BLUE = 243

class ZonePresentationSchema {

    fun gridPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.argb(60, 120, 120, 120)
    }

    fun pendingFillPaint(zoneType: ZoneType?): Paint {
        val (red, green, blue) = pendingRgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(70, red, green, blue)
        }
    }

    fun pendingStrokePaint(zoneType: ZoneType?): Paint {
        val (red, green, blue) = pendingRgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 12f
            color = Color.argb(150, red, green, blue)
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
        zoneType?.let { ZonePalette.rgb(it) }
            ?: Triple(PENDING_FALLBACK_RED, PENDING_FALLBACK_GREEN, PENDING_FALLBACK_BLUE)

    private fun valueToAlpha(value: Int): Int {
        val clamped = min(100, max(0, value))
        return 60 + (clamped * (220 - 60) / 100)
    }
}
