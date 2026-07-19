package at.fhooe.sail.cas.domain.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import at.fhooe.sail.cas.R
import at.fhooe.sail.cas.core.domain.controllers.CityStatsController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val CHANNEL_ID = "cas_warnings"
private const val CHANNEL_NAME = "City warnings"

class WarningNotifier(
    private val context: Context,
    private val cityStatsController: CityStatsController,
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var seenWarnings: Set<String>? = null
    private var nextNotificationId = 5000

    fun start() {
        createChannel()
        scope.launch {
            cityStatsController.stats.collect { stats ->
                val currentWarnings = stats.zones.flatMap { zone ->
                    zone.warnings.map { "${zone.zoneId}: $it" }
                }.toSet()
                val baseline = seenWarnings
                seenWarnings = currentWarnings
                if (baseline == null) return@collect
                (currentWarnings - baseline).forEach { showWarning(it) }
            }
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun showWarning(text: String) {
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("New city warning")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(nextNotificationId++, notification)
    }
}
