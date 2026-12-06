package com.example.gastrovote.data

import android.content.res.Resources
import com.example.gastrovote.R
import com.example.gastrovote.model.Bar

// Construye la lista de bares recorriendo los string-array de res/values/catalogo.xml
object CatalogoBares {

    fun cargar(res: Resources): List<Bar> {
        val nombres = res.getStringArray(R.array.array_nombres_bares)
        val tapas = res.getStringArray(R.array.array_nombres_tapas)
        val descripciones = res.getStringArray(R.array.array_descripciones_tapas)
        val precios = res.getStringArray(R.array.catalogo_precios)
        val puntuaciones = res.getStringArray(R.array.catalogo_puntuaciones)
        val direcciones = res.getStringArray(R.array.catalogo_direcciones)
        val telefonos = res.getStringArray(R.array.catalogo_telefonos)
        val webs = res.getStringArray(R.array.catalogo_webs)

        return List(nombres.size) { i ->
            Bar(
                id = i,
                nombreBar = nombres[i],
                nombreTapa = tapas[i],
                descripcionTapa = descripciones[i],
                precioBase = precios[i].toDouble(),
                puntuacionMedia = puntuaciones[i].toFloat(),
                direccion = direcciones[i],
                telefono = telefonos[i],
                web = webs[i]
            )
        }
    }
}
