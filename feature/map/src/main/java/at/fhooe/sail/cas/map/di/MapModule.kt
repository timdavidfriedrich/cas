package at.fhooe.sail.cas.map.di

import at.fhooe.sail.cas.map.data.repositories.GeoFeatureRepositoryImpl
import at.fhooe.sail.cas.map.domain.repositories.GeoFeatureRepository
import at.fhooe.sail.cas.map.domain.use_cases.ProjectLocationUseCase
import at.fhooe.sail.cas.map.ui.MapViewModel
import at.fhooe.sail.cas.map.ui.render.MapRenderer
import at.fhooe.sail.cas.map.ui.render.OsmPresentationSchema
import at.fhooe.sail.cas.map.ui.render.PresentationSchema
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val mapModule = module {
    single<GeoFeatureRepository> {
        GeoFeatureRepositoryImpl(
            context = androidContext(),
        )
    }
    single { ProjectLocationUseCase() }
    single<PresentationSchema> { OsmPresentationSchema() }
    single {
        MapRenderer(
            presentationSchema = get(),
        )
    }
    viewModel {
        MapViewModel(
            geoFeatureRepository = get(),
            poiRepository = get(),
            locationRepository = get(),
            projectLocation = get(),
            renderer = get(),
        )
    }
}
