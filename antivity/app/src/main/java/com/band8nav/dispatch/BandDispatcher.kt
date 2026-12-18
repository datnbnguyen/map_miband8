package com.band8nav.dispatch

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.band8nav.R
import com.band8nav.data.NavigationRuntimeState
import com.band8nav.model.BandAlertPayload
import com.band8nav.model.DeliveryMode

/**
 * Dispatches formatted navigation alerts to Xiaomi Smart Band 8 via either:
 * 1) High-priority Android notification forwarded by Mi Fitness, or
 * 2) Gadgetbridge Generic Notification broadcast intent.
 */
class BandDispatcher(context: Context) {

    private val appContext = context.applicationContext
    private val notificationManager = NotificationManagerCompat.from(appContext)

    init {
        ensureNotificationChannel()
    }

    fun sendAlert(payload: BandAlertPayload, mode: DeliveryMode) {
        NavigationRuntimeState.updateLastAlert(payload)
        val tag = if (payload.isKeepLitPing) "Giữ sáng" else "Ngã rẽ"
        NavigationRuntimeState.addLog("[$tag] ${payload.title} | ${payload.body.replace('\n', ' ')}")

        when (mode) {
            DeliveryMode.MI_FITNESS_NOTIFICATION -> sendNotificationForMiFitness(payload)
            DeliveryMode.GADGETBRIDGE_INTENT -> sendGadgetbridgeIntent(payload)
        }
    }

    fun clearAlert(mode: DeliveryMode) {
        if (mode == DeliveryMode.MI_FITNESS_NOTIFICATION) {
            notificationManager.cancel(ALERT_NOTIFICATION_ID)
        }
        NavigationRuntimeState.updateLastAlert(null)
        NavigationRuntimeState.addLog("Đã xóa thông báo dẫn đường trên Band.")
    }

    private fun sendNotificationForMiFitness(payload: BandAlertPayload) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                NavigationRuntimeState.addLog("Thiếu quyền POST_NOTIFICATIONS để gửi qua Mi Fitness.")
                return
            }
        }

        // Cancel first so Mi Fitness treats the next notify() as a fresh alert and wakes Band 8.
        notificationManager.cancel(ALERT_NOTIFICATION_ID)

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_nav_arrow)
            .setContentTitle(payload.title)
            .setContentText(payload.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(payload.body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .build()

        notificationManager.notify(ALERT_NOTIFICATION_ID, notification)
    }

    private fun sendGadgetbridgeIntent(payload: BandAlertPayload) {
        val intent = Intent(ACTION_GADGETBRIDGE_NOTIFICATION).apply {
            putExtra("sender", "Band8Nav")
            putExtra("title", payload.title)
            putExtra("body", payload.body)
        }
        appContext.sendBroadcast(intent)
    }

    private fun ensureNotificationChannel() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.channel_turn_alerts_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = appContext.getString(R.string.channel_turn_alerts_desc)
                enableVibration(false)
                setSound(null, null)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "band8nav_turn_alerts"
        const val ALERT_NOTIFICATION_ID = 1001
        const val ACTION_GADGETBRIDGE_NOTIFICATION =
            "nodomain.freeyourgadget.gadgetbridge.ACTION_GENERIC_NOTIFICATION"
    }
}
