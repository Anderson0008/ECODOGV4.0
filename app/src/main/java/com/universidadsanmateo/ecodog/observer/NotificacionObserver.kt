package com.universidadsanmateo.ecodog.observer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Observador concreto: muestra una notificación de Android. */
class NotificacionObserver(
    private val context: Context,
    private val usuarioActual: () -> Long
) : ObservadorEstado {

    init {
        val canal = NotificationChannel(CANAL, "Estado de pedidos y donaciones", NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    override fun actualizar(evento: EventoEstado) {
        if (evento.usuarioId != usuarioActual()) return
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("ECODOG")
            .setContentText(evento.mensaje)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify("${evento.tipo}-${evento.id}", 1, notificacion)
        } catch (e: SecurityException) {
            // El usuario retiró el permiso: se omite el aviso
        }
    }

    private companion object {
        const val CANAL = "estados"
    }
}
