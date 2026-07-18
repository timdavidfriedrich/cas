package at.fhooe.sail.cas.poi.di

import at.fhooe.sail.cas.poi.data.repositories.PoiRepositoryImpl
import at.fhooe.sail.cas.core.domain.repositories.PoiRepository
import at.fhooe.sail.cas.poi.ui.PoiViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val poiModule = module {
    single<PoiRepository> {
        PoiRepositoryImpl(
            context = androidContext(),
        )
    }
    viewModel {
        PoiViewModel(
            repository = get(),
        )
    }
}
