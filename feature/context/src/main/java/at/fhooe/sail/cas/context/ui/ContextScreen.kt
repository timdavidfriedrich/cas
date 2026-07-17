package at.fhooe.sail.cas.context.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ContextScreen(
    contextViewModel: ContextViewModel,
    modifier: Modifier = Modifier,
) {
    ContextScreenContent(
        onBroadcast = { contextViewModel.testBroadcast() },
        modifier = modifier,
    )
}

@Composable
private fun ContextScreenContent(
    onBroadcast: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Context Component")
            Button(onClick = onBroadcast) {
                Text("Broadcast Context")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContextScreenPreview() {
    MaterialTheme {
        ContextScreenContent(onBroadcast = {})
    }
}
