package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Envio

data class EnvioDto(
    val guia: String?,
    val codigoPreRegistro: String?,
    val pinRetiro: String?,
    val origen: AgenciaDto?,
    val destino: AgenciaDto?,
    val corredor: String?,
    val estado: String?,
    val remitente: PersonaDto?,
    val destinatario: PersonaDto?,
    val carga: CargaDto?,
    val monto: Double?,
    val modalidadPago: String?,
    val fechaSalida: String?,
    val llegadaEstimada: String?,
    val progreso: Float?,
    val ultimoReporte: String?,
    val ubicacionActual: String?,
    val eventos: List<EventoDto>? = null,
    val rastreo: RastreoDto? = null
) {
    fun toDomain() = Envio(
        guia = guia.orEmpty(),
        codigoPreRegistro = codigoPreRegistro.orEmpty(),
        pinRetiro = pinRetiro.orEmpty(),
        origen = requireNotNull(origen).toDomain(),
        destino = requireNotNull(destino).toDomain(),
        corredor = corredor.orEmpty(),
        estado = estado.toEstadoEnvio(),
        remitente = requireNotNull(remitente).toDomain(),
        destinatario = requireNotNull(destinatario).toDomain(),
        carga = requireNotNull(carga).toDomain(),
        monto = monto ?: 0.0,
        modalidadPago = modalidadPago.toModalidadPago(),
        fechaSalida = fechaSalida.orEmpty(),
        llegadaEstimada = llegadaEstimada.orEmpty(),
        progreso = progreso ?: 0f,
        ultimoReporte = ultimoReporte.orEmpty(),
        ubicacionActual = ubicacionActual.orEmpty(),
        eventos = eventos.orEmpty().map { it.toDomain() },
        rastreo = rastreo?.toDomain()
    )
}

/** Cuerpo de PUT /envios/{guia} (cambios de estado del envío). */
fun Envio.toDto() = EnvioDto(
    guia = guia,
    codigoPreRegistro = codigoPreRegistro,
    pinRetiro = pinRetiro,
    origen = origen.toDto(),
    destino = destino.toDto(),
    corredor = corredor,
    estado = estado.name,
    remitente = remitente.toDto(),
    destinatario = destinatario.toDto(),
    carga = carga.toDto(),
    monto = monto,
    modalidadPago = modalidadPago.name,
    fechaSalida = fechaSalida,
    llegadaEstimada = llegadaEstimada,
    progreso = progreso,
    ultimoReporte = ultimoReporte,
    ubicacionActual = ubicacionActual,
    eventos = eventos.map { it.toDto() },
    rastreo = rastreo?.toDto()
)
