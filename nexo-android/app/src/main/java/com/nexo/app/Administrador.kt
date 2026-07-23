package com.nexo.app

data class Administrador(
    val id: String = "",
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val idEdificio: String = "",
    val activo: Boolean = true
)