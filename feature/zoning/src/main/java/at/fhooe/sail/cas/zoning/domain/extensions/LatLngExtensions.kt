package at.fhooe.sail.cas.zoning.domain.extensions

import at.fhooe.sail.cas.zoning.domain.entities.ZoningCoordinate
import com.uber.h3core.util.LatLng

internal fun LatLng.toZoningCoordinate() = ZoningCoordinate(
    latitude = lat,
    longitude = lng,
)