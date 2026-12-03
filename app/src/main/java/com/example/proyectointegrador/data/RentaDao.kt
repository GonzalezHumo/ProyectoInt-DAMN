package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RentaDao {
    // Primero las que faltan por devolver
    @Query("SELECT * FROM rentas ORDER BY devuelto, substr(fechaDevolucion, 7, 4), substr(fechaDevolucion, 4, 2), substr(fechaDevolucion, 1, 2)")
    fun obtenerTodas(): Flow<List<Renta>>

    @Insert
    suspend fun insertar(renta: Renta)

    @Update
    suspend fun actualizar(renta: Renta)
}
