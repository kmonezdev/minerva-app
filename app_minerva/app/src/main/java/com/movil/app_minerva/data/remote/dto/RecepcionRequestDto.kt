package com.movil.app_minerva.data.remote.dto

/** POST /recepciones. El servidor genera la guía GRT-001-XXXXXXX y el sello de tiempo. */
data class RecepcionRequestDto(
    val codigoPreRegistro: String,
    val origen: AgenciaDto,
    val destino: AgenciaDto,
    val pesoVerificadoKg: Double,
    val bascula: String,
    val fleteCobrado: Double,
    val formaPago: String,
    val asesor: String,
    val tiempoTransito: String
)
