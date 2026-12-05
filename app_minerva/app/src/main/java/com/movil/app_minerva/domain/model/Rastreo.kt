package com.movil.app_minerva.domain.model

data class Rastreo(
    val unidad: String,
    val placa: String,
    val vehiculo: String,
    val conductor: String,
    val licencia: String,
    val telefonoConductor: String,
    val ubicacionActual: String,
    val velocidadKmh: Int,
    val kmRestantes: Int,
    val horaEstimada: String,
    val progreso: Float,
    val temperatura: String,
    val satelites: Int,
    val puntosControl: List<PuntoControl>
)
