package com.example.gastrovote.model

import com.example.gastrovote.data.db.Resena

private const val DESCUENTO_ESTUDIANTE = 0.10

// Lo que el usuario está rellenando en el formulario. Todavía no es una fila de la base
// de datos: al publicar se convierte en una Resena (aEntidad) y al editar se vuelve
// a convertir (desdeEntidad)
data class BorradorResena(
    val tamano: Tamano = Tamano.TAPA,
    val estrellas: Int = 0,               // 0 a 5
    val calidadPrecio: Float = 5f,        // 0 a 10
    val esVegetariana: Boolean = false,
    val esSinGluten: Boolean = false,
    val esPicante: Boolean = false,
    val meGusta: Boolean = false,
    val descuentoEstudiante: Boolean = false,
    val comentario: String = ""
) {
    // --- CÁLCULO DEL PRECIO ---
    fun precioSegunTamano(precioBase: Double): Double = precioBase * tamano.multiplicador

    fun descuento(precioBase: Double): Double =
        if (descuentoEstudiante) precioSegunTamano(precioBase) * DESCUENTO_ESTUDIANTE else 0.0

    fun precioFinal(precioBase: Double): Double =
        precioSegunTamano(precioBase) - descuento(precioBase)

    // --- PASO A LA BASE DE DATOS ---
    fun aEntidad(idResena: Long, idBar: Int, precioBase: Double, fecha: Long): Resena = Resena(
        id = idResena,                    // 0 = nueva (Room genera el id)
        barId = idBar,
        fecha = fecha,
        tamano = tamano.name,
        precioFinal = precioFinal(precioBase),
        puntuacion = estrellas,
        calidadPrecio = calidadPrecio.toInt(),
        etiquetas = etiquetasComoTexto(),
        meGusta = meGusta,
        descuentoEstudiante = descuentoEstudiante,
        comentario = comentario.trim()
    )

    // Las etiquetas se guardan como claves separadas por comas, no como texto traducido
    private fun etiquetasComoTexto(): String = listOfNotNull(
        ETIQUETA_VEGETARIANA.takeIf { esVegetariana },
        ETIQUETA_SIN_GLUTEN.takeIf { esSinGluten },
        ETIQUETA_PICANTE.takeIf { esPicante }
    ).joinToString(",")

    companion object {
        const val ETIQUETA_VEGETARIANA = "vegetariana"
        const val ETIQUETA_SIN_GLUTEN = "sin_gluten"
        const val ETIQUETA_PICANTE = "picante"

        fun desdeEntidad(resena: Resena): BorradorResena {
            val etiquetas = resena.etiquetas.split(",")
            return BorradorResena(
                tamano = Tamano.values().firstOrNull { it.name == resena.tamano } ?: Tamano.TAPA,
                estrellas = resena.puntuacion,
                calidadPrecio = resena.calidadPrecio.toFloat(),
                esVegetariana = ETIQUETA_VEGETARIANA in etiquetas,
                esSinGluten = ETIQUETA_SIN_GLUTEN in etiquetas,
                esPicante = ETIQUETA_PICANTE in etiquetas,
                meGusta = resena.meGusta,
                descuentoEstudiante = resena.descuentoEstudiante,
                comentario = resena.comentario
            )
        }
    }
}
