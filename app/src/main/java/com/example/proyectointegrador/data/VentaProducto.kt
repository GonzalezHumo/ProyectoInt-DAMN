package com.example.proyectointegrador.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Productos vendidos al cerrar una cita (RF16)
@Entity(tableName = "ventas_producto")
data class VentaProducto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val citaId: Int,
    val productoId: Int,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Double,
    @ColumnInfo(defaultValue = "0")
    val porcentajeComision: Double = 0.0   // % del producto al momento de la venta
) {
    fun total() = cantidad * precioUnitario
}
