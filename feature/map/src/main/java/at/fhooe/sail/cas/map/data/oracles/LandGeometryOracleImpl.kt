package at.fhooe.sail.cas.map.data.oracles

import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Region
import android.os.SystemClock
import android.util.Log
import at.fhooe.sail.cas.core.domain.repositories.LandGeometryOracle
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.repositories.GeoFeatureRepository

private const val TYPE_LANDUSE_FOREST = 6200
private const val TYPE_WATER_POLYGON = 5200

private val ROAD_TYPES = setOf(4100, 4110, 4200, 4300, 4410, 4420)

private const val ROAD_ON_WIDTH = 40f
private const val ROAD_NEAR_WIDTH = 220f

class LandGeometryOracleImpl(
    private val geoFeatureRepository: GeoFeatureRepository,
) : LandGeometryOracle {

    private val features: List<GeoFeature> by lazy { geoFeatureRepository.loadFeatures() }

    private val waterRegion: Region by lazy { polygonRegion(TYPE_WATER_POLYGON) }
    private val forestRegion: Region by lazy { polygonRegion(TYPE_LANDUSE_FOREST) }
    private val roadOnRegion: Region by lazy { roadRegion(ROAD_ON_WIDTH) }
    private val roadNearRegion: Region by lazy { roadRegion(ROAD_NEAR_WIDTH) }

    override fun prepare() {
        val start = SystemClock.elapsedRealtime()
        runCatching {
            waterRegion
            forestRegion
            roadOnRegion
            roadNearRegion
        }
        Log.i("LandGeometryOracle", "prepare() took ${SystemClock.elapsedRealtime() - start} ms")
    }

    override fun isWater(x: Float, y: Float): Boolean = waterRegion.contains(x.toInt(), y.toInt())

    override fun isForest(x: Float, y: Float): Boolean = forestRegion.contains(x.toInt(), y.toInt())

    override fun roadProximity(x: Float, y: Float): Float = when {
        roadOnRegion.contains(x.toInt(), y.toInt()) -> 1f
        roadNearRegion.contains(x.toInt(), y.toInt()) -> 0.5f
        else -> 0f
    }

    private fun polygonRegion(type: Int): Region {
        val combined = Path()
        features.filter { it.type == type }.forEach { feature ->
            combined.addPath(feature.geometry)
        }
        return regionOf(combined)
    }

    private fun roadRegion(strokeWidth: Float): Region {
        val combined = Path()
        val stroked = Path()
        val paint = Paint().apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
        }
        features.filter { it.type in ROAD_TYPES }.forEach { feature ->
            stroked.reset()
            paint.getFillPath(feature.geometry, stroked)
            combined.addPath(stroked)
        }
        return regionOf(combined)
    }

    private fun regionOf(path: Path): Region {
        val bounds = RectF()
        path.computeBounds(bounds, true)
        val region = Region()
        if (bounds.isEmpty) return region
        region.setPath(
            path,
            Region(bounds.left.toInt(), bounds.top.toInt(), bounds.right.toInt(), bounds.bottom.toInt()),
        )
        return region
    }
}
