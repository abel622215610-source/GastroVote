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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.model.Bar
import com.example.gastrovote.model.Resena
import com.example.gastrovote.ui.components.*
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel
import com.example.gastrovote.ui.viewmodel.ResenaViewModel
import com.example.gastrovote.util.Claves

class ResenaActivity : ComponentActivity() {

    private val gastroViewModel: GastroViewModel by viewModels()
    private val resenaViewModel: ResenaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val bar = gastroViewModel.bares.getOrNull(intent.getIntExtra(Claves.EXTRA_POSICION_BAR, -1))
        if (bar == null) {
            finish()
            return
        }
        resenaViewModel.iniciar(Resena.desdeJson(intent.getStringExtra(Claves.EXTRA_RESENA)))

        setContent {
            GastroVoteTheme {
                PantallaResena(
                    bar = bar,
                    viewModel = resenaViewModel,
                    onPublicar = { publicar() },
                    onSalir = { finish() }
                )
            }
        }
    }

    private fun publicar() {
        val resena = resenaViewModel.resena
        if (resena.estrellas == 0) {
            Toast.makeText(this, R.string.toast_error_estrellas, Toast.LENGTH_SHORT).show()
            return
        }
        val datos = Intent().putExtra(Claves.EXTRA_RESENA, resena.aJson())
        setResult(Activity.RESULT_OK, datos)

        val mensaje = if (resenaViewModel.esActualizacion) R.string.toast_resena_actualizada
        else R.string.toast_resena_publicada
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        finish()
    }
}

@Composable
fun PantallaResena(
    bar: Bar,
    viewModel: ResenaViewModel,
    onPublicar: () -> Unit,
    onSalir: () -> Unit
) {
    val intentarSalir: () -> Unit = {
        if (viewModel.hayCambios) {
            viewModel.mostrarDialogoDescartar = true
        } else {
            onSalir()
        }
    }
    // Botón "atrás" del sistema
    BackHandler { intentarSalir() }

    Scaffold(
        topBar = {
            BarraSuperiorComponent(stringResource(R.string.e2_titulo_nueva_resena), onAtrasClick = intentarSalir)
        }
    ) { margen ->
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
                "${bar.nombreTapa} · ${bar.nombreBar}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            FormularioComponent(
                resena = viewModel.resena,
                onResenaChange = { viewModel.cambiar(it) },
                esActualizacion = viewModel.esActualizacion,
                onLimpiarClick = { viewModel.mostrarDialogoLimpiar = true },
                onPublicarClick = onPublicar
            )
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
}
