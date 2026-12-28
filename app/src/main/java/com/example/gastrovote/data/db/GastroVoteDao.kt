package com.example.gastrovote.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GastroVoteDao {

    // ---------- BARES ----------

    @Query(
        """SELECT Bar.*, AVG(Resena.puntuacion) AS media, COUNT(Resena.id) AS numResenas
           FROM Bar LEFT JOIN Resena ON Resena.barId = Bar.id
           GROUP BY Bar.id ORDER BY Bar.id"""
    )
    fun obtenerBares(): Flow<List<BarResumen>>

    @Query(
        """SELECT Bar.*, AVG(Resena.puntuacion) AS media, COUNT(Resena.id) AS numResenas
           FROM Bar LEFT JOIN Resena ON Resena.barId = Bar.id
           WHERE Bar.favorito = 1
           GROUP BY Bar.id ORDER BY Bar.id"""
    )
    fun obtenerFavoritos(): Flow<List<BarResumen>>

    @Transaction
    @Query("SELECT * FROM Bar WHERE id = :idBar")
    fun obtenerBarConResenas(idBar: Int): Flow<BarConResenas?>

    @Query("SELECT * FROM Bar WHERE id = :idBar")
    suspend fun obtenerBar(idBar: Int): Bar?

    @Query("UPDATE Bar SET favorito = :favorito WHERE id = :idBar")
    suspend fun cambiarFavorito(idBar: Int, favorito: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarBares(bares: List<Bar>)

    @Query("SELECT COUNT(*) FROM Bar")
    suspend fun contarBares(): Int

    @Query("SELECT COUNT(*) FROM Bar")
    fun observarTotalBares(): Flow<Int>

    // ---------- RESEÑAS ----------

    @Insert
    suspend fun insertarResena(resena: Resena): Long

    @Update
    suspend fun modificarResena(resena: Resena)

    @Delete
    suspend fun borrarResena(resena: Resena)

    @Query("SELECT * FROM Resena WHERE id = :idResena")
    suspend fun obtenerResena(idResena: Long): Resena?

    // De la más reciente a la más antigua
    @Query(
        """SELECT Resena.*, Bar.nombre AS nombreBar, Bar.tapa AS tapaBar
           FROM Resena INNER JOIN Bar ON Bar.id = Resena.barId
           ORDER BY Resena.fecha DESC, Resena.id DESC"""
    )
    fun obtenerResenas(): Flow<List<ResenaConBar>>

    @Query(
        """SELECT Resena.*, Bar.nombre AS nombreBar, Bar.tapa AS tapaBar
           FROM Resena INNER JOIN Bar ON Bar.id = Resena.barId
           WHERE Resena.barId = :idBar
           ORDER BY Resena.fecha DESC, Resena.id DESC"""
    )
    fun obtenerResenasDeBar(idBar: Int): Flow<List<ResenaConBar>>

    // ---------- MEDIA Y PROGRESO ----------

    @Query("SELECT AVG(puntuacion) FROM Resena WHERE barId = :idBar")
    fun obtenerMedia(idBar: Int): Flow<Double?>

    @Query("SELECT COUNT(DISTINCT barId) FROM Resena")
    fun observarProgreso(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT barId) FROM Resena")
    suspend fun contarBaresReseniados(): Int

    @Query("SELECT COUNT(*) FROM Resena")
    suspend fun contarResenas(): Int

    @Query("SELECT COUNT(*) FROM Bar WHERE favorito = 1")
    suspend fun contarFavoritos(): Int

    // ---------- LOGROS ----------

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarLogros(logros: List<Logro>)

    @Query("SELECT * FROM Logro ORDER BY id")
    fun obtenerLogros(): Flow<List<Logro>>

    @Query("SELECT * FROM Logro WHERE conseguido = 0")
    suspend fun obtenerLogrosPendientes(): List<Logro>

    // Devuelve cuántas filas ha cambiado: 1 si se acaba de desbloquear, 0 si ya lo estaba
    @Query("UPDATE Logro SET conseguido = 1, fecha = :fecha WHERE id = :idLogro AND conseguido = 0")
    suspend fun desbloquearLogro(idLogro: Int, fecha: Long): Int
}
