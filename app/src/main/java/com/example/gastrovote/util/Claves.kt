package com.example.gastrovote.util

// Claves de extras y de preferencias, juntas para no escribirlas a mano en varios sitios
object Claves {
    // Extras de los Intent
    const val EXTRA_ID_BAR = "com.example.gastrovote.extra.ID_BAR"
    const val EXTRA_ID_RESENA = "com.example.gastrovote.extra.ID_RESENA"
    const val EXTRA_PROGRESO = "com.example.gastrovote.extra.PROGRESO"
    const val EXTRA_TOTAL_BARES = "com.example.gastrovote.extra.TOTAL_BARES"
    const val EXTRA_RUTA_COMPLETADA = "com.example.gastrovote.extra.RUTA_COMPLETADA"

    // SharedPreferences
    const val FICHERO_PREFS = "gastrovote_prefs"
    const val PREF_NOMBRE = "nombre_usuario"
    const val PREF_NOTIFICACIONES = "notificaciones_activas"
}
