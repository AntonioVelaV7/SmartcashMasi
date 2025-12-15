package com.example.smartcash.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.smartcash.data.database.entities.Gasto

@Dao
interface GastoDao {
    
    @Insert
    suspend fun insertar(gasto: Gasto): Long
    
    @Delete
    suspend fun eliminar(gasto: Gasto)
    
    @Query("DELETE FROM gastos WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
    
    @Query("SELECT * FROM gastos WHERE usuarioId = :usuarioId ORDER BY anio DESC, mes DESC, id DESC")
    suspend fun obtenerTodos(usuarioId: Long): List<Gasto>
    
    @Query("SELECT * FROM gastos WHERE usuarioId = :usuarioId AND anio = :anio AND mes = :mes ORDER BY id DESC")
    suspend fun obtenerPorMesAnio(usuarioId: Long, mes: Int, anio: Int): List<Gasto>
    
    @Query("SELECT * FROM gastos WHERE usuarioId = :usuarioId AND anio = :anio AND mes = :mes AND categoria = :categoria ORDER BY id DESC")
    suspend fun obtenerPorMesAnioCategoria(usuarioId: Long, mes: Int, anio: Int, categoria: String): List<Gasto>
    
    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos WHERE usuarioId = :usuarioId AND anio = :anio AND mes = :mes")
    suspend fun obtenerTotalPorMesAnio(usuarioId: Long, mes: Int, anio: Int): Double
    
    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos WHERE usuarioId = :usuarioId")
    suspend fun obtenerTotalGeneral(usuarioId: Long): Double
    
    @Query("SELECT COALESCE(SUM(monto), 0.0) FROM gastos WHERE usuarioId = :usuarioId AND anio = :anio AND mes = :mes AND categoria = :categoria")
    suspend fun obtenerTotalPorCategoria(usuarioId: Long, mes: Int, anio: Int, categoria: String): Double
    
    @Query("SELECT * FROM gastos WHERE usuarioId = :usuarioId AND fecha = :fecha ORDER BY id DESC")
    suspend fun obtenerPorFecha(usuarioId: Long, fecha: String): List<Gasto>
    
    @Query("SELECT * FROM gastos WHERE usuarioId = :usuarioId AND fecha BETWEEN :fechaInicio AND :fechaFin ORDER BY fecha DESC, id DESC")
    suspend fun obtenerPorRangoFecha(usuarioId: Long, fechaInicio: String, fechaFin: String): List<Gasto>
    
    @Query("SELECT * FROM gastos WHERE usuarioId = :usuarioId ORDER BY fecha DESC, id DESC LIMIT :limite")
    suspend fun obtenerRecientes(usuarioId: Long, limite: Int): List<Gasto>
}






