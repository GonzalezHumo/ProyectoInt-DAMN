package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BitacoraDao {
    // Lo más reciente primero
    @Query("SELECT * FROM bitacora ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<Bitacora>>

    // Cambios de todas las citas de una clienta
    @Query("SELECT b.* FROM bitacora b JOIN citas c ON b.citaId = c.id WHERE c.clientaId = :clientaId ORDER BY b.id")
    fun deClienta(clientaId: Int): Flow<List<Bitacora>>

    @Insert
    suspend fun insertar(movimiento: Bitacora)
}
