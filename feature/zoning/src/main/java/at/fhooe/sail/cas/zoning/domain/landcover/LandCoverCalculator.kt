package at.fhooe.sail.cas.zoning.domain.landcover

import at.fhooe.sail.cas.core.domain.entities.LandCover
import at.fhooe.sail.cas.core.domain.repositories.LandGeometryOracle
import at.fhooe.sail.cas.zoning.domain.constants.H3_RESOLUTION
import com.uber.h3core.H3Core
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

private const val SAMPLE_RESOLUTION = H3_RESOLUTION + 1
private const val EARTH_HALF_CIRCUMFERENCE = 20037508.342789244

class LandCoverCalculator(
    private val h3: H3Core,
    private val landGeometryOracle: LandGeometryOracle,
) {
    private val cache = HashMap<Long, LandCover>()

    fun forCell(cell: Long): LandCover = cache.getOrPut(cell) {
        runCatching { compute(cell) }.getOrDefault(LandCover.NONE)
    }

    private fun compute(cell: Long): LandCover {
        val children = h3.cellToChildren(cell, SAMPLE_RESOLUTION)
        var waterSamples = 0
        var forestSamples = 0
        children.forEach { child ->
            val location = h3.cellToLatLng(child)
            val (x, y) = toWebMercator(location.lat, location.lng)
            if (landGeometryOracle.isWater(x, y)) waterSamples++
            if (landGeometryOracle.isForest(x, y)) forestSamples++
        }
        val sampleCount = children.size.coerceAtLeast(1)

        val center = h3.cellToLatLng(cell)
        val (centerX, centerY) = toWebMercator(center.lat, center.lng)
        val roadProximity = landGeometryOracle.roadProximity(centerX, centerY)

        return LandCover(
            waterFraction = waterSamples.toFloat() / sampleCount,
            forestFraction = forestSamples.toFloat() / sampleCount,
            roadProximity = roadProximity,
        )
    }

    private fun toWebMercator(latitude: Double, longitude: Double): Pair<Float, Float> {
        val x = longitude * EARTH_HALF_CIRCUMFERENCE / 180.0
        val y = ln(tan((90.0 + latitude) * PI / 360.0)) / (PI / 180.0) * (EARTH_HALF_CIRCUMFERENCE / 180.0)
        return x.toFloat() to y.toFloat()
    }
}
