package at.fhooe.sail.cas.map.domain.use_cases

import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import at.fhooe.sail.cas.map.domain.entities.MapPoint
import mil.nga.proj.ProjectionFactory
import org.locationtech.proj4j.ProjCoordinate

private const val EPSG_WGS84 = 4326L
private const val EPSG_WEB_MERCATOR = 3857L

class ProjectLocationUseCase {

    private val transform = ProjectionFactory.getProjection(EPSG_WGS84)
        .getTransformation(ProjectionFactory.getProjection(EPSG_WEB_MERCATOR))

    operator fun invoke(coordinate: GeoCoordinate): MapPoint {
        val projected = transform.transform(
            ProjCoordinate(coordinate.longitude, coordinate.latitude)
        )
        return MapPoint(projected.x.toFloat(), projected.y.toFloat())
    }
}
