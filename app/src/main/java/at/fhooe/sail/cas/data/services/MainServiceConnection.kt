package at.fhooe.sail.cas.data.services

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import at.fhooe.sail.cas.domain.services.MainService

object MainServiceConnection {

    private var boundService: MainService? = null
    private var appContext: Application? = null

    fun getService(): MainService? = boundService

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            boundService = (service as? MainServiceImpl.LocalBinder)?.getService()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            boundService = null
        }
    }

    fun bind(context: Application) {
        appContext = context
        val intent = Intent(context, MainServiceImpl::class.java)
        context.startForegroundService(intent)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun unbind() {
        boundService?.let {
            appContext?.unbindService(serviceConnection)
            boundService = null
        }
    }
}
