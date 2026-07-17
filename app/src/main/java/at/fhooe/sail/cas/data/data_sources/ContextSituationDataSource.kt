package at.fhooe.sail.cas.data.data_sources

import at.fhooe.sail.cas.context.domain.entities.ContextSituation
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object ContextSituationDataSource {

    private val _dataFlow = MutableSharedFlow<ContextSituation>(
        replay = 1,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val dataFlow: SharedFlow<ContextSituation> = _dataFlow.asSharedFlow()

    suspend fun emit(value: ContextSituation) = _dataFlow.emit(value)
}
