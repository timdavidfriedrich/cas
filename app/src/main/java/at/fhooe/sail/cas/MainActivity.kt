package at.fhooe.sail.cas

import android.Manifest
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import at.fhooe.sail.cas.data.services.MainServiceConnection
import at.fhooe.sail.cas.ui.permission.PermissionWrapper
import at.fhooe.sail.cas.ui.MainScaffold
import at.fhooe.sail.cas.core.ui.theme.CASProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val permissions = listOf(
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.ACCESS_FINE_LOCATION,
        )

        setContent {
            CASProjectTheme {
                PermissionWrapper(permissions) { permissionCtrl ->
                    if (permissionCtrl.isGranted) {
                        val appContext = LocalContext.current.applicationContext as Application
                        DisposableEffect(Unit) {
                            MainServiceConnection.bind(appContext)
                            onDispose { MainServiceConnection.unbind() }
                        }
                        MainScaffold()
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
