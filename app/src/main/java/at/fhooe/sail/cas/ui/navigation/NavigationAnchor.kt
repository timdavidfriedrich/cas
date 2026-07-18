package at.fhooe.sail.cas.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import at.fhooe.sail.cas.R
import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.dashboard.ui.DashboardScreen
import at.fhooe.sail.cas.dashboard.ui.DashboardViewModel
import at.fhooe.sail.cas.map.ui.MapScreen
import at.fhooe.sail.cas.map.ui.MapViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun NavigationAnchor(
    navController: NavHostController,
    dashboardResetSignal: Int,
    mapResetSignal: Int,
    onUpdateAction: (Any?, @Composable (() -> Unit)?) -> Unit,
) {
    val cityStatsController: CityStatsController = koinInject()

    NavHost(
        navController = navController,
        startDestination = Screens.MapComponent
    ) {
        composable<Screens.MapComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.MapComponent) {
                    ScoreAppBarAction(
                        cityStatsController = cityStatsController,
                        onOpenDashboard = {
                            navController.navigate(Screens.DashboardComponent) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
                onDispose { onUpdateAction(Screens.MapComponent, null) }
            }
            val mapViewModel: MapViewModel = koinViewModel()
            MapScreen(
                mapViewModel = mapViewModel,
                resetSignal = mapResetSignal,
            )
        }
        composable<Screens.DashboardComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.DashboardComponent) { InfoAppBarAction() }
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

@Composable
private fun ScoreAppBarAction(
    cityStatsController: CityStatsController,
    onOpenDashboard: () -> Unit,
) {
    val cityStats by cityStatsController.stats.collectAsState()
    TextButton(onClick = onOpenDashboard) {
        Text(
            text = "${cityStats.totalScore}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun InfoAppBarAction() {
    IconButton(onClick = {}) {
        Icon(
            painter = painterResource(R.drawable.ic_info_24dp),
            contentDescription = "Info",
        )
    }
}
