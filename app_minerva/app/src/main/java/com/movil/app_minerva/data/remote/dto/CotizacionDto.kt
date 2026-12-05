package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Cotizacion

data class CotizacionDto(
    val codigo: String?,
    val origen: AgenciaDto?,
    val destino: AgenciaDto?,
    val pesoFacturableKg: Double?,
    val fleteBase: Double?,
    val seguro: Double?,
    val total: Double?,
    val tiempoTransito: String?
) {
    fun toDomain() = Cotizacion(
        codigo = codigo.orEmpty(),
        origen = requireNotNull(origen).toDomain(),
        destino = requireNotNull(destino).toDomain(),
        pesoFacturableKg = pesoFacturableKg ?: 0.0,
        fleteBase = fleteBase ?: 0.0,
        seguro = seguro ?: 0.0,
        total = total ?: 0.0,
        tiempoTransito = tiempoTransito.orEmpty()
    )
}
