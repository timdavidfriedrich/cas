package at.fhooe.sail.cas.map.domain.repositories

import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun observeLocation(): Flow<GeoCoordinate>
}
