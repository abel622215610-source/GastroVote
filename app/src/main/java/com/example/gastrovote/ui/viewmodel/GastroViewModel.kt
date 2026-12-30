package com.example.gastrovote.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gastrovote.data.GastroVoteRepositorio
import com.example.gastrovote.data.Preferencias
import com.example.gastrovote.data.db.BarResumen
import com.example.gastrovote.data.db.Logro
import com.example.gastrovote.util.TipoConexion
import com.example.gastrovote.util.comprobarConexion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GastroViewModel (application: Application) : AndroidViewModel(application) {

    private val preferencias = Preferencias(application)
    private val repositorio = GastroVoteRepositorio(application)

    // --- DATOS DE ROOM ---
    // Son StateFlow: la pantalla los recoge con collectAsState() y se recompone sola
    // cada vez que cambian las tablas
    val bares: StateFlow<List<BarResumen>> = repositorio.bares.comoEstado(emptyList())
    val favoritos: StateFlow<List<BarResumen>> = repositorio.favoritos.comoEstado(emptyList())
    val logros: StateFlow<List<Logro>> = repositorio.logros.comoEstado(emptyList())
    val progreso: StateFlow<Int> = repositorio.progreso.comoEstado(0)
    val totalBares: StateFlow<Int> = repositorio.totalBares.comoEstado(0)

    // --- AJUSTES (SharedPreferences) Y CONEXIÓN ---
    var nombreUsuario by mutableStateOf("")
        private set
    var notificacionesActivas by mutableStateOf(true)
        private set
    var conexion by mutableStateOf(TipoConexion.SIN_CONEXION)
        private set

    init {
        recargar()
        viewModelScope.launch {repositorio.inicializarDatos()}
    }

    fun recargar() {
        nombreUsuario = preferencias.nombreUsuario
        notificacionesActivas = preferencias.notificacionesActivas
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

    // Convierte un Flow en StateFlow. WhileSubscribed: solo consulta mientras haya una pantalla mirando
    private fun <T> Flow<T>.comoEstado(inicial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), inicial)
}