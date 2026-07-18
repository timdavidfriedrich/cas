package at.fhooe.sail.cas.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.dashboard.ui.DashboardScreen
import at.fhooe.sail.cas.dashboard.ui.DashboardViewModel
import at.fhooe.sail.cas.dashboard.ui.ScoringInfoDialog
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
    modifier: Modifier = Modifier,
    ) {
    val cityStats by cityStatsController.stats.collectAsState()
    Surface(
        onClick = onOpenDashboard,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier.padding(end = 4.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(at.fhooe.sail.cas.dashboard.R.drawable.ic_trending_up),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "${cityStats.totalScore}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun InfoAppBarAction(
    modifier: Modifier = Modifier,
) {
    var showScoringInfo by remember { mutableStateOf(false) }
    FilledTonalIconButton(
        onClick = { showScoringInfo = true },
        modifier = modifier,
    ) {
        Icon(
            painter = painterResource(at.fhooe.sail.cas.dashboard.R.drawable.ic_info),
            contentDescription = "How scoring works",
        )
    }
    if (showScoringInfo) {
        ScoringInfoDialog(onDismiss = { showScoringInfo = false })
    }
}
