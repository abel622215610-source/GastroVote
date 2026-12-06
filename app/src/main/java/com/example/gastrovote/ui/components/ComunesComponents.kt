package com.example.gastrovote.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.R

val RojoGastro = Color(0xFFb23a1e)
val LilaGastro = Color(0xFFd8cbe8)
val AmarilloEstrella = Color(0xFFFFC107)

// BARRA SUPERIOR común a todas las pantallas
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperiorComponent(
    titulo: String,
    onAtrasClick: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            if (onAtrasClick != null) {
                IconButton(onClick = onAtrasClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.e2_atras)
                    )
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = RojoGastro,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

// BARRA DE PROGRESO DE LA RUTA
@Composable
fun ProgresoRutaComponent(progreso: Int, total: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.formato_progreso_ruta, progreso, total),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { if (total > 0) progreso.toFloat() / total else 0f },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = RojoGastro,
            trackColor = Color.LightGray
        )
    }
}

// DIÁLOGO DE CONFIRMACIÓN (limpiar y descartar)
@Composable
fun DialogoConfirmacionComponent(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text(textoConfirmar, color = RojoGastro) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text(stringResource(R.string.dialogo_btn_cancelar)) }
        }
    )
}
