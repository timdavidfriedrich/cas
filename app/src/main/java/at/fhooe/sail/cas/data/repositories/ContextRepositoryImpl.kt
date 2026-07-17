package at.fhooe.sail.cas.data.repositories

import at.fhooe.sail.cas.context.domain.entities.ContextFeature
import at.fhooe.sail.cas.context.domain.entities.ContextSituation
import at.fhooe.sail.cas.context.domain.repositories.ContextRepository
import at.fhooe.sail.cas.data.data_sources.ContextSituationDataSource
import at.fhooe.sail.cas.data.services.MainServiceConnection
import kotlinx.coroutines.flow.Flow

class ContextRepositoryImpl : ContextRepository {

    override fun observeSituations(): Flow<ContextSituation> = ContextSituationDataSource.dataFlow

    override fun broadcast(features: List<ContextFeature>) {
        MainServiceConnection.getService()?.broadcastContextFeatures(features)
    }
}
