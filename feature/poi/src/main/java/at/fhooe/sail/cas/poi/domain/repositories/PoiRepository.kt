package at.fhooe.sail.cas.poi.domain.repositories

import at.fhooe.sail.cas.poi.domain.entities.Poi

interface PoiRepository {
    fun fetchPois(): List<Poi>
}
