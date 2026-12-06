package com.example.gastrovote.model

data class Bar(

    //Campos de tapa
    val id: Int,
    val nombreBar: String,
    val nombreTapa: String,
    val descripcionTapa: String,
    val precioBase: Double,
    val puntuacionMedia: Float,
    val direccion: String,
    val telefono: String,
    val web: String,

)