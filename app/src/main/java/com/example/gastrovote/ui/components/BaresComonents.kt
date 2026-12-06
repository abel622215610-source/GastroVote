package com.example.gastrovote.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.R
import com.example.gastrovote.model.Bar
import kotlin.math.roundToInt

// Banner del inicio
@Composable
fun CabeceraComponent(modifier: Modifier = Modifier) {
   Image(
       painter = painterResource(id = R.drawable.banner_tapas),
       contentDescription = stringResource(R.string.e2_banner),
       modifier = modifier.fillMaxWidth().height(140.dp),
       contentScale = ContentScale.Crop
   )
}

// FILA DE LA PANTALLA "LA RUTA"
@Composable
fun FilaBarComponent(
    bar: Bar,
    esFavorito: Boolean,
    reseniado: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(bar.nombreBar, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(bar.nombreTapa, style = MaterialTheme.typography.bodySmall)
            }
            if (esFavorito) {
                Icon(Icons.Default.Favorite, stringResource(R.string.e2_favorito), tint = RojoGastro)
            }
            if (reseniado) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.Check, stringResource(R.string.e2_reseniado), tint = RojoGastro)
            }
        }
    }
}
// FICHA DEL BAR (TARJETA)
@Composable
fun FichaBarComponent(
    bar: Bar,
    esFavorito: Boolean,
    onFavoritoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            // Fila superior: Nombre de la Tapa y Botón de Favorito
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bar.nombreTapa,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                // Botón de favorito
                IconButton(onClick = onFavoritoClick) {
                    Icon(
                        imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(R.string.e2_favorito),
                        tint = if (esFavorito) RojoGastro else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Descripción de la tapa
            Text(
                text = bar.descripcionTapa,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Fila inferior: Precio y Estrellas estáticas de valoración media
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.e2_precio, bar.precioBase),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row {val estrellas = bar.puntuacionMedia.roundToInt()
                    repeat(5) { index ->
                        Icon(
                            imageVector = if (index < estrellas) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = AmarilloEstrella,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// Los cuatro intents implicitos
@Composable
fun BotonesAccionComponent(
    webDisponible: Boolean,
    onLlamar: () -> Unit,
    onWeb: () -> Unit,
    onComoLlegar: () -> Unit,
    onCompartir: () -> Unit
) {
    val colores = ButtonDefaults.buttonColors(
        containerColor = LilaGastro,
        contentColor = androidx.compose.ui.graphics.Color.Black
    )
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLlamar, colors = colores, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.e2_btn_llamar))
            }
            Button(onClick = onWeb, enabled = webDisponible, colors = colores, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.e2_btn_web))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onComoLlegar, colors = colores, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.e2_btn_como_llegar))
            }
            Button(onClick = onCompartir, colors = colores, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.e2_btn_compartir))
            }
        }
    }
}