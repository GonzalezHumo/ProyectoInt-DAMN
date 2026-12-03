package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EstacionDao {
    @Query("SELECT * FROM estaciones ORDER BY modulo, nombre")
    fun obtenerTodas(): Flow<List<Estacion>>

    @Query("SELECT * FROM estaciones WHERE activa = 1 ORDER BY modulo, nombre")
    fun obtenerActivas(): Flow<List<Estacion>>

    @Query("SELECT * FROM estaciones WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Estacion?

    @Insert
    suspend fun insertar(estacion: Estacion)

    @Update
    suspend fun actualizar(estacion: Estacion)
}
