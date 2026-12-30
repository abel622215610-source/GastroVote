package com.example.gastrovote.data

import android.content.Context
import com.example.gastrovote.util.Claves

// Desde la Entrega 3 las preferencias son solo para los ajustes.
// Los bares, las reseñas y los favoritos están en la base de datos (Room)
class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences(Claves.FICHERO_PREFS, Context.MODE_PRIVATE)

    var nombreUsuario: String
        get() = prefs.getString(Claves.PREF_NOMBRE, "") ?: ""
        set(valor) = prefs.edit().putString(Claves.PREF_NOMBRE, valor).apply()

    var notificacionesActivas: Boolean
        get() = prefs.getBoolean(Claves.PREF_NOTIFICACIONES, true)
        set(valor) = prefs.edit().putBoolean(Claves.PREF_NOTIFICACIONES, valor).apply()
}