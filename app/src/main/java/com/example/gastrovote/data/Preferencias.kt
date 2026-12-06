package com.example.gastrovote.data

import android.content.Context
import com.example.gastrovote.model.Resena
import com.example.gastrovote.util.Claves

// Datos que deben persistir al cerrar la app
class Preferencias(context: Context) {

    private val prefs = context.getSharedPreferences(Claves.FICHERO_PREFS, Context.MODE_PRIVATE)

    var nombreUsuario: String
        get() = prefs.getString(Claves.PREF_NOMBRE, "") ?: ""
        set(valor) = prefs.edit().putString(Claves.PREF_NOMBRE, valor).apply()

    var notificacionesActivas: Boolean
        get() = prefs.getBoolean(Claves.PREF_NOTIFICACIONES, true)
        set(valor) = prefs.edit().putBoolean(Claves.PREF_NOTIFICACIONES, valor).apply()

    // SharedPreferences solo admite conjuntos de String, por eso se convierten los ids
    var favoritos: Set<Int>
        get() = prefs.getStringSet(Claves.PREF_FAVORITOS, emptySet())
            .orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()
        set(valor) = prefs.edit()
            .putStringSet(Claves.PREF_FAVORITOS, valor.map { it.toString() }.toSet())
            .apply()

    // Un bar está reseñado si tiene una reseña guardada
    fun leerResena(idBar: Int): Resena? =
        Resena.desdeJson(prefs.getString(Claves.PREF_RESENA + idBar, null))

    fun guardarResena(idBar: Int, resena: Resena) {
        prefs.edit().putString(Claves.PREF_RESENA + idBar, resena.aJson()).apply()
    }
}
