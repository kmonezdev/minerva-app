package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Recepcion

data class RecepcionDto(
    val guia: String?,
    val codigoPreRegistro: String?,
    val origen: AgenciaDto?,
    val destino: AgenciaDto?,
    val pesoVerificadoKg: Double?,
    val bascula: String?,
    val fleteCobrado: Double?,
    val formaPago: String?,
    val asesor: String?,
    val fechaHora: String?,
    val tiempoTransito: String?
) {
    fun toDomain() = Recepcion(
        guia = guia.orEmpty(),
        codigoPreRegistro = codigoPreRegistro.orEmpty(),
        origen = requireNotNull(origen).toDomain(),
        destino = requireNotNull(destino).toDomain(),
        pesoVerificadoKg = pesoVerificadoKg ?: 0.0,
        bascula = bascula.orEmpty(),
        fleteCobrado = fleteCobrado ?: 0.0,
        formaPago = formaPago.orEmpty(),
        asesor = asesor.orEmpty(),
        fechaHora = fechaHora?.isoAFechaLocal("dd/MM/yyyy HH:mm").orEmpty(),
        tiempoTransito = tiempoTransito.orEmpty()
    )
}
