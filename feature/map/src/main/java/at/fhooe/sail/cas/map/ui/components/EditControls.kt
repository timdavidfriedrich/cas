package at.fhooe.sail.cas.map.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.map.R

@Composable
fun EditFab(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    FloatingActionButton(
        modifier = modifier.padding(4.dp),
        onClick = onClick,
    ) {
        Icon(painter = painterResource(R.drawable.ic_edit), contentDescription = "Edit zones")
    }
}

@Composable
fun CloseFab(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    FloatingActionButton(
        modifier = modifier.padding(4.dp),
        onClick = onClick,
    ) {
        Icon(painter = painterResource(R.drawable.ic_close), contentDescription = "Close editor")
    }
}

@Composable
fun SaveCancelControls(
    modifier: Modifier = Modifier,
    onSave: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    Row(
        modifier = modifier.padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FloatingActionButton(
            onClick = onCancel,
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ) {
            Icon(painter = painterResource(R.drawable.ic_close), contentDescription = "Cancel")
        }
        FloatingActionButton(
            onClick = onSave,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Icon(painter = painterResource(R.drawable.ic_check), contentDescription = "Save")
        }
    }
}
