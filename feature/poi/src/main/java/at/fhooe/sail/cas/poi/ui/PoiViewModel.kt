package at.fhooe.sail.cas.poi.ui

import androidx.lifecycle.ViewModel
import at.fhooe.sail.cas.core.domain.entities.Poi
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository

class PoiViewModel(
    repository: PoiRepository
) : ViewModel() {

    val pois: List<Poi> = repository.fetchPois()
}
