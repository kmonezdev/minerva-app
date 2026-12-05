package com.movil.app_minerva.domain.model

data class PreRegistro(
    val codigo: String,
    val origen: Agencia,
    val destino: Agencia,
    val remitente: Persona,
    val destinatario: Persona,
    val carga: Carga,
    val montoEstimado: Double,
    val modalidadPago: ModalidadPago,
    val generadoEl: String,
    val validezHoras: Int = 24,
    val estado: EstadoEnvio = EstadoEnvio.PRE_REGISTRADO
)

/** Datos que el cliente envía para generar un pre-registro. */
data class SolicitudPreRegistro(
    val origenId: String,
    val destinoId: String,
    val destinatario: Persona,
    val carga: Carga,
    val modalidadPago: ModalidadPago
)

data class Cotizacion(
    val codigo: String,
    val origen: Agencia,
    val destino: Agencia,
    val pesoFacturableKg: Double,
    val fleteBase: Double,
    val seguro: Double,
    val total: Double,
    val tiempoTransito: String
)

data class Recepcion(
    val guia: String,
    val codigoPreRegistro: String,
    val origen: Agencia,
    val destino: Agencia,
    val pesoVerificadoKg: Double,
    val bascula: String,
    val fleteCobrado: Double,
    val formaPago: String,
    val asesor: String,
    val fechaHora: String,
    val tiempoTransito: String
)

data class Evidencia(
    val id: String,
    val nombreArchivo: String,
    val tamanoMb: Double,
    val descripcion: String,
    val validacion: String,
    val esVideo: Boolean = false
)

data class ResumenAgencia(
    val enviosRecepcionados: Int,
    val variacionHoy: String,
    val pendientesDespacho: Int,
    val proximoCamion: String,
    val corte: String
)
