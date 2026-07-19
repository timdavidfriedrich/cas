package at.fhooe.sail.cas.data.services

import android.Manifest
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Binder
import android.os.IBinder
import android.util.Log
import at.fhooe.sail.cas.context.domain.entities.ContextFeature
import at.fhooe.sail.cas.context.domain.entities.ContextMetaData
import at.fhooe.sail.cas.context.domain.entities.ContextSituation
import at.fhooe.sail.cas.data.data_sources.ContextSituationDataSource
import at.fhooe.sail.cas.data.data_sources.LocationStreamDataSource
import at.fhooe.sail.cas.data.extensions.toDeviceLocation
import at.fhooe.sail.cas.domain.services.MainService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val TAG = "MainService"
private const val LOCATION_INTERVAL_MS = 5000L
private const val LOCATION_MIN_DISTANCE_M = 5f

class MainServiceImpl : Service(), MainService, LocationListener {

    private lateinit var locMgr: LocationManager
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    inner class LocalBinder : Binder() {
        fun getService(): MainService = this@MainServiceImpl
    }

    private val binder = LocalBinder()

    private val contextBlackboard: MutableMap<String, ContextFeature> = mutableMapOf()

    override fun onCreate() {
        super.onCreate()
        locMgr = getSystemService(LocationManager::class.java)
        startLocationUpdates()
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY

    override fun onLocationChanged(location: Location) {
        serviceScope.launch {
            LocationStreamDataSource.emit(location.toDeviceLocation())
        }
    }

    override fun broadcastContextFeatures(features: List<ContextFeature>) {
        serviceScope.launch {
            features.forEach { feature ->
                Log.i(TAG, "broadcastContextFeatures() -> $feature")
                contextBlackboard[feature.id] = feature
            }
            ContextSituationDataSource.emit(
                ContextSituation(
                    ContextMetaData(),
                    contextBlackboard.values.toList(),
                )
            )
        }
    }

    private fun startLocationUpdates() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            locMgr.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                LOCATION_INTERVAL_MS,
                LOCATION_MIN_DISTANCE_M,
                this
            )
        }
    }
}
