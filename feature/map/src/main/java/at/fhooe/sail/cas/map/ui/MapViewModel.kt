package at.fhooe.sail.cas.map.ui

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import at.fhooe.sail.cas.map.domain.controllers.MapController
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import at.fhooe.sail.cas.map.domain.extensions.toMapLocation
import at.fhooe.sail.cas.map.domain.repositories.GeoFeatureRepository
import at.fhooe.sail.cas.map.domain.repositories.LocationRepository
import at.fhooe.sail.cas.map.ui.extensions.getBoundingBox
import at.fhooe.sail.cas.map.ui.extensions.toRect
import at.fhooe.sail.cas.map.ui.render.MapRenderer
import at.fhooe.sail.cas.poi.domain.repositories.PoiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.min

private const val TAG = "MapViewModel"

const val DELTA_DRAG: Float = 50f
const val DELTA_ZOOM: Float = 1.5f

class MapViewModel(
    private val geoFeatureRepository: GeoFeatureRepository,
    private val poiRepository: PoiRepository,
    private val locationRepository: LocationRepository,
    private val renderer: MapRenderer,
    private val mapController: MapController,
) : ViewModel() {

    private val shouldDrawLocation: Boolean = true

    private val locationLock = Any()
    private val mapLocations: MutableList<MapLocation> = mutableListOf()

    private var geoFeatures: List<GeoFeature> = emptyList()

    init {
        geoFeatures = geoFeatureRepository.loadFeatures()

        viewModelScope.launch {
            locationRepository.observeLocation().collect { coordinate ->
                val mapLocation = coordinate.toMapLocation()
                synchronized(locationLock) {
                    mapLocations.clear()
                    mapLocations.add(mapLocation)
                }
                if (shouldDrawLocation) {
                    repaintAsync()
                }
            }
        }

        viewModelScope.launch {
            mapController.colorMode.collect { mode ->
                Log.i(TAG, "colorMode --> $mode")
            }
        }
    }

    private var bitmapA: Bitmap? = null
    private var bitmapB: Bitmap? = null
    private var useA: Boolean = true

    var matrix: Matrix = Matrix()
        private set

    var displayBitmap: ImageBitmap? by mutableStateOf(null)
        private set

    private var world: Rect = Rect()
    private var win: Rect = Rect()

    var width: Int = 0
        private set
    var height: Int = 0
        private set

    var scale: Float = 1f
        private set

    fun resizeCanvas(w: Int, h: Int) {
        width = w
        height = h
        if (width > 0 && height > 0) {
            bitmapA = createBitmap(width, height)
            bitmapB = createBitmap(width, height)
        }
    }

    private fun getCanvasCentre(): Pair<Float, Float> = (width / 2f) to (height / 2f)

    fun zoom(v: Float) {
        scale *= v
        val (cX, cY) = getCanvasCentre()
        matrix.postTranslate(-cX, -cY)
        matrix.postScale(v, v)
        matrix.postTranslate(cX, cY)
        repaintAsync()
    }

    fun scrollHorizontal(v: Float) {
        matrix.postTranslate(v, 0f)
        repaintAsync()
    }

    fun scrollVertical(v: Float) {
        matrix.postTranslate(0f, v)
        repaintAsync()
    }

    fun zoomToFit() {
        win = Rect(0, 0, width, height)
        world = geoFeatureRepository.getInitialBoundingBox()?.toRect()
            ?: geoFeatures.getBoundingBox()

        val scaleX = win.width().toFloat() / world.width().toFloat()
        val scaleY = win.height().toFloat() / world.height().toFloat()
        scale = min(scaleX, scaleY) * 0.99f

        matrix.reset()
        matrix.postTranslate(-world.exactCenterX(), -world.exactCenterY())
        matrix.postScale(1f, -1f)
        matrix.postScale(scale, scale)
        matrix.postTranslate(win.exactCenterX(), win.exactCenterY())
        repaintAsync()
    }

    private val drawingMutex: Mutex = Mutex()
    private var repaintJob: Job? = null

    fun repaintAsync() {
        repaintJob?.cancel()
        repaintJob = viewModelScope.launch {
            val newImage: Bitmap? = withContext(Dispatchers.IO) { repaint() }
            withContext(Dispatchers.Main) {
                newImage?.let { displayBitmap = it.asImageBitmap() }
            }
        }
    }

    private suspend fun repaint(): Bitmap? = drawingMutex.withLock {
        val workingBitmap = (if (useA) bitmapA else bitmapB) ?: return null
        val locationsSnapshot = synchronized(locationLock) { mapLocations.toList() }
        val result = renderer.draw(
            target = workingBitmap,
            matrix = matrix,
            features = geoFeatures,
            pois = poiRepository.fetchPois(),
            locations = locationsSnapshot,
            drawLocation = shouldDrawLocation,
        )
        useA = !useA
        result
    }

    override fun onCleared() {
        super.onCleared()
        geoFeatureRepository.close()
    }
}
