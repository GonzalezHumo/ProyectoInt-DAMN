package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EmpleadaDao {
    // Todas, incluidas las dadas de baja (para la pantalla de administración)
    @Query("SELECT * FROM empleadas ORDER BY nombre")
    fun obtenerTodas(): Flow<List<Empleada>>

    // Solo las activas (para el formulario de citas)
    @Query("SELECT * FROM empleadas WHERE activa = 1 ORDER BY nombre")
    fun obtenerActivas(): Flow<List<Empleada>>

    @Insert
    suspend fun insertar(empleada: Empleada)

    @Update
    suspend fun actualizar(empleada: Empleada)
}