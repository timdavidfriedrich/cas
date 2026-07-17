package at.fhooe.sail.cas.domain.services

import at.fhooe.sail.cas.context.domain.entities.ContextFeature

interface MainService {
    fun broadcastContextFeatures(features: List<ContextFeature>)
}