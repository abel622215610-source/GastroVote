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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.data.Preferencias
import com.example.gastrovote.ui.components.*
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.AvisoPublicacion
import com.example.gastrovote.ui.viewmodel.DetalleBarViewModel
import com.example.gastrovote.util.Claves
import com.example.gastrovote.util.IntentsExternos
import com.example.gastrovote.util.Notificaciones
import com.example.gastrovote.util.TipoConexion

class DetalleBarActivity : ComponentActivity() {

    private val viewModel: DetalleBarViewModel by viewModels()

    private val lanzadorResena = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val datos = resultado.data
            viewModel.avisoPendiente = AvisoPublicacion(
                progreso = datos?.getIntExtra(Claves.EXTRA_PROGRESO, 0) ?: 0,
                total = datos?.getIntExtra(Claves.EXTRA_TOTAL_BARES, 0) ?: 0,
                rutaCompletada = datos?.getBooleanExtra(Claves.EXTRA_RUTA_COMPLETADA, false)
                    ?: false
            )
            avisarPublicacion()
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

        val idBar = intent.getIntExtra(Claves.EXTRA_ID_BAR, 0)
        if (idBar == 0) {
            finish()
            return
        }
        viewModel.cargarBar(idBar)

        setContent {
            GastroVoteTheme {
                PantallaDetalle(
                    viewModel = viewModel,
                    onAtras = { finish() },
                    onEscribirResena = { abrirResena(idBar) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.actualizarConexion()
    }

    private fun abrirResena(idBar: Int) {
        val intent = Intent(this, ResenaActivity::class.java)
        intent.putExtra(Claves.EXTRA_ID_BAR, idBar)
        lanzadorResena.launch(intent)
    }

    private fun avisarPublicacion() {
        if (!Preferencias(this).notificacionesActivas) {
            viewModel.avisoPendiente = null
            return
        }
        if (Notificaciones.faltaPermiso(this)) {
            lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enviarNotificaciones()
        }
    }

    private fun enviarNotificaciones() {
        val aviso = viewModel.avisoPendiente ?: return
        viewModel.avisoPendiente = null
        Notificaciones.resenaPublicada(this, aviso.progreso, aviso.total)
        if (aviso.rutaCompletada) {
            Notificaciones.rutaCompletada(this)
        }
    }

}

@Composable
fun PantallaDetalle(
    viewModel: DetalleBarViewModel,
    onAtras: () -> Unit,
    onEscribirResena: () -> Unit
) {
    val context = LocalContext.current
    val barConResenas by viewModel.barConResenas.collectAsState()
    val media by viewModel.media.collectAsState()
    val logros by viewModel.logrosNuevos.collectAsState()

    val msgAnadido = stringResource(R.string.toast_favorito_anadido)
    val msgQuitado = stringResource(R.string.toast_favorito_quitado)
    val bar = barConResenas?.bar
    val resenas = barConResenas?.resenas.orEmpty().sortedByDescending { it.fecha }
    val hayConexion = viewModel.conexion != TipoConexion.SIN_CONEXION

    Scaffold(
        topBar = { BarraSuperiorComponent(bar?.nombre.orEmpty(), onAtrasClick = onAtras) }
    ) { margen ->
        if (bar != null) {
            val textoCompartir = stringResource(R.string.e2_compartir_tapa, bar.tapa, bar.nombre)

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
                    media = media,
                    onFavoritoClick = {
                        viewModel.cambiarFavorito(bar)
                        val mensaje = if (!bar.favorito) msgAnadido else msgQuitado
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                )

                Text("${bar.direccion} · ${bar.telefono}")
                Text(
                    stringResource(viewModel.conexion.mensaje),
                    style = MaterialTheme.typography.bodySmall
                )

                BotonesAccionComponent(
                    webDisponible = hayConexion,
                    onLlamar = { IntentsExternos.llamar(context, bar.telefono) },
                    onWeb = { IntentsExternos.abrirWeb(context, bar.web) },
                    onComoLlegar = { IntentsExternos.comoLlegar(context, bar.direccion) },
                    onCompartir = { IntentsExternos.compartir(context, textoCompartir) }
                )

                Text(
                    stringResource(R.string.e3_tus_resenas),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (resenas.isEmpty()) {
                    Text(stringResource(R.string.e2_sin_resena))
                } else {
                    resenas.forEach { resena -> TarjetaResenaComponent(resena) }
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
    AvisoLogrosComponent(logros, onCerrar = { viewModel.cerrarAvisoLogro() })
}
