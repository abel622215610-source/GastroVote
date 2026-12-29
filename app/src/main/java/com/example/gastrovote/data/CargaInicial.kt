package com.example.gastrovote.data

import android.content.Context
import androidx.room.withTransaction
import com.example.gastrovote.R
import com.example.gastrovote.data.db.Bar
import com.example.gastrovote.data.db.GastroVoteDatabase
import com.example.gastrovote.data.db.Logro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

// Rellena la base de datos la primera vez que se abre la app
object CargaInicial {

    suspend fun cargarSiHaceFalta(context: Context, baseDatos: GastroVoteDatabase) {
        // Leer un fichero y escribir en la base de datos es lento: se hace fuera del hilo principal
        withContext(Dispatchers.IO) {
            val dao = baseDatos.dao()
            if (dao.contarBares() == 0) {
                val bares = leerBaresJson(context)
                val logros = logrosIniciales(context)
                // Todo o nada: si falla algo, no queda la base de datos a medias
                baseDatos.withTransaction {
                    dao.insertarBares(bares)
                    dao.insertarLogros(logros)
                }
            }
        }
    }

    private fun leerBaresJson(context: Context): List<Bar> {
        val texto = context.assets.open("bares.json").bufferedReader().use { it.readText() }
        val array = JSONArray(texto)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            Bar(
                o.getInt("id"), o.getString("nombre"), o.getString("tapa"),
                o.getString("descripcion"), o.getDouble("precio"), o.getString("direccion"),
                o.getString("telefono"), o.getString("web"), favorito = false
            )
        }
    }

    // Los 4 logros
    private fun logrosIniciales(context: Context): List<Logro> = listOf(
        Logro(
            Logro.PRIMER_BOCADO,
            context.getString(R.string.e3_logro_primer_bocado_nombre),
            context.getString(R.string.e3_logro_primer_bocado_desc)
        ),
        Logro(
            Logro.CRITICO_GASTRONOMICO,
            context.getString(R.string.e3_logro_critico_nombre),
            context.getString(R.string.e3_logro_critico_desc)
        ),
        Logro(
            Logro.CORAZON_TAPERO,
            context.getString(R.string.e3_logro_corazon_nombre),
            context.getString(R.string.e3_logro_corazon_desc)
        ),
        Logro(
            Logro.RUTA_COMPLETADA,
            context.getString(R.string.e3_logro_ruta_nombre),
            context.getString(R.string.e3_logro_ruta_desc)
        )
    )
}
