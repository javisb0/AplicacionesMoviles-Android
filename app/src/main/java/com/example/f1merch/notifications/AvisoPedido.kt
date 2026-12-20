package com.example.f1merch.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.f1merch.R

private const val CANAL_PEDIDOS = "pedidos"

fun puedeNotificar(contexto: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) return false
    val gestor = contexto.getSystemService(NotificationManager::class.java) ?: return false
    if (!gestor.areNotificationsEnabled()) return false
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        gestor.getNotificationChannel(CANAL_PEDIDOS)?.importance == NotificationManager.IMPORTANCE_NONE
    ) return false
    return true
}

fun avisarPedido(contexto: Context, pedidoId: Long) {
    if (!puedeNotificar(contexto)) return
    val gestor = contexto.getSystemService(NotificationManager::class.java) ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        gestor.createNotificationChannel(
            NotificationChannel(CANAL_PEDIDOS, "Pedidos", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    val aviso = NotificationCompat.Builder(contexto, CANAL_PEDIDOS)
        .setSmallIcon(R.drawable.ic_carrito)
        .setContentTitle("Pedido #$pedidoId confirmado")
        .setContentText("Puedes consultar la factura en Carrito · Mis pedidos.")
        .setOnlyAlertOnce(true)
        .setAutoCancel(true)
        .build()
    try {
        gestor.notify("pedido-$pedidoId", 1, aviso)
    } catch (_: SecurityException) {
        // El permiso puede revocarse mientras se prepara el aviso. La compra ya está guardada.
    }
}
