package com.example.smartcash.data.repository

import android.content.Context
import com.example.smartcash.data.database.AppDatabase
import com.example.smartcash.data.database.entities.Gasto
import com.example.smartcash.data.database.entities.Ingreso
import com.example.smartcash.data.database.entities.Usuario
import com.example.smartcash.data.model.RegistroReciente
import com.example.smartcash.data.model.TipoRegistro

class SmartCashRepository(context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val usuarioDao = database.usuarioDao()
    private val ingresoDao = database.ingresoDao()
    private val gastoDao = database.gastoDao()
    
    // ==================== USUARIO ====================
    
    suspend fun registrarUsuario(nombre: String, usuario: String, contrasena: String): Long {
        val nuevoUsuario = Usuario(
            nombre = nombre,
            usuario = usuario,
            contrasena = contrasena
        )
        return usuarioDao.insertar(nuevoUsuario)
    }
    
    suspend fun login(usuario: String, contrasena: String): Usuario? {
        return usuarioDao.login(usuario, contrasena)
    }
    
    suspend fun existeUsuario(usuario: String): Boolean {
        return usuarioDao.buscarPorUsuario(usuario) != null
    }
    
    suspend fun obtenerUsuario(id: Long): Usuario? {
        return usuarioDao.buscarPorId(id)
    }
    
    // ==================== INGRESOS ====================
    
    suspend fun agregarIngreso(
        usuarioId: Long,
        categoria: String,
        monto: Double,
        fecha: String,
        mes: Int,
        anio: Int
    ): Long {
        val ingreso = Ingreso(
            usuarioId = usuarioId,
            categoria = categoria,
            monto = monto,
            fecha = fecha,
            mes = mes,
            anio = anio
        )
        return ingresoDao.insertar(ingreso)
    }
    
    suspend fun eliminarIngreso(id: Long) {
        ingresoDao.eliminarPorId(id)
    }
    
    suspend fun obtenerIngresos(usuarioId: Long, mes: Int, anio: Int): List<Ingreso> {
        return ingresoDao.obtenerPorMesAnio(usuarioId, mes, anio)
    }
    
    suspend fun obtenerTodosLosIngresos(usuarioId: Long): List<Ingreso> {
        return ingresoDao.obtenerTodos(usuarioId)
    }
    
    suspend fun obtenerTotalIngresos(usuarioId: Long, mes: Int, anio: Int): Double {
        return ingresoDao.obtenerTotalPorMesAnio(usuarioId, mes, anio)
    }
    
    // ==================== GASTOS ====================
    
    suspend fun agregarGasto(
        usuarioId: Long,
        categoria: String,
        descripcion: String,
        monto: Double,
        fecha: String,
        mes: Int,
        anio: Int
    ): Long {
        val gasto = Gasto(
            usuarioId = usuarioId,
            categoria = categoria,
            descripcion = descripcion,
            monto = monto,
            fecha = fecha,
            mes = mes,
            anio = anio
        )
        return gastoDao.insertar(gasto)
    }
    
    suspend fun eliminarGasto(id: Long) {
        gastoDao.eliminarPorId(id)
    }
    
    suspend fun obtenerGastos(usuarioId: Long, mes: Int, anio: Int): List<Gasto> {
        return gastoDao.obtenerPorMesAnio(usuarioId, mes, anio)
    }
    
    suspend fun obtenerGastosPorCategoria(usuarioId: Long, mes: Int, anio: Int, categoria: String): List<Gasto> {
        return gastoDao.obtenerPorMesAnioCategoria(usuarioId, mes, anio, categoria)
    }
    
    suspend fun obtenerTodosLosGastos(usuarioId: Long): List<Gasto> {
        return gastoDao.obtenerTodos(usuarioId)
    }
    
    suspend fun obtenerTotalGastos(usuarioId: Long, mes: Int, anio: Int): Double {
        return gastoDao.obtenerTotalPorMesAnio(usuarioId, mes, anio)
    }
    
    suspend fun obtenerTotalGastosPorCategoria(usuarioId: Long, mes: Int, anio: Int, categoria: String): Double {
        return gastoDao.obtenerTotalPorCategoria(usuarioId, mes, anio, categoria)
    }
    
    // ==================== REGISTROS RECIENTES ====================
    
    suspend fun obtenerRegistrosRecientes(usuarioId: Long, limite: Int = 3): List<RegistroReciente> {
        val ingresos = ingresoDao.obtenerRecientes(usuarioId, limite)
        val gastos = gastoDao.obtenerRecientes(usuarioId, limite)
        
        val registros = mutableListOf<RegistroReciente>()
        
        ingresos.forEach { ingreso ->
            registros.add(
                RegistroReciente(
                    id = ingreso.id,
                    tipo = TipoRegistro.INGRESO,
                    categoria = ingreso.categoria,
                    descripcion = ingreso.categoria, // Los ingresos no tienen descripción
                    monto = ingreso.monto,
                    fecha = ingreso.fecha,
                    mes = ingreso.mes,
                    anio = ingreso.anio
                )
            )
        }
        
        gastos.forEach { gasto ->
            registros.add(
                RegistroReciente(
                    id = gasto.id,
                    tipo = TipoRegistro.GASTO,
                    categoria = gasto.categoria,
                    descripcion = gasto.descripcion,
                    monto = gasto.monto,
                    fecha = gasto.fecha,
                    mes = gasto.mes,
                    anio = gasto.anio
                )
            )
        }
        
        // Ordenar por fecha descendente y tomar los primeros 'limite'
        return registros.sortedByDescending { it.fecha }.take(limite)
    }
    
    suspend fun obtenerRegistrosPorFecha(usuarioId: Long, fecha: String): List<RegistroReciente> {
        val ingresos = ingresoDao.obtenerPorFecha(usuarioId, fecha)
        val gastos = gastoDao.obtenerPorFecha(usuarioId, fecha)
        
        val registros = mutableListOf<RegistroReciente>()
        
        ingresos.forEach { ingreso ->
            registros.add(
                RegistroReciente(
                    id = ingreso.id,
                    tipo = TipoRegistro.INGRESO,
                    categoria = ingreso.categoria,
                    descripcion = ingreso.categoria,
                    monto = ingreso.monto,
                    fecha = ingreso.fecha,
                    mes = ingreso.mes,
                    anio = ingreso.anio
                )
            )
        }
        
        gastos.forEach { gasto ->
            registros.add(
                RegistroReciente(
                    id = gasto.id,
                    tipo = TipoRegistro.GASTO,
                    categoria = gasto.categoria,
                    descripcion = gasto.descripcion,
                    monto = gasto.monto,
                    fecha = gasto.fecha,
                    mes = gasto.mes,
                    anio = gasto.anio
                )
            )
        }
        
        return registros.sortedByDescending { it.fecha }
    }
    
    suspend fun obtenerRegistrosPorRangoFecha(usuarioId: Long, fechaInicio: String, fechaFin: String): List<RegistroReciente> {
        val ingresos = ingresoDao.obtenerPorRangoFecha(usuarioId, fechaInicio, fechaFin)
        val gastos = gastoDao.obtenerPorRangoFecha(usuarioId, fechaInicio, fechaFin)
        
        val registros = mutableListOf<RegistroReciente>()
        
        ingresos.forEach { ingreso ->
            registros.add(
                RegistroReciente(
                    id = ingreso.id,
                    tipo = TipoRegistro.INGRESO,
                    categoria = ingreso.categoria,
                    descripcion = ingreso.categoria,
                    monto = ingreso.monto,
                    fecha = ingreso.fecha,
                    mes = ingreso.mes,
                    anio = ingreso.anio
                )
            )
        }
        
        gastos.forEach { gasto ->
            registros.add(
                RegistroReciente(
                    id = gasto.id,
                    tipo = TipoRegistro.GASTO,
                    categoria = gasto.categoria,
                    descripcion = gasto.descripcion,
                    monto = gasto.monto,
                    fecha = gasto.fecha,
                    mes = gasto.mes,
                    anio = gasto.anio
                )
            )
        }
        
        return registros.sortedByDescending { it.fecha }
    }
    
    suspend fun obtenerRegistrosPorMes(usuarioId: Long, mes: Int, anio: Int): List<RegistroReciente> {
        val ingresos = ingresoDao.obtenerPorMesAnio(usuarioId, mes, anio)
        val gastos = gastoDao.obtenerPorMesAnio(usuarioId, mes, anio)
        
        val registros = mutableListOf<RegistroReciente>()
        
        ingresos.forEach { ingreso ->
            registros.add(
                RegistroReciente(
                    id = ingreso.id,
                    tipo = TipoRegistro.INGRESO,
                    categoria = ingreso.categoria,
                    descripcion = ingreso.categoria,
                    monto = ingreso.monto,
                    fecha = ingreso.fecha,
                    mes = ingreso.mes,
                    anio = ingreso.anio
                )
            )
        }
        
        gastos.forEach { gasto ->
            registros.add(
                RegistroReciente(
                    id = gasto.id,
                    tipo = TipoRegistro.GASTO,
                    categoria = gasto.categoria,
                    descripcion = gasto.descripcion,
                    monto = gasto.monto,
                    fecha = gasto.fecha,
                    mes = gasto.mes,
                    anio = gasto.anio
                )
            )
        }
        
        return registros.sortedByDescending { it.fecha }
    }
    
    // ==================== ÚLTIMOS REGISTROS POR TIPO Y MES/AÑO ====================
    
    suspend fun obtenerUltimosIngresos(usuarioId: Long, mes: Int, anio: Int, limite: Int = 2): List<RegistroReciente> {
        val ingresos = ingresoDao.obtenerPorMesAnio(usuarioId, mes, anio).take(limite)
        
        return ingresos.map { ingreso ->
            RegistroReciente(
                id = ingreso.id,
                tipo = TipoRegistro.INGRESO,
                categoria = ingreso.categoria,
                descripcion = ingreso.categoria,
                monto = ingreso.monto,
                fecha = ingreso.fecha,
                mes = ingreso.mes,
                anio = ingreso.anio
            )
        }
    }
    
    suspend fun obtenerUltimosGastos(usuarioId: Long, mes: Int, anio: Int, limite: Int = 2): List<RegistroReciente> {
        val gastos = gastoDao.obtenerPorMesAnio(usuarioId, mes, anio).take(limite)
        
        return gastos.map { gasto ->
            RegistroReciente(
                id = gasto.id,
                tipo = TipoRegistro.GASTO,
                categoria = gasto.categoria,
                descripcion = gasto.descripcion,
                monto = gasto.monto,
                fecha = gasto.fecha,
                mes = gasto.mes,
                anio = gasto.anio
            )
        }
    }
}






