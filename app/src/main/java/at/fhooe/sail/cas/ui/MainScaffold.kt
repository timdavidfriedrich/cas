package at.fhooe.sail.cas.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import at.fhooe.sail.cas.ui.navigation.NavigationAnchor
import at.fhooe.sail.cas.ui.navigation.Screens
import at.fhooe.sail.cas.ui.navigation.navItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    modifier: Modifier = Modifier,
) {
    val navController: NavHostController = rememberNavController()

    var appBarOwner by remember { mutableStateOf<Any?>(null) }
    var appBarActionsSlot by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    var dashboardResetSignal by remember { mutableIntStateOf(0) }
    var mapResetSignal by remember { mutableIntStateOf(0) }
    val onUpdateAction: (Any?, (@Composable () -> Unit)?) -> Unit = { key, content ->
        if (content != null) {
            appBarOwner = key
            appBarActionsSlot = content
        } else if (appBarOwner == key) {
            appBarActionsSlot = null
            appBarOwner = null
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hagenberg im Hexagon",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = { appBarActionsSlot?.invoke() }
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute: String? = navBackStackEntry?.destination?.route
                navItems.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(screen.iconId),
                                contentDescription = screen.label
                            )
                        },
                        label = { Text(screen.label) },
                        selected = screen::class.qualifiedName == currentRoute,
                        onClick = {
                            val alreadySelected = screen::class.qualifiedName == currentRoute
                            if (alreadySelected) {
                                if (screen is Screens.DashboardComponent) dashboardResetSignal++
                                if (screen is Screens.MapComponent) mapResetSignal++
                            } else {
                                navController.navigate(screen) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavigationAnchor(
                navController = navController,
                dashboardResetSignal = dashboardResetSignal,
                mapResetSignal = mapResetSignal,
                onUpdateAction = onUpdateAction,
            )
        }
    }
}
