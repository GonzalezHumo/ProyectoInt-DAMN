package com.example.proyectointegrador.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "citas")
data class Cita(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombreClienta: String,
    val celular: String,
    val servicio: String,           // varios servicios separados por coma
    val estilista: String,          // varias empleadas separadas por coma
    val fecha: String,              // dd/MM/yyyy
    val hora: String,
    val anticipo: Boolean = false,
    val montoAnticipo: Double = 0.0,
    val estatus: String = EstatusCita.PENDIENTE.texto,
    val precioFinal: Double = 0.0,
    val propina: Double = 0.0,      // se captura al cerrar la cita
    // % de comisión que tenía el servicio al cerrar la cita (0.40 = 40%).
    // Se guarda para que cambiar el catálogo después no cambie comisiones ya pagadas.
    // 0 significa que la cita todavía no se ha cerrado.
    @ColumnInfo(defaultValue = "0")
    val porcentajeComision: Double = 0.0,
    val clientaId: Int? = null,     // clienta registrada (RF08); se asigna al guardar
    @ColumnInfo(defaultValue = "")
    val fechaAnticipo: String = "", // dd/MM/yyyy; vacío si no dejó anticipo (RF02)
    @ColumnInfo(defaultValue = "")
    val nota: String = "",          // servicios realizados; se captura al cerrar (RF09)
    @ColumnInfo(defaultValue = "")
    val motivoCancelacion: String = "",  // se pide al cancelar (RF05)
    val estacionId: Int? = null,         // estación donde se atiende (RF07)
    @ColumnInfo(defaultValue = "0")
    val totalProductos: Double = 0.0     // productos vendidos al cerrar (RF16)
) {
    // Lo que ya pagó por adelantado; si no dejó anticipo es 0
    fun descuentoAnticipo(): Double = if (anticipo) montoAnticipo else 0.0

    // Lo que se cobra al final: precio - anticipo + propina + productos
    fun totalACobrar(): Double = precioFinal - descuentoAnticipo() + propina + totalProductos
}