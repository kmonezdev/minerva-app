package com.movil.app_minerva.domain.model

/** Datos que el cliente envía para generar un pre-registro. */
data class SolicitudPreRegistro(
    val origen: Agencia,
    val destino: Agencia,
    val remitente: Persona,
    val destinatario: Persona,
    val carga: Carga,
    val montoEstimado: Double,
    val modalidadPago: ModalidadPago
)
