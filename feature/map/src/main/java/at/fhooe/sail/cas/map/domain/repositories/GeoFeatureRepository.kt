package at.fhooe.sail.cas.map.domain.repositories

import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import mil.nga.geopackage.BoundingBox

interface GeoFeatureRepository {

    fun loadFeatures(): List<GeoFeature>

    fun getInitialBoundingBox(): BoundingBox?

    fun close()
}
