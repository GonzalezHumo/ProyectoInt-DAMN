package com.example.proyectointegrador.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CitaDao {
    // La fecha se guarda como dd/MM/yyyy, así que se ordena por año, mes y día
    @Query("SELECT * FROM citas ORDER BY substr(fecha, 7, 4), substr(fecha, 4, 2), substr(fecha, 1, 2), hora")
    fun obtenerTodas(): Flow<List<Cita>> //actualiza lista

    // Citas de un día que siguen ocupando horario; se usa para revisar empalmes
    @Query("SELECT * FROM citas WHERE fecha = :fecha AND estatus NOT IN ('Cancelada', 'No se presentó')")
    suspend fun citasDelDia(fecha: String): List<Cita>

    // Historial de una clienta, de la más reciente a la más antigua
    @Query("SELECT * FROM citas WHERE clientaId = :clientaId ORDER BY substr(fecha, 7, 4) DESC, substr(fecha, 4, 2) DESC, substr(fecha, 1, 2) DESC, hora DESC")
    fun citasDeClienta(clientaId: Int): Flow<List<Cita>>

    @Query("SELECT * FROM citas WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Cita?

    @Insert
    suspend fun insertar(cita: Cita)

    @Update
    suspend fun actualizar(cita: Cita)

    @Delete
    suspend fun eliminar(cita: Cita)
}