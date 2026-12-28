package com.example.gastrovote.data.db

import androidx.room.Embedded

// Resultado de una consulta con JOIN: la reseña más el nombre y la tapa de su bar
data class ResenaConBar(
    @Embedded val resena: Resena,
    val nombreBar: String,
    val tapaBar: String
)
