package com.example.proyectointegrador.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: String,        // Shampoo/Acondicionador, Accesorio, Snack o Insumo
    val precioVenta: Double,
    val costo: Double,
    val existencias: Int = 0,
    val stockMinimo: Int = 5,     // por debajo de este número se avisará que hay poco
    @ColumnInfo(defaultValue = "")
    val marca: String = "",       // RF11
    @ColumnInfo(defaultValue = "0")
    val porcentajeComision: Double = 0.0   // 0.10 = 10% para quien lo vende (RF17)
) {
    fun esInsumo() = categoria == CategoriaProducto.INSUMO.texto
}
