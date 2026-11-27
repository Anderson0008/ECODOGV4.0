package com.universidadsanmateo.ecodog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Usuario::class, Pedido::class, Donacion::class],
    version = 2,
    exportSchema = false
)
abstract class EcodogDatabase : RoomDatabase() {
    abstract fun dao(): EcodogDao

    companion object {
        /** Se llama una sola vez, desde EcodogApplication. */
        fun crear(context: Context): EcodogDatabase =
            Room.databaseBuilder(context, EcodogDatabase::class.java, "ecodog.db")
                .addMigrations(MIGRACION_1_2)
                .build()

        /** v2: las donaciones guardan el punto de recolección elegido en el mapa. */
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE donaciones ADD COLUMN latitud REAL")
                db.execSQL("ALTER TABLE donaciones ADD COLUMN longitud REAL")
            }
        }
    }
}
