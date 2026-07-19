package at.fhooe.sail.cas.ui.navigation

import at.fhooe.sail.cas.R
import kotlinx.serialization.Serializable

@Serializable
sealed class Screens(
    val label: String,
    val iconId: Int,
) {
    @Serializable
    data object MapComponent : Screens(label = "Map", iconId = R.drawable.ic_map)

    @Serializable
    data object DashboardComponent : Screens(label = "Dashboard", iconId = R.drawable.ic_dashboard)
}

val navItems = listOf(Screens.MapComponent, Screens.DashboardComponent)
