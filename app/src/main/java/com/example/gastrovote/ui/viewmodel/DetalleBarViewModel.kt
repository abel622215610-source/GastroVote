package com.example.gastrovote.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.gastrovote.data.GastroVoteRepositorio
import com.example.gastrovote.data.db.Bar
import com.example.gastrovote.data.db.BarConResenas
import com.example.gastrovote.util.TipoConexion
import com.example.gastrovote.util.comprobarConexion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Datos para la notificación "¡Reseña publicada!" que se lanza al volver de ResenaActivity
data class AvisoPublicacion(val progreso: Int, val total: Int, val rutaCompletada: Boolean)

class DetalleBarViewModel(application: Application) : ViewModelConLogros(application) {

    private val repositorio = GastroVoteRepositorio(application)

    private val idBar = MutableStateFlow(0)

    // Cuando cambia el id del bar, se cambia de consulta. Y cuando cambian las tablas,
    // la consulta vuelve a emitir sola: la ficha se actualiza sin hacer nada
    @OptIn(ExperimentalCoroutinesApi::class)
    val barConResenas: StateFlow<BarConResenas?> = idBar
        .flatMapLatest { repositorio.barConResenas(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Puntuación media con AVG. null si el bar no tiene reseñas ("Sin valorar")
    @OptIn(ExperimentalCoroutinesApi::class)
    val media: StateFlow<Double?> = idBar
        .flatMapLatest { repositorio.media(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var conexion by mutableStateOf(TipoConexion.SIN_CONEXION)
        private set

    var avisoPendiente: AvisoPublicacion? = null

    fun cargarBar(id: Int) {
        idBar.value = id
    }

    fun actualizarConexion() {
        conexion = comprobarConexion(getApplication())
    }

    fun cambiarFavorito(bar: Bar) {
        viewModelScope.launch {
            anunciarLogros(repositorio.cambiarFavorito(bar.id, !bar.favorito))
        }
    }
}
