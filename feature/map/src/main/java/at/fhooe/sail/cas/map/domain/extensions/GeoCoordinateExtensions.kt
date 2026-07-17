package at.fhooe.sail.cas.map.domain.extensions

import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import mil.nga.proj.ProjectionFactory
import org.locationtech.proj4j.ProjCoordinate

private const val EPSG_WGS84 = 4326L
private const val EPSG_WEB_MERCATOR = 3857L

fun GeoCoordinate.toMapLocation(): MapLocation {
    val wgs84 = ProjectionFactory.getProjection(EPSG_WGS84)
    val webMercator = ProjectionFactory.getProjection(EPSG_WEB_MERCATOR)
    val transform = wgs84.getTransformation(webMercator)
    val locationFeaturePoint = ProjCoordinate(this.longitude, this.latitude)
    val mapLocationFeaturePoint = transform.transform(locationFeaturePoint)
    return MapLocation(
        x = mapLocationFeaturePoint.x.toFloat(),
        y = mapLocationFeaturePoint.y.toFloat(),
    )
}