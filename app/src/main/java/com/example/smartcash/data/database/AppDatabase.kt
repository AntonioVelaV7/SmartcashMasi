package com.example.smartcash.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.smartcash.data.database.dao.GastoDao
import com.example.smartcash.data.database.dao.IngresoDao
import com.example.smartcash.data.database.dao.UsuarioDao
import com.example.smartcash.data.database.entities.Gasto
import com.example.smartcash.data.database.entities.Ingreso
import com.example.smartcash.data.database.entities.Usuario

@Database(
    entities = [Usuario::class, Ingreso::class, Gasto::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun usuarioDao(): UsuarioDao
    abstract fun ingresoDao(): IngresoDao
    abstract fun gastoDao(): GastoDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartcash_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}






