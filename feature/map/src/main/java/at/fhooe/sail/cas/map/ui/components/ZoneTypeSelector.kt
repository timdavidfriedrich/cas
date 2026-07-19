package at.fhooe.sail.cas.map.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.ui.theme.CASProjectTheme
import at.fhooe.sail.cas.map.ui.PaintBrush
import at.fhooe.sail.cas.map.ui.render.ZonePalette
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.Canvas as DrawCanvas

@Composable
fun ZoneTypeSelector(
    visible: Boolean,
    selected: PaintBrush?,
    modifier: Modifier = Modifier,
    onSelect: (PaintBrush) -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        val scrollState = rememberScrollState()
        val fadeColor = MaterialTheme.colorScheme.surface

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(96.dp),
                )
                .background(fadeColor)
                .drawWithContent {
                    drawContent()
                    val fadeWidth = 64.dp.toPx()
                    if (scrollState.value > 0) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(fadeColor, Color.Transparent),
                                startX = 0f,
                                endX = fadeWidth,
                            ),
                            size = Size(fadeWidth, size.height),
                        )
                    }
                    if (scrollState.value < scrollState.maxValue) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, fadeColor),
                                startX = size.width - fadeWidth,
                                endX = size.width,
                            ),
                            topLeft = Offset(size.width - fadeWidth, 0f),
                            size = Size(fadeWidth, size.height),
                        )
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PaintChip(
                        fillColor = Color.White,
                        labelColor = MaterialTheme.colorScheme.error,
                        label = "Delete",
                        isSelected = selected == PaintBrush.Erase,
                        onClick = { onSelect(PaintBrush.Erase) },
                    )
                    ZoneType.entries.forEach { zoneType ->
                        PaintChip(
                            fillColor = ZonePalette.color(zoneType),
                            label = zoneType.dslToken,
                            isSelected = selected == PaintBrush.Zone(zoneType),
                            onClick = { onSelect(PaintBrush.Zone(zoneType)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaintChip(
    fillColor: Color,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val ringColor =
        if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.3f)
    val ringWidth = if (isSelected) 6f else 4f

    Column(
        modifier = Modifier
            .clip(
                shape = RoundedCornerShape(64.dp),
            )
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DrawCanvas(modifier = Modifier.size(24.dp)) {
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
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = labelColor,
            ),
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


@Preview(widthDp = 310)
@Composable
private fun ZoneTypeSelectorPreview() {
    CASProjectTheme {
        ZoneTypeSelector(
            visible = true,
            selected = PaintBrush.Zone(ZoneType.RESIDENTIAL),
        )
    }
}