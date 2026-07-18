package at.fhooe.sail.cas.map.domain.extensions

import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import mil.nga.proj.ProjectionConstants.EPSG_WEB_MERCATOR
import mil.nga.proj.ProjectionConstants.EPSG_WORLD_GEODETIC_SYSTEM
import mil.nga.proj.ProjectionFactory
import org.locationtech.proj4j.ProjCoordinate


fun MapLocation.toGeoCoordinate(): GeoCoordinate {
    val wgs84 = ProjectionFactory.getProjection(EPSG_WORLD_GEODETIC_SYSTEM.toLong())
    val webMercator = ProjectionFactory.getProjection(EPSG_WEB_MERCATOR.toLong())
    val transform = webMercator.getTransformation(wgs84)
    val mapPoint = ProjCoordinate(this.x.toDouble(), this.y.toDouble())
    val wgsPoint = transform.transform(mapPoint)
    return GeoCoordinate(
        latitude = wgsPoint.y,
        longitude = wgsPoint.x,
    )
}