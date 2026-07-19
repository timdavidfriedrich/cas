package at.fhooe.sail.cas.map.ui.render

import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import at.fhooe.sail.cas.map.domain.entities.GeoFeature

private const val TYPE_LANDUSE_RESIDENTIAL = 6100
private const val TYPE_LANDUSE_FOREST = 6200
private const val TYPE_LANDUSE_FARMLAND = 6300
private const val TYPE_LANDUSE_COMMERCIAL = 6400
private const val TYPE_LANDUSE_CEMETERY = 6500
private const val TYPE_WATER_POLYGON = 5200
private const val TYPE_WATER_LINE = 5100
private const val TYPE_ROAD_PATH = 4420
private const val TYPE_ROAD_TRACK = 4410
private const val TYPE_ROAD_MINOR = 4300
private const val TYPE_ROAD_MAJOR = 4200
private const val TYPE_ROAD_MOTORWAY_LINK = 4110
private const val TYPE_ROAD_MOTORWAY = 4100
private const val TYPE_ROAD_TUNNEL = 4000
private const val TYPE_RAILROAD = 4900
private const val TYPE_BUILDING = 3000
private const val TYPE_BOUNDARY = 1000

class OsmPresentationSchema : PresentationSchema {

    override fun paintsFor(feature: GeoFeature, scale: Float, dark: Boolean): List<Paint> {
        fun c(light: Int, darkColor: Int) = if (dark) darkColor else light
        return when (feature.type) {
            TYPE_WATER_POLYGON -> listOf(fill(c(Color.rgb(170, 211, 223), Color.rgb(40, 58, 70))))
            TYPE_LANDUSE_FOREST -> listOf(fill(c(Color.rgb(199, 224, 190), Color.rgb(38, 54, 40))))
            TYPE_LANDUSE_FARMLAND -> listOf(fill(c(Color.rgb(227, 236, 203), Color.rgb(50, 54, 40))))
            TYPE_LANDUSE_CEMETERY -> listOf(fill(c(Color.rgb(214, 224, 208), Color.rgb(44, 52, 44))))
            TYPE_LANDUSE_RESIDENTIAL -> listOf(fill(c(Color.rgb(236, 232, 225), Color.rgb(44, 44, 42))))
            TYPE_LANDUSE_COMMERCIAL -> listOf(fill(c(Color.rgb(233, 225, 236), Color.rgb(50, 44, 52))))

            TYPE_BUILDING -> listOf(
                fill(c(Color.rgb(226, 214, 198), Color.rgb(58, 54, 48))),
                stroke(c(Color.rgb(201, 183, 158), Color.rgb(82, 76, 66)), 2f),
            )

            TYPE_WATER_LINE -> listOf(stroke(c(Color.rgb(127, 184, 200), Color.rgb(74, 116, 138)), 4f))
            TYPE_RAILROAD -> listOf(stroke(c(Color.rgb(176, 176, 176), Color.rgb(110, 110, 110)), 3f))

            TYPE_ROAD_MOTORWAY, TYPE_ROAD_MOTORWAY_LINK -> roadPaints(
                casingColor = c(Color.rgb(217, 143, 95), Color.rgb(110, 70, 45)),
                fillColor = c(Color.rgb(246, 183, 139), Color.rgb(176, 116, 78)),
                width = 11f,
            )
            TYPE_ROAD_MAJOR -> roadPaints(
                casingColor = c(Color.rgb(224, 200, 120), Color.rgb(96, 84, 52)),
                fillColor = c(Color.rgb(251, 227, 161), Color.rgb(156, 140, 92)),
                width = 9f,
            )
            TYPE_ROAD_MINOR -> roadPaints(
                casingColor = c(Color.rgb(217, 212, 204), Color.rgb(66, 66, 66)),
                fillColor = c(Color.WHITE, Color.rgb(150, 150, 150)),
                width = 7f,
            )
            TYPE_ROAD_TRACK -> listOf(stroke(c(Color.rgb(196, 170, 120), Color.rgb(120, 104, 74)), 3f))
            TYPE_ROAD_PATH -> listOf(dashedStroke(c(Color.rgb(180, 150, 110), Color.rgb(120, 100, 74)), 2.5f))
            TYPE_ROAD_TUNNEL -> listOf(dashedStroke(c(Color.rgb(200, 200, 200), Color.rgb(96, 96, 96)), 5f))
            TYPE_BOUNDARY -> listOf(dashedStroke(c(Color.rgb(196, 176, 196), Color.rgb(96, 84, 96)), 2f))

            else -> listOf(stroke(c(Color.rgb(170, 170, 170), Color.rgb(88, 88, 88)), 2f))
        }
    }

    private fun roadPaints(casingColor: Int, fillColor: Int, width: Float): List<Paint> = listOf(
        stroke(casingColor, width).apply { strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND },
        stroke(fillColor, width - 3f).apply { strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND },
    )

    private fun fill(fillColor: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = fillColor
    }

    private fun stroke(strokeColor: Int, width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
        color = strokeColor
    }

    private fun dashedStroke(strokeColor: Int, width: Float): Paint = stroke(strokeColor, width).apply {
        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
    }
}
