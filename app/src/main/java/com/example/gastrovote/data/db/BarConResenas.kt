package com.example.gastrovote.data.db

import androidx.room.Embedded
import androidx.room.Relation

// NO es una tabla: Room une el bar con sus reseñas al consultarla (uno a varios)
data class BarConResenas(
    @Embedded val bar: Bar,
    @Relation(parentColumn = "id", entityColumn = "barId")
    val resenas: List<Resena>
)
