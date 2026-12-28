package com.example.gastrovote.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Bar::class, Resena::class, Logro::class],
    version = 1,
    exportSchema = false
)
abstract class GastroVoteDatabase : RoomDatabase() {

    abstract fun dao(): GastroVoteDao

    // Patrón Singleton
    companion object {
        @Volatile
        private var instancia: GastroVoteDatabase? = null

        fun getInstance(context: Context): GastroVoteDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    GastroVoteDatabase::class.java,
                    "gastrovote.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
