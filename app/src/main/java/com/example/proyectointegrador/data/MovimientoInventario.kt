package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Cada entrada, venta o uso de un producto o insumo (RF13, RF15)
@Entity(tableName = "movimientos_inventario")
data class MovimientoInventario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productoId: Int,
    val tipo: String,           // texto de TipoInventario
    val cantidad: Int,
    val precioUnitario: Double, // costo en entradas y usos, precio de venta en ventas
    val fecha: String           // dd/MM/yyyy
) {
    fun total() = cantidad * precioUnitario
}
