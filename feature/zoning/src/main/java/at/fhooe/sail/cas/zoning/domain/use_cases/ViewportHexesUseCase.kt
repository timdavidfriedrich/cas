package at.fhooe.sail.cas.zoning.domain.use_cases

import android.util.Log
import at.fhooe.sail.cas.zoning.domain.constants.H3_RESOLUTION
import at.fhooe.sail.cas.zoning.domain.entities.HexCell
import at.fhooe.sail.cas.zoning.domain.extensions.toZoningCoordinate
import com.uber.h3core.H3Core
import com.uber.h3core.util.LatLng

private const val TAG = "ViewportHexesUseCase"

private const val VIEWPORT_HEX_CAP: Int = 2000

class ViewportHexesUseCase(
    private val h3: H3Core,
) {
    operator fun invoke(south: Double, west: Double, north: Double, east: Double): List<HexCell> {
        val polygon = listOf(
            LatLng(south, west),
            LatLng(south, east),
            LatLng(north, east),
            LatLng(north, west),
        )
        val cells = try {
            h3.polygonToCells(
                polygon,
                emptyList<List<LatLng>>(),
                H3_RESOLUTION,
            )
        } catch (e: Exception) {
            Log.e(TAG, "polygonToCells failed", e)
            emptyList<Long>()
        }
        if (cells.size > VIEWPORT_HEX_CAP) {
            Log.w(TAG, "viewport has ${cells.size} hexes; capping at $VIEWPORT_HEX_CAP")
        }
        return cells.take(VIEWPORT_HEX_CAP).map { cell ->
            HexCell(
                id = h3.h3ToString(cell),
                boundary = h3.cellToBoundary(cell).map { it.toZoningCoordinate() },
            )
        }
    }
}
