package com.nova.mobile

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
    }
}
