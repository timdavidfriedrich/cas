package at.fhooe.sail.cas.data.repositories

import at.fhooe.sail.cas.data.data_sources.LocationStreamDataSource
import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import at.fhooe.sail.cas.map.domain.repositories.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocationRepositoryImpl : LocationRepository {

    override fun observeLocation(): Flow<GeoCoordinate> =
        LocationStreamDataSource.dataFlow.map { GeoCoordinate(it.latitude, it.longitude) }
}
