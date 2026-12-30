package com.example.gastrovote.ui.viewmodel


import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.gastrovote.data.GastroVoteRepositorio
import com.example.gastrovote.data.ResultadoResena
import com.example.gastrovote.data.db.Bar
import com.example.gastrovote.model.BorradorResena
import kotlinx.coroutines.launch

// Estado del formulario
class ResenaViewModel(application: Application) : ViewModelConLogros(application) {

    private val repositorio = GastroVoteRepositorio(application)

    var bar by mutableStateOf<Bar?>(null)
        private set
    var borrador by mutableStateOf(BorradorResena())
        private set
    var esActualizacion by mutableStateOf(false)
        private set
    var noEncontrado by mutableStateOf(false)
        private set

    // Se rellena cuando la reseña ya está guardada en la base de datos
    var resultado by mutableStateOf<ResultadoResena?>(null)
        private set

    var mostrarDialogoLimpiar by mutableStateOf(false)
    var mostrarDialogoDescartar by mutableStateOf(false)

    private var idResena = 0L
    private var fechaResena = 0L
    private var borradorInicial = BorradorResena()
    private var iniciado = false
    private var publicando = false

    val hayCambios: Boolean
        get() = borrador != borradorInicial

    fun iniciar(idBar: Int, idResenaExistente: Long) {
        if (iniciado) return
        iniciado = true

        viewModelScope.launch {
            val existente = if (idResenaExistente != 0L) repositorio.obtenerResena(idResenaExistente) else null
            val barEncontrado = repositorio.obtenerBar(existente?.barId ?: idBar)
            if (barEncontrado == null) {
                noEncontrado = true
                return@launch
            }
            bar = barEncontrado
            if (existente != null) {
                idResena = existente.id
                fechaResena = existente.fecha
                esActualizacion = true
                borradorInicial = BorradorResena.desdeEntidad(existente)
                borrador = borradorInicial
            }
        }
    }

    fun cambiar(nuevo: BorradorResena) {
        borrador = nuevo
    }

    fun limpiar() {
        borrador = BorradorResena()
        mostrarDialogoLimpiar = false
    }

    fun publicar() {
        val barActual = bar ?: return
        if (publicando) return       // evita guardarla dos veces si se pulsa dos veces
        publicando = true

        viewModelScope.launch {
            val fecha = if (esActualizacion) fechaResena else System.currentTimeMillis()
            val entidad = borrador.aEntidad(idResena, barActual.id, barActual.precio, fecha)
            val guardada = if (esActualizacion) {
                repositorio.modificarResena(entidad)
            } else {
                repositorio.insertarResena(entidad)
            }
            anunciarLogros(guardada.logros)
            resultado = guardada
        }
    }
}
