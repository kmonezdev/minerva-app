package com.movil.app_minerva.data.remote.dto

import com.movil.app_minerva.domain.model.Carga
import com.movil.app_minerva.domain.model.Envio
import com.movil.app_minerva.domain.model.EstadoEnvio
import com.movil.app_minerva.domain.model.EstadoEvento
import com.movil.app_minerva.domain.model.EventoSeguimiento
import com.movil.app_minerva.domain.model.ModalidadPago
import com.movil.app_minerva.domain.model.Persona
import com.movil.app_minerva.domain.model.PuntoControl
import com.movil.app_minerva.domain.model.Rastreo
import com.movil.app_minerva.domain.model.TipoBulto

data class PersonaDto(
    val nombres: String?,
    val tipoDocumento: String?,
    val numeroDocumento: String?,
    val telefono: String?
) {
    fun toDomain() = Persona(
        nombres = nombres.orEmpty(),
        tipoDocumento = tipoDocumento.toTipoDocumento(),
        numeroDocumento = numeroDocumento.orEmpty(),
        telefono = telefono.orEmpty()
    )
}

fun Persona.toDto() = PersonaDto(nombres, tipoDocumento.name, numeroDocumento, telefono)

data class CargaDto(
    val tipoBulto: String?,
    val descripcion: String?,
    val pesoKg: Double?,
    val largoCm: Int?,
    val anchoCm: Int?,
    val altoCm: Int?,
    val cantidad: Int? = 1,
    val fragil: Boolean? = false
) {
    fun toDomain() = Carga(
        tipoBulto = runCatching { TipoBulto.valueOf(tipoBulto.orEmpty()) }.getOrDefault(TipoBulto.CAJA),
        descripcion = descripcion.orEmpty(),
        pesoKg = pesoKg ?: 0.0,
        largoCm = largoCm ?: 0,
        anchoCm = anchoCm ?: 0,
        altoCm = altoCm ?: 0,
        cantidad = cantidad ?: 1,
        fragil = fragil ?: false
    )
}

fun Carga.toDto() = CargaDto(tipoBulto.name, descripcion, pesoKg, largoCm, anchoCm, altoCm, cantidad, fragil)

data class EventoDto(
    val titulo: String?,
    val detalle: String?,
    val fecha: String?,
    val nota: String?,
    val estado: String?
) {
    fun toDomain() = EventoSeguimiento(
        titulo = titulo.orEmpty(),
        detalle = detalle.orEmpty(),
        fecha = fecha.orEmpty(),
        nota = nota,
        estado = runCatching { EstadoEvento.valueOf(estado.orEmpty()) }.getOrDefault(EstadoEvento.PENDIENTE)
    )
}

data class PuntoControlDto(val nombre: String?, val detalle: String?, val superado: Boolean?) {
    fun toDomain() = PuntoControl(nombre.orEmpty(), detalle.orEmpty(), superado ?: false)
}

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

fun String?.toEstadoEnvio(): EstadoEnvio =
    runCatching { EstadoEnvio.valueOf(this.orEmpty()) }.getOrDefault(EstadoEnvio.PRE_REGISTRADO)

fun String?.toModalidadPago(): ModalidadPago =
    runCatching { ModalidadPago.valueOf(this.orEmpty()) }.getOrDefault(ModalidadPago.CONTADO)
