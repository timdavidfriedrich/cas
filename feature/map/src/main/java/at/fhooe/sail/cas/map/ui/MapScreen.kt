package at.fhooe.sail.cas.map.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.map.ui.components.CloseFab
import at.fhooe.sail.cas.map.ui.components.EditFab
import at.fhooe.sail.cas.map.ui.components.SaveCancelControls
import at.fhooe.sail.cas.map.ui.components.ZoneTypeSelector

@Composable
fun MapScreen(
    mapViewModel: MapViewModel,
    modifier: Modifier = Modifier,
) {
    val drawing = mapViewModel.isEditMode && mapViewModel.selectedZoneType != null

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
            if (mapViewModel.isEditMode) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (mapViewModel.pendingCount > 0) {
                        SaveCancelControls(
                            modifier = Modifier.align(Alignment.Start),
                            onSave = { mapViewModel.saveZones() },
                            onCancel = { mapViewModel.cancelZones() },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        ZoneTypeSelector(
                            selected = mapViewModel.selectedZoneType,
                            onSelect = { zone -> mapViewModel.selectZoneType(zone) },
                        )
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.BottomEnd) {
                            CloseFab(onClick = { mapViewModel.exitEditMode() })
                        }
                    }
                }
            } else {
                EditFab(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    onClick = { mapViewModel.enterEditMode() },
                )
            }
        }
    }
}
