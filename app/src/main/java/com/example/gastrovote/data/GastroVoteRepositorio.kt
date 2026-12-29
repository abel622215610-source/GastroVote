package com.example.gastrovote.data

import android.content.Context
import android.util.Log
import com.example.gastrovote.data.db.Bar
import com.example.gastrovote.data.db.BarConResenas
import com.example.gastrovote.data.db.BarResumen
import com.example.gastrovote.data.db.GastroVoteDatabase
import com.example.gastrovote.data.db.Logro
import com.example.gastrovote.data.db.Resena
import com.example.gastrovote.data.db.ResenaConBar
import kotlinx.coroutines.flow.Flow

data class ResultadoResena(
    val progreso: Int,                // bares distintos reseñados
    val total: Int,                   // bares de la ruta
    val rutaCompletada: Boolean,      // true si con esta reseña se completa la ruta
    val logros: List<Logro>           // logros que se acaban de desbloquear
)

// ÚNICA clase que conoce el DAO. Los ViewModel solo hablan con el repositorio
class GastroVoteRepositorio(context: Context) {

    private val contexto = context.applicationContext
    private val baseDatos = GastroVoteDatabase.getInstance(contexto)
    private val dao = baseDatos.dao()

    // ---------- CONSULTAS QUE SE MUESTRAN EN PANTALLA (Flow) ----------
    val bares: Flow<List<BarResumen>> = dao.obtenerBares()
    val favoritos: Flow<List<BarResumen>> = dao.obtenerFavoritos()
    val resenas: Flow<List<ResenaConBar>> = dao.obtenerResenas()
    val logros: Flow<List<Logro>> = dao.obtenerLogros()
    val progreso: Flow<Int> = dao.observarProgreso()
    val totalBares: Flow<Int> = dao.observarTotalBares()

    fun resenasDeBar(idBar: Int): Flow<List<ResenaConBar>> = dao.obtenerResenasDeBar(idBar)
    fun barConResenas(idBar: Int): Flow<BarConResenas?> = dao.obtenerBarConResenas(idBar)
    fun media(idBar: Int): Flow<Double?> = dao.obtenerMedia(idBar)

    // ---------- OPERACIONES PUNTUALES (suspend) ----------
    suspend fun inicializarDatos() {
        try {
            CargaInicial.cargarSiHaceFalta(contexto, baseDatos)
        } catch (e: Exception) {
            // Si bares.json falta o está mal, la app sigue abierta (sin bares)
            Log.e(TAG, "No se pudieron cargar los datos iniciales", e)
        }
    }

    suspend fun obtenerBar(idBar: Int): Bar? = dao.obtenerBar(idBar)

    suspend fun obtenerResena(idResena: Long): Resena? = dao.obtenerResena(idResena)

    suspend fun baresQueFaltan(): Int = dao.contarBares() - dao.contarBaresReseniados()

    suspend fun cambiarFavorito(idBar: Int, favorito: Boolean): List<Logro> {
        dao.cambiarFavorito(idBar, favorito)
        return if (favorito) comprobarLogros() else emptyList()
    }

    suspend fun insertarResena(resena: Resena): ResultadoResena {
        val antes = dao.contarBaresReseniados()
        dao.insertarResena(resena)
        val despues = dao.contarBaresReseniados()
        val total = dao.contarBares()
        return ResultadoResena(
            progreso = despues,
            total = total,
            rutaCompletada = antes < total && despues == total,
            logros = comprobarLogros()
        )
    }

    suspend fun modificarResena(resena: Resena): ResultadoResena {
        dao.modificarResena(resena)
        return ResultadoResena(
            progreso = dao.contarBaresReseniados(),
            total = dao.contarBares(),
            rutaCompletada = false,
            logros = emptyList()
        )
    }

    suspend fun borrarResena(resena: Resena): List<Logro> {
        dao.borrarResena(resena)
        return comprobarLogros()
    }

    private suspend fun comprobarLogros(): List<Logro> {
        val resenas = dao.contarResenas()
        val baresReseniados = dao.contarBaresReseniados()
        val favoritos = dao.contarFavoritos()
        val totalBares = dao.contarBares()

        val cumplidos = buildSet {
            if (resenas >= 1) add(Logro.PRIMER_BOCADO)
            if (baresReseniados >= 3) add(Logro.CRITICO_GASTRONOMICO)
            if (favoritos >= 3) add(Logro.CORAZON_TAPERO)
            if (totalBares > 0 && baresReseniados >= totalBares) add(Logro.RUTA_COMPLETADA)
        }

        val ahora = System.currentTimeMillis()
        return dao.obtenerLogrosPendientes()
            .filter { it.id in cumplidos }
            .filter { dao.desbloquearLogro(it.id, ahora) > 0 }
            .map { it.copy(conseguido = true, fecha = ahora) }
    }

    private companion object {
        const val TAG = "GastroVoteRepositorio"
    }
}
