package com.example.gastrovote.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.R
import com.example.gastrovote.model.Bar
import com.example.gastrovote.model.Resena

// Texto de opinión según las estrellas (lo usan el formulario y el resumen)
@StringRes
fun textoOpinion(estrellas: Int): Int = when (estrellas) {
    1 -> R.string.op_mejorable
    2 -> R.string.op_correcta
    3 -> R.string.op_muy_buena
    4, 5 -> R.string.op_espectacular
    else -> R.string.op_sin_puntuar
}

// TARJETA "TU RESEÑA" DE LA FICHA
@Composable
fun ResumenResenaComponent(bar: Bar, resena: Resena) {
    val lineas = listOf(
        stringResource(
            R.string.e2_resumen_puntuacion,
            stringResource(resena.tamano.etiqueta),
            resena.estrellas,
            stringResource(textoOpinion(resena.estrellas))
        ),
        stringResource(
            R.string.e2_resumen_calidad,
            resena.calidadPrecio.toInt(),
            stringResource(if (resena.meGusta) R.string.e2_si else R.string.e2_no)
        ),
        stringResource(R.string.e2_resumen_precio_base, resena.precioSegunTamano(bar.precioBase)),
        stringResource(R.string.e2_resumen_descuento, resena.descuento(bar.precioBase)),
        stringResource(R.string.e2_resumen_precio_final, resena.precioFinal(bar.precioBase)),
        stringResource(
            R.string.e2_resumen_comentario,
            resena.comentario.ifBlank { stringResource(R.string.e2_sin_comentarios) }
        )
    )

    // Solo aparecen las características marcadas
    val etiquetas = listOfNotNull(
        if (resena.esVegetariana) stringResource(R.string.label_vegetariana) else null,
        if (resena.esSinGluten) stringResource(R.string.label_sin_gluten) else null,
        if (resena.esPicante) stringResource(R.string.label_picante) else null
    )

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            lineas.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (etiquetas.isNotEmpty()) {
                Text(etiquetas.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
