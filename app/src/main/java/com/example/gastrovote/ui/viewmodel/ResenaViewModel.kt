package com.example.gastrovote.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.gastrovote.model.Resena

// Estado del formulario
class ResenaViewModel : ViewModel() {

    var resena by mutableStateOf(Resena())
        private set

    private var resenaInicial = Resena()
    private var iniciado = false

    var esActualizacion = false
        private set

    var mostrarDialogoLimpiar by mutableStateOf(false)
    var mostrarDialogoDescartar by mutableStateOf(false)

    val hayCambios: Boolean
        get() = resena != resenaInicial

    fun iniciar(resenaPrevia: Resena?) {
        if (iniciado) return
        iniciado = true
        esActualizacion = resenaPrevia != null
        resenaInicial = resenaPrevia ?: Resena()
        resena = resenaInicial
    }

    fun cambiar(nueva: Resena) {
        resena = nueva
    }

    fun limpiar() {
        resena = Resena()
        mostrarDialogoLimpiar = false
    }
}
