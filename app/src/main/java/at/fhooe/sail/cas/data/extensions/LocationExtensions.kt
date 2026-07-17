package at.fhooe.sail.cas.data.extensions

import android.location.Location
import at.fhooe.sail.cas.data.models.DeviceLocation

fun Location.toDeviceLocation() = DeviceLocation(
    latitude = latitude,
    longitude = longitude,
)