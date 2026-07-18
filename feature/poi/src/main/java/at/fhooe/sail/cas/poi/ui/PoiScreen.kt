package at.fhooe.sail.cas.poi.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.core.domain.entities.Poi

@Composable
fun PoiScreen(
    poiViewModel: PoiViewModel,
    modifier: Modifier = Modifier,
) {
    PoiScreenContent(pois = poiViewModel.pois, modifier = modifier)
}

@Composable
private fun PoiScreenContent(
    pois: List<Poi>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Points of Interest (${pois.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(pois) { poi ->
                Text("${poi.id} — (${poi.x}, ${poi.y})", textAlign = TextAlign.Start)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PoiScreenPreview() {
    MaterialTheme {
        PoiScreenContent(
            pois = listOf(
                Poi("poi-01", 1000, 1615849f, 6168341f),
                Poi("poi-02", 1000, 1615869f, 6168309f),
            )
        )
    }
}
