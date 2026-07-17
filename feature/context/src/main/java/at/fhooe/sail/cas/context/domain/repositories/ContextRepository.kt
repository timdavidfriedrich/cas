package at.fhooe.sail.cas.context.domain.repositories

import at.fhooe.sail.cas.context.domain.entities.ContextFeature
import at.fhooe.sail.cas.context.domain.entities.ContextSituation
import kotlinx.coroutines.flow.Flow

interface ContextRepository {

    fun observeSituations(): Flow<ContextSituation>

    fun broadcast(features: List<ContextFeature>)
}
