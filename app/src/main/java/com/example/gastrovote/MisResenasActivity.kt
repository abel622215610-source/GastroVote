package com.example.gastrovote

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.AvisoLogrosComponent
import com.example.gastrovote.ui.components.BarraSuperiorComponent
import com.example.gastrovote.ui.components.DialogoConfirmacionComponent
import com.example.gastrovote.ui.components.TarjetaResenaComponent
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.MisResenasViewModel
import com.example.gastrovote.util.Claves

class MisResenasActivity : ComponentActivity() {

    private val viewModel: MisResenasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroVoteTheme {
                PantallaMisResenas(
                    viewModel = viewModel,
                    onAtras = { finish() },
                    onEditar = { idResena -> editar(idResena) }
                )
            }
        }
    }

    private fun editar(idResena: Long) {
        val intent = Intent(this, ResenaActivity::class.java)
        intent.putExtra(Claves.EXTRA_ID_RESENA, idResena)
        startActivity(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMisResenas(
    viewModel: MisResenasViewModel,
    onAtras: () -> Unit,
    onEditar: (Long) -> Unit
) {
    val context = LocalContext.current
    val bares by viewModel.bares.collectAsState()
    val resenas by viewModel.resenas.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val logros by viewModel.logrosNuevos.collectAsState()

    val textoTodos = stringResource(R.string.e3_todos_los_bares)
    val msgBorrada = stringResource(R.string.e3_resena_borrada)
    var desplegado by remember { mutableStateOf(false) }
    val seleccionado = bares.firstOrNull { it.bar.id == filtro }?.bar?.nombre ?: textoTodos

    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(R.string.e3_mis_resenas), onAtrasClick = onAtras) }
    ) { margen ->
        Column(modifier = Modifier.fillMaxSize().padding(margen)) {

            // FILTRO POR BAR: "Todos los bares" y los bares leídos de la base de datos
            ExposedDropdownMenuBox(
                expanded = desplegado,
                onExpandedChange = { desplegado = it },
                modifier = Modifier.padding(16.dp)
            ) {
                OutlinedTextField(
                    value = seleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.e3_filtrar_por_bar)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = desplegado) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = desplegado, onDismissRequest = { desplegado = false }) {
                    DropdownMenuItem(
                        text = { Text(textoTodos) },
                        onClick = { viewModel.filtrarPor(null); desplegado = false }
                    )
                    bares.forEach { resumen ->
                        DropdownMenuItem(
                            text = { Text(resumen.bar.nombre) },
                            onClick = { viewModel.filtrarPor(resumen.bar.id); desplegado = false }
                        )
                    }
                }
            }

            if (resenas.isEmpty()) {
                Text(
                    text = stringResource(R.string.e3_sin_resenas),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 8.dp)) {
                    items(resenas, key = { it.resena.id }) { item ->
                        TarjetaResenaComponent(
                            resena = item.resena,
                            nombreBar = item.nombreBar,
                            onEditar = { onEditar(item.resena.id) },
                            onBorrar = { viewModel.pedirBorrado(item.resena) }
                        )
                    }
                }
            }
        }
    }

    // CONFIRMACIÓN AL BORRAR
    if (viewModel.resenaABorrar != null) {
        DialogoConfirmacionComponent(
            titulo = stringResource(R.string.e3_borrar_titulo),
            mensaje = stringResource(R.string.e3_borrar_mensaje),
            textoConfirmar = stringResource(R.string.e3_borrar_si),
            onConfirmar = {
                viewModel.confirmarBorrado()
                Toast.makeText(context, msgBorrada, Toast.LENGTH_SHORT).show()
            },
            onCancelar = { viewModel.cancelarBorrado() }
        )
    }

    AvisoLogrosComponent(logros, onCerrar = { viewModel.cerrarAvisoLogro() })
}
