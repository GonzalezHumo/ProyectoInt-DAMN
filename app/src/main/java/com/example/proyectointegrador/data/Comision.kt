package com.example.proyectointegrador.data

// Resumen de lo que ganó una empleada. No es una tabla: se calcula a partir de las citas.
data class Comision(
    val nombre: String,
    val citasAtendidas: Int,
    val ventas: Double,      // parte del precio de las citas que le toca
    val comision: Double,    // lo que gana según el % de cada servicio
    val propinas: Double,
    val ventasProductos: Double = 0.0   // productos que vendió al cerrar sus citas
)