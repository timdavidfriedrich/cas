package at.fhooe.sail.cas.map.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.map.ui.components.EditModeFab
import at.fhooe.sail.cas.map.ui.components.ZoneInspectPopup
import at.fhooe.sail.cas.map.ui.components.LensToggle
import at.fhooe.sail.cas.map.ui.components.SaveCancelControls
import at.fhooe.sail.cas.map.ui.components.ZoneTypeSelector

private val EDIT_CONTROL_HEIGHT = 72.dp

@Composable
fun MapScreen(
    mapViewModel: MapViewModel,
    resetSignal: Int,
    modifier: Modifier = Modifier,
) {
    val drawing = mapViewModel.isEditMode && mapViewModel.selectedBrush != null

    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) mapViewModel.resetView()
    }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        mapViewModel.messages.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val darkMode = isSystemInDarkTheme()
    LaunchedEffect(darkMode) {
        mapViewModel.updateDarkMode(darkMode)
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(drawing) {
                    if (drawing) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                mapViewModel.onZoneDragStart(offset.x, offset.y)
                            },
                        ) { change, _ ->
                            mapViewModel.onZoneDrag(change.position.x, change.position.y)
                        }
                    } else {
                        detectTransformGestures { _, pan, zoom, _ ->
                            if (pan.x != 0f) mapViewModel.scrollHorizontal(pan.x)
                            if (pan.y != 0f) mapViewModel.scrollVertical(pan.y)
                            if (zoom != 1f) mapViewModel.zoom(zoom)
                        }
                    }
                }
                .pointerInput(drawing) {
                    if (!drawing) {
                        detectTapGestures { position ->
                            mapViewModel.inspectHex(position.x, position.y)
                        }
                    }
                },
        ) {
            if (mapViewModel.width != constraints.maxWidth ||
                mapViewModel.height != constraints.maxHeight
            ) {
                mapViewModel.resizeCanvas(constraints.maxWidth, constraints.maxHeight)
            }
            mapViewModel.displayBitmap?.let { drawImage(it) }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    if (mapViewModel.isEditMode && mapViewModel.pendingCount > 0) {
                        SaveCancelControls(
                            onSave = { mapViewModel.saveZones() },
                            onCancel = { mapViewModel.cancelZones() },
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        ZoneTypeSelector(
                            visible = mapViewModel.isEditMode,
                            selected = mapViewModel.selectedBrush,
                            onSelect = { brush -> mapViewModel.selectBrush(brush) },
                            modifier = Modifier.height(EDIT_CONTROL_HEIGHT),
                        )
                    }
                }
                key("editModeFab") {
                    EditModeFab(
                        editMode = mapViewModel.isEditMode,
                        onClick = {
                            if (mapViewModel.isEditMode) mapViewModel.exitEditMode()
                            else mapViewModel.enterEditMode()
                        },
                        modifier = Modifier.size(EDIT_CONTROL_HEIGHT),
                    )
                }
            }
        }

        LensToggle(
            current = mapViewModel.mapLens,
            onSelect = { mapViewModel.selectLens(it) },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
        )

        val inspectedZone = mapViewModel.inspectedZone
        val inspectedAnchor = mapViewModel.inspectedZoneScreenOffset
        if (inspectedZone != null && inspectedAnchor != null) {
            ZoneInspectPopup(
                zone = inspectedZone,
                anchor = inspectedAnchor,
                onDismiss = { mapViewModel.dismissInspect() },
            )
        }
    }
}
