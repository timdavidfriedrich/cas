package at.fhooe.sail.cas.map.ui.extensions

import android.graphics.Rect
import mil.nga.geopackage.BoundingBox

fun BoundingBox.toRect() = Rect(
    minLongitude.toInt(), minLatitude.toInt(),
    maxLongitude.toInt(), maxLatitude.toInt(),
)