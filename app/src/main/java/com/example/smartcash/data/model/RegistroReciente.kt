package com.example.smartcash.data.model

/**
 * Modelo unificado para mostrar ingresos y gastos en la sección "Recientes"
 */
data class RegistroReciente(
    val id: Long,
    val tipo: TipoRegistro,
    val categoria: String,
    val descripcion: String,
    val monto: Double,
    val fecha: String,
    val mes: Int,
    val anio: Int
)

enum class TipoRegistro {
    INGRESO,
    GASTO
}

