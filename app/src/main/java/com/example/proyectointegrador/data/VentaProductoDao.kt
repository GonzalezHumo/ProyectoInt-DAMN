package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaProductoDao {
    @Query("SELECT * FROM ventas_producto WHERE citaId = :citaId")
    fun deCita(citaId: Int): Flow<List<VentaProducto>>

    @Query("SELECT * FROM ventas_producto")
    fun obtenerTodas(): Flow<List<VentaProducto>>

    @Insert
    suspend fun insertar(venta: VentaProducto)
}
