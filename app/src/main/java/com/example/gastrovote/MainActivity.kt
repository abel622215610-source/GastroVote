package com.example.gastrovote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.*
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel

// PANTALLA PROVISIONAL: sirve solo para comprobar que el nuevo modelo y el ViewModel funcionan.

class MainActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroVoteTheme {
                PantallaProvisional(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.recargar()
    }
}

@Composable
fun PantallaProvisional(viewModel: GastroViewModel) {
    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(R.string.app_name)) }
    ) { margen ->
        Column(
            modifier = Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState())
        ) {
            CabeceraComponent()
            ProgresoRutaComponent(viewModel.progreso, viewModel.bares.size, Modifier.padding(16.dp))
            Text(stringResource(viewModel.conexion.mensaje), modifier = Modifier.padding(horizontal = 16.dp))
            viewModel.bares.forEach { bar ->
                FilaBarComponent(
                    bar = bar,
                    esFavorito = bar.id in viewModel.favoritos,
                    reseniado = bar.id in viewModel.resenas,
                    onClick = { }
                )
            }
        }
    }
}