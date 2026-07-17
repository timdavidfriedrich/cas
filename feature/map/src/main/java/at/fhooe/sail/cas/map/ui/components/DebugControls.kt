package at.fhooe.sail.cas.map.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.map.R

@Composable
fun DebugControls(
    modifier: Modifier = Modifier,
    onRepaint: () -> Unit = {},
) {
    Column(
        modifier = modifier.padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FloatingActionButton(onClick = onRepaint) {
            Icon(
                painter = painterResource(R.drawable.bolt),
                contentDescription = "Repaint"
            )
        }
    }
}

@Preview
@Composable
private fun DebugControlsPreview() {
    MaterialTheme { DebugControls() }
}
