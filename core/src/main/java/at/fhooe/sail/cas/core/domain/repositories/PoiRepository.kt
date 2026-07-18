package at.fhooe.sail.cas.core.domain.repositories

import at.fhooe.sail.cas.core.domain.entities.Poi

interface PoiRepository {
    fun fetchPois(): List<Poi>
}
