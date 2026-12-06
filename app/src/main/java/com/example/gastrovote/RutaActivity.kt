package com.example.gastrovote

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.BarraSuperiorComponent
import com.example.gastrovote.ui.components.FilaBarComponent
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel
import com.example.gastrovote.util.Claves

class RutaActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroVoteTheme {
                Scaffold(
                    topBar = {
                        BarraSuperiorComponent(stringResource(R.string.e2_titulo_la_ruta), onAtrasClick = { finish() })
                    }
                ) { margen ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(margen)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp)
                    ) {
                        // Las filas se generan por código a partir del catálogo
                        viewModel.bares.forEachIndexed { posicion, bar ->
                            FilaBarComponent(
                                bar = bar,
                                esFavorito = bar.id in viewModel.favoritos,
                                reseniado = bar.id in viewModel.resenas,
                                onClick = { abrirFicha(posicion) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.recargar()
    }

    // Intent explícito con la posición del bar como extra
    private fun abrirFicha(posicion: Int) {
        Toast.makeText(this, "Bar número $posicion", Toast.LENGTH_SHORT).show()
    }
}
