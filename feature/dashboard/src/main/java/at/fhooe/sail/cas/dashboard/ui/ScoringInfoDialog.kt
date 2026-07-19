package at.fhooe.sail.cas.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import at.fhooe.sail.cas.core.domain.scoring.ScoringConstants

private val ResidentialColor = Color(76, 175, 80)
private val CorporateColor = Color(33, 150, 243)
private val EducationalColor = Color(255, 152, 0)

private val RoadColor = Color(97, 97, 97)
private val SprawlColor = Color(229, 57, 53)

private data class ScoringRule(
    val badge: String,
    val badgeColor: Color,
    val title: String,
    val description: String,
)

private data class ZoneInfo(
    val name: String,
    val color: Color,
    val anchors: String,
)

private val scoringRules = listOf(
    ScoringRule(
        badge = "+${ScoringConstants.BASE_VALUE}",
        badgeColor = ResidentialColor,
        title = "Base value",
        description = "Every hex you zone starts by earning a flat +${ScoringConstants.BASE_VALUE}.",
    ),
    ScoringRule(
        badge = "+${ScoringConstants.POI_ANCHOR}",
        badgeColor = CorporateColor,
        title = "POI anchor",
        description = "Zone a hex on a matching point of interest for a big +${ScoringConstants.POI_ANCHOR} bonus.",
    ),
    ScoringRule(
        badge = "+${ScoringConstants.CATCHMENT_RING_1}",
        badgeColor = CorporateColor,
        title = "Nearby anchors",
        description = "Same-zone hexes within ${ScoringConstants.CATCHMENT_RINGS} rings of a matching POI share the bonus, fading with distance.",
    ),
    ScoringRule(
        badge = "+${ScoringConstants.DIVERSITY_PER_NEIGHBOUR}",
        badgeColor = EducationalColor,
        title = "Diversity",
        description = "Each neighbouring hex of a different zone type adds +${ScoringConstants.DIVERSITY_PER_NEIGHBOUR} for a mixed, lively city.",
    ),
    ScoringRule(
        badge = "+${ScoringConstants.NATURAL_BONUS_MAX}",
        badgeColor = ResidentialColor,
        title = "Green surroundings",
        description = "Residential loves water and forest, up to +${ScoringConstants.NATURAL_BONUS_MAX} near nature. Other zones are penalised on it.",
    ),
    ScoringRule(
        badge = "+${ScoringConstants.ROAD_BONUS}",
        badgeColor = RoadColor,
        title = "Roads",
        description = "Hexes on the road network are well connected, up to +${ScoringConstants.ROAD_BONUS}.",
    ),
    ScoringRule(
        badge = "−",
        badgeColor = SprawlColor,
        title = "Sprawl",
        description = "Large blocks of one type lose points per extra same-type neighbour. Keep zones varied and compact.",
    ),
)

private val zoneInfos = listOf(
    ZoneInfo(
        name = "Residential",
        color = ResidentialColor,
        anchors = "Doctor · Bakery · Park · nature",
    ),
    ZoneInfo(
        name = "Corporate",
        color = CorporateColor,
        anchors = "Company · Supermarket",
    ),
    ZoneInfo(
        name = "Educational",
        color = EducationalColor,
        anchors = "University · Park",
    ),
)

@Composable
fun ScoringInfoDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .heightIn(max = 640.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "How scoring works",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
                )

                Column(
                    modifier = Modifier
                        .weight(weight = 1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Every hex you zone earns points. Your total city score is the sum of all of them.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    scoringRules.forEach { RuleCard(it) }

                    Text(
                        text = "Zone types",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        zoneInfos.forEach { ZoneRow(it) }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(onClick = onDismiss) {
                        Text("Got it")
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleCard(rule: ScoringRule) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceBright,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(rule.badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rule.badge,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = rule.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = rule.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ZoneRow(zone: ZoneInfo) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(zone.color),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = zone.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Anchors: ${zone.anchors}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
