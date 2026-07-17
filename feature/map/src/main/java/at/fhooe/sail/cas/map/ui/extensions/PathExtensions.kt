package at.fhooe.sail.cas.map.ui.extensions

import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import androidx.core.graphics.toRect

fun Path.getPathBounds(): Rect {
    val rect = RectF()
    computeBounds(rect)
    return rect.toRect()
}
