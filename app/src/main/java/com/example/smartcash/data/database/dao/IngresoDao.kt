package com.example.smartcash.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.smartcash.data.database.entities.Ingreso

@Dao
interface IngresoDao {
    
    @Insert
    suspend fun insertar(ingreso: Ingreso): Long
    
    @Delete
    suspend fun eliminar(ingreso: Ingreso)
    
    @Query("DELETE FROM ingresos WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
    
    @Query("SELECT * FROM ingresos WHERE usuarioId = :usuarioId ORDER BY anio DESC, mes DESC, id DESC")
    suspend fun obtenerTodos(usuarioId: Long): List<Ingreso>
    
    @Query("SELECT * FROM ingresos WHERE usuarioId = :usuarioId AND anio = :anio AND mes = :mes ORDER BY id DESC")
    suspend fun obtenerPorMesAnio(usuarioId: Long, mes: Int, anio: Int): List<Ingreso>
    
    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM ingresos WHERE usuarioId = :usuarioId AND anio = :anio AND mes = :mes")
    suspend fun obtenerTotalPorMesAnio(usuarioId: Long, mes: Int, anio: Int): Double
    
    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM ingresos WHERE usuarioId = :usuarioId")
    suspend fun obtenerTotalGeneral(usuarioId: Long): Double
    
    @Query("SELECT * FROM ingresos WHERE usuarioId = :usuarioId AND fecha = :fecha ORDER BY id DESC")
    suspend fun obtenerPorFecha(usuarioId: Long, fecha: String): List<Ingreso>
    
    @Query("SELECT * FROM ingresos WHERE usuarioId = :usuarioId AND fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC, id DESC")
    suspend fun obtenerPorRangoFecha(usuarioId: Long, fechaInicio: String, fechaFin: String): List<Ingreso>
    
    @Query("SELECT * FROM ingresos WHERE usuarioId = :usuarioId ORDER BY fecha DESC, id DESC LIMIT :limite")
    suspend fun obtenerRecientes(usuarioId: Long, limite: Int): List<Ingreso>
}






