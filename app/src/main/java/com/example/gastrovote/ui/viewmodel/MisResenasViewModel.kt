package com.example.gastrovote.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.gastrovote.data.GastroVoteRepositorio
import com.example.gastrovote.data.db.BarResumen
import com.example.gastrovote.data.db.Resena
import com.example.gastrovote.data.db.ResenaConBar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MisResenasViewModel(application: Application) : ViewModelConLogros(application) {

    private val repositorio = GastroVoteRepositorio(application)

    // Bares para rellenar el desplegable del filtro
    val bares: StateFlow<List<BarResumen>> = repositorio.bares
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Id del bar elegido en el filtro. null significa "Todos los bares"
    private val _filtro = MutableStateFlow<Int?>(null)
    val filtro: StateFlow<Int?> = _filtro.asStateFlow()

    // Cada vez que cambia el filtro se pasa a la consulta que corresponde
    @OptIn(ExperimentalCoroutinesApi::class)
    val resenas: StateFlow<List<ResenaConBar>> = _filtro
        .flatMapLatest { idBar ->
            if (idBar == null) repositorio.resenas else repositorio.resenasDeBar(idBar)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Reseña que se va a borrar: mientras no sea null se muestra el diálogo de confirmación
    var resenaABorrar by mutableStateOf<Resena?>(null)
        private set

    fun filtrarPor(idBar: Int?) {
        _filtro.value = idBar
    }

    fun pedirBorrado(resena: Resena) {
        resenaABorrar = resena
    }

    fun cancelarBorrado() {
        resenaABorrar = null
    }

    fun confirmarBorrado() {
        val resena = resenaABorrar ?: return
        resenaABorrar = null
        viewModelScope.launch {
            anunciarLogros(repositorio.borrarResena(resena))
        }
    }
}
