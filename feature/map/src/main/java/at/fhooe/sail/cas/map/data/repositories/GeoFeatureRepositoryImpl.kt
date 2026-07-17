package at.fhooe.sail.cas.map.data.repositories

import android.content.Context
import android.graphics.Path
import android.util.Log
import at.fhooe.sail.cas.map.data.models.LayerDefinition
import at.fhooe.sail.cas.map.data.models.OsmLayerCatalog
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapBounds
import at.fhooe.sail.cas.map.domain.repositories.GeoFeatureRepository
import mil.nga.geopackage.BoundingBox
import mil.nga.geopackage.GeoPackage
import mil.nga.geopackage.GeoPackageFactory
import mil.nga.geopackage.features.index.FeatureIndexManager
import mil.nga.geopackage.features.user.FeatureDao
import mil.nga.sf.Geometry
import mil.nga.sf.GeometryType
import mil.nga.sf.LineString
import mil.nga.sf.MultiLineString
import mil.nga.sf.MultiPolygon
import mil.nga.sf.Point
import mil.nga.sf.Polygon

private const val TAG = "GeoFeatureRepositoryImpl"

private const val DB_NAME = "Hagenberg-3857"
private const val ASSET_FILE = "Gemeinde-Hagenberg-3857.gpkg"

class GeoFeatureRepositoryImpl(
    private val context: Context,
) : GeoFeatureRepository {

    private val manager = GeoPackageFactory.getManager(context)
    private var geoPackage: GeoPackage? = null

    private val initBounds = BoundingBox(
        1615309.0, 6168072.0,
        1616175.0, 6168652.0,
    )

    override fun loadFeatures(): List<GeoFeature> {
        importIfNeeded()
        open()
        return fetchFeatures(OsmLayerCatalog.layers)
    }

    override fun getInitBounds(): MapBounds = MapBounds(
        minX = initBounds.minLongitude, minY = initBounds.minLatitude,
        maxX = initBounds.maxLongitude, maxY = initBounds.maxLatitude,
    )

    override fun close() {
        Log.i(TAG, "close()")
        geoPackage?.close()
    }

    private fun importIfNeeded() {
        if (!manager.exists(DB_NAME)) {
            context.assets.open(ASSET_FILE).use { inputStream ->
                manager.importGeoPackage(DB_NAME, inputStream)
            }
        }
    }

    private fun open() {
        Log.i(TAG, "open() GeoPackage ($DB_NAME)")
        geoPackage = manager.open(DB_NAME)
    }

    private fun fetchFeatures(layers: List<LayerDefinition>): List<GeoFeature> {
        val resultList = mutableListOf<GeoFeature>()
        val gp = geoPackage ?: return emptyList()

        layers.forEach { layer ->
            val featureDao: FeatureDao = gp.getFeatureDao(layer.table)
            val featureIndex = FeatureIndexManager(context, gp, featureDao)
            val results = featureIndex.query(layer.filter)

            try {
                val iterator = results.iterator()
                while (iterator.hasNext()) {
                    val featureRow = iterator.next()
                    val geometryData = featureRow.geometry
                    if (geometryData != null && !geometryData.isEmpty) {
                        val geometry = geometryData.geometry
                        val path = Path().apply { fillType = Path.FillType.EVEN_ODD }

                        when (geometry.geometryType) {
                            GeometryType.POINT -> {
                                val pt = geometry as Point
                                path.addCircle(
                                    pt.x.toFloat(),
                                    pt.y.toFloat(),
                                    1f,
                                    Path.Direction.CW,
                                )
                            }

                            GeometryType.LINESTRING, GeometryType.MULTILINESTRING ->
                                addLineToPath(path, geometry)

                            GeometryType.POLYGON, GeometryType.MULTIPOLYGON ->
                                addPolygonToPath(path, geometry)

                            else -> Log.w(TAG, "fetchFeatures() unexpected geometry type")
                        }

                        resultList.add(
                            GeoFeature(
                                id = featureRow.getValue("fid").toString(),
                                type = layer.type,
                                attributes = mapOf(),
                                geometry = path,
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "fetchFeatures() error reading cursor for ${layer.table}", e)
            } finally {
                results.close()
                featureIndex.close()
            }
        }
        return resultList
    }

    private fun addLineToPath(path: Path, geometry: Geometry) {
        when (geometry) {
            is LineString -> {
                val points = geometry.points
                if (points.isNotEmpty()) {
                    path.moveTo(points[0].x.toFloat(), points[0].y.toFloat())
                    for (i in 1 until points.size) {
                        path.lineTo(points[i].x.toFloat(), points[i].y.toFloat())
                    }
                }
            }

            is MultiLineString -> geometry.lineStrings.forEach {
                addLineToPath(path, it)
            }
        }
    }

    private fun addPolygonToPath(path: Path, geometry: Geometry) {
        when (geometry) {
            is Polygon -> geometry.rings.forEach { ring ->
                val points = ring.points
                if (points.isNotEmpty()) {
                    path.moveTo(points[0].x.toFloat(), points[0].y.toFloat())
                    for (i in 1 until points.size) {
                        path.lineTo(points[i].x.toFloat(), points[i].y.toFloat())
                    }
                    path.close()
                }
            }

            is MultiPolygon -> geometry.polygons.forEach {
                addPolygonToPath(path, it)
            }
        }
    }
}
