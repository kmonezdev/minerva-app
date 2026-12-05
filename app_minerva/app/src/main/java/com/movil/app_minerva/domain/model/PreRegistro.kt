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
