package at.fhooe.sail.cas.map.domain.repositories

import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapBounds

interface GeoFeatureRepository {

    fun loadFeatures(): List<GeoFeature>

    fun getInitBounds(): MapBounds?

    fun close()
}
