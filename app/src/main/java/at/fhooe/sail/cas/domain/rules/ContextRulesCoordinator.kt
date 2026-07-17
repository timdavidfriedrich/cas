package at.fhooe.sail.cas.domain.rules

import at.fhooe.sail.cas.domain.use_cases.ApplyContextRulesUseCase
import at.fhooe.sail.cas.map.domain.controllers.MapController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ContextRulesCoordinator(
    private val applyContextRules: ApplyContextRulesUseCase,
    private val mapController: MapController,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun start() {
        scope.launch {
            applyContextRules(mapController)
        }
    }
}
