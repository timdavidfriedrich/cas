package at.fhooe.sail.cas.map.ui.extensions

import android.graphics.Rect
import at.fhooe.sail.cas.map.domain.entities.GeoFeature

fun List<GeoFeature>.getBoundingBox(): Rect {
    if (isEmpty()) return Rect()
    val rect = this[0].geometry.getPathBounds()
    for (i in 1 until size) {
        rect.union(this[i].geometry.getPathBounds())
    }
    return rect
}
