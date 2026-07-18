package at.fhooe.sail.cas.map.ui.render

import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Shader
import androidx.core.graphics.createBitmap
import at.fhooe.sail.cas.core.domain.entities.ZoneType

private const val FAINT_SCORE = 10
private const val SOLID_SCORE = 60
private const val MINIMUM_ALPHA = 50
private const val MAXIMUM_ALPHA = 235
private const val HATCH_TILE_SIZE = 20

class ZonePresentationSchema {

    private val hatchShaderCache = HashMap<Int, BitmapShader>()

    fun gridPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.argb(60, 120, 120, 120)
    }

    fun pendingFillPaint(zoneType: ZoneType?): Paint {
        val (red, green, blue) = pendingRgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = hatchShader(Color.argb(200, red, green, blue))
        }
    }

    fun pendingStrokePaint(zoneType: ZoneType?): Paint {
        val (red, green, blue) = pendingRgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = Color.argb(255, red, green, blue)
            pathEffect = DashPathEffect(floatArrayOf(24f, 16f), 0f)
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

    fun highlightStrokePaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14f
        color = Color.WHITE
    }

    fun zoneLabelOutlinePaint(zoneType: ZoneType): Paint {
        val (red, green, blue) = ZonePalette.rgb(zoneType)
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            textAlign = Paint.Align.CENTER
            textSize = 40f
            isFakeBoldText = true
            color = Color.rgb(red / 3, green / 3, blue / 3)
        }
    }

    fun zoneLabelFillPaint(): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = 40f
        isFakeBoldText = true
        color = Color.WHITE
    }

    private fun hatchShader(lineColor: Int): BitmapShader = hatchShaderCache.getOrPut(lineColor) {
        val tile = createBitmap(HATCH_TILE_SIZE, HATCH_TILE_SIZE)
        val canvas = Canvas(tile)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 5f
            color = lineColor
        }
        val size = HATCH_TILE_SIZE.toFloat()
        canvas.drawLine(0f, size, size, 0f, linePaint)
        canvas.drawLine(-size / 2f, size / 2f, size / 2f, -size / 2f, linePaint)
        canvas.drawLine(size / 2f, size * 1.5f, size * 1.5f, size / 2f, linePaint)
        BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }

    private fun pendingRgb(zoneType: ZoneType?): Triple<Int, Int, Int> =
        zoneType?.let { ZonePalette.rgb(it) } ?: Triple(255, 255, 255)

    private fun valueToAlpha(value: Int): Int {
        val fraction = ((value - FAINT_SCORE).toFloat() / (SOLID_SCORE - FAINT_SCORE)).coerceIn(0f, 1f)
        return (MINIMUM_ALPHA + fraction * (MAXIMUM_ALPHA - MINIMUM_ALPHA)).toInt()
    }
}
