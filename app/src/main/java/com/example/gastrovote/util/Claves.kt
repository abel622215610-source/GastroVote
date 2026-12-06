package com.example.gastrovote.util

// Claves de extras y de preferencias, juntas para no escribirlas a mano en varios sitios
object Claves {
    // Extras de los Intent
    const val EXTRA_POSICION_BAR = "com.example.gastrovote.extra.POSICION_BAR"
    const val EXTRA_RESENA = "com.example.gastrovote.extra.RESENA"

    // SharedPreferences
    const val FICHERO_PREFS = "gastrovote_prefs"
    const val PREF_NOMBRE = "nombre_usuario"
    const val PREF_NOTIFICACIONES = "notificaciones_activas"
    const val PREF_FAVORITOS = "favoritos"
    const val PREF_RESENA = "resena_"   // se le añade el id del bar
}
