package at.fhooe.sail.cas.context.ui

import androidx.lifecycle.ViewModel
import at.fhooe.sail.cas.context.domain.entities.ContextFeature
import at.fhooe.sail.cas.context.domain.entities.ContextValue
import at.fhooe.sail.cas.context.domain.repositories.ContextRepository

class ContextViewModel(
    private val contextRepository: ContextRepository,
) : ViewModel() {

    fun testBroadcast() {
        val feature = ContextFeature(
            id = "DayTimeContext",
            type = 5000,
            value = ContextValue.StringValue("Day"),
        )
        contextRepository.broadcast(listOf(feature))
    }
}
