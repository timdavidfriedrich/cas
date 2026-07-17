package at.fhooe.sail.cas.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import at.fhooe.sail.cas.context.ui.ContextScreen
import at.fhooe.sail.cas.context.ui.ContextViewModel
import at.fhooe.sail.cas.domain.use_cases.ApplyContextRulesUseCase
import at.fhooe.sail.cas.map.ui.MapScreen
import at.fhooe.sail.cas.map.ui.MapViewModel
import at.fhooe.sail.cas.poi.ui.PoiScreen
import at.fhooe.sail.cas.poi.ui.PoiViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun CasNavHost(
    navController: NavHostController,
    onUpdateAction: (Any?, @Composable (() -> Unit)?) -> Unit,
) {
    val mapViewModel: MapViewModel = koinViewModel()
    val applyContextRules: ApplyContextRulesUseCase = koinInject()

    LaunchedEffect(mapViewModel) {
        applyContextRules(mapViewModel)
    }

    NavHost(
        navController = navController,
        startDestination = Screens.MapComponent
    ) {
        composable<Screens.MapComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.MapComponent, { Text("Map Ctrl") })
                onDispose { onUpdateAction(Screens.MapComponent, null) }
            }
            MapScreen(
                mapViewModel = mapViewModel,
            )
        }
        composable<Screens.PoiComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.PoiComponent, { Text("Poi Ctrl") })
                onDispose { onUpdateAction(Screens.PoiComponent, null) }
            }
            val poiViewModel: PoiViewModel = koinViewModel()
            PoiScreen(
                poiViewModel = poiViewModel,
            )
        }
        composable<Screens.ContextComponent> {
            DisposableEffect(Unit) {
                onUpdateAction(Screens.ContextComponent, { Text("Context Ctrl") })
                onDispose { onUpdateAction(Screens.ContextComponent, null) }
            }
            val contextViewModel: ContextViewModel = koinViewModel()
            ContextScreen(
                contextViewModel = contextViewModel,
            )
        }
    }
}
