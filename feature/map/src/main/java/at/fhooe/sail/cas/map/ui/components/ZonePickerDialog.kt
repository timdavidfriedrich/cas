package at.fhooe.sail.cas.map.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.zoning.domain.entities.ZoneType


@Composable
fun ZonePickerDialog(
    pendingCount: Int,
    onPick: (ZoneType) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zone $pendingCount hex${if (pendingCount == 1) "" else "es"}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ZoneType.entries.forEach { zone ->
                    Button(
                        onClick = { onPick(zone) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(zone.dslToken)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
