package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.SolicitudPreRegistro

/** POST /preregistros. El servidor genera el código MVS-XXXXXX y la vigencia de 24 h. */
data class PreRegistroRequestDto(
    val origen: AgenciaDto,
    val destino: AgenciaDto,
    val remitente: PersonaDto,
    val destinatario: PersonaDto,
    val carga: CargaDto,
    val montoEstimado: Double,
    val modalidadPago: String
)

fun SolicitudPreRegistro.toDto() = PreRegistroRequestDto(
    origen = origen.toDto(),
    destino = destino.toDto(),
    remitente = remitente.toDto(),
    destinatario = destinatario.toDto(),
    carga = carga.toDto(),
    montoEstimado = montoEstimado,
    modalidadPago = modalidadPago.name
)
