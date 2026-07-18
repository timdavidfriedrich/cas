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

    override fun paintsFor(feature: GeoFeature, scale: Float): List<Paint> = when (feature.type) {
        TYPE_WATER_POLYGON -> listOf(fill(Color.rgb(170, 211, 223)))
        TYPE_LANDUSE_FOREST -> listOf(fill(Color.rgb(199, 224, 190)))
        TYPE_LANDUSE_FARMLAND -> listOf(fill(Color.rgb(227, 236, 203)))
        TYPE_LANDUSE_CEMETERY -> listOf(fill(Color.rgb(214, 224, 208)))
        TYPE_LANDUSE_RESIDENTIAL -> listOf(fill(Color.rgb(236, 232, 225)))
        TYPE_LANDUSE_COMMERCIAL -> listOf(fill(Color.rgb(233, 225, 236)))

        TYPE_BUILDING -> listOf(
            fill(Color.rgb(226, 214, 198)),
            stroke(Color.rgb(201, 183, 158), 2f),
        )

        TYPE_WATER_LINE -> listOf(stroke(Color.rgb(127, 184, 200), 4f))
        TYPE_RAILROAD -> listOf(stroke(Color.rgb(176, 176, 176), 3f))

        TYPE_ROAD_MOTORWAY, TYPE_ROAD_MOTORWAY_LINK -> roadPaints(
            casingColor = Color.rgb(217, 143, 95),
            fillColor = Color.rgb(246, 183, 139),
            width = 11f,
        )
        TYPE_ROAD_MAJOR -> roadPaints(
            casingColor = Color.rgb(224, 200, 120),
            fillColor = Color.rgb(251, 227, 161),
            width = 9f,
        )
        TYPE_ROAD_MINOR -> roadPaints(
            casingColor = Color.rgb(217, 212, 204),
            fillColor = Color.WHITE,
            width = 7f,
        )
        TYPE_ROAD_TRACK -> listOf(stroke(Color.rgb(196, 170, 120), 3f))
        TYPE_ROAD_PATH -> listOf(dashedStroke(Color.rgb(180, 150, 110), 2.5f))
        TYPE_ROAD_TUNNEL -> listOf(dashedStroke(Color.rgb(200, 200, 200), 5f))
        TYPE_BOUNDARY -> listOf(dashedStroke(Color.rgb(196, 176, 196), 2f))

        else -> listOf(stroke(Color.rgb(170, 170, 170), 2f))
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
