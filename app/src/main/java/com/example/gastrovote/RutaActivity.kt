package com.example.gastrovote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.BarraSuperiorComponent
import com.example.gastrovote.ui.components.ProgresoRutaComponent
import com.example.gastrovote.ui.components.TarjetaBarComponent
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
                PantallaRuta(
                    viewModel = viewModel,
                    onAtras = { finish() },
                    onBarClick = { idBar -> abrirFicha(idBar) }
                )
            }
        }
    }

    // Intent explícito con el id del bar como extra
    private fun abrirFicha(idBar: Int) {
        val intent = Intent(this, DetalleBarActivity::class.java)
        intent.putExtra(Claves.EXTRA_ID_BAR, idBar)
        startActivity(intent)
    }
}

@Composable
fun PantallaRuta(
    viewModel: GastroViewModel,
    onAtras: () -> Unit,
    onBarClick: (Int) -> Unit
) {
    // La pantalla está suscrita a la base de datos: si cambia algo, se recompone sola
    val bares by viewModel.bares.collectAsState()
    val progreso by viewModel.progreso.collectAsState()

    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(R.string.e2_titulo_la_ruta), onAtrasClick = onAtras) }
    ) { margen ->
        Column(modifier = Modifier.fillMaxSize().padding(margen)) {
            ProgresoRutaComponent(
                progreso = progreso,
                total = bares.size,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            // LazyColumn solo dibuja las tarjetas que se ven. key = id para no confundirlas al cambiar
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(bares, key = { it.bar.id }) { resumen ->
                    TarjetaBarComponent(
                        resumen = resumen,
                        onClick = { onBarClick(resumen.bar.id) }
                    )
                }
            }
        }
    }
}
