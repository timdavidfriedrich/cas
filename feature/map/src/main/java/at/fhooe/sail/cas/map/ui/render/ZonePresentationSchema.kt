package at.fhooe.sail.cas.map.ui.render

import android.graphics.Color
import android.graphics.Paint
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType
import kotlin.math.max
import kotlin.math.min


class ZonePresentationSchema {

    fun gridPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f
        color = Color.argb(60, 120, 120, 120)
    }

    fun pendingFillPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(90, 33, 150, 243)
    }

    fun pendingStrokePaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.argb(180, 33, 150, 243)
    }

    fun claimFillPaint(zoneType: ZoneType, value: Int): Paint {
        val (r, g, b) = baseColor(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(valueToAlpha(value), r, g, b)
        }
    }

    fun claimStrokePaint(zoneType: ZoneType): Paint {
        val (r, g, b) = baseColor(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(220, r, g, b)
        }
    }

    private fun baseColor(zoneType: ZoneType): Triple<Int, Int, Int> = when (zoneType) {
        ZoneType.RESIDENTIAL -> Triple(76, 175, 80)  // green
        ZoneType.COMMERCIAL -> Triple(33, 150, 243)  // blue
        ZoneType.INDUSTRIAL -> Triple(255, 152, 0)   // amber
    }

    /** Value ~[0..100] -> alpha [60..220]; negatives clamp to the dullest fill. */
    private fun valueToAlpha(value: Int): Int {
        val clamped = min(100, max(0, value))
        return 60 + (clamped * (220 - 60) / 100)
    }
}
