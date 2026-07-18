package at.fhooe.sail.cas.map.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.map.ui.InteractionMode


@Composable
fun ModeControls(
    mode: InteractionMode,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit = {},
) {
    ExtendedFloatingActionButton(
        modifier = modifier.padding(4.dp),
        onClick = onToggle,
    ) {
        Text(if (mode == InteractionMode.ZONE) "Zone: ON" else "Zone: OFF")
    }
}

@Preview
@Composable
private fun ModeControlsPreview() {
    MaterialTheme { ModeControls(mode = InteractionMode.PAN) }
}
