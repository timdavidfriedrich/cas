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
import at.fhooe.sail.cas.core.domain.entities.ScoreLine
import at.fhooe.sail.cas.core.domain.entities.ZoneSummary
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.core.ui.theme.CASProjectTheme
import at.fhooe.sail.cas.map.ui.render.ZonePalette

@Composable
fun ZoneInspectPopup(
    zone: ZoneSummary,
    anchor: IntOffset,
    onDismiss: () -> Unit,
) {
    Popup(
        popupPositionProvider = anchoredAbove(anchor),
        onDismissRequest = onDismiss,
    ) {
        Surface(
            shadowElevation = 8.dp,
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 2.dp,
                color = ZonePalette.color(zone.zoneType),
            ),
        ) {
            Column(
                modifier = Modifier
                    .width(220.dp)
                    .padding(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = ZonePalette.color(zone.zoneType),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(all = 8.dp),
                ) {
                    Text(
                        text = zone.zoneType.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = zone.zoneId,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (zone.hexCount == 1) "1 hex" else "${zone.hexCount} hexes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Spacer(Modifier.height(4.dp))
                zone.breakdown.forEach { line ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                        text = zone.totalScore.toString(),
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
fun ZoneInspectPopupPreview() {
    CASProjectTheme {
        ZoneInspectPopup(
            zone = ZoneSummary(
                zoneId = "R-42",
                zoneType = ZoneType.RESIDENTIAL,
                hexCount = 7,
                totalScore = 420,
                breakdown = listOf(
                    ScoreLine("BASE", "Base value", 210),
                    ScoreLine("ANCHOR", "POI anchors", 90),
                    ScoreLine("SPRAWL", "Sprawl", -30),
                ),
                tips = emptyList(),
                warnings = emptyList(),
                centerCellId = "R-42",
            ),
            anchor = IntOffset(x = 42, y = 42),
            onDismiss = {},
        )
    }
}
