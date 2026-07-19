package at.fhooe.sail.cas.map.ui.render

import android.graphics.Paint
import at.fhooe.sail.cas.map.domain.entities.GeoFeature

interface PresentationSchema {
    fun paintsFor(feature: GeoFeature, scale: Float, dark: Boolean): List<Paint>
}
