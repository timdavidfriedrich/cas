package at.fhooe.sail.cas.core.data.repositories

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.Log
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import at.fhooe.sail.cas.core.R
import at.fhooe.sail.cas.core.domain.entities.Poi
import at.fhooe.sail.cas.core.domain.entities.PoiCategory
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

private const val TAG = "PoiRepositoryImpl"
private const val GEOJSON_ASSET = "export.geojson"
private const val MARKER_SIZE = 60
private const val EARTH_HALF_CIRCUMFERENCE = 20037508.342789244

class PoiRepositoryImpl(
    private val context: Context,
) : PoiRepository {

    private val iconByCategory: Map<PoiCategory, Bitmap> by lazy {
        PoiCategory.entries.associateWith { marker(drawableFor(it)) }
    }

    private val pointsOfInterest: List<Poi> by lazy { loadFromGeoJson() }

    override fun fetchPois(): List<Poi> = pointsOfInterest

    private fun loadFromGeoJson(): List<Poi> = try {
        val content = context.assets.open(GEOJSON_ASSET).bufferedReader().use { it.readText() }
        val features = JSONObject(content).getJSONArray("features")
        val result = mutableListOf<Poi>()
        for (index in 0 until features.length()) {
            val feature = features.getJSONObject(index)
            val category = categoryFor(feature.getJSONObject("properties")) ?: continue
            val coordinates = feature.getJSONObject("geometry").optJSONArray("coordinates") ?: continue
            val longitude = coordinates.getDouble(0)
            val latitude = coordinates.getDouble(1)
            val (x, y) = longitudeLatitudeToWebMercator(longitude, latitude)
            result.add(
                Poi(
                    id = feature.optString("id", "poi-$index"),
                    type = category.ordinal,
                    x = x,
                    y = y,
                    icon = iconByCategory.getValue(category),
                    category = category,
                )
            )
        }
        result
    } catch (exception: Exception) {
        Log.e(TAG, "failed to load POIs from $GEOJSON_ASSET", exception)
        emptyList()
    }

    private fun categoryFor(properties: JSONObject): PoiCategory? {
        val amenity = properties.optString("amenity")
        val leisure = properties.optString("leisure")
        val shop = properties.optString("shop")
        val healthcare = properties.optString("healthcare")
        val hasOffice = properties.has("office")
        return when {
            amenity == "parking" -> PoiCategory.PARKING
            amenity == "university" -> PoiCategory.UNIVERSITY
            amenity == "school" || amenity == "college" || amenity == "kindergarten" -> PoiCategory.SCHOOL
            amenity == "pharmacy" || amenity == "doctors" || amenity == "clinic" ||
                amenity == "hospital" || healthcare.isNotEmpty() -> PoiCategory.DOCTOR
            shop == "bakery" -> PoiCategory.BAKERY
            shop == "supermarket" || shop == "convenience" -> PoiCategory.SUPERMARKET
            amenity == "bank" || hasOffice -> PoiCategory.COMPANY
            leisure == "park" || leisure == "garden" || leisure == "playground" -> PoiCategory.PARK
            else -> null
        }
    }

    private fun longitudeLatitudeToWebMercator(longitude: Double, latitude: Double): Pair<Float, Float> {
        val x = longitude * EARTH_HALF_CIRCUMFERENCE / 180.0
        val y = ln(tan((90.0 + latitude) * PI / 360.0)) / (PI / 180.0) * (EARTH_HALF_CIRCUMFERENCE / 180.0)
        return x.toFloat() to y.toFloat()
    }

    private fun drawableFor(category: PoiCategory): Int = when (category) {
        PoiCategory.PARKING -> R.drawable.ic_parking
        PoiCategory.PARK -> R.drawable.ic_park
        PoiCategory.BAKERY -> R.drawable.ic_bakery
        PoiCategory.SCHOOL -> R.drawable.ic_school
        PoiCategory.FACTORY -> R.drawable.ic_factory
        PoiCategory.COMPANY -> R.drawable.ic_company
        PoiCategory.SUPERMARKET -> R.drawable.ic_supermarket
        PoiCategory.DOCTOR -> R.drawable.ic_doctor
        PoiCategory.UNIVERSITY -> R.drawable.ic_university
    }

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
