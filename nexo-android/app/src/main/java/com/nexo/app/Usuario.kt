package com.nexo.app

data class Usuario(
    val id: String = "",
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val idEdificio: String = "",
    val activo: Boolean = true
)