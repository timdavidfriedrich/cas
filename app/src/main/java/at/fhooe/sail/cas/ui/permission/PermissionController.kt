package at.fhooe.sail.cas.ui.permission

import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class PermissionController(
    val activity: Activity,
    val permissions: List<String>,
    private val launcher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>,
) {
    val isGranted: Boolean
        get() = permissions.all {
            val permission = ContextCompat.checkSelfPermission(activity, it)
            permission == PackageManager.PERMISSION_GRANTED
        }

    val shouldShowRationale: Boolean
        get() = permissions.any { perm ->
            ActivityCompat.shouldShowRequestPermissionRationale(activity, perm)
        }

    fun runOrRequestPermissions(onGranted: () -> Unit) {
        if (isGranted) {
            onGranted()
        } else {
            launcher.launch(permissions.toTypedArray())
        }
    }
}
