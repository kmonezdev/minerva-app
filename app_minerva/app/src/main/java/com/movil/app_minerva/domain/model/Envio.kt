package com.movil.app_minerva.domain.model

data class Envio(
    val guia: String,
    val codigoPreRegistro: String,
    val pinRetiro: String,
    val origen: Agencia,
    val destino: Agencia,
    val corredor: String,
    val estado: EstadoEnvio,
    val remitente: Persona,
    val destinatario: Persona,
    val carga: Carga,
    val monto: Double,
    val modalidadPago: ModalidadPago,
    val fechaSalida: String,
    val llegadaEstimada: String,
    val progreso: Float,
    val ultimoReporte: String,
    val ubicacionActual: String,
    val eventos: List<EventoSeguimiento> = emptyList(),
    val rastreo: Rastreo? = null
)
