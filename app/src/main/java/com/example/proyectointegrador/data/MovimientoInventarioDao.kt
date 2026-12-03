package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoInventarioDao {
    @Query("SELECT * FROM movimientos_inventario WHERE productoId = :productoId ORDER BY id DESC")
    fun deProducto(productoId: Int): Flow<List<MovimientoInventario>>

    // mesAnio con formato MM/yyyy; la fecha se guarda como dd/MM/yyyy
    @Query("SELECT * FROM movimientos_inventario WHERE tipo = :tipo AND substr(fecha, 4, 7) = :mesAnio")
    fun porTipoEnMes(tipo: String, mesAnio: String): Flow<List<MovimientoInventario>>

    @Query("SELECT * FROM movimientos_inventario")
    fun obtenerTodos(): Flow<List<MovimientoInventario>>

    @Insert
    suspend fun insertar(movimiento: MovimientoInventario)
}
