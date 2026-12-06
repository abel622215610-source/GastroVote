package com.example.gastrovote.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.gastrovote.data.CatalogoBares
import com.example.gastrovote.data.Preferencias
import com.example.gastrovote.model.Bar
import com.example.gastrovote.model.Resena
import com.example.gastrovote.util.TipoConexion
import com.example.gastrovote.util.comprobarConexion

class GastroViewModel (application: Application) : AndroidViewModel(application) {

    private val preferencias = Preferencias(application)

    val bares: List<Bar> = CatalogoBares.cargar(application.resources)

    var nombreUsuario by mutableStateOf("")
        private set
    var notificacionesActivas by mutableStateOf(true)
        private set
    var favoritos by mutableStateOf(emptySet<Int>())
        private set
    var resenas by mutableStateOf(emptyMap<Int, Resena>())   // id del bar -> reseña
        private set
    var conexion by mutableStateOf(TipoConexion.SIN_CONEXION)
        private set

    // Se activa al reseñar el último bar, hasta que se lanza la notificación
    var rutaRecienCompletada = false

    // Número de bares reseñados (para la barra de progreso)
    val progreso: Int
        get() = resenas.size

    init {
        recargar()
    }

    fun recargar() {
        nombreUsuario = preferencias.nombreUsuario
        notificacionesActivas = preferencias.notificacionesActivas
        favoritos = preferencias.favoritos
        resenas = bares.mapNotNull { bar ->
            preferencias.leerResena(bar.id)?.let { bar.id to it }
        }.toMap()
        conexion = comprobarConexion(getApplication<Application>())
    }

    fun cambiarNombre(nombre: String) {
        nombreUsuario = nombre
        preferencias.nombreUsuario = nombre
    }

    fun cambiarNotificaciones(activas: Boolean) {
        notificacionesActivas = activas
        preferencias.notificacionesActivas = activas
    }

    // Devuelve true si el bar queda marcado como favorito
    fun alternarFavorito(idBar: Int): Boolean {
        val esFavorito = idBar !in favoritos
        favoritos = if (esFavorito) favoritos + idBar else favoritos - idBar
        preferencias.favoritos = favoritos
        return esFavorito
    }

    fun guardarResena(idBar: Int, resena: Resena) {
        val esNueva = idBar !in resenas
        preferencias.guardarResena(idBar, resena)
        resenas = resenas + (idBar to resena)
        rutaRecienCompletada = esNueva && progreso == bares.size
    }
}