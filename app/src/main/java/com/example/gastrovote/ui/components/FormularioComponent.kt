package com.example.gastrovote.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.gastrovote.R
import com.example.gastrovote.model.BorradorResena
import com.example.gastrovote.model.Tamano


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormularioComponent(
    resena: BorradorResena,
    onResenaChange: (BorradorResena) -> Unit,
    esActualizacion: Boolean,
    onLimpiarClick: () -> Unit,
    onPublicarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // TAMAÑO (RadioButtons). FlowRow baja de línea si no caben
        Text(stringResource(R.string.label_tamano), fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tamano.values().forEach { opcion ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = resena.tamano == opcion,
                        onClick = { onResenaChange(resena.copy(tamano = opcion)) }
                    )
                    Text(stringResource(opcion.etiqueta))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // PUNTUACIÓN (estrellas interactivas y texto dinámico)
        Text(stringResource(R.string.e2_puntuacion), fontWeight = FontWeight.Bold)

        // TAMAÑO (RadioButtons: Tapa, Media, Ración)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row {
                repeat(5) { index ->
                    val numero = index + 1
                    IconButton(
                        onClick = { onResenaChange(resena.copy(estrellas = numero)) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (numero <= resena.estrellas) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = stringResource(R.string.e2_estrella, numero),
                            tint = AmarilloEstrella,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            Text(
                text = stringResource(textoOpinion(resena.estrellas)),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // CALIDAD-PRECIO (Slider 0 a 10)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.label_calidad_precio),  fontWeight = FontWeight.Bold)
            Text("${resena.calidadPrecio.toInt()}/10", fontWeight = FontWeight.Bold)
        }
        Slider(
            value = resena.calidadPrecio,
            onValueChange = { onResenaChange(resena.copy(calidadPrecio = it)) },
            valueRange = 0f..10f,
            steps = 9,
            colors = SliderDefaults.colors(thumbColor = RojoGastro, activeTrackColor = RojoGastro)
        )

        // CHECKBOXES
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CasillaComponent(stringResource(R.string.label_vegetariana), resena.esVegetariana) {
                onResenaChange(resena.copy(esVegetariana = it))
            }
            CasillaComponent(stringResource(R.string.label_sin_gluten), resena.esSinGluten) {
                onResenaChange(resena.copy(esSinGluten = it))
            }
            CasillaComponent(stringResource(R.string.label_picante), resena.esPicante) {
                onResenaChange(resena.copy(esPicante = it))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // SWITCH "ME GUSTA"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(R.string.label_me_gusta), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = resena.meGusta,
                onCheckedChange = { onResenaChange(resena.copy(meGusta = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = RojoGastro, checkedTrackColor = RojoGastro.copy(alpha = 0.5f))
            )
        }

        if (resena.meGusta) {
            Text(stringResource(R.string.msg_te_gusta_tapa), color = MaterialTheme.colorScheme.primary)
        }

        // DESCUENTO ESTUDIANTE
        CasillaComponent(stringResource(R.string.label_descuento), resena.descuentoEstudiante) {
            onResenaChange(resena.copy(descuentoEstudiante = it))
        }

        // CAMPO DE TEXTO (COMENTARIO TAPA)
        OutlinedTextField(
            value = resena.comentario,
            onValueChange = { onResenaChange(resena.copy(comentario = it)) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.hint_comentario)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // BOTONES: LIMPIAR / PUBLICAR RESEÑA
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onLimpiarClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = LilaGastro)
            ) {
                Text(text = stringResource(R.string.btn_limpiar), color = Color.Black)
            }

            Button(
                onClick = onPublicarClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = RojoGastro)
            ) {
                Text(
                    text = stringResource(if (esActualizacion) R.string.btn_actualizar else R.string.btn_publicar),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun CasillaComponent(texto: String, marcada: Boolean, onCambio: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = marcada, onCheckedChange = onCambio)
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}