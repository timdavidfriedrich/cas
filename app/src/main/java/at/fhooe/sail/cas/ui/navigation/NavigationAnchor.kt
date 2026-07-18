package at.fhooe.sail.cas.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import at.fhooe.sail.cas.dashboard.ui.DashboardScreen
import at.fhooe.sail.cas.dashboard.ui.DashboardViewModel
import at.fhooe.sail.cas.map.ui.MapScreen
import at.fhooe.sail.cas.map.ui.MapViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun NavigationAnchor(
    navController: NavHostController,
    dashboardResetSignal: Int,
    onUpdateAction: (Any?, @Composable (() -> Unit)?) -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Screens.MapComponent
    ) {
        composable<Screens.MapComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.MapComponent, { Text("Map Ctrl") })
                onDispose { onUpdateAction(Screens.MapComponent, null) }
            }
            val mapViewModel: MapViewModel = koinViewModel()
            MapScreen(
                mapViewModel = mapViewModel,
            )
        }
        composable<Screens.DashboardComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.DashboardComponent, { Text("City Dashboard") })
                onDispose { onUpdateAction(Screens.DashboardComponent, null) }
            }
            val dashboardViewModel: DashboardViewModel = koinViewModel()
            DashboardScreen(
                dashboardViewModel = dashboardViewModel,
                resetSignal = dashboardResetSignal,
                onOpenMap = {
                    navController.navigate(Screens.MapComponent) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
    }
}
