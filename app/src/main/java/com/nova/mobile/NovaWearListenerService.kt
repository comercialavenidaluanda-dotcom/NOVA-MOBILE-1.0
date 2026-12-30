package com.nova.mobile

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

class NovaWearListenerService : WearableListenerService() {
    override fun onMessageReceived(messageEvent: MessageEvent) {
        val value = String(messageEvent.data, Charsets.UTF_8)
        val prefs = getSharedPreferences("nova_life_private", MODE_PRIVATE)
        val label = when (messageEvent.path) {
            "/nova/watch-sos" -> "Pedido SOS recebido do relógio"
            "/nova/watch-checkin" -> "Check-in recebido do relógio"
            else -> "Mensagem recebida do relógio"
        }
        prefs.edit()
            .putString("watch_last_event", label)
            .putString("watch_last_payload", value.take(160))
            .putLong("watch_last_event_at", System.currentTimeMillis())
            .apply()

        if (messageEvent.path == "/nova/watch-sos") {
            postWearableSosNotification()
        }
    }

    private fun postWearableSosNotification() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = getSystemService(NotificationManager::class.java)
        val channelId = "nova_wearable_sos"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Alertas SOS do relógio", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val openApp = PendingIntent.getActivity(
            this,
            9101,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("NOVA LIFE — pedido SOS")
            .setContentText("Foi recebido um pedido SOS do relógio. Abre o NOVA LIFE para verificar.")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(9101, notification)
    }
}
