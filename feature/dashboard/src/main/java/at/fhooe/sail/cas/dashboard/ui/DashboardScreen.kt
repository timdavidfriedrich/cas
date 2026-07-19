package at.fhooe.sail.cas.dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.core.domain.entities.CityStats
import at.fhooe.sail.cas.core.domain.entities.CityVitality
import at.fhooe.sail.cas.core.domain.entities.ZoneSummary
import at.fhooe.sail.cas.core.domain.entities.ZoneType
import at.fhooe.sail.cas.dashboard.R
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.sin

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
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScoreHeaderCard(cityStats) }
        item { AroundTheClockCard(cityStats.vitality) }
        item { GrowthCard(cityStats) }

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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_trending_up),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Total city score",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "${cityStats.totalScore}",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
            )
            WavyProgressLine(
                progress = if (cityStats.highestScore > 0) {
                    cityStats.totalScore.toFloat() / cityStats.highestScore
                } else 0f,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScorePill(iconId = R.drawable.ic_trophy, text = "Best ${cityStats.highestScore}")
                ScorePill(iconId = R.drawable.ic_bolt, text = "${cityStats.averageEfficiency}% efficient")
            }
        }
    }
}

@Composable
private fun ScorePill(iconId: Int, text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.10f),
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(iconId),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun WavyProgressLine(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp),
    ) {
        val midY = size.height / 2f
        val strokeWidth = 3.dp.toPx()
        val fraction = progress.coerceIn(0f, 1f)
        val splitX = size.width * fraction
        val amplitude = (size.height / 2f) - strokeWidth
        val wavelength = 14.dp.toPx()

        if (splitX > 0f) {
            val path = Path()
            path.moveTo(0f, midY)
            var x = 0f
            while (x <= splitX) {
                val y = midY + amplitude * sin(x / wavelength * 2f * PI.toFloat())
                path.lineTo(x, y)
                x += 2f
            }
            drawPath(path, color = color, style = Stroke(width = strokeWidth))
        }
        drawLine(
            color = trackColor,
            start = Offset(splitX, midY),
            end = Offset(size.width, midY),
            strokeWidth = strokeWidth,
        )
        drawCircle(
            color = trackColor,
            radius = strokeWidth * 1.3f,
            center = Offset(size.width, midY),
        )
    }
}

@Composable
private fun AroundTheClockCard(vitality: CityVitality) {
    val nowHour by produceState(initialValue = LocalTime.now().hour) {
        while (true) {
            value = LocalTime.now().hour
            delay(60_000)
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Around the clock",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "Alive ${vitality.dailyVitalityPercent}%",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = " of the day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            VitalityChart(
                vitality = vitality,
                nowHour = nowHour,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
            )
            Text(
                text = vitalityCaption(vitality, nowHour),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun VitalityChart(
    vitality: CityVitality,
    nowHour: Int,
    modifier: Modifier,
) {
    val order = listOf(ZoneType.RESIDENTIAL, ZoneType.CORPORATE, ZoneType.EDUCATIONAL)
    val hourly = vitality.hourly
    val maxTotal = maxOf(hourly.maxOf { it.total }, vitality.referenceLevel).coerceAtLeast(1f)
    val referenceColor = MaterialTheme.colorScheme.outline
    val nowColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        fun xFor(hour: Int): Float = hour / 23f * width
        fun yFor(value: Float): Float = height - (value / maxTotal * height)

        val cumulative = FloatArray(24)
        order.forEach { zoneType ->
            fun bandValue(hour: Int): Float = hourly[hour].byZoneType[zoneType] ?: 0f
            val path = Path()
            for (hour in 0..23) {
                val topY = yFor(cumulative[hour] + bandValue(hour))
                if (hour == 0) path.moveTo(xFor(hour), topY) else path.lineTo(xFor(hour), topY)
            }
            for (hour in 23 downTo 0) {
                path.lineTo(xFor(hour), yFor(cumulative[hour]))
            }
            path.close()
            drawPath(path, color = zoneColor(zoneType).copy(alpha = 0.85f))
            for (hour in 0..23) cumulative[hour] += bandValue(hour)
        }

        if (vitality.referenceLevel > 0f) {
            val referenceY = yFor(vitality.referenceLevel)
            drawLine(
                color = referenceColor.copy(alpha = 0.5f),
                start = Offset(0f, referenceY),
                end = Offset(width, referenceY),
                strokeWidth = 1.5f,
            )
        }

        val markerX = xFor(nowHour)
        drawLine(
            color = nowColor,
            start = Offset(markerX, 0f),
            end = Offset(markerX, height),
            strokeWidth = 2.5f,
        )
        drawCircle(color = nowColor, radius = 5f, center = Offset(markerX, 0f))
    }
}

private fun vitalityCaption(vitality: CityVitality, nowHour: Int): String {
    if (vitality.referenceLevel <= 0f) {
        return "Zone your city to bring it to life."
    }
    val dominant = vitality.hourly[nowHour].byZoneType.maxByOrNull { it.value }?.key
        ?: return "${hourLabel(nowHour)} · quiet across the whole city right now."
    return "${hourLabel(nowHour)} · ${dominant.dslToken} districts are most active."
}

private fun hourLabel(hour: Int): String {
    val hour12 = ((hour + 11) % 12) + 1
    val meridiem = if (hour < 12) "AM" else "PM"
    return "$hour12 $meridiem"
}

@Composable
private fun GrowthCard(cityStats: CityStats) {
    val progression = cityStats.progression
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Growth",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = "Tier ${progression.tier}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Zoning allowance", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${progression.zonedCount} / ${progression.allowanceCap}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                LinearProgressIndicator(
                    progress = {
                        if (progression.allowanceCap > 0) {
                            (progression.zonedCount.toFloat() / progression.allowanceCap).coerceIn(0f, 1f)
                        } else 0f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                )
            }

            val next = progression.nextRequirement
            if (next != null) {
                HorizontalDivider()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Next tier unlocks ${next.allowanceCap} allowance",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    RequirementRow("Total score", cityStats.totalScore, next.scoreThreshold, "")
                    RequirementRow("Daily vitality", cityStats.vitality.dailyVitalityPercent, next.vitalityThreshold, "%")
                }
            } else {
                Text(
                    text = "Max tier reached",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RequirementRow(label: String, current: Int, target: Int, suffix: String) {
    val met = current >= target
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "$current$suffix / $target$suffix",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (met) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (met) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            )
        }
    }
}

@Composable
private fun InsightsCard(
    warnings: List<Pair<String, String>>,
    zoneTips: List<Pair<String, String>>,
    cityTips: List<String>,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_lightbulb),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            warnings.forEach { (zoneId, message) ->
                InsightChip(
                    iconId = R.drawable.ic_warning,
                    text = "$zoneId — $message",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            zoneTips.forEach { (zoneId, message) ->
                InsightChip(
                    iconId = if (message.contains("diversity", ignoreCase = true)) {
                        R.drawable.ic_lightbulb
                    } else R.drawable.ic_star,
                    text = "$zoneId — $message",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            cityTips.forEach { message ->
                CityTipRow(message = message)
            }
        }
    }
}

@Composable
private fun InsightChip(
    iconId: Int,
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconId),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun CityTipRow(message: String) {
    val zoneType = ZoneType.entries.firstOrNull { message.contains(it.dslToken) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painter = painterResource(zoneType?.let { zoneIcon(it) } ?: R.drawable.ic_lightbulb),
            contentDescription = null,
            tint = zoneType?.let { zoneColor(it) } ?: MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ZoneGroupHeader(zoneType: ZoneType, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = zoneType.dslToken,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Surface(
            shape = CircleShape,
            color = zoneColor(zoneType),
            contentColor = Color.White,
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = zoneColor(zone.zoneType).copy(alpha = 0.10f),
        ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(zoneColor(zone.zoneType)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = zone.zoneId.replace("-", ""),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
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
                HorizontalDivider(color = zoneColor(zone.zoneType).copy(alpha = 0.20f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                color = if (line.points >= 0) zoneColor(zone.zoneType) else MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun zoneIcon(zoneType: ZoneType): Int = when (zoneType) {
    ZoneType.RESIDENTIAL -> R.drawable.ic_home
    ZoneType.CORPORATE -> R.drawable.ic_apartment
    ZoneType.EDUCATIONAL -> R.drawable.ic_school
}

private fun zoneColor(zoneType: ZoneType): Color = when (zoneType) {
    ZoneType.RESIDENTIAL -> Color(76, 175, 80)
    ZoneType.CORPORATE -> Color(33, 150, 243)
    ZoneType.EDUCATIONAL -> Color(255, 152, 0)
}
