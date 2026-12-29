package com.example.gastrovote.util

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.gastrovote.worker.RecordatorioWorker
import java.util.concurrent.TimeUnit

object Recordatorio {

    private const val NOMBRE_TRABAJO = "recordatorio_ruta"

    // Se llama cada vez que se abre la app. Con KEEP, si el trabajo ya existe
    // no se vuelve a crear, así que nunca se duplica
    fun programar(context: Context) {
        val restricciones = Constraints.Builder()
            .setRequiresBatteryNotLow(true)     // no se ejecuta con la batería baja
            .build()

        val peticion = PeriodicWorkRequestBuilder<RecordatorioWorker>(1, TimeUnit.DAYS)
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NOMBRE_TRABAJO,
            ExistingPeriodicWorkPolicy.KEEP,
            peticion
        )
    }

    // Botón de prueba de Ajustes: el mismo trabajo, una sola vez y ahora mismo
    fun probar(context: Context) {
        WorkManager.getInstance(context).enqueue(OneTimeWorkRequestBuilder<RecordatorioWorker>().build())
    }
}
