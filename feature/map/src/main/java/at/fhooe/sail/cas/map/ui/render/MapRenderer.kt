package at.fhooe.sail.cas.map.ui.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.withSave
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import at.fhooe.sail.cas.core.domain.entities.Poi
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
        pendingHexes: List<PendingHexRender> = emptyList(),
        claimedHexes: List<ClaimHexRender> = emptyList(),
        highlightHexPath: Path? = null,
    ): Bitmap? {
        val canvas = Canvas(target)
        canvas.drawColor(Color.rgb(242, 239, 233))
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

            highlightHexPath?.let { world ->
                drawPath(
                    Path(world).apply { transform(matrix) },
                    zonePresentationSchema.highlightStrokePaint(),
                )
            }

            val labelFillPaint = zonePresentationSchema.zoneLabelFillPaint()
            claimedHexes.forEach { claim ->
                val label = claim.label ?: return@forEach
                if (!currentCoroutineContext().isActive) return null
                val worldBounds = RectF()
                claim.worldPath.computeBounds(worldBounds, true)
                val centre = floatArrayOf(worldBounds.centerX(), worldBounds.centerY())
                matrix.mapPoints(centre)
                val baseline = centre[1] + labelFillPaint.textSize / 3f
                drawText(label, centre[0], baseline, zonePresentationSchema.zoneLabelOutlinePaint(claim.zoneType))
                drawText(label, centre[0], baseline, labelFillPaint)
            }

            pendingHexes.forEach { pending ->
                if (!currentCoroutineContext().isActive) return null
                val path = Path(pending.worldPath).apply { transform(matrix) }
                drawPath(path, zonePresentationSchema.pendingFillPaint(pending.zoneType))
                drawPath(path, zonePresentationSchema.pendingStrokePaint(pending.zoneType))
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
