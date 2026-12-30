package com.example.gastrovote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.gastrovote.R
import com.example.gastrovote.data.db.Logro
import com.example.gastrovote.util.formatearFecha

private val VerdeFecha = Color(0xFF2E7D32)

private fun iconoDeLogro(idLogro: Int): ImageVector = when (idLogro) {
    Logro.CRITICO_GASTRONOMICO -> Icons.Default.Star
    Logro.CORAZON_TAPERO -> Icons.Default.Favorite
    Logro.RUTA_COMPLETADA -> Icons.Default.Flag
    else -> Icons.Default.Check
}

// TARJETA DE UN LOGRO
@Composable
fun TarjetaLogroComponent(logro: Logro, modifier: Modifier = Modifier) {
    val conseguido = logro.conseguido

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (conseguido) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(if (conseguido) RojoGastro else Color.Gray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoDeLogro(logro.id),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = logro.nombre,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = logro.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (conseguido && logro.fecha != null) formatearFecha(logro.fecha)
                else stringResource(R.string.e3_logro_pendiente),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = if (conseguido) VerdeFecha else Color.Gray
            )
        }
    }
}

// DIÁLOGO QUE ANUNCIA UN LOGRO. Si hay varios, se muestran de uno en uno
@Composable
fun AvisoLogrosComponent(logros: List<Logro>, onCerrar: () -> Unit) {
    val logro = logros.firstOrNull() ?: return

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(R.string.e3_logro_aviso_titulo)) },
        text = {
            Column {
                Text(logro.nombre, fontWeight = FontWeight.Bold)
                Text(logro.descripcion)
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text(stringResource(R.string.e2_cerrar)) }
        }
    )
}
