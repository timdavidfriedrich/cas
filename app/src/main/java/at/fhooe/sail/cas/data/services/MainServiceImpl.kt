package at.fhooe.sail.cas.data.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.Icon
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Binder
import android.os.IBinder
import android.util.Log
import at.fhooe.sail.cas.R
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
private const val NOTIFICATION_ID = 42
private const val CHANNEL_ID = "MainServiceChannelId"
private const val LOCATION_INTERVAL_MS = 5000L
private const val LOCATION_MIN_DISTANCE_M = 5f

const val ACTION_STOP_SERVICE = "KillMainService"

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
        startAsForeground()
        startLocationUpdates()
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_SERVICE) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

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

    private fun startAsForeground() {
        val channel = NotificationChannel(
            CHANNEL_ID, "CAS-Service", NotificationManager.IMPORTANCE_HIGH
        )
        val nMgr = getSystemService(NotificationManager::class.java)
        nMgr.createNotificationChannel(channel)

        val stopIntent = Intent(this, MainServiceImpl::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )
        val stopAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel),
            getString(android.R.string.cancel),
            stopPendingIntent
        ).build()

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("CAS Service active")
            .setContentText("Foreground-Service running in the background")
            .setSmallIcon(R.drawable.ic_service_24dp)
            .setColor(Color.RED)
            .setColorized(true)
            .addAction(stopAction)
            .build()

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            startForeground(NOTIFICATION_ID, notification)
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
