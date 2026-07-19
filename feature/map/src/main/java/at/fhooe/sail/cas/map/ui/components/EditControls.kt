package at.fhooe.sail.cas.map.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.fhooe.sail.cas.core.ui.theme.CASProjectTheme
import at.fhooe.sail.cas.map.R

@Composable
fun EditModeFab(
    editMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val cornerPercent by animateIntAsState(
        targetValue = if (editMode) 50 else 28,
        label = "editModeFabCorner",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (editMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    )
    val foregroundColor by animateColorAsState(
        targetValue = if (editMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
    )
    Box(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(percent = cornerPercent),
            )
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(targetState = editMode, label = "editModeFabIcon") { isEditMode ->
            Icon(
                painter = painterResource(if (isEditMode) R.drawable.ic_close else R.drawable.ic_edit),
                contentDescription = if (isEditMode) "Close editor" else "Edit zones",
                tint = foregroundColor,
            )
        }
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

@Preview
@Composable
private fun EditModeFabNormalPreview() {
    CASProjectTheme {
        EditModeFab(editMode = false, modifier = Modifier.size(72.dp))
    }
}

@Preview
@Composable
private fun EditModeFabEditPreview() {
    CASProjectTheme {
        EditModeFab(editMode = true, modifier = Modifier.size(72.dp))
    }
}

@Preview
@Composable
private fun SaveCancelControlsPreview() {
    CASProjectTheme {
        SaveCancelControls()
    }
}
