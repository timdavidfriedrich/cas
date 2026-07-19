package at.fhooe.sail.cas.zoning.di

import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import at.fhooe.sail.cas.core.domain.controllers.ZoneController
import at.fhooe.sail.cas.core.domain.editors.ZoneEditor
import at.fhooe.sail.cas.core.domain.repositories.ZoneRepository
import at.fhooe.sail.cas.zoning.data.controllers.CityStatsControllerImpl
import at.fhooe.sail.cas.zoning.data.controllers.ZoneControllerImpl
import at.fhooe.sail.cas.zoning.data.data_sources.ZoneValueRulesDataSource
import at.fhooe.sail.cas.zoning.data.editors.ZoneEditorImpl
import at.fhooe.sail.cas.zoning.data.repositories.ZoneRepositoryImpl
import at.fhooe.sail.cas.zoning.domain.scoring.CityScoringEngine
import at.fhooe.sail.cas.zoning.domain.use_cases.EraseHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.RecomputeCityUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.SelectHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ViewportHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ZoneHexesUseCase
import com.uber.h3core.H3Core
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val zoningModule = module {
    single<H3Core> { H3Core.newSystemInstance() }

    single<ZoneController> { ZoneControllerImpl() }
    single<CityStatsController> { CityStatsControllerImpl() }
    single<ZoneRepository> { ZoneRepositoryImpl(context = androidContext()) }
    single { ZoneValueRulesDataSource(context = androidContext()) }

    single {
        CityScoringEngine(
            h3 = get(),
            valueRulesDataSource = get(),
            landGeometryOracle = get(),
        )
    }
    single {
        RecomputeCityUseCase(
            cityScoringEngine = get(),
            zoneRepository = get(),
            poiRepository = get(),
            highScoreRepository = get(),
            progressionRepository = get(),
            zoneController = get(),
            cityStatsController = get(),
        )
    }

    single { SelectHexesUseCase(h3 = get()) }
    single { ViewportHexesUseCase(h3 = get()) }
    single {
        ZoneHexesUseCase(
            zoneRepository = get(),
            progressionRepository = get(),
            recomputeCity = get(),
        )
    }
    single {
        EraseHexesUseCase(
            zoneRepository = get(),
            recomputeCity = get(),
        )
    }
    single<ZoneEditor> {
        ZoneEditorImpl(
            selectHexesUseCase = get(),
            zoneHexesUseCase = get(),
            eraseHexesUseCase = get(),
            viewportHexesUseCase = get(),
            recomputeCityUseCase = get(),
        )
    }
}
