package at.fhooe.sail.cas.zoning.di

import at.fhooe.sail.cas.core.domain.controllers.ZoneController
import at.fhooe.sail.cas.core.domain.editors.ZoneEditor
import at.fhooe.sail.cas.core.domain.repositories.ZoneRepository
import at.fhooe.sail.cas.zoning.data.controllers.ZoneControllerImpl
import at.fhooe.sail.cas.zoning.data.data_sources.ZoneValueRulesDataSource
import at.fhooe.sail.cas.zoning.data.editors.ZoneEditorImpl
import at.fhooe.sail.cas.zoning.data.repositories.ZoneRepositoryImpl
import at.fhooe.sail.cas.zoning.domain.use_cases.EraseHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.LoadClaimsUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ScoreZoneUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.SelectHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ViewportHexesUseCase
import at.fhooe.sail.cas.zoning.domain.use_cases.ZoneHexesUseCase
import com.uber.h3core.H3Core
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module


val zoningModule = module {
    single<H3Core> { H3Core.newSystemInstance() }

    single<ZoneController> { ZoneControllerImpl() }
    single<ZoneRepository> { ZoneRepositoryImpl(context = androidContext()) }
    single { ZoneValueRulesDataSource(context = androidContext()) }

    single { SelectHexesUseCase(h3 = get()) }
    single { ViewportHexesUseCase(h3 = get()) }
    single {
        ScoreZoneUseCase(
            h3 = get(),
            poiRepository = get(),
            valueRulesDataSource = get(),
        )
    }
    single {
        ZoneHexesUseCase(
            h3 = get(),
            zoneRepository = get(),
            scoreZone = get(),
            zoneController = get(),
        )
    }
    single {
        LoadClaimsUseCase(
            h3 = get(),
            zoneRepository = get(),
            zoneController = get(),
        )
    }
    single {
        EraseHexesUseCase(
            zoneRepository = get(),
            zoneController = get(),
        )
    }
    single<ZoneEditor> {
        ZoneEditorImpl(
            selectHexesUseCase = get(),
            zoneHexesUseCase = get(),
            eraseHexesUseCase = get(),
            viewportHexesUseCase = get(),
            loadClaimsUseCase = get(),
        )
    }
}
