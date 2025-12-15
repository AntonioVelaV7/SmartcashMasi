package com.example.smartcash.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "gastos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["usuarioId"])]
)
data class Gasto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val usuarioId: Long,
    val categoria: String,  // "Hogar", "Transporte", "Comida", "Cuentas"
    val descripcion: String,
    val monto: Double,
    val fecha: String,
    val mes: Int,           // 1-12
    val anio: Int           // 2020-2025
)






