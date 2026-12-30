package com.example.gastrovote.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.gastrovote.data.db.Logro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Base de los ViewModel que pueden desbloquear logros (publicar, borrar, favorito).
// Guarda los logros pendientes de anunciar; la pantalla los muestra de uno en uno
abstract class ViewModelConLogros(application: Application) : AndroidViewModel(application) {

    private val _logrosNuevos = MutableStateFlow<List<Logro>>(emptyList())
    val logrosNuevos: StateFlow<List<Logro>> = _logrosNuevos.asStateFlow()

    protected fun anunciarLogros(logros: List<Logro>) {
        if (logros.isNotEmpty()) _logrosNuevos.value = _logrosNuevos.value + logros
    }

    // Quita el primero de la lista (el que se estaba mostrando)
    fun cerrarAvisoLogro() {
        _logrosNuevos.value = _logrosNuevos.value.drop(1)
    }
}
