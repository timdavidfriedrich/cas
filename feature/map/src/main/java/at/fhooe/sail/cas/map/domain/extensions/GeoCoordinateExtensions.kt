package at.fhooe.sail.cas.map.domain.extensions

import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import mil.nga.proj.ProjectionConstants.EPSG_WEB_MERCATOR
import mil.nga.proj.ProjectionConstants.EPSG_WORLD_GEODETIC_SYSTEM
import mil.nga.proj.ProjectionFactory
import org.locationtech.proj4j.ProjCoordinate


fun GeoCoordinate.toMapLocation(): MapLocation {
    val wgs84 = ProjectionFactory.getProjection(EPSG_WORLD_GEODETIC_SYSTEM.toLong())
    val webMercator = ProjectionFactory.getProjection(EPSG_WEB_MERCATOR.toLong())
    val transform = wgs84.getTransformation(webMercator)
    val locationFeaturePoint = ProjCoordinate(this.longitude, this.latitude)
    val mapLocationFeaturePoint = transform.transform(locationFeaturePoint)
    return MapLocation(
        x = mapLocationFeaturePoint.x.toFloat(),
        y = mapLocationFeaturePoint.y.toFloat(),
    )
}