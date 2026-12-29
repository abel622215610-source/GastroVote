package com.example.gastrovote.model

import androidx.annotation.StringRes
import com.example.gastrovote.R

enum class Tamano(val multiplicador: Int, @StringRes val etiqueta: Int) {
    TAPA(1, R.string.e2_tamano_tapa),
    MEDIA(2, R.string.e2_tamano_media),
    RACION(3, R.string.e2_tamano_racion)
}
