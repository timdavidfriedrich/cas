package at.fhooe.sail.cas.di

import at.fhooe.sail.cas.context.domain.repositories.ContextRepository
import at.fhooe.sail.cas.data.data_sources.RuleSetDataSource
import at.fhooe.sail.cas.data.repositories.ContextRepositoryImpl
import at.fhooe.sail.cas.data.repositories.LocationRepositoryImpl
import at.fhooe.sail.cas.domain.rules.CasRules
import at.fhooe.sail.cas.domain.notifications.WarningNotifier
import at.fhooe.sail.cas.domain.rules.ContextRulesCoordinator
import at.fhooe.sail.cas.domain.use_cases.ApplyContextRulesUseCase
import at.fhooe.sail.cas.map.domain.repositories.LocationRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<LocationRepository> { LocationRepositoryImpl() }
    single<ContextRepository> { ContextRepositoryImpl() }
    single {
        RuleSetDataSource(
            context = androidContext(),
        )
    }
    single<CasRules> {
        get<RuleSetDataSource>().load()
    }
    single {
        ApplyContextRulesUseCase(
            contextRepository = get(),
            conditionEvaluator = get(),
            ruleSet = get(),
        )
    }
    single {
        ContextRulesCoordinator(
            applyContextRules = get(),
            mapController = get(),
        )
    }
    single {
        WarningNotifier(
            context = androidContext(),
            cityStatsController = get(),
        )
    }
}
