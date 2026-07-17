package at.fhooe.sail.cas.ui.permission

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun PermissionWrapper(
    permissions: List<String>,
    content: @Composable (PermissionController) -> Unit,
) {
    val activity: Activity = LocalActivity.current as Activity

    var triggerPermissionCheck: Int by remember { mutableIntStateOf(0) }

    val launcher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>> =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { triggerPermissionCheck++ }

    val controller: PermissionController =
        remember(triggerPermissionCheck, activity) {
            PermissionController(activity, permissions, launcher)
        }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) triggerPermissionCheck++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {

        if (!controller.isGranted) {
            launcher.launch(permissions.toTypedArray())
        }
    }

    content(controller)
}
