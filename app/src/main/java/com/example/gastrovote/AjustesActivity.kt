package com.example.gastrovote

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.gastrovote.ui.components.BarraSuperiorComponent
import com.example.gastrovote.ui.theme.GastroVoteTheme
import com.example.gastrovote.ui.viewmodel.GastroViewModel
import com.example.gastrovote.util.Notificaciones
import com.example.gastrovote.util.Recordatorio

class AjustesActivity : ComponentActivity() {

    private val viewModel: GastroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastroVoteTheme {
                PantallaAjustes(viewModel, onAtras = { finish() })
            }
        }
    }
}

@Composable
fun PantallaAjustes(viewModel: GastroViewModel, onAtras: () -> Unit) {
    val context = LocalContext.current
    val msgDenegado = stringResource(R.string.e2_permiso_denegado)
    val msgLanzado = stringResource(R.string.e3_recordatorio_lanzado)

    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        viewModel.cambiarNotificaciones(concedido)
        if (!concedido) Toast.makeText(context, msgDenegado, Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        topBar = { BarraSuperiorComponent(stringResource(R.string.e2_ajustes), onAtrasClick = onAtras) }
    ) { margen ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Se guarda según se escribe
            OutlinedTextField(
                value = viewModel.nombreUsuario,
                onValueChange = { viewModel.cambiarNombre(it) },
                label = { Text(stringResource(R.string.e2_nombre_usuario)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.e2_activar_notificaciones), modifier = Modifier.weight(1f))
                Switch(
                    checked = viewModel.notificacionesActivas,
                    onCheckedChange = { activar ->
                        if (activar && Notificaciones.faltaPermiso(context)) {
                            lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.cambiarNotificaciones(activar)
                        }
                    }
                )
            }

            // Lanza el recordatorio una sola vez y ahora mismo, sin esperar un día
            OutlinedButton(
                onClick = {
                    Recordatorio.probar(context)
                    Toast.makeText(context, msgLanzado, Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.e3_probar_recordatorio))
            }
        }
    }
}
