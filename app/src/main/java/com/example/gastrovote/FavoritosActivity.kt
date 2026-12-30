package com.example.gastrovote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.BarraSuperiorComponent
import com.example.gastrovote.ui.components.TarjetaBarComponent
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel
import com.example.gastrovote.util.Claves

class FavoritosActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroVoteTheme {
                PantallaFavoritos(
                    viewModel = viewModel,
                    onAtras = { finish() },
                    onBarClick = { idBar -> abrirFicha(idBar) }
                )
            }
        }
    }

    private fun abrirFicha(idBar: Int) {
        val intent = Intent(this, DetalleBarActivity::class.java)
        intent.putExtra(Claves.EXTRA_ID_BAR, idBar)
        startActivity(intent)
    }
}

@Composable
fun PantallaFavoritos(
    viewModel: GastroViewModel,
    onAtras: () -> Unit,
    onBarClick: (Int) -> Unit
) {
    val favoritos by viewModel.favoritos.collectAsState()

    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(R.string.e3_favoritos), onAtrasClick = onAtras) }
    ) { margen ->
        if (favoritos.isEmpty()) {
            Text(
                text = stringResource(R.string.e3_sin_favoritos),
                modifier = Modifier.padding(margen).padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(margen),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(favoritos, key = { it.bar.id }) { resumen ->
                    TarjetaBarComponent(
                        resumen = resumen,
                        onClick = { onBarClick(resumen.bar.id) }
                    )
                }
            }
        }
    }
}
