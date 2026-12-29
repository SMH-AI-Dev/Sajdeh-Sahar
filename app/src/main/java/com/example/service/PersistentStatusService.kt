package com.example.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.data.db.SabaDatabase
import com.example.data.prefs.SabaPreferencesStore
import com.example.data.repo.SabaRepository
import com.example.domain.CitiesCatalog
import com.example.domain.PersianCalendarEngine
import java.util.TimeZone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PersistentStatusService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tickerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                tickerJob?.cancel()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startForegroundSafe()
                refreshNow()
                ensureTicker()
            }
        }
        return START_STICKY
    }

    private fun startForegroundSafe() {
        val prefsStore = SabaPreferencesStore(applicationContext)
        val db = SabaDatabase.getInstance(applicationContext)
        val repo = SabaRepository(db)
        serviceScope.launch {
            CitiesCatalog.init(applicationContext)
            val prefs = prefsStore.getSnapshot()
            val cityTz = TimeZone.getTimeZone(CitiesCatalog.byId(prefs.cityId).timeZoneId)
            val todayIso = PersianCalendarEngine.formatIsoKey(PersianCalendarEngine.todayJdn(cityTz))
            val shift = repo.getShiftForDateOnce(todayIso)
            val notif = SabaNotificationHelper.buildPersistentNotification(applicationContext, prefs, shift)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    startForeground(
                        SabaNotificationHelper.NOTIFICATION_ID_PERSISTENT,
                        notif,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    )
                } else {
                    startForeground(SabaNotificationHelper.NOTIFICATION_ID_PERSISTENT, notif)
                }
            }
        }
    }

    private fun ensureTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = serviceScope.launch {
            while (isActive) {
                delay(60_000L)
                refreshNow()
            }
        }
    }

    private fun refreshNow() {
        val prefsStore = SabaPreferencesStore(applicationContext)
        val db = SabaDatabase.getInstance(applicationContext)
        val repo = SabaRepository(db)
        serviceScope.launch {
            CitiesCatalog.init(applicationContext)
            val prefs = prefsStore.getSnapshot()
            if (!prefs.persistentNotifEnabled) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return@launch
            }
            val cityTz = TimeZone.getTimeZone(CitiesCatalog.byId(prefs.cityId).timeZoneId)
            val todayIso = PersianCalendarEngine.formatIsoKey(PersianCalendarEngine.todayJdn(cityTz))
            val shift = repo.getShiftForDateOnce(todayIso)
            val notif = SabaNotificationHelper.buildPersistentNotification(applicationContext, prefs, shift)
            val nm = getSystemService(android.app.NotificationManager::class.java)
            nm?.notify(SabaNotificationHelper.NOTIFICATION_ID_PERSISTENT, notif)
        }
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.aistudio.sabavaqt.SERVICE_START"
        const val ACTION_UPDATE = "com.aistudio.sabavaqt.SERVICE_UPDATE"
        const val ACTION_STOP = "com.aistudio.sabavaqt.SERVICE_STOP"

        fun startOrUpdate(context: Context) {
            val intent = Intent(context, PersistentStatusService::class.java).apply {
                action = ACTION_START
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PersistentStatusService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching {
                context.stopService(intent)
            }
        }
    }
}
