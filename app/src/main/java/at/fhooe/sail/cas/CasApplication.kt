package at.fhooe.sail.cas

import android.app.Application
import at.fhooe.sail.cas.context.di.contextModule
import at.fhooe.sail.cas.core.di.coreModule
import at.fhooe.sail.cas.dashboard.di.dashboardModule
import at.fhooe.sail.cas.di.appModule
import at.fhooe.sail.cas.domain.notifications.WarningNotifier
import at.fhooe.sail.cas.domain.rules.ContextRulesCoordinator
import at.fhooe.sail.cas.map.di.mapModule
import at.fhooe.sail.cas.zoning.di.zoningModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class CasApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val koinApp = startKoin {
            androidContext(this@CasApplication)
            modules(
                appModule,
                coreModule,
                mapModule,
                dashboardModule,
                contextModule,
                zoningModule,
            )
        }
        koinApp.koin.get<ContextRulesCoordinator>().start()
        koinApp.koin.get<WarningNotifier>().start()
    }
}
