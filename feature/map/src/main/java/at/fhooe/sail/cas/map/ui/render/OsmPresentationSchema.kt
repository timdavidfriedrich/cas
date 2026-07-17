package at.fhooe.sail.cas.map.ui.render

import android.graphics.Color
import android.graphics.Paint
import at.fhooe.sail.cas.map.domain.entities.GeoFeature

private const val STROKE_WIDTH = 4f

class OsmPresentationSchema : PresentationSchema {

    override fun paintsFor(feature: GeoFeature, scale: Float): List<Paint> = listOf(
        Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = STROKE_WIDTH
            isAntiAlias = true
        }
    )
}
