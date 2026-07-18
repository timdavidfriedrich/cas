package at.fhooe.sail.cas.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.core.domain.entities.CityStats
import at.fhooe.sail.cas.core.domain.entities.ZoneSummary
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.dashboard.R

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    resetSignal: Int,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cityStats by dashboardViewModel.cityStats.collectAsState()
    val listState = rememberLazyListState()
    val expandedZoneIds = remember { mutableStateListOf<String>() }

    LaunchedEffect(resetSignal) {
        if (resetSignal > 0) {
            expandedZoneIds.clear()
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScoreHeaderCard(cityStats) }
        item { QuotasCard(cityStats) }

        val warnings = cityStats.zones.flatMap { zone -> zone.warnings.map { zone.zoneId to it } }
        val zoneTips = cityStats.zones.flatMap { zone -> zone.tips.map { zone.zoneId to it } }
        if (warnings.isNotEmpty() || zoneTips.isNotEmpty() || cityStats.cityTips.isNotEmpty()) {
            item { InsightsCard(warnings = warnings, zoneTips = zoneTips, cityTips = cityStats.cityTips) }
        }

        val zonesByType = cityStats.zones.groupBy { it.zoneType }
        ZoneType.entries.forEach { zoneType ->
            val zonesOfType = zonesByType[zoneType].orEmpty()
            if (zonesOfType.isNotEmpty()) {
                item(key = "header-${zoneType.name}") {
                    ZoneGroupHeader(zoneType = zoneType, count = zonesOfType.size)
                }
                items(zonesOfType, key = { it.zoneId }) { zone ->
                    ZoneTile(
                        zone = zone,
                        expanded = zone.zoneId in expandedZoneIds,
                        onToggle = {
                            if (zone.zoneId in expandedZoneIds) expandedZoneIds.remove(zone.zoneId)
                            else expandedZoneIds.add(zone.zoneId)
                        },
                        onJump = {
                            dashboardViewModel.focusZone(zone.zoneId)
                            onOpenMap()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreHeaderCard(cityStats: CityStats) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Total City Score", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${cityStats.totalScore}",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Highest score: ${cityStats.highestScore}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Average zone efficiency: ${cityStats.averageEfficiency}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuotasCard(cityStats: CityStats) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Zone Quotas", style = MaterialTheme.typography.titleMedium)
            ZoneType.entries.forEach { zoneType ->
                val quota = cityStats.quotas[zoneType]
                val current = quota?.current ?: 0
                val target = quota?.target ?: 0
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(zoneType.dslToken, style = MaterialTheme.typography.bodyLarge)
                        Text("$current / $target", style = MaterialTheme.typography.bodyLarge)
                    }
                    LinearProgressIndicator(
                        progress = { if (target > 0) (current.toFloat() / target).coerceIn(0f, 1f) else 0f },
                        color = zoneColor(zoneType),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightsCard(
    warnings: List<Pair<String, String>>,
    zoneTips: List<Pair<String, String>>,
    cityTips: List<String>,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Insights", style = MaterialTheme.typography.titleMedium)
            warnings.forEach { (zoneId, message) ->
                Text(
                    text = "⚠ $zoneId — $message",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            zoneTips.forEach { (zoneId, message) ->
                Text(
                    text = "💡 $zoneId — $message",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            cityTips.forEach { message ->
                Text(
                    text = "💡 $message",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun ZoneGroupHeader(zoneType: ZoneType, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(zoneColor(zoneType)),
        )
        Text(
            text = "${zoneType.dslToken} ($count)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ZoneTile(
    zone: ZoneSummary,
    expanded: Boolean,
    onToggle: () -> Unit,
    onJump: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = zoneColor(zone.zoneType).copy(alpha = 0.10f),
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = zone.zoneId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${zone.hexCount} hex · score ${zone.totalScore}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onJump) {
                    Icon(
                        painter = painterResource(R.drawable.ic_open_on_map),
                        contentDescription = "Show ${zone.zoneId} on map",
                        tint = zoneColor(zone.zoneType),
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_expand_more),
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(if (expanded) 180f else 0f),
                )
            }
            if (expanded) {
                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    zone.breakdown.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                }
            }
        }
    }
}

private fun zoneColor(zoneType: ZoneType): Color = when (zoneType) {
    ZoneType.RESIDENTIAL -> Color(76, 175, 80)
    ZoneType.CORPORATE -> Color(33, 150, 243)
    ZoneType.EDUCATIONAL -> Color(255, 152, 0)
}
