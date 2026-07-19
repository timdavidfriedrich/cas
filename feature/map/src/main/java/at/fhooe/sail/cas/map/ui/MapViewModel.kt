package at.fhooe.sail.cas.map.ui

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import at.fhooe.sail.cas.core.domain.controllers.CityNavigationController
import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.core.domain.controllers.ZoneController
import at.fhooe.sail.cas.core.domain.editors.ZoneEditor
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.ZoneSummary
import at.fhooe.sail.cas.core.domain.entities.ZoningCoordinate
import at.fhooe.sail.cas.core.domain.repositories.LandGeometryOracle
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository
import at.fhooe.sail.cas.map.domain.controllers.MapController
import at.fhooe.sail.cas.map.domain.entities.GeoCoordinate
import at.fhooe.sail.cas.map.domain.entities.GeoFeature
import at.fhooe.sail.cas.map.domain.entities.MapLocation
import at.fhooe.sail.cas.map.domain.extensions.toGeoCoordinate
import at.fhooe.sail.cas.map.domain.extensions.toMapLocation
import at.fhooe.sail.cas.map.domain.repositories.GeoFeatureRepository
import at.fhooe.sail.cas.map.domain.repositories.LocationRepository
import at.fhooe.sail.cas.map.ui.extensions.getBoundingBox
import at.fhooe.sail.cas.map.ui.extensions.toRect
import at.fhooe.sail.cas.map.ui.render.ClaimHexRender
import at.fhooe.sail.cas.map.ui.render.MapLens
import at.fhooe.sail.cas.map.ui.render.MapRenderer
import at.fhooe.sail.cas.map.ui.render.PendingHexRender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt

private const val TAG = "MapViewModel"

private const val GRID_MIN_SCALE: Float = 0.65f

private const val ZOOM_TO_FIT_FRACTION: Float = 0.6f

private data class PendingHex(val worldPath: Path, val brush: PaintBrush)

class MapViewModel(
    private val geoFeatureRepository: GeoFeatureRepository,
    private val poiRepository: PoiRepository,
    private val locationRepository: LocationRepository,
    private val renderer: MapRenderer,
    private val mapController: MapController,
    private val zoneEditor: ZoneEditor,
    private val zoneController: ZoneController,
    private val cityNavigationController: CityNavigationController,
    private val landGeometryOracle: LandGeometryOracle,
    private val cityStatsController: CityStatsController,
) : ViewModel() {

    private val messagesFlow = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = messagesFlow.asSharedFlow()

    private val shouldDrawLocation: Boolean = true

    private val locationLock = Any()
    private val mapLocations: MutableList<MapLocation> = mutableListOf()

    private var geoFeatures: List<GeoFeature> = emptyList()

    var isEditMode by mutableStateOf(false)
        private set
    var selectedBrush by mutableStateOf<PaintBrush?>(null)
        private set
    var pendingCount by mutableIntStateOf(0)
        private set
    private var inspectedCell: HexCell? = null
    var inspectedZone by mutableStateOf<ZoneSummary?>(null)
        private set
    var inspectedZoneScreenOffset by mutableStateOf<IntOffset?>(null)
        private set
    var mapLens by mutableStateOf(MapLens.POI)
        private set

    fun selectLens(lens: MapLens) {
        if (lens == mapLens) return
        mapLens = lens
        repaintAsync()
    }

    var darkMode by mutableStateOf(false)
        private set

    fun updateDarkMode(dark: Boolean) {
        if (dark == darkMode) return
        darkMode = dark
        repaintAsync()
    }

    private val pendingByCell = linkedMapOf<String, PendingHex>()
    private var pendingRenders: List<PendingHexRender> = emptyList()
    private var claimRenders: List<ClaimHexRender> = emptyList()
    private var gridHexPaths: List<Path> = emptyList()
    private var gridKey: String = ""
    private var highlightPath: Path? = null
    private var inspectedCentroidWorld: FloatArray? = null

    init {
        geoFeatures = geoFeatureRepository.loadFeatures()

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { landGeometryOracle.prepare() }
        }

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

        viewModelScope.launch {
            zoneController.claims.collect { cells ->
                val renders = withContext(Dispatchers.IO) {
                    cells.mapNotNull { cell ->
                        cell.zoneType?.let { zoneType ->
                            ClaimHexRender(
                                cellId = cell.id,
                                worldPath = hexToWorldPath(cell),
                                zoneType = zoneType,
                                value = cell.value,
                                zoneId = cell.zoneId,
                                label = if (cell.isZoneCenter) cell.zoneId else null,
                                onWater = (cell.landCover?.waterFraction ?: 0f) > 0f,
                                onForest = (cell.landCover?.forestFraction ?: 0f) > 0.15f,
                                onRoad = (cell.landCover?.roadProximity ?: 0f) > 0.75f,
                            )
                        }
                    }
                }
                claimRenders = renders
                inspectedCell?.let { current ->
                    val updated = cells.firstOrNull { it.id == current.id }
                    if (updated != null) applyInspect(updated) else clearInspectState()
                }
                repaintAsync()
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { zoneEditor.loadClaims() }
                .onFailure { Log.e(TAG, "loadClaims() failed", it) }
        }

        viewModelScope.launch {
            cityNavigationController.focusedZoneId.collect { zoneId ->
                if (zoneId != null) {
                    focusZone(zoneId)
                    cityNavigationController.consumeFocus()
                }
            }
        }
    }

    fun focusZone(zoneId: String) {
        val cluster = zoneController.claims.value.filter { it.zoneId == zoneId }
        if (cluster.isEmpty() || width == 0 || height == 0) return
        val union = Path()
        cluster.forEach { union.op(hexToWorldPath(it), Path.Op.UNION) }
        val bounds = RectF()
        union.computeBounds(bounds, true)
        val screenCentroid = floatArrayOf(bounds.centerX(), bounds.centerY())
        matrix.mapPoints(screenCentroid)
        matrix.postTranslate(width / 2f - screenCentroid[0], height / 2f - screenCentroid[1])
        val centerHex = cluster.firstOrNull { it.isZoneCenter } ?: cluster.first()
        applyInspect(centerHex)
        repaintAsync()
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

    private var hasFitted: Boolean = false

    fun resizeCanvas(w: Int, h: Int) {
        width = w
        height = h
        if (width > 0 && height > 0) {
            bitmapA = createBitmap(width, height)
            bitmapB = createBitmap(width, height)
            if (!hasFitted) {
                hasFitted = true
                zoomToFit()
            }
        }
    }

    private fun getCanvasCentre(): Pair<Float, Float> = (width / 2f) to (height / 2f)

    fun zoom(v: Float) {
        scale *= v
        val (cX, cY) = getCanvasCentre()
        matrix.postTranslate(-cX, -cY)
        matrix.postScale(v, v)
        matrix.postTranslate(cX, cY)
        refreshInspectAnchor()
        repaintAsync()
    }

    fun scrollHorizontal(v: Float) {
        matrix.postTranslate(v, 0f)
        refreshInspectAnchor()
        repaintAsync()
    }

    fun scrollVertical(v: Float) {
        matrix.postTranslate(0f, v)
        refreshInspectAnchor()
        repaintAsync()
    }

    fun zoomToFit() {
        win = Rect(0, 0, width, height)
        world = geoFeatureRepository.getInitialBoundingBox()?.toRect()
            ?: geoFeatures.getBoundingBox()

        val scaleX = win.width().toFloat() / world.width().toFloat()
        val scaleY = win.height().toFloat() / world.height().toFloat()
        scale = min(scaleX, scaleY) * ZOOM_TO_FIT_FRACTION

        matrix.reset()
        matrix.postTranslate(-world.exactCenterX(), -world.exactCenterY())
        matrix.postScale(1f, -1f)
        matrix.postScale(scale, scale)
        matrix.postTranslate(win.exactCenterX(), win.exactCenterY())
        refreshInspectAnchor()
        repaintAsync()
    }

    fun resetView() {
        if (isEditMode) exitEditMode()
        clearInspectState()
        zoomToFit()
    }

    fun enterEditMode() {
        isEditMode = true
        repaintAsync()
    }

    fun exitEditMode() {
        isEditMode = false
        selectedBrush = null
        clearPending()
    }

    fun selectBrush(brush: PaintBrush) {
        selectedBrush = if (brush == selectedBrush) null else brush
        repaintAsync()
    }

    fun onZoneDragStart(x: Float, y: Float) {
        addDragPoint(x, y)
    }

    fun onZoneDrag(x: Float, y: Float) = addDragPoint(x, y)

    fun saveZones() {
        if (pendingByCell.isEmpty()) return
        val snapshot = pendingByCell.map { (cellId, pending) -> cellId to pending.brush }

        val progression = cityStatsController.stats.value.progression
        val existingClaimIds = zoneController.claims.value.map { it.id }.toHashSet()
        val newZoneCellCount = snapshot.count { (cellId, brush) ->
            brush is PaintBrush.Zone && cellId !in existingClaimIds
        }
        val remainingAllowance = progression.allowanceCap - existingClaimIds.size
        if (newZoneCellCount > 0 && newZoneCellCount > remainingAllowance) {
            messagesFlow.tryEmit(
                "Zoning allowance reached (${existingClaimIds.size}/${progression.allowanceCap}). Some hexes were not placed.",
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            val zonesByType = snapshot
                .mapNotNull { (cellId, brush) -> (brush as? PaintBrush.Zone)?.let { it.zoneType to cellId } }
                .groupBy({ it.first }, { it.second })
            val eraseIds = snapshot.filter { it.second is PaintBrush.Erase }.map { it.first }
            runCatching {
                zonesByType.forEach { (zoneType, cellIds) -> zoneEditor.zone(cellIds, zoneType) }
                if (eraseIds.isNotEmpty()) zoneEditor.erase(eraseIds)
            }.onFailure { Log.e(TAG, "saveZones() failed", it) }
            withContext(Dispatchers.Main) {
                clearPending()
                selectedBrush = null
            }
        }
    }

    fun cancelZones() {
        clearPending()
        selectedBrush = null
    }

    private fun addDragPoint(x: Float, y: Float) {
        val brush = selectedBrush ?: return
        val geo = screenToGeo(x, y)
        viewModelScope.launch {
            val hexes = withContext(Dispatchers.IO) {
                zoneEditor.selectHexes(listOf(ZoningCoordinate(geo.latitude, geo.longitude)))
                    .map { it.id to hexToWorldPath(it) }
            }
            var changed = false
            hexes.forEach { (cellId, worldPath) ->
                if (pendingByCell[cellId]?.brush != brush) {
                    pendingByCell[cellId] = PendingHex(worldPath, brush)
                    changed = true
                }
            }
            if (changed) {
                pendingCount = pendingByCell.size
                rebuildPendingRenders()
                repaintAsync()
            }
        }
    }

    private fun rebuildPendingRenders() {
        pendingRenders = pendingByCell.values.map { pending ->
            PendingHexRender(
                worldPath = pending.worldPath,
                zoneType = (pending.brush as? PaintBrush.Zone)?.zoneType,
            )
        }
    }

    private fun clearPending() {
        pendingByCell.clear()
        pendingRenders = emptyList()
        pendingCount = 0
        repaintAsync()
    }

    fun inspectHex(x: Float, y: Float) {
        val coordinate = screenToGeo(x, y)
        viewModelScope.launch {
            val tappedCell = withContext(Dispatchers.IO) {
                zoneEditor.selectHexes(
                    listOf(ZoningCoordinate(coordinate.latitude, coordinate.longitude))
                )
            }.firstOrNull()
            val claimed = tappedCell?.let { hexCell ->
                zoneController.claims.value.firstOrNull { it.id == hexCell.id }
            }
            if (claimed == null) {
                clearInspectState()
            } else {
                applyInspect(claimed)
            }
            repaintAsync()
        }
    }

    fun dismissInspect() {
        clearInspectState()
        repaintAsync()
    }

    private fun applyInspect(cell: HexCell) {
        inspectedCell = cell
        inspectedZone = zoneSummaryFor(cell)
        val cluster = if (cell.zoneId != null) {
            zoneController.claims.value.filter { it.zoneId == cell.zoneId }
        } else {
            listOf(cell)
        }
        val union = Path()
        cluster.forEach { union.op(hexToWorldPath(it), Path.Op.UNION) }
        highlightPath = union
        val bounds = RectF()
        union.computeBounds(bounds, true)
        inspectedCentroidWorld = floatArrayOf(bounds.centerX(), bounds.centerY())
        refreshInspectAnchor()
    }

    private fun zoneSummaryFor(cell: HexCell): ZoneSummary? {
        val zoneType = cell.zoneType ?: return null
        val summary = cell.zoneId?.let { zoneId ->
            cityStatsController.stats.value.zones.firstOrNull { it.zoneId == zoneId }
        }
        return summary ?: ZoneSummary(
            zoneId = cell.zoneId ?: zoneType.dslToken,
            zoneType = zoneType,
            hexCount = 1,
            totalScore = cell.value,
            breakdown = cell.breakdown?.lines.orEmpty(),
            tips = emptyList(),
            warnings = emptyList(),
            centerCellId = cell.id,
        )
    }

    private fun clearInspectState() {
        inspectedCell = null
        inspectedZone = null
        inspectedZoneScreenOffset = null
        highlightPath = null
        inspectedCentroidWorld = null
    }

    private fun refreshInspectAnchor() {
        val world = inspectedCentroidWorld
        if (world == null) {
            inspectedZoneScreenOffset = null
            return
        }
        val point = world.copyOf()
        matrix.mapPoints(point)
        inspectedZoneScreenOffset = IntOffset(point[0].roundToInt(), point[1].roundToInt())
    }

    fun screenToGeo(x: Float, y: Float): GeoCoordinate {
        val inverse = Matrix()
        matrix.invert(inverse)
        val point = floatArrayOf(x, y)
        inverse.mapPoints(point)
        return MapLocation(point[0], point[1]).toGeoCoordinate()
    }

    private fun hexToWorldPath(cell: HexCell): Path {
        val path = Path()
        cell.boundary.forEachIndexed { i, ll ->
            val location = GeoCoordinate(ll.latitude, ll.longitude).toMapLocation()
            if (i == 0) path.moveTo(location.x, location.y) else path.lineTo(location.x, location.y)
        }
        path.close()
        return path
    }

    private fun viewportBoundsGeo(): DoubleArray? {
        if (width == 0 || height == 0) return null
        val corners = listOf(
            screenToGeo(0f, 0f),
            screenToGeo(width.toFloat(), 0f),
            screenToGeo(0f, height.toFloat()),
            screenToGeo(width.toFloat(), height.toFloat()),
        )
        val latitudes = corners.map { it.latitude }
        val longitudes = corners.map { it.longitude }
        // [south, west, north, east]
        return doubleArrayOf(latitudes.min(), longitudes.min(), latitudes.max(), longitudes.max())
    }

    private fun gridKeyFor(): String {
        val values = FloatArray(9)
        matrix.getValues(values)
        fun bucket(f: Float) = (f / 16f).roundToInt()
        return "${bucket(values[Matrix.MTRANS_X])}_${bucket(values[Matrix.MTRANS_Y])}_" +
                "${(scale * 100).toInt()}_${width}_$height"
    }

    private fun computeGridIfNeeded() {
        if (!isEditMode || scale < GRID_MIN_SCALE) {
            if (gridHexPaths.isNotEmpty()) {
                gridHexPaths = emptyList()
                gridKey = ""
            }
            return
        }
        val key = gridKeyFor()
        if (key == gridKey) return
        val b = viewportBoundsGeo() ?: return
        val cells = runCatching {
            zoneEditor.viewportHexes(
                south = b[0],
                west = b[1],
                north = b[2],
                east = b[3],
            )
        }.getOrDefault(emptyList())
        gridHexPaths = cells.map { hexToWorldPath(it) }
        gridKey = key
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
        computeGridIfNeeded()
        val locationsSnapshot = synchronized(locationLock) { mapLocations.toList() }
        val result = renderer.draw(
            target = workingBitmap,
            matrix = matrix,
            features = geoFeatures,
            pois = poiRepository.fetchPois(),
            locations = locationsSnapshot,
            drawLocation = shouldDrawLocation,
            gridHexPaths = gridHexPaths,
            pendingHexes = pendingRenders,
            claimedHexes = claimRenders,
            highlightHexPath = highlightPath,
            lens = mapLens,
            dark = darkMode,
        )
        useA = !useA
        result
    }

    override fun onCleared() {
        super.onCleared()
        geoFeatureRepository.close()
    }
}
