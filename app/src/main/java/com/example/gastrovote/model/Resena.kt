package com.example.gastrovote.model

import androidx.annotation.StringRes
import com.example.gastrovote.R
import org.json.JSONObject

enum class Tamano(val multiplicador: Int, @StringRes val etiqueta: Int) {
    TAPA(1, R.string.e2_tamano_tapa),
    MEDIA(2, R.string.e2_tamano_media),
    RACION(3, R.string.e2_tamano_racion)
}

private const val DESCUENTO_ESTUDIANTE = 0.10

data class Resena(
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

    // --- CONVERSIÓN A TEXTO (para los extras del Intent y para SharedPreferences) ---
    fun aJson(): String = JSONObject()
        .put(TAMANO, tamano.name)
        .put(ESTRELLAS, estrellas)
        .put(CALIDAD_PRECIO, calidadPrecio.toDouble())
        .put(VEGETARIANA, esVegetariana)
        .put(SIN_GLUTEN, esSinGluten)
        .put(PICANTE, esPicante)
        .put(ME_GUSTA, meGusta)
        .put(DESCUENTO, descuentoEstudiante)
        .put(COMENTARIO, comentario)
        .toString()

    companion object {
        private const val TAMANO = "tamano"
        private const val ESTRELLAS = "estrellas"
        private const val CALIDAD_PRECIO = "calidadPrecio"
        private const val VEGETARIANA = "vegetariana"
        private const val SIN_GLUTEN = "sinGluten"
        private const val PICANTE = "picante"
        private const val ME_GUSTA = "meGusta"
        private const val DESCUENTO = "descuento"
        private const val COMENTARIO = "comentario"

        // Devuelve null si el texto no existe o está mal formado (así la app no se cierra)
        fun desdeJson(texto: String?): Resena? {
            if (texto == null) return null
            return try {
                val json = JSONObject(texto)
                Resena(
                    tamano = Tamano.valueOf(json.getString(TAMANO)),
                    estrellas = json.getInt(ESTRELLAS),
                    calidadPrecio = json.getDouble(CALIDAD_PRECIO).toFloat(),
                    esVegetariana = json.getBoolean(VEGETARIANA),
                    esSinGluten = json.getBoolean(SIN_GLUTEN),
                    esPicante = json.getBoolean(PICANTE),
                    meGusta = json.getBoolean(ME_GUSTA),
                    descuentoEstudiante = json.getBoolean(DESCUENTO),
                    comentario = json.getString(COMENTARIO)
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}
