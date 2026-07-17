package at.fhooe.sail.cas.poi.data.repositories

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.createBitmap
import at.fhooe.sail.cas.poi.R
import at.fhooe.sail.cas.poi.domain.entities.Poi
import at.fhooe.sail.cas.poi.domain.repositories.PoiRepository

private const val TYPE_PARKING = 1000
private const val MARKER_SIZE = 60

class PoiRepositoryImpl(
    private val context: Context,
) : PoiRepository {

    private val pois: List<Poi> by lazy {
        listOf(
            Poi("poi-01", TYPE_PARKING, 1615849f, 6168341f, parkingMarker()),
            Poi("poi-02", TYPE_PARKING, 1615869f, 6168309f, parkingMarker()),
            Poi("poi-03", TYPE_PARKING, 1615841f, 6168300f, parkingMarker()),
            Poi("poi-04", TYPE_PARKING, 1615900f, 6168215f, parkingMarker()),
            Poi("poi-05", TYPE_PARKING, 1616000f, 6168231f, parkingMarker()),
            Poi("poi-06", TYPE_PARKING, 1615458f, 6168318f, parkingMarker()),
            Poi("poi-07", TYPE_PARKING, 1615360f, 6168388f, parkingMarker()),
            Poi("poi-08", TYPE_PARKING, 1615845f, 6168394f, parkingMarker()),
        )
    }

    override fun fetchPois(): List<Poi> = pois

    private fun parkingMarker(): Bitmap = createDecoratedBitmap(
        size = MARKER_SIZE,
        resId = R.drawable.parking_24dp,
    )

    private fun createDecoratedBitmap(size: Int, resId: Int): Bitmap {
        val drawable = AppCompatResources.getDrawable(context, resId)
            ?: throw IllegalArgumentException("Drawable not found")

        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val strokeWidth = 2f
        val cornerRadius = 10f

        val offset = strokeWidth / 2f
        val rect = RectF(
            offset,
            offset,
            size.toFloat() - offset,
            size.toFloat() - offset,
        )

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.color = Color.BLACK
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)

        val padding = 8
        val iconSize = size - 2 * padding
        val left = (size - iconSize) / 2
        val top = (size - iconSize) / 2
        drawable.setBounds(left, top, left + iconSize, top + iconSize)
        drawable.draw(canvas)
        return bitmap
    }
}
