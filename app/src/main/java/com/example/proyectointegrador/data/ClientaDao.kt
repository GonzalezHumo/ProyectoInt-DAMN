package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientaDao {
    @Query("SELECT * FROM clientas ORDER BY nombre")
    fun obtenerTodas(): Flow<List<Clienta>>

    @Query("SELECT * FROM clientas WHERE celular = :celular LIMIT 1")
    suspend fun buscarPorCelular(celular: String): Clienta?

    @Insert
    suspend fun insertar(clienta: Clienta): Long   // regresa el id nuevo

    @Update
    suspend fun actualizar(clienta: Clienta)
}
