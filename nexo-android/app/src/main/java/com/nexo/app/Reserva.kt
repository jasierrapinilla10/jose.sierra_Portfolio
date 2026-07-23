package com.nexo.app

data class Reserva(
    val id: String,
    val areaNombre: String,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val estado: String
)