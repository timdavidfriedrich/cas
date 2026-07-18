package at.fhooe.sail.cas.map.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.map.ui.render.ZonePalette
import at.fhooe.sail.cas.ui.theme.CASProjectTheme
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.Canvas as DrawCanvas

@Composable
fun ZoneTypeSelector(
    selected: ZoneType?,
    modifier: Modifier = Modifier,
    onSelect: (ZoneType) -> Unit = {},
) {
    Row(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(96.dp),
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ZoneType.entries.forEach { zoneType ->
            ZoneTypeChip(
                zoneType = zoneType,
                isSelected = zoneType == selected,
                onClick = { onSelect(zoneType) },
            )
        }
    }
}

@Composable
private fun ZoneTypeChip(
    zoneType: ZoneType,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val fillColor = ZonePalette.color(zoneType)
    val ringColor =
        if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.3f)
    val ringWidth = if (isSelected) 10f else 2f
    val labelColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier
            .clip(
                shape = RoundedCornerShape(64.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DrawCanvas(modifier = Modifier.size(44.dp)) {
            val hex = hexagonPath(size.width / 2f, size.height / 2f, size.minDimension / 2f)
            drawPath(hex, color = fillColor)
            drawPath(
                hex,
                color = ringColor,
                style = Stroke(
                    width = ringWidth,
                ),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = zoneType.dslToken,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
        )
    }
}

private fun hexagonPath(centerX: Float, centerY: Float, radius: Float): Path {
    val path = Path()
    for (corner in 0 until 6) {
        val angle = Math.toRadians((60.0 * corner) - 90.0)
        val x = centerX + radius * cos(angle).toFloat()
        val y = centerY + radius * sin(angle).toFloat()
        if (corner == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}


@Preview(widthDp = 600)
@Composable
fun ZoneTypeSelectorPreview() {
    CASProjectTheme {
        ZoneTypeSelector(ZoneType.RESIDENTIAL)
    }
}