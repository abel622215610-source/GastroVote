package com.example.gastrovote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.*
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel
import com.example.gastrovote.util.IntentsExternos
import com.example.gastrovote.util.Notificaciones
import com.example.gastrovote.util.Recordatorio


// PANTALLA DE INICIO.
class MainActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Notificaciones.crearCanal(this)
        Recordatorio.programar(this)
        setContent {
            GastroVoteTheme {
                PantallaInicio(
                    viewModel = viewModel,
                    onVerRuta = {startActivity(Intent(this, RutaActivity::class.java))},
                    onMisResenas = {startActivity(Intent(this, MisResenasActivity::class.java))},
                    onFavoritos = {startActivity(Intent(this, FavoritosActivity::class.java))},
                    onLogros = {startActivity(Intent(this, LogrosActivity::class.java))},
                    onAjustes = {startActivity(Intent(this, AjustesActivity::class.java))}
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.recargar()
    }
}

@Composable
fun PantallaInicio(
    viewModel: GastroViewModel,
    onVerRuta: () -> Unit,
    onMisResenas: () -> Unit,
    onFavoritos: () -> Unit,
    onLogros: () -> Unit,
    onAjustes: () -> Unit
) {
    val context = LocalContext.current
    var menuAbierto by remember { mutableStateOf(false) }
    var mostrarAcercaDe by rememberSaveable { mutableStateOf(false) }
    val textoCompartir = stringResource(R.string.e2_compartir_app)
    val progreso by viewModel.progreso.collectAsState()
    val totalBares by viewModel.totalBares.collectAsState()

    Scaffold(
        topBar = {
            BarraSuperiorComponent(
                titulo = stringResource(R.string.app_name),
                acciones = {
                    IconButton(onClick = { menuAbierto = true }) {
                        Icon(Icons.Default.MoreVert, stringResource(R.string.e2_menu))
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.e3_mis_resenas)) },
                            onClick = { menuAbierto = false; onMisResenas() }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.e3_favoritos)) },
                            onClick = { menuAbierto = false; onFavoritos() }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.e3_mis_logros)) },
                            onClick = { menuAbierto = false; onLogros() }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.e2_ajustes)) },
                            onClick = { menuAbierto = false; onAjustes() }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.e2_acerca_de)) },
                            onClick = { menuAbierto = false; mostrarAcercaDe = true }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.e2_compartir_gastrovote)) },
                            onClick = { menuAbierto = false; IntentsExternos.compartir(context, textoCompartir) }
                        )
                    }
                }
            )
        }
    ) { margen ->
        Column(
            modifier = Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState())
        ) {
            CabeceraComponent()

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val nombre = viewModel.nombreUsuario.trim()
                Text(
                    text = if (nombre.isEmpty()) stringResource(R.string.e2_saludo_sin_nombre)
                    else stringResource(R.string.e2_saludo, nombre),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(stringResource(R.string.titulo_ruta), style = MaterialTheme.typography.titleMedium)

                ProgresoRutaComponent(progreso, totalBares)

                Text(stringResource(viewModel.conexion.mensaje))

                Button(
                    onClick = onVerRuta,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RojoGastro)
                ) {
                    Text(stringResource(R.string.e2_ver_ruta), color = Color.White)
                }
            }
        }
    }

    if (mostrarAcercaDe) {
        DialogoAcercaDe(onCerrar = { mostrarAcercaDe = false })
    }
}

@Composable
fun DialogoAcercaDe(onCerrar: () -> Unit) {
    val context = LocalContext.current
    val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(R.string.app_name)) },
        text = {
            Column {
                Text(stringResource(R.string.e2_version, version))
                Text(stringResource(R.string.e2_autor, stringResource(R.string.e2_nombre_autor)))
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text(stringResource(R.string.e2_cerrar)) }
        }
    )
}