package com.example.gastrovote.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Las fechas se guardan como milisegundos (Long) y solo se convierten a texto al mostrarlas
fun formatearFecha(milisegundos: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(milisegundos))
