package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Cotizacion
import com.movil.app_minerva.domain.model.Evidencia
import com.movil.app_minerva.domain.model.PreRegistro
import com.movil.app_minerva.domain.model.Recepcion
import com.movil.app_minerva.domain.model.ResumenAgencia
import com.movil.app_minerva.domain.model.SolicitudPreRegistro

data class CotizacionRequestDto(
    val origenId: String,
    val destinoId: String,
    val pesoKg: Double,
    val largoCm: Int,
    val anchoCm: Int,
    val altoCm: Int
)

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

data class PreRegistroRequestDto(
    val origenId: String,
    val destinoId: String,
    val destinatario: PersonaDto,
    val carga: CargaDto,
    val modalidadPago: String
)

fun SolicitudPreRegistro.toDto() = PreRegistroRequestDto(
    origenId = origenId,
    destinoId = destinoId,
    destinatario = destinatario.toDto(),
    carga = carga.toDto(),
    modalidadPago = modalidadPago.name
)

data class PreRegistroDto(
    val codigo: String?,
    val origen: AgenciaDto?,
    val destino: AgenciaDto?,
    val remitente: PersonaDto?,
    val destinatario: PersonaDto?,
    val carga: CargaDto?,
    val montoEstimado: Double?,
    val modalidadPago: String?,
    val generadoEl: String?,
    val validezHoras: Int?,
    val estado: String?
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
        generadoEl = generadoEl.orEmpty(),
        validezHoras = validezHoras ?: 24,
        estado = estado.toEstadoEnvio()
    )
}

data class RecepcionRequestDto(val codigoPreRegistro: String, val pesoRealKg: Double)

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
        fechaHora = fechaHora.orEmpty(),
        tiempoTransito = tiempoTransito.orEmpty()
    )
}

data class EvidenciaDto(
    val id: String?,
    val nombreArchivo: String?,
    val tamanoMb: Double?,
    val descripcion: String?,
    val validacion: String?,
    val esVideo: Boolean?
) {
    fun toDomain() = Evidencia(
        id = id.orEmpty(),
        nombreArchivo = nombreArchivo.orEmpty(),
        tamanoMb = tamanoMb ?: 0.0,
        descripcion = descripcion.orEmpty(),
        validacion = validacion.orEmpty(),
        esVideo = esVideo ?: false
    )
}

fun Evidencia.toDto() = EvidenciaDto(id, nombreArchivo, tamanoMb, descripcion, validacion, esVideo)

data class ResumenAgenciaDto(
    val enviosRecepcionados: Int?,
    val variacionHoy: String?,
    val pendientesDespacho: Int?,
    val proximoCamion: String?,
    val corte: String?
) {
    fun toDomain() = ResumenAgencia(
        enviosRecepcionados = enviosRecepcionados ?: 0,
        variacionHoy = variacionHoy.orEmpty(),
        pendientesDespacho = pendientesDespacho ?: 0,
        proximoCamion = proximoCamion.orEmpty(),
        corte = corte.orEmpty()
    )
}
