package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Rastreo

data class RastreoDto(
    val unidad: String?,
    val placa: String?,
    val vehiculo: String?,
    val conductor: String?,
    val licencia: String?,
    val telefonoConductor: String?,
    val ubicacionActual: String?,
    val velocidadKmh: Int?,
    val kmRestantes: Int?,
    val horaEstimada: String?,
    val progreso: Float?,
    val temperatura: String?,
    val satelites: Int?,
    val puntosControl: List<PuntoControlDto>?
) {
    fun toDomain() = Rastreo(
        unidad = unidad.orEmpty(),
        placa = placa.orEmpty(),
        vehiculo = vehiculo.orEmpty(),
        conductor = conductor.orEmpty(),
        licencia = licencia.orEmpty(),
        telefonoConductor = telefonoConductor.orEmpty(),
        ubicacionActual = ubicacionActual.orEmpty(),
        velocidadKmh = velocidadKmh ?: 0,
        kmRestantes = kmRestantes ?: 0,
        horaEstimada = horaEstimada.orEmpty(),
        progreso = progreso ?: 0f,
        temperatura = temperatura.orEmpty(),
        satelites = satelites ?: 0,
        puntosControl = puntosControl.orEmpty().map { it.toDomain() }
    )
}

fun Rastreo.toDto() = RastreoDto(
    unidad = unidad,
    placa = placa,
    vehiculo = vehiculo,
    conductor = conductor,
    licencia = licencia,
    telefonoConductor = telefonoConductor,
    ubicacionActual = ubicacionActual,
    velocidadKmh = velocidadKmh,
    kmRestantes = kmRestantes,
    horaEstimada = horaEstimada,
    progreso = progreso,
    temperatura = temperatura,
    satelites = satelites,
    puntosControl = puntosControl.map { it.toDto() }
)
