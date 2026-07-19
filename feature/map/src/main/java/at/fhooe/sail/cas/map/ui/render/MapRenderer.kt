package at.fhooe.sail.cas.map.ui.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.withSave
import at.fhooe.sail.cas.core.domain.entities.Poi
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val LOCATION_RADIUS = 12f
private const val FLAG_RADIUS = 22f
private const val FLAG_SPACING = 54f

private const val POI_COLLISION_DISTANCE = 48f
private const val POI_FAN_MIN_RADIUS = 46f
private const val POI_FAN_SPACING = 46f
private const val POI_CLUSTER_CAP = 4
private const val POI_ANCHOR_DOT_RADIUS = 5f
private const val POI_STEM_WIDTH = 2.5f
private const val POI_BADGE_RADIUS = 22f

private enum class LandFlag { WATER, FOREST, ROAD }

private class PoiPlacement(
    val icon: Bitmap,
    val left: Float,
    val top: Float,
    val originX: Float,
    val originY: Float,
    val tipX: Float,
    val tipY: Float,
    val stem: Boolean,
)

private class PoiBadge(
    val x: Float,
    val y: Float,
    val count: Int,
    val originX: Float,
    val originY: Float,
)

class MapRenderer(
    private val presentationSchema: PresentationSchema,
    private val zonePresentationSchema: ZonePresentationSchema = ZonePresentationSchema(),
) {

    private val flagOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.WHITE
    }
    private val waterFlagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(30, 136, 229) }
    private val forestFlagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(56, 142, 60) }
    private val roadFlagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(97, 97, 97) }

    private val poiStemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = POI_STEM_WIDTH
        color = Color.rgb(97, 97, 97)
    }
    private val poiAnchorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(97, 97, 97) }
    private val poiBadgeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val poiBadgeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.BLACK
    }
    private val poiBadgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textAlign = Paint.Align.CENTER
        textSize = 26f
        isFakeBoldText = true
    }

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
        lens: MapLens = MapLens.POI,
        dark: Boolean = false,
    ): Bitmap? {
        val canvas = Canvas(target)
        canvas.drawColor(if (dark) Color.rgb(26, 28, 30) else Color.rgb(242, 239, 233))
        canvas.withSave {

            features.forEach { feature ->
                if (!currentCoroutineContext().isActive) return null
                val path = Path(feature.geometry).apply { transform(matrix) }
                presentationSchema.paintsFor(feature, 1f, dark).forEach { paint ->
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

            if (lens == MapLens.POI) {
                val (placements, badges) = layoutPois(pois, matrix)
                placements.forEach { placement ->
                    if (placement.stem) {
                        drawLine(placement.originX, placement.originY, placement.tipX, placement.tipY, poiStemPaint)
                    }
                }
                badges.forEach { badge ->
                    drawLine(badge.originX, badge.originY, badge.x, badge.y, poiStemPaint)
                }
                placements.forEach { placement ->
                    if (placement.stem) {
                        drawCircle(placement.originX, placement.originY, POI_ANCHOR_DOT_RADIUS, poiAnchorPaint)
                    }
                }
                badges.forEach { badge ->
                    drawCircle(badge.originX, badge.originY, POI_ANCHOR_DOT_RADIUS, poiAnchorPaint)
                }
                placements.forEach { placement ->
                    if (!currentCoroutineContext().isActive) return null
                    drawBitmap(placement.icon, placement.left, placement.top, null)
                }
                badges.forEach { badge ->
                    drawCircle(badge.x, badge.y, POI_BADGE_RADIUS, poiBadgeFillPaint)
                    drawCircle(badge.x, badge.y, POI_BADGE_RADIUS, poiBadgeStrokePaint)
                    val baseline = badge.y - (poiBadgeTextPaint.descent() + poiBadgeTextPaint.ascent()) / 2f
                    drawText("+${badge.count}", badge.x, baseline, poiBadgeTextPaint)
                }
            }

            if (lens == MapLens.LAND) {
                claimedHexes.forEach { claim ->
                    if (!currentCoroutineContext().isActive) return null
                    val flags = buildList {
                        if (claim.onWater) add(LandFlag.WATER)
                        if (claim.onForest) add(LandFlag.FOREST)
                        if (claim.onRoad) add(LandFlag.ROAD)
                    }
                    if (flags.isEmpty()) return@forEach
                    val worldBounds = RectF()
                    claim.worldPath.computeBounds(worldBounds, true)
                    val centre = floatArrayOf(worldBounds.centerX(), worldBounds.centerY())
                    matrix.mapPoints(centre)
                    val startX = centre[0] - (flags.size - 1) * FLAG_SPACING / 2f
                    flags.forEachIndexed { index, flag ->
                        drawLandFlag(this, startX + index * FLAG_SPACING, centre[1], flag)
                    }
                }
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

    private fun layoutPois(pois: List<Poi>, matrix: Matrix): Pair<List<PoiPlacement>, List<PoiBadge>> {
        if (pois.isEmpty()) return emptyList<PoiPlacement>() to emptyList()

        val screenX = FloatArray(pois.size)
        val screenY = FloatArray(pois.size)
        val point = FloatArray(2)
        pois.forEachIndexed { index, poi ->
            point[0] = poi.x
            point[1] = poi.y
            matrix.mapPoints(point)
            screenX[index] = point[0]
            screenY[index] = point[1]
        }

        val parent = IntArray(pois.size) { it }
        fun find(node: Int): Int {
            var root = node
            while (parent[root] != root) root = parent[root]
            var current = node
            while (parent[current] != root) {
                val next = parent[current]
                parent[current] = root
                current = next
            }
            return root
        }
        for (i in pois.indices) {
            for (j in i + 1 until pois.size) {
                val dx = screenX[i] - screenX[j]
                val dy = screenY[i] - screenY[j]
                if (dx * dx + dy * dy < POI_COLLISION_DISTANCE * POI_COLLISION_DISTANCE) {
                    parent[find(i)] = find(j)
                }
            }
        }

        val placements = mutableListOf<PoiPlacement>()
        val badges = mutableListOf<PoiBadge>()
        pois.indices.groupBy { find(it) }.values.forEach { group ->
            if (group.size == 1) {
                val index = group.first()
                val icon = pois[index].icon
                placements.add(
                    PoiPlacement(
                        icon = icon,
                        left = screenX[index] - icon.width / 2f,
                        top = screenY[index] - icon.height,
                        originX = 0f,
                        originY = 0f,
                        tipX = 0f,
                        tipY = 0f,
                        stem = false,
                    )
                )
                return@forEach
            }

            val ordered = group.sortedWith(compareBy({ pois[it].category.ordinal }, { pois[it].id }))
            val centroidX = group.sumOf { screenX[it].toDouble() }.toFloat() / group.size
            val centroidY = group.sumOf { screenY[it].toDouble() }.toFloat() / group.size
            val shown = min(ordered.size, POI_CLUSTER_CAP)
            val hasBadge = ordered.size > POI_CLUSTER_CAP
            val slots = shown + if (hasBadge) 1 else 0
            val radius = max(POI_FAN_MIN_RADIUS, slots * POI_FAN_SPACING / (2f * PI.toFloat()))
            val step = 2f * PI.toFloat() / slots
            val start = -PI.toFloat() / 2f

            for (slot in 0 until shown) {
                val angle = start + slot * step
                val slotX = centroidX + radius * cos(angle)
                val slotY = centroidY + radius * sin(angle)
                val icon = pois[ordered[slot]].icon
                placements.add(
                    PoiPlacement(
                        icon = icon,
                        left = slotX - icon.width / 2f,
                        top = slotY - icon.height / 2f,
                        originX = centroidX,
                        originY = centroidY,
                        tipX = slotX,
                        tipY = slotY + icon.height / 2f,
                        stem = true,
                    )
                )
            }

            if (hasBadge) {
                val angle = start + shown * step
                badges.add(
                    PoiBadge(
                        x = centroidX + radius * cos(angle),
                        y = centroidY + radius * sin(angle),
                        count = ordered.size - shown,
                        originX = centroidX,
                        originY = centroidY,
                    )
                )
            }
        }

        return placements to badges
    }

    private fun drawLandFlag(canvas: Canvas, x: Float, y: Float, flag: LandFlag) {
        when (flag) {
            LandFlag.WATER -> {
                canvas.drawCircle(x, y, FLAG_RADIUS, waterFlagPaint)
                canvas.drawCircle(x, y, FLAG_RADIUS, flagOutlinePaint)
            }
            LandFlag.FOREST -> {
                val path = Path().apply {
                    moveTo(x, y - FLAG_RADIUS)
                    lineTo(x + FLAG_RADIUS, y + FLAG_RADIUS)
                    lineTo(x - FLAG_RADIUS, y + FLAG_RADIUS)
                    close()
                }
                canvas.drawPath(path, forestFlagPaint)
                canvas.drawPath(path, flagOutlinePaint)
            }
            LandFlag.ROAD -> {
                val rect = RectF(x - FLAG_RADIUS, y - FLAG_RADIUS * 0.55f, x + FLAG_RADIUS, y + FLAG_RADIUS * 0.55f)
                canvas.drawRoundRect(rect, FLAG_RADIUS * 0.35f, FLAG_RADIUS * 0.35f, roadFlagPaint)
                canvas.drawRoundRect(rect, FLAG_RADIUS * 0.35f, FLAG_RADIUS * 0.35f, flagOutlinePaint)
            }
        }
    }
}
