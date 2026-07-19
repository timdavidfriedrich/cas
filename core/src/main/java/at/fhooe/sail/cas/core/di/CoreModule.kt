package at.fhooe.sail.cas.core.di

import at.fhooe.sail.cas.core.data.controllers.CityNavigationControllerImpl
import at.fhooe.sail.cas.core.data.repositories.HighScoreRepositoryImpl
import at.fhooe.sail.cas.core.data.repositories.PoiRepositoryImpl
import at.fhooe.sail.cas.core.data.repositories.ProgressionRepositoryImpl
import at.fhooe.sail.cas.core.domain.controllers.CityNavigationController
import at.fhooe.sail.cas.core.domain.repositories.HighScoreRepository
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository
import at.fhooe.sail.cas.core.domain.repositories.ProgressionRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val coreModule = module {
    single<PoiRepository> { PoiRepositoryImpl(context = androidContext()) }
    single<CityNavigationController> { CityNavigationControllerImpl() }
    single<HighScoreRepository> { HighScoreRepositoryImpl(context = androidContext()) }
    single<ProgressionRepository> { ProgressionRepositoryImpl(context = androidContext()) }
}
