package com.example.proyectointegrador.data

// Módulos de servicio del salón (RF06).
// Cada servicio pertenece a uno y cada empleada puede atender uno o varios.
enum class Modulo(val nombre: String) {
    UNAS("Uñas"),
    MAQUILLAJE("Maquillaje"),
    CABELLO("Cabello"),
    TRATAMIENTOS("Tratamientos")
}