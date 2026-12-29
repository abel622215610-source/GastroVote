package com.example.gastrovote.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.gastrovote.R

object Notificaciones {

    private const val CANAL_ID = "canal_resenas"
    private const val ID_RESENA = 1
    private const val ID_RUTA = 2
    private const val ID_RECORDATORIO = 3

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                context.getString(R.string.e2_canal_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    fun faltaPermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    fun resenaPublicada(context: Context, progreso: Int, total: Int) {
        mostrar(context, ID_RESENA, context.getString(R.string.e2_notif_resena, progreso, total))
    }

    fun rutaCompletada(context: Context) {
        mostrar(context, ID_RUTA, context.getString(R.string.e2_notif_ruta))
    }

    fun recordatorio(context: Context, baresQueFaltan: Int) {
        val texto = context.resources.getQuantityString(R.plurals.e3_notif_recordatorio, baresQueFaltan, baresQueFaltan)
        mostrar(context, ID_RECORDATORIO, texto)
    }

    @SuppressLint("MissingPermission") // se comprueba con faltaPermiso()
    private fun mostrar(context: Context, id: Int, texto: String) {
        if (faltaPermiso(context)) return
        crearCanal(context)

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.star_on)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(texto)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notificacion)
    }
}
