package at.fhooe.sail.cas.map.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import at.fhooe.sail.cas.core.domain.entities.HexCell
import at.fhooe.sail.cas.core.domain.entities.ZoningCoordinate
import at.fhooe.sail.cas.core.ui.theme.CASProjectTheme
import at.fhooe.sail.cas.map.ui.render.ZonePalette

@Composable
fun HexInspectPopup(
    hexCell: HexCell,
    anchor: IntOffset,
    onDismiss: () -> Unit,
) {
    Popup(
        popupPositionProvider = anchoredAbove(anchor),
        onDismissRequest = onDismiss,
    ) {
        Surface(
            shadowElevation = 6.dp,
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 3.dp,
                color = hexCell.zoneType?.let { ZonePalette.color(it) }
                    ?: MaterialTheme.colorScheme.outline,
            ),
        ) {
            Column(
                modifier = Modifier
                    .width(220.dp)
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = hexCell.zoneType?.let { ZonePalette.color(it) }
                                ?: MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(all = 8.dp),
                ) {
                    Text(
                        text = hexCell.zoneType.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = hexCell.zoneId ?: hexCell.zoneType?.dslToken ?: "Zone",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                hexCell.breakdown?.lines.orEmpty().forEach { line ->
                    Row(
                        modifier = Modifier
                            .width(196.dp)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(line.label, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (line.points >= 0) "+${line.points}" else "${line.points}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = 8.dp, vertical = 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    ) {
                    Text(
                        text = "Total score",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = hexCell.value.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

private fun anchoredAbove(anchor: IntOffset): PopupPositionProvider =
    object : PopupPositionProvider {
        override fun calculatePosition(
            anchorBounds: IntRect,
            windowSize: IntSize,
            layoutDirection: LayoutDirection,
            popupContentSize: IntSize,
        ): IntOffset {
            val x = (anchor.x - popupContentSize.width / 2)
                .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
            val y = (anchor.y - popupContentSize.height - 24)
                .coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
            return IntOffset(x, y)
        }
    }

@Preview
@Composable
fun HexInspectPopupPreview() {
    CASProjectTheme {
        HexInspectPopup(
            hexCell = HexCell(
                id = "R-42",
                boundary = listOf(
                    ZoningCoordinate(42.0, 42.0),
                    ZoningCoordinate(42.0, 42.0),
                ),
            ),
            anchor = IntOffset(x = 42, y = 42),
            onDismiss = {},
        )
    }
}