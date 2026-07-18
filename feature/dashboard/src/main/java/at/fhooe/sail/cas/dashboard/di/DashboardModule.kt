package at.fhooe.sail.cas.dashboard.di

import at.fhooe.sail.cas.dashboard.ui.DashboardViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val dashboardModule = module {
    viewModel {
        DashboardViewModel(
            cityStatsController = get(),
            cityNavigationController = get(),
        )
    }
}
