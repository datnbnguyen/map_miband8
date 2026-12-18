package com.band8nav.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.band8nav.data.NavigationRuntimeState
import com.band8nav.data.SettingsRepository
import com.band8nav.dispatch.BandDispatcher
import com.band8nav.engine.NavigationDispatchEngine
import com.band8nav.parser.GoogleMapsNotificationParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Listens for active Google Maps turn-by-turn notifications, runs the dispatch engine,
 * and schedules Keep-Lit re-pings so the Xiaomi Smart Band 8 screen stays lit through turns.
 */
class MapsNavigationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var dispatcher: BandDispatcher
    private val engine = NavigationDispatchEngine()
    private var keepLitJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository.getInstance(applicationContext)
        dispatcher = BandDispatcher(applicationContext)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        NavigationRuntimeState.setListenerConnected(true)
        NavigationRuntimeState.addLog("Đã kết nối dịch vụ đọc thông báo Google Maps.")
        startKeepLitLoop()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NavigationRuntimeState.setListenerConnected(false)
        NavigationRuntimeState.addLog("Mất kết nối dịch vụ đọc thông báo.")
        stopKeepLitLoop()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName != GOOGLE_MAPS_PACKAGE) return
        val settings = settingsRepository.settings.value
        if (!settings.enabled) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()

        val parsed = GoogleMapsNotificationParser.parse(
            title = title,
            text = text,
            subText = subText,
            bigText = bigText,
            timestampMs = System.currentTimeMillis()
        ) ?: return

        NavigationRuntimeState.updateNavState(parsed)

        val payload = engine.evaluate(parsed, settings)
        if (payload != null) {
            dispatcher.sendAlert(payload, settings.deliveryMode)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName != GOOGLE_MAPS_PACKAGE) return

        // Only reset if there are no remaining active Maps navigation notifications.
        val hasRemainingMapsNav = runCatching {
            activeNotifications?.any { active ->
                active.packageName == GOOGLE_MAPS_PACKAGE &&
                    active.key != sbn.key &&
                    active.isOngoing
            } ?: false
        }.getOrDefault(false)

        if (!hasRemainingMapsNav) {
            engine.reset()
            NavigationRuntimeState.updateNavState(null)
            val settings = settingsRepository.settings.value
            if (settings.autoClearOnFinish) {
                dispatcher.clearAlert(settings.deliveryMode)
            }
        }
    }

    override fun onDestroy() {
        stopKeepLitLoop()
        serviceScope.cancel()
        NavigationRuntimeState.setListenerConnected(false)
        super.onDestroy()
    }

    private fun startKeepLitLoop() {
        if (keepLitJob?.isActive == true) return
        keepLitJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                val settings = settingsRepository.settings.value
                val pingPayload = engine.shouldSendKeepLitPing(settings)
                if (pingPayload != null) {
                    dispatcher.sendAlert(pingPayload, settings.deliveryMode)
                }
            }
        }
    }

    private fun stopKeepLitLoop() {
        keepLitJob?.cancel()
        keepLitJob = null
    }

    companion object {
        const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"
    }
}
