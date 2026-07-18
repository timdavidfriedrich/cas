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
import at.fhooe.sail.cas.core.domain.entities.Poi
import at.fhooe.sail.cas.core.domain.entities.PoiCategory
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository

private const val TYPE_PARKING = 1000
private const val TYPE_PARK = 1001
private const val TYPE_BAKERY = 1002
private const val TYPE_SCHOOL = 1003
private const val TYPE_FACTORY = 1004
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

            Poi("poi-park-01", TYPE_PARK, 1615600f, 6168500f, parkMarker(), PoiCategory.PARK),
            Poi("poi-park-02", TYPE_PARK, 1615980f, 6168450f, parkMarker(), PoiCategory.PARK),
            Poi("poi-bakery-01", TYPE_BAKERY, 1615720f, 6168260f, bakeryMarker(), PoiCategory.BAKERY),
            Poi("poi-school-01", TYPE_SCHOOL, 1615500f, 6168180f, schoolMarker(), PoiCategory.SCHOOL),
            Poi("poi-factory-01", TYPE_FACTORY, 1616050f, 6168150f, factoryMarker(), PoiCategory.FACTORY),
        )
    }

    override fun fetchPois(): List<Poi> = pois

    private fun parkingMarker(): Bitmap = createDecoratedBitmap(
        size = MARKER_SIZE,
        resId = R.drawable.ic_parking,
    )

    private fun parkMarker(): Bitmap = createDecoratedBitmap(MARKER_SIZE, R.drawable.ic_park)
    private fun bakeryMarker(): Bitmap = createDecoratedBitmap(MARKER_SIZE, R.drawable.ic_bakery)
    private fun schoolMarker(): Bitmap = createDecoratedBitmap(MARKER_SIZE, R.drawable.ic_school)
    private fun factoryMarker(): Bitmap = createDecoratedBitmap(MARKER_SIZE, R.drawable.ic_factory)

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
