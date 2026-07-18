package at.fhooe.sail.cas.map.ui

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import at.fhooe.sail.cas.map.ui.components.DebugControls
import at.fhooe.sail.cas.map.ui.components.ModeControls
import at.fhooe.sail.cas.map.ui.components.NavControls
import at.fhooe.sail.cas.map.ui.components.ScaleControls
import at.fhooe.sail.cas.map.ui.components.ZonePickerDialog

private const val TAG = "MapScreen"

@Composable
fun MapScreen(
    mapViewModel: MapViewModel,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { pos -> Log.i(TAG, "tap at $pos") }
                }
                .pointerInput(mapViewModel.interactionMode) {
                    when (mapViewModel.interactionMode) {
                        InteractionMode.PAN -> detectTransformGestures { _, pan, zoom, _ ->
                            if (pan.x != 0f) mapViewModel.scrollHorizontal(pan.x)
                            if (pan.y != 0f) mapViewModel.scrollVertical(pan.y)
                            if (zoom != 1f) mapViewModel.zoom(zoom)
                        }

                        InteractionMode.ZONE -> detectDragGestures(
                            onDragStart = { offset ->
                                mapViewModel.onZoneDragStart(offset.x, offset.y)
                            },
                            onDragEnd = { mapViewModel.onZoneDragEnd() },
                            onDragCancel = { mapViewModel.onZoneDragCancel() },
                        ) { change, _ ->
                            mapViewModel.onZoneDrag(change.position.x, change.position.y)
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
            Row(modifier = Modifier.align(Alignment.TopEnd)) {
                ScaleControls(
                    onZoomIn = { mapViewModel.zoom(DELTA_ZOOM) },
                    onZoomOut = { mapViewModel.zoom(1 / DELTA_ZOOM) },
                )
            }
            Row(modifier = Modifier.align(Alignment.TopStart)) {
                ModeControls(
                    mode = mapViewModel.interactionMode,
                    onToggle = { mapViewModel.toggleInteractionMode() },
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavControls(
                    onCentre = { mapViewModel.zoomToFit() },
                    onNorth = { mapViewModel.scrollVertical(-DELTA_DRAG) },
                    onSouth = { mapViewModel.scrollVertical(DELTA_DRAG) },
                    onWest = { mapViewModel.scrollHorizontal(-DELTA_DRAG) },
                    onEast = { mapViewModel.scrollHorizontal(DELTA_DRAG) }
                )
                Spacer(modifier = Modifier.weight(1f))
                DebugControls(onRepaint = { mapViewModel.repaintAsync() })
            }
        }

        if (mapViewModel.showZonePicker) {
            ZonePickerDialog(
                pendingCount = mapViewModel.pendingCount,
                onPick = { zone -> mapViewModel.confirmZone(zone) },
                onDismiss = { mapViewModel.dismissZonePicker() },
            )
        }
    }
}
