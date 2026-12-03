package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ServicioDao {
    // Todo el catálogo (para la pantalla de administración)
    @Query("SELECT * FROM servicios ORDER BY modulo, nombre")
    fun obtenerTodos(): Flow<List<Servicio>>

    // Solo los que se ofrecen hoy (para el formulario de citas)
    @Query("SELECT * FROM servicios WHERE activo = 1 ORDER BY modulo, nombre")
    fun obtenerActivos(): Flow<List<Servicio>>

    @Query("SELECT * FROM servicios WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Servicio?

    @Insert
    suspend fun insertar(servicio: Servicio)

    @Update
    suspend fun actualizar(servicio: Servicio)
}