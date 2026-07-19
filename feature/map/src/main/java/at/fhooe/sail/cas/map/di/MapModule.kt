package at.fhooe.sail.cas.map.di

import at.fhooe.sail.cas.core.domain.repositories.LandGeometryOracle
import at.fhooe.sail.cas.map.data.controllers.MapControllerImpl
import at.fhooe.sail.cas.map.data.oracles.LandGeometryOracleImpl
import at.fhooe.sail.cas.map.data.repositories.GeoFeatureRepositoryImpl
import at.fhooe.sail.cas.map.domain.controllers.MapController
import at.fhooe.sail.cas.map.domain.repositories.GeoFeatureRepository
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
    single<PresentationSchema> { OsmPresentationSchema() }
    single<LandGeometryOracle> { LandGeometryOracleImpl(geoFeatureRepository = get()) }
    single<MapController> { MapControllerImpl() }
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
            renderer = get(),
            mapController = get(),
            zoneEditor = get(),
            zoneController = get(),
            cityNavigationController = get(),
            landGeometryOracle = get(),
            cityStatsController = get(),
        )
    }
}
