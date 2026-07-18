package at.fhooe.sail.cas.zoning.domain.extensions

import at.fhooe.sail.cas.poi.domain.entities.Poi
import at.fhooe.sail.cas.zoning.domain.entities.ZoningCoordinate
import mil.nga.proj.ProjectionConstants.EPSG_WEB_MERCATOR
import mil.nga.proj.ProjectionConstants.EPSG_WORLD_GEODETIC_SYSTEM
import mil.nga.proj.ProjectionFactory
import org.locationtech.proj4j.ProjCoordinate


private val wgs84 = ProjectionFactory.getProjection(EPSG_WORLD_GEODETIC_SYSTEM.toLong())
private val webMercator = ProjectionFactory.getProjection(EPSG_WEB_MERCATOR.toLong())

fun Poi.toZoningCoordinate(): ZoningCoordinate {
    val transform = webMercator.getTransformation(wgs84)
    val result = transform.transform(
        ProjCoordinate(
            x.toDouble(),
            y.toDouble(),
        )
    )
    return ZoningCoordinate(latitude = result.y, longitude = result.x)
}
