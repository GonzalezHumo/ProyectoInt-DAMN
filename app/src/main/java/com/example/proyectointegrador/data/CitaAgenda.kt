package com.example.proyectointegrador.data

// Una cita con su hora de inicio y de fin en minutos (10:30 = 630), para el calendario
data class CitaAgenda(
    val cita: Cita,
    val inicio: Int,
    val fin: Int,
    val modulos: Set<Modulo>    // módulos de los servicios de la cita
)
