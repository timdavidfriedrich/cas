package at.fhooe.sail.cas.map.ui.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import androidx.core.graphics.withSave
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import at.fhooe.sail.cas.poi.domain.entities.Poi
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

private const val LOCATION_RADIUS = 12f

class MapRenderer(
    private val presentationSchema: PresentationSchema,
    private val zonePresentationSchema: ZonePresentationSchema = ZonePresentationSchema(),
) {

    suspend fun draw(
        target: Bitmap,
        matrix: Matrix,
        features: List<GeoFeature>,
        pois: List<Poi>,
        locations: List<MapLocation>,
        drawLocation: Boolean,
        gridHexPaths: List<Path> = emptyList(),
        pendingHexPaths: List<Path> = emptyList(),
        pendingZoneType: ZoneType? = null,
        claimedHexes: List<ClaimHexRender> = emptyList(),
    ): Bitmap? {
        val canvas = Canvas(target)
        canvas.drawColor(Color.LTGRAY)
        canvas.withSave {

            features.forEach { feature ->
                if (!currentCoroutineContext().isActive) return null
                val path = Path(feature.geometry).apply { transform(matrix) }
                presentationSchema.paintsFor(feature, 1f).forEach { paint ->
                    drawPath(path, paint)
                }
            }

            if (gridHexPaths.isNotEmpty()) {
                val gridPaint = zonePresentationSchema.gridPaint()
                gridHexPaths.forEach { world ->
                    if (!currentCoroutineContext().isActive) return null
                    drawPath(Path(world).apply { transform(matrix) }, gridPaint)
                }
            }

            claimedHexes.forEach { claim ->
                if (!currentCoroutineContext().isActive) return null
                val path = Path(claim.worldPath).apply { transform(matrix) }
                drawPath(path, zonePresentationSchema.claimFillPaint(claim.zoneType, claim.value))
                drawPath(path, zonePresentationSchema.claimStrokePaint(claim.zoneType))
            }

            if (pendingHexPaths.isNotEmpty()) {
                val fill = zonePresentationSchema.pendingFillPaint(pendingZoneType)
                val stroke = zonePresentationSchema.pendingStrokePaint(pendingZoneType)
                pendingHexPaths.forEach { world ->
                    if (!currentCoroutineContext().isActive) return null
                    val path = Path(world).apply { transform(matrix) }
                    drawPath(path, fill)
                    drawPath(path, stroke)
                }
            }

            pois.forEach { poi ->
                if (!currentCoroutineContext().isActive) return null
                val point = FloatArray(2)
                matrix.mapPoints(point, floatArrayOf(poi.x, poi.y))
                drawBitmap(
                    poi.icon,
                    point[0] - poi.icon.width / 2f,
                    point[1] - poi.icon.height,
                    null,
                )
            }

            if (drawLocation) {
                val paint = Paint().apply { color = Color.BLUE }
                locations.forEach { loc ->
                    if (!currentCoroutineContext().isActive) return null
                    val point = FloatArray(2)
                    matrix.mapPoints(point, floatArrayOf(loc.x, loc.y))
                    drawCircle(point[0], point[1], LOCATION_RADIUS, paint)
                }
            }

        }
        return target
    }
}
