package com.example.gastrovote.data.db

import androidx.room.Embedded

// Resultado de una consulta con JOIN: el bar más su puntuación media (AVG)
// y su número de reseñas (COUNT). media es null si el bar no tiene reseñas
data class BarResumen(
    @Embedded val bar: Bar,
    val media: Double?,
    val numResenas: Int
)
