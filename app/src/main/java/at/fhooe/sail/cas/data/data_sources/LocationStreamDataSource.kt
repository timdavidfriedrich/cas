package at.fhooe.sail.cas.data.data_sources

import at.fhooe.sail.cas.data.models.DeviceLocation
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object LocationStreamDataSource {

    private val _dataFlow = MutableSharedFlow<DeviceLocation>(
        replay = 1,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val dataFlow: SharedFlow<DeviceLocation> = _dataFlow.asSharedFlow()

    suspend fun emit(value: DeviceLocation) = _dataFlow.emit(value)
}
