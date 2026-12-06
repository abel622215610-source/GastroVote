package com.example.gastrovote

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.model.Bar
import com.example.gastrovote.model.Resena
import com.example.gastrovote.ui.components.*
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel
import com.example.gastrovote.util.Claves
import com.example.gastrovote.util.IntentsExternos
import com.example.gastrovote.util.Notificaciones
import com.example.gastrovote.util.TipoConexion

class DetalleBarActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()
    private var posicion = -1

    private val lanzadorResena = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val resena = Resena.desdeJson(resultado.data?.getStringExtra(Claves.EXTRA_RESENA))
            val bar = viewModel.bares.getOrNull(posicion)
            if (resena != null && bar != null) {
                viewModel.guardarResena(bar.id, resena)
                avisarPublicacion()
            }
        }
    }

    private val lanzadorPermiso = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            enviarNotificaciones()
        } else {
            Toast.makeText(this, R.string.e2_permiso_denegado, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        posicion = intent.getIntExtra(Claves.EXTRA_POSICION_BAR, -1)
        val bar = viewModel.bares.getOrNull(posicion)
        if (bar == null) {      // extra ausente o incorrecto
            finish()
            return
        }

        setContent {
            GastroVoteTheme {
                PantallaDetalle(
                    bar = bar,
                    viewModel = viewModel,
                    onAtras = { finish() },
                    onEscribirResena = { abrirResena(bar) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.recargar()
    }

    private fun abrirResena(bar: Bar) {
        val intent = Intent(this, ResenaActivity::class.java)
        intent.putExtra(Claves.EXTRA_POSICION_BAR, posicion)
        // Si ya hay reseña se envía para poder modificarla
        viewModel.resenas[bar.id]?.let { intent.putExtra(Claves.EXTRA_RESENA, it.aJson()) }
        lanzadorResena.launch(intent)
    }

    private fun avisarPublicacion() {
        if (!viewModel.notificacionesActivas) return
        if (Notificaciones.faltaPermiso(this)) {
            lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enviarNotificaciones()
        }
    }

    private fun enviarNotificaciones() {
        Notificaciones.resenaPublicada(this, viewModel.progreso, viewModel.bares.size)
        if (viewModel.rutaRecienCompletada) {
            Notificaciones.rutaCompletada(this)
            viewModel.rutaRecienCompletada = false
        }
    }

}

@Composable
fun PantallaDetalle(
    bar: Bar,
    viewModel: GastroViewModel,
    onAtras: () -> Unit,
    onEscribirResena: () -> Unit
) {
    val context = LocalContext.current
    val msgAnadido = stringResource(R.string.toast_favorito_anadido)
    val msgQuitado = stringResource(R.string.toast_favorito_quitado)
    val textoCompartir = stringResource(R.string.e2_compartir_tapa, bar.nombreTapa, bar.nombreBar)
    val resena = viewModel.resenas[bar.id]
    val hayConexion = viewModel.conexion != TipoConexion.SIN_CONEXION

    Scaffold(
        topBar = { BarraSuperiorComponent(bar.nombreBar, onAtrasClick = onAtras) }
    ) { margen ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FichaBarComponent(
                bar = bar,
                esFavorito = bar.id in viewModel.favoritos,
                onFavoritoClick = {
                    val anadido = viewModel.alternarFavorito(bar.id)
                    val mensaje = if (anadido) msgAnadido else msgQuitado
                    Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                }
            )

            Text("${bar.direccion} · ${bar.telefono}")
            Text(stringResource(viewModel.conexion.mensaje), style = MaterialTheme.typography.bodySmall)

            BotonesAccionComponent(
                webDisponible = hayConexion,
                onLlamar = { IntentsExternos.llamar(context, bar.telefono) },
                onWeb = { IntentsExternos.abrirWeb(context, bar.web) },
                onComoLlegar = { IntentsExternos.comoLlegar(context, bar.direccion) },
                onCompartir = { IntentsExternos.compartir(context, textoCompartir) }
            )

            Text(
                stringResource(R.string.etiqueta_tu_resena),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (resena != null) {
                ResumenResenaComponent(bar, resena)
            } else {
                Text(stringResource(R.string.e2_sin_resena))
            }

            Button(
                onClick = onEscribirResena,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = RojoGastro)
            ) {
                Text(stringResource(R.string.e2_escribir_resena), color = Color.White)
            }
        }
    }
}
