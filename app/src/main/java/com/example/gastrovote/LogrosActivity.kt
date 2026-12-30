package com.example.gastrovote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.BarraSuperiorComponent
import com.example.gastrovote.ui.components.TarjetaLogroComponent
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel

class LogrosActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroVoteTheme {
                PantallaLogros(viewModel, onAtras = { finish() })
            }
        }
    }
}

@Composable
fun PantallaLogros(viewModel: GastroViewModel, onAtras: () -> Unit) {
    val logros by viewModel.logros.collectAsState()
    val conseguidos = logros.count { it.conseguido }

    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(R.string.e3_mis_logros), onAtrasClick = onAtras) }
    ) { margen ->
        Column(modifier = Modifier.fillMaxSize().padding(margen)) {
            Text(
                text = stringResource(R.string.e3_logros_conseguidos, conseguidos, logros.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            // Cuadrícula de 2 columnas
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(logros, key = { it.id }) { logro ->
                    TarjetaLogroComponent(logro)
                }
            }
        }
    }
}
