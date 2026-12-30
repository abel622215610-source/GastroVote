package com.example.gastrovote.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.R
import com.example.gastrovote.data.db.Resena
import com.example.gastrovote.model.BorradorResena
import com.example.gastrovote.model.Tamano
import com.example.gastrovote.util.formatearFecha

// Texto de opinión según las estrellas (lo usan el formulario)
@StringRes
fun textoOpinion(estrellas: Int): Int = when (estrellas) {
    1 -> R.string.op_mejorable
    2 -> R.string.op_correcta
    3 -> R.string.op_muy_buena
    4, 5 -> R.string.op_espectacular
    else -> R.string.op_sin_puntuar
}

// Las etiquetas se guardan como clave ("sin_gluten") y se traducen al mostrarlas
@Composable
private fun nombreEtiqueta(clave: String): String = when (clave) {
    BorradorResena.ETIQUETA_VEGETARIANA -> stringResource(R.string.label_vegetariana)
    BorradorResena.ETIQUETA_SIN_GLUTEN -> stringResource(R.string.label_sin_gluten)
    BorradorResena.ETIQUETA_PICANTE -> stringResource(R.string.label_picante)
    else -> clave
}

// TARJETA DE UNA RESEÑA.
@Composable
fun TarjetaResenaComponent(
    resena: Resena,
    nombreBar: String? = null,
    onEditar: (() -> Unit)? = null,
    onBorrar: (() -> Unit)? = null
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val hayMenu = onEditar != null && onBorrar != null
    val gesto = if (hayMenu) {
        Modifier.combinedClickable(onClick = {}, onLongClick = { menuAbierto = true })
    } else {
        Modifier
    }
    val tamano = Tamano.values().firstOrNull { it.name == resena.tamano }
    val etiquetas = resena.etiquetas.split(",").filter { it.isNotBlank() }.map { nombreEtiqueta(it) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .then(gesto)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (nombreBar != null) {
                        Text(nombreBar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = formatearFecha(resena.fecha),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (hayMenu) {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(Icons.Default.MoreVert, stringResource(R.string.e2_menu))
                        }
                        DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.e3_editar)) },
                                onClick = { menuAbierto = false; onEditar?.invoke() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.e3_borrar)) },
                                onClick = { menuAbierto = false; onBorrar?.invoke() }
                            )
                        }
                    }
                }
            }

            Row {
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < resena.puntuacion) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = AmarilloEstrella,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = stringResource(
                    R.string.e3_tamano_precio,
                    tamano?.let { stringResource(it.etiqueta) } ?: resena.tamano,
                    resena.precioFinal
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            if (etiquetas.isNotEmpty()) {
                Text(etiquetas.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            }
            if (resena.comentario.isNotBlank()) {
                Text(
                    text = stringResource(R.string.e3_comentario_comillas, resena.comentario),
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}
