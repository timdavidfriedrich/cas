package at.fhooe.sail.cas.core.data.repositories

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import at.fhooe.sail.cas.core.R
import at.fhooe.sail.cas.core.domain.entities.Poi
import at.fhooe.sail.cas.core.domain.entities.PoiCategory
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository

private const val TYPE_PARKING = 1000
private const val TYPE_PARK = 1001
private const val TYPE_BAKERY = 1002
private const val TYPE_SCHOOL = 1003
private const val TYPE_FACTORY = 1004
private const val TYPE_COMPANY = 1005
private const val TYPE_SUPERMARKET = 1006
private const val TYPE_DOCTOR = 1007
private const val TYPE_UNIVERSITY = 1008
private const val MARKER_SIZE = 60

class PoiRepositoryImpl(
    private val context: Context,
) : PoiRepository {

    private val pointsOfInterest: List<Poi> by lazy {
        listOf(
            Poi("poi-parking-01", TYPE_PARKING, 1615849f, 6168341f, marker(R.drawable.ic_parking), PoiCategory.PARKING),
            Poi("poi-parking-02", TYPE_PARKING, 1615360f, 6168388f, marker(R.drawable.ic_parking), PoiCategory.PARKING),
            Poi("poi-park-01", TYPE_PARK, 1615600f, 6168500f, marker(R.drawable.ic_park), PoiCategory.PARK),
            Poi("poi-park-02", TYPE_PARK, 1615980f, 6168450f, marker(R.drawable.ic_park), PoiCategory.PARK),
            Poi("poi-bakery-01", TYPE_BAKERY, 1615720f, 6168260f, marker(R.drawable.ic_bakery), PoiCategory.BAKERY),
            Poi("poi-school-01", TYPE_SCHOOL, 1615500f, 6168180f, marker(R.drawable.ic_school), PoiCategory.SCHOOL),
            Poi("poi-factory-01", TYPE_FACTORY, 1616050f, 6168150f, marker(R.drawable.ic_factory), PoiCategory.FACTORY),
            Poi("poi-company-01", TYPE_COMPANY, 1615900f, 6168360f, marker(R.drawable.ic_company), PoiCategory.COMPANY),
            Poi("poi-company-02", TYPE_COMPANY, 1616010f, 6168300f, marker(R.drawable.ic_company), PoiCategory.COMPANY),
            Poi("poi-supermarket-01", TYPE_SUPERMARKET, 1615780f, 6168400f, marker(R.drawable.ic_supermarket), PoiCategory.SUPERMARKET),
            Poi("poi-doctor-01", TYPE_DOCTOR, 1615560f, 6168320f, marker(R.drawable.ic_doctor), PoiCategory.DOCTOR),
            Poi("poi-university-01", TYPE_UNIVERSITY, 1615680f, 6168540f, marker(R.drawable.ic_university), PoiCategory.UNIVERSITY),
        )
    }

    override fun fetchPois(): List<Poi> = pointsOfInterest

    private fun marker(drawableResourceId: Int): Bitmap {
        val drawable = ResourcesCompat.getDrawable(context.resources, drawableResourceId, context.theme)
            ?: throw IllegalArgumentException("Drawable not found")

        val bitmap = createBitmap(MARKER_SIZE, MARKER_SIZE)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val strokeWidth = 2f
        val cornerRadius = 10f
        val offset = strokeWidth / 2f
        val rectangle = RectF(offset, offset, MARKER_SIZE - offset, MARKER_SIZE - offset)

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(rectangle, cornerRadius, cornerRadius, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.color = Color.BLACK
        canvas.drawRoundRect(rectangle, cornerRadius, cornerRadius, paint)

        val padding = 8
        val iconSize = MARKER_SIZE - 2 * padding
        drawable.setBounds(padding, padding, padding + iconSize, padding + iconSize)
        drawable.draw(canvas)
        return bitmap
    }
}
