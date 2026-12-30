package com.example.gastrovote

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.data.ResultadoResena
import com.example.gastrovote.ui.components.*
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.ResenaViewModel
import com.example.gastrovote.util.Claves

class ResenaActivity : ComponentActivity() {

    private val viewModel: ResenaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val idBar = intent.getIntExtra(Claves.EXTRA_ID_BAR, 0)
        val idResena = intent.getLongExtra(Claves.EXTRA_ID_RESENA, 0L)
        if (idBar == 0 && idResena == 0L) {
            finish()
            return
        }
        viewModel.iniciar(idBar, idResena)

        setContent {
            GastroVoteTheme {
                PantallaResena(
                    viewModel = viewModel,
                    onPublicar = { publicar() },
                    onTerminada = { terminar(it) },
                    onSalir = { finish() }
                )
            }
        }
    }

    private fun publicar() {
        if (viewModel.borrador.estrellas == 0) {
            Toast.makeText(this, R.string.toast_error_estrellas, Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.publicar()   // se guarda en la base de datos, en segundo plano
    }

    private fun terminar(resultado: ResultadoResena) {
        val mensaje = if (viewModel.esActualizacion) R.string.toast_resena_actualizada
        else R.string.toast_resena_publicada
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()

        val datos = Intent()
            .putExtra(Claves.EXTRA_PROGRESO, resultado.progreso)
            .putExtra(Claves.EXTRA_TOTAL_BARES, resultado.total)
            .putExtra(Claves.EXTRA_RUTA_COMPLETADA, resultado.rutaCompletada)
        setResult(Activity.RESULT_OK, datos)
        finish()
    }
}

@Composable
fun PantallaResena(
    viewModel: ResenaViewModel,
    onPublicar: () -> Unit,
    onTerminada: (ResultadoResena) -> Unit,
    onSalir: () -> Unit
) {
    val bar = viewModel.bar
    val resultado = viewModel.resultado
    val logros by viewModel.logrosNuevos.collectAsState()

    val intentarSalir: () -> Unit = {
        if (viewModel.hayCambios) {
            viewModel.mostrarDialogoDescartar = true
        } else {
            onSalir()
        }
    }
    // Botón "atrás" del sistema
    BackHandler { intentarSalir() }

    // Cuando la reseña se ha guardado: si hay logros que anunciar, se espera a que
    // el usuario cierre el diálogo antes de volver a la ficha
    LaunchedEffect(resultado, logros.isEmpty()) {
        if (resultado != null && logros.isEmpty()) onTerminada(resultado)
    }
    LaunchedEffect(viewModel.noEncontrado) {
        if (viewModel.noEncontrado) onSalir()
    }

    val titulo = if (viewModel.esActualizacion) R.string.e3_titulo_editar_resena
    else R.string.e2_titulo_nueva_resena

    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(titulo), onAtrasClick = intentarSalir) }
    ) { margen ->
        if (bar != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(margen)
                    .consumeWindowInsets(margen)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    "${bar.tapa} · ${bar.nombre}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                FormularioComponent(
                    resena = viewModel.borrador,
                    onResenaChange = { viewModel.cambiar(it) },
                    esActualizacion = viewModel.esActualizacion,
                    onLimpiarClick = { viewModel.mostrarDialogoLimpiar = true },
                    onPublicarClick = onPublicar
                )
            }
        }
    }

    if (viewModel.mostrarDialogoLimpiar) {
        DialogoConfirmacionComponent(
            titulo = stringResource(R.string.dialogo_titulo),
            mensaje = stringResource(R.string.dialogo_mensaje),
            textoConfirmar = stringResource(R.string.dialogo_btn_si),
            onConfirmar = { viewModel.limpiar() },
            onCancelar = { viewModel.mostrarDialogoLimpiar = false }
        )
    }

    if (viewModel.mostrarDialogoDescartar) {
        DialogoConfirmacionComponent(
            titulo = stringResource(R.string.e2_descartar_titulo),
            mensaje = stringResource(R.string.e2_descartar_mensaje),
            textoConfirmar = stringResource(R.string.e2_descartar_si),
            onConfirmar = { viewModel.mostrarDialogoDescartar = false; onSalir() },
            onCancelar = { viewModel.mostrarDialogoDescartar = false }
        )
    }
    AvisoLogrosComponent(logros, onCerrar = { viewModel.cerrarAvisoLogro() })
}
