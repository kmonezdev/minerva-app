package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.PreRegistro

data class PreRegistroDto(
    val codigo: String?,
    val origen: AgenciaDto?,
    val destino: AgenciaDto?,
    val remitente: PersonaDto?,
    val destinatario: PersonaDto?,
    val carga: CargaDto?,
    val montoEstimado: Double?,
    val modalidadPago: String?,
    val generadoEn: String? = null,
    val validezHoras: Int? = null,
    val estado: String? = null
) {
    fun toDomain() = PreRegistro(
        codigo = codigo.orEmpty(),
        origen = requireNotNull(origen).toDomain(),
        destino = requireNotNull(destino).toDomain(),
        remitente = requireNotNull(remitente).toDomain(),
        destinatario = requireNotNull(destinatario).toDomain(),
        carga = requireNotNull(carga).toDomain(),
        montoEstimado = montoEstimado ?: 0.0,
        modalidadPago = modalidadPago.toModalidadPago(),
        generadoEl = generadoEn?.let { "Generado el ${it.isoAFechaLocal("dd/MM/yyyy 'a las' HH:mm")} hrs" }.orEmpty(),
        validezHoras = validezHoras ?: 24,
        estado = estado.toEstadoEnvio()
    )
}

/** Cuerpo de PUT /preregistros/{codigo} (por ejemplo, para marcarlo RECEPCIONADO). */
fun PreRegistro.toDto() = PreRegistroDto(
    codigo = codigo,
    origen = origen.toDto(),
    destino = destino.toDto(),
    remitente = remitente.toDto(),
    destinatario = destinatario.toDto(),
    carga = carga.toDto(),
    montoEstimado = montoEstimado,
    modalidadPago = modalidadPago.name,
    validezHoras = validezHoras,
    estado = estado.name
)
